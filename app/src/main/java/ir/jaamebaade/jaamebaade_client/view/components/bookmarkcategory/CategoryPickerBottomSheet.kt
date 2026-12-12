package ir.jaamebaade.jaamebaade_client.view.components.bookmarkcategory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.Label
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.view.components.base.CustomBottomSheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPickerBottomSheet(
    labels: List<Label>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    onCreateNew: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    title: String = stringResource(R.string.ADD_TO_CATEGORY),
    cancelText: String = stringResource(R.string.CANCEL),
    confirmText: String = stringResource(R.string.CONFIRM),
) {
    CustomBottomSheet(onDismissRequest = onCancel, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                labels.forEach { label ->
                    CategoryToggleChip(
                        name = label.name,
                        color = label.color,
                        selected = label.id in selected,
                        onClick = { onToggle(label.id) },
                    )
                }
                AddCategoryChip(text = stringResource(R.string.NEW_CATEGORY_CHIP), onClick = onCreateNew)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.space24, vertical = Dimens.space16),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = cancelText)
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = confirmText)
                }
            }
        }
    }
}
