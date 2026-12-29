package com.fynks.linked.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fynks.linked.core.HtmlExporter
import com.fynks.linked.core.LinkCanonicalizer
import com.fynks.linked.core.LinkDraft
import com.fynks.linked.core.PageMetadataFetcher
import com.fynks.linked.core.SaveResult
import com.fynks.linked.core.SavedLink
import com.fynks.linked.data.LinkStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

enum class LinkedScreen {
    LINKS,
    TOOLS
}

/** A snackbar message with an optional one-shot action. */
data class LinkedMessage(
    val text: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null
)

data class LinkedUiState(
    val links: List<SavedLink> = emptyList(),
    val screen: LinkedScreen = LinkedScreen.LINKS,
    val searchVisible: Boolean = false,
    val query: String = "",
    val addDialogVisible: Boolean = false,
    val deleteDialogVisible: Boolean = false,
    val linkPendingDeletion: SavedLink? = null,
    val exportInProgress: Boolean = false
) {
    val visibleLinks: List<SavedLink>
        get() {
            val needle = query.trim()
            if (needle.isEmpty()) return links
            return links.filter {
                it.title.contains(needle, ignoreCase = true) ||
                    it.url.contains(needle, ignoreCase = true) ||
                    it.description.contains(needle, ignoreCase = true) ||
                    it.siteName.contains(needle, ignoreCase = true)
            }
        }
}

