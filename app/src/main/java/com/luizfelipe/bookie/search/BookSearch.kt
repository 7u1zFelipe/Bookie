package com.luizfelipe.bookie.search

import com.luizfelipe.bookie.net.Http
import java.io.IOException
import java.net.URLEncoder
import java.text.Normalizer
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONException
import org.json.JSONObject

data class FoundBook(
    val title: String,
    val author: String,
    val thumbUrl: String?,
    val coverUrl: String?,
    val year: String?,
) {
    /** Mesmo livro em fontes ou edições repetidas gera a mesma chave. */
    val key: String get() = bookKey(title, author)
}

fun normalize(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()

fun bookKey(title: String, author: String): String {
    val firstAuthor = author.split(",", "&", ";").first()
    return normalize(title) + "|" + normalize(firstAuthor).substringAfterLast(" ")
}

/**
 * Procura na loja de livros da Apple no Brasil, que tem os títulos em português com
 * capas boas, e no Open Library, que cobre edições mais raras. Nenhuma pede chave.
 */
object BookSearch {

    /**
     * Emite logo quando a primeira fonte já traz o título exato e depois só acrescenta
     * itens no fim, para a lista não se mexer embaixo do dedo.
     */
    fun search(query: String): Flow<List<FoundBook>> = flow {
        coroutineScope {
            val appleCall = async { fetch { parseApple(Http.getText(appleUrl(query))) } }
            val openLibraryCall = async { fetch { parseOpenLibrary(Http.getText(openLibraryUrl(query))) } }

            val apple = appleCall.await()
            val first = rank(query, apple.orEmpty())
            if (first.firstOrNull()?.let { isExact(query, it) } == true) {
                emit(first)
                val known = first.map { it.key }.toSet()
                val extra = rank(query, openLibraryCall.await().orEmpty()).filterNot { it.key in known }
                if (extra.isNotEmpty()) emit(first + extra)
            } else {
                val openLibrary = openLibraryCall.await()
                if (apple == null && openLibrary == null) throw IOException("Nenhuma fonte respondeu")
                emit(rank(query, apple.orEmpty() + openLibrary.orEmpty()))
            }
        }
    }

    /** Nulo quando a fonte falhou, para a outra poder responder sozinha. */
    private suspend fun fetch(block: suspend () -> List<FoundBook>): List<FoundBook>? =
        withTimeoutOrNull(10_000) {
            try {
                block()
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            }
        }

    private fun encode(text: String) = URLEncoder.encode(text, "UTF-8")

    private fun appleUrl(query: String) =
        "https://itunes.apple.com/search?term=${encode(query)}&media=ebook&entity=ebook&country=br&limit=25"

    private fun openLibraryUrl(query: String) =
        "https://openlibrary.org/search.json?q=${encode(query)}&lang=pt&limit=20" +
            "&fields=title,author_name,cover_i,first_publish_year,editions,editions.title,editions.cover_i"

    fun parseApple(json: String): List<FoundBook> {
        val results = JSONObject(json).getJSONArray("results")
        return (0 until results.length()).mapNotNull { index ->
            val item = results.getJSONObject(index)
            val title = item.optString("trackName").trim()
            if (title.isEmpty()) return@mapNotNull null
            val art = item.optString("artworkUrl100").ifBlank { null }
            FoundBook(
                title = title,
                author = item.optString("artistName").trim(),
                thumbUrl = art?.replace("100x100bb", "300x300bb"),
                coverUrl = art?.replace("100x100bb", "900x900bb"),
                year = item.optString("releaseDate").take(4).ifBlank { null },
            )
        }
    }

    fun parseOpenLibrary(json: String): List<FoundBook> {
        val docs = JSONObject(json).getJSONArray("docs")
        return (0 until docs.length()).mapNotNull { index ->
            val work = docs.getJSONObject(index)
            // A edição é a que combina com a busca; a obra pode estar em outra língua.
            val edition = work.optJSONObject("editions")?.optJSONArray("docs")?.optJSONObject(0)
            val title = (edition?.optString("title").orEmpty().ifBlank { work.optString("title") }).trim()
            if (title.isEmpty()) return@mapNotNull null
            val cover = (edition?.optLong("cover_i") ?: 0L).takeIf { it > 0 }
                ?: work.optLong("cover_i").takeIf { it > 0 }
            FoundBook(
                title = title,
                author = work.optJSONArray("author_name")?.optString(0).orEmpty().trim(),
                thumbUrl = cover?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" },
                coverUrl = cover?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" },
                year = work.optInt("first_publish_year").takeIf { it > 0 }?.toString(),
            )
        }
    }

    fun isExact(query: String, book: FoundBook): Boolean {
        val wanted = normalize(query)
        val title = normalize(book.title)
        return book.coverUrl != null && (title == wanted || "$title ${normalize(book.author)}" == wanted)
    }

    /** Títulos mais parecidos primeiro; entre iguais, os que têm capa e a ordem da fonte. */
    fun rank(query: String, books: List<FoundBook>): List<FoundBook> {
        val wanted = normalize(query)
        val words = wanted.split(" ").filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()

        fun matched(book: FoundBook): Double {
            val candidates = normalize("${book.title} ${book.author}").split(" ")
            return words.count { word -> candidates.any { it.startsWith(word) } }.toDouble() / words.size
        }

        fun score(book: FoundBook): Double {
            val title = normalize(book.title)
            val everything = "$title ${normalize(book.author)}"
            var score = 10.0 * matched(book)
            if (title == wanted || everything == wanted) {
                score += 20
            } else if (title.startsWith(wanted)) {
                score += 10
            } else if (wanted in title) {
                score += 5
            }
            if (book.coverUrl != null) score += 8
            if (book.author.isBlank()) score -= 4
            return score
        }

        // Achou o título exato: dispensa os que só têm uma ou outra palavra em comum.
        // Sem título exato pode ser erro de digitação, então mostra tudo.
        val relevant = if (books.any { isExact(query, it) }) books.filter { matched(it) > 0.5 } else books

        return relevant
            .map { it to score(it) }
            .sortedByDescending { it.second }
            .map { it.first }
            .distinctBy { it.key }
    }
}
