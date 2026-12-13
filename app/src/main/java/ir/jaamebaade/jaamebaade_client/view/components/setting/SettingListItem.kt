package ir.jaamebaade.jaamebaade_client.view.components.setting

import androidx.compose.runtime.Composable

@Composable
fun SettingListItem(
    title: String,
    leadingIcon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    MenuItem(title = title, leadingIcon = leadingIcon, onClick = onClick)
}
