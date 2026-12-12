package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.Poet
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.view.components.base.ComposableSquareButton
import ir.jaamebaade.jaamebaade_client.view.components.base.ComposableSquareButtonStyle
import ir.jaamebaade.jaamebaade_client.view.components.base.RectangularButton
import ir.jaamebaade.jaamebaade_client.view.components.base.SquareImage

enum class PoetInfoButtonType {
    ADD, OPEN, LOADING, FAILED, DELETE
}

@Composable
fun PoetBottomSheetContent(
    poet: Poet,
    showHeader: Boolean,
    showDescription: Boolean,
    headerText: String,
    buttonType: PoetInfoButtonType,
    onButtonClick: () -> Unit,
    buttonBackgroundColor: Color? = null,
    buttonTextColor: Color? = null,
    buttonText: String? = null,
    onHeaderIconClick: () -> Unit = { /* Default no-op */ }
) {
    Column(
        modifier = Modifier
            .fillMaxWidth().verticalScroll(rememberScrollState())
    ) {
        if (showHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.space8, vertical = Dimens.space4)
                    .background(color = MaterialTheme.colorScheme.surface),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onHeaderIconClick
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.CLOSE),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        }
        Column(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.background)
                .padding(vertical = Dimens.space12)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.space4)
            ) {
                SquareImage(
                    imageUrl = poet.imageUrl,
                    contentDescription = poet.name,
                    size = 72,
                    roundedCornerShapeSize = 36,
                )
                Text(
                    text = poet.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(Dimens.space16),
                )
                when (buttonType) {
                    PoetInfoButtonType.ADD -> {
                        RectangularButton(
                            backgroundColor = buttonBackgroundColor ?: MaterialTheme.colorScheme.surface,
                            textColor = buttonTextColor ?: MaterialTheme.colorScheme.primary,
                            borderColor = MaterialTheme.colorScheme.primary,
                            text = buttonText ?: stringResource(R.string.DOWNLOAD_POET),
                            onClick = onButtonClick,
                        )
                    }
                    PoetInfoButtonType.LOADING -> {
                        ComposableSquareButton(
                            style = ComposableSquareButtonStyle.Outlined,
                            onClick = onButtonClick
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        }
                    }
                    PoetInfoButtonType.DELETE -> {
                        RectangularButton(
                            backgroundColor = buttonBackgroundColor ?: MaterialTheme.colorScheme.error,
                            textColor = buttonTextColor ?: MaterialTheme.colorScheme.onError,
                            text = buttonText ?: stringResource(R.string.DELETE_POET),
                            onClick = onButtonClick,
                        )
                    }
                    else -> {
                        RectangularButton(
                            backgroundColor = buttonBackgroundColor ?: MaterialTheme.colorScheme.primary,
                            textColor = buttonTextColor ?: MaterialTheme.colorScheme.onPrimary,
                            text = buttonText ?: stringResource(R.string.OPEN_DOWNLOADED_POET_DESC),
                            onClick = onButtonClick,
                        )
                    }
                }
            }

            if (showDescription) {
                Text(
                    text = poet.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = Dimens.space24, vertical = Dimens.space16),
                )
            }
        }
    }
}

