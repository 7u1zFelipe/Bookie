package com.luizfelipe.bookie

import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.luizfelipe.bookie.avatar.Avatar
import com.luizfelipe.bookie.avatar.AvatarHistory
import com.luizfelipe.bookie.data.Book
import com.luizfelipe.bookie.data.BookStore
import com.luizfelipe.bookie.data.Comment
import com.luizfelipe.bookie.data.Profile
import com.luizfelipe.bookie.data.ReadingStatus
import com.luizfelipe.bookie.data.ShelfOrder
import com.luizfelipe.bookie.net.HttpStatusException
import com.luizfelipe.bookie.search.BookSearch
import com.luizfelipe.bookie.search.FoundBook
import com.luizfelipe.bookie.sync.Access
import com.luizfelipe.bookie.sync.Drive
import com.luizfelipe.bookie.sync.DriveSync
import com.luizfelipe.bookie.sync.GoogleAccount
import com.luizfelipe.bookie.update.Release
import com.luizfelipe.bookie.update.Updater
import java.io.File
import java.io.IOException
import java.time.Year
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data object Failed : SearchState
    data class Results(val books: List<FoundBook>) : SearchState
}

sealed interface SyncState {
    data object SignedOut : SyncState
    data class Syncing(val email: String) : SyncState
    data class Synced(val email: String) : SyncState
    data class NeedsConsent(val email: String) : SyncState
    data class Failed(val email: String, val refused: Boolean = false) : SyncState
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

    private val settings = application.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _order = MutableStateFlow(
        ShelfOrder.entries.find { it.name == settings.getString("order", null) } ?: ShelfOrder.ADDED
    )
    val order = _order.asStateFlow()
    val updater = Updater(application)

    val books: StateFlow<List<Book>?> = store.library
        .map { it?.books }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val profile: StateFlow<Profile?> = store.library
        .map { it?.profile }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val avatarHistory = AvatarHistory()
    val canUndoAvatar: StateFlow<Boolean> = avatarHistory.steps
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Se a bonequinha está aberta na tela. */
    private val editingAvatar = MutableStateFlow(false)

    private val account = GoogleAccount(application)
    private val syncMutex = Mutex()

    private val _sync = MutableStateFlow<SyncState>(
        account.email?.let { SyncState.Syncing(it) } ?: SyncState.SignedOut
    )
    val sync = _sync.asStateFlow()

    /** Tela de permissão do Google que a interface precisa abrir. */
    private val _consent = MutableStateFlow<PendingIntent?>(null)
    val consent = _consent.asStateFlow()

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
            launch { saveCovers() }
            account.email?.let { syncNow(it, askConsent = false) }
        }
        viewModelScope.launch {
            store.edits.collectLatest {
                delay(2_000)
                // Cada toque na bonequinha é uma edição: espera a pessoa sair dela ou parar um pouco.
                withTimeoutOrNull(28_000) { editingAvatar.first { !it } }
                // Em outra corrotina, para uma nova edição não cortar um envio no meio.
                viewModelScope.launch { account.email?.let { syncNow(it, askConsent = false) } }
            }
        }
        checkForUpdate(silent = true)
    }

    // Estante

    fun coverModel(book: Book): Any? = store.coverFile(book) ?: book.coverUrl

    /** Só a capa que já está no aparelho, sem recorrer à internet. */
    fun savedCover(book: Book): File? = store.coverFile(book)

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
                    store.update(id) { it.copy(coverPath = path, ownCover = true) }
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

    fun setStatus(id: String, status: ReadingStatus) =
        updateBook(id) { it.withStatus(status, Year.now().value) }

    fun setOrder(order: ShelfOrder) {
        _order.value = order
        settings.edit { putString("order", order.name) }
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
                book.copy(comments = book.comments.map { 
                    if (it.id == commentId) it.copy(text = clean, updatedAt = System.currentTimeMillis()) else it
                 })
            }
        }
    }

    fun removeComment(bookId: String, commentId: String) {
        viewModelScope.launch { store.removeComment(bookId, commentId) }
    }

    private suspend fun saveCovers() = coverMutex.withLock { store.downloadMissingCovers() }

    // Conta

    fun profilePhoto(profile: Profile?): File? =
        profile?.photoId?.takeIf { profile.usePhoto }?.let(store::ownImage)

    fun hasPhoto(profile: Profile?): Boolean = profile?.photoId?.let { store.ownImage(it).exists() } == true

    fun updateProfile(transform: (Profile) -> Profile) {
        viewModelScope.launch { store.updateProfile(transform) }
    }

    /** Salva na hora, sem mexer na escolha entre foto e bonequinha. */
    fun editAvatar(transform: (Avatar) -> Avatar) = updateProfile { avatarHistory.edit(it, transform) }

    fun undoAvatar() = updateProfile(avatarHistory::undo)

    fun setEditingAvatar(editing: Boolean) {
        editingAvatar.value = editing
    }

    fun setPhoto(uri: Uri) {
        viewModelScope.launch {
            try {
                store.importProfilePhoto(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Bookie", "Foto ilegível", e)
            }
        }
    }

    fun signIn(email: String) {
        viewModelScope.launch { syncNow(email, askConsent = true) }
    }

    fun consentOpened() {
        _consent.value = null
    }

    fun consentFinished(granted: Boolean) {
        val email = (_sync.value as? SyncState.NeedsConsent)?.email ?: return
        if (granted) {
            viewModelScope.launch { syncNow(email, askConsent = false) }
        } else if (account.email == null) {
            _sync.value = SyncState.SignedOut
        }
    }

    /** Sai da conta sem apagar nada, nem no aparelho nem no Drive. */
    fun signOut() {
        account.email = null
        _sync.value = SyncState.SignedOut
    }

    private suspend fun syncNow(email: String, askConsent: Boolean) {
        syncMutex.withLock {
            _sync.value = SyncState.Syncing(email)
            val result = try {
                when (val access = account.authorize(email)) {
                    is Access.Consent -> {
                        if (askConsent) _consent.value = access.intent
                        SyncState.NeedsConsent(email)
                    }
                    is Access.Granted -> {
                        account.email = email
                        try {
                            DriveSync(Drive(access.token), store).run()
                        } catch (e: HttpStatusException) {
                            // Token vencido: descarta e tenta uma única vez com um novo.
                            if (e.code != 401) throw e
                            account.forgetToken(access.token)
                            val renewed = account.authorize(email) as? Access.Granted ?: throw e
                            DriveSync(Drive(renewed.token), store).run()
                        }
                        SyncState.Synced(email)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ApiException) {
                Log.w("Bookie", "Login recusado", e)
                // Sem internet é passageiro; o resto indica que o Google recusou o app.
                if (e.statusCode == CommonStatusCodes.NETWORK_ERROR) SyncState.Failed(email)
                else SyncState.Failed(email, refused = true)
            } catch (e: Exception) {
                Log.w("Bookie", "Falha ao sincronizar", e)
                SyncState.Failed(email, refused = (e as? HttpStatusException)?.code == 403)
            }
            // A pessoa pode ter saído da conta enquanto sincronizava.
            if (_sync.value is SyncState.Syncing) _sync.value = result
        }
        viewModelScope.launch { saveCovers() }
    }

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
