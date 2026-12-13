package ir.jaamebaade.jaamebaade_client.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import ir.jaamebaade.jaamebaade_client.constants.AppRoutes
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.model.VersePoemCategoriesPoet
import ir.jaamebaade.jaamebaade_client.model.toPathHeaderText
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.view.components.CollectionCardItem
import ir.jaamebaade.jaamebaade_client.view.components.LoadingIndicator
import ir.jaamebaade.jaamebaade_client.view.components.SearchBar
import ir.jaamebaade.jaamebaade_client.view.components.base.NotFoundBox
import ir.jaamebaade.jaamebaade_client.view.components.collectionCardBodyStyle
import ir.jaamebaade.jaamebaade_client.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    modifier: Modifier,
    navController: NavController,
    searchViewModel: SearchViewModel = hiltViewModel(),
) {
    var searchStatus by remember { mutableStateOf(Status.NOT_STARTED) }
    var finalSearchQuery by remember { mutableStateOf("") }

    val results = searchViewModel.results

    val poets by searchViewModel.poets
        .collectAsStateWithLifecycle(initialValue = null)

    var fetchStatus by remember { mutableStateOf(Status.LOADING) }

    LaunchedEffect(key1 = poets) {
        if (poets != null) {
            fetchStatus = Status.SUCCESS
        }
    }

    val showingSearchHistory = searchViewModel.showingSearchHistory.collectAsState()
    if (fetchStatus == Status.SUCCESS) {
        Column(modifier = modifier.background(color = MaterialTheme.colorScheme.surface).fillMaxSize()) {
            SearchBar(
                modifier = Modifier.fillMaxWidth(),
                poets = poets!!,
                poetFilter = searchViewModel.poetFilter,
                searchHistoryRecords = showingSearchHistory.value,
                onSearchFilterChanged = {
                    searchViewModel.poetFilter = it
                },
                onSearchQueryChanged = {
                    searchViewModel.query = it
                    searchViewModel.onQueryChanged()
                },
                onSearchHistoryRecordClick = { historyItem ->
                    searchViewModel.query = historyItem.query
                    finalSearchQuery = searchViewModel.query
                    searchStatus = Status.LOADING
                    searchViewModel.search {
                        searchStatus = Status.SUCCESS
                    }
                },
                onSearchHistoryRecordDeleteClick = { historyItem ->
                    searchViewModel.deleteHistoryItem(historyItem)
                },
                onSearchClearClick = {
                    searchViewModel.clearSearch()
                    searchStatus = Status.NOT_STARTED
                }

            ) { query, callback ->
                if (query.length > 2) {
                    searchStatus = Status.LOADING
                    finalSearchQuery = query
                    searchViewModel.search(callBack = { searchStatus = Status.SUCCESS })
                    callback()
                }
            }

            SearchResults(
                results = results,
                searchQuery = finalSearchQuery,
                searchStatus = searchStatus,
                navController = navController
            )
        }
    } else {
        LoadingIndicator()
    }
}


@Composable
fun SearchResults(
    results: List<VersePoemCategoriesPoet>,
    searchQuery: String,
    searchStatus: Status,
    navController: NavController
) {
    if (results.isEmpty() && searchStatus == Status.SUCCESS) {
        NotFoundBox()
    } else if (searchStatus == Status.LOADING) {
        LoadingIndicator()
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(Dimens.space8),
            contentPadding = PaddingValues(top = Dimens.space4, bottom = Dimens.space16),
        ) {
            items(results) { result ->
                val content = createSearchResultBody(
                    item = result,
                    searchQuery = searchQuery,
                    focusColor = MaterialTheme.colorScheme.tertiary,
                )
                CollectionCardItem(
                    pathText = result.toPathHeaderText(),
                    imageUrl = result.poet.imageUrl,
                    onClick = {
                        navController.navigate("${AppRoutes.POEM}/${result.poet.id}/${result.verse!!.poemId}/${result.verse.id}")
                    },
                ) {
                    Text(
                        text = content,
                        style = collectionCardBodyStyle(),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun createSearchResultBody(
    item: VersePoemCategoriesPoet,
    searchQuery: String,
    focusColor: Color,
): AnnotatedString {
    val text = item.verse!!.normalizedText
    return buildAnnotatedString {
        append(text)
        if (searchQuery.isNotBlank()) {
            var idx = text.indexOf(searchQuery, ignoreCase = true)
            while (idx >= 0) {
                addStyle(SpanStyle(background = focusColor), idx, idx + searchQuery.length)
                idx = text.indexOf(searchQuery, startIndex = idx + searchQuery.length, ignoreCase = true)
            }
        }
    }
}
