package com.luizfelipe.bookie.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.AtomicFile
import com.luizfelipe.bookie.net.Http
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Guarda a estante em um JSON e as capas em arquivos, tudo no próprio aparelho. */
class BookStore(private val context: Context) {
    private val file = AtomicFile(File(context.filesDir, "books.json"))
    private val mutex = Mutex()

    private val _books = MutableStateFlow<List<Book>?>(null)

    /** Nulo enquanto a estante ainda está sendo lida. */
    val books: StateFlow<List<Book>?> = _books.asStateFlow()

    suspend fun load() = mutex.withLock {
        if (_books.value != null) return@withLock
        _books.value = withContext(Dispatchers.IO) {
            if (!file.baseFile.exists()) return@withContext emptyList()
            try {
                BookJson.decode(file.readFully().decodeToString())
            } catch (_: Exception) {
                // Preserva o arquivo ilegível em vez de gravar uma estante vazia por cima.
                file.baseFile.copyTo(
                    File(context.filesDir, "books-${System.currentTimeMillis()}.bak"),
                    overwrite = true,
                )
                emptyList()
            }
        }
    }

    suspend fun add(book: Book) = change { listOf(book) + it }

    suspend fun update(id: String, transform: (Book) -> Book) =
        change { books -> books.map { if (it.id == id) transform(it) else it } }

    suspend fun remove(id: String) {
        val cover = _books.value?.find { it.id == id }?.coverPath
        change { books -> books.filterNot { it.id == id } }
        withContext(Dispatchers.IO) { cover?.let { File(context.filesDir, it).delete() } }
    }

    private suspend fun change(transform: (List<Book>) -> List<Book>) {
        load()
        mutex.withLock {
            val updated = transform(_books.value.orEmpty())
            _books.value = updated
            withContext(Dispatchers.IO) {
                val stream = file.startWrite()
                try {
                    stream.write(BookJson.encode(updated).toByteArray())
                    file.finishWrite(stream)
                } catch (e: Exception) {
                    file.failWrite(stream)
                    throw e
                }
            }
        }
    }

    /** Baixa as capas que ainda não estão no aparelho, para a estante funcionar sem internet. */
    suspend fun downloadMissingCovers() {
        books.value.orEmpty()
            .filter { it.coverUrl != null && coverFile(it) == null }
            .forEach { book ->
                val path = "covers/${UUID.randomUUID()}.jpg"
                val target = File(context.filesDir, path)
                try {
                    Http.download(book.coverUrl!!, target)
                    update(book.id) { it.copy(coverPath = path) }
                } catch (_: java.io.IOException) {
                    // Fica pela URL e tenta de novo na próxima abertura.
                }
            }
    }

    /** Copia uma imagem da galeria, reduzida, e devolve o caminho relativo. */
    suspend fun importCover(uri: Uri): String = withContext(Dispatchers.IO) {
        val bitmap = if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val scale = max(info.size.width, info.size.height) / MAX_COVER_SIZE
                if (scale > 1f) {
                    decoder.setTargetSize(
                        (info.size.width / scale).toInt().coerceAtLeast(1),
                        (info.size.height / scale).toInt().coerceAtLeast(1),
                    )
                }
            }
        } else {
            @Suppress("DEPRECATION")
            val full = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            val scale = max(full.width, full.height) / MAX_COVER_SIZE
            if (scale > 1f) {
                Bitmap.createScaledBitmap(full, (full.width / scale).toInt(), (full.height / scale).toInt(), true)
            } else {
                full
            }
        }
        val path = "my_covers/${UUID.randomUUID()}.jpg"
        val target = File(context.filesDir, path)
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        path
    }

    fun coverFile(book: Book): File? =
        book.coverPath?.let { File(context.filesDir, it) }?.takeIf { it.exists() }

    private companion object {
        const val MAX_COVER_SIZE = 900f
    }
}
