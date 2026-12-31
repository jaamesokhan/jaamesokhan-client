package ir.jaamebaade.jaamebaade_client.view.components.setting

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.viewmodel.BackupViewModel

@Composable
fun BackupSettings(viewModel: BackupViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<Uri?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
        it?.let(viewModel::export)
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected = it }
    Column {
        TextButton(
            enabled = !viewModel.busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = { export.launch("jaamesokhan-backup.json") },
        ) { Text(stringResource(R.string.BACKUP_EXPORT)) }
        TextButton(
            enabled = !viewModel.busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = { restore.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
        ) { Text(stringResource(R.string.BACKUP_RESTORE)) }
        if (viewModel.busy) CircularProgressIndicator()
    }
    selected?.let { uri ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(stringResource(R.string.BACKUP_RESTORE)) },
            text = { Text(stringResource(R.string.BACKUP_CONFIRM)) },
            confirmButton = {
                Button(onClick = { selected = null; viewModel.restore(uri) }) {
                    Text(stringResource(R.string.BACKUP_RESTORE))
                }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text(stringResource(android.R.string.cancel)) } },
        )
    }
    if (viewModel.restored) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.BACKUP_SUCCESS)) },
            text = { Text(stringResource(R.string.BACKUP_RESTART)) },
            confirmButton = {
                Button(onClick = { (context as? Activity)?.finish() }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        )
    }
}
