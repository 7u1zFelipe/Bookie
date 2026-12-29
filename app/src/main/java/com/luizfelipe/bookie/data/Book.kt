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
    val updatedAt: Long = createdAt,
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
    /** Última mudança feita pela pessoa; decide quem vence ao sincronizar. */
    val updatedAt: Long = addedAt,
    /** A capa veio da galeria, então não dá para baixar de novo por uma URL. */
    val ownCover: Boolean = false,
    /** Ano em que a pessoa terminou de ler. */
    val readYear: Int? = null,
) {
    /** Ao marcar como lido, assume o ano atual; dá para trocar depois. */
    fun withStatus(new: ReadingStatus, currentYear: Int): Book = copy(
        status = new,
        readYear = if (new == ReadingStatus.READ) readYear ?: currentYear else readYear,
    )
}

/** Perfil da pessoa: a imagem é a bonequinha ou uma foto. */
data class Profile(
    val name: String = "",
    val avatar: Map<String, String> = emptyMap(),
    val photoId: String? = null,
    val usePhoto: Boolean = false,
    val updatedAt: Long = 0L,
)

data class Library(
    val books: List<Book> = emptyList(),
    /** Ids de livros e comentários apagados e quando, para não voltarem ao sincronizar. */
    val deleted: Map<String, Long> = emptyMap(),
    /** Nulo enquanto a pessoa não personalizou nada. */
    val profile: Profile? = null,
)

object BookJson {
    fun encode(library: Library): String = JSONObject()
        .put("version", 2)
        .put("books", JSONArray().apply { library.books.forEach { put(encodeBook(it)) } })
        .put("deleted", JSONObject().apply { library.deleted.forEach { (id, time) -> put(id, time) } })
        .putOpt("profile", library.profile?.let(::encodeProfile))
        .toString()

    fun decode(json: String): Library {
        val root = JSONObject(json)
        val array = root.getJSONArray("books")
        val deleted = root.optJSONObject("deleted") ?: JSONObject()
        return Library(
            books = List(array.length()) { decodeBook(array.getJSONObject(it)) },
            deleted = deleted.keys().asSequence().associateWith { deleted.getLong(it) },
            profile = root.optJSONObject("profile")?.let(::decodeProfile),
        )
    }

    private fun encodeProfile(profile: Profile) = JSONObject()
        .put("name", profile.name)
        .put("avatar", JSONObject().apply { profile.avatar.forEach { (key, value) -> put(key, value) } })
        .putOpt("photoId", profile.photoId)
        .put("usePhoto", profile.usePhoto)
        .put("updatedAt", profile.updatedAt)

    private fun decodeProfile(json: JSONObject): Profile {
        val avatar = json.optJSONObject("avatar") ?: JSONObject()
        return Profile(
            name = json.optString("name"),
            avatar = avatar.keys().asSequence().associateWith { avatar.getString(it) },
            photoId = json.optString("photoId").ifBlank { null },
            usePhoto = json.optBoolean("usePhoto"),
            updatedAt = json.optLong("updatedAt"),
        )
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
        .put("updatedAt", book.updatedAt)
        .put("ownCover", book.ownCover)
        .putOpt("readYear", book.readYear)
        .put(
            "comments",
            JSONArray().apply {
                book.comments.forEach {
                    put(
                        JSONObject()
                            .put("id", it.id)
                            .put("text", it.text)
                            .put("createdAt", it.createdAt)
                            .put("updatedAt", it.updatedAt)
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
            updatedAt = json.optLong("updatedAt", json.optLong("addedAt")),
            ownCover = json.optBoolean("ownCover", json.optString("coverPath").startsWith("my_covers/")),
            readYear = json.optInt("readYear").takeIf { it > 0 },
            comments = List(comments.length()) {
                val item = comments.getJSONObject(it)
                val created = item.optLong("createdAt")
                Comment(item.getString("id"), item.getString("text"), created, item.optLong("updatedAt", created))
            },
        )
    }
}