/** Owns all link state and serializes writes so rapid shares cannot race each other. */
class LinkedViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LinkStore(application)
    private val mutex = Mutex()
    private val metadataSemaphore = Semaphore(2)
    private val metadataFetcher: PageMetadataFetcher by lazy { PageMetadataFetcher() }

    private val _uiState = MutableStateFlow(LinkedUiState())
    val uiState: StateFlow<LinkedUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<LinkedMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<LinkedMessage> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            mutex.withLock { reloadLocked() }
        }
    }

    /** Called only for a new share intent, not on every activity recreation. */
    fun onIntent(intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_VIEW) return
        val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString() ?: intent.dataString
        if (text == null) {
            showMessage("Share a valid http or https link")
            return
        }
        val title = intent.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString()
        saveDraft(LinkCanonicalizer.fromShared(text, title), fromShare = true)
    }

    fun addLink(url: String, title: String) {
        saveDraft(LinkCanonicalizer.fromShared(url, title))
    }

    private fun saveDraft(draft: LinkDraft?, fromShare: Boolean = false) {
        viewModelScope.launch {
            val savedLink = mutex.withLock {
                val result = withContext(Dispatchers.IO) {
                    if (draft == null) SaveResult.INVALID else store.add(draft)
                }
                val links = withContext(Dispatchers.IO) { store.all() }
                _uiState.update { current ->
                    current.copy(
                        links = links,
                        screen = LinkedScreen.LINKS,
                        searchVisible = if (fromShare) false else current.searchVisible,
                        query = if (fromShare) "" else current.query,
                        addDialogVisible = false
                    )
                }
                _messages.emit(
                    LinkedMessage(
                        when (result) {
                            SaveResult.SAVED -> "Link saved"
                            SaveResult.DUPLICATE -> "Already saved"
                            SaveResult.INVALID -> "Enter a valid http or https link"
                            SaveResult.ERROR -> "Could not save link"
                        }
                    )
                )
                if (result == SaveResult.SAVED && draft != null) {
                    val canonical = LinkCanonicalizer.normalize(draft.url)
                    links.firstOrNull { it.canonicalUrl == canonical }
                } else {
                    null
                }
            }
            if (savedLink != null) fetchMetadata(savedLink)
        }
    }

    /** Network work stays outside the write mutex. Only two requests run at once. */
    private suspend fun fetchMetadata(link: SavedLink) {
        metadataSemaphore.withPermit {
            val metadata = withContext(Dispatchers.IO) {
                try {
                    metadataFetcher.fetch(link.url)
                } catch (_: Exception) {
                    null
                }
            }
            if (metadata != null) {
                mutex.withLock {
                    val updated = withContext(Dispatchers.IO) {
                        store.updateMetadata(link.id, metadata)
                    }
                    if (updated) {
                        val links = withContext(Dispatchers.IO) { store.all() }
                        _uiState.update { it.copy(links = links) }
                    }
                }
            }
        }
    }

    fun requestDeleteLink(link: SavedLink) {
        _uiState.update { it.copy(linkPendingDeletion = link) }
    }

    fun dismissDeleteLink() {
        _uiState.update { it.copy(linkPendingDeletion = null) }
    }

    fun removeLink(id: String) {
        viewModelScope.launch {
            mutex.withLock {
                val linkToRestore = _uiState.value.links.firstOrNull { it.id == id }
                val removed = withContext(Dispatchers.IO) { store.remove(id) }
                val links = withContext(Dispatchers.IO) { store.all() }
                _uiState.update {
                    it.copy(
                        links = links,
                        linkPendingDeletion = if (it.linkPendingDeletion?.id == id) {
                            null
                        } else {
                            it.linkPendingDeletion
                        }
                    )
                }
                if (removed && linkToRestore != null) {
                    val restoredLink = linkToRestore
                    _messages.emit(
                        LinkedMessage(
                            text = "Link removed",
                            actionLabel = "Undo",
                            action = { undoRemove(restoredLink) }
                        )
                    )
                } else {
                    _messages.emit(
                        LinkedMessage(if (removed) "Link removed" else "Could not remove link")
                    )
                }
            }
        }
    }

    fun undoRemove(link: SavedLink) {
        viewModelScope.launch {
            mutex.withLock {
                val restored = withContext(Dispatchers.IO) { store.restore(link) }
                val links = withContext(Dispatchers.IO) { store.all() }
                _uiState.update { it.copy(links = links) }
                _messages.emit(
                    LinkedMessage(if (restored) "Link restored" else "Could not restore link")
                )
            }
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            mutex.withLock {
                val cleared = withContext(Dispatchers.IO) { store.clear() }
                val links = withContext(Dispatchers.IO) { store.all() }
                _uiState.update {
                    it.copy(
                        links = links,
                        deleteDialogVisible = false,
                        linkPendingDeletion = null,
                        query = "",
                        searchVisible = false
                    )
                }
                _messages.emit(
                    LinkedMessage(if (cleared) "All links deleted" else "Could not delete links")
                )
            }
        }
    }

    fun exportTo(uri: Uri) {
        if (_uiState.value.exportInProgress) return
        _uiState.update { it.copy(exportInProgress = true) }
        viewModelScope.launch {
            mutex.withLock {
                try {
                    withContext(Dispatchers.IO) {
                        val html = HtmlExporter.export(store.all())
                        val output = getApplication<Application>().contentResolver
                            .openOutputStream(uri, "w")
                            ?: error("No output stream")
                        output.use { it.write(html.toByteArray(Charsets.UTF_8)) }
                    }
                    _messages.emit(LinkedMessage("HTML exported"))
                } catch (_: Exception) {
                    _messages.emit(LinkedMessage("Could not export links"))
                } finally {
                    _uiState.update { it.copy(exportInProgress = false) }
                }
            }
        }
    }

    fun showMessage(message: String) {
        viewModelScope.launch { _messages.emit(LinkedMessage(message)) }
    }

    fun setScreen(screen: LinkedScreen) {
        _uiState.update {
            it.copy(
                screen = screen,
                searchVisible = false,
                query = "",
                linkPendingDeletion = null
            )
        }
    }

    fun setSearchVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                searchVisible = visible,
                query = if (visible) it.query else ""
            )
        }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun setAddDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(addDialogVisible = visible) }
    }

    fun setDeleteDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(deleteDialogVisible = visible) }
    }

    private suspend fun reloadLocked() {
        val links = withContext(Dispatchers.IO) { store.all() }
        _uiState.update { it.copy(links = links) }
    }
}
