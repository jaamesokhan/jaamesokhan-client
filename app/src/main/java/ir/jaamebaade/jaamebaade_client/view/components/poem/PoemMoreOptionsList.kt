package ir.jaamebaade.jaamebaade_client.view.components.poem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens

@Immutable
data class PoemOptionItem(
    val deactivatedIcon: @Composable () -> Unit,
    val activatedIcon: @Composable () -> Unit = deactivatedIcon,
    val deactivatedText: String,
    val activatedText: String = deactivatedText,
    val isActive: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun PoemMoreOptionsList(optionsList: List<PoemOptionItem>) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = Dimens.space34)
    ) {
        optionsList.forEach { item ->
            MenuRowItem(
                isActive = item.isActive,
                activatedIcon = item.activatedIcon,
                deactivatedIcon = item.deactivatedIcon,
                deactivatedText = item.deactivatedText,
                activatedText = item.activatedText,
                includeBottomLine = item != optionsList.last(),
            ) { item.onClick() }
        }
    }
}
