package ir.jaamebaade.jaamebaade_client.view.components.bookmarkcategory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.LabelType
import ir.jaamebaade.jaamebaade_client.viewmodel.SaveMomentSheet
import ir.jaamebaade.jaamebaade_client.viewmodel.SaveMomentViewModel

@Composable
fun SaveMomentBottomSheet(
    labelType: LabelType,
    targetIds: List<Int>,
    onDismiss: () -> Unit,
    viewModel: SaveMomentViewModel = hiltViewModel(),
) {
    LaunchedEffect(targetIds) {
        viewModel.load(labelType)
    }

    if (viewModel.sheet == SaveMomentSheet.NEW_CATEGORY) {
        NewCategoryBottomSheet(
            isEditing = false,
            name = viewModel.draftName,
            onNameChange = viewModel::onDraftNameChange,
            color = viewModel.draftColor,
            onColorChange = viewModel::onDraftColorChange,
            onCancel = viewModel::cancelNewCategory,
            onSave = viewModel::createLabel,
        )
        return
    }

    CategoryPickerBottomSheet(
        labels = viewModel.labels,
        selected = viewModel.selected,
        onToggle = viewModel::toggleSelection,
        onCreateNew = viewModel::openNewCategory,
        onCancel = onDismiss,
        onConfirm = { viewModel.confirm(targetIds, onDismiss) },
        title = stringResource(R.string.SAVE_MOMENT_TITLE),
        cancelText = stringResource(R.string.NO_CATEGORY),
        confirmText = stringResource(R.string.SAVE),
    )
}
