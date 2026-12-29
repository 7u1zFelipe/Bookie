package com.luizfelipe.bookie.sync

import com.luizfelipe.bookie.data.BookJson
import com.luizfelipe.bookie.data.BookStore
import com.luizfelipe.bookie.data.Library

/**
 * Lê a estante da nuvem, junta com a local e envia o resultado se algo mudou. Se dois
 * aparelhos gravarem ao mesmo tempo, a próxima sincronização recompõe tudo, porque cada
 * um continua com as próprias mudanças guardadas.
 */
class DriveSync(private val drive: Drive, private val store: BookStore) {

    suspend fun run() {
        val files = drive.list()
        val saved = files.filter { it.name == LIBRARY }
        // Se o conteúdo estiver ilegível, a exceção interrompe antes de gravar por cima.
        val remotes = saved.map { BookJson.decode(drive.read(it.id).decodeToString()) }

        store.load()
        var merged = store.merge(remotes.firstOrNull() ?: Library())
        remotes.drop(1).forEach { merged = store.merge(it) }

        // As capas vão antes, para a estante na nuvem nunca apontar para uma que falta.
        syncOwnCovers(files, merged)
        syncPhoto(files, merged.profile?.photoId)

        val shared = merged.withoutLocalPaths()
        if (saved.isEmpty()) {
            drive.create(LIBRARY, JSON, BookJson.encode(shared).toByteArray())
        } else {
            if (shared != remotes.first()) drive.replace(saved.first().id, JSON, BookJson.encode(shared).toByteArray())
            saved.drop(1).forEach { drive.delete(it.id) }
        }
    }

    private suspend fun syncOwnCovers(files: List<DriveFile>, library: Library) {
        val remote = files.filter { it.name.startsWith(COVER) }.associateBy { it.name.removePrefix(COVER) }
        library.books.filter { it.ownCover }.forEach { book ->
            val local = store.coverFile(book)
            val cloud = remote[book.id]
            if (local != null && cloud == null) {
                drive.create(COVER + book.id, "image/jpeg", local.readBytes())
            } else if (local == null && cloud != null) {
                store.saveOwnCover(book.id, drive.read(cloud.id))
            }
        }
        val current = library.books.map { it.id }.toSet()
        remote.filterKeys { it !in current && it in library.deleted }.values.forEach { drive.delete(it.id) }
    }

    private suspend fun syncPhoto(files: List<DriveFile>, photoId: String?) {
        val saved = files.filter { it.name.startsWith(PHOTO) }
        val current = saved.find { it.name == PHOTO + photoId }
        if (photoId != null) {
            val local = store.ownImage(photoId)
            if (current == null && local.exists()) drive.create(PHOTO + photoId, "image/jpeg", local.readBytes())
            if (current != null && !local.exists()) store.saveOwnImage(photoId, drive.read(current.id))
        }
        saved.filter { it != current }.forEach { drive.delete(it.id) }
    }

    private companion object {
        const val LIBRARY = "library.json"
        const val COVER = "cover-"
        const val PHOTO = "photo-"
        const val JSON = "application/json"
    }
}

/** O caminho da capa só faz sentido no aparelho onde ela foi salva. */
fun Library.withoutLocalPaths() = copy(books = books.map { it.copy(coverPath = null) })
