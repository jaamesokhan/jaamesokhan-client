package ir.jaamebaade.jaamebaade_client.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import ir.jaamebaade.jaamebaade_client.R
import ir.jaamebaade.jaamebaade_client.model.CharSpan
import ir.jaamebaade.jaamebaade_client.model.Highlight
import ir.jaamebaade.jaamebaade_client.model.LabelType
import ir.jaamebaade.jaamebaade_client.model.Status
import ir.jaamebaade.jaamebaade_client.model.VersePoemCategoriesPoet
import ir.jaamebaade.jaamebaade_client.model.VerseWithHighlights
import ir.jaamebaade.jaamebaade_client.model.toPathHeaderText
import ir.jaamebaade.jaamebaade_client.repository.FontRepository
import ir.jaamebaade.jaamebaade_client.ui.theme.Dimens
import ir.jaamebaade.jaamebaade_client.ui.theme.HighlightColors
import ir.jaamebaade.jaamebaade_client.ui.theme.SheetTopShape
import ir.jaamebaade.jaamebaade_client.ui.theme.primary20
import ir.jaamebaade.jaamebaade_client.ui.theme.primary90
import ir.jaamebaade.jaamebaade_client.view.components.AudioListItems
import ir.jaamebaade.jaamebaade_client.view.components.HighlightAdjustmentToolbar
import ir.jaamebaade.jaamebaade_client.view.components.NotesBottomSheet
import ir.jaamebaade.jaamebaade_client.view.components.SelectionBottomSheet
import ir.jaamebaade.jaamebaade_client.view.components.SelectionEndpoints
import ir.jaamebaade.jaamebaade_client.view.components.SelectionHandle
import ir.jaamebaade.jaamebaade_client.view.components.SelectionToolbar
import ir.jaamebaade.jaamebaade_client.view.components.VerseItem
import ir.jaamebaade.jaamebaade_client.view.components.VerseSelectionController
import ir.jaamebaade.jaamebaade_client.view.components.bookmarkcategory.SaveMomentBottomSheet
import ir.jaamebaade.jaamebaade_client.view.components.poem.PoemMoreOptionsList
import ir.jaamebaade.jaamebaade_client.view.components.poem.PoemOptionItem
import ir.jaamebaade.jaamebaade_client.view.components.poem.PoemScreenActionHeader
import ir.jaamebaade.jaamebaade_client.view.components.poem.PoemScreenBottomToolBar
import ir.jaamebaade.jaamebaade_client.view.components.poem.PoemScreenTitle
import ir.jaamebaade.jaamebaade_client.view.components.poem.ToggleButtonItem
import ir.jaamebaade.jaamebaade_client.view.components.selectionGesture
import ir.jaamebaade.jaamebaade_client.viewmodel.AppNavHostViewModel
import ir.jaamebaade.jaamebaade_client.viewmodel.PoemViewModel
import ir.jaamebaade.jaamebaade_client.viewmodel.SelectionOptionViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemScreen(
    navController: NavController,
    poemId: Int,
    poetId: Int,
    focusedVerseId: Long?,
    modifier: Modifier,
    appNavHostViewModel: AppNavHostViewModel = hiltViewModel(),
    fontRepository: FontRepository
) {
    val context = LocalContext.current
    val verseStyle = SpanStyle(
        fontFamily = fontRepository.getPoemFontFamily(),
        fontSize = fontRepository.getPoemFontSize()
    )
    var path by remember(poemId) {
        mutableStateOf<VersePoemCategoriesPoet?>(null)
    }

    var poemTitle by remember(poemId) {
        mutableStateOf("")
    }

    val poemViewModel =
        hiltViewModel<PoemViewModel, PoemViewModel.VerseViewModelFactory> { factory ->
            factory.create(
                poemId, poetId
            )
        }

    LaunchedEffect(poemId) {
        poemViewModel.onPoemVisited(poemId)
    }
    var minId by remember { mutableIntStateOf(0) }
    var maxId by remember { mutableIntStateOf(0) }

    var shouldFocusForSearch by remember { mutableStateOf(false) }
    var shouldFocusForRecitation by remember { mutableStateOf(false) }


    var showNotes by remember { mutableStateOf(false) }

    var showHighlights by remember { mutableStateOf(true) }
    var showVerseNumbers by remember { mutableStateOf(false) }
    var selectMode by remember { mutableStateOf(false) }
    var poemHeaderRevealFraction by remember { mutableStateOf(1f) }
    val isBookmarked by poemViewModel.isBookmarked.collectAsState()
    val pendingSaveMomentBookmarkId by poemViewModel.pendingSaveMomentBookmarkId.collectAsState()

    val lazyListState = rememberLazyListState()

    val mediaPlayer = appNavHostViewModel.mediaPlayer
    val playStatus = appNavHostViewModel.playStatus
    val syncInfoFetchStatus = poemViewModel.syncInfoFetchStatus
    val audioSyncData = poemViewModel.audioSyncInfo.collectAsState().value
    var recitedVerseIndex by remember { mutableIntStateOf(0) }

    val versesWithHighlights by poemViewModel.verses.collectAsState()
    val showHintForHighlight = poemViewModel.showHintForHighlight
    val focusedVerse = versesWithHighlights.find { it.verse.id == focusedVerseId }

    val selectedVerses = remember { mutableStateListOf<VerseWithHighlights>() }
    val collapseRangePx = with(LocalDensity.current) { 150.dp.toPx() }
    var collapsedPoemHeaderOffsetPx by remember(poemId) { mutableFloatStateOf(0f) }

    val selectionController = remember { VerseSelectionController() }
    var lazyColumnCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var isDraggingSelection by remember { mutableStateOf(false) }
    var currentDragWindowPosition by remember { mutableStateOf(Offset.Zero) }
    var pendingSelection by remember { mutableStateOf<Map<Long, CharSpan>?>(null) }
    var selectionBounds by remember { mutableStateOf(Rect.Zero) }
    var draggingStart by remember { mutableStateOf<Boolean?>(null) }
    val currentVerses by rememberUpdatedState(versesWithHighlights)
    val gap = with(LocalDensity.current) { 12.dp.roundToPx() }
    var showMeaningSheet by remember { mutableStateOf(false) }
    var committedHighlights by remember { mutableStateOf<List<Highlight>?>(null) }
    var showHighlightCategoryPicker by remember { mutableStateOf(false) }
    val selectionOptionViewModel: SelectionOptionViewModel = hiltViewModel()
    val selectionMeaning by selectionOptionViewModel.apiResult
    var selectionMeaningFetchStatus by remember { mutableStateOf(Status.NOT_STARTED) }
    val selectionEdgeScrollPx = with(LocalDensity.current) { 56.dp.toPx() }

    fun dismissSelection() {
        pendingSelection = null
        showMeaningSheet = false
        selectionMeaningFetchStatus = Status.NOT_STARTED
        if (committedHighlights != null) poemViewModel.fetchPoemVerses()
        committedHighlights = null
        showHighlightCategoryPicker = false
    }

    BackHandler(
        enabled = (pendingSelection != null || committedHighlights != null) &&
            !showMeaningSheet && !showHighlightCategoryPicker,
        onBack = ::dismissSelection,
    )

    fun finishSelection(completed: Boolean) {
        isDraggingSelection = false
        draggingStart = null
        val endpoints = selectionController.end() ?: return
        if (!completed) return
        val spans = resolveSelection(currentVerses, endpoints)?.filterValues { it.start < it.end } ?: return
        selectionBounds = selectionController.bounds(spans) ?: return
        pendingSelection = spans
    }

    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (lazyListState.isScrollInProgress && !isDraggingSelection &&
            !showMeaningSheet && !showHighlightCategoryPicker) dismissSelection()
    }

    LaunchedEffect(isDraggingSelection) {
        if (!isDraggingSelection) return@LaunchedEffect
        while (isActive && isDraggingSelection) {
            val coordinates = lazyColumnCoordinates
            if (coordinates != null) {
                val localY = coordinates.windowToLocal(currentDragWindowPosition).y
                val height = coordinates.size.height
                val scrollAmount = when {
                    localY < selectionEdgeScrollPx ->
                        -(selectionEdgeScrollPx - localY).coerceAtLeast(0f) * 0.5f

                    localY > height - selectionEdgeScrollPx ->
                        (localY - (height - selectionEdgeScrollPx)).coerceAtLeast(0f) * 0.5f

                    else -> 0f
                }
                if (scrollAmount != 0f) {
                    lazyListState.scrollBy(scrollAmount)
                    selectionController.extendTo(currentDragWindowPosition)
                }
            }
            delay(16)
        }
    }

    fun updatePoemHeaderReveal(collapsedOffsetPx: Float) {
        collapsedPoemHeaderOffsetPx = collapsedOffsetPx.coerceIn(0f, collapseRangePx)
        poemHeaderRevealFraction = 1f - collapsedPoemHeaderOffsetPx / collapseRangePx
    }

    val poemHeaderScrollConnection = remember(collapseRangePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val deltaY = available.y
                if (deltaY == 0f) return Offset.Zero

                val scrollingUp = deltaY < 0f
                val scrollingDown = deltaY > 0f

                return when {
                    scrollingUp && collapsedPoemHeaderOffsetPx < collapseRangePx -> {
                        val previousOffset = collapsedPoemHeaderOffsetPx
                        updatePoemHeaderReveal(collapsedPoemHeaderOffsetPx - deltaY)
                        Offset(x = 0f, y = -(collapsedPoemHeaderOffsetPx - previousOffset))
                    }

                    scrollingDown && collapsedPoemHeaderOffsetPx > 0f -> {
                        val previousOffset = collapsedPoemHeaderOffsetPx
                        updatePoemHeaderReveal(collapsedPoemHeaderOffsetPx - deltaY)
                        Offset(x = 0f, y = previousOffset - collapsedPoemHeaderOffsetPx)
                    }

                    else -> Offset.Zero
                }
            }
        }
    }
    val animatedPoemHeaderRevealFraction by animateFloatAsState(
        targetValue = poemHeaderRevealFraction,
        label = "poemHeaderRevealFraction"
    )

    LaunchedEffect(poemId) {
        collapsedPoemHeaderOffsetPx = 0f
        poemHeaderRevealFraction = 1f
    }

    fun onClick(boolean: Boolean, item: VerseWithHighlights) {
        if (boolean) selectedVerses.remove(item)
        else selectedVerses.add(item)
    }

    LaunchedEffect(poetId) {
        path = poemViewModel.getPoemPath(poemId)
        val categoryId = poemViewModel.getCategoryIdByPoemId(poemId)
        val minMaxPair = poemViewModel.getFirstAndLastWithCategoryId(categoryId)
        minId = minMaxPair.first
        maxId = minMaxPair.second
    }

    LaunchedEffect(poemId) {
        poemTitle = poemViewModel.getPoemTitle(poemId)
    }

    if (focusedVerse != null) {
        LaunchedEffect(key1 = focusedVerse) {
            lazyListState.animateScrollToItem(index = versesWithHighlights.indexOf(focusedVerse))
            shouldFocusForSearch = true
            delay(2000)
            shouldFocusForSearch = false
        }
    }

    LaunchedEffect(playStatus) {
        if (playStatus == Status.FINISHED || playStatus == Status.NOT_STARTED) {
            shouldFocusForRecitation = false
        } else if (syncInfoFetchStatus == Status.SUCCESS && audioSyncData != null) {
            while (mediaPlayer.isPlaying) {
                val currentPosition =
                    mediaPlayer.currentPosition + (audioSyncData.poemAudio?.oneSecondBugFix ?: 0)
                val syncInfo = audioSyncData.poemAudio?.syncArray?.syncInfo?.findLast {
                    currentPosition >= it.audioMiliseconds!!
                }

                if (syncInfo?.verseOrder != null && syncInfo.verseOrder!! >= 0) {
                    recitedVerseIndex = syncInfo.verseOrder!!
                    shouldFocusForRecitation = true
                } else {
                    shouldFocusForRecitation = false
                }
                delay(50)
            }
        }
    }

    LaunchedEffect(recitedVerseIndex) {
        lazyListState.animateScrollToItem(index = recitedVerseIndex)
    }

    var audioOptionChecked by remember { mutableStateOf(false) }
    var moreOptionsChecked by remember { mutableStateOf(false) }


    val toggleButtonItems = listOf(
        ToggleButtonItem(
            checkedIconId = R.drawable.ic_volume_up,
            uncheckedIconId = R.drawable.ic_volume_up,
            contentDescription = stringResource(R.string.RECITE),
            checked = audioOptionChecked,
            onClick = { audioOptionChecked = it }
        ),
        ToggleButtonItem(
            checkedIconId = R.drawable.bookmark_selected,
            uncheckedIconId = R.drawable.bookmark,
            contentDescription = stringResource(R.string.BOOKMARK),
            checked = isBookmarked,
            onClick = { poemViewModel.onBookmarkClicked() }
        ),
        ToggleButtonItem(
            checkedIconId = R.drawable.note,
            uncheckedIconId = R.drawable.note,
            contentDescription = stringResource(R.string.COMMENT),
            checked = showNotes,
            onClick = { showNotes = !showNotes }
        ),
        ToggleButtonItem(
            checkedImageVector = Icons.Default.MoreVert,
            uncheckedImageVector = Icons.Default.MoreVert,
            contentDescription = stringResource(R.string.OPTIONS),
            checked = moreOptionsChecked,
            onClick = { moreOptionsChecked = it }
        )
    )

    val moreOptionsList = listOf(
        PoemOptionItem(
            deactivatedIcon = {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = stringResource(R.string.SHOW_HIGHLIGHT)
                )
            },
            activatedIcon = {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = stringResource(R.string.DONT_SHOW_HIGHLIGHT)
                )
            },
            deactivatedText = stringResource(R.string.SHOW_HIGHLIGHT),
            activatedText = stringResource(R.string.DONT_SHOW_HIGHLIGHT),
            isActive = showHighlights,
            onClick = { showHighlights = !showHighlights; moreOptionsChecked = false }
        ),
        PoemOptionItem(
            deactivatedIcon = {
                Icon(
                    imageVector = Icons.Default.FormatListNumbered,
                    contentDescription = stringResource(R.string.VERSE_NUMBER)
                )
            },
            activatedIcon = {
                Icon(
                    imageVector = Icons.Default.FormatListNumbered,
                    contentDescription = stringResource(R.string.REMOVE_VERSE_NUMBER)
                )
            },
            deactivatedText = stringResource(R.string.VERSE_NUMBER),
            activatedText = stringResource(R.string.REMOVE_VERSE_NUMBER),
            isActive = showVerseNumbers,
            onClick = { showVerseNumbers = !showVerseNumbers; moreOptionsChecked = false }
        ),
        PoemOptionItem(
            deactivatedIcon = {
                Icon(
                    painter = painterResource(R.drawable.selection),
                    contentDescription = stringResource(R.string.SELECT_VERSES),
                )
            },
            deactivatedText = stringResource(R.string.SELECT_VERSES),
            isActive = selectMode,
            onClick = { selectMode = !selectMode; moreOptionsChecked = false }
        ),
        PoemOptionItem(
            deactivatedIcon = {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.SHARE),
                )
            },
            deactivatedText = stringResource(R.string.SHARE),
            onClick = {
                moreOptionsChecked = !moreOptionsChecked; poemViewModel.share(
                versesWithHighlights,
                path?.toPathHeaderText() ?: poemTitle,
                context
            )
            }
        )
    )

    val sheetState = rememberModalBottomSheetState()

    if (audioOptionChecked || moreOptionsChecked) {
        ModalBottomSheet(
            shape = SheetTopShape,
            onDismissRequest = {
                audioOptionChecked = false
                moreOptionsChecked = false
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            if (audioOptionChecked) {
                AudioListItems(
                    viewModel = poemViewModel,
                    appNavHostViewModel = appNavHostViewModel,
                    onDismiss = { audioOptionChecked = false })
            } else if (moreOptionsChecked) {
                PoemMoreOptionsList(optionsList = moreOptionsList)
            }
        }
    }

    if (showNotes) {
        NotesBottomSheet(
            onDismissRequest = { showNotes = false },
            poemId = poemId,
        )
    }

    pendingSaveMomentBookmarkId?.let { bookmarkId ->
        SaveMomentBottomSheet(
            labelType = LabelType.BOOKMARK,
            targetIds = listOf(bookmarkId),
            onDismiss = { poemViewModel.dismissSaveMoment() },
        )
    }

    Column(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (pendingSelection != null || committedHighlights != null) dismissSelection()
            }
        }
    ) {
        Surface(
            shadowElevation = 4.dp
        ) {
            Column {
                path?.let {
                    PoemScreenTitle(
                        modifier = Modifier
                            .verticalReveal(animatedPoemHeaderRevealFraction)
                            .alpha(animatedPoemHeaderRevealFraction),
                        navController = navController,
                        minId = minId,
                        maxId = maxId,
                        poemPath = it,
                    )
                }

                PoemScreenActionHeader(
                    toggleButtonItems = toggleButtonItems
                )
                AnimatedVisibility(
                    visible = showHintForHighlight
                ) {
                    HighlightHintMessage(poemViewModel)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .nestedScroll(poemHeaderScrollConnection)
                .onGloballyPositioned { lazyColumnCoordinates = it }
                .pointerInput(selectMode) {
                    if (selectMode) return@pointerInput
                    selectionGesture(
                        tap = tap@{ offset ->
                            if (!showHighlights) return@tap
                            val point = lazyColumnCoordinates?.localToWindow(offset) ?: return@tap
                            val (id, char) = selectionController.exactHitTest(point) ?: return@tap
                            val tapped = currentVerses.find { it.verse.id == id }?.highlights
                                ?.find { char in it.startIndex until it.endIndex } ?: return@tap
                            val group = resolveHighlightGroup(currentVerses, tapped)
                            val spans = group.associate { it.verseId to CharSpan(it.startIndex, it.endIndex) }
                            selectionBounds = selectionController.bounds(spans) ?: return@tap
                            committedHighlights = group
                        },
                        start = start@{ offset ->
                            val point = lazyColumnCoordinates?.localToWindow(offset) ?: return@start
                            currentDragWindowPosition = point
                            isDraggingSelection = selectionController.start(point)
                        },
                        move = move@{ offset ->
                            val point = lazyColumnCoordinates?.localToWindow(offset) ?: return@move
                            currentDragWindowPosition = point
                            selectionController.extendTo(point)
                        },
                        finish = ::finishSelection,
                    )
                }
                .padding(Dimens.space10),
            state = lazyListState
        ) {
            itemsIndexed(versesWithHighlights) { index, verseWithHighlights ->
                val isSelected = selectedVerses.contains(verseWithHighlights)
                val itemModifier =
                    if (shouldFocusForSearch && index == versesWithHighlights.indexOf(focusedVerse)) {
                        Modifier.background(color = MaterialTheme.colorScheme.inverseOnSurface)
                    } else if (shouldFocusForRecitation && index == recitedVerseIndex) {
                        Modifier.background(color = MaterialTheme.colorScheme.inverseOnSurface) // TODO change color maybe?
                    } else if (isSelected) {
                        Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant)
                    } else {
                        Modifier
                    }

                VerseItem(
                    modifier = itemModifier,
                    verse = verseWithHighlights.verse,
                    highlights = if (showHighlights) verseWithHighlights.highlights else listOf(),
                    index = index,
                    showVerseNumber = showVerseNumbers,
                    selectMode = selectMode,
                    isSelected = isSelected,
                    onClick = {
                        if (selectMode) onClick(isSelected, verseWithHighlights)
                    },
                    verseStyle = verseStyle,
                    selectionController = selectionController,
                    pendingSelectionSpan = if (isDraggingSelection) null else pendingSelection?.get(verseWithHighlights.verse.id),
                )

            }
        }
    }

    if (showMeaningSheet && pendingSelection != null) {
        val selection = pendingSelection!!
        val selectedText = buildSelectedText(versesWithHighlights, selection)
        SelectionBottomSheet(
            viewModel = selectionOptionViewModel,
            selectedText = selectedText,
            changeMeaningFetchStatus = { selectionMeaningFetchStatus = it },
            currentMeaningFetchStatus = selectionMeaningFetchStatus,
            meaning = selectionMeaning,
            onDismiss = { dismissSelection() }
        )
    } else if (committedHighlights != null) {
        val highlights = committedHighlights!!
        val positionProvider = SelectionToolbarPositionProvider(selectionBounds, gap)
        if (!showHighlightCategoryPicker) Popup(
            popupPositionProvider = positionProvider,
            properties = PopupProperties(dismissOnClickOutside = false),
            onDismissRequest = { dismissSelection() },
        ) {
            HighlightAdjustmentToolbar(
                currentColor = highlights.firstOrNull()?.color ?: HighlightColors.Default.toArgb(),
                onColorSelected = { color ->
                    poemViewModel.updateHighlightColor(highlights, color) { updated ->
                        if (committedHighlights?.firstOrNull()?.groupId == highlights.first().groupId) {
                            committedHighlights = updated
                        }
                    }
                },
                onCategoryClick = { showHighlightCategoryPicker = true },
                onRemove = {
                    poemViewModel.removeHighlights(highlights) { dismissSelection() }
                },
            )
        }
        if (showHighlightCategoryPicker) {
            SaveMomentBottomSheet(
                labelType = LabelType.HIGHLIGHT,
                targetIds = highlights.map { it.id },
                onDismiss = { showHighlightCategoryPicker = false },
            )
        }
    } else if (pendingSelection != null) {
        val selection = pendingSelection!!
        val selectedText = buildSelectedText(versesWithHighlights, selection)
        for (fromStart in listOf(true, false)) {
            val edge = if (fromStart) selection.entries.first() else selection.entries.last()
            val index = if (fromStart) edge.value.start else edge.value.end - 1
            // Keep the active handle alive if auto-scroll recycles the original verse.
            val rect = if (draggingStart == fromStart) Rect(currentDragWindowPosition, 0f)
                else selectionController.bounds(mapOf(edge.key to CharSpan(index, index + 1))) ?: continue
            val x = if (fromStart) rect.right else rect.left
            val point = Offset(x, rect.bottom)
            androidx.compose.runtime.key(fromStart) {
                SelectionHandle(
                    point = if (draggingStart == fromStart) currentDragWindowPosition else point,
                    onStart = {
                        val fixedId = if (fromStart) selection.keys.last() else selection.keys.first()
                        val fixedIndex = currentVerses.indexOfFirst { it.verse.id == fixedId }
                        selectionController.startHandle(selection, fromStart, fixedIndex)
                        currentDragWindowPosition = rect.center
                        draggingStart = fromStart
                        isDraggingSelection = true
                        selectionController.extendTo(currentDragWindowPosition)
                    },
                    onMove = { delta ->
                        currentDragWindowPosition += delta
                        selectionController.extendTo(currentDragWindowPosition)
                    },
                    onFinish = ::finishSelection,
                )
            }
        }
        val positionProvider = SelectionToolbarPositionProvider(selectionBounds, gap, handles = true)
        if (!isDraggingSelection) Popup(
            popupPositionProvider = positionProvider,
            properties = PopupProperties(dismissOnClickOutside = false),
            onDismissRequest = { dismissSelection() },
        ) {
            SelectionToolbar(
                onHighlight = {
                    poemViewModel.highlight(selection, HighlightColors.Default.toArgb()) { inserted ->
                        committedHighlights = inserted
                    }
                    pendingSelection = null
                },
                onCopy = {
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("جام سخن", selectedText)
                    clipboard.setPrimaryClip(clip)
                    dismissSelection()
                },
                onMeaning = { showMeaningSheet = true },
            )
        }
    }

    PoemScreenBottomToolBar(selectMode, modifier, selectedVerses) {
        selectMode = false
        selectedVerses.clear()
    }
}

