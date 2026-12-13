package ir.jaamebaade.jaamebaade_client.view


import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.constants.AppRoutes
import ir.jaamebaade.jaamebaade_client.model.Poet
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.utility.DownloadStatus
import ir.jaamebaade.jaamebaade_client.utility.toNavArgs
import ir.jaamebaade.jaamebaade_client.view.components.DownloadablePoetItem
import ir.jaamebaade.jaamebaade_client.view.components.LoadingIndicator
import ir.jaamebaade.jaamebaade_client.view.components.ServerFailure
import ir.jaamebaade.jaamebaade_client.viewmodel.PoetViewModel
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun DownloadablePoetsScreen(
    modifier: Modifier = Modifier,
    poetViewModel: PoetViewModel = hiltViewModel(),
    navController: NavController
) {
    val poets = poetViewModel.poets
    val fetchStatus = poetViewModel.poetFetchStatus
    val searchQuery = poetViewModel.searchQuery
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier
        .background(MaterialTheme.colorScheme.surface)
        .fillMaxHeight()) {

        TextField(
            value = searchQuery,
            onValueChange = poetViewModel::updateSearchQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space16)
                .background(Color.Transparent),
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
            leadingIcon = {
                if (searchQuery.isNotEmpty())
                    IconButton(onClick = {
                        poetViewModel.updateSearchQuery("")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close, contentDescription = stringResource(
                                R.string.CLOSE
                            )
                        )
                    }
                else
                    Icon(Icons.Default.Search, contentDescription = null)
            },
            placeholder = {
                Text(
                    stringResource(R.string.POET_SEARCH_BAR_HINT),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            textStyle = MaterialTheme.typography.titleMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                keyboardController?.hide()
            }),
        )
        if (fetchStatus == Status.LOADING && poets.isEmpty()) {
            LoadingIndicator()
        } else if (fetchStatus == Status.FAILED) {
            ServerFailure()
        } else if (fetchStatus == Status.SUCCESS && poets.isEmpty()) {
            EmptyPoetResult()
        } else {
            Column {
                DownloadablePoetsList(poetViewModel, poets, fetchStatus, navController)
            }
        }
    }
}

@Composable
private fun DownloadablePoetsList(
    viewModel: PoetViewModel,
    poets: List<Poet>,
    fetchStatus: Status,
    navController: NavController
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(poets, key = { it.id }) { poet ->
            val id = poet.id.toString()
            val status = viewModel.downloadStatus[id] ?: DownloadStatus.NotDownloaded
            DownloadablePoetItem(poet, status) {
                coroutineScope.launch {
                    when (viewModel.downloadStatus[id]) {
                        DownloadStatus.Downloaded -> {
                            val root = viewModel.getPoetCategoryId(poet.id)
                            navController.navigate(
                                "${AppRoutes.POET_CATEGORY_SCREEN}/$id/${intArrayOf(root).toNavArgs()}"
                            )
                        }
                        DownloadStatus.Downloading -> Unit
                        else -> viewModel.importPoetData(poet, getInternalStorageDir(context))
                    }
                }
            }
        }
        if (fetchStatus == Status.LOADING) {
            item { LoadingIndicator() }
        }
    }
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index == viewModel.poets.size - 1
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadMorePoets()
        }
    }

}

@Composable
private fun EmptyPoetResult() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(stringResource(R.string.NO_POET_FOUND), style = MaterialTheme.typography.titleMedium)
    }
}

private fun getInternalStorageDir(context: Context): File {
    val dir = File(context.filesDir, "poets")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return dir
}
