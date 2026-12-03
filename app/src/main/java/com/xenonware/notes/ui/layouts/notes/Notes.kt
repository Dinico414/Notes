package com.xenonware.notes.ui.layouts.notes

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.PredictiveBackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xenon.mylibrary.ActivityScreen
import com.xenon.mylibrary.rememberAdaptiveDrawerState
import com.xenon.mylibrary.res.FloatingToolbarContent
import com.xenon.mylibrary.res.GoogleProfilBorder
import com.xenon.mylibrary.res.GoogleProfilePicture
import com.xenon.mylibrary.res.SpannedModeFAB
import com.xenon.mylibrary.res.ToolbarSlot
import com.xenon.mylibrary.res.XenonDialog
import com.xenon.mylibrary.res.XenonSnackbar
import com.xenon.mylibrary.theme.DeviceConfigProvider
import com.xenon.mylibrary.theme.LocalCoverMode
import com.xenon.mylibrary.theme.LocalDeviceConfig
import com.xenon.mylibrary.theme.QuicksandTitleVariable
import com.xenon.mylibrary.values.ExtraLargePadding
import com.xenon.mylibrary.values.LargestPadding
import com.xenon.mylibrary.values.LargestSpacing
import com.xenon.mylibrary.values.MediumLargePadding
import com.xenon.mylibrary.values.MediumPadding
import com.xenon.mylibrary.values.MediumSpacer
import com.xenon.mylibrary.values.NoSpacing
import com.xenon.mylibrary.values.SmallPadding
import com.xenon.mylibrary.values.SmallSpacing
import com.xenon.mylibrary.values.ToolBarHeight
import com.xenonware.notes.R
import com.xenonware.notes.data.SharedPreferenceManager
import com.xenonware.notes.presentation.sign_in.GoogleAuthUiClient
import com.xenonware.notes.presentation.sign_in.SignInViewModel
import com.xenonware.notes.ui.layouts.NoteCard
import com.xenonware.notes.ui.res.ListContent
import com.xenonware.notes.ui.res.sheets.AudioViewType
import com.xenonware.notes.ui.res.sheets.ListItem
import com.xenonware.notes.ui.res.sheets.NoteAudioSheet
import com.xenonware.notes.ui.res.sheets.NoteListSheet
import com.xenonware.notes.ui.res.sheets.NoteSketchSheet
import com.xenonware.notes.ui.res.sheets.NoteTextSheet
import com.xenonware.notes.ui.theme.LocalIsDarkTheme
import com.xenonware.notes.ui.theme.XenonTheme
import com.xenonware.notes.ui.theme.extendedMaterialColorScheme
import com.xenonware.notes.ui.theme.noteBlueDark
import com.xenonware.notes.ui.theme.noteBlueLight
import com.xenonware.notes.ui.theme.noteGreenDark
import com.xenonware.notes.ui.theme.noteGreenLight
import com.xenonware.notes.ui.theme.noteOrangeDark
import com.xenonware.notes.ui.theme.noteOrangeLight
import com.xenonware.notes.ui.theme.notePurpleDark
import com.xenonware.notes.ui.theme.notePurpleLight
import com.xenonware.notes.ui.theme.noteRedDark
import com.xenonware.notes.ui.theme.noteRedLight
import com.xenonware.notes.ui.theme.noteTurquoiseDark
import com.xenonware.notes.ui.theme.noteTurquoiseLight
import com.xenonware.notes.ui.theme.noteYellowDark
import com.xenonware.notes.ui.theme.noteYellowLight
import com.xenonware.notes.util.audio.GlobalAudioPlayer
import com.xenonware.notes.util.text.fromRichTextJson
import com.xenonware.notes.viewmodel.LayoutType
import com.xenonware.notes.viewmodel.NoteEditingViewModel
import com.xenonware.notes.viewmodel.NotesLayoutType
import com.xenonware.notes.viewmodel.NotesViewModel
import com.xenonware.notes.viewmodel.classes.NoteType
import com.xenonware.notes.viewmodel.classes.NotesItems
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun Notes(
    viewModel: NotesViewModel = viewModel(),
    noteEditingViewModel: NoteEditingViewModel = viewModel(),
    layoutType: LayoutType = LayoutType.SMALL,
    isLandscape: Boolean = false,
    onOpenSettings: () -> Unit,
    appSize: IntSize,
) {
    if (LocalCoverMode.current) {
        NotesCover(
            viewModel = viewModel,
            noteEditingViewModel = noteEditingViewModel,
            layoutType = layoutType,
            isLandscape = isLandscape,
            onOpenSettings = onOpenSettings,
            appSize = appSize,
        )
    } else {
        NotesCompact(
            viewModel = viewModel,
            noteEditingViewModel = noteEditingViewModel,
            layoutType = layoutType,
            isLandscape = isLandscape,
            onOpenSettings = onOpenSettings,
            appSize = appSize,
        )
    }
}

// ============================================================================
// Shared: note list / grid + empty states
// ============================================================================

@Composable
internal fun NotesList(
    viewModel: NotesViewModel,
    noteItemsWithHeaders: List<Any>,
    currentSearchQuery: String,
    lazyListState: LazyListState,
    notesLayoutType: NotesLayoutType,
    currentListMaxLines: Int,
    currentGridColumns: Int,
    gridMaxLines: Int,
    isAnyNoteSheetOpen: Boolean,
    selectedNoteIds: Set<Int>,
    onSelectItem: (Int) -> Unit,
    onEditItem: (NotesItems) -> Unit,
    scaffoldPadding: PaddingValues,
    useVerticalToolbar: Boolean = false,
) {
    val isCoverMode = LocalCoverMode.current
    val isSelectionModeActive = selectedNoteIds.isNotEmpty()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (isCoverMode) NoSpacing else LargestSpacing,
                    // In landscape the action rail is a column docked to the right edge, so the
                    // list has to keep clear of it horizontally - otherwise the last card slides
                    // underneath the rail and its buttons. Cover mode has no rail.
                    end = when {
                        isCoverMode -> NoSpacing
                        useVerticalToolbar -> RailWidth + LargestSpacing
                        else -> LargestSpacing
                    },
                )
        ) {
            NotesListBody(
                viewModel = viewModel,
                noteItemsWithHeaders = noteItemsWithHeaders,
                currentSearchQuery = currentSearchQuery,
                lazyListState = lazyListState,
                notesLayoutType = notesLayoutType,
                currentListMaxLines = currentListMaxLines,
                currentGridColumns = currentGridColumns,
                gridMaxLines = gridMaxLines,
                isAnyNoteSheetOpen = isAnyNoteSheetOpen,
                selectedNoteIds = selectedNoteIds,
                isSelectionModeActive = isSelectionModeActive,
                onSelectItem = onSelectItem,
                onEditItem = onEditItem,
                scaffoldPadding = scaffoldPadding,
                isCoverMode = isCoverMode,
                useVerticalToolbar = useVerticalToolbar,
            )
        }
    }
}

@Composable
private fun ColumnScope.NotesListBody(
    viewModel: NotesViewModel,
    noteItemsWithHeaders: List<Any>,
    currentSearchQuery: String,
    lazyListState: LazyListState,
    notesLayoutType: NotesLayoutType,
    currentListMaxLines: Int,
    currentGridColumns: Int,
    gridMaxLines: Int,
    isAnyNoteSheetOpen: Boolean,
    selectedNoteIds: Set<Int>,
    isSelectionModeActive: Boolean,
    onSelectItem: (Int) -> Unit,
    onEditItem: (NotesItems) -> Unit,
    scaffoldPadding: PaddingValues,
    isCoverMode: Boolean,
    useVerticalToolbar: Boolean,
) {
    if (noteItemsWithHeaders.isEmpty()) {
        val emptyText =
            if (currentSearchQuery.isBlank()) R.string.no_notes_message
            else R.string.no_search_results

        Box(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (isCoverMode) Modifier.padding(scaffoldPadding)
                    else Modifier.padding(
                        top = scaffoldPadding.calculateTopPadding(),
                        bottom = scaffoldPadding.calculateBottomPadding(),
                    )
                )
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(emptyText),
                fontFamily = QuicksandTitleVariable,
                style = MaterialTheme.typography.titleLarge
            )
        }
        return
    }

    // The floating toolbar is drawn *over* the list in the normal presentation, so the list has to
    // reserve room for it or the last note ends up underneath it. With the landscape rail the only
    // bottom element is the search field, which is shorter than the full bar; the space it needs
    // is handled by the column's end padding plus `useVerticalToolbar` in NotesList. Cover mode
    // instead receives the toolbar's height through its own Scaffold bottom bar, so adding it
    // there would double-count.
    val contentPadding = PaddingValues(
        top = ExtraLargePadding,
        bottom = when {
            isCoverMode -> scaffoldPadding.calculateBottomPadding() + MediumPadding
            useVerticalToolbar -> scaffoldPadding.calculateBottomPadding() + MediumPadding
            else -> scaffoldPadding.calculateBottomPadding() + ToolBarHeight + MediumPadding * 2
        }
    )

    when (notesLayoutType) {
        NotesLayoutType.LIST -> {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.weight(1f),
                contentPadding = contentPadding
            ) {
                itemsIndexed(
                    items = noteItemsWithHeaders,
                    key = { _, item ->
                        if (isCoverMode) {
                            if (item is NotesItems) "note_${item.id}"
                            else "header_${item.hashCode()}"
                        } else {
                            if (item is NotesItems) item.id else item.hashCode()
                        }
                    },
                    contentType = { _, item ->
                        if (item is NotesItems) item.noteType else "HEADER"
                    }
                ) { index, item ->
                    when (item) {
                        is String -> {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontStyle = FontStyle.Italic
                                ),
                                fontWeight = FontWeight.Thin,
                                textAlign = TextAlign.Start,
                                fontFamily = QuicksandTitleVariable,
                                color = if (isCoverMode) Color.White
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = if (index == 0) 0.dp else LargestPadding,
                                        bottom = SmallPadding,
                                        start = SmallPadding,
                                        end = LargestPadding
                                    )
                            )
                        }

                        is NotesItems -> {
                            NoteCard(
                                item = item,
                                notesViewModel = viewModel,
                                isSelected = selectedNoteIds.contains(item.id),
                                isSelectionModeActive = isSelectionModeActive,
                                onSelectItem = { onSelectItem(item.id) },
                                onEditItem = onEditItem,
                                maxLines = currentListMaxLines,
                                isNoteSheetOpen = isAnyNoteSheetOpen
                            )

                            val isLastItemInListOrNextIsHeader =
                                index == noteItemsWithHeaders.lastIndex ||
                                        (index + 1 < noteItemsWithHeaders.size &&
                                                noteItemsWithHeaders[index + 1] is String)

                            if (!isLastItemInListOrNextIsHeader) {
                                Spacer(modifier = Modifier.height(MediumPadding))
                            }
                        }
                    }
                }
            }
        }

        NotesLayoutType.GRID -> {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(currentGridColumns),
                modifier = Modifier.weight(1f),
                contentPadding = contentPadding,
                horizontalArrangement = Arrangement.spacedBy(MediumPadding),
                verticalItemSpacing = MediumPadding
            ) {
                items(
                    items = noteItemsWithHeaders.filterIsInstance<NotesItems>(),
                    key = { it.id },
                    contentType = { it.noteType }
                ) { item ->
                    NoteCard(
                        item = item,
                        notesViewModel = viewModel,
                        isSelected = selectedNoteIds.contains(item.id),
                        isSelectionModeActive = isSelectionModeActive,
                        onSelectItem = { onSelectItem(item.id) },
                        onEditItem = onEditItem,
                        maxLines = gridMaxLines,
                        isNoteSheetOpen = isAnyNoteSheetOpen
                    )
                }
            }
        }
    }
}

// ============================================================================
// Shared: edit routing
// ============================================================================

internal fun noteEditHandler(
    viewModel: NotesViewModel,
    noteEditingViewModel: NoteEditingViewModel,
    colorThemeMap: Map<ULong, String>,
    listItemsState: MutableList<ListItem>,
    setEditingNoteId: (Int?) -> Unit,
    setTitleState: (String) -> Unit,
    setDescriptionState: (String) -> Unit,
    setEditingNoteColor: (ULong?) -> Unit,
    setSelectedLabelId: (String?) -> Unit,
    setNextListItemId: (Long) -> Unit,
    setSearchActive: (Boolean) -> Unit,
    setAudioViewType: (AudioViewType) -> Unit,
    setSketchPaths: (String?) -> Unit,
): (NotesItems) -> Unit = { itemToEdit ->
    val theme = colorThemeMap[itemToEdit.color?.toULong()] ?: "Default"
    val labelId = itemToEdit.labels.firstOrNull()

    setEditingNoteId(itemToEdit.id)
    setTitleState(itemToEdit.title)
    setDescriptionState(itemToEdit.description ?: "")
    setEditingNoteColor(itemToEdit.color?.toULong())
    setSelectedLabelId(labelId)
    listItemsState.clear()
    setNextListItemId(0L)

    var nextId = 0L
    itemToEdit.description?.let { desc ->
        val parsedItems = desc.split("\n").mapNotNull { line ->
            if (line.isBlank()) null
            else {
                val isChecked = line.startsWith("[x]")
                val text = if (isChecked) line.substringAfter("[x] ").trim()
                else line.substringAfter("[ ] ").trim()
                ListItem(nextId++, text, isChecked)
            }
        }
        listItemsState.addAll(parsedItems)
    }

    setSearchActive(false)
    viewModel.setSearchQuery("")

    when (itemToEdit.noteType) {
        NoteType.TEXT -> {
            noteEditingViewModel.setTextTitle(itemToEdit.title)
            noteEditingViewModel.setTextContent(itemToEdit.description ?: "")
            noteEditingViewModel.setTextTheme(theme)
            noteEditingViewModel.setTextLabelId(labelId)
            noteEditingViewModel.setTextIsOffline(itemToEdit.isOffline)
            noteEditingViewModel.setTextIsBold(false)
            noteEditingViewModel.setTextIsItalic(false)
            noteEditingViewModel.setTextIsUnderlined(false)
            noteEditingViewModel.setTextFontSizeIndex(1)
            viewModel.showTextCard()
        }

        NoteType.LIST -> {
            noteEditingViewModel.setListTitle(itemToEdit.title)
            noteEditingViewModel.setListTheme(theme)
            noteEditingViewModel.setListLabelId(labelId)
            noteEditingViewModel.setListIsOffline(itemToEdit.isOffline)
            noteEditingViewModel.setListItems(listItemsState.toList())
            viewModel.showListCard()
        }

        NoteType.AUDIO -> {
            noteEditingViewModel.setAudioTitle(itemToEdit.title)
            noteEditingViewModel.setAudioTheme(theme)
            noteEditingViewModel.setAudioLabelId(labelId)
            noteEditingViewModel.setAudioIsOffline(itemToEdit.isOffline)
            viewModel.showAudioCard()
            setAudioViewType(AudioViewType.Waveform)
        }

        NoteType.SKETCH -> {
            setSketchPaths(itemToEdit.description)
            viewModel.showSketchCard()
        }
    }
}

// ============================================================================
// Shared: predictive back + dialogs
// ============================================================================

@Composable
internal fun NotesPredictiveBackHandler(
    isAnyNoteSheetOpen: Boolean,
    onBackProgressChange: (Float) -> Unit,
    onDismissRequest: () -> Unit,
) {
    PredictiveBackHandler(enabled = isAnyNoteSheetOpen) { progressFlow ->
        try {
            progressFlow.collect { event ->
                onBackProgressChange(event.progress)
            }
            onDismissRequest()
        } catch (_: CancellationException) {
            onBackProgressChange(0f)
        }
    }

    LaunchedEffect(isAnyNoteSheetOpen) {
        if (!isAnyNoteSheetOpen) {
            delay(200.milliseconds)
            onBackProgressChange(0f)
        }
    }
}

@Composable
internal fun NotesUnsavedChangesDialog(
    showUnsavedChangesDialog: Boolean,
    onShowUnsavedChangesDialogChange: (Boolean) -> Unit,
    dismissAction: () -> Unit,
) {
    if (!showUnsavedChangesDialog) return

    XenonDialog(
        onDismissRequest = { onShowUnsavedChangesDialogChange(false) },
        properties = DialogProperties(usePlatformDefaultWidth = true),
        title = stringResource(R.string.unsaved_changes),
        confirmButtonText = stringResource(R.string.proceed),
        onConfirmButtonClick = {
            onShowUnsavedChangesDialogChange(false)
            dismissAction()
        },
        containerColor = MaterialTheme.colorScheme.errorContainer,
        dismissIconButtonContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
        dismissIconButtonContentColor = MaterialTheme.colorScheme.onErrorContainer.copy(
            alpha = 0.8f
        ),
        confirmContainerColor = MaterialTheme.colorScheme.error,
        confirmContentColor = MaterialTheme.colorScheme.onError,
        content = {
            Text(stringResource(R.string.warning_datalost))
        },
    )
}

