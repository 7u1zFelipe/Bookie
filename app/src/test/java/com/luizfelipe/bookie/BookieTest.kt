package com.luizfelipe.bookie

import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.BookJson
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.Library
import com.luizfelipe.bookie.data.ReadingStatus
import com.luizfelipe.bookie.data.ShelfOrder
import com.luizfelipe.bookie.data.group
import com.luizfelipe.bookie.search.BookSearch
import com.luizfelipe.bookie.search.FoundBook
import com.luizfelipe.bookie.search.bookKey
import com.luizfelipe.bookie.update.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookieTest {
    private fun found(title: String, author: String, cover: String? = "capa") =
        FoundBook(title, author, cover, cover, null)

    @Test
    fun `estante sobrevive a salvar e abrir`() {
        val books = listOf(
            Book(
                id = "1", title = "Torto \"arado\"", author = "Itamar", coverUrl = "https://x/y.jpg",
                coverPath = "covers/1.jpg", status = ReadingStatus.READ, rating = 4.5f,
                comments = listOf(Comment("c", "Chorei\nmuito 💗", 123L)), addedAt = 99L, readYear = 2026,
            ),
            Book(id = "2", title = "Sem nada", author = ""),
        )
        val library = Library(books, mapOf("x" to 5L))
        assertEquals(library, BookJson.decode(BookJson.encode(library)))
    }

    @Test
    fun `titulo exato vem primeiro mesmo sem acento`() {
        val ranked = BookSearch.rank(
            "e assim que acaba",
            listOf(
                found("É assim que começa (Vol. 2 É assim que acaba)", "Colleen Hoover"),
                found("É assim que acaba (Edição de colecionador)", "Colleen Hoover"),
                found("É assim que acaba", "Colleen Hoover"),
                found("É Assim que Acaba", "Colleen Hoover"),
            ),
        )
        assertEquals("É assim que acaba", ranked.first().title)
        assertEquals(3, ranked.size)
    }

    @Test
    fun `titulo exato dispensa livros sem relacao mas erro de digitacao nao`() {
        val books = listOf(found("É assim que acaba", "Colleen Hoover"), found("O que é o Brasil?", "Roberto DaMatta"))
        assertEquals(1, BookSearch.rank("é assim que acaba", books).size)
        assertEquals(2, BookSearch.rank("é assim que akaba", books).size)
    }

    @Test
    fun `separa os lidos por ano`() {
        fun book(id: String, status: ReadingStatus, read: Int?) = Book(id, id, "", status = status, readYear = read)
        val books = listOf(
            book("a", ReadingStatus.WANT, null), book("b", ReadingStatus.READ, 2025),
            book("c", ReadingStatus.READ, 2026), book("d", ReadingStatus.READ, null), book("e", ReadingStatus.READ, 2025),
        )
        assertEquals(
            listOf("Lidos em 2026" to 1, "Lidos em 2025" to 2, "Lidos sem ano" to 1, "Ainda não lidos" to 1),
            ShelfOrder.READ_YEAR.group(books).map { it.title to it.books.size },
        )
        assertEquals(books, ShelfOrder.ADDED.group(books).single().books)
    }

    @Test
    fun `marcar como lido assume o ano atual sem trocar o ja escolhido`() {
        val book = Book("a", "A", "")
        assertEquals(2026, book.withStatus(ReadingStatus.READ, 2026).readYear)
        assertEquals(2020, book.copy(readYear = 2020).withStatus(ReadingStatus.READ, 2026).readYear)
        assertNull(book.withStatus(ReadingStatus.READING, 2026).readYear)
    }

    @Test
    fun `titulo com autor na busca encontra o livro certo`() {
        val ranked = BookSearch.rank(
            "verity colleen hoover",
            listOf(found("Verity", "Claire Farrell"), found("Verity", "Colleen Hoover")),
        )
        assertEquals("Colleen Hoover", ranked.first().author)
    }

    @Test
    fun `livro com capa vence o igual sem capa`() {
        val ranked = BookSearch.rank(
            "dom casmurro",
            listOf(found("Dom Casmurro", "Machado de Assis", null), found("Dom Casmurro", "Machado de Assis")),
        )
        assertEquals("capa", ranked.single().coverUrl)
    }

    @Test
    fun `mesmo autor escrito de formas diferentes gera a mesma chave`() {
        assertEquals(
            bookKey("Harry Potter e a Pedra Filosofal", "J.K. Rowling & Lia Wyler"),
            bookKey("Harry Potter e a pedra filosofal", "J. K. Rowling"),
        )
    }

    @Test
    fun `open library usa o titulo da edicao encontrada`() {
        val json = """{"docs":[{"title":"It Ends With Us","author_name":["Colleen Hoover"],"cover_i":1,
            "editions":{"docs":[{"title":"É assim que acaba","cover_i":2}]}},{"title":"Sem capa"}]}"""
        val books = BookSearch.parseOpenLibrary(json)
        assertEquals("É assim que acaba", books[0].title)
        assertEquals("https://covers.openlibrary.org/b/id/2-L.jpg", books[0].coverUrl)
        assertNull(books[1].coverUrl)
    }

    @Test
    fun `apple devolve capa grande`() {
        val json = """{"results":[{"trackName":"Verity","artistName":"Colleen Hoover",
            "artworkUrl100":"https://a/b.jpg/100x100bb.jpg","releaseDate":"2020-03-02T08:00:00Z"}]}"""
        val book = BookSearch.parseApple(json).single()
        assertEquals("https://a/b.jpg/900x900bb.jpg", book.coverUrl)
        assertEquals("2020", book.year)
    }

    @Test
    fun `compara versoes por numero`() {
        assertTrue(Updater.isNewer("1.0.10", "1.0.9"))
        assertTrue(Updater.isNewer("1.1.0", "1.0.9-debug"))
        assertFalse(Updater.isNewer("1.0.0", "1.0.0"))
        assertFalse(Updater.isNewer("1.0.9", "1.1.0"))
    }

    @Test
    fun `le a release e ignora a que nao tem apk`() {
        val asset = """{"name":"Bookie-v1.0.1.apk","browser_download_url":"https://g/a.apk","digest":"sha256:ab"}"""
        val release = Updater.parseRelease("""{"tag_name":"v1.0.1","body":"- Novo","assets":[$asset]}""")!!
        assertEquals("1.0.1", release.version)
        assertEquals("ab", release.sha256)
        assertNull(Updater.parseRelease("""{"tag_name":"v1.0.1","body":null,"assets":[]}"""))
    }
}
