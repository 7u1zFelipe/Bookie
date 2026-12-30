package com.luizfelipe.bookie

import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.ReadingStatus
import com.luizfelipe.bookie.data.retrospective
import com.luizfelipe.bookie.data.retrospectiveYears
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RetrospectiveTest {
    private fun book(
        id: String,
        author: String = "",
        rating: Float = 0f,
        year: Int? = 2026,
        status: ReadingStatus = ReadingStatus.READ,
        comments: List<Comment> = emptyList(),
    ) = Book(id, "Livro $id", author, status = status, rating = rating, readYear = year, comments = comments)

    @Test
    fun `so entram os lidos no ano`() {
        val books = listOf(
            book("a"),
            book("b", year = 2025),
            book("c", year = null),
            // Voltou para a lista de leitura, mas ainda guarda o ano.
            book("d", status = ReadingStatus.READING),
            book("e"),
        )
        assertEquals(listOf("a", "e"), retrospective(books, 2026).books.map { it.id })
    }

    @Test
    fun `ano sem livros fica vazio`() {
        val result = retrospective(listOf(book("a", "Ana", 5f, year = 2025)), 2026)
        assertTrue(result.books.isEmpty())
        assertNull(result.favorite)
        assertNull(result.favoriteComment)
        assertNull(result.averageRating)
        assertTrue(result.topAuthors.isEmpty())
        assertEquals(0, result.topAuthorBooks)
    }

    @Test
    fun `um so livro sem nota nem autoria`() {
        val result = retrospective(listOf(book("a", author = "  ")), 2026)
        assertEquals(1, result.books.size)
        assertNull(result.favorite)
        assertNull(result.averageRating)
        assertTrue(result.topAuthors.isEmpty())
    }

    @Test
    fun `media ignora livros sem nota`() {
        val result = retrospective(listOf(book("a", rating = 5f), book("b"), book("c", rating = 3.5f)), 2026)
        assertEquals(4.25f, result.averageRating!!, 0.001f)
        assertEquals(2, result.ratedBooks)
    }

    @Test
    fun `favorito empatado prefere o comentado e guarda os outros`() {
        val comments = listOf(Comment("1", "antigo", 1L), Comment("2", " novo ", 9L), Comment("3", " ", 10L))
        val books = listOf(
            book("a", rating = 4.5f),
            book("b", rating = 4.5f, comments = comments),
            book("c", rating = 4f, comments = comments),
            book("d", rating = 4.5f),
        )
        val result = retrospective(books, 2026)
        assertEquals(listOf("b", "a", "d"), result.favorites.map { it.id })
        assertEquals("novo", result.favoriteComment)
    }

    @Test
    fun `autoria junta grafias parecidas`() {
        val books = listOf(
            book("a", "J. K. Rowling"), book("b", "J.K. ROWLING"), book("c", "Itamar Vieira Junior"), book("d"),
        )
        val result = retrospective(books, 2026)
        assertEquals(listOf("J. K. Rowling"), result.topAuthors)
        assertEquals(2, result.topAuthorBooks)
    }

    @Test
    fun `autoria empatada mostra todas`() {
        val books = listOf(book("a", "Ana"), book("b", "Bia"), book("c", "Ana"), book("d", "Bia"), book("e", "Caio"))
        assertEquals(listOf("Ana", "Bia"), retrospective(books, 2026).topAuthors)
    }

    @Test
    fun `coautoria conta para cada nome`() {
        val books = listOf(
            book("a", "Neil Gaiman & Terry Pratchett"),
            book("b", "Terry Pratchett"),
            book("c", "Ana, Bia & Caio"),
            book("d", "Tolkien, J. R. R."),
        )
        val result = retrospective(books, 2026)
        assertEquals(listOf("Terry Pratchett"), result.topAuthors)
        assertEquals(
            listOf("Ana", "Bia", "Caio"),
            retrospective(listOf(books[2]), 2026).topAuthors,
        )
        assertEquals(listOf("Tolkien, J. R. R."), retrospective(listOf(books[3]), 2026).topAuthors)
    }

    @Test
    fun `capas mais bem avaliadas vem primeiro`() {
        val books = listOf(book("a"), book("b", rating = 3f), book("c", rating = 5f), book("d", rating = 3f))
        assertEquals(listOf("c", "b", "d", "a"), retrospective(books, 2026).booksByRating.map { it.id })
    }

    @Test
    fun `em janeiro a do ano anterior continua disponivel`() {
        val lastYear = listOf(book("a", year = 2026))
        assertEquals(listOf(2026), retrospectiveYears(lastYear, 2026))
        assertEquals(listOf(2026, 2027), retrospectiveYears(lastYear, 2027))
        assertEquals(listOf(2027, 2026), retrospectiveYears(lastYear + book("b", year = 2027), 2027))
        assertEquals(listOf(2027), retrospectiveYears(emptyList(), 2027))
    }
}