/** Window coordinates include the complete visible lines, independent of drag direction. */
internal class SelectionToolbarPositionProvider(
    private val bounds: Rect,
    private val gap: Int,
    private val handles: Boolean = false,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - gap).coerceAtLeast(gap)
        val x = (bounds.center.x - popupContentSize.width / 2).toInt().coerceIn(gap, maxX)
        val above = bounds.top.toInt() - gap - popupContentSize.height
        val below = bounds.bottom.toInt() + if (handles) gap * 2 else gap
        val maxY = (windowSize.height - popupContentSize.height - gap).coerceAtLeast(gap)
        val y = when {
            above >= gap -> above
            below <= maxY -> below
            // A selection taller than the viewport leaves only the reader header free.
            else -> gap
        }
        return IntOffset(x, y.coerceIn(gap, maxY))
    }
}

/** Joins the selected verse-local spans into the plain text shown/copied for a selection. */
private fun buildSelectedText(
    verses: List<VerseWithHighlights>,
    selection: Map<Long, CharSpan>,
): String {
    val orderedSelectedVerses = verses
        .filter { selection.containsKey(it.verse.id) }
        .sortedBy { it.verse.id }
    return orderedSelectedVerses.joinToString("\n") { verseWithHighlights ->
        val span = selection.getValue(verseWithHighlights.verse.id)
        val text = verseWithHighlights.verse.text
        text.substring(span.start.coerceIn(0, text.length), span.end.coerceIn(0, text.length))
    }
}

