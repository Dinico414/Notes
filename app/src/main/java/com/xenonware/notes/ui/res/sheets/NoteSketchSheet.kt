package com.xenonware.notes.ui.res.sheets

import android.annotation.SuppressLint
import android.app.Application
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.xenon.mylibrary.res.MenuItem
import com.xenon.mylibrary.res.TopContentBar
import com.xenon.mylibrary.theme.coverTokens
import com.xenon.mylibrary.values.LargestPadding
import com.xenonware.notes.R
import com.xenonware.notes.ui.res.LabelSelectionDialog
import com.xenonware.notes.ui.theme.LocalIsDarkTheme
import com.xenonware.notes.ui.theme.XenonTheme
import com.xenonware.notes.ui.theme.extendedMaterialColorScheme
import com.xenonware.notes.util.sketch.NoteCanvas
import com.xenonware.notes.util.sketch.SketchSerializer
import com.xenonware.notes.viewmodel.CanvasViewModel
import com.xenonware.notes.viewmodel.DrawingAction
import com.xenonware.notes.viewmodel.NotesViewModel
import com.xenonware.notes.viewmodel.classes.Label
import com.xenonware.notes.viewmodel.classes.NotesItems
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds


@SuppressLint("ConfigurationScreenWidthHeight")
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun NoteSketchSheet(
    sketchTitle: String,
    onSketchTitleChange: (String) -> Unit,
    onDismiss: () -> Unit,
    initialTheme: String = "Default",
    onThemeChange: (String) -> Unit,
    onSave: (String, String, String?, Boolean, String) -> Unit,
    saveTrigger: Boolean,
    onSaveTriggerConsumed: () -> Unit,
    onDrawingChanged: (String) -> Unit,
    isEraserMode: Boolean,
    usePressure: Boolean,
    strokeWidth: Float,
    strokeColor: Color,
    showColorPicker: Boolean,
    onColorPickerDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit,
    showPenSizePicker: Boolean,
    onPenSizePickerDismiss: () -> Unit,
    onPenSizeSelected: (Float) -> Unit,
    allLabels: List<Label>,
    initialSelectedLabelId: String?,
    onLabelSelected: (String?) -> Unit,
    onAddNewLabel: (String) -> Unit,
    editingNoteId: Int?,
    newSketchCounter: Int,
    notesViewModel: NotesViewModel,
    isBlackThemeActive: Boolean = false,
    isCoverModeActive: Boolean = false,
    backProgress: Float = 0f,
    initialPaths: String? = null,
    drawerTakesStartEdge: Boolean = false,
    suspendDrawerWhileOpen: Boolean = false,
) {
    val hazeState = remember { HazeState() }
    val isDarkTheme = LocalIsDarkTheme.current
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp

    val useHorizontalLayout = screenHeightDp < 480

    var selectedTheme by rememberSaveable { mutableStateOf(initialTheme) }
    var colorMenuItemText by remember { mutableStateOf("Color") }
    val scope = rememberCoroutineScope()
    var isFadingOut by remember { mutableStateOf(false) }
    var colorChangeJob by remember { mutableStateOf<Job?>(null) }

    val availableThemes = remember {
        listOf("Default", "Red", "Orange", "Yellow", "Green", "Turquoise", "Blue", "Purple")
    }

    var showMenu by remember { mutableStateOf(false) }
    var isOffline by rememberSaveable(
        inputs = arrayOf(editingNoteId)
    ) {
        mutableStateOf(
            editingNoteId?.let { id ->
                notesViewModel.noteItems
                    .filterIsInstance<NotesItems>()
                    .find { it.id == id }
                    ?.isOffline == true
            } ?: false
        )
    }

    var showLabelDialog by remember { mutableStateOf(false) }
    var selectedLabelId by rememberSaveable { mutableStateOf(initialSelectedLabelId) }
    val stableSketchId = rememberSaveable(
        editingNoteId,
        newSketchCounter
    ) {
        editingNoteId?.toString() ?: "new_sketch_${newSketchCounter}"
    }

    val viewModel = viewModel<CanvasViewModel>(
        key = stableSketchId,
        factory = CanvasViewModelFactory(application)
    )
    val isLabeled = selectedLabelId != null

    var debugTextEnabled by rememberSaveable { mutableStateOf(false) }
    var isDeveloperOptionsEnabled by remember { mutableStateOf(false) }

    @Suppress("DEPRECATION") val systemUiController = rememberSystemUiController()
    val originalStatusBarColor = Color.Transparent

    val currentPathState = viewModel.currentPathState.collectAsState()
    val pathState = viewModel.pathState.collectAsState()
    val isHandwritingMode by viewModel.isHandwritingMode.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    LaunchedEffect(pathState.value) {
        onDrawingChanged(SketchSerializer.serializePaths(pathState.value.paths))
    }

    LaunchedEffect(Unit) {
        isDeveloperOptionsEnabled = Settings.Global.getInt(
            context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) == 1
    }

    LaunchedEffect(initialPaths, stableSketchId) {
        if (!initialPaths.isNullOrBlank() &&
            viewModel.pathState.value.paths.isEmpty()) {

            val loadedPaths = SketchSerializer.deserializePaths(initialPaths)
            if (loadedPaths.isNotEmpty()) {
                viewModel.setPaths(loadedPaths)
            }
        }
    }

    LaunchedEffect(saveTrigger) {
        if (saveTrigger) {
            val serializedPaths = SketchSerializer.serializePaths(pathState.value.paths)
            onSave(sketchTitle, selectedTheme, selectedLabelId, isOffline, serializedPaths)
            onSaveTriggerConsumed()
        }
    }

    LaunchedEffect(isEraserMode, usePressure, strokeWidth, strokeColor) {
        android.util.Log.d("SketchInput", "Eraser: $isEraserMode, DynamicThickness: $usePressure")
        viewModel.onAction(
            DrawingAction.UpdateTool(
                isEraserMode, usePressure, strokeWidth, strokeColor
            )
        )
    }

    XenonTheme(
        darkTheme = isDarkTheme,
        useRedTheme = selectedTheme == "Red",
        useOrangeTheme = selectedTheme == "Orange",
        useYellowTheme = selectedTheme == "Yellow",
        useGreenTheme = selectedTheme == "Green",
        useTurquoiseTheme = selectedTheme == "Turquoise",
        useBlueTheme = selectedTheme == "Blue",
        usePurpleTheme = selectedTheme == "Purple",
        dynamicColor = selectedTheme == "Default"
    ) {
        val animatedTextColor by animateColorAsState(
            targetValue = if (isFadingOut) colorScheme.onSurface.copy(alpha = 0f) else colorScheme.onSurface,
            animationSpec = tween(durationMillis = 500),
            label = "animatedTextColor"
        )

        DisposableEffect(systemUiController, isDarkTheme) {
            systemUiController.setStatusBarColor(
                color = Color.Transparent, darkIcons = !isDarkTheme
            )
            onDispose {
                systemUiController.setStatusBarColor(
                    color = originalStatusBarColor
                )
            }
        }

        if (showLabelDialog) {
            LabelSelectionDialog(
                allLabels = allLabels,
                selectedLabelId = selectedLabelId,
                onLabelSelected = {
                    selectedLabelId = it
                    onLabelSelected(it)
                },
                onAddNewLabel = onAddNewLabel,
                onDismiss = { showLabelDialog = false })
        }

        val targetSurfaceDim by animateColorAsState(
            targetValue = if (selectedTheme != "Default") {
                lerp(colorScheme.surfaceDim, colorScheme.secondary, 0.2f)
            } else {
                colorScheme.surfaceDim
            },
            animationSpec = tween(durationMillis = 500),
            label = "targetSurfaceDim"
        )

        val hazeThinColor = targetSurfaceDim
        val labelColor = extendedMaterialColorScheme.label
        val backgroundColorState by animateColorAsState(
            targetValue = if (selectedTheme == "Default") colorScheme.surfaceContainer else colorScheme.secondaryContainer,
            animationSpec = tween(durationMillis = 500), label = "backgroundColorState"
        )
        // Black editor surface in cover/black mode comes from the shared cover tokens.
        val backgroundColor =
            if (isCoverModeActive || isBlackThemeActive) coverTokens.contentBackgroundColor
            else backgroundColorState
        val currentColorScheme = colorScheme
        val currentExtendedColorScheme = extendedMaterialColorScheme

        val themeDrawColors = remember(currentColorScheme, currentExtendedColorScheme, isDarkTheme) {
            listOf(
                currentColorScheme.onSurface,
                currentExtendedColorScheme.drawRed,
                currentExtendedColorScheme.drawOrange,
                currentExtendedColorScheme.drawYellow,
                currentExtendedColorScheme.drawGreen,
                currentExtendedColorScheme.drawTurquoise,
                currentExtendedColorScheme.drawBlue,
                currentExtendedColorScheme.drawPurple
            )
        }
        val layoutDirection = LocalLayoutDirection.current

        val safeDrawingPaddingTop = WindowInsets.safeDrawing.only(WindowInsetsSides.Top).asPaddingValues().calculateTopPadding()

        val topPadding = 4.dp + safeDrawingPaddingTop - safeDrawingPaddingTop * backProgress
        val animatedTopPadding = if (topPadding < 16.dp) 16.dp else topPadding

        val safeDrawingPaddingStart =
            if (drawerTakesStartEdge) {
                0.dp
            } else {
                WindowInsets.safeDrawing.only(WindowInsetsSides.Start).asPaddingValues()
                    .calculateStartPadding(layoutDirection)
            }
        val safeDrawingPaddingEnd = WindowInsets.safeDrawing.only(WindowInsetsSides.End).asPaddingValues().calculateEndPadding(layoutDirection)

        val adaptivePaddingStart = LargestPadding + safeDrawingPaddingStart
        val adaptivePaddingEnd = LargestPadding + safeDrawingPaddingEnd

        LaunchedEffect(themeDrawColors) {
            viewModel.setDrawColors(themeDrawColors)
        }

        // Force-select index 0 on sheet open (already fixed the initial color)
        LaunchedEffect(Unit) {
            delay(80L.milliseconds)
            val firstColor = themeDrawColors.firstOrNull() ?: return@LaunchedEffect
            viewModel.onAction(DrawingAction.SelectColor(firstColor))
        }

        LaunchedEffect(Unit) {
            delay(120L.milliseconds)
            viewModel.onAction(
                DrawingAction.ToggleHandwritingMode(isHandwritingMode)
            )
        }

        DisposableEffect(Unit) {
            onDispose {
                val currentSerialized = SketchSerializer.serializePaths(pathState.value.paths)
                onDrawingChanged(currentSerialized)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)

        ) {
            var isSideControlsCollapsed by rememberSaveable { mutableStateOf(false) }
            var zoomLevel by remember { mutableFloatStateOf(1f) }
            var isZoomIndicatorVisible by remember { mutableStateOf(false) }
            // Bumping this asks the canvas to jump back to exactly 100%.
            var zoomResetSignal by remember { mutableIntStateOf(0) }

            LaunchedEffect(zoomLevel) {
                isZoomIndicatorVisible = true
                delay(1000L.milliseconds)
                isZoomIndicatorVisible = false
            }

            NoteCanvas(
                paths = pathState.value.paths,
                currentPath = currentPathState.value.path,
                currentToolState = currentPathState.value,
                isEraserMode = isEraserMode,
                onAction = viewModel::onAction,
                isHandwritingMode = isHandwritingMode,
                gridEnabled = pathState.value.gridEnabled,
                drawColors = themeDrawColors,
                debugText = debugTextEnabled,
                debugPoints = false,
                canvasBorderColor = colorScheme.outlineVariant,
                canvasBorderWidth = 2.dp,
                onZoomLevelChange = { zoomLevel = it },
                zoomResetSignal = zoomResetSignal,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
            )

            if (showColorPicker || showPenSizePicker) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onColorPickerDismiss()
                            onPenSizePickerDismiss()
                        })
            }

            AnimatedVisibility(
                visible = isZoomIndicatorVisible,
                enter = fadeIn(animationSpec = tween(durationMillis = 150)),
                exit = fadeOut(animationSpec = tween(durationMillis = 300)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = adaptivePaddingStart, top = animatedTopPadding + 56.dp + 8.dp)
            ) {
                ZoomLevelBadge(
                    zoomLevel = zoomLevel,
                    hazeState = hazeState,
                    hazeThinColor = hazeThinColor,
                    containerColor = colorScheme.surfaceDim,
                    onClick = { zoomResetSignal++ }
                )
            }

            // Toolbar (top bar)
            TopContentBar(
                modifier = Modifier.align(Alignment.TopCenter),
                outsidePadding = PaddingValues(
                    start = adaptivePaddingStart,
                    end = adaptivePaddingEnd,
                    top = animatedTopPadding
                ),
                hazeState = hazeState,
                containerColor = colorScheme.surfaceDim,
                hazeStyle = HazeMaterials.ultraThin(hazeThinColor),
                onNavigationClick = onDismiss,
                value = sketchTitle,
                onValueChange = onSketchTitleChange,
                placeholder = "Title",
                menuItems = listOfNotNull(
                    MenuItem(text = "Label", onClick = {
                        showLabelDialog = true
                        showMenu = false
                    }, dismissOnClick = true, leadingIcon = {
                        if (isLabeled) {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = "Label",
                                tint = labelColor
                            )
                        } else {
                            Icon(
                                Icons.Rounded.BookmarkBorder, contentDescription = "Label"
                            )
                        }
                    }), MenuItem(
                        text = colorMenuItemText, onClick = {
                            val currentIndex = availableThemes.indexOf(selectedTheme)
                            val nextIndex = (currentIndex + 1) % availableThemes.size
                            selectedTheme = availableThemes[nextIndex]
                            onThemeChange(selectedTheme)
                            colorChangeJob?.cancel()
                            colorChangeJob = scope.launch {
                                colorMenuItemText = availableThemes[nextIndex]
                                isFadingOut = false
                                delay(2500.milliseconds)
                                isFadingOut = true
                                delay(500.milliseconds)
                                colorMenuItemText = "Color"
                                isFadingOut = false
                            }
                        }, dismissOnClick = false, leadingIcon = {
                            Icon(
                                Icons.Rounded.ColorLens,
                                contentDescription = "Color",
                                tint = if (selectedTheme == "Default") colorScheme.onSurfaceVariant else colorScheme.primary
                            )
                        }, textColor = animatedTextColor
                    ), MenuItem(
                        text = if (isOffline) "Offline note" else "Online note",
                        onClick = {
                            isOffline = !isOffline
                        },
                        dismissOnClick = false,
                        textColor = if (isOffline) colorScheme.error else null,
                        leadingIcon = {
                            if (isOffline) {
                                Icon(
                                    Icons.Rounded.CloudOff,
                                    "Local only",
                                    tint = colorScheme.error
                                )
                            } else {
                                Icon(Icons.Rounded.Cloud, "Synced")
                            }
                        }
                    ), if (isDeveloperOptionsEnabled) {
                        MenuItem(
                            text = "Debug text",
                            onClick = { debugTextEnabled = !debugTextEnabled },
                            dismissOnClick = false,
                            leadingIcon = {
                                if (debugTextEnabled) {
                                    Icon(
                                        Icons.Rounded.Visibility,
                                        contentDescription = "Debug text enabled"
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.VisibilityOff,
                                        contentDescription = "Debug text disabled"
                                    )
                                }
                            })
                    } else null
                )
            )

            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Bottom
                            )
                        )
                        .padding(bottom = 80.dp)
                ) {
                    AnimatedVisibility(
                        visible = showColorPicker || showPenSizePicker,
                        enter = expandVertically(
                            expandFrom = Alignment.Bottom,
                            animationSpec = tween(durationMillis = 300)
                        ) + fadeIn(animationSpec = tween(durationMillis = 300)),
                        exit = fadeOut(animationSpec = tween(durationMillis = 500))
                    ) {
                        Box(
                            modifier = Modifier
                                .width(208.dp)
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(colorScheme.surfaceDim)
                                .hazeBlur(
                                    input = HazeInput.Backdrop(hazeState),
                                    style = HazeMaterials.ultraThin(hazeThinColor)
                                )
                        ) {
                            this@Row.AnimatedVisibility(
                                visible = showColorPicker,
                                enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                                exit = fadeOut(animationSpec = tween(durationMillis = 300))
                            ) {
                                ColorPicker(
                                    selectedColor = currentPathState.value.color,
                                    colors = themeDrawColors,
                                    onAction = { action ->
                                        if (action is DrawingAction.SelectColor) {
                                            onColorSelected(action.color)
                                        }
                                        viewModel.onAction(action)
                                    })
                            }
                            this@Row.AnimatedVisibility(
                                visible = showPenSizePicker,
                                enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                                exit = fadeOut(animationSpec = tween(durationMillis = 300))
                            ) {
                                PenSizePicker(
                                    selectedSize = currentPathState.value.strokeWidth,
                                    sizes = listOf(2f, 5f, 10f, 20f, 40f, 60f, 80f, 100f),
                                    onAction = { action ->
                                        if (action is DrawingAction.SelectStrokeWidth) {
                                            onPenSizeSelected(action.strokeWidth)
                                        }
                                        viewModel.onAction(action)
                                    })
                            }
                        }
                    }
                    Spacer(Modifier.width(64.dp))
                }
            }

            Box(
                modifier = Modifier
                    .align(if (useHorizontalLayout) Alignment.TopEnd else Alignment.CenterEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                    .padding(top = 68.dp, bottom = 68.dp)
                    .padding(start = adaptivePaddingStart, end = adaptivePaddingEnd)
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center
            ) {
                VerticalFloatingToolbar(
                    onAction = viewModel::onAction,
                    isHandwritingMode = isHandwritingMode,
                    onToggleHandwritingMode = { enabled ->
                        viewModel.onAction(
                            DrawingAction.ToggleHandwritingMode(
                                enabled
                            )
                        )
                    },
                    onCollapseChange = { isSideControlsCollapsed = it },
                    isCollapsed = isSideControlsCollapsed,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    hazeState = hazeState,
                    hazeThinColor = hazeThinColor,
                )
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class CanvasViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CanvasViewModel::class.java)) {
            return CanvasViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun VerticalFloatingToolbar(
    onAction: (DrawingAction) -> Unit,
    isHandwritingMode: Boolean,
    onToggleHandwritingMode: (Boolean) -> Unit,
    onCollapseChange: (Boolean) -> Unit,
    isCollapsed: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    hazeState: HazeState,
    hazeThinColor: Color,
    modifier: Modifier = Modifier,
) {
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp

    val useHorizontalLayout = screenHeightDp < 480

    val content = @Composable {
        if (useHorizontalLayout) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isCollapsed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Undo
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    onClick = { if (canUndo)onAction(DrawingAction.Undo) },
                                    onLongClick = { onAction(DrawingAction.ClearCanvas) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo",
                                tint = if (canUndo) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                        // Redo
                        IconButton(
                            onClick = { onAction(DrawingAction.Redo) },
                            enabled = canRedo
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Redo, "Redo")
                        }
                        val handRadius by animateFloatAsState(
                            targetValue = if (isHandwritingMode) 100f else 25f,
                            label = ""
                        )
                        val penRadius by animateFloatAsState(
                            targetValue = if (!isHandwritingMode) 100f else 25f,
                            label = ""
                        )

                        val handModeShape = RoundedCornerShape(
                            topStart = 100f,
                            bottomStart = 100f,
                            topEnd = handRadius,
                            bottomEnd = handRadius
                        )

                        val penModeShape = RoundedCornerShape(
                            topStart = penRadius,
                            bottomStart = penRadius,
                            topEnd = 100f,
                            bottomEnd = 100f
                        )
                        // HandMode
                        FilledIconButton(
                            modifier = Modifier.size(48.dp),
                            shape = handModeShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (isHandwritingMode) colorScheme.tertiary else colorScheme.surfaceBright,
                                contentColor = if (isHandwritingMode) colorScheme.onTertiary else colorScheme.onSurface
                            ),
                            onClick = { onToggleHandwritingMode(true) },

                        ) {
                            Icon(painterResource(R.drawable.hand_drawn), "Hand")
                        }
                        // PenMode
                        FilledIconButton(
                            modifier = Modifier.size(48.dp),
                            shape = penModeShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (!isHandwritingMode) colorScheme.tertiary else colorScheme.surfaceBright,
                                contentColor = if (!isHandwritingMode) colorScheme.onTertiary else colorScheme.onSurface
                            ),
                            onClick = { onToggleHandwritingMode(false) },
                        ) {
                            Icon(painterResource(R.drawable.pen_drawn), "Pen")
                        }
                    }
                }
                // Collapse
                FilledIconButton(
                    onClick = { onCollapseChange(!isCollapsed) },
                    modifier = Modifier.size(height = 48.dp, width = 56.dp)
                ) {
                    Icon(
                        imageVector = if (isCollapsed) Icons.AutoMirrored.Rounded.KeyboardArrowLeft
                        else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null
                    )
                }
            }
        } else {
            // VERTICAL MODE — normal phones in portrait, tablets
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.spacedBy(
                    8.dp
                )
            ) {
                if (!isCollapsed) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Undo
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .combinedClickable(
                                    onClick = { if (canUndo)onAction(DrawingAction.Undo) },
                                    onLongClick = { onAction(DrawingAction.ClearCanvas) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo",
                                tint = if (canUndo) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                        // Redo
                        IconButton(
                            onClick = { onAction(DrawingAction.Redo) },
                            enabled = canRedo
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Redo, "Redo")
                        }
                    }
                }
                //Collapse
                FilledIconButton(
                    onClick = { onCollapseChange(!isCollapsed) },
                    modifier = Modifier.size(width = 48.dp, height = 56.dp)
                ) {
                    Icon(
                        imageVector = if (isCollapsed) Icons.AutoMirrored.Rounded.KeyboardArrowLeft
                        else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null
                    )
                }

                if (!isCollapsed) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val handRadius by animateFloatAsState(
                            targetValue = if (isHandwritingMode) 100f else 25f,
                            label = ""
                        )
                        val penRadius by animateFloatAsState(
                            targetValue = if (!isHandwritingMode) 100f else 25f,
                            label = ""
                        )

                        val handModeShape = RoundedCornerShape(
                            topStart = 100f,
                            bottomStart = handRadius,
                            topEnd = 100f,
                            bottomEnd = handRadius
                        )

                        val penModeShape = RoundedCornerShape(
                            topStart = penRadius,
                            bottomStart = 100f,
                            topEnd = penRadius,
                            bottomEnd = 100f
                        )
                        // HandMode
                        FilledIconButton(
                            modifier = Modifier.size(48.dp),
                            shape = handModeShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (isHandwritingMode) colorScheme.tertiary else colorScheme.surfaceBright,
                                contentColor = if (isHandwritingMode) colorScheme.onTertiary else colorScheme.onSurface
                            ),
                            onClick = { onToggleHandwritingMode(true) },

                            ) {
                            Icon(painterResource(R.drawable.hand_drawn), "Hand")
                        }
                        // PenMode
                        FilledIconButton(
                            modifier = Modifier.size(48.dp),
                            shape = penModeShape,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (!isHandwritingMode) colorScheme.tertiary else colorScheme.surfaceBright,
                                contentColor = if (!isHandwritingMode) colorScheme.onTertiary else colorScheme.onSurface
                            ),
                            onClick = { onToggleHandwritingMode(false) },
                        ) {
                            Icon(painterResource(R.drawable.pen_drawn), "Pen")
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100f))
            .background(hazeThinColor)
            .hazeBlur(
                input = HazeInput.Backdrop(hazeState),
                style = HazeMaterials.ultraThin(hazeThinColor)
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun ColorPicker(
    selectedColor: Color,
    colors: List<Color>,
    onAction: (DrawingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorButtonSize = 28.dp
    val itemsInRow = 4
    val spacing = 16.dp

    Column(
        modifier = modifier
            .wrapContentSize(Alignment.Center)
            .padding(8.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {}),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        val numberOfRows = (colors.size + itemsInRow - 1) / itemsInRow

        repeat(numberOfRows) { rowIndex ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val startIndex = rowIndex * itemsInRow
                val endIndex = minOf(startIndex + itemsInRow, colors.size)

                for (i in startIndex until endIndex) {
                    val color = colors[i]
                    val isSelected = selectedColor == color

                    if (i > startIndex) {
                        Spacer(modifier = Modifier.width(spacing))
                    }

                    Box(
                        modifier = Modifier
                            .size(colorButtonSize)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) colorScheme.onSurface else colorScheme.onSurface.copy(
                                    alpha = 0.4f
                                ),
                                shape = CircleShape
                            )

                            .border(
                                width = if (isSelected) 3.5.dp else 2.dp,
                                color = colorScheme.surfaceDim,
                                shape = CircleShape
                            )
                            .clickable {
                                onAction(DrawingAction.SelectColor(color))
                            })
                }
            }
        }
    }
}


