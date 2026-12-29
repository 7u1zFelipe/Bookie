package com.luizfelipe.bookie

import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.BookJson
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.Library
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.sync.Drive
import com.luizfelipe.bookie.sync.DriveFile
import com.luizfelipe.bookie.sync.mergeLibraries
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncTest {
    private fun book(id: String, title: String = id, updated: Long = 1, rating: Float = 0f, vararg comments: Comment) =
        Book(id, title, "Autora", addedAt = 1, updatedAt = updated, rating = rating, comments = comments.toList())

    /** O resultado precisa ser o mesmo em qualquer aparelho e estável ao repetir. */
    private fun merge(a: Library, b: Library): Library {
        val result = mergeLibraries(a, b)
        assertEquals(result, mergeLibraries(b, a))
        assertEquals(result, mergeLibraries(result, a))
        assertEquals(result, mergeLibraries(result, b))
        return result
    }

    @Test
    fun `celular novo recebe a estante inteira`() {
        val cloud = Library(listOf(book("a"), book("b")))
        assertEquals(cloud, merge(Library(), cloud))
    }

    @Test
    fun `vale a nota mais recente e os comentarios se somam`() {
        val a = Library(listOf(book("a", updated = 5, rating = 3f, comments = arrayOf(Comment("c1", "um", 1)))))
        val b = Library(listOf(book("a", updated = 9, rating = 5f, comments = arrayOf(Comment("c2", "dois", 2)))))
        val merged = merge(a, b).books.single()
        assertEquals(5f, merged.rating)
        assertEquals(listOf("dois", "um"), merged.comments.map { it.text })
    }

    @Test
    fun `comentario editado vence o antigo e apagado nao volta`() {
        val a = Library(listOf(book("a", comments = arrayOf(Comment("c1", "novo", 1, 8), Comment("c2", "x", 1)))))
        val b = Library(listOf(book("a", comments = arrayOf(Comment("c1", "velho", 1)))), mapOf("c2" to 5L))
        assertEquals(listOf("novo"), merge(a, b).books.single().comments.map { it.text })
    }

    @Test
    fun `livro apagado nao volta mas o que mudou depois fica`() {
        val deleted = Library(deleted = mapOf("a" to 5L))
        assertTrue(merge(Library(listOf(book("a", updated = 3))), deleted).books.isEmpty())
        assertEquals(1, merge(Library(listOf(book("a", updated = 7))), deleted).books.size)
    }

    @Test
    fun `mesmo livro adicionado em dois celulares vira um so sem perder a nota`() {
        val a = Library(listOf(book("a", "Verity", updated = 2, rating = 4f, comments = arrayOf(Comment("c1", "um", 1)))))
        val b = Library(listOf(book("b", "verity", updated = 9)))
        val merged = merge(a, b).books.single()
        assertEquals(4f, merged.rating)
        assertEquals(1, merged.comments.size)
    }

    @Test
    fun `vale o perfil mudado por ultimo e um aparelho sem perfil nao apaga o outro`() {
        val old = Library(profile = Profile("Ana", mapOf("hair" to "liso"), updatedAt = 3))
        val new = Library(profile = Profile("Bia", photoId = "p", usePhoto = true, updatedAt = 8))
        assertEquals("Bia", merge(old, new).profile?.name)
        assertEquals("Ana", merge(old, Library()).profile?.name)
        assertEquals(new, BookJson.decode(BookJson.encode(new)))
        assertEquals(old, BookJson.decode(BookJson.encode(old)))
    }

    @Test
    fun `estante salva pela versao antiga continua abrindo`() {
        val old = """{"version":1,"books":[{"id":"1","title":"T","author":"A","coverPath":"my_covers/x.jpg",
            "status":"READ","rating":4.5,"addedAt":7,"comments":[{"id":"c","text":"oi","createdAt":8}]}]}"""
        val book = BookJson.decode(old).books.single()
        assertEquals(7L, book.updatedAt)
        assertTrue(book.ownCover)
        assertEquals(8L, book.comments.single().updatedAt)
    }

    @Test
    fun `pedidos ao drive usam a pasta oculta e o token`() = runBlocking {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("""{"nextPageToken":"p2","files":[{"id":"1","name":"library.json"}]}"""))
        server.enqueue(MockResponse().setBody("""{"files":[{"id":"2","name":"cover-a"}]}"""))
        repeat(2) { server.enqueue(MockResponse().setBody("{}")) }
        server.enqueue(MockResponse().setResponseCode(204))
        server.start()
        val drive = Drive("segredo", server.url("/"))

        assertEquals(listOf(DriveFile("1", "library.json"), DriveFile("2", "cover-a")), drive.list())
        drive.create("library.json", "application/json", "conteudo".toByteArray())
        drive.replace("1", "application/json", "novo".toByteArray())
        drive.delete("2")

        val list = server.takeRequest()
        assertEquals("Bearer segredo", list.getHeader("Authorization"))
        assertEquals("appDataFolder", list.requestUrl!!.queryParameter("spaces"))
        assertEquals("p2", server.takeRequest().requestUrl!!.queryParameter("pageToken"))
        val create = server.takeRequest()
        val body = create.body.readUtf8()
        assertTrue(create.path!!.startsWith("/upload/drive/v3/files?"))
        assertTrue(create.getHeader("Content-Type")!!.startsWith("multipart/related"))
        assertTrue("\"parents\":[\"appDataFolder\"]" in body && "conteudo" in body)
        assertEquals("PATCH", server.takeRequest().method)
        assertEquals("DELETE", server.takeRequest().method)
        server.shutdown()
    }
}
