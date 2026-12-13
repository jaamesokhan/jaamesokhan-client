package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.api.response.AudioData
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.view.components.setting.CustomRadioButton
import ir.jaamebaade.jaamebaade_client.view.components.toast.ToastType
import ir.jaamebaade.jaamebaade_client.viewmodel.AppNavHostViewModel
import ir.jaamebaade.jaamebaade_client.viewmodel.PoemViewModel
import ir.jaamebaade.jaamebaade_client.viewmodel.ToastManager

@Composable
fun AudioListItems(
    viewModel: PoemViewModel,
    appNavHostViewModel: AppNavHostViewModel,
    onDismiss: () -> Unit
) {
    val audioDataList = viewModel.urls.collectAsState().value
    var fetchStatus by remember { mutableStateOf(Status.NOT_STARTED) }
    val mediaPlayer = appNavHostViewModel.mediaPlayer
    val selectedAudio = appNavHostViewModel.selectedAudioData
    val onClick: (AudioData) -> Unit =
        {
            appNavHostViewModel.onPlaybackError()
            mediaPlayer.reset()
            onDismiss()
            appNavHostViewModel.setSelectedAudioDate(it)
            appNavHostViewModel.changePlayStatus(Status.LOADING)
            viewModel.fetchAudioSyncInfo(it.syncFileUrl, {
                mediaPlayer.apply {
                    setOnCompletionListener {
                        appNavHostViewModel.onPlaybackCompleted()
                    }
                    setOnPreparedListener {
                        start()
                        appNavHostViewModel.onPlaybackPrepared()
                    }
                    setDataSource(it.audioFileUrl)
                    prepareAsync()
                }
            }, {
                appNavHostViewModel.changePlayStatus(Status.FAILED)
                appNavHostViewModel.onPlaybackError()
                ToastManager.showToast(R.string.RECITATION_FETCH_FAILED, ToastType.ERROR)
            })
        }
    LaunchedEffect(Unit) {
        fetchStatus = Status.LOADING
        viewModel.fetchRecitationsForPoem(
            onSuccess = { fetchStatus = Status.SUCCESS },
            onFailure = { fetchStatus = Status.FAILED }
        )
    }
    val minHeight = 250.dp
    if (audioDataList.isEmpty() && fetchStatus == Status.SUCCESS) {
        Row(
            modifier = Modifier
                .heightIn(min = minHeight)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .size(26.dp)
            )
            Text(
                text = stringResource(R.string.RECITATION_NOT_FOUND),
                color = MaterialTheme.colorScheme.outlineVariant,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
    when (fetchStatus) {
        Status.LOADING -> {
            Column(
                modifier = Modifier
                    .heightIn(min = minHeight)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LoadingIndicator()
            }
        }

        Status.FAILED -> {
            Row(
                modifier = Modifier
                    .heightIn(min = minHeight)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.RECITATION_FETCH_FAILED),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.heightIn(min = minHeight),
            ) {
                items(items = audioDataList, key = { it.audioFileUrl }) { audioData ->
                    CustomRadioButton(
                        title = audioData.artistName,
                        showDivider = audioDataList.last() != audioData,
                        isSelected = selectedAudio == audioData,
                        onClick = { onClick(audioData) },
                    )
                }
            }
        }
    }
}
