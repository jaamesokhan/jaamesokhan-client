package ir.jaamebaade.jaamebaade_client.view.components.setting

import androidx.compose.runtime.Composable

@Composable
fun SettingListItem(
    title: String,
    leadingIcon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    MenuItem(title = title, showDivider = false, leadingIcon = leadingIcon, onClick = onClick)
}
