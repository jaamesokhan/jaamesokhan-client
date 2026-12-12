package ir.jaamebaade.jaamebaade_client.view.components.bookmarkcategory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.ui.theme.menuLabel
import ir.jaamebaade.jaamebaade_client.view.components.base.CustomBottomSheet

@Composable
fun NewCategoryBottomSheet(
    isEditing: Boolean,
    name: String,
    onNameChange: (String) -> Unit,
    color: String,
    onColorChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    val nameOk = name.trim().isNotEmpty()

    CustomBottomSheet(onDismissRequest = onCancel) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = Dimens.space24)) {
            Text(
                text = stringResource(if (isEditing) R.string.EDIT_CATEGORY else R.string.NEW_CATEGORY),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = Dimens.space24, vertical = Dimens.space8),
            )

            Column(modifier = Modifier.padding(horizontal = Dimens.space24, vertical = Dimens.space8)) {
                Text(
                    text = stringResource(R.string.CATEGORY_NAME_LABEL),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                TextField(
                    value = name,
                    textStyle = MaterialTheme.typography.menuLabel,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text(stringResource(R.string.CATEGORY_NAME_HINT), style = MaterialTheme.typography.menuLabel) },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    singleLine = true,
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = Dimens.space24, vertical = Dimens.space12),
            ) {
                Text(
                    text = stringResource(R.string.COLOR_LABEL),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(bottom = Dimens.space8),
                )
                ColorSwatchPicker(selectedColor = color, onSelect = onColorChange)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.space24, vertical = Dimens.space12),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.CANCEL))
                }
                Button(
                    onClick = onSave,
                    enabled = nameOk,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(R.string.SAVE))
                }
            }
        }
    }
}
