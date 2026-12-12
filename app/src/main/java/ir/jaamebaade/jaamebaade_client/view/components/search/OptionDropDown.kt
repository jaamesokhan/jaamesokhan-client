package ir.jaamebaade.jaamebaade_client.view.components.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.ui.theme.menuLabel
import ir.jaamebaade.jaamebaade_client.view.components.base.CustomBottomSheet

@Immutable
data class DropDownToggleOption(
    val text: String,
    val key: Int?,
    val selected: MutableState<Boolean> = mutableStateOf(true),
)

@Composable
fun OptionDropDown(
    selectedText: String,
    opened: Boolean,
    onOpen: () -> Unit,
    onClose: () -> Unit,
    options: List<DropDownToggleOption>,
    allOptionsKey: Int?,
) {
    Box(
        modifier = Modifier.padding(horizontal = Dimens.space8),
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onOpen)
                .heightIn(min = 48.dp)
                .padding(Dimens.space2),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedText,
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.menuLabel,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Outlined.ArrowDropDown,
                contentDescription = stringResource(R.string.MORE),
                tint = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (opened) {
            CustomBottomSheet(
                onDismissRequest = onClose
            ) {
                LazyColumn(modifier = Modifier.fillMaxHeight(0.7f)) {
                    itemsIndexed(options) { index, option ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .toggleable(value = option.selected.value, role = Role.Checkbox) { checked ->
                                    if (option.key == allOptionsKey) {
                                        options.forEach { it.selected.value = checked }
                                    } else {
                                        option.selected.value = checked
                                        options.firstOrNull { it.key == allOptionsKey }?.selected?.value =
                                            options.all { it.key == allOptionsKey || it.selected.value }
                                    }
                                }
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = option.selected.value, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = option.text,
                                style = MaterialTheme.typography.menuLabel,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (index < options.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(start = 58.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }
    }
}
