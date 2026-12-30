package com.luizfelipe.bookie.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.AtomicFile
import com.luizfelipe.bookie.net.Http
import com.luizfelipe.bookie.sync.mergeLibraries
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Guarda a estante em um JSON e as capas em arquivos, tudo no próprio aparelho. */
class BookStore(private val context: Context) {
    private val file = AtomicFile(File(context.filesDir, "books.json"))
    private val mutex = Mutex()

    private val _library = MutableStateFlow<Library?>(null)

    /** Nulo enquanto a estante ainda está sendo lida. */
    val library: StateFlow<Library?> = _library.asStateFlow()

    private val _edits = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Avisa quando a pessoa muda algo, para sincronizar. */
    val edits: SharedFlow<Unit> = _edits.asSharedFlow()

    suspend fun load() = mutex.withLock {
        if (_library.value != null) return@withLock
        _library.value = withContext(Dispatchers.IO) {
            if (!file.baseFile.exists()) return@withContext Library()
            try {
                BookJson.decode(file.readFully().decodeToString())
            } catch (_: Exception) {
                // Preserva o arquivo ilegível em vez de gravar uma estante vazia por cima.
                file.baseFile.copyTo(
                    File(context.filesDir, "books-${System.currentTimeMillis()}.bak"),
                    overwrite = true,
                )
                Library()
            }
        }
    }

    suspend fun add(book: Book) = edit { it.copy(books = listOf(book) + it.books) }

    suspend fun update(id: String, transform: (Book) -> Book) = edit { library ->
        library.copy(books = library.books.map { if (it.id == id) transform(it).copy(updatedAt = now()) else it })
    }

    suspend fun remove(id: String) {
        val cover = _library.value?.books?.find { it.id == id }?.coverPath
        edit { it.copy(books = it.books.filterNot { book -> book.id == id }, deleted = it.deleted + (id to now())) }
        withContext(Dispatchers.IO) { cover?.let { File(context.filesDir, it).delete() } }
    }

    suspend fun removeComment(bookId: String, commentId: String) = edit { library ->
        library.copy(
            books = library.books.map { book ->
                if (book.id != bookId) book
                else book.copy(comments = book.comments.filterNot { it.id == commentId }, updatedAt = now())
            },
            deleted = library.deleted + (commentId to now()),
        )
    }

    suspend fun updateProfile(transform: (Profile) -> Profile) = edit {
        val current = it.profile ?: Profile()
        val updated = transform(current)
        if (updated == current) it else it.copy(profile = updated.copy(updatedAt = now()))
    }

    /** Junta o que veio da nuvem com o que está aqui e devolve o resultado. */
    suspend fun merge(remote: Library): Library = change { mergeLibraries(it, remote) }

    /** A capa guardada é um detalhe deste aparelho, não uma mudança para sincronizar. */
    suspend fun setCoverPath(id: String, path: String) {
        change { library ->
            library.copy(books = library.books.map { if (it.id == id) it.copy(coverPath = path) else it })
        }
    }

    private fun now() = System.currentTimeMillis()

    private suspend fun edit(transform: (Library) -> Library) {
        var changed = false
        change { library -> transform(library).also { changed = it != library } }
        if (changed) _edits.tryEmit(Unit)
    }

    private suspend fun change(transform: (Library) -> Library): Library {
        load()
        return mutex.withLock {
            val current = _library.value ?: Library()
            val updated = transform(current)
            if (updated == current) return@withLock current
            _library.value = updated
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
            updated
        }
    }

    /** Baixa as capas que ainda não estão no aparelho, para a estante funcionar sem internet. */
    suspend fun downloadMissingCovers() {
        library.value?.books.orEmpty()
            .filter { it.coverUrl != null && coverFile(it) == null }
            .forEach { book ->
                val path = "covers/${UUID.randomUUID()}.jpg"
                val target = File(context.filesDir, path)
                try {
                    Http.download(book.coverUrl!!, target)
                    setCoverPath(book.id, path)
                } catch (_: java.io.IOException) {
                    // Fica pela URL e tenta de novo na próxima abertura.
                }
            }
    }

    /** Copia uma imagem da galeria, reduzida, e devolve o caminho relativo. */
    suspend fun importCover(uri: Uri): String = OWN + importImage(uri) + ".jpg"

    /** Troca a foto do perfil e apaga a anterior. */
    suspend fun importProfilePhoto(uri: Uri) {
        val id = importImage(uri)
        val old = library.value?.profile?.photoId
        updateProfile { it.copy(photoId = id, usePhoto = true) }
        withContext(Dispatchers.IO) { old?.let { ownImage(it).delete() } }
    }

    private suspend fun importImage(uri: Uri): String = withContext(Dispatchers.IO) {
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
        val id = UUID.randomUUID().toString()
        val target = ownImage(id)
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        id
    }

    /** Guarda uma capa da galeria que veio da nuvem. */
    suspend fun saveOwnCover(id: String, bytes: ByteArray) {
        val image = UUID.randomUUID().toString()
        saveOwnImage(image, bytes)
        setCoverPath(id, "$OWN$image.jpg")
    }

    suspend fun saveOwnImage(id: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
        val target = ownImage(id)
        target.parentFile?.mkdirs()
        target.writeBytes(bytes)
    }

    /** Imagem escolhida na galeria: capa própria ou foto do perfil. */
    fun ownImage(id: String) = File(context.filesDir, "$OWN$id.jpg")

    fun coverFile(book: Book): File? =
        book.coverPath?.let { File(context.filesDir, it) }?.takeIf { it.exists() }

    private companion object {
        const val OWN = "my_covers/"
        const val MAX_COVER_SIZE = 900f
    }
}
