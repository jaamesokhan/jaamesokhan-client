package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.Poet
import ir.jaamebaade.jaamebaade_client.utility.DownloadStatus
import ir.jaamebaade.jaamebaade_client.view.components.base.SquareImage

@Composable
fun DownloadablePoetItem(
    poet: Poet,
    status: DownloadStatus,
    onButtonClick: () -> Unit,
) {
    var expanded by rememberSaveable(poet.id) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                SquareImage(
                    imageUrl = poet.imageUrl, contentDescription = null,
                    size = 56, roundedCornerShapeSize = 28,
                )
                Column(Modifier.weight(1f).animateContentSize()) {
                    Text(poet.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (poet.description.isNotBlank()) {
                        Text(
                            poet.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (poet.description.isNotBlank()) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            stringResource(if (expanded) R.string.CLOSE else R.string.MORE),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            val downloaded = status == DownloadStatus.Downloaded
            Button(
                onClick = onButtonClick,
                enabled = status != DownloadStatus.Downloading,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp).widthIn(min = 108.dp),
                colors = if (downloaded) ButtonDefaults.filledTonalButtonColors() else ButtonDefaults.buttonColors(),
            ) {
                if (status == DownloadStatus.Downloading) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    val (icon, label) = when (status) {
                        DownloadStatus.Downloaded -> Icons.Default.CheckCircle to R.string.OPEN_DOWNLOADED_POET_DESC
                        DownloadStatus.Failed -> Icons.Default.Refresh to R.string.RETRY_POET_DOWNLOAD
                        else -> Icons.Default.Download to R.string.DOWNLOAD_POET
                    }
                    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
