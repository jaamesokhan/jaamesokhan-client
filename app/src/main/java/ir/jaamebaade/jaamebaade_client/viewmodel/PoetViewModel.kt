package ir.jaamebaade.jaamebaade_client.viewmodel


import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.api.JaameSokhanApiClient
import ir.jaamebaade.jaamebaade_client.datamanager.PoetDataManager
import ir.jaamebaade.jaamebaade_client.model.Poet
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.repository.CategoryRepository
import ir.jaamebaade.jaamebaade_client.repository.PoemRepository
import ir.jaamebaade.jaamebaade_client.repository.PoetRepository
import ir.jaamebaade.jaamebaade_client.repository.VerseRepository
import ir.jaamebaade.jaamebaade_client.utility.DownloadStatus
import ir.jaamebaade.jaamebaade_client.utility.importCategoryData
import ir.jaamebaade.jaamebaade_client.utility.importPoemData
import ir.jaamebaade.jaamebaade_client.utility.importVerseData
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class PoetViewModel @Inject constructor(
    private val poetDataManager: PoetDataManager,
    private val jaameSokhanApiClient: JaameSokhanApiClient,
    @param:ApplicationContext private val context: Context,
    private val categoryRepository: CategoryRepository,
    private val poetRepository: PoetRepository,
    private val poemRepository: PoemRepository,
    private val verseRepository: VerseRepository,
) : ViewModel() {
    var poets by mutableStateOf<List<Poet>>(emptyList())
        private set

    var poetFetchStatus by mutableStateOf(Status.NOT_STARTED)
        private set

    var currentPage by mutableIntStateOf(0)
        private set

    private val pageSize = 20

    var searchQuery by mutableStateOf("")
        private set

    private var searchJob: Job? = null

    // Map to hold the download status for each poet
    val downloadStatus = mutableStateMapOf<String, DownloadStatus>()

    init {
        fetchPoets()
        loadSavedStatuses()

    }

    private fun loadSavedStatuses() {
        val statuses = poetDataManager.getAllDownloadStatuses()
        downloadStatus.putAll(statuses)

    }

    private fun fetchPoets(debounce: Boolean = false) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                poetFetchStatus = Status.LOADING
                if (debounce) delay(500)
                val response = checkNotNull(jaameSokhanApiClient.getPoets(currentPage, pageSize, searchQuery))
                poets = (poets + response).distinctBy { it.id }
                currentPage++
                poetFetchStatus = Status.SUCCESS
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                poetFetchStatus = Status.FAILED
            }
        }
    }

    fun loadMorePoets() {
        if (poetFetchStatus != Status.LOADING) {
            fetchPoets()
        }
    }

    suspend fun getPoetCategoryId(poetId: Int): Int {
        return withContext(Dispatchers.IO) {
            categoryRepository.getPoetCategoryId(poetId)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        currentPage = 0
        poets = emptyList()
        fetchPoets(debounce = query.isNotEmpty())
    }

    suspend fun importPoetData(poet: Poet, targetDir: File) {
        val id = poet.id.toString()
        if (downloadStatus[id] == DownloadStatus.Downloading) return
        if (downloadStatus[id] == DownloadStatus.Downloaded) {
            Toast.makeText(
                context,
                context.getString(R.string.ALREADY_DOWNLOADED), Toast.LENGTH_SHORT
            ).show()
            return
        }
        downloadStatus[id] = DownloadStatus.Downloading
        withContext(Dispatchers.IO) {
            downloadAndExtractPoet(id, targetDir, {
                try {
                    insertDownloadedPoet(poet.also {
                        it.downloadStatus = DownloadStatus.Downloading
                    })
                    var dir = targetDir.path + "/poet_$id" + "/category_$id.csv"
                    importCategoryData(dir, categoryRepository)
                    dir = targetDir.path + "/poet_$id" + "/poems_$id.csv"
                    importPoemData(dir, poemRepository)
                    dir = targetDir.path + "/poet_$id" + "/verses_$id.csv"
                    importVerseData(dir, verseRepository)
                    poetRepository.updatePoetDownloadStatus(poet.also {
                        it.downloadStatus = DownloadStatus.Downloaded
                    })
                    downloadStatus[id] = DownloadStatus.Downloaded
                } catch (e: Exception) {
                    e.printStackTrace()
                    deletePoet(poet)
                    downloadStatus[id] = DownloadStatus.Failed
                }
                poetDataManager.saveDownloadStatus(id, downloadStatus[id]!!)
            }, {})
        }

        // FIXME this toast will only be shown if the user stays in the download-screen
        withContext(Dispatchers.Main) {
            if (downloadStatus[id] == DownloadStatus.Failed) {
                Toast.makeText(
                    context,
                    context.getString(R.string.DOWNLOAD_FAILED), Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun downloadAndExtractPoet(
        id: String,
        targetDirectory: File,
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        try {
            val response = jaameSokhanApiClient.downloadPoet(id)
            if (response.isSuccessful) {
                checkNotNull(response.body()).let { body ->
                    val zipFile = File(targetDirectory, "poet_$id.zip")
                    poetDataManager.saveFile(body, zipFile)
                    val extractDir = File(targetDirectory, "poet_$id")
                    poetDataManager.extractZipFile(zipFile, extractDir)
                    zipFile.delete() // Clean up ZIP file after extraction
                    onSuccess()
                }
            } else {
                downloadStatus[id] = DownloadStatus.Failed
            }
        } catch (e: Exception) {
            e.printStackTrace()
            downloadStatus[id] = DownloadStatus.Failed
            onFailure()
        }
    }


    private fun insertDownloadedPoet(poet: Poet) {
        poetRepository.insertPoet(poet)
    }

    private fun deletePoet(poet: Poet) {
        poetRepository.deletePoet(poet)
    }

}