package ir.jaamebaade.jaamebaade_client.view.components.poem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.ui.theme.menuLabel

@Composable
fun MenuRowItem(
    isActive: Boolean = true,
    activatedIcon: @Composable () -> Unit,
    deactivatedIcon: @Composable () -> Unit = activatedIcon,
    deactivatedText: String,
    activatedText: String = deactivatedText,
    includeBottomLine: Boolean = true,
    textColor: Color? = null,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                if (isActive) activatedIcon() else deactivatedIcon()
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isActive) activatedText else deactivatedText,
                    color = textColor ?: MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.menuLabel,
                )
            }
            if (includeBottomLine) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            }
        }
    }
}
