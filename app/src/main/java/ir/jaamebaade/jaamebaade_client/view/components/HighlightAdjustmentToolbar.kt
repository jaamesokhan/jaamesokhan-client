package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.ui.theme.HighlightColors
import ir.jaamebaade.jaamebaade_client.ui.theme.LocalDarkTheme

/**
 * Replaces [SelectionToolbar] once a highlight has been committed (with the default color):
 * a color swatch row to recolor it in place, a category shortcut, and removal — all live
 * updates on the same highlight, staying open across multiple actions until dismissed (tapping
 * outside, same as [SelectionToolbar]'s own Popup dismissal).
 */
@Composable
fun HighlightAdjustmentToolbar(
    currentColor: Int,
    onColorSelected: (Int) -> Unit,
    onCategoryClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.widthIn(max = (LocalConfiguration.current.screenWidthDp - 24).coerceAtLeast(1).dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shadowElevation = 3.dp,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HighlightColors.palette.forEach { color ->
                Box(
                    modifier = Modifier
                        .clickable { onColorSelected(color.toArgb()) }
                        .padding(horizontal = 5.dp, vertical = 12.dp)
                        .size(23.dp)
                        .clip(CircleShape)
                        .background(HighlightColors.display(color, LocalDarkTheme.current))
                        .border(
                            width = if (color.toArgb() == currentColor) 2.dp else 0.dp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            shape = CircleShape,
                        )
                )
            }
            SelectionToolbarDivider()
            SelectionToolbarItem(
                imageVector = Icons.AutoMirrored.Outlined.Label,
                text = stringResource(R.string.CATEGORY),
                onClick = onCategoryClick,
            )
            SelectionToolbarDivider()
            SelectionToolbarItem(
                painter = painterResource(R.drawable.eraser),
                text = stringResource(R.string.DELETE),
                tint = MaterialTheme.colorScheme.error,
                onClick = onRemove,
            )
        }
    }
}
