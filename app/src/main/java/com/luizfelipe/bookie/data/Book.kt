package com.luizfelipe.bookie.data

import org.json.JSONArray
import org.json.JSONObject

enum class ReadingStatus(val label: String) {
    WANT("Quero ler"),
    READING("Lendo"),
    READ("Lido"),
}

data class Comment(
    val id: String,
    val text: String,
    val createdAt: Long,
)

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String? = null,
    /** Caminho da capa salva no aparelho, relativo a filesDir. */
    val coverPath: String? = null,
    val status: ReadingStatus = ReadingStatus.WANT,
    /** De 0,5 a 5 corações, de meio em meio. Zero significa sem nota. */
    val rating: Float = 0f,
    val comments: List<Comment> = emptyList(),
    val addedAt: Long = 0L,
)

object BookJson {
    fun encode(books: List<Book>): String = JSONObject()
        .put("version", 1)
        .put("books", JSONArray().apply { books.forEach { put(encodeBook(it)) } })
        .toString()

    fun decode(json: String): List<Book> {
        val array = JSONObject(json).getJSONArray("books")
        return List(array.length()) { decodeBook(array.getJSONObject(it)) }
    }

    private fun encodeBook(book: Book) = JSONObject()
        .put("id", book.id)
        .put("title", book.title)
        .put("author", book.author)
        .putOpt("coverUrl", book.coverUrl)
        .putOpt("coverPath", book.coverPath)
        .put("status", book.status.name)
        .put("rating", book.rating.toDouble())
        .put("addedAt", book.addedAt)
        .put(
            "comments",
            JSONArray().apply {
                book.comments.forEach {
                    put(
                        JSONObject()
                            .put("id", it.id)
                            .put("text", it.text)
                            .put("createdAt", it.createdAt)
                    )
                }
            },
        )

    private fun decodeBook(json: JSONObject): Book {
        val comments = json.optJSONArray("comments") ?: JSONArray()
        return Book(
            id = json.getString("id"),
            title = json.getString("title"),
            author = json.optString("author"),
            coverUrl = json.optString("coverUrl").ifBlank { null },
            coverPath = json.optString("coverPath").ifBlank { null },
            status = ReadingStatus.entries.find { it.name == json.optString("status") }
                ?: ReadingStatus.WANT,
            rating = json.optDouble("rating", 0.0).toFloat().coerceIn(0f, 5f),
            addedAt = json.optLong("addedAt"),
            comments = List(comments.length()) {
                val item = comments.getJSONObject(it)
                Comment(item.getString("id"), item.getString("text"), item.optLong("createdAt"))
            },
        )
    }
}
