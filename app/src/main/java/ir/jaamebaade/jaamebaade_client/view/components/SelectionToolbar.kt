package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R

/**
 * Compact floating action bar shown right after a text selection ends, in place of jumping
 * straight to a bottom sheet — Copy/Meaning act immediately; Meaning opens the bottom sheet
 * (word-meaning lookups need room for a potentially long dictionary entry, a tooltip doesn't).
 * Highlight commits immediately with the default color — the caller then swaps this bar for
 * [HighlightAdjustmentToolbar] to let the color/category/removal be refined afterward, rather
 * than gating the commit on a color choice up front.
 */
@Composable
fun SelectionToolbar(
    onHighlight: () -> Unit,
    onCopy: () -> Unit,
    onMeaning: () -> Unit,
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
            SelectionToolbarItem(
                painter = painterResource(R.drawable.highlight),
                text = stringResource(R.string.HIGHLIGHT),
                onClick = onHighlight,
            )
            SelectionToolbarDivider()
            SelectionToolbarItem(
                imageVector = Icons.Filled.ContentCopy,
                text = stringResource(R.string.COPY),
                onClick = onCopy,
            )
            SelectionToolbarDivider()
            SelectionToolbarItem(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                text = stringResource(R.string.MEANING),
                onClick = onMeaning,
            )
        }
    }
}

@Composable
internal fun SelectionToolbarItem(
    text: String,
    onClick: () -> Unit,
    painter: Painter? = null,
    imageVector: ImageVector? = null,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (painter != null) {
            Icon(painter = painter, contentDescription = text, tint = tint, modifier = Modifier.size(18.dp))
        } else if (imageVector != null) {
            Icon(imageVector = imageVector, contentDescription = text, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

@Composable
internal fun SelectionToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .width(1.dp)
            .height(24.dp)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
    )
}
