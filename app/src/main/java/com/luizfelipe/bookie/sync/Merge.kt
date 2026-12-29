package com.luizfelipe.bookie.sync

import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.Library
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.search.bookKey

/**
 * Junta duas estantes sem perder nada: vale a mudança mais recente de cada livro, os
 * comentários dos dois lados se somam e o que foi apagado continua apagado.
 */
fun mergeLibraries(local: Library, remote: Library): Library {
    val deleted = (local.deleted.keys + remote.deleted.keys)
        .associateWith { maxOf(local.deleted[it] ?: 0L, remote.deleted[it] ?: 0L) }
        .toMutableMap()

    val localById = local.books.associateBy { it.id }
    val remoteById = remote.books.associateBy { it.id }
    val merged = (localById.keys + remoteById.keys).associateWith { id ->
        val here = localById[id]
        val there = remoteById[id]
        if (here != null && there != null) mergeBook(here, there) else (here ?: there)!!
    }
        // Um livro mexido depois de ter sido apagado em outro aparelho é mantido.
        .filterValues { it.updatedAt > (deleted[it.id] ?: -1L) }
        .toMutableMap()

    // O mesmo livro adicionado separadamente em cada aparelho vira um só.
    val onlyRemote = merged.values.filter { it.id !in localById }.groupBy { bookKey(it.title, it.author) }
    merged.values.filter { it.id !in remoteById }.forEach { here ->
        val there = onlyRemote[bookKey(here.title, here.author)]?.firstOrNull { it.id in merged } ?: return@forEach
        val (kept, dropped) = listOf(here, there).sortedWith(
            compareByDescending<Book> { it.ownCover }.thenBy { it.addedAt }.thenBy { it.id }
        )
        val both = mergeBook(kept, dropped)
        merged[kept.id] = both.copy(
            rating = if (both.rating > 0f) both.rating else maxOf(kept.rating, dropped.rating),
        )
        merged.remove(dropped.id)
        deleted[dropped.id] = maxOf(dropped.updatedAt, deleted[dropped.id] ?: 0L)
    }

    return Library(
        books = merged.values
            .map { book -> book.copy(comments = book.comments.filterNot { it.id in deleted }) }
            .sortedWith(compareByDescending<Book> { it.addedAt }.thenBy { it.id }),
        deleted = deleted,
        profile = listOfNotNull(local.profile, remote.profile)
            .maxWithOrNull(compareBy<Profile> { it.updatedAt }.thenBy { it.toString() }),
    )
}

/** [base] define a identidade; os demais campos vêm de quem mudou por último. */
private fun mergeBook(base: Book, other: Book): Book {
    val newest = if (other.updatedAt > base.updatedAt) other else base
    return newest.copy(
        id = base.id,
        addedAt = base.addedAt,
        coverUrl = newest.coverUrl ?: base.coverUrl ?: other.coverUrl,
        coverPath = base.coverPath ?: other.coverPath,
        ownCover = base.ownCover || other.ownCover,
        comments = (base.comments + other.comments)
            .groupBy { it.id }
            .map { (_, versions) -> versions.maxBy { it.updatedAt } }
            .sortedWith(compareByDescending<Comment> { it.createdAt }.thenBy { it.id }),
    )
}
