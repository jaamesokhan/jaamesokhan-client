package ir.jaamebaade.jaamebaade_client.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.repository.FontRepository
import ir.jaamebaade.jaamebaade_client.repository.RandomPoemLayoutRepository
import ir.jaamebaade.jaamebaade_client.repository.ThemeRepository
import ir.jaamebaade.jaamebaade_client.ui.theme.AppThemeType
import ir.jaamebaade.jaamebaade_client.ui.theme.CustomFonts
import ir.jaamebaade.jaamebaade_client.utility.toPersianNumber
import ir.jaamebaade.jaamebaade_client.view.components.RandomPoemLayoutPicker
import ir.jaamebaade.jaamebaade_client.view.components.RandomPoemOptions
import ir.jaamebaade.jaamebaade_client.view.components.base.CustomBottomSheet
import ir.jaamebaade.jaamebaade_client.view.components.rememberSampleRandomPoemPreview
import ir.jaamebaade.jaamebaade_client.view.components.setting.CustomRadioButton
import ir.jaamebaade.jaamebaade_client.view.components.setting.FontSizeSlider
import ir.jaamebaade.jaamebaade_client.view.components.setting.SettingListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsListScreen(
    modifier: Modifier = Modifier,
    fontRepository: FontRepository,
    themeRepository: ThemeRepository,
    randomPoemLayoutRepository: RandomPoemLayoutRepository,
    openRandomSettings: Boolean = false,
    openRandomLayout: Boolean = false,
) {
    var selectedPoemFontFamily by remember { mutableStateOf(fontRepository.poemFontFamily.value) }
    var selectedPoemFontSizePercent by remember { mutableIntStateOf(fontRepository.poemFontSizePercent.value) }
    var selectedTheme by remember { mutableStateOf(themeRepository.appTheme.value) }
    var selectedRandomPoemLayout by remember { mutableStateOf(randomPoemLayoutRepository.layout.value) }
    var selectedSettingItem by remember(openRandomSettings, openRandomLayout) {
        mutableStateOf<SettingItem?>(
            when {
                openRandomSettings -> SettingItem.RANDOM_POEM
                openRandomLayout -> SettingItem.RANDOM_POEM_LAYOUT
                else -> null
            }
        )
    }
    var showBottomSheet by remember(openRandomSettings, openRandomLayout) {
        mutableStateOf(openRandomSettings || openRandomLayout)
    }
    val previewStyle = TextStyle(
        fontFamily = selectedPoemFontFamily.fontFamily,
        fontSize = fontRepository.getPoemFontSizeFromPercent(
            selectedPoemFontSizePercent, selectedPoemFontFamily
        ),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SettingListItem(
            "${stringResource(R.string.THEME_SETTING_STR)} ${selectedTheme.displayName}",
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.theme),
                    contentDescription = stringResource(R.string.APP_THEME),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }, onClick = {
                showBottomSheet = true
                selectedSettingItem = SettingItem.THEME
            }
        )

        SettingListItem(
            stringResource(R.string.RANDOM_POEM_OPTIONS),
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.book_ribbon),
                    contentDescription = stringResource(R.string.RANDOM_POEM_OPTIONS),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }, onClick = {
                showBottomSheet = true
                selectedSettingItem = SettingItem.RANDOM_POEM
            }
        )

        SettingListItem(
            "${stringResource(R.string.RANDOM_POEM_LAYOUT)} ${selectedRandomPoemLayout.displayName}",
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.poem),
                    contentDescription = stringResource(R.string.RANDOM_POEM_LAYOUT),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }, onClick = {
                showBottomSheet = true
                selectedSettingItem = SettingItem.RANDOM_POEM_LAYOUT
            }
        )

        SettingListItem(
            "${stringResource(R.string.FONT)} ${selectedPoemFontFamily.displayName}",
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.font),
                    contentDescription = stringResource(R.string.FONT),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer(scaleX = -1f)
                )
            }, onClick = {
                showBottomSheet = true
                selectedSettingItem = SettingItem.FONT
            }
        )
        SettingListItem(
            "${stringResource(R.string.FONT_SIZE)} ${selectedPoemFontSizePercent.toPersianNumber()}٪",
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.font_size),
                    contentDescription = stringResource(R.string.FONT_SIZE),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }, onClick = {
                showBottomSheet = true
                selectedSettingItem = SettingItem.FONT_SIZE
            }
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PreviewCouplet(previewStyle)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.SETTING_VERSE_TWO_1), style = previewStyle)
                Text(stringResource(R.string.SETTING_VERSE_TWO_2), style = previewStyle)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.SETTING_VERSE_THREE_1), style = previewStyle)
                Text(stringResource(R.string.SETTING_VERSE_THREE_2), style = previewStyle)
            }
        }
    }
    if (showBottomSheet) {
        CustomBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            },
        ) {
            val sheetModifier = when (selectedSettingItem) {
                SettingItem.FONT, SettingItem.THEME ->
                    Modifier.selectableGroup().verticalScroll(rememberScrollState())
                SettingItem.FONT_SIZE -> Modifier.verticalScroll(rememberScrollState())
                else -> Modifier // Random poem panels already scroll internally.
            }
            Column(modifier = sheetModifier) {
                when (selectedSettingItem) {
                    SettingItem.FONT -> {
                        CustomFonts.getAllFonts().forEachIndexed { index, customFont ->
                            fun onFontClick() {
                                selectedPoemFontFamily = customFont
                                fontRepository.setPoemFontFamily(customFont)
                            }
                            CustomRadioButton(
                                title = customFont.displayName,
                                showDivider = index != CustomFonts.getAllFonts().lastIndex,
                                isSelected = customFont == selectedPoemFontFamily,
                            ) { onFontClick() }

                        }

                    }


                    SettingItem.FONT_SIZE -> {
                        FontSizeSlider(
                            percent = selectedPoemFontSizePercent,
                            onPercentChange = { selectedPoemFontSizePercent = it },
                            onPercentChangeFinished = {
                                fontRepository.setPoemFontSizePercent(selectedPoemFontSizePercent)
                            },
                        )
                        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            PreviewCouplet(previewStyle)
                        }
                    }

                    SettingItem.THEME -> {
                        AppThemeType.entries.forEachIndexed { index, appThemeType ->
                            fun onThemeClick() {
                                selectedTheme = appThemeType
                                themeRepository.setAppThemePreference(appThemeType)
                            }
                            CustomRadioButton(
                                title = appThemeType.displayName,
                                showDivider = index != AppThemeType.entries.lastIndex,
                                isSelected = appThemeType == selectedTheme,
                            ) { onThemeClick() }
                        }
                    }

                    SettingItem.RANDOM_POEM -> {
                        RandomPoemOptions()
                    }

                    SettingItem.RANDOM_POEM_LAYOUT -> {
                        RandomPoemLayoutPicker(
                            selected = selectedRandomPoemLayout,
                            samplePoem = rememberSampleRandomPoemPreview(),
                            onSelect = { layout ->
                                selectedRandomPoemLayout = layout
                                randomPoemLayoutRepository.setLayout(layout)
                            },
                        )
                    }

                    null -> {
                        // Do nothing
                    }
                }
            }
        }

    }
}


enum class SettingItem {
    FONT, FONT_SIZE, THEME, RANDOM_POEM, RANDOM_POEM_LAYOUT
}

@Composable
private fun PreviewCouplet(style: TextStyle) {
    Text(stringResource(R.string.SETTING_VERSE_ONE_1), style = style)
    Text(stringResource(R.string.SETTING_VERSE_ONE_2), style = style)
}