/**
 * Given one tapped [Highlight], collects every highlight sharing its [Highlight.groupId] — all
 * the rows one multi-verse selection created together, matching the same key
 * BookmarkCategoriesViewModel uses to merge highlights for display. Tapping any part of a
 * multi-verse highlight should act on the whole thing, not just that one row.
 */
private fun resolveHighlightGroup(
    verses: List<VerseWithHighlights>,
    tapped: Highlight,
): List<Highlight> =
    verses.flatMap { it.highlights }
        .filter { it.groupId == tapped.groupId }
        .sortedBy { it.verseId }

/**
 * Resolves drag endpoints into per-verse spans using the full verse list, not just whichever
 * verses happen to be composed right now — a long drag can scroll the anchor (or any verse in
 * between) out of the LazyColumn's composition window well before the drag ends.
 */
private fun resolveSelection(
    verses: List<VerseWithHighlights>,
    endpoints: SelectionEndpoints,
): Map<Long, CharSpan>? {
    val anchorIdx = verses.indexOfFirst { it.verse.id == endpoints.anchorVerseId }
    val currentIdx = verses.indexOfFirst { it.verse.id == endpoints.currentVerseId }
    if (anchorIdx == -1 || currentIdx == -1) return null

    if (anchorIdx == currentIdx) {
        val lo = minOf(endpoints.anchorWordStart, endpoints.currentWordStart)
        val hi = maxOf(endpoints.anchorWordEnd, endpoints.currentWordEnd)
        return mapOf(endpoints.anchorVerseId to CharSpan(lo, hi))
    }

    val forward = anchorIdx < currentIdx
    val lowIdx = if (forward) anchorIdx else currentIdx
    val highIdx = if (forward) currentIdx else anchorIdx
    val lowStart = if (forward) endpoints.anchorWordStart else endpoints.currentWordStart
    val highEnd = if (forward) endpoints.currentWordEnd else endpoints.anchorWordEnd

    val result = mutableMapOf<Long, CharSpan>()
    for (i in lowIdx..highIdx) {
        val verse = verses[i].verse
        result[verse.id] = when (i) {
            lowIdx -> CharSpan(lowStart, verse.text.length)
            highIdx -> CharSpan(0, highEnd)
            else -> CharSpan(0, verse.text.length)
        }
    }
    return result
}

private fun Modifier.verticalReveal(fraction: Float): Modifier = this
    .clipToBounds()
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val revealedHeight = (placeable.height * fraction.coerceIn(0f, 1f)).toInt()

        layout(placeable.width, revealedHeight) {
            placeable.place(0, 0)
        }
    }

@Composable
private fun HighlightHintMessage(viewModel: PoemViewModel) {
    Row(
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.primary90)
            .padding(vertical = Dimens.space8)
            .fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .padding(start = Dimens.space12)
                .weight(2.0f),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Text(
                text = stringResource(R.string.HIGHLIGHT_HINT_MESSAGE),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Clip,
                color = MaterialTheme.colorScheme.primary20
            )
        }
        IconButton(
            onClick = {
                viewModel.onHighlightHintDismissed()
            }) {
            Icon(
                imageVector = Icons.Default.Close, contentDescription = "close",
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary20
            )
        }
    }
}