private val DrawerWidth = 360.dp
private val RailWidth = 72.dp

@SuppressLint("ConfigurationScreenWidthHeight")
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun NotesCover(
    viewModel: NotesViewModel = viewModel(),
    noteEditingViewModel: NoteEditingViewModel = viewModel(),
    layoutType: LayoutType = LayoutType.COVER,
    isLandscape: Boolean = false,
    onOpenSettings: () -> Unit,
    appSize: IntSize,
) {
    DeviceConfigProvider(appSize = appSize) {
        // ============================================================================
        // 1. Device, Screen & Layout Configuration
        // ============================================================================
        val deviceConfig = LocalDeviceConfig.current
        var backProgress by remember { mutableFloatStateOf(0f) }
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current

        val density = LocalDensity.current
        val screenWidthDp = with(density) { appSize.width.toDp() }.value.toInt()

        // ============================================================================
        // 2. Persistence / State Saver Helpers
        // ============================================================================
        val uLongSaver = Saver<ULong?, String>(
            save = { it?.toString() ?: "null" },
            restore = { if (it == "null") null else it.toULong() }
        )
        // ============================================================================
        // 3. Currently Editing Note (shared across all note types)
        // ============================================================================
        var editingNoteId by rememberSaveable { mutableStateOf<Int?>(null) }
        var titleState by rememberSaveable { mutableStateOf("") }
        var descriptionState by rememberSaveable { mutableStateOf("") }
        var editingNoteColor by rememberSaveable(stateSaver = uLongSaver) { mutableStateOf(null) }
        var selectedLabelId by rememberSaveable { mutableStateOf<String?>(null) }

        // ============================================================================
        // 4. Controls / Triggers
        // ============================================================================
        var saveTrigger by remember { mutableStateOf(false) }
        var addListItemTrigger by remember { mutableStateOf(false) }

        // ============================================================================
        // 5. Which Editor Sheet is Open
        // ============================================================================
        val showTextNoteCard by viewModel.showTextCard.collectAsStateWithLifecycle()
        val showListNoteCard by viewModel.showListCard.collectAsStateWithLifecycle()
        val showAudioNoteCard by viewModel.showAudioCard.collectAsStateWithLifecycle()
        val showSketchNoteCard by viewModel.showSketchCard.collectAsStateWithLifecycle()

        // ============================================================================
        // 6. Text Note Editor Specific
        // ============================================================================
        val textSizes = listOf(16.sp, 20.sp, 24.sp, 28.sp)
        val vmFontSizeIndex by noteEditingViewModel.textFontSizeIndex.collectAsState()
        var currentSizeIndex by remember { mutableIntStateOf(vmFontSizeIndex) }
        val editorFontSize = textSizes[currentSizeIndex]

        // ============================================================================
        // 7. List Note Editor Specific
        // ============================================================================
        val listTextSizes = remember { listOf(16.sp, 20.sp, 24.sp, 28.sp) }
        var currentListSizeIndex by rememberSaveable { mutableIntStateOf(1) }
        val listEditorFontSize = listTextSizes[currentListSizeIndex]

        val listItemsState = rememberSaveable(
            saver = listSaver(
                save = { list: List<ListItem> -> list.map { it.id.toString() + "," + it.text + "," + it.isChecked.toString() } },
                restore = { list ->
                    list.map { str ->
                        val parts = str.split(",")
                        ListItem(parts[0].toLong(), parts[1], parts[2].toBoolean())
                    }.toMutableStateList()
                }
            )
        ) { mutableStateListOf() }

        var nextListItemId by rememberSaveable { mutableLongStateOf(0L) }

        // ============================================================================
        // 8. Audio Note Editor Specific
        // ============================================================================
        var selectedAudioViewType by rememberSaveable { mutableStateOf(AudioViewType.Waveform) }

        // ============================================================================
        // 9. Sketch / Drawing Note Editor Specific
        // ============================================================================
        var showSketchSizePopup by remember { mutableStateOf(false) }
        var showColorPicker by remember { mutableStateOf(false) }
        var isEraserMode by remember { mutableStateOf(false) }
        var usePressure by remember { mutableStateOf(true) }
        var currentSketchSize by remember { mutableFloatStateOf(10f) }
        val initialSketchColor = colorScheme.onSurface
        var currentSketchColor by remember { mutableStateOf(initialSketchColor) }
        var sketchPathsState by rememberSaveable { mutableStateOf<String?>(null) }
        var newSketchCounter by rememberSaveable { mutableIntStateOf(0) }

        // ============================================================================
        // 10. UI / Navigation / Interaction State
        // ============================================================================
        val hazeState = rememberHazeState()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(showTextNoteCard, showListNoteCard, showAudioNoteCard, showSketchNoteCard) {
            if (showTextNoteCard || showListNoteCard || showAudioNoteCard || showSketchNoteCard) {
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        }

        val lazyListState = rememberLazyListState()

        var selectedNoteIds by remember { mutableStateOf(emptySet<Int>()) }
        val isSelectionModeActive = selectedNoteIds.isNotEmpty()

        var isAddModeActive by rememberSaveable { mutableStateOf(false) }
        var isSearchActive by rememberSaveable { mutableStateOf(false) }

        var showResizeValue by remember { mutableStateOf(false) }
        var resizeTimerKey by remember { mutableIntStateOf(0) }
        var showUnsavedChangesDialog by remember { mutableStateOf(false) }

        // ============================================================================
        // 11. ViewModel-derived / Layout Settings
        // ============================================================================
        val noteItemsWithHeaders = viewModel.noteItems

        val currentSearchQuery by viewModel.searchQuery.collectAsState()
        val notesLayoutType by viewModel.notesLayoutType.collectAsState()

        val listItemLineCount by viewModel.listItemLineCount.collectAsState()
        val gridColumnCount by viewModel.gridColumnCount.collectAsState()

        val currentListMaxLines = when (listItemLineCount) {
            3 -> 3
            9 -> 9
            else -> Int.MAX_VALUE
        }
        val currentGridColumns = gridColumnCount
        val gridMaxLines = 10

        val allLabels by viewModel.labels.collectAsState()

        // ============================================================================
        // 12. Theme & Color Related – forced for cover mode
        // ============================================================================
        val colorThemeMap = remember {
            mapOf(
                noteRedLight.value to "Red",
                noteRedDark.value to "Red",
                noteOrangeLight.value to "Orange",
                noteOrangeDark.value to "Orange",
                noteYellowLight.value to "Yellow",
                noteYellowDark.value to "Yellow",
                noteGreenLight.value to "Green",
                noteGreenDark.value to "Green",
                noteTurquoiseLight.value to "Turquoise",
                noteTurquoiseDark.value to "Turquoise",
                noteBlueLight.value to "Blue",
                noteBlueDark.value to "Blue",
                notePurpleLight.value to "Purple",
                notePurpleDark.value to "Purple"
            )
        }

        val themeColorMap = remember {
            mapOf(
                "Red" to noteRedLight.value,
                "Orange" to noteOrangeLight.value,
                "Yellow" to noteYellowLight.value,
                "Green" to noteGreenLight.value,
                "Turquoise" to noteTurquoiseLight.value,
                "Blue" to noteBlueLight.value,
                "Purple" to notePurpleLight.value
            )
        }

        val vmTextTheme by noteEditingViewModel.textTheme.collectAsState()
        val vmListTheme by noteEditingViewModel.listTheme.collectAsState()
        val vmAudioTheme by noteEditingViewModel.audioTheme.collectAsState()
        val vmSketchTheme by noteEditingViewModel.sketchTheme.collectAsState()

        val selectedNoteTheme = when {
            showTextNoteCard -> vmTextTheme
            showListNoteCard -> vmListTheme
            showAudioNoteCard -> vmAudioTheme
            showSketchNoteCard -> vmSketchTheme
            else -> colorThemeMap[editingNoteColor] ?: "Default"
        }

        val isBlackedOut = true

        // ============================================================================
        // 13. Authentication & Preferences
        // ============================================================================
        val googleAuthUiClient = remember {
            GoogleAuthUiClient(
                context = context.applicationContext
            )
        }

        val signInViewModel: SignInViewModel = viewModel()

        val notes = noteItemsWithHeaders.filterIsInstance<NotesItems>()

        // ============================================================================
        // 14. Small Utility Functions & Effects
        // ============================================================================
        fun onResizeClick() {
            when (notesLayoutType) {
                NotesLayoutType.LIST -> viewModel.cycleListItemLineCount()
                NotesLayoutType.GRID -> viewModel.cycleGridColumnCount(screenWidthDp)
            }
            showResizeValue = true
            resizeTimerKey++
            scope.launch {
                lazyListState.scrollToItem(0)
            }
        }

        fun onListTextResizeClick() {
            currentListSizeIndex = (currentListSizeIndex + 1) % listTextSizes.size
        }

        fun resetNoteState() {
            editingNoteId = null
            titleState = ""
            descriptionState = ""
            editingNoteColor = null
            listItemsState.clear()
            nextListItemId = 0L
            selectedAudioViewType = AudioViewType.Waveform
            selectedLabelId = null
            noteEditingViewModel.clearAllStates()
            sketchPathsState = null
            isEraserMode = false
            usePressure = true
            showColorPicker = false
            showSketchSizePopup = false
            currentSketchColor = initialSketchColor
            currentSketchSize = 10f
        }

        LaunchedEffect(resizeTimerKey) {
            if (showResizeValue) {
                delay(2000.milliseconds)
                showResizeValue = false
            }
        }

        LaunchedEffect(currentSizeIndex) {
            if (currentSizeIndex != vmFontSizeIndex) {
                noteEditingViewModel.setTextFontSizeIndex(currentSizeIndex)
            }
        }

        val isAnyNoteSheetOpen =
            showTextNoteCard || showSketchNoteCard || showAudioNoteCard || showListNoteCard

        val dismissAction = {
            viewModel.hideTextCard()
            viewModel.hideListCard()
            viewModel.hideAudioCard()
            viewModel.hideSketchCard()
            isSearchActive = false
            viewModel.setSearchQuery("")
            resetNoteState()
        }

        val hasUnsavedChanges = {
            val originalNote = editingNoteId?.let { id ->
                viewModel.noteItems.filterIsInstance<NotesItems>().find { it.id == id }
            }
            when {
                showTextNoteCard -> {
                    val vmState = noteEditingViewModel.textTitle.value
                    val vmContent = noteEditingViewModel.textContent.value
                    val vmTheme = noteEditingViewModel.textTheme.value
                    val vmLabelId = noteEditingViewModel.textLabelId.value
                    val vmIsOffline = noteEditingViewModel.textIsOffline.value

                    if (originalNote == null) { // New note
                        vmState.isNotBlank() || vmContent.fromRichTextJson().text.trim()
                            .isNotEmpty()
                    } else { // Existing note
                        originalNote.title != vmState.trim() ||
                                (originalNote.description ?: "") != vmContent ||
                                (colorThemeMap[originalNote.color?.toULong()]
                                    ?: "Default") != vmTheme ||
                                (originalNote.labels.firstOrNull()) != vmLabelId ||
                                originalNote.isOffline != vmIsOffline
                    }
                }

                showListNoteCard -> {
                    val vmTitle = noteEditingViewModel.listTitle.value
                    val vmItems = noteEditingViewModel.listItems.value
                    val vmTheme = noteEditingViewModel.listTheme.value
                    val vmLabelId = noteEditingViewModel.listLabelId.value
                    val vmIsOffline = noteEditingViewModel.listIsOffline.value

                    if (originalNote == null) {
                        vmTitle.isNotBlank() || vmItems.any { it.text.isNotBlank() }
                    } else {
                        val currentItemsDescription = vmItems.joinToString("\n") {
                            "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                        }
                        originalNote.title != vmTitle.trim() ||
                                (originalNote.description ?: "") != currentItemsDescription ||
                                (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmTheme ||
                                originalNote.labels.firstOrNull() != vmLabelId ||
                                originalNote.isOffline != vmIsOffline
                    }
                }

                showAudioNoteCard -> {
                    val vmTitle = noteEditingViewModel.audioTitle.value
                    val vmUniqueId = noteEditingViewModel.audioUniqueId.value
                    val vmTheme = noteEditingViewModel.audioTheme.value
                    val vmLabelId = noteEditingViewModel.audioLabelId.value
                    val vmIsOffline = noteEditingViewModel.audioIsOffline.value

                    if (originalNote == null) {
                        vmTitle.isNotBlank() && !vmUniqueId.isNullOrBlank()
                    } else {
                        originalNote.title != vmTitle.trim() ||
                                (originalNote.description ?: "") != vmUniqueId ||
                                (colorThemeMap[originalNote.color?.toULong()]
                                    ?: "Default") != vmTheme ||
                                originalNote.labels.firstOrNull() != vmLabelId ||
                                originalNote.isOffline != vmIsOffline
                    }
                }

                showSketchNoteCard -> {
                    val vmTheme = colorThemeMap[editingNoteColor] ?: "Default"
                    val vmLabelId = selectedLabelId
                    if (originalNote == null) {
                        titleState.isNotBlank() || (sketchPathsState != null && sketchPathsState != "[]")
                    } else {
                        originalNote.title != titleState.trim() ||
                                originalNote.description != sketchPathsState ||
                                (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmTheme ||
                                originalNote.labels.firstOrNull() != vmLabelId
                    }
                }

                else -> false
            }
        }

        val handleDismissRequest = {
            if (hasUnsavedChanges()) {
                backProgress = 0f
                showUnsavedChangesDialog = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            } else {
                dismissAction()
            }
        }


        val textEditorContent: @Composable (RowScope.() -> Unit)? = if (showTextNoteCard) {
            @Composable {
                XenonTheme(
                    darkTheme = true,
                    useRedTheme = selectedNoteTheme == "Red",
                    useOrangeTheme = selectedNoteTheme == "Orange",
                    useYellowTheme = selectedNoteTheme == "Yellow",
                    useGreenTheme = selectedNoteTheme == "Green",
                    useTurquoiseTheme = selectedNoteTheme == "Turquoise",
                    useBlueTheme = selectedNoteTheme == "Blue",
                    usePurpleTheme = selectedNoteTheme == "Purple",
                    dynamicColor = selectedNoteTheme == "Default"
                ) {
                    val vmIsBold by noteEditingViewModel.textIsBold.collectAsState()
                    val vmIsItalic by noteEditingViewModel.textIsItalic.collectAsState()
                    val vmIsUnderlined by noteEditingViewModel.textIsUnderlined.collectAsState()
                    val vmFontSizeIndex by noteEditingViewModel.textFontSizeIndex.collectAsState()

                    Row {
                        val toggledColor = colorScheme.primary
                        val defaultColor = Color.Transparent
                        val toggledIconColor = colorScheme.onPrimary
                        val defaultIconColor = colorScheme.onSurface
                        FilledIconButton(
                            onClick = { noteEditingViewModel.setTextIsBold(!vmIsBold) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsBold) toggledColor else defaultColor,
                                contentColor = if (vmIsBold) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(Icons.Rounded.FormatBold, contentDescription = stringResource(R.string.bold_text))
                        }
                        FilledIconButton(
                            onClick = { noteEditingViewModel.setTextIsItalic(!vmIsItalic) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsItalic) toggledColor else defaultColor,
                                contentColor = if (vmIsItalic) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(Icons.Rounded.FormatItalic, contentDescription = stringResource(R.string.italic_text))
                        }
                        FilledIconButton(
                            onClick = { noteEditingViewModel.setTextIsUnderlined(!vmIsUnderlined) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsUnderlined) toggledColor else defaultColor,
                                contentColor = if (vmIsUnderlined) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(Icons.Rounded.FormatUnderlined, contentDescription = stringResource(R.string.underline_text))
                        }
                        IconButton(onClick = {
                            val newIndex = (vmFontSizeIndex + 1) % textSizes.size
                            currentSizeIndex = newIndex
                            noteEditingViewModel.setTextFontSizeIndex(newIndex)
                        }) {
                            Icon(Icons.Rounded.FormatSize, contentDescription = stringResource(R.string.change_text_size))
                        }
                    }
                }
            }
        } else null

        val listEditorContent: @Composable (RowScope.() -> Unit)? = if (showListNoteCard) {
            @Composable {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalButton(
                        onClick = { addListItemTrigger = true },
                        modifier = Modifier
                            .width(140.dp)
                            .height(56.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colorScheme.tertiary,
                            contentColor = colorScheme.onTertiary
                        )
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_new_item_to_list)
                        )
                    }
                    IconButton(onClick = ::onListTextResizeClick) {
                        Icon(
                            Icons.Rounded.FormatSize,
                            contentDescription = stringResource(R.string.change_text_size)
                        )
                    }
                }
            }
        } else null

        val audioEditorContent: @Composable (RowScope.() -> Unit)? = if (showAudioNoteCard) {
            @Composable {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val waveformCornerTopStart by animateDpAsState(targetValue = 28.dp, label = "")
                    val waveformCornerBottomStart by animateDpAsState(targetValue = 28.dp, label = "")
                    val waveformCornerTopEnd by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) 28.dp else 8.dp,
                        label = ""
                    )
                    val waveformCornerBottomEnd by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) 28.dp else 8.dp,
                        label = ""
                    )
                    val animatedWaveformShape = RoundedCornerShape(
                        topStart = waveformCornerTopStart,
                        bottomStart = waveformCornerBottomStart,
                        topEnd = waveformCornerTopEnd,
                        bottomEnd = waveformCornerBottomEnd
                    )

                    val transcriptCornerTopStart by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) 28.dp else 8.dp,
                        label = ""
                    )
                    val transcriptCornerBottomStart by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) 28.dp else 8.dp,
                        label = ""
                    )
                    val transcriptCornerTopEnd by animateDpAsState(targetValue = 28.dp, label = "")
                    val transcriptCornerBottomEnd by animateDpAsState(targetValue = 28.dp, label = "")
                    val animatedTranscriptShape = RoundedCornerShape(
                        topStart = transcriptCornerTopStart,
                        bottomStart = transcriptCornerBottomStart,
                        topEnd = transcriptCornerTopEnd,
                        bottomEnd = transcriptCornerBottomEnd
                    )

                    val waveformContainerColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) colorScheme.tertiary else colorScheme.surfaceBright,
                        label = ""
                    )
                    val waveformContentColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) colorScheme.onTertiary else colorScheme.onSurface,
                        label = ""
                    )

                    val transcriptContainerColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) colorScheme.tertiary else colorScheme.surfaceBright,
                        label = ""
                    )
                    val transcriptContentColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) colorScheme.onTertiary else colorScheme.onSurface,
                        label = ""
                    )

                    FilledIconButton(
                        onClick = { selectedAudioViewType = AudioViewType.Waveform },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = waveformContainerColor,
                            contentColor = waveformContentColor
                        ),
                        shape = animatedWaveformShape,
                        modifier = Modifier
                            .width(95.dp)
                            .height(56.dp)
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = stringResource(R.string.waveform_view))
                    }
                    Spacer(Modifier.width(2.dp))
                    FilledIconButton(
                        onClick = { selectedAudioViewType = AudioViewType.Transcript },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = transcriptContainerColor,
                            contentColor = transcriptContentColor
                        ),
                        shape = animatedTranscriptShape,
                        modifier = Modifier
                            .width(95.dp)
                            .height(56.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Article, contentDescription = stringResource(R.string.transcript_view))
                    }
                }
            }
        } else null

        val sketchEditorContent: @Composable (RowScope.() -> Unit)? = if (showSketchNoteCard) {
            @Composable {
                val sketchSizes = remember { listOf(2f, 5f, 10f, 20f, 40f, 60f, 80f, 100f) }
                val maxPenSize = sketchSizes.maxOrNull() ?: 1f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                if (showSketchSizePopup) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.6f),
                                CircleShape
                            )
                            .background(colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                            .clickable { showSketchSizePopup = true; showColorPicker = false },
                        contentAlignment = Alignment.Center
                    ) {
                        val onSurface = colorScheme.onSurface
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxRadius = this.size.minDimension * 8f / 10f
                            val rectWidth = (currentSketchSize / maxPenSize) * maxRadius
                            drawRoundRect(
                                color = onSurface,
                                topLeft = Offset(
                                    x = (this.size.width - rectWidth) / 2f,
                                    y = (this.size.height - maxRadius) / 2f
                                ),
                                size = Size(width = rectWidth, height = maxRadius),
                                cornerRadius = CornerRadius(100f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(38.dp)
                            .border(
                                2.dp,
                                if (showColorPicker) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.6f),
                                CircleShape
                            )
                            .border(4.dp, colorScheme.surfaceDim, CircleShape)
                            .background(currentSketchColor, CircleShape)
                    ) {
                        IconButton(onClick = { showColorPicker = true; showSketchSizePopup = false }) {}
                    }

                    FilledIconButton(
                        onClick = { isEraserMode = !isEraserMode },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isEraserMode) colorScheme.tertiary else Color.Transparent,
                            contentColor = if (isEraserMode) colorScheme.onTertiary else colorScheme.onSurface
                        )
                    ) {
                        Icon(painter = painterResource(id = R.drawable.eraser), contentDescription = "Eraser")
                    }

                    IconButton(onClick = { usePressure = !usePressure }) {
                        Icon(
                            painter = painterResource(id = if (usePressure) R.drawable.dynamic else R.drawable.constant),
                            contentDescription = "Toggle Pressure/Speed"
                        )
                    }
                }
            }
        } else null

        val onAddModeToggle = { isAddModeActive = !isAddModeActive }

        val commonToolbarProps =
            @Composable { iconsAlphaDuration: Int, showActionIconsExceptSearch: Boolean ->
                Row {
                    val iconAlphaTarget = if (isSearchActive) 0f else 1f

                    val listIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive) 0 else 0
                        ), label = "ListIconAlpha"
                    )
                    IconButton(
                        onClick = {
                            val newLayout =
                                if (notesLayoutType == NotesLayoutType.LIST) NotesLayoutType.GRID else NotesLayoutType.LIST
                            viewModel.setNotesLayoutType(newLayout)
                            scope.launch {
                                lazyListState.scrollToItem(0)
                            }
                        },
                        modifier = Modifier.alpha(listIconAlpha),
                        enabled = !isSearchActive && showActionIconsExceptSearch
                    ) {
                        Icon(
                            imageVector = if (notesLayoutType == NotesLayoutType.LIST) Icons.Rounded.ViewStream else Icons.Rounded.ViewModule,
                            contentDescription = stringResource(R.string.change_layout),
                            tint = colorScheme.onSurface
                        )
                    }

                    val resizeIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive) 100 else 0
                        ), label = "ResizeIconAlpha"
                    )
                    IconButton(
                        onClick = ::onResizeClick,
                        modifier = Modifier.alpha(resizeIconAlpha),
                        enabled = !isSearchActive && showActionIconsExceptSearch
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            this@Row.AnimatedVisibility(
                                visible = showResizeValue,
                                enter = fadeIn(tween(0)),
                                exit = fadeOut(tween(500))
                            ) {
                                val text = when (notesLayoutType) {
                                    NotesLayoutType.LIST -> if (listItemLineCount == 3 || listItemLineCount == 9) listItemLineCount.toString() else "Max"
                                    NotesLayoutType.GRID -> gridColumnCount.toString()
                                }
                                Text(
                                    text,
                                    style = typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            }
                            this@Row.AnimatedVisibility(
                                visible = !showResizeValue,
                                enter = fadeIn(tween(500)),
                                exit = fadeOut(tween(0))
                            ) {
                                Icon(
                                    Icons.Rounded.OpenWith,
                                    contentDescription = stringResource(R.string.resize_notes),
                                    tint = colorScheme.onSurface
                                )
                            }
                        }
                    }

                    val settingsIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive) 200 else 0
                        ), label = "SettingsIconAlpha"
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.alpha(settingsIconAlpha),
                        enabled = !isSearchActive && showActionIconsExceptSearch
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = colorScheme.onSurface
                        )
                    }
                }
            }

        val fabOverride = if (showTextNoteCard) {
            @Composable {
                val vmTextTitle by noteEditingViewModel.textTitle.collectAsState()
                val vmTextContent by noteEditingViewModel.textContent.collectAsState()
                val vmTextTheme by noteEditingViewModel.textTheme.collectAsState()
                val vmTextLabelId by noteEditingViewModel.textLabelId.collectAsState()
                val vmTextIsOffline by noteEditingViewModel.textIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val hasChanges = if (originalNote == null) {
                    vmTextTitle.isNotBlank()
                } else {
                    originalNote.title != vmTextTitle.trim() ||
                            (originalNote.description ?: "") != vmTextContent ||
                            (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmTextTheme ||
                            originalNote.labels.firstOrNull() != vmTextLabelId ||
                            originalNote.isOffline != vmTextIsOffline
                }
                val canSave = vmTextTitle.isNotBlank() && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(alpha = 0.38f)
                    )
                }
            }
        } else if (showListNoteCard) {
            {
                val vmListTitle by noteEditingViewModel.listTitle.collectAsState()
                val vmListItems by noteEditingViewModel.listItems.collectAsState()
                val vmListTheme by noteEditingViewModel.listTheme.collectAsState()
                val vmListLabelId by noteEditingViewModel.listLabelId.collectAsState()
                val vmListIsOffline by noteEditingViewModel.listIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val currentItemsDescription = vmListItems.joinToString("\n") {
                    "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                }

                val hasChanges = if (originalNote == null) {
                    vmListTitle.isNotBlank() || vmListItems.any { it.text.isNotBlank() }
                } else {
                    originalNote.title != vmListTitle.trim() ||
                            (originalNote.description ?: "") != currentItemsDescription ||
                            (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmListTheme ||
                            originalNote.labels.firstOrNull() != vmListLabelId ||
                            originalNote.isOffline != vmListIsOffline
                }

                val canSave = vmListTitle.isNotBlank() && vmListItems.any { it.text.isNotBlank() } && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_list_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(alpha = 0.38f)
                    )
                }
            }
        } else if (showAudioNoteCard) {
            {
                val vmAudioTitle by noteEditingViewModel.audioTitle.collectAsState()
                val vmAudioUniqueId by noteEditingViewModel.audioUniqueId.collectAsState()
                val vmAudioTheme by noteEditingViewModel.audioTheme.collectAsState()
                val vmAudioLabelId by noteEditingViewModel.audioLabelId.collectAsState()
                val vmAudioIsOffline by noteEditingViewModel.audioIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val hasChanges = if (originalNote == null) {
                    vmAudioTitle.isNotBlank() && !vmAudioUniqueId.isNullOrBlank()
                } else {
                    originalNote.title != vmAudioTitle.trim() ||
                            (originalNote.description ?: "") != vmAudioUniqueId ||
                            (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmAudioTheme ||
                            originalNote.labels.firstOrNull() != vmAudioLabelId ||
                            originalNote.isOffline != vmAudioIsOffline
                }

                val hasAudio = vmAudioUniqueId != null
                val canSave = vmAudioTitle.isNotBlank() && hasAudio && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_audio_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(alpha = 0.38f)
                    )
                }
            }
        } else if (showSketchNoteCard) {
            {
                val vmTheme = colorThemeMap[editingNoteColor] ?: "Default"
                val vmLabelId = selectedLabelId
                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }
                val isSketchEmpty = sketchPathsState.isNullOrBlank() || sketchPathsState == "[]"

                val hasChanges = if (originalNote == null) {
                    titleState.isNotBlank() || (sketchPathsState != null && sketchPathsState != "[]")
                } else {
                    originalNote.title != titleState.trim() ||
                            originalNote.description != sketchPathsState ||
                            (colorThemeMap[originalNote.color?.toULong()] ?: "Default") != vmTheme ||
                            originalNote.labels.firstOrNull() != vmLabelId
                }
                val canSave = titleState.isNotBlank() && hasChanges && !isSketchEmpty
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_sketch_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(alpha = 0.38f)
                    )
                }
            }
        } else null

        ModalNavigationDrawer(
            drawerContent = {
                ListContent(
                    notesViewModel = viewModel,
                    signInViewModel = signInViewModel,
                    googleAuthUiClient = googleAuthUiClient,
                    onFilterSelected = { viewModel.setNoteFilterType(it) },
                    drawerState = drawerState
                )
            },
            drawerState = drawerState,
            gesturesEnabled = !isAnyNoteSheetOpen
        ) {
            NotesUnsavedChangesDialog(
                showUnsavedChangesDialog = showUnsavedChangesDialog,
                onShowUnsavedChangesDialogChange = { showUnsavedChangesDialog = it },
                dismissAction = dismissAction,
            )
            Scaffold(
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        XenonSnackbar(
                            snackbarData = data,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                },
                bottomBar = {
                    XenonTheme(
                        darkTheme = true,
                        useRedTheme = selectedNoteTheme == "Red",
                        useOrangeTheme = selectedNoteTheme == "Orange",
                        useYellowTheme = selectedNoteTheme == "Yellow",
                        useGreenTheme = selectedNoteTheme == "Green",
                        useTurquoiseTheme = selectedNoteTheme == "Turquoise",
                        useBlueTheme = selectedNoteTheme == "Blue",
                        usePurpleTheme = selectedNoteTheme == "Purple",
                        dynamicColor = selectedNoteTheme == "Default"
                    ) {
                        val bottomPaddingNavigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        val imePaddingValues = WindowInsets.ime.asPaddingValues()
                        val imeHeight = imePaddingValues.calculateBottomPadding()

                        val targetBottomPadding = remember(imeHeight, bottomPaddingNavigationBar, imePaddingValues) {
                            val calculatedPadding = if (imeHeight > bottomPaddingNavigationBar) {
                                imeHeight + MediumLargePadding
                            } else {
                                max(bottomPaddingNavigationBar, imePaddingValues.calculateTopPadding()) + MediumLargePadding
                            }
                            max(calculatedPadding, 0.dp)
                        }

                        val animatedBottomPadding by animateDpAsState(
                            targetValue = targetBottomPadding,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                            label = "bottomPaddingAnimation"
                        )

                        FloatingToolbarContent(
                            hazeState = hazeState,
                            currentSearchQuery = currentSearchQuery,
                            onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                            lazyListState = lazyListState,
                            allowToolbarScrollBehavior = !isAnyNoteSheetOpen,  // kept as in your cover version
                            selectedNoteIds = selectedNoteIds.toList(),
                            onClearSelection = { selectedNoteIds = emptySet() },
                            isAddModeActive = isAddModeActive,
                            isSearchActive = isSearchActive,
                            onIsSearchActiveChange = { isSearchActive = it },
                            defaultContent = commonToolbarProps,
                            onAddModeToggle = onAddModeToggle,
                            isSelectedColor = extendedMaterialColorScheme.inverseErrorContainer,
                            selectionContentOverride = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.deleteItems(selectedNoteIds.toList())
                                            selectedNoteIds = emptySet()
                                        },
                                        modifier = Modifier
                                            .width(140.dp)
                                            .height(56.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = extendedMaterialColorScheme.inverseErrorContainer,
                                            contentColor = extendedMaterialColorScheme.inverseOnErrorContainer
                                        )
                                    ) {
                                        Text(
                                            stringResource(R.string.delete),
                                            textAlign = TextAlign.Center,
                                            style = typography.bodyLarge.copy(
                                                fontFamily = QuicksandTitleVariable,
                                            )
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            Toast.makeText(
                                                context, "Coming soon ...", Toast.LENGTH_SHORT
                                            ).show()
                                        }, colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = colorScheme.surfaceDim,
                                            contentColor = colorScheme.onSurface.copy(alpha = 0.38f)
                                        ), content = {
                                            Icon(
                                                Icons.Rounded.PushPin, contentDescription = ""
                                            )
                                        }
                                    )
                                }
                            },
                            addModeContentOverride = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = {
                                        resetNoteState()
                                        noteEditingViewModel.clearTextState()
                                        isSearchActive = false
                                        viewModel.setSearchQuery("")
                                        viewModel.showTextCard()
                                        onAddModeToggle()
                                    }) {
                                        Icon(Icons.Rounded.TextFields, contentDescription = stringResource(R.string.add_text_note), tint = colorScheme.onSecondaryContainer)
                                    }
                                    IconButton(onClick = {
                                        resetNoteState()
                                        isSearchActive = false
                                        viewModel.setSearchQuery("")
                                        viewModel.showListCard()
                                        onAddModeToggle()
                                    }) {
                                        Icon(Icons.Rounded.Checklist, contentDescription = stringResource(R.string.add_list_note), tint = colorScheme.onSecondaryContainer)
                                    }
                                    IconButton(onClick = {
                                        GlobalAudioPlayer.getInstance().stopAudio()
                                        if (showAudioNoteCard) {
                                            viewModel.hideAudioCard()
                                            resetNoteState()
                                        } else {
                                            resetNoteState()
                                            isSearchActive = false
                                            viewModel.setSearchQuery("")
                                            viewModel.showAudioCard()
                                        }
                                        onAddModeToggle()
                                    }) {
                                        Icon(Icons.Rounded.Mic, contentDescription = stringResource(R.string.add_mic_note), tint = colorScheme.onSecondaryContainer)
                                    }
                                    IconButton(onClick = {
                                        resetNoteState()
                                        newSketchCounter++
                                        isSearchActive = false
                                        viewModel.setSearchQuery("")
                                        viewModel.showSketchCard()
                                        onAddModeToggle()
                                    }) {
                                        Icon(Icons.Rounded.Create, contentDescription = stringResource(R.string.add_pen_note), tint = colorScheme.onSecondaryContainer)
                                    }
                                }
                            },
                            contentOverride = when {
                                showTextNoteCard -> textEditorContent
                                showListNoteCard -> listEditorContent
                                showAudioNoteCard -> audioEditorContent
                                showSketchNoteCard -> sketchEditorContent
                                else -> null
                            },
                            fabOverride = fabOverride,
                            isSpannedMode = deviceConfig.isSpannedMode,
                            fabOnLeftInSpannedMode = deviceConfig.fabOnLeft,
                            spannedModeHingeGap = deviceConfig.hingeGapDp,
                            spannedModeFab = {
                                SpannedModeFAB(
                                    hazeState = hazeState,
                                    onClick = deviceConfig.toggleFabSide,
                                    modifier = Modifier.padding(bottom = animatedBottomPadding),
                                    isSheetOpen = isAnyNoteSheetOpen
                                )
                            }
                        )
                    }
                }
            ) { scaffoldPadding ->
                if (isAnyNoteSheetOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    )
                }

                val context = LocalContext.current
                val googleAuthUiClient = remember {
                    GoogleAuthUiClient(
                        context = context.applicationContext
                    )
                }
                val signInViewModel: SignInViewModel = viewModel()
                val state by signInViewModel.state.collectAsStateWithLifecycle()
                val userData = googleAuthUiClient.getSignedInUser()


                ActivityScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState)
                        .onSizeChanged {},
                    titleText = stringResource(id = R.string.app_name),
                    // The cover palette (black screen/content, white app-bar icons, no content
                    // corner radius, non-expandable bar) is no longer passed here: Xenon-Commons
                    // switches it itself once `LocalCoverMode` is provided, so these overrides
                    // were redundant.
                    navigationIconStartPadding = MediumPadding,
                    navigationIconPadding = if (state.isSignInSuccessful) SmallPadding else MediumPadding,
                    navigationIconSpacing = SmallSpacing,
                    navigationIcon = {
                        Icon(
                            Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.open_navigation_menu),
                            modifier = Modifier.size(24.dp),
                            tint = Color.White
                        )
                    },
                    onNavigationIconClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    },
                    hasNavigationIconExtraContent = state.isSignInSuccessful,
                    navigationIconExtraContent = {
                        if (state.isSignInSuccessful) {
                            Box(contentAlignment = Alignment.Center) {
                                GoogleProfilBorder(
                                    isSignedIn = true,
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 2.5.dp
                                )
                                GoogleProfilePicture(
                                    noAccIcon = painterResource(id = R.drawable.default_icon),
                                    profilePictureUrl = userData?.profilePictureUrl,
                                    contentDescription = stringResource(R.string.profile_picture),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    },
                    actions = {},
                    content = {
                        Box(Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = NoSpacing)  // zero horizontal padding for cover
                            ) {
                                if (noteItemsWithHeaders.isEmpty() && currentSearchQuery.isBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(scaffoldPadding)
                                            .fillMaxWidth(), contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_notes_message),
                                            fontFamily = QuicksandTitleVariable,
                                            style = typography.titleLarge
                                        )
                                    }
                                } else if (noteItemsWithHeaders.isEmpty() && currentSearchQuery.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(scaffoldPadding)
                                            .fillMaxWidth(), contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_search_results),
                                            fontFamily = QuicksandTitleVariable,
                                            style = typography.titleLarge,
                                        )
                                    }
                                } else {
                                    when (notesLayoutType) {
                                        NotesLayoutType.LIST -> {
                                            LazyColumn(
                                                state = lazyListState,
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(
                                                    top = ExtraLargePadding,
                                                    bottom = scaffoldPadding.calculateBottomPadding() + MediumPadding
                                                )
                                            ) {
                                                itemsIndexed(
                                                    items = noteItemsWithHeaders,
                                                    key = { _, item -> if (item is NotesItems) item.id else item.hashCode() },
                                                    contentType = { _, item -> if (item is NotesItems) item.noteType else "HEADER" }
                                                ) { index, item ->
                                                    when (item) {
                                                        is String -> {
                                                            Text(
                                                                text = item,
                                                                style = typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                                                                fontWeight = FontWeight.Thin,
                                                                textAlign = TextAlign.Start,
                                                                fontFamily = QuicksandTitleVariable,
                                                                color = Color.White,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(
                                                                        top = if (index == 0) 0.dp else LargestPadding,
                                                                        bottom = SmallPadding,
                                                                        start = SmallPadding,
                                                                        end = LargestPadding
                                                                    )
                                                            )
                                                        }
                                                        is NotesItems -> {
                                                            NoteCard(
                                                                item = item,
                                                                notesViewModel = viewModel,
                                                                isSelected = selectedNoteIds.contains(item.id),
                                                                isSelectionModeActive = isSelectionModeActive,
                                                                onSelectItem = {
                                                                    selectedNoteIds = if (selectedNoteIds.contains(item.id)) {
                                                                        selectedNoteIds - item.id
                                                                    } else {
                                                                        selectedNoteIds + item.id
                                                                    }
                                                                },
                                                                onEditItem = { itemToEdit ->
                                                                    // same edit logic as in NotesCompact
                                                                    editingNoteId = itemToEdit.id
                                                                    titleState = itemToEdit.title
                                                                    descriptionState = itemToEdit.description ?: ""
                                                                    editingNoteColor = itemToEdit.color?.toULong()
                                                                    selectedLabelId = itemToEdit.labels.firstOrNull()
                                                                    listItemsState.clear()
                                                                    nextListItemId = 0L

                                                                    itemToEdit.description?.let { desc ->
                                                                        val parsedItems = desc.split("\n").mapNotNull { line ->
                                                                            if (line.isBlank()) null
                                                                            else {
                                                                                val isChecked = line.startsWith("[x]")
                                                                                val text = if (isChecked) line.substringAfter("[x] ").trim() else line.substringAfter("[ ] ").trim()
                                                                                ListItem(nextListItemId++, text, isChecked)
                                                                            }
                                                                        }
                                                                        listItemsState.addAll(parsedItems)
                                                                    }

                                                                    when (itemToEdit.noteType) {
                                                                        NoteType.TEXT -> {
                                                                            noteEditingViewModel.setTextTitle(itemToEdit.title)
                                                                            noteEditingViewModel.setTextContent(descriptionState)
                                                                            noteEditingViewModel.setTextTheme(colorThemeMap[editingNoteColor] ?: "Default")
                                                                            noteEditingViewModel.setTextLabelId(selectedLabelId)
                                                                            noteEditingViewModel.setTextIsOffline(itemToEdit.isOffline)
                                                                            noteEditingViewModel.setTextIsBold(false)
                                                                            noteEditingViewModel.setTextIsItalic(false)
                                                                            noteEditingViewModel.setTextIsUnderlined(false)
                                                                            noteEditingViewModel.setTextFontSizeIndex(1)

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery("")
                                                                            viewModel.showTextCard()
                                                                        }
                                                                        NoteType.LIST -> {
                                                                            noteEditingViewModel.setListTitle(itemToEdit.title)
                                                                            noteEditingViewModel.setListTheme(colorThemeMap[editingNoteColor] ?: "Default")
                                                                            noteEditingViewModel.setListLabelId(selectedLabelId)
                                                                            noteEditingViewModel.setListIsOffline(itemToEdit.isOffline)
                                                                            noteEditingViewModel.setListItems(listItemsState.toList())

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery("")
                                                                            viewModel.showListCard()
                                                                        }
                                                                        NoteType.AUDIO -> {
                                                                            noteEditingViewModel.setAudioTitle(itemToEdit.title)
                                                                            noteEditingViewModel.setAudioTheme(
                                                                                colorThemeMap[editingNoteColor] ?: "Default"
                                                                            )
                                                                            noteEditingViewModel.setAudioLabelId(selectedLabelId)
                                                                            noteEditingViewModel.setAudioIsOffline(itemToEdit.isOffline)

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery("")
                                                                            viewModel.showAudioCard()
                                                                            selectedAudioViewType = AudioViewType.Waveform
                                                                            editingNoteColor = itemToEdit.color?.toULong()
                                                                        }

                                                                        NoteType.SKETCH -> {
                                                                            sketchPathsState = itemToEdit.description
                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery("")
                                                                            viewModel.showSketchCard()
                                                                        }
                                                                    }
                                                                },
                                                                maxLines = currentListMaxLines,
                                                                isNoteSheetOpen = isAnyNoteSheetOpen
                                                            )
                                                            val isLastItemInListOrNextIsHeader =
                                                                index == noteItemsWithHeaders.lastIndex ||
                                                                        (index + 1 < noteItemsWithHeaders.size && noteItemsWithHeaders[index + 1] is String)

                                                            if (!isLastItemInListOrNextIsHeader) {
                                                                Spacer(modifier = Modifier.height(MediumPadding))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        NotesLayoutType.GRID -> {
                                            LazyVerticalStaggeredGrid(
                                                columns = StaggeredGridCells.Fixed(currentGridColumns),
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(
                                                    top = ExtraLargePadding,
                                                    bottom = scaffoldPadding.calculateBottomPadding() + MediumPadding
                                                ),
                                                horizontalArrangement = Arrangement.spacedBy(MediumPadding),
                                                verticalItemSpacing = MediumPadding
                                            ) {
                                                items(
                                                    items = noteItemsWithHeaders.filterIsInstance<NotesItems>(),
                                                    key = { it.id },
                                                    contentType = { it.noteType }
                                                ) { item ->
                                                    NoteCard(
                                                        item = item,
                                                        notesViewModel = viewModel,
                                                        isSelected = selectedNoteIds.contains(item.id),
                                                        isSelectionModeActive = isSelectionModeActive,
                                                        onSelectItem = {
                                                            selectedNoteIds = if (selectedNoteIds.contains(item.id)) {
                                                                selectedNoteIds - item.id
                                                            } else {
                                                                selectedNoteIds + item.id
                                                            }
                                                        },
                                                        onEditItem = { itemToEdit ->
                                                            // same edit logic
                                                            editingNoteId = itemToEdit.id
                                                            titleState = itemToEdit.title
                                                            descriptionState = itemToEdit.description ?: ""
                                                            editingNoteColor = itemToEdit.color?.toULong()
                                                            selectedLabelId = itemToEdit.labels.firstOrNull()
                                                            listItemsState.clear()
                                                            nextListItemId = 0L

                                                            itemToEdit.description?.let { desc ->
                                                                val parsedItems = desc.split("\n").mapNotNull { line ->
                                                                    if (line.isBlank()) return@mapNotNull null
                                                                    val isChecked = line.startsWith("[x]")
                                                                    val text = if (isChecked) line.substringAfter("[x] ").trim() else line.substringAfter("[ ] ").trim()
                                                                    ListItem(nextListItemId++, text, isChecked)
                                                                }
                                                                listItemsState.addAll(parsedItems)
                                                            }

                                                            isSearchActive = false
                                                            viewModel.setSearchQuery("")

                                                            when (itemToEdit.noteType) {
                                                                NoteType.TEXT -> {
                                                                    noteEditingViewModel.setTextTitle(itemToEdit.title)
                                                                    noteEditingViewModel.setTextContent(descriptionState)
                                                                    noteEditingViewModel.setTextTheme(colorThemeMap[editingNoteColor] ?: "Default")
                                                                    noteEditingViewModel.setTextLabelId(selectedLabelId)
                                                                    noteEditingViewModel.setTextIsOffline(itemToEdit.isOffline)
                                                                    noteEditingViewModel.setTextIsBold(false)
                                                                    noteEditingViewModel.setTextIsItalic(false)
                                                                    noteEditingViewModel.setTextIsUnderlined(false)
                                                                    noteEditingViewModel.setTextFontSizeIndex(1)

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showTextCard()
                                                                }
                                                                NoteType.LIST -> {
                                                                    noteEditingViewModel.setListTitle(itemToEdit.title)
                                                                    noteEditingViewModel.setListTheme(colorThemeMap[editingNoteColor] ?: "Default")
                                                                    noteEditingViewModel.setListLabelId(selectedLabelId)
                                                                    noteEditingViewModel.setListIsOffline(itemToEdit.isOffline)
                                                                    noteEditingViewModel.setListItems(listItemsState.toList())

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showListCard()
                                                                }
                                                                NoteType.AUDIO -> {
                                                                    noteEditingViewModel.setAudioTitle(itemToEdit.title)
                                                                    noteEditingViewModel.setAudioTheme(
                                                                        colorThemeMap[editingNoteColor] ?: "Default"
                                                                    )
                                                                    noteEditingViewModel.setAudioLabelId(selectedLabelId)
                                                                    noteEditingViewModel.setAudioIsOffline(itemToEdit.isOffline)

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showAudioCard()
                                                                    selectedAudioViewType = AudioViewType.Waveform
                                                                    editingNoteColor = itemToEdit.color?.toULong()
                                                                }

                                                                NoteType.SKETCH -> {
                                                                    sketchPathsState = itemToEdit.description
                                                                    viewModel.showSketchCard()
                                                                }
                                                            }
                                                        },
                                                        maxLines = gridMaxLines,
                                                        isNoteSheetOpen = isAnyNoteSheetOpen
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isAddModeActive) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { isAddModeActive = false }
                                        )
                                )
                            }
                        }
                    }
                )

                NotesPredictiveBackHandler(
                    isAnyNoteSheetOpen = isAnyNoteSheetOpen,
                    onBackProgressChange = { backProgress = it },
                    onDismissRequest = handleDismissRequest,
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    val scrimAlpha = 0.6f * (1f - backProgress / 2)
                    AnimatedVisibility(
                        visible = isAnyNoteSheetOpen,
                        enter = fadeIn(tween(300)),
                        exit = fadeOut(tween(300))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colorScheme.scrim.copy(alpha = scrimAlpha))
                                .combinedClickable(
                                    onClick = {
                                        handleDismissRequest()
                                    },
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() })
                        )
                    }
                    AnimatedVisibility(
                        visible = isAnyNoteSheetOpen,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationY = backProgress * (size.height * 0.2f)
                                    val exponentialProgress =
                                        kotlin.math.sqrt(backProgress.toDouble()).toFloat()
                                    val radius = (exponentialProgress * 40).dp
                                    shape = RoundedCornerShape((radius))
                                    clip = true
                                },
                            color = if (isBlackedOut) Color.Black else colorScheme.surfaceContainer,
                        ) {

                            LaunchedEffect(showAudioNoteCard) {
                                if (!showAudioNoteCard) {
                                    GlobalAudioPlayer.getInstance().stopAudio()
                                }
                            }
                            when {
                                showTextNoteCard -> {
                                    NoteTextSheet(
                                        onDismiss = handleDismissRequest,

                                        onSave = { title, description, theme, labelId, isOffline ->

                                            if (title.isBlank() && description.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteTextSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                if (existingNote != null) {
                                                    val updatedNote =
                                                        existingNote.copy(
                                                            title = title.trim(),
                                                            description = description.takeIf { it.isNotBlank() },
                                                            color = colorLong,
                                                            labels = labelId?.let { listOf(it) }
                                                                ?: emptyList(),
                                                            isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = description.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.TEXT,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId = viewModel.noteItems.filterIsInstance<NotesItems>().maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        editorFontSize = editorFontSize,
                                        toolbarHeight = 72.dp,

                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = true,
                                        noteEditingViewModel = noteEditingViewModel,
                                        backProgress = backProgress
                                    )
                                }

                                showListNoteCard -> {
                                    NoteListSheet(
                                        onDismiss = handleDismissRequest,
                                        onSave = { title, items, theme, labelId, isOffline ->
                                            val nonEmptyItems =
                                                items.filter { it.text.isNotBlank() }
                                            val description = nonEmptyItems.joinToString("\n") {
                                                "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                                            }

                                            if (title.isBlank() && description.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteListSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it ->
                                                    val updatedNote = it.copy(
                                                        title = title.trim(),
                                                        description = description.takeIf { it.isNotBlank() },
                                                        color = colorLong,
                                                        labels = labelId?.let { it1 -> listOf(it1) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = description.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.LIST,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId = viewModel.noteItems.filterIsInstance<NotesItems>().maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                            listItemsState.clear()
                                            listItemsState.addAll(items)
                                        },
                                        toolbarHeight = 72.dp,
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        addItemTrigger = addListItemTrigger,
                                        onAddItemTriggerConsumed = { addListItemTrigger = false },
                                        editorFontSize = listEditorFontSize,
                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = true,
                                        noteEditingViewModel = noteEditingViewModel,
                                        backProgress = backProgress
                                    )
                                }


                                showAudioNoteCard -> {

                                    val context = LocalContext.current
                                    NoteAudioSheet(
                                        onDismiss = handleDismissRequest,
                                        onSave = { title, uniqueAudioId, theme, labelId, isOffline ->
                                            if (title.isBlank() && uniqueAudioId.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteAudioSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it ->
                                                    val updatedNote = it.copy(
                                                        title = title.trim(),
                                                        description = uniqueAudioId.takeIf { it.isNotBlank() },
                                                        color = colorLong,
                                                        labels = labelId?.let { it1 -> listOf(it1) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = uniqueAudioId.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.AUDIO,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId = viewModel.noteItems.filterIsInstance<NotesItems>().maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        toolbarHeight = 72.dp,
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        selectedAudioViewType = selectedAudioViewType,
                                        initialAudioFilePath = descriptionState.let { uniqueId ->
                                            File(
                                                context.filesDir, "$uniqueId.mp3"
                                            ).takeIf { it.exists() }?.absolutePath
                                        },
                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        noteEditingViewModel = noteEditingViewModel,
                                        onHasUnsavedAudioChange = { },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = true,
                                        notesViewModel = viewModel,
                                        backProgress = backProgress
                                    )
                                }

                                showSketchNoteCard -> {
                                    NoteSketchSheet(
                                        sketchTitle = titleState,
                                        onSketchTitleChange = { titleState = it },
                                        onDismiss = handleDismissRequest,
                                        initialTheme = colorThemeMap[editingNoteColor] ?: "Default",
                                        onThemeChange = { newThemeName ->
                                            editingNoteColor = themeColorMap[newThemeName]
                                        },
                                        onSave = { title, theme, labelId, isOffline, serializedPaths ->
                                            if (title.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Title cannot be empty") }
                                                return@NoteSketchSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it1 ->
                                                    val updatedNote = it1.copy(
                                                        title = title.trim(),
                                                        description = serializedPaths,
                                                        color = colorLong,
                                                        labels = labelId?.let { it2 -> listOf(it2) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = serializedPaths,
                                                    noteType = NoteType.SKETCH,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId = viewModel.noteItems.filterIsInstance<NotesItems>().maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        onDrawingChanged = { sketchPathsState = it },
                                        isEraserMode = isEraserMode,
                                        usePressure = usePressure,
                                        strokeWidth = currentSketchSize,
                                        strokeColor = currentSketchColor,
                                        showColorPicker = showColorPicker,
                                        onColorPickerDismiss = { showColorPicker = false },
                                        onColorSelected = { color ->
                                            currentSketchColor = color
                                            showColorPicker = false
                                        },
                                        showPenSizePicker = showSketchSizePopup,
                                        onPenSizePickerDismiss = { showSketchSizePopup = false },
                                        onPenSizeSelected = { size ->
                                            currentSketchSize = size
                                            showSketchSizePopup = false
                                        },
                                        allLabels = allLabels,
                                        initialSelectedLabelId = selectedLabelId,
                                        onLabelSelected = { selectedLabelId = it },
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = true,
                                        editingNoteId = editingNoteId,
                                        notesViewModel = viewModel,
                                        backProgress = backProgress,
                                        newSketchCounter = newSketchCounter,
                                        initialPaths = viewModel.noteItems.filterIsInstance<NotesItems>()
                                            .find { it.id == editingNoteId }?.description
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun NotesCompact(
    viewModel: NotesViewModel = viewModel(),
    noteEditingViewModel: NoteEditingViewModel = viewModel(),
    layoutType: LayoutType,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    appSize: IntSize,
) {
    DeviceConfigProvider(appSize = appSize) {
        // ============================================================================
        // 1. Device, Screen & Layout Configuration
        // ============================================================================
        val deviceConfig = LocalDeviceConfig.current
        var backProgress by remember { mutableFloatStateOf(0f) }
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val sharedPreferenceManager = remember { SharedPreferenceManager(context) }

        val density = LocalDensity.current
        val screenWidthDp = with(density) { appSize.width.toDp() }.value.toInt()
        val configuration = LocalConfiguration.current
        val isCompact = LocalDeviceConfig.current.isCommunicator || LocalDeviceConfig.current.isMindOne
        val appHeight = configuration.screenHeightDp.dp

        val isAppBarExpandable = when (layoutType) {
            LayoutType.COVER -> false
            LayoutType.SMALL -> false
            LayoutType.COMPACT -> !isLandscape && !isCompact && appHeight >= 460.dp
            LayoutType.MEDIUM -> true
            LayoutType.EXPANDED -> true
        }

        // ============================================================================
        // 2. Persistence / State Saver Helpers
        // ============================================================================
        val uLongSaver = Saver<ULong?, String>(
            save = { it?.toString() ?: "null" },
            restore = { if (it == "null") null else it.toULong() })
        // ============================================================================
        // 3. Currently Editing Note (shared across all note types)
        // ============================================================================
        var editingNoteId by rememberSaveable { mutableStateOf<Int?>(null) }
        var titleState by rememberSaveable { mutableStateOf("") }
        var descriptionState by rememberSaveable { mutableStateOf("") }
        var editingNoteColor by rememberSaveable(stateSaver = uLongSaver) { mutableStateOf(null) }
        var selectedLabelId by rememberSaveable { mutableStateOf<String?>(null) }

        // ============================================================================
        // 4. Controls / Triggers
        // ============================================================================
        var saveTrigger by remember { mutableStateOf(false) }
        var addListItemTrigger by remember { mutableStateOf(false) }

        // ============================================================================
        // 5. Which Editor Sheet is Open
        // ============================================================================
        val showTextNoteCard by viewModel.showTextCard.collectAsStateWithLifecycle()
        val showListNoteCard by viewModel.showListCard.collectAsStateWithLifecycle()
        val showAudioNoteCard by viewModel.showAudioCard.collectAsStateWithLifecycle()
        val showSketchNoteCard by viewModel.showSketchCard.collectAsStateWithLifecycle()

        // ============================================================================
        // 6. Text Note Editor Specific
        // ============================================================================
        val textSizes = listOf(16.sp, 20.sp, 24.sp, 28.sp)
        val vmFontSizeIndex by noteEditingViewModel.textFontSizeIndex.collectAsState()
        var currentSizeIndex by remember { mutableIntStateOf(vmFontSizeIndex) }
        val editorFontSize = textSizes[currentSizeIndex]

        // ============================================================================
        // 7. List Note Editor Specific
        // ============================================================================
        val listTextSizes = remember { listOf(16.sp, 20.sp, 24.sp, 28.sp) }
        var currentListSizeIndex by rememberSaveable { mutableIntStateOf(1) }
        val listEditorFontSize = listTextSizes[currentListSizeIndex]

        val listItemsState = rememberSaveable(
            saver = listSaver(
                save = { list: List<ListItem> -> list.map { it.id.toString() + "," + it.text + "," + it.isChecked.toString() } },
                restore = { list ->
                    list.map { str ->
                        val parts = str.split(",")
                        ListItem(parts[0].toLong(), parts[1], parts[2].toBoolean())
                    }.toMutableStateList()
                })
        ) { mutableStateListOf() }

        var nextListItemId by rememberSaveable { mutableLongStateOf(0L) }

        // ============================================================================
        // 8. Audio Note Editor Specific
        // ============================================================================
        var selectedAudioViewType by rememberSaveable { mutableStateOf(AudioViewType.Waveform) }

        // ============================================================================
        // 9. Sketch / Drawing Note Editor Specific
        // ============================================================================
        var showSketchSizePopup by remember { mutableStateOf(false) }
        var showColorPicker by remember { mutableStateOf(false) }
        var isEraserMode by remember { mutableStateOf(false) }
        var usePressure by remember { mutableStateOf(true) }
        var currentSketchSize by remember { mutableFloatStateOf(10f) }
        val initialSketchColor = colorScheme.onSurface
        var currentSketchColor by remember { mutableStateOf(initialSketchColor) }
        var sketchPathsState by rememberSaveable { mutableStateOf<String?>(null) }
        var newSketchCounter by rememberSaveable { mutableIntStateOf(0) }


        // ============================================================================
        // 10. UI / Navigation / Interaction State
        // ============================================================================
        val hazeState = rememberHazeState()
        val drawerState = rememberAdaptiveDrawerState()
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        val spannedCapable = deviceConfig.isSpannedLandscape

        val isLargeScreen =
            (layoutType == LayoutType.MEDIUM || layoutType == LayoutType.EXPANDED) &&
                    (!deviceConfig.isSurfaceDuo || spannedCapable)

        val isSplitNavigation = spannedCapable && drawerState.isPinnedIgnoringSuspension
        val useVerticalToolbar = isLandscape && !isSplitNavigation


        LaunchedEffect(showTextNoteCard, showListNoteCard, showAudioNoteCard, showSketchNoteCard) {
            if (showTextNoteCard || showListNoteCard || showAudioNoteCard || showSketchNoteCard) {
                snackbarHostState.currentSnackbarData?.dismiss()
            }
        }

        val lazyListState = rememberLazyListState()

        var selectedNoteIds by remember { mutableStateOf(emptySet<Int>()) }
        val isSelectionModeActive = selectedNoteIds.isNotEmpty()

        var isAddModeActive by rememberSaveable { mutableStateOf(false) }
        var isSearchActive by rememberSaveable { mutableStateOf(false) }

        var showResizeValue by remember { mutableStateOf(false) }
        var resizeTimerKey by remember { mutableIntStateOf(0) }
        var showUnsavedChangesDialog by remember { mutableStateOf(false) }

        // How much of the list the floating bar covers.
        //
        // The toolbar clearance is NOT read here: ActivityScreen folds it into the PaddingValues it
        // passes to `content`, so `scaffoldPadding.calculateBottomPadding()` already includes it.
        // Reading LocalBottomBarClearance again would double-count it.


        // ============================================================================
        // 11. ViewModel-derived / Layout Settings
        // ============================================================================
        val noteItemsWithHeaders = viewModel.noteItems

        val currentSearchQuery by viewModel.searchQuery.collectAsState()
        val notesLayoutType by viewModel.notesLayoutType.collectAsState()

        val listItemLineCount by viewModel.listItemLineCount.collectAsState()
        val gridColumnCount by viewModel.gridColumnCount.collectAsState()

        val currentListMaxLines = when (listItemLineCount) {
            3 -> 3
            9 -> 9
            else -> Int.MAX_VALUE
        }
        val currentGridColumns = gridColumnCount
        val gridMaxLines = 10

        val allLabels by viewModel.labels.collectAsState()

        // ============================================================================
        // 12. Theme & Color Related
        // ============================================================================
        val isDarkTheme = LocalIsDarkTheme.current

        val colorThemeMap = remember {
            mapOf(
                noteRedLight.value to "Red",
                noteRedDark.value to "Red",
                noteOrangeLight.value to "Orange",
                noteOrangeDark.value to "Orange",
                noteYellowLight.value to "Yellow",
                noteYellowDark.value to "Yellow",
                noteGreenLight.value to "Green",
                noteGreenDark.value to "Green",
                noteTurquoiseLight.value to "Turquoise",
                noteTurquoiseDark.value to "Turquoise",
                noteBlueLight.value to "Blue",
                noteBlueDark.value to "Blue",
                notePurpleLight.value to "Purple",
                notePurpleDark.value to "Purple"
            )
        }

        val themeColorMap = remember {
            mapOf(
                "Red" to noteRedLight.value,
                "Orange" to noteOrangeLight.value,
                "Yellow" to noteYellowLight.value,
                "Green" to noteGreenLight.value,
                "Turquoise" to noteTurquoiseLight.value,
                "Blue" to noteBlueLight.value,
                "Purple" to notePurpleLight.value
            )
        }

        val vmTextTheme by noteEditingViewModel.textTheme.collectAsState()
        val vmListTheme by noteEditingViewModel.listTheme.collectAsState()
        val vmAudioTheme by noteEditingViewModel.audioTheme.collectAsState()
        val vmSketchTheme by noteEditingViewModel.sketchTheme.collectAsState()

        val selectedNoteTheme = when {
            showTextNoteCard -> vmTextTheme
            showListNoteCard -> vmListTheme
            showAudioNoteCard -> vmAudioTheme
            showSketchNoteCard -> vmSketchTheme
            else -> colorThemeMap[editingNoteColor] ?: "Default"
        }

        val isBlackedOut by produceState(
            initialValue = sharedPreferenceManager.blackedOutModeEnabled && isDarkTheme
        ) {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == "blacked_out_mode_enabled") {
                    value = sharedPreferenceManager.blackedOutModeEnabled
                }
            }
            sharedPreferenceManager.sharedPreferences.registerOnSharedPreferenceChangeListener(
                listener
            )
            awaitDispose {
                sharedPreferenceManager.sharedPreferences.unregisterOnSharedPreferenceChangeListener(
                    listener
                )
            }
        }

        // ============================================================================
        // 13. Authentication & Preferences
        // ============================================================================
        val googleAuthUiClient = remember {
            GoogleAuthUiClient(
                context = context.applicationContext
            )
        }

        val signInViewModel: SignInViewModel = viewModel()

        val notes = noteItemsWithHeaders.filterIsInstance<NotesItems>()

        // ============================================================================
        // 14. Small Utility Functions & Effects
        // ============================================================================
        fun onResizeClick() {
            when (notesLayoutType) {
                NotesLayoutType.LIST -> viewModel.cycleListItemLineCount()
                NotesLayoutType.GRID -> viewModel.cycleGridColumnCount(screenWidthDp)
            }
            showResizeValue = true
            resizeTimerKey++
            scope.launch {
                lazyListState.scrollToItem(0)
            }
        }

        fun onListTextResizeClick() {
        }

        fun resetNoteState() {
            editingNoteId = null
            titleState = ""
            descriptionState = ""
            editingNoteColor = null
            listItemsState.clear()
            nextListItemId = 0L
            selectedAudioViewType = AudioViewType.Waveform
            selectedLabelId = null

            // === SKETCH SPECIFIC RESET ===
            sketchPathsState = null
            isEraserMode = false
            usePressure = true
            showColorPicker = false
            showSketchSizePopup = false
            currentSketchColor = initialSketchColor
            currentSketchSize = 10f

            noteEditingViewModel.clearAllStates()
        }

        LaunchedEffect(resizeTimerKey) {
            if (showResizeValue) {
                delay(2000.milliseconds)
                showResizeValue = false
            }
        }

        LaunchedEffect(currentSizeIndex) {
            if (currentSizeIndex != vmFontSizeIndex) {
                noteEditingViewModel.setTextFontSizeIndex(currentSizeIndex)
            }
        }


        val isAnyNoteSheetOpen =
            showTextNoteCard || showSketchNoteCard || showAudioNoteCard || showListNoteCard

        val suspendDrawerForSheets = true

        val textEditorContent: @Composable (RowScope.() -> Unit)? = if (showTextNoteCard) {
            @Composable {
                XenonTheme(
                    darkTheme = isDarkTheme,
                    useRedTheme = selectedNoteTheme == "Red",
                    useOrangeTheme = selectedNoteTheme == "Orange",
                    useYellowTheme = selectedNoteTheme == "Yellow",
                    useGreenTheme = selectedNoteTheme == "Green",
                    useTurquoiseTheme = selectedNoteTheme == "Turquoise",
                    useBlueTheme = selectedNoteTheme == "Blue",
                    usePurpleTheme = selectedNoteTheme == "Purple",
                    dynamicColor = selectedNoteTheme == "Default"

                ) {
                    val vmIsBold by noteEditingViewModel.textIsBold.collectAsState()
                    val vmIsItalic by noteEditingViewModel.textIsItalic.collectAsState()
                    val vmIsUnderlined by noteEditingViewModel.textIsUnderlined.collectAsState()
                    val vmFontSizeIndex by noteEditingViewModel.textFontSizeIndex.collectAsState()

                    Row {
                        val toggledColor = colorScheme.primary
                        val defaultColor = Color.Transparent
                        val toggledIconColor = colorScheme.onPrimary
                        val defaultIconColor = colorScheme.onSurface
                        FilledIconButton(
                            onClick = {
                                noteEditingViewModel.setTextIsBold(!vmIsBold)
                            }, colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsBold) toggledColor else defaultColor,
                                contentColor = if (vmIsBold) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(
                                Icons.Rounded.FormatBold,
                                contentDescription = stringResource(R.string.bold_text)
                            )
                        }
                        FilledIconButton(
                            onClick = {
                                noteEditingViewModel.setTextIsItalic(!vmIsItalic)
                            }, colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsItalic) toggledColor else defaultColor,
                                contentColor = if (vmIsItalic) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(
                                Icons.Rounded.FormatItalic,
                                contentDescription = stringResource(R.string.italic_text)
                            )
                        }
                        FilledIconButton(
                            onClick = {
                                noteEditingViewModel.setTextIsUnderlined(!vmIsUnderlined)
                            }, colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (vmIsUnderlined) toggledColor else defaultColor,
                                contentColor = if (vmIsUnderlined) toggledIconColor else defaultIconColor
                            )
                        ) {
                            Icon(
                                Icons.Rounded.FormatUnderlined,
                                contentDescription = stringResource(R.string.underline_text)
                            )
                        }
                        IconButton(onClick = {
                            val newIndex = (vmFontSizeIndex + 1) % textSizes.size
                            currentSizeIndex = newIndex
                            noteEditingViewModel.setTextFontSizeIndex(newIndex)
                        }) {
                            Icon(
                                Icons.Rounded.FormatSize,
                                contentDescription = stringResource(R.string.change_text_size)
                            )
                        }
                    }
                }
            }
        } else null

        val listEditorContent: @Composable (RowScope.() -> Unit)? = if (showListNoteCard) {
            @Composable {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalButton(
                        onClick = { addListItemTrigger = true },
                        modifier = Modifier
                            .width(140.dp)
                            .height(56.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colorScheme.tertiary,
                            contentColor = colorScheme.onTertiary
                        )
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_new_item_to_list)
                        )
                    }
                    IconButton(onClick = ::onListTextResizeClick) {
                        Icon(
                            Icons.Rounded.FormatSize,
                            contentDescription = stringResource(R.string.change_text_size)
                        )
                    }
                }
            }
        } else null

        val audioEditorContent: @Composable (RowScope.() -> Unit)? = if (showAudioNoteCard) {
            @Composable {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val waveformCornerTopStart by animateDpAsState(targetValue = 28.dp, label = "")
                    val waveformCornerBottomStart by animateDpAsState(
                        targetValue = 28.dp, label = ""
                    )
                    val waveformCornerTopEnd by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) 28.dp else 8.dp,
                        label = ""
                    )
                    val waveformCornerBottomEnd by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) 28.dp else 8.dp,
                        label = ""
                    )
                    val animatedWaveformShape = RoundedCornerShape(
                        topStart = waveformCornerTopStart,
                        bottomStart = waveformCornerBottomStart,
                        topEnd = waveformCornerTopEnd,
                        bottomEnd = waveformCornerBottomEnd
                    )

                    val transcriptCornerTopStart by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) 28.dp else 8.dp,
                        label = ""
                    )
                    val transcriptCornerBottomStart by animateDpAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) 28.dp else 8.dp,
                        label = ""
                    )
                    val transcriptCornerTopEnd by animateDpAsState(targetValue = 28.dp, label = "")
                    val transcriptCornerBottomEnd by animateDpAsState(
                        targetValue = 28.dp, label = ""
                    )
                    val animatedTranscriptShape = RoundedCornerShape(
                        topStart = transcriptCornerTopStart,
                        bottomStart = transcriptCornerBottomStart,
                        topEnd = transcriptCornerTopEnd,
                        bottomEnd = transcriptCornerBottomEnd
                    )

                    val waveformContainerColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) colorScheme.tertiary else colorScheme.surfaceBright,
                        label = ""
                    )
                    val waveformContentColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Waveform) colorScheme.onTertiary else colorScheme.onSurface,
                        label = ""
                    )

                    val transcriptContainerColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) colorScheme.tertiary else colorScheme.surfaceBright,
                        label = ""
                    )
                    val transcriptContentColor by animateColorAsState(
                        targetValue = if (selectedAudioViewType == AudioViewType.Transcript) colorScheme.onTertiary else colorScheme.onSurface,
                        label = ""
                    )

                    FilledIconButton(
                        onClick = { selectedAudioViewType = AudioViewType.Waveform },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = waveformContainerColor,
                            contentColor = waveformContentColor
                        ),
                        shape = animatedWaveformShape,
                        modifier = Modifier
                            .width(95.dp)
                            .height(56.dp)
                    ) {
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = stringResource(R.string.waveform_view)
                        )
                    }
                    Spacer(Modifier.width(2.dp))
                    FilledIconButton(
                        onClick = { selectedAudioViewType = AudioViewType.Transcript },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = transcriptContainerColor,
                            contentColor = transcriptContentColor
                        ),
                        shape = animatedTranscriptShape,
                        modifier = Modifier
                            .width(95.dp)
                            .height(56.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Article,
                            contentDescription = stringResource(R.string.transcript_view)
                        )
                    }
                }
            }
        } else null

        val sketchEditorContent: @Composable (RowScope.() -> Unit)? = if (showSketchNoteCard) {
            @Composable {
                val sketchSizes = remember { listOf(2f, 5f, 10f, 20f, 40f, 60f, 80f, 100f) }
                val maxPenSize = sketchSizes.maxOrNull() ?: 1f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                if (showSketchSizePopup) colorScheme.primary else colorScheme.onSurface.copy(
                                    alpha = 0.6f
                                ),
                                CircleShape
                            )
                            .background(colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                            .clickable { showSketchSizePopup = true; showColorPicker = false },
                        contentAlignment = Alignment.Center
                    ) {
                        val onSurface = colorScheme.onSurface
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxRadius = this.size.minDimension * 8f / 10f
                            val rectWidth = (currentSketchSize / maxPenSize) * maxRadius
                            drawRoundRect(
                                color = onSurface,
                                topLeft = Offset(
                                    x = (this.size.width - rectWidth) / 2f,
                                    y = (this.size.height - maxRadius) / 2f
                                ),
                                size = Size(width = rectWidth, height = maxRadius),
                                cornerRadius = CornerRadius(100f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .size(38.dp)
                            .border(
                                2.dp,
                                if (showColorPicker) colorScheme.primary else colorScheme.onSurface.copy(
                                    alpha = 0.6f
                                ),
                                CircleShape
                            )
                            .border(4.dp, colorScheme.surfaceDim, CircleShape)
                            .background(currentSketchColor, CircleShape)
                    ) {
                        IconButton(onClick = {
                            showColorPicker = true; showSketchSizePopup = false
                        }) {}
                    }

                    FilledIconButton(
                        onClick = { isEraserMode = !isEraserMode },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isEraserMode) colorScheme.tertiary else Color.Transparent,
                            contentColor = if (isEraserMode) colorScheme.onTertiary else colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.eraser),
                            contentDescription = "Eraser"
                        )
                    }

                    FilledIconButton(
                        onClick = { usePressure = !usePressure },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (usePressure) colorScheme.tertiary else Color.Transparent,
                            contentColor = if (usePressure) colorScheme.onTertiary else colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            painter = painterResource(id = if (usePressure) R.drawable.dynamic else R.drawable.constant),
                            contentDescription = "Toggle Pressure/Speed"
                        )
                    }
                }
            }
        } else null

        val onAddModeToggle = { isAddModeActive = !isAddModeActive }

        val commonToolbarProps =
            @Composable { iconsAlphaDuration: Int, showActionIconsExceptSearch: Boolean ->
                val inRail = useVerticalToolbar && !deviceConfig.isSurfaceDuo
                val iconAlphaTarget = if (isSearchActive && !inRail) 0f else 1f
                val iconsEnabled = (inRail || !isSearchActive) && showActionIconsExceptSearch

                @Composable
                fun Actions() {
                    val listIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive && !inRail) 0 else 0
                        ), label = "ListIconAlpha"
                    )
                    IconButton(
                        onClick = {
                            val newLayout =
                                if (notesLayoutType == NotesLayoutType.LIST) NotesLayoutType.GRID else NotesLayoutType.LIST
                            viewModel.setNotesLayoutType(newLayout)
                            scope.launch {
                                lazyListState.scrollToItem(0)
                            }
                        },
                        modifier = Modifier.alpha(listIconAlpha),
                        enabled = iconsEnabled
                    ) {
                        Icon(
                            imageVector = if (notesLayoutType == NotesLayoutType.LIST) Icons.Rounded.ViewStream else Icons.Rounded.ViewModule,
                            contentDescription = stringResource(R.string.change_layout),
                            tint = colorScheme.onSurface
                        )
                    }

                    val resizeIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive && !inRail) 100 else 0
                        ), label = "ResizeIconAlpha"
                    )
                    IconButton(
                        onClick = ::onResizeClick,
                        modifier = Modifier.alpha(resizeIconAlpha),
                        enabled = iconsEnabled
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedVisibility(
                                visible = showResizeValue,
                                enter = fadeIn(tween(0)),
                                exit = fadeOut(tween(500))
                            ) {
                                val text = when (notesLayoutType) {
                                    NotesLayoutType.LIST -> if (listItemLineCount == 3 || listItemLineCount == 9) listItemLineCount.toString() else "Max"
                                    NotesLayoutType.GRID -> gridColumnCount.toString()
                                }
                                Text(
                                    text,
                                    style = typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            }
                            AnimatedVisibility(
                                visible = !showResizeValue,
                                enter = fadeIn(tween(500)),
                                exit = fadeOut(tween(0))
                            ) {
                                Icon(
                                    Icons.Rounded.OpenWith,
                                    contentDescription = stringResource(R.string.resize_notes),
                                    tint = colorScheme.onSurface
                                )
                            }
                        }
                    }

                    val settingsIconAlpha by animateFloatAsState(
                        targetValue = iconAlphaTarget, animationSpec = tween(
                            durationMillis = iconsAlphaDuration,
                            delayMillis = if (isSearchActive && !inRail) 200 else 0
                        ), label = "SettingsIconAlpha"
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.alpha(settingsIconAlpha),
                        enabled = iconsEnabled
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = colorScheme.onSurface
                        )
                    }
                }

                if (inRail) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MediumSpacer)
                    ) { Actions() }
                } else {
                    Row { Actions() }
                }
            }

        val fabOverride = if (showTextNoteCard) {
            @Composable {
                //Text Note
                val vmTextTitle by noteEditingViewModel.textTitle.collectAsState()
                val vmTextContent by noteEditingViewModel.textContent.collectAsState()
                val vmTextTheme by noteEditingViewModel.textTheme.collectAsState()
                val vmTextLabelId by noteEditingViewModel.textLabelId.collectAsState()
                val vmTextIsOffline by noteEditingViewModel.textIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val hasChanges = if (originalNote == null) {
                    vmTextTitle.isNotBlank()
                } else {
                    originalNote.title != vmTextTitle.trim() || (originalNote.description
                        ?: "") != vmTextContent || (colorThemeMap[originalNote.color?.toULong()]
                        ?: "Default") != vmTextTheme || originalNote.labels.firstOrNull() != vmTextLabelId || originalNote.isOffline != vmTextIsOffline
                }
                val canSave = vmTextTitle.isNotBlank() && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(
                            alpha = 0.38f
                        )
                    )
                }
            }
        } else if (showListNoteCard) {
            {
                //List Note
                val vmListTitle by noteEditingViewModel.listTitle.collectAsState()
                val vmListItems by noteEditingViewModel.listItems.collectAsState()
                val vmListTheme by noteEditingViewModel.listTheme.collectAsState()
                val vmListLabelId by noteEditingViewModel.listLabelId.collectAsState()
                val vmListIsOffline by noteEditingViewModel.listIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val currentItemsDescription = vmListItems.joinToString("\n") {
                    "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                }

                val hasChanges = if (originalNote == null) {
                    vmListTitle.isNotBlank() || vmListItems.any { it.text.isNotBlank() }
                } else {
                    originalNote.title != vmListTitle.trim() || (originalNote.description
                        ?: "") != currentItemsDescription || (colorThemeMap[originalNote.color?.toULong()]
                        ?: "Default") != vmListTheme || originalNote.labels.firstOrNull() != vmListLabelId || originalNote.isOffline != vmListIsOffline
                }

                val canSave =
                    vmListTitle.isNotBlank() && vmListItems.any { it.text.isNotBlank() } && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_list_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(
                            alpha = 0.38f
                        )
                    )
                }
            }
        } else if (showAudioNoteCard) {
            {
                //Audio Note
                val vmAudioTitle by noteEditingViewModel.audioTitle.collectAsState()
                val vmAudioUniqueId by noteEditingViewModel.audioUniqueId.collectAsState()
                val vmAudioTheme by noteEditingViewModel.audioTheme.collectAsState()
                val vmAudioLabelId by noteEditingViewModel.audioLabelId.collectAsState()
                val vmAudioIsOffline by noteEditingViewModel.audioIsOffline.collectAsState()

                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }

                val hasChanges = if (originalNote == null) {
                    vmAudioTitle.isNotBlank() && !vmAudioUniqueId.isNullOrBlank()
                } else {
                    originalNote.title != vmAudioTitle.trim() || (originalNote.description
                        ?: "") != vmAudioUniqueId || (colorThemeMap[originalNote.color?.toULong()]
                        ?: "Default") != vmAudioTheme || originalNote.labels.firstOrNull() != vmAudioLabelId || originalNote.isOffline != vmAudioIsOffline
                }

                val hasAudio = vmAudioUniqueId != null
                val canSave = vmAudioTitle.isNotBlank() && hasAudio && hasChanges
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_audio_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(
                            alpha = 0.38f
                        )
                    )
                }
            }
        } else if (showSketchNoteCard) {
            {
                //Sketch Note
                val vmTheme = colorThemeMap[editingNoteColor] ?: "Default"
                val vmLabelId = selectedLabelId
                val originalNote = editingNoteId?.let { id -> notes.find { it.id == id } }
                val isSketchEmpty = sketchPathsState.isNullOrBlank() || sketchPathsState == "[]"

                val hasChanges = if (originalNote == null) {
                    titleState.isNotBlank() || (sketchPathsState != null && sketchPathsState != "[]")
                } else {
                    originalNote.title != titleState.trim() || originalNote.description != sketchPathsState || (colorThemeMap[originalNote.color?.toULong()]
                        ?: "Default") != vmTheme || originalNote.labels.firstOrNull() != vmLabelId
                }
                val canSave = titleState.isNotBlank() && hasChanges && !isSketchEmpty
                FloatingActionButton(
                    onClick = { if (canSave) saveTrigger = true },
                    containerColor = colorScheme.primary
                ) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.save_sketch_note),
                        tint = if (canSave) colorScheme.onPrimary else colorScheme.onPrimary.copy(
                            alpha = 0.38f
                        )
                    )
                }
            }
        } else null


        val dismissAction = {
            viewModel.hideTextCard()
            viewModel.hideListCard()
            viewModel.hideAudioCard()
            viewModel.hideSketchCard()
            isSearchActive = false
            viewModel.setSearchQuery("")
            resetNoteState()
        }

        val hasUnsavedChanges = {
            val originalNote = editingNoteId?.let { id ->
                viewModel.noteItems.filterIsInstance<NotesItems>().find { it.id == id }
            }
            when {
                showTextNoteCard -> {
                    val vmState = noteEditingViewModel.textTitle.value
                    val vmContent = noteEditingViewModel.textContent.value
                    val vmTheme = noteEditingViewModel.textTheme.value
                    val vmLabelId = noteEditingViewModel.textLabelId.value
                    val vmIsOffline = noteEditingViewModel.textIsOffline.value

                    if (originalNote == null) { // New note
                        vmState.isNotBlank() || vmContent.fromRichTextJson().text.trim()
                            .isNotEmpty()
                    } else { // Existing note
                        originalNote.title != vmState.trim() || (originalNote.description
                            ?: "") != vmContent || (colorThemeMap[originalNote.color?.toULong()]
                            ?: "Default") != vmTheme || (originalNote.labels.firstOrNull()) != vmLabelId || originalNote.isOffline != vmIsOffline
                    }
                }

                showListNoteCard -> {
                    val vmTitle = noteEditingViewModel.listTitle.value
                    val vmItems = noteEditingViewModel.listItems.value
                    val vmTheme = noteEditingViewModel.listTheme.value
                    val vmLabelId = noteEditingViewModel.listLabelId.value
                    val vmIsOffline = noteEditingViewModel.listIsOffline.value

                    if (originalNote == null) {
                        vmTitle.isNotBlank() || vmItems.any { it.text.isNotBlank() }
                    } else {
                        val currentItemsDescription = vmItems.joinToString("\n") {
                            "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                        }
                        originalNote.title != vmTitle.trim() || (originalNote.description
                            ?: "") != currentItemsDescription || (colorThemeMap[originalNote.color?.toULong()]
                            ?: "Default") != vmTheme || originalNote.labels.firstOrNull() != vmLabelId || originalNote.isOffline != vmIsOffline
                    }
                }

                showAudioNoteCard -> {
                    val vmTitle = noteEditingViewModel.audioTitle.value
                    val vmUniqueId = noteEditingViewModel.audioUniqueId.value
                    val vmTheme = noteEditingViewModel.audioTheme.value
                    val vmLabelId = noteEditingViewModel.audioLabelId.value
                    val vmIsOffline = noteEditingViewModel.audioIsOffline.value

                    if (originalNote == null) {
                        vmTitle.isNotBlank() && !vmUniqueId.isNullOrBlank()
                    } else {
                        originalNote.title != vmTitle.trim() || (originalNote.description
                            ?: "") != vmUniqueId || (colorThemeMap[originalNote.color?.toULong()]
                            ?: "Default") != vmTheme || originalNote.labels.firstOrNull() != vmLabelId || originalNote.isOffline != vmIsOffline
                    }
                }

                showSketchNoteCard -> {
                    val vmTheme = colorThemeMap[editingNoteColor] ?: "Default"
                    val vmLabelId = selectedLabelId
                    if (originalNote == null) {
                        titleState.isNotBlank() || (sketchPathsState != null && sketchPathsState != "[]")
                    } else {
                        originalNote.title != titleState.trim() || originalNote.description != sketchPathsState || (colorThemeMap[originalNote.color?.toULong()]
                            ?: "Default") != vmTheme || originalNote.labels.firstOrNull() != vmLabelId
                    }
                }

                else -> false
            }
        }

        val handleDismissRequest = {
            if (hasUnsavedChanges()) {
                backProgress = 0f
                showUnsavedChangesDialog = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            } else {
                dismissAction()
            }
        }


        Box(modifier = Modifier.fillMaxSize()) {
            NotesUnsavedChangesDialog(
                showUnsavedChangesDialog = showUnsavedChangesDialog,
                onShowUnsavedChangesDialogChange = { showUnsavedChangesDialog = it },
                dismissAction = dismissAction,
            )

            val floatingToolbar: @Composable (ToolbarSlot) -> Unit = { slot ->
                XenonTheme(
                    darkTheme = isDarkTheme,
                    useRedTheme = selectedNoteTheme == "Red",
                    useOrangeTheme = selectedNoteTheme == "Orange",
                    useYellowTheme = selectedNoteTheme == "Yellow",
                    useGreenTheme = selectedNoteTheme == "Green",
                    useTurquoiseTheme = selectedNoteTheme == "Turquoise",
                    useBlueTheme = selectedNoteTheme == "Blue",
                    usePurpleTheme = selectedNoteTheme == "Purple",
                    dynamicColor = selectedNoteTheme == "Default"
                ) {
                    val bottomPaddingNavigationBar =
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    val imePaddingValues = WindowInsets.ime.asPaddingValues()
                    val imeHeight = imePaddingValues.calculateBottomPadding()

                    val targetBottomPadding =
                        remember(imeHeight, bottomPaddingNavigationBar, imePaddingValues) {
                            val calculatedPadding = if (imeHeight > bottomPaddingNavigationBar) {
                                imeHeight + MediumLargePadding
                            } else {
                                max(
                                    bottomPaddingNavigationBar,
                                    imePaddingValues.calculateTopPadding()
                                ) + MediumLargePadding
                            }
                            max(calculatedPadding, 0.dp)
                        }

                    val animatedBottomPadding by animateDpAsState(
                        targetValue = targetBottomPadding, animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        ), label = "bottomPaddingAnimation"
                    )

                    FloatingToolbarContent(
                        hazeState = hazeState,
                        currentSearchQuery = currentSearchQuery,
                        onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                        lazyListState = lazyListState,
                        allowToolbarScrollBehavior = !isAppBarExpandable,
                        selectedNoteIds = selectedNoteIds.toList(),
                        onClearSelection = { selectedNoteIds = emptySet() },
                        isAddModeActive = isAddModeActive,
                        isSearchActive = isSearchActive,
                        onIsSearchActiveChange = { isSearchActive = it },
                        defaultContent = commonToolbarProps,
                        onAddModeToggle = onAddModeToggle,
                        isSelectedColor = colorScheme.surfaceDim,
                        selectionContentOverride = {
                            if (useVerticalToolbar) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            viewModel.deleteItems(selectedNoteIds.toList())
                                            selectedNoteIds = emptySet()
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = extendedMaterialColorScheme.inverseErrorContainer,
                                            contentColor = extendedMaterialColorScheme.inverseOnErrorContainer
                                        )
                                    ) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.delete)
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            Toast.makeText(
                                                context, "Coming soon ...", Toast.LENGTH_SHORT
                                            ).show()
                                        }, colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = colorScheme.surfaceDim,
                                            contentColor = colorScheme.onSurface.copy(alpha = 0.38f)
                                        ), content = {
                                            Icon(
                                                Icons.Rounded.PushPin, contentDescription = ""
                                            )
                                        })
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            viewModel.deleteItems(selectedNoteIds.toList())
                                            selectedNoteIds = emptySet()
                                        },
                                        modifier = Modifier
                                            .width(140.dp)
                                            .height(56.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = extendedMaterialColorScheme.inverseErrorContainer,
                                            contentColor = extendedMaterialColorScheme.inverseOnErrorContainer
                                        )
                                    ) {
                                        Text(
                                            stringResource(R.string.delete),
                                            textAlign = TextAlign.Center,
                                            style = typography.bodyLarge.copy(
                                                fontFamily = QuicksandTitleVariable,
                                            )
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            Toast.makeText(
                                                context, "Coming soon ...", Toast.LENGTH_SHORT
                                            ).show()
                                        }, colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = colorScheme.surfaceDim,
                                            contentColor = colorScheme.onSurface.copy(alpha = 0.38f)
                                        ), content = {
                                            Icon(
                                                Icons.Rounded.PushPin, contentDescription = ""
                                            )
                                        })
                                }
                            }
                        },
                        addModeContentOverride = {
                            val pickNoteType = { onPick: () -> Unit ->
                                resetNoteState()
                                isSearchActive = false
                                viewModel.setSearchQuery("")
                                onPick()
                                onAddModeToggle()
                            }

                            if (useVerticalToolbar && !deviceConfig.isSurfaceDuo) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(MediumSpacer)
                                ) {
                                    // Text Note
                                    IconButton(onClick = {
                                        pickNoteType {
                                            noteEditingViewModel.clearTextState()
                                            viewModel.showTextCard()
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.TextFields,
                                            contentDescription = stringResource(R.string.add_text_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // List Note
                                    IconButton(onClick = {
                                        pickNoteType { viewModel.showListCard() }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Checklist,
                                            contentDescription = stringResource(R.string.add_list_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // Audio Note
                                    IconButton(onClick = {
                                        GlobalAudioPlayer.getInstance().stopAudio()
                                        if (showAudioNoteCard) {
                                            viewModel.hideAudioCard()
                                            resetNoteState()
                                            onAddModeToggle()
                                        } else {
                                            pickNoteType { viewModel.showAudioCard() }
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Mic,
                                            contentDescription = stringResource(R.string.add_mic_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // Sketch Note
                                    IconButton(onClick = {
                                        newSketchCounter++
                                        pickNoteType { viewModel.showSketchCard() }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Create,
                                            contentDescription = stringResource(R.string.add_pen_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }

                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Text Note
                                    IconButton(onClick = {
                                        pickNoteType {
                                            noteEditingViewModel.clearTextState()
                                            viewModel.showTextCard()
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.TextFields,
                                            contentDescription = stringResource(R.string.add_text_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // List Note
                                    IconButton(onClick = {
                                        pickNoteType { viewModel.showListCard() }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Checklist,
                                            contentDescription = stringResource(R.string.add_list_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // Audio Note
                                    IconButton(onClick = {
                                        GlobalAudioPlayer.getInstance().stopAudio()
                                        if (showAudioNoteCard) {
                                            viewModel.hideAudioCard()
                                            resetNoteState()
                                            onAddModeToggle()
                                        } else {
                                            pickNoteType { viewModel.showAudioCard() }
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Mic,
                                            contentDescription = stringResource(R.string.add_mic_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                    // Sketch Note
                                    IconButton(onClick = {
                                        newSketchCounter++
                                        pickNoteType { viewModel.showSketchCard() }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Create,
                                            contentDescription = stringResource(R.string.add_pen_note),
                                            tint = colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        },
                        contentOverride = when {
                            showTextNoteCard -> textEditorContent
                            showListNoteCard -> listEditorContent
                            showAudioNoteCard -> audioEditorContent
                            showSketchNoteCard -> sketchEditorContent
                            else -> null
                        },
                        fabOverride = fabOverride,
                        useVerticalToolbar = useVerticalToolbar,
                        railWidth = RailWidth,
                        slot = slot,
                        isSpannedMode = spannedCapable && !isSplitNavigation,
                        fabOnLeftInSpannedMode = deviceConfig.fabOnLeft,
                        spannedModeHingeGap = deviceConfig.hingeGapDp,
                        spannedModeFab = {
                            SpannedModeFAB(
                                hazeState = hazeState,
                                onClick = deviceConfig.toggleFabSide,
                                modifier = Modifier.padding(bottom = animatedBottomPadding),
                                isSheetOpen = isAnyNoteSheetOpen
                            )
                        })
                }
            }

            val noteSheetOverlay: @Composable () -> Unit = {
                Box(modifier = Modifier.fillMaxSize()) {
                    val scrimAlpha = 0.6f * (1f - backProgress / 2)
                    AnimatedVisibility(
                        visible = isAnyNoteSheetOpen,
                        enter = fadeIn(tween(300)),
                        exit = fadeOut(tween(750))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colorScheme.scrim.copy(alpha = scrimAlpha))
                                .combinedClickable(
                                    onClick = { handleDismissRequest() },
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() })
                        )
                    }
                    AnimatedVisibility(
                        visible = isAnyNoteSheetOpen,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationY = backProgress * (size.height * 0.2f)
                                    val exponentialProgress =
                                        kotlin.math.sqrt(backProgress.toDouble()).toFloat()
                                    val radius = (exponentialProgress * 40).dp
                                    shape = RoundedCornerShape((radius))
                                    clip = true
                                },
                            color = if (isBlackedOut) Color.Black else colorScheme.surfaceContainer,
                        ) {
                            LaunchedEffect(showAudioNoteCard) {
                                if (!showAudioNoteCard) {
                                    GlobalAudioPlayer.getInstance().stopAudio()
                                }
                            }
                            when {
                                showTextNoteCard -> {
                                    NoteTextSheet(
                                        onDismiss = handleDismissRequest,
                                        onSave = { title, description, theme, labelId, isOffline ->
                                            if (title.isBlank() && description.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteTextSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                if (existingNote != null) {
                                                    val updatedNote =
                                                        existingNote.copy(
                                                            title = title.trim(),
                                                            description = description.takeIf { it.isNotBlank() },
                                                            color = colorLong,
                                                            labels = labelId?.let { listOf(it) }
                                                                ?: emptyList(),
                                                            isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = description.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.TEXT,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        editorFontSize = editorFontSize,
                                        toolbarHeight = 72.dp,

                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = false,
                                        noteEditingViewModel = noteEditingViewModel,
                                        backProgress = backProgress,
                                        drawerTakesStartEdge = drawerState.occupiesStartEdge,
                                        suspendDrawerWhileOpen = true
                                    )
                                }

                                showListNoteCard -> {
                                    NoteListSheet(
                                        onDismiss = handleDismissRequest,
                                        onSave = { title, items, theme, labelId, isOffline ->
                                            val nonEmptyItems =
                                                items.filter { it.text.isNotBlank() }
                                            val description = nonEmptyItems.joinToString("\n") {
                                                "${if (it.isChecked) "[x]" else "[ ]"} ${it.text}"
                                            }

                                            if (title.isBlank() && description.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteListSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it ->
                                                    val updatedNote = it.copy(
                                                        title = title.trim(),
                                                        description = description.takeIf { it.isNotBlank() },
                                                        color = colorLong,
                                                        labels = labelId?.let { it1 -> listOf(it1) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = description.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.LIST,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                            listItemsState.clear()
                                            listItemsState.addAll(items)
                                        },
                                        toolbarHeight = 72.dp,
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        addItemTrigger = addListItemTrigger,
                                        onAddItemTriggerConsumed = { addListItemTrigger = false },
                                        editorFontSize = listEditorFontSize,
                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = false,
                                        noteEditingViewModel = noteEditingViewModel,
                                        backProgress = backProgress,
                                        drawerTakesStartEdge = drawerState.occupiesStartEdge,
                                        suspendDrawerWhileOpen = true
                                    )
                                }

                                showAudioNoteCard -> {
                                    val context = LocalContext.current
                                    NoteAudioSheet(
                                        onDismiss = handleDismissRequest,
                                        onSave = { title, uniqueAudioId, theme, labelId, isOffline ->
                                            if (title.isBlank() && uniqueAudioId.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Note is empty") }
                                                return@NoteAudioSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it ->
                                                    val updatedNote = it.copy(
                                                        title = title.trim(),
                                                        description = uniqueAudioId.takeIf { it.isNotBlank() },
                                                        color = colorLong,
                                                        labels = labelId?.let { it1 -> listOf(it1) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = uniqueAudioId.takeIf { it.isNotBlank() },
                                                    noteType = NoteType.AUDIO,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        toolbarHeight = 72.dp,
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        selectedAudioViewType = selectedAudioViewType,
                                        initialAudioFilePath = descriptionState.let { uniqueId ->
                                            File(
                                                context.filesDir, "$uniqueId.mp3"
                                            ).takeIf { it.exists() }?.absolutePath
                                        },
                                        allLabels = allLabels,
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        noteEditingViewModel = noteEditingViewModel,
                                        onHasUnsavedAudioChange = { },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = false,
                                        notesViewModel = viewModel,
                                        backProgress = backProgress,
                                        drawerTakesStartEdge = drawerState.occupiesStartEdge,
                                        suspendDrawerWhileOpen = true
                                    )
                                }

                                showSketchNoteCard -> {
                                    NoteSketchSheet(
                                        sketchTitle = titleState,
                                        onSketchTitleChange = { titleState = it },
                                        onDismiss = handleDismissRequest,
                                        initialTheme = colorThemeMap[editingNoteColor] ?: "Default",
                                        onThemeChange = { newThemeName ->
                                            editingNoteColor = themeColorMap[newThemeName]
                                        },
                                        onSave = { title, theme, labelId, isOffline, serializedPaths ->
                                            if (title.isBlank()) {
                                                scope.launch { snackbarHostState.showSnackbar("Title cannot be empty") }
                                                return@NoteSketchSheet
                                            }

                                            val colorLong = themeColorMap[theme]?.toLong()

                                            if (editingNoteId != null) {
                                                val existingNote =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .find { it.id == editingNoteId }

                                                existingNote?.let { it1 ->
                                                    val updatedNote = it1.copy(
                                                        title = title.trim(),
                                                        description = serializedPaths,
                                                        color = colorLong,
                                                        labels = labelId?.let { it2 -> listOf(it2) }
                                                            ?: emptyList(),
                                                        isOffline = isOffline)
                                                    viewModel.updateItem(
                                                        updatedNote, forceLocal = isOffline
                                                    )
                                                }
                                            } else {
                                                viewModel.addItem(
                                                    title = title.trim(),
                                                    description = serializedPaths,
                                                    noteType = NoteType.SKETCH,
                                                    color = colorLong,
                                                    labels = labelId?.let { listOf(it) }
                                                        ?: emptyList(),
                                                    forceLocal = isOffline)
                                                editingNoteId =
                                                    viewModel.noteItems.filterIsInstance<NotesItems>()
                                                        .maxByOrNull { it.id }?.id
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Note Saved")
                                            }
                                        },
                                        saveTrigger = saveTrigger,
                                        onSaveTriggerConsumed = { saveTrigger = false },
                                        onDrawingChanged = { sketchPathsState = it },
                                        isEraserMode = isEraserMode,
                                        usePressure = usePressure,
                                        strokeWidth = currentSketchSize,
                                        strokeColor = currentSketchColor,
                                        showColorPicker = showColorPicker,
                                        onColorPickerDismiss = { showColorPicker = false },
                                        onColorSelected = { color ->
                                            currentSketchColor = color
                                            showColorPicker = false
                                        },
                                        showPenSizePicker = showSketchSizePopup,
                                        onPenSizePickerDismiss = { showSketchSizePopup = false },
                                        onPenSizeSelected = { size ->
                                            currentSketchSize = size
                                            showSketchSizePopup = false
                                        },
                                        allLabels = allLabels,
                                        initialSelectedLabelId = selectedLabelId,
                                        onLabelSelected = { selectedLabelId = it },
                                        onAddNewLabel = { viewModel.addLabel(it) },
                                        isBlackThemeActive = isBlackedOut,
                                        isCoverModeActive = false,
                                        editingNoteId = editingNoteId,
                                        newSketchCounter = newSketchCounter,
                                        notesViewModel = viewModel,
                                        backProgress = backProgress,
                                        drawerTakesStartEdge = drawerState.occupiesStartEdge,
                                        suspendDrawerWhileOpen = true,
                                        initialPaths = viewModel.noteItems.filterIsInstance<NotesItems>()
                                            .find { it.id == editingNoteId }?.description
                                    )
                                }

                            }
                        }
                    }
                }
            }

            Scaffold { scaffoldPadding ->
                val state by signInViewModel.state.collectAsStateWithLifecycle()
                val userData = googleAuthUiClient.getSignedInUser()

                ActivityScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding()
                        .hazeSource(hazeState)
                        .onSizeChanged {},
                    titleText = stringResource(id = R.string.app_name),
                    expandable = isAppBarExpandable,
                    navigationIconStartPadding = MediumPadding,
                    navigationIconPadding = if (state.isSignInSuccessful) SmallPadding else MediumPadding,
                    navigationIconSpacing = SmallSpacing,
                    navigationIcon = {
                        Icon(
                            Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.open_navigation_menu),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    hasNavigationIconExtraContent = state.isSignInSuccessful,
                    navigationIconExtraContent = {
                        if (state.isSignInSuccessful) {
                            Box(contentAlignment = Alignment.Center) {
                                GoogleProfilBorder(
                                    isSignedIn = true,
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 2.5.dp
                                )
                                GoogleProfilePicture(
                                    noAccIcon = painterResource(id = R.drawable.default_icon),
                                    profilePictureUrl = userData?.profilePictureUrl,
                                    contentDescription = stringResource(R.string.profile_picture),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    },
                    actions = {},
                    isLargeScreenLayout = isLargeScreen,
                    drawerState = drawerState,
                    isSpannedMode = spannedCapable,
                    isNavigationTapDisabled = isSplitNavigation,
                    allowDrawerPinning = !deviceConfig.isSurfaceDuo || spannedCapable,
                    drawerWidth = DrawerWidth,
                    toolbar = floatingToolbar,
                    useVerticalToolbar = useVerticalToolbar,
                    railWidth = RailWidth,
                    sheetOpen = isAnyNoteSheetOpen,
                    drawerHazeEnabled = false,
                    overlayContent = noteSheetOverlay,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            XenonSnackbar(snackbarData = data, maxLines = 2)
                        }
                    },

                    drawerContent = { mode ->
                        ListContent(
                            notesViewModel = viewModel,
                            signInViewModel = signInViewModel,
                            googleAuthUiClient = googleAuthUiClient,
                            onFilterSelected = { viewModel.setNoteFilterType(it) },
                            drawerState = null,
                            mode = mode
                        )
                    },

                    // The parameter is `paddingValuesFromAppBar`, renamed locally because
                    // ActivityScreen now folds the floating toolbar's clearance into its bottom
                    // value. That is the only thing that reserves room for the bar / landscape
                    // search field, so it MUST be threaded through to the scroll content - an
                    // unparameterised `content = { ... }` silently dropped it and the toolbar
                    // overlapped the last note.
                    content = { contentPadding ->
                        Box(Modifier.fillMaxSize()) {
                            // No end reserve for the landscape rail: ActivityScreen lays the rail out
                            // as a *sibling* of this content column (`Row { Column(weight=1f);
                            // Box(width = railWidth) }`), so the content box already ends before the
                            // rail begins. Adding rail width here double-counted it and left a gap.
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = LargestSpacing)
                            ) {
                                if (noteItemsWithHeaders.isEmpty() && currentSearchQuery.isBlank()) {
                                    Box(
                                         modifier = Modifier
                                            .weight(1f)
                                            // Vertical only: an empty state centres itself, so
                                            // any horizontal component would push it sideways.
                                            // Uses the ActivityScreen padding so the toolbar
                                            // clearance is included here as well.
                                            .padding(
                                                top = contentPadding.calculateTopPadding(),
                                                bottom = contentPadding.calculateBottomPadding(),
                                            )
                                            .fillMaxWidth(), contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_notes_message),
                                            fontFamily = QuicksandTitleVariable,
                                            style = typography.titleLarge
                                        )
                                    }
                                } else if (noteItemsWithHeaders.isEmpty() && currentSearchQuery.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            // Vertical only, matching the empty state above.
                                            .padding(
                                                top = contentPadding.calculateTopPadding(),
                                                bottom = contentPadding.calculateBottomPadding(),
                                            )
                                            .fillMaxWidth(), contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_search_results),
                                            fontFamily = QuicksandTitleVariable,
                                            style = typography.titleLarge,
                                        )
                                    }
                                } else {
                                    when (notesLayoutType) {
                                        NotesLayoutType.LIST -> {
                                            LazyColumn(
                                                state = lazyListState,
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(
                                                    top = ExtraLargePadding,
                                                    // Reserved on the *scroll content*, not as
                                                    // padding on the container: a container pad
                                                    // shrinks the content pane and the exposed
                                                    // surface reads as a solid bar above the
                                                    // toolbar. Here it just becomes scrollable
                                                    // empty space, exactly like the list's other
                                                    // end padding.
                                                    //
                                                    // `contentPadding` comes from ActivityScreen and
                                                    // its bottom value is already the full bottom
                                                    // inset: safe-drawing plus the bar plus its own
                                                    // breathing room. Adding anything here just
                                                    // stacks more empty space under the last note.
                                                    bottom = contentPadding.calculateBottomPadding()
                                                )
                                            ) {
                                                itemsIndexed(
                                                    items = noteItemsWithHeaders,
                                                    key = { _, item ->
                                                        if (item is NotesItems) item.id else item.hashCode()
                                                    },
                                                    contentType = { _, item ->
                                                        if (item is NotesItems) item.noteType else "HEADER"
                                                    }
                                                ) { index, item ->
                                                    when (item) {
                                                        is String -> {
                                                            Text(
                                                                text = item,
                                                                style = typography.titleMedium.copy(
                                                                    fontStyle = FontStyle.Italic
                                                                ),
                                                                fontWeight = FontWeight.Thin,
                                                                textAlign = TextAlign.Start,
                                                                fontFamily = QuicksandTitleVariable,

                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(
                                                                        top = if (index == 0) 0.dp else LargestPadding,
                                                                        bottom = SmallPadding,
                                                                        start = SmallPadding,
                                                                        end = LargestPadding
                                                                    )
                                                            )
                                                        }

                                                        is NotesItems -> {
                                                            NoteCard(
                                                                item = item,
                                                                notesViewModel = viewModel,
                                                                isSelected = selectedNoteIds.contains(
                                                                    item.id
                                                                ),
                                                                isSelectionModeActive = isSelectionModeActive,
                                                                onSelectItem = {
                                                                    selectedNoteIds =
                                                                        if (selectedNoteIds.contains(
                                                                                item.id
                                                                            )
                                                                        ) {
                                                                            selectedNoteIds - item.id
                                                                        } else {
                                                                            selectedNoteIds + item.id
                                                                        }
                                                                },
                                                                onEditItem = { itemToEdit ->
                                                                    editingNoteId = itemToEdit.id
                                                                    titleState = itemToEdit.title
                                                                    descriptionState =
                                                                        itemToEdit.description ?: ""
                                                                    editingNoteColor =
                                                                        itemToEdit.color?.toULong()
                                                                    selectedLabelId =
                                                                        itemToEdit.labels.firstOrNull()
                                                                    listItemsState.clear()
                                                                    nextListItemId = 0L
                                                                    itemToEdit.description?.let { desc ->
                                                                        val parsedItems =
                                                                            desc.split("\n")
                                                                                .mapNotNull { line ->
                                                                                    if (line.isBlank()) null
                                                                                    else {
                                                                                        val isChecked =
                                                                                            line.startsWith(
                                                                                                "[x]"
                                                                                            )
                                                                                        val text =
                                                                                            if (isChecked) line.substringAfter(
                                                                                                "[x] "
                                                                                            ).trim()
                                                                                            else line.substringAfter(
                                                                                                "[ ] "
                                                                                            ).trim()
                                                                                        ListItem(
                                                                                            nextListItemId++,
                                                                                            text,
                                                                                            isChecked
                                                                                        )
                                                                                    }
                                                                                }
                                                                        listItemsState.addAll(
                                                                            parsedItems
                                                                        )
                                                                    }
                                                                    when (itemToEdit.noteType) {
                                                                        NoteType.TEXT -> {
                                                                            noteEditingViewModel.setTextTitle(
                                                                                itemToEdit.title
                                                                            )
                                                                            noteEditingViewModel.setTextContent(
                                                                                descriptionState
                                                                            )
                                                                            noteEditingViewModel.setTextTheme(
                                                                                colorThemeMap[editingNoteColor]
                                                                                    ?: "Default"
                                                                            )
                                                                            noteEditingViewModel.setTextLabelId(
                                                                                selectedLabelId
                                                                            )
                                                                            noteEditingViewModel.setTextIsOffline(
                                                                                itemToEdit.isOffline
                                                                            )
                                                                            noteEditingViewModel.setTextIsBold(
                                                                                false
                                                                            )
                                                                            noteEditingViewModel.setTextIsItalic(
                                                                                false
                                                                            )
                                                                            noteEditingViewModel.setTextIsUnderlined(
                                                                                false
                                                                            )
                                                                            noteEditingViewModel.setTextFontSizeIndex(
                                                                                1
                                                                            )

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery(
                                                                                ""
                                                                            )
                                                                            viewModel.showTextCard()
                                                                        }

                                                                        NoteType.LIST -> {
                                                                            noteEditingViewModel.setListTitle(
                                                                                itemToEdit.title
                                                                            )
                                                                            noteEditingViewModel.setListTheme(
                                                                                colorThemeMap[editingNoteColor]
                                                                                    ?: "Default"
                                                                            )
                                                                            noteEditingViewModel.setListLabelId(
                                                                                selectedLabelId
                                                                            )
                                                                            noteEditingViewModel.setListIsOffline(
                                                                                itemToEdit.isOffline
                                                                            )
                                                                            noteEditingViewModel.setListItems(
                                                                                listItemsState.toList()
                                                                            )

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery(
                                                                                ""
                                                                            )
                                                                            viewModel.showListCard()
                                                                        }

                                                                        NoteType.AUDIO -> {
                                                                            noteEditingViewModel.setAudioTitle(
                                                                                itemToEdit.title
                                                                            )
                                                                            noteEditingViewModel.setAudioTheme(
                                                                                colorThemeMap[editingNoteColor]
                                                                                    ?: "Default"
                                                                            )
                                                                            noteEditingViewModel.setAudioLabelId(
                                                                                selectedLabelId
                                                                            )
                                                                            noteEditingViewModel.setAudioIsOffline(
                                                                                itemToEdit.isOffline
                                                                            )

                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery(
                                                                                ""
                                                                            )
                                                                            viewModel.showAudioCard()
                                                                            selectedAudioViewType =
                                                                                AudioViewType.Waveform
                                                                            editingNoteColor =
                                                                                itemToEdit.color?.toULong()
                                                                        }

                                                                        NoteType.SKETCH -> {
                                                                            sketchPathsState =
                                                                                itemToEdit.description
                                                                            isSearchActive = false
                                                                            viewModel.setSearchQuery(
                                                                                ""
                                                                            )
                                                                            viewModel.showSketchCard()
                                                                        }
                                                                    }
                                                                },
                                                                maxLines = currentListMaxLines,
                                                                isNoteSheetOpen = isAnyNoteSheetOpen
                                                            )
                                                            val isLastItemInListOrNextIsHeader =
                                                                index == noteItemsWithHeaders.lastIndex || (index + 1 < noteItemsWithHeaders.size && noteItemsWithHeaders[index + 1] is String)

                                                            if (!isLastItemInListOrNextIsHeader) {
                                                                Spacer(
                                                                    modifier = Modifier.height(
                                                                        MediumPadding
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        NotesLayoutType.GRID -> {
                                            LazyVerticalStaggeredGrid(
                                                columns = StaggeredGridCells.Fixed(
                                                    currentGridColumns
                                                ),
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(
                                                    top = ExtraLargePadding,
                                                    // Matches the list branch: the grid scrolls under
                                                    // the floating toolbar too, and `contentPadding`
                                                    // already carries the complete bottom inset.
                                                    bottom = contentPadding.calculateBottomPadding()
                                                ),
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    MediumPadding
                                                ),
                                                verticalItemSpacing = MediumPadding
                                            ) {
                                                items(
                                                    items = noteItemsWithHeaders.filterIsInstance<NotesItems>(),
                                                    key = { it.id },
                                                    contentType = { it.noteType }
                                                ) { item ->
                                                    NoteCard(
                                                        item = item,
                                                        notesViewModel = viewModel,
                                                        isSelected = selectedNoteIds.contains(item.id),
                                                        isSelectionModeActive = isSelectionModeActive,
                                                        onSelectItem = {
                                                            selectedNoteIds =
                                                                if (selectedNoteIds.contains(item.id)) {
                                                                    selectedNoteIds - item.id
                                                                } else {
                                                                    selectedNoteIds + item.id
                                                                }
                                                        },
                                                        onEditItem = { itemToEdit ->
                                                            editingNoteId = itemToEdit.id
                                                            titleState = itemToEdit.title
                                                            descriptionState =
                                                                itemToEdit.description ?: ""
                                                            editingNoteColor =
                                                                itemToEdit.color?.toULong()
                                                            selectedLabelId =
                                                                itemToEdit.labels.firstOrNull()
                                                            listItemsState.clear()
                                                            nextListItemId = 0L

                                                            itemToEdit.description?.let { desc ->
                                                                val parsedItems = desc.split("\n")
                                                                    .mapNotNull { line ->
                                                                        if (line.isBlank()) return@mapNotNull null
                                                                        val isChecked =
                                                                            line.startsWith("[x]")
                                                                        val text =
                                                                            if (isChecked) line.substringAfter(
                                                                                "[x] "
                                                                            ).trim()
                                                                            else line.substringAfter(
                                                                                "[ ] "
                                                                            ).trim()
                                                                        ListItem(
                                                                            nextListItemId++,
                                                                            text,
                                                                            isChecked
                                                                        )
                                                                    }
                                                                listItemsState.addAll(parsedItems)
                                                            }

                                                            isSearchActive = false
                                                            viewModel.setSearchQuery("")

                                                            when (itemToEdit.noteType) {
                                                                NoteType.TEXT -> {
                                                                    noteEditingViewModel.setTextTitle(
                                                                        itemToEdit.title
                                                                    )
                                                                    noteEditingViewModel.setTextContent(
                                                                        descriptionState
                                                                    )
                                                                    noteEditingViewModel.setTextTheme(
                                                                        colorThemeMap[editingNoteColor]
                                                                            ?: "Default"
                                                                    )
                                                                    noteEditingViewModel.setTextLabelId(
                                                                        selectedLabelId
                                                                    )
                                                                    noteEditingViewModel.setTextIsOffline(
                                                                        itemToEdit.isOffline
                                                                    )
                                                                    noteEditingViewModel.setTextIsBold(
                                                                        false
                                                                    )
                                                                    noteEditingViewModel.setTextIsItalic(
                                                                        false
                                                                    )
                                                                    noteEditingViewModel.setTextIsUnderlined(
                                                                        false
                                                                    )
                                                                    noteEditingViewModel.setTextFontSizeIndex(
                                                                        1
                                                                    )

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showTextCard()
                                                                }

                                                                NoteType.LIST -> {
                                                                    noteEditingViewModel.setListTitle(
                                                                        itemToEdit.title
                                                                    )
                                                                    noteEditingViewModel.setListTheme(
                                                                        colorThemeMap[editingNoteColor]
                                                                            ?: "Default"
                                                                    )
                                                                    noteEditingViewModel.setListLabelId(
                                                                        selectedLabelId
                                                                    )
                                                                    noteEditingViewModel.setListIsOffline(
                                                                        itemToEdit.isOffline
                                                                    )
                                                                    noteEditingViewModel.setListItems(
                                                                        listItemsState.toList()
                                                                    )

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showListCard()
                                                                }

                                                                NoteType.AUDIO -> {
                                                                    noteEditingViewModel.setAudioTitle(
                                                                        itemToEdit.title
                                                                    )
                                                                    noteEditingViewModel.setAudioTheme(
                                                                        colorThemeMap[editingNoteColor]
                                                                            ?: "Default"
                                                                    )
                                                                    noteEditingViewModel.setAudioLabelId(
                                                                        selectedLabelId
                                                                    )
                                                                    noteEditingViewModel.setAudioIsOffline(
                                                                        itemToEdit.isOffline
                                                                    )

                                                                    isSearchActive = false
                                                                    viewModel.setSearchQuery("")
                                                                    viewModel.showAudioCard()
                                                                    selectedAudioViewType =
                                                                        AudioViewType.Waveform
                                                                    editingNoteColor =
                                                                        itemToEdit.color?.toULong()
                                                                }

                                                                NoteType.SKETCH -> {
                                                                    sketchPathsState =
                                                                        itemToEdit.description
                                                                    viewModel.showSketchCard()
                                                                }
                                                            }
                                                        },
                                                        maxLines = gridMaxLines,
                                                        isNoteSheetOpen = isAnyNoteSheetOpen
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isAddModeActive) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { isAddModeActive = false })
                                )
                            }
                        }
                    })

                NotesPredictiveBackHandler(
                    isAnyNoteSheetOpen = isAnyNoteSheetOpen,
                    onBackProgressChange = { backProgress = it },
                    onDismissRequest = handleDismissRequest,
                )

                LaunchedEffect(isAnyNoteSheetOpen, suspendDrawerForSheets) {
                    if (isAnyNoteSheetOpen && suspendDrawerForSheets) {
                        drawerState.suspendForSheet()
                    } else {
                        drawerState.restoreFromSheet()
                    }
                }
            }
        }
    }
}
