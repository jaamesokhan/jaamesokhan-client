package ir.jaamebaade.jaamebaade_client.viewmodel

import AudioSyncResponse
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.jaamebaade.jaamebaade_client.api.JaameSokhanApiClient
import ir.jaamebaade.jaamebaade_client.api.SyncAudioClient
import ir.jaamebaade.jaamebaade_client.api.response.AudioData
import ir.jaamebaade.jaamebaade_client.model.Category
import ir.jaamebaade.jaamebaade_client.model.CharSpan
import ir.jaamebaade.jaamebaade_client.model.Highlight
import ir.jaamebaade.jaamebaade_client.model.HistoryRecord
import ir.jaamebaade.jaamebaade_client.model.Pair
import ir.jaamebaade.jaamebaade_client.model.Poem
import ir.jaamebaade.jaamebaade_client.model.PoemWithPoet
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.model.VersePoemCategoriesPoet
import ir.jaamebaade.jaamebaade_client.model.VerseWithHighlights
import ir.jaamebaade.jaamebaade_client.repository.BookmarkRepository
import ir.jaamebaade.jaamebaade_client.repository.CategoryRepository
import ir.jaamebaade.jaamebaade_client.repository.HighlightRepository
import ir.jaamebaade.jaamebaade_client.repository.HistoryRepository
import ir.jaamebaade.jaamebaade_client.repository.PoemRepository
import ir.jaamebaade.jaamebaade_client.utility.SharedPrefManager
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = PoemViewModel.VerseViewModelFactory::class)
class PoemViewModel @AssistedInject constructor(
    @Assisted("poemId") val poemId: Int,
    @Assisted("poetId") val poetId: Int,
    private val highlightRepository: HighlightRepository,
    private val poemRepository: PoemRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val jaameSokhanApiClient: JaameSokhanApiClient,
    private val syncAudioClient: SyncAudioClient,
    private val historyRepository: HistoryRepository,
    private val categoryRepository: CategoryRepository,
    private val sharedPrefManager: SharedPrefManager
) : ViewModel() {

    private val _verses = MutableStateFlow<List<VerseWithHighlights>>(emptyList())
    val verses: StateFlow<List<VerseWithHighlights>> = _verses

    private var _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked

    private val _pendingSaveMomentBookmarkId = MutableStateFlow<Int?>(null)
    val pendingSaveMomentBookmarkId: StateFlow<Int?> = _pendingSaveMomentBookmarkId

    private val _urls = MutableStateFlow<List<AudioData>>(emptyList())
    val urls: StateFlow<List<AudioData>> = _urls

    private val _audioSyncInfo = MutableStateFlow<AudioSyncResponse?>(null)
    val audioSyncInfo: StateFlow<AudioSyncResponse?> = _audioSyncInfo

    var syncInfoFetchStatus by mutableStateOf(Status.NOT_STARTED)
        private set

    var showHintForHighlight by mutableStateOf(false)
        private set

    private var lastVisitedPoemId: Int? = null


    fun share(verses: List<VerseWithHighlights>, poemPathText: String?, context: Context) {
        val textToShare = buildString {
            append(verses.joinToString("\n") { it.verse.text })
            if (!poemPathText.isNullOrBlank()) {
                append("\n\n")
                append(poemPathText)
            }
        }
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, textToShare)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, null)
        context.startActivity(shareIntent)
    }

    @AssistedFactory
    interface VerseViewModelFactory {
        fun create(
            @Assisted("poemId") poemId: Int,
            @Assisted("poetId") poetId: Int,
        ): PoemViewModel
    }


    init {
        showHintForHighlight = sharedPrefManager.getShowHintForHighlight()
        fetchPoemVerses()
        fetchIsBookmarked()
    }
    fun onHighlightHintDismissed() {
        showHintForHighlight = false
        sharedPrefManager.setShowHintForHighlight(false)
    }
    fun fetchRecitationsForPoem(onSuccess: () -> Unit, onFailure: () -> Unit) {
        viewModelScope.launch {
            _urls.value = jaameSokhanApiClient.getAllRecitations(
                poemId = poemId,
                onSuccess = onSuccess,
                onFailure = onFailure
            )
        }
    }

    private fun fetchIsBookmarked() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val isBookmarked = bookmarkRepository.isPoemBookmarked(poemId)
                _isBookmarked.value = isBookmarked
            }
        }
    }

    private val highlightLock = Mutex()

    private fun editHighlights(action: suspend () -> Unit) {
        viewModelScope.launch { highlightLock.withLock { action() } }
    }

    fun fetchPoemVerses() {
        editHighlights {
            withContext(Dispatchers.IO) {
                val verses = highlightRepository.loadPoem(poemId)
                _verses.value = verses
            }
        }
    }

    fun highlight(selection: Map<Long, CharSpan>, color: Int, onCommitted: (List<Highlight>) -> Unit) {
        val group = UUID.randomUUID().toString()
        val rows = selection.filterValues { it.start < it.end }.map { (verseId, span) ->
            Highlight(verseId = verseId, startIndex = span.start, endIndex = span.end,
                color = color, groupId = group)
        }
        if (rows.isEmpty()) return
        editHighlights {
            val updated = withContext(Dispatchers.IO) { highlightRepository.saveSelection(poemId, rows) }
            _verses.value = updated
            onCommitted(updated.flatMap { it.highlights }.filter { it.groupId == group })
        }
    }

    /** Updates [highlights] (all rows belonging to one logical multi-verse highlight) to [color]. */
    fun updateHighlightColor(highlights: List<Highlight>, color: Int, onDone: (List<Highlight>) -> Unit) {
        if (highlights.isEmpty()) return
        editHighlights {
            val recolored = highlights.map { it.copy(color = color) }
            withContext(Dispatchers.IO) {
                highlightRepository.updateHighlights(recolored)
            }
            val recoloredById = recolored.associateBy { it.id }
            _verses.value = _verses.value.map { verseWithHighlights ->
                verseWithHighlights.copy(
                    highlights = verseWithHighlights.highlights.map { recoloredById[it.id] ?: it }
                )
            }
            onDone(recolored)
        }
    }

    /** Deletes all rows belonging to one logical multi-verse highlight. */
    fun removeHighlights(highlights: List<Highlight>, onDone: () -> Unit) {
        if (highlights.isEmpty()) return
        editHighlights {
            withContext(Dispatchers.IO) {
                highlightRepository.deleteHighlights(highlights)
            }
            val removedIds = highlights.map { it.id }.toSet()
            _verses.value = _verses.value.map { verseWithHighlights ->
                verseWithHighlights.copy(
                    highlights = verseWithHighlights.highlights.filterNot { it.id in removedIds }
                )
            }
            onDone()
        }
    }

    fun onBookmarkClicked() {
        viewModelScope.launch {
            if (_isBookmarked.value) {
                removeBookmark()
                _isBookmarked.value = false
            } else {
                val bookmarkId = addBookmark()
                _isBookmarked.value = true
                _pendingSaveMomentBookmarkId.value = bookmarkId
            }
        }
    }

    fun dismissSaveMoment() {
        _pendingSaveMomentBookmarkId.value = null
    }

    private suspend fun removeBookmark() {
        withContext(Dispatchers.IO) {
            bookmarkRepository.removeBookmark(poemId)
        }
    }

    private suspend fun addBookmark(): Int {
        return withContext(Dispatchers.IO) {
            bookmarkRepository.insertBookmark(poemId)
        }
    }

    suspend fun getPoemTitle(id: Int): String {
        val res = withContext(Dispatchers.IO) {
            poemRepository.getPoemById(id).title
        }
        return res
    }

    suspend fun getCategoryIdByPoemId(poemId: Int): Int {
        return withContext(Dispatchers.IO) { poemRepository.getCategoryIdByPoemId(poemId) }
    }

    suspend fun getFirstAndLastWithCategoryId(categoryId: Int): Pair {
        return withContext(Dispatchers.IO) { poemRepository.getFirstAndLastWithCategoryId(categoryId) }
    }

    fun fetchAudioSyncInfo(syncXmlUrl: String?, onSuccess: () -> Unit, onFailure: () -> Unit) {
        if (syncXmlUrl == null) return
        viewModelScope.launch {
            syncInfoFetchStatus = Status.LOADING
            _audioSyncInfo.value = syncAudioClient.getAudioSyncInfo(
                syncXmlUrl,
                {
                    syncInfoFetchStatus = Status.SUCCESS
                    onSuccess()
                },
                {
                    syncInfoFetchStatus = Status.FAILED
                    onFailure()
                })
        }
    }

    suspend fun onPoemVisited(poemId: Int) {
        // Check if the poem being visited is different from the last visited one
        withContext(Dispatchers.IO) {
            if (lastVisitedPoemId != poemId) {
                // Save the poem visit to history
                val historyRecord = HistoryRecord(
                    poemId = poemId,
                    timestamp = System.currentTimeMillis()
                )
                historyRepository.insertHistoryItem(historyRecord)
                lastVisitedPoemId = poemId
            }
        }
    }

    suspend fun getPoemPath(poemId: Int): VersePoemCategoriesPoet {
        val res = withContext(Dispatchers.IO) {

            val poemWithPoet = fetchPoemWithPoet(poemId)!!
            VersePoemCategoriesPoet(
                verse = null,
                poem = poemWithPoet.poem,
                poet = poemWithPoet.poet,
                categories = fetchAllCategories(poemWithPoet.poem),
            )
        }


        return res
    }

    private suspend fun fetchAllCategories(poem: Poem): List<Category> {
        return withContext(Dispatchers.IO) {
            categoryRepository.getAllParentsOfCategoryId(poem.categoryId)
        }
    }

    private suspend fun fetchPoemWithPoet(poemId: Int): PoemWithPoet? {
        return withContext(Dispatchers.IO) {
            try {
                poemRepository.getPoemWithPoet(poemId)
            } catch (e: Exception) {
                null
            }
        }
    }

}