@Composable
fun PenSizePicker(
    selectedSize: Float,
    sizes: List<Float>,
    onAction: (DrawingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sizeButtonSize = 28.dp
    val itemsInRow = 4
    val spacing = 16.dp
    val onSurfaceColor = colorScheme.onSurface
    val onSelectColor = colorScheme.primary
    val maxPenSize = sizes.maxOrNull() ?: 1f

    Column(
        modifier = modifier
            .wrapContentSize(Alignment.Center)
            .padding(8.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {}),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        val numberOfRows = (sizes.size + itemsInRow - 1) / itemsInRow

        repeat(numberOfRows) { rowIndex ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val startIndex = rowIndex * itemsInRow
                val endIndex = minOf(startIndex + itemsInRow, sizes.size)

                for (i in startIndex until endIndex) {
                    val size = sizes[i]
                    val isSelected = selectedSize == size

                    if (i > startIndex) {
                        Spacer(modifier = Modifier.width(spacing))
                    }

                    Box(
                        modifier = Modifier
                            .size(sizeButtonSize)
                            .clip(CircleShape)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) onSurfaceColor else onSurfaceColor.copy(
                                    alpha = 0.4f
                                ),
                                shape = CircleShape
                            )
                            .clickable {
                                onAction(DrawingAction.SelectStrokeWidth(size))
                            }, contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxRadius = this.size.minDimension * 8 / 10
                            val rectWidth = (size / maxPenSize) * maxRadius
                            drawRoundRect(
                                color = if (isSelected) onSelectColor else onSurfaceColor,
                                topLeft = Offset(
                                    x = (this.size.width - rectWidth) / 2,
                                    y = (this.size.height - maxRadius) / 2
                                ),
                                size = Size(width = rectWidth, height = maxRadius),
                                cornerRadius = CornerRadius(100f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZoomLevelBadge(
    zoomLevel: Float,
    hazeState: HazeState,
    hazeThinColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val percentage = (zoomLevel * 100f).roundToInt()
    val pillShape = RoundedCornerShape(100f)

    val baseStyle = typography.labelMedium
    val scaledTextStyle = baseStyle.copy(
        fontSize = baseStyle.fontSize * 1.5f,
        lineHeight = baseStyle.lineHeight * 1.5f
    )

    Box(
        modifier = modifier
            .clip(pillShape)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .background(containerColor.copy(alpha = 0.35f))
            .hazeBlur(
                input = HazeInput.Backdrop(hazeState),
                style = HazeMaterials.ultraThin(hazeThinColor)
            )
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$percentage%",
            style = scaledTextStyle,
            color = colorScheme.onSurface
        )
    }
}