package ir.jaamebaade.jaamebaade_client.view.components.bookmarkcategory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.LabelWithCount
import ir.jaamebaade.jaamebaade_client.utility.toPersianNumber
import ir.jaamebaade.jaamebaade_client.view.components.base.CustomBottomSheet

@Composable
fun ManageCategoriesBottomSheet(
    title: String,
    labels: List<LabelWithCount>,
    onEdit: (LabelWithCount) -> Unit,
    onDelete: (LabelWithCount) -> Unit,
    onCreateNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<LabelWithCount?>(null) }
    val colors = MaterialTheme.colorScheme
    CustomBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            LazyColumn(Modifier.weight(1f, fill = false).padding(vertical = 8.dp)) {
                items(labels, key = { it.label.id }) { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ColorDot(color = entry.label.color, size = 10.dp)
                        Text(
                            text = entry.label.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f).clickable { onEdit(entry) }.padding(12.dp),
                        )
                        Text(
                            entry.itemCount.toPersianNumber(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        IconButton(onClick = { onEdit(entry) }) {
                            Icon(Icons.Outlined.Edit, stringResource(R.string.EDIT_CATEGORY))
                        }
                        IconButton(onClick = { pendingDelete = entry }) {
                            Icon(Icons.Outlined.Delete, stringResource(R.string.DELETE))
                        }
                    }
                }
            }
            FilledTonalButton(
                onClick = onCreateNew,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.NEW_CATEGORY))
            }
        }
        pendingDelete?.let { entry ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                text = { Text(stringResource(R.string.DELETE_CATEGORY_PROMPT, entry.label.name)) },
                confirmButton = {
                    TextButton(onClick = {
                        pendingDelete = null
                        onDelete(entry)
                    }) { Text(stringResource(R.string.DELETE), color = colors.error) }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.CANCEL)) }
                },
            )
        }
    }
}
