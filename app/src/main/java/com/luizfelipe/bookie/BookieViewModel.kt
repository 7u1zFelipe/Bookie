package com.luizfelipe.bookie

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.BookStore
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.search.BookSearch
import com.luizfelipe.bookie.search.FoundBook
import com.luizfelipe.bookie.update.Release
import com.luizfelipe.bookie.update.Updater
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data object Failed : SearchState
    data class Results(val books: List<FoundBook>) : SearchState
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object CheckFailed : UpdateState
    data class Available(val release: Release, val downloadFailed: Boolean = false) : UpdateState
    data class Downloading(val release: Release, val progress: Float) : UpdateState
    data class Ready(val release: Release, val apk: File) : UpdateState
}

class BookieViewModel(application: Application) : AndroidViewModel(application) {
    private val store = BookStore(application)
    private val coverMutex = Mutex()
    val updater = Updater(application)

    val books: StateFlow<List<Book>?> = store.books

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _search = MutableStateFlow<SearchState>(SearchState.Idle)
    val search = _search.asStateFlow()
    private var searchJob: Job? = null

    private val _update = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val update = _update.asStateFlow()

    private val _updateDialogOpen = MutableStateFlow(false)
    val updateDialogOpen = _updateDialogOpen.asStateFlow()

    init {
        viewModelScope.launch {
            store.load()
            saveCovers()
        }
        checkForUpdate(silent = true)
    }

    // Estante

    fun coverModel(book: Book): Any? = store.coverFile(book) ?: book.coverUrl

    fun addFound(found: FoundBook): String {
        val book = Book(
            id = UUID.randomUUID().toString(),
            title = found.title,
            author = found.author,
            coverUrl = found.coverUrl,
            addedAt = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            store.add(book)
            saveCovers()
        }
        return book.id
    }

    fun addManual(title: String, author: String, cover: Uri?): String {
        val id = UUID.randomUUID().toString()
        viewModelScope.launch {
            store.add(
                Book(id = id, title = title.trim(), author = author.trim(), addedAt = System.currentTimeMillis())
            )
            if (cover != null) {
                try {
                    val path = store.importCover(cover)
                    store.update(id) { it.copy(coverPath = path) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Imagem ilegível: o livro fica com a capinha desenhada.
                }
            }
        }
        return id
    }

    fun updateBook(id: String, transform: (Book) -> Book) {
        viewModelScope.launch { store.update(id, transform) }
    }

    fun removeBook(id: String) {
        viewModelScope.launch { store.remove(id) }
    }

    fun saveComment(bookId: String, commentId: String?, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        updateBook(bookId) { book ->
            if (commentId == null) {
                val comment = Comment(UUID.randomUUID().toString(), clean, System.currentTimeMillis())
                book.copy(comments = listOf(comment) + book.comments)
            } else {
                book.copy(comments = book.comments.map { if (it.id == commentId) it.copy(text = clean) else it })
            }
        }
    }

    fun removeComment(bookId: String, commentId: String) =
        updateBook(bookId) { book -> book.copy(comments = book.comments.filterNot { it.id == commentId }) }

    private suspend fun saveCovers() = coverMutex.withLock { store.downloadMissingCovers() }

    // Busca

    fun setQuery(text: String) {
        if (text == _query.value) return
        _query.value = text
        startSearch(waitTyping = true)
    }

    fun retrySearch() = startSearch(waitTyping = false)

    fun clearSearch() = setQuery("")

    private fun startSearch(waitTyping: Boolean) {
        searchJob?.cancel()
        val wanted = _query.value.trim()
        if (wanted.length < 2) {
            _search.value = SearchState.Idle
            return
        }
        _search.value = SearchState.Loading
        searchJob = viewModelScope.launch {
            if (waitTyping) delay(450)
            try {
                BookSearch.search(wanted).collect { _search.value = SearchState.Results(it) }
            } catch (_: IOException) {
                _search.value = SearchState.Failed
            }
        }
    }

    // Atualizações

    fun openUpdateDialog() {
        _updateDialogOpen.value = true
        val state = _update.value
        if (state is UpdateState.Idle || state is UpdateState.UpToDate || state is UpdateState.CheckFailed) {
            checkForUpdate(silent = false)
        }
    }

    fun closeUpdateDialog() {
        _updateDialogOpen.value = false
    }

    /** Ao abrir o app a checagem é silenciosa: só aparece se houver versão nova. */
    fun checkForUpdate(silent: Boolean) {
        if (_update.value is UpdateState.Checking) return
        _update.value = UpdateState.Checking
        viewModelScope.launch {
            _update.value = try {
                val release = updater.check()
                if (release == null) {
                    UpdateState.UpToDate
                } else {
                    if (silent) _updateDialogOpen.value = true
                    UpdateState.Available(release)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UpdateState.CheckFailed
            }
        }
    }

    fun downloadUpdate() {
        val release = (_update.value as? UpdateState.Available)?.release ?: return
        _update.value = UpdateState.Downloading(release, 0f)
        viewModelScope.launch {
            _update.value = try {
                val apk = updater.download(release) { _update.value = UpdateState.Downloading(release, it) }
                UpdateState.Ready(release, apk)
            } catch (_: IOException) {
                UpdateState.Available(release, downloadFailed = true)
            }
        }
    }
}
