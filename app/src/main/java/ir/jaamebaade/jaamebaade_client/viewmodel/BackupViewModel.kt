package ir.jaamebaade.jaamebaade_client.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.database.AppDatabase
import ir.jaamebaade.jaamebaade_client.utility.DatabaseBackup
import ir.jaamebaade.jaamebaade_client.utility.DownloadStatus
import ir.jaamebaade.jaamebaade_client.utility.DownloadStatusManager
import ir.jaamebaade.jaamebaade_client.view.components.toast.ToastType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val backup: DatabaseBackup,
    private val downloadStatusManager: DownloadStatusManager,
) : ViewModel() {
    var busy by mutableStateOf(false)
        private set
    var restored by mutableStateOf(false)
        private set

    fun export(uri: Uri) = runOperation(false) {
        val temp = File.createTempFile("jaamesokhan-", ".json", context.cacheDir)
        try {
            temp.bufferedWriter().use(backup::export)
            val output = checkNotNull(context.contentResolver.openOutputStream(uri, "wt"))
            output.use { out -> temp.inputStream().use { it.copyTo(out) } }
        } finally { temp.delete() }
    }

    fun restore(uri: Uri) = runOperation(true) {
        val temp = File.createTempFile("jaamesokhan-", ".json", context.cacheDir)
        try {
            checkNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                temp.outputStream().use { input.copyTo(it) }
            }
            temp.bufferedReader().use(backup::restore)
            // Download status is also cached in SharedPreferences; reconcile it with restored rows.
            downloadStatusManager.replaceDownloadStatuses(
                database.poetDao().getAll().associate { it.id.toString() to (it.downloadStatus ?: DownloadStatus.Downloaded) }
            )
        } finally { temp.delete() }
    }

    private fun runOperation(isRestore: Boolean, operation: () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    check(downloadStatusManager.getAllDownloadStatuses().values.none { it == DownloadStatus.Downloading })
                    operation()
                }
                if (isRestore) restored = true
                else ToastManager.showToast(R.string.BACKUP_SUCCESS, ToastType.SUCCESS)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                ToastManager.showToast(R.string.BACKUP_FAILED, ToastType.ERROR)
            } finally { busy = false }
        }
    }
}
