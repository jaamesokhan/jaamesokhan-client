package ir.jaamebaade.jaamebaade_client.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.constants.AppRoutes
import ir.jaamebaade.jaamebaade_client.utility.toNavArgs
import ir.jaamebaade.jaamebaade_client.utility.toPersianNumber
import ir.jaamebaade.jaamebaade_client.view.components.poet.ListItem
import ir.jaamebaade.jaamebaade_client.viewmodel.PoetDetailViewModel
import kotlinx.coroutines.launch

@Composable
fun PoetDetailScreen(
    modifier: Modifier = Modifier,
    poetId: Int,
    parentIds: IntArray = intArrayOf(),
    navController: NavController,
    onTopBarRevealFractionChange: (Float) -> Unit = {},
) {
    val viewModel =
        hiltViewModel<PoetDetailViewModel, PoetDetailViewModel.PoetDetailViewModelFactory> { factory ->
            factory.create(poetId, parentIds)
        }

    val categories = viewModel.categories
    val poems = viewModel.poemsPageData.collectAsLazyPagingItems()

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val collapseRangePx = with(LocalDensity.current) { 180.dp.toPx() }
    var collapsedTopBarOffsetPx by remember(poetId, parentIds.contentHashCode()) {
        mutableFloatStateOf(0f)
    }

    fun updateTopBarReveal(collapsedOffsetPx: Float) {
        collapsedTopBarOffsetPx = collapsedOffsetPx.coerceIn(0f, collapseRangePx)
        onTopBarRevealFractionChange(1f - collapsedTopBarOffsetPx / collapseRangePx)
    }

    val topBarScrollConnection = remember(collapseRangePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val deltaY = available.y
                if (deltaY == 0f) return Offset.Zero

                val scrollingUp = deltaY < 0f
                val scrollingDown = deltaY > 0f

                return when {
                    scrollingUp && collapsedTopBarOffsetPx < collapseRangePx -> {
                        val previousOffset = collapsedTopBarOffsetPx
                        updateTopBarReveal(collapsedTopBarOffsetPx - deltaY)
                        Offset(x = 0f, y = -(collapsedTopBarOffsetPx - previousOffset))
                    }

                    scrollingDown && collapsedTopBarOffsetPx > 0f -> {
                        val previousOffset = collapsedTopBarOffsetPx
                        updateTopBarReveal(collapsedTopBarOffsetPx - deltaY)
                        Offset(x = 0f, y = previousOffset - collapsedTopBarOffsetPx)
                    }

                    else -> Offset.Zero
                }
            }
        }
    }

    LaunchedEffect(poetId, parentIds.contentHashCode()) {
        collapsedTopBarOffsetPx = 0f
        onTopBarRevealFractionChange(1f)
    }

    val context = LocalContext.current
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize().nestedScroll(topBarScrollConnection),
        ) {
            items(categories) { categoryWithCount ->
                ListItem(
                    title = categoryWithCount.category.text,
                    subtitle = categoryWithCount.poemCount.toPersianNumber() + " " + stringResource(
                        R.string.POEM
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.my_poets),
                            contentDescription = stringResource(R.string.CATEGORY),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    onClick = {
                        navController.navigate(
                            "${AppRoutes.POET_CATEGORY_SCREEN}/$poetId/${
                                parentIds.plus(
                                    categoryWithCount.category.id
                                ).toNavArgs()
                            }"
                        )
                    }
                )
            }
            items(poems.itemCount) { index ->
                poems[index]?.let { poemWithVerse ->
                    ListItem(
                        title = poemWithVerse.poem.title,
                        subtitle = poemWithVerse.firstVerse.text,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.poem),
                                contentDescription = stringResource(R.string.POEM),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        onClick = {
                            navController.navigate("${AppRoutes.POEM}/${poetId}/${poemWithVerse.poem.id}/-1")
                        }
                    )
                }
            }
        }
        FloatingActionButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            onClick = {
                coroutineScope.launch {
                    val poemId = viewModel.findShuffledPoem()
                    if (poemId != null) {
                        navController.navigate("${AppRoutes.POEM}/$poetId/$poemId/-1") {
                            launchSingleTop = true
                        }
                    } else {
                        Toast.makeText(context, R.string.POEM_NOT_AVAILABLE, Toast.LENGTH_SHORT).show()
                    }
                }
            },
        ) {
            Icon(Icons.Default.Shuffle, contentDescription = stringResource(R.string.RANDOM_POEM))
        }
    }
}
