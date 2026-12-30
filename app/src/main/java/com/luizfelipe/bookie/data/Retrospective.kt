package com.luizfelipe.bookie.data

import com.luizfelipe.bookie.search.normalize

/** O que a pessoa leu em um ano, pronto para as telas da retrospectiva. */
data class Retrospective(
    val year: Int,
    /** Na ordem da estante. */
    val books: List<Book>,
    /** Livros com a maior nota do ano; vazio se nenhum tem nota. Os comentados vêm primeiro. */
    val favorites: List<Book>,
    /** Mais de um nome quando há empate; vazio se nenhum livro tem autoria. */
    val topAuthors: List<String>,
    /** Quantos livros leu de cada nome em [topAuthors]. */
    val topAuthorBooks: Int,
    /** Só entre os livros com nota; nula se não há nenhum. */
    val averageRating: Float?,
    val ratedBooks: Int,
) {
    val favorite: Book? get() = favorites.firstOrNull()
    val favoriteComment: String? get() = favorite?.latestComment()

    /** As capas mais queridas primeiro, para quando não cabem todas. */
    val booksByRating: List<Book> get() = books.sortedByDescending { it.rating }
}

fun retrospective(books: List<Book>, year: Int): Retrospective {
    val read = books.filter { it.readIn(year) }
    val rated = read.filter { it.rating > 0f }
    val best = rated.maxOfOrNull { it.rating }
    // "J. K. Rowling" e "J.K. Rowling" contam juntas, com a grafia que apareceu primeiro.
    val authors = read
        .flatMap { book -> authorNames(book.author).distinctBy(::normalize) }
        .groupBy(::normalize)
        .values
    val most = authors.maxOfOrNull { it.size } ?: 0
    return Retrospective(
        year = year,
        books = read,
        favorites = rated.filter { it.rating == best }.sortedByDescending { it.latestComment() != null },
        topAuthors = authors.filter { it.size == most }.map { it.first() },
        topAuthorBooks = most,
        averageRating = if (rated.isEmpty()) null else rated.map { it.rating }.average().toFloat(),
        ratedBooks = rated.size,
    )
}

/**
 * Anos com retrospectiva para abrir: o atual e o anterior, se teve leituras. O anterior
 * vem na frente enquanto o atual está vazio, como costuma ser em janeiro.
 */
fun retrospectiveYears(books: List<Book>, currentYear: Int): List<Int> {
    val previous = currentYear - 1
    return when {
        books.none { it.readIn(previous) } -> listOf(currentYear)
        books.none { it.readIn(currentYear) } -> listOf(previous, currentYear)
        else -> listOf(currentYear, previous)
    }
}

private fun Book.readIn(year: Int) = status == ReadingStatus.READ && readYear == year

private fun Book.latestComment(): String? =
    comments.filter { it.text.isNotBlank() }.maxByOrNull { it.createdAt }?.text?.trim()

/** Separa coautorias como "A, B & C". Só com vírgula não separa: pode ser "Tolkien, J. R. R.". */
private fun authorNames(author: String): List<String> {
    val names = when {
        ';' in author -> author.split(';')
        '&' in author -> author.split(',', '&')
        else -> listOf(author)
    }
    return names.map { it.trim() }.filter { normalize(it).isNotEmpty() }
}
