@file:Suppress("VariableNeverRead", "AssignedValueIsNeverRead")

package com.xenonware.notes.util.sketch

import android.os.Build
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xenonware.notes.viewmodel.CurrentPathState
import com.xenonware.notes.viewmodel.DrawingAction
import com.xenonware.notes.viewmodel.DrawingAction.Draw
import com.xenonware.notes.viewmodel.DrawingAction.Erase
import com.xenonware.notes.viewmodel.DrawingAction.NewPathStart
import com.xenonware.notes.viewmodel.DrawingAction.PathEnd
import com.xenonware.notes.viewmodel.PathData
import com.xenonware.notes.viewmodel.PathOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.ui.graphics.Canvas as ComposeCanvas

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun NoteCanvas(
    paths: List<PathData>,
    currentPath: PathData?,
    currentToolState: CurrentPathState,
    isEraserMode: Boolean,
    onAction: (DrawingAction) -> Unit,
    isHandwritingMode: Boolean,
    modifier: Modifier = Modifier,
    gridEnabled: Boolean = false,
    drawColors: List<Color> = emptyList(),
    debugText: Boolean = false,
    debugPoints: Boolean = false,
    interactable: Boolean = true,
    canvasBorderColor: Color = Color.Unspecified,
    canvasBorderWidth: Dp = 2.dp,
    maxZoom: Float = 4f,
    zoomSnapDetents: List<Float> = listOf(1f),
    zoomSnapThreshold: Float = 0.06f,
    onZoomLevelChange: ((Float) -> Unit)? = null,
) {
    var debugString by remember { mutableStateOf("") }

    // --- DOUBLE TAP AND HOLD STATE ---
    var lastUpTime by remember { mutableLongStateOf(0L) }
    var isDoubleTapSequence by remember { mutableStateOf(false) }
    var fillJob by remember { mutableStateOf<Job?>(null) }

    // --- BUFFERING STATE ---
    var cachedBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var drawnPathsCount by remember { mutableIntStateOf(0) }
    var currentPathBakedSize by remember { mutableIntStateOf(0) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // --- VIEW TRANSFORM STATE (pan / zoom) ---
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasScale by remember { mutableFloatStateOf(1f) }
    var minCanvasScale by remember { mutableFloatStateOf(1f) }

    // --- GESTURE STATE ---
    var isTransformGesture by remember { mutableStateOf(false) }
    var transformBaseDirty by remember { mutableStateOf(true) }
    var lastCentroid by remember { mutableStateOf(Offset.Zero) }
    var lastSpread by remember { mutableFloatStateOf(0f) }
    var isOneFingerPanning by remember { mutableStateOf(false) }
    var lastPanPosition by remember { mutableStateOf(Offset.Zero) }
    var suppressSingleTouchUntilRelease by remember { mutableStateOf(false) }
    var isEraseGesture by remember { mutableStateOf(false) }
    var isDrawGesture by remember { mutableStateOf(false) }
    var drawGestureDistance by remember { mutableFloatStateOf(0f) }

    var cursorPos by remember { mutableStateOf<Offset?>(null) }
    val drawColorsState = remember { mutableStateOf(drawColors) }
    SideEffect { drawColorsState.value = drawColors }

    val coroutineScope = rememberCoroutineScope()
    val view = LocalView.current

    val textMeasurer = rememberTextMeasurer()

    // --- SHAPE SNAP STATE ---
    var holdJob by remember { mutableStateOf<Job?>(null) }
    var lastTouchPosition by remember { mutableStateOf(Offset.Zero) }
    var isShapeSnapped by remember { mutableStateOf(false) }


    // 1. Handle Paths Updates (Drawing, Erasing, Undo, Load)

    LaunchedEffect(drawColors) {
        currentPathBakedSize = 0
    }

    LaunchedEffect(paths, canvasSize, drawColors) {
        if (canvasSize == IntSize.Zero) return@LaunchedEffect

        val currentBitmap = cachedBitmap
        val isAppend = paths.size == drawnPathsCount + 1 &&
                       currentBitmap != null &&
                       currentBitmap.width == canvasSize.width &&
                       currentBitmap.height == canvasSize.height

        if (isAppend) {
            val canvas = ComposeCanvas(currentBitmap)
            val paint = Paint().apply { isAntiAlias = true }
            val newPath = paths.last()
            drawPathToCanvas(canvas, paint, newPath.path, newPath.color, newPath.colorIndex, drawColors, newPath.isShape, newPath.fillColor, newPath.fillColorIndex)
            drawnPathsCount = paths.size
            currentPathBakedSize = 0
        } else {
            coroutineScope.launch(Dispatchers.Default) {
                val newBitmap = ImageBitmap(canvasSize.width, canvasSize.height)
                val canvas = ComposeCanvas(newBitmap)
                val paint = Paint().apply { isAntiAlias = true }
                paths.forEach { pathData ->
                    drawPathToCanvas(canvas, paint, pathData.path, pathData.color, pathData.colorIndex, drawColors, pathData.isShape, pathData.fillColor, pathData.fillColorIndex)
                }
                withContext(Dispatchers.Main) {
                    cachedBitmap = newBitmap
                    drawnPathsCount = paths.size
                    currentPathBakedSize = 0
                }
            }
        }
    }

    // 2. Handle "Current" Active Path
    LaunchedEffect(currentPath) {
        val bitmap = cachedBitmap ?: return@LaunchedEffect

        if (currentPath == null) {
            currentPathBakedSize = 0
            return@LaunchedEffect
        }

        if (currentPath.path.size < currentPathBakedSize) {
            currentPathBakedSize = 0
        }

        val bufferSize = 4
        val safeIndex = currentPath.path.size - bufferSize

        if (safeIndex > currentPathBakedSize && safeIndex > 1) {
            val canvas = ComposeCanvas(bitmap)
            val paint = Paint().apply { isAntiAlias = true }

            val startIdx = (currentPathBakedSize - 1).coerceAtLeast(0)
            val segmentToBake = currentPath.path.subList(startIdx, safeIndex + 1)

            drawPathToCanvas(canvas, paint, segmentToBake,
                currentPath.color, currentPath.colorIndex, drawColors)
            currentPathBakedSize = safeIndex
        }
    }

    LaunchedEffect(isShapeSnapped) {
        if (isShapeSnapped) {
            coroutineScope.launch(Dispatchers.Default) {
                // 1. Create a fresh bitmap
                val newBitmap = ImageBitmap(canvasSize.width, canvasSize.height)
                val canvas = ComposeCanvas(newBitmap)
                val paint = Paint().apply { isAntiAlias = true }

                // 2. Draw ONLY the completed paths (the viewmodel paths).
                paths.forEach { pathData ->
                    drawPathToCanvas(canvas, paint, pathData.path, pathData.color, pathData.colorIndex, drawColors, pathData.isShape, pathData.fillColor, pathData.fillColorIndex)
                }

                // 3. Swap the bitmap
                withContext(Dispatchers.Main) {
                    cachedBitmap = newBitmap
                    drawnPathsCount = paths.size
                    currentPathBakedSize = 0
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val viewportSize = Offset(
            constraints.maxWidth.toFloat(),
            constraints.maxHeight.toFloat()
        )
        val canvasSidePx = maxOf(viewportSize.x, viewportSize.y)
        val canvasSideDp = with(LocalDensity.current) { canvasSidePx.toDp() }

        val viewportCenter = Offset(viewportSize.x / 2f, viewportSize.y / 2f)
        val canvasCenter = Offset(canvasSidePx / 2f, canvasSidePx / 2f)

        val edgeMarginPx = with(LocalDensity.current) { 2.dp.toPx() }

        LaunchedEffect(viewportSize.x, viewportSize.y) {
            if (canvasSidePx <= 0f) return@LaunchedEffect
            minCanvasScale = (minOf(viewportSize.x, viewportSize.y) / canvasSidePx).coerceAtMost(1f)
            canvasScale = canvasScale.coerceIn(minCanvasScale, maxZoom)
            panOffset = clampPan(
                panOffset, canvasScale, canvasSidePx, viewportSize, edgeMargin = edgeMarginPx
            )
        }

        LaunchedEffect(canvasScale) {
            onZoomLevelChange?.invoke(canvasScale)
        }

        fun toCanvasPosition(position: Offset): Offset =
            canvasCenter + (position - viewportCenter - panOffset) / canvasScale

        fun isInsideCanvas(position: Offset): Boolean =
            position.x >= 0f && position.y >= 0f &&
                position.x <= canvasSidePx && position.y <= canvasSidePx

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInteropFilter { event ->
                    if (!interactable) return@pointerInteropFilter true

                    val actionMasked = event.actionMasked
                    val pointerCount = event.pointerCount
                    if (pointerCount <= 0) return@pointerInteropFilter false

                    val stylusPointerIndex = (0 until pointerCount).firstOrNull { index ->
                        val tool = event.getToolType(index)
                        tool == MotionEvent.TOOL_TYPE_STYLUS || tool == MotionEvent.TOOL_TYPE_ERASER
                    }
                    val stylusPointerAvailable = stylusPointerIndex != null
                    val inputPointerIndex = stylusPointerIndex ?: 0
                    val inputPressure = event.getPressure(inputPointerIndex)

                    val toolInt = event.getToolType(inputPointerIndex)
                    val toolStr = when (toolInt) {
                        MotionEvent.TOOL_TYPE_UNKNOWN -> "UNKNOWN"
                        MotionEvent.TOOL_TYPE_FINGER -> "FINGER"
                        MotionEvent.TOOL_TYPE_STYLUS -> "STYLUS"
                        MotionEvent.TOOL_TYPE_MOUSE -> "MOUSE"
                        MotionEvent.TOOL_TYPE_ERASER -> "ERASER"
                        else -> "OTHER"
                    }

                    val isStylusTool = toolInt == MotionEvent.TOOL_TYPE_STYLUS ||
                        toolInt == MotionEvent.TOOL_TYPE_ERASER
                    val isFingerTool = toolInt == MotionEvent.TOOL_TYPE_FINGER ||
                        toolInt == MotionEvent.TOOL_TYPE_UNKNOWN

                    val currentPos = Offset(event.getX(inputPointerIndex), event.getY(inputPointerIndex))
                    val canvasPos = toCanvasPosition(currentPos)

                    fun centroidOfPointers(): Offset {
                        var sumX = 0f
                        var sumY = 0f
                        for (index in 0 until pointerCount) {
                            sumX += event.getX(index)
                            sumY += event.getY(index)
                        }
                        return Offset(sumX / pointerCount, sumY / pointerCount)
                    }

                    fun spreadOfPointers(): Float {
                        if (pointerCount < 2) return 0f
                        var total = 0f
                        var pairs = 0
                        for (i in 0 until pointerCount) {
                            for (j in i + 1 until pointerCount) {
                                val a = Offset(event.getX(i), event.getY(i))
                                val b = Offset(event.getX(j), event.getY(j))
                                total += (a - b).getDistance()
                                pairs++
                            }
                        }
                        return if (pairs == 0) 0f else total / pairs
                    }

                    if (debugText) {
                        val actionStr = MotionEvent.actionToString(event.action)
                        val btnState = event.buttonState
                        val btnStr = buildString {
                            if (btnState == 0) append("NONE ")
                            if ((btnState and MotionEvent.BUTTON_PRIMARY) != 0) append("PRIMARY ")
                            if ((btnState and MotionEvent.BUTTON_SECONDARY) != 0) append("SECONDARY ")
                            if ((btnState and MotionEvent.BUTTON_TERTIARY) != 0) append("TERTIARY ")
                            if ((btnState and MotionEvent.BUTTON_BACK) != 0) append("BACK ")
                            if ((btnState and MotionEvent.BUTTON_FORWARD) != 0) append("FORWARD ")
                            if ((btnState and MotionEvent.BUTTON_STYLUS_PRIMARY) != 0) append("STYLUS_PRIMARY ")
                            if ((btnState and MotionEvent.BUTTON_STYLUS_SECONDARY) != 0) append("STYLUS_SECONDARY ")
                        }.trimEnd()

                        debugString = "" +
                            "Action: $actionStr (${event.action})\n" +
                            "X: ${String.format(Locale.US, "%.1f", event.x)}, Y: ${String.format(Locale.US, "%.1f", event.y)}\n" +
                            "Canvas X: ${String.format(Locale.US, "%.1f", canvasPos.x)}, Y: ${String.format(Locale.US, "%.1f", canvasPos.y)}\n" +
                            "Pressure: ${String.format(Locale.US, "%.2f", inputPressure)}\n" +
                            "Tool: $toolStr ($toolInt)\n" +
                            "Button: $btnStr ($btnState)\n" +
                            "Pointer Count: $pointerCount\n" +
                            "Size: ${String.format(Locale.US, "%.2f", event.size)}\n" +
                            "Orientation: ${String.format(Locale.US, "%.2f", event.orientation)}\n" +
                            "Zoom: ${String.format(Locale.US, "%.2f", canvasScale)}\n" +
                            "Pan: ${String.format(Locale.US, "%.0f", panOffset.x)}, ${String.format(Locale.US, "%.0f", panOffset.y)}\n" +
                            "Path Points: ${currentPath?.path?.size ?: 0}\n" +
                            "Snapped: $isShapeSnapped"
                    }

                    // --- MULTI TOUCH: PAN + ZOOM (fingers only, a stylus always wins) ---
                    if (!stylusPointerAvailable) {
                        when (actionMasked) {
                            MotionEvent.ACTION_POINTER_DOWN -> {
                                when {
                                    isDrawGesture -> {
                                        onAction(PathEnd)
                                        if (drawGestureDistance < 12f) {
                                            onAction(DrawingAction.Undo)
                                        }
                                    }

                                    isEraseGesture -> onAction(PathEnd)
                                }
                                holdJob?.cancel()
                                fillJob?.cancel()
                                isShapeSnapped = false
                                cursorPos = null
                                isDrawGesture = false
                                drawGestureDistance = 0f
                                isEraseGesture = false
                                isOneFingerPanning = false
                                isTransformGesture = true
                                transformBaseDirty = true
                                suppressSingleTouchUntilRelease = true
                            }

                            MotionEvent.ACTION_POINTER_UP -> {
                                if (isTransformGesture) transformBaseDirty = true
                            }

                            MotionEvent.ACTION_MOVE -> {
                                if (isTransformGesture) {
                                    val centroid = centroidOfPointers()
                                    val spread = spreadOfPointers()
                                    if (transformBaseDirty) {
                                        lastCentroid = centroid
                                        lastSpread = spread
                                        transformBaseDirty = false
                                    } else {
                                        var newScale = canvasScale
                                        if (pointerCount >= 2 && lastSpread > 1f && spread > 1f) {
                                            val rawScale = canvasScale * (spread / lastSpread)
                                            newScale = snapZoomToDetents(
                                                rawScale = rawScale,
                                                currentScale = canvasScale,
                                                detents = zoomSnapDetents,
                                                threshold = zoomSnapThreshold,
                                                min = minCanvasScale,
                                                max = maxZoom
                                            )
                                        }
                                        val movedPan = panOffset + (centroid - lastCentroid)
                                        val canvasAtFocus = canvasCenter +
                                            (centroid - viewportCenter - movedPan) / canvasScale
                                        val anchoredPan = centroid - viewportCenter -
                                            (canvasAtFocus - canvasCenter) * newScale
                                        canvasScale = newScale
                                        panOffset = clampPan(
                                            anchoredPan, newScale, canvasSidePx, viewportSize,
                                            edgeMargin = edgeMarginPx
                                        )
                                        lastCentroid = centroid
                                        lastSpread = spread
                                    }
                                    return@pointerInteropFilter true
                                }
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                isTransformGesture = false
                            }
                        }
                    }

                    if (stylusPointerAvailable &&
                        actionMasked == MotionEvent.ACTION_POINTER_UP &&
                        event.actionIndex == stylusPointerIndex
                    ) {
                        if (isDrawGesture) {
                            lastUpTime = System.currentTimeMillis()
                            fillJob?.cancel()
                            holdJob?.cancel()
                            isShapeSnapped = false
                            isDrawGesture = false
                            drawGestureDistance = 0f
                            onAction(PathEnd)
                        }
                        if (isEraseGesture) {
                            onAction(PathEnd)
                            isEraseGesture = false
                        }
                        cursorPos = null
                        suppressSingleTouchUntilRelease = true
                        return@pointerInteropFilter true
                    }

                    if (isTransformGesture) return@pointerInteropFilter true

                    if (actionMasked == MotionEvent.ACTION_DOWN) {
                        suppressSingleTouchUntilRelease = false
                        isOneFingerPanning = false
                        isEraseGesture = false
                    }
                    if (suppressSingleTouchUntilRelease) return@pointerInteropFilter true

                    val isEraser = toolInt == MotionEvent.TOOL_TYPE_ERASER || isEraserMode
                    val canDraw = isStylusTool || (isHandwritingMode && isFingerTool)

                    // --- ERASER INPUT ---
                    if (isEraser && canDraw) {
                        when (actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                isEraseGesture = isInsideCanvas(canvasPos)
                                if (isEraseGesture) {
                                    Log.d("NoteCanvasInput", "Input Tool: $toolStr")
                                    onAction(Erase(canvasPos))
                                    cursorPos = canvasPos
                                }
                            }

                            MotionEvent.ACTION_MOVE -> {
                                if (isEraseGesture) {
                                    onAction(Erase(canvasPos))
                                    cursorPos = canvasPos
                                }
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                if (isEraseGesture) onAction(PathEnd)
                                isEraseGesture = false
                                cursorPos = null
                            }

                            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE -> {
                                cursorPos = canvasPos
                            }

                            MotionEvent.ACTION_HOVER_EXIT -> {
                                cursorPos = null
                            }
                        }
                        return@pointerInteropFilter true
                    }

                    // --- DRAWING INPUT ---
                    if (canDraw) {
                        when (actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                if (!isInsideCanvas(canvasPos)) return@pointerInteropFilter true

                                Log.d("NoteCanvasInput", "Input Tool: $toolStr")
                                isDrawGesture = true
                                drawGestureDistance = 0f
                                val now = System.currentTimeMillis()
                                if (now - lastUpTime < 300L) {
                                    isDoubleTapSequence = true
                                    fillJob = coroutineScope.launch {
                                        delay(500L.milliseconds)
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                        withContext(Dispatchers.Main) {
                                            onAction(NewPathStart)

                                            val lastPath = paths.lastOrNull()
                                            if (lastPath != null) {
                                                var pathLength = 0f
                                                for (i in 1 until lastPath.path.size) {
                                                    pathLength += (lastPath.path[i].offset - lastPath.path[i-1].offset).getDistance()
                                                }
                                                if (pathLength < 50f) {
                                                    onAction(DrawingAction.Undo)
                                                }
                                            }

                                            onAction(DrawingAction.FillShape(canvasPos, currentToolState.color))
                                        }
                                    }
                                } else {
                                    isDoubleTapSequence = false
                                }

                                cursorPos = null
                                isShapeSnapped = false
                                holdJob?.cancel()
                                lastTouchPosition = canvasPos

                                onAction(NewPathStart)
                                onAction(Draw(canvasPos, inputPressure))
                            }

                            MotionEvent.ACTION_MOVE -> {
                                val dist = (canvasPos - lastTouchPosition).getDistance()
                                drawGestureDistance += dist
                                if (dist > 20f) {
                                    fillJob?.cancel()
                                }

                                if (!isShapeSnapped) {
                                    onAction(Draw(canvasPos, inputPressure))
                                }

                                // --- SNAP LOGIC ---
                                if (dist > 20f) {
                                    lastTouchPosition = canvasPos
                                    holdJob?.cancel()

                                    if (!isShapeSnapped) {
                                        holdJob = coroutineScope.launch {
                                            delay(1000L.milliseconds)

                                            currentPath?.let { activePath ->
                                                val shapePath = ShapeRecognizer.recognizeAndCreatePath(
                                                    points = activePath.path,
                                                    originalThickness = currentToolState.strokeWidth
                                                )

                                                if (shapePath != null) {
                                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)

                                                    isShapeSnapped = true

                                                    withContext(Dispatchers.Main) {
                                                        onAction(DrawingAction.SnapToShape(shapePath))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                lastUpTime = System.currentTimeMillis()
                                fillJob?.cancel()
                                holdJob?.cancel()
                                isShapeSnapped = false
                                isDrawGesture = false
                                drawGestureDistance = 0f
                                onAction(PathEnd)
                            }

                            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE -> {
                                cursorPos = canvasPos
                            }

                            MotionEvent.ACTION_HOVER_EXIT -> {
                                cursorPos = null
                            }
                        }
                        return@pointerInteropFilter true
                    }

                    // --- ONE FINGER PAN (pen mode only: the finger does not draw) ---
                    if (isFingerTool) {
                        when (actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                isOneFingerPanning = true
                                lastPanPosition = currentPos
                            }

                            MotionEvent.ACTION_MOVE -> {
                                if (isOneFingerPanning) {
                                    panOffset = clampPan(
                                        panOffset + (currentPos - lastPanPosition),
                                        canvasScale, canvasSidePx, viewportSize,
                                        edgeMargin = edgeMarginPx
                                    )
                                    lastPanPosition = currentPos
                                }
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                isOneFingerPanning = false
                            }
                        }
                        return@pointerInteropFilter true
                    }

                    return@pointerInteropFilter true
                }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .requiredSize(canvasSideDp)
                    .graphicsLayer {
                        scaleX = canvasScale
                        scaleY = canvasScale
                        translationX = panOffset.x
                        translationY = panOffset.y
                    }
                    .drawWithContent {
                        drawContent()
                        if (canvasBorderColor != Color.Unspecified && canvasBorderWidth > 0.dp) {
                            val strokeWidth = (canvasBorderWidth.toPx() / canvasScale)
                                .coerceAtMost(minOf(size.width, size.height) / 2f)
                            if (strokeWidth > 0f) {
                                drawRect(
                                    color = canvasBorderColor,
                                    topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                                    size = Size(
                                        size.width - strokeWidth,
                                        size.height - strokeWidth
                                    ),
                                    style = Stroke(width = strokeWidth)
                                )
                            }
                        }
                    }
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val currentSize = IntSize(size.width.toInt(), size.height.toInt())
                            if (canvasSize != currentSize) {
                                canvasSize = currentSize
                            }

                            if (cachedBitmap == null && size.width > 0 && size.height > 0) {
                                cachedBitmap = ImageBitmap(size.width.toInt(), size.height.toInt())
                            }

                            val cellSizePx = 25.sp.roundToPx()
                            val gridColor = Color.LightGray
                            val xLines = (size.width / cellSizePx).toInt()
                            val yLines = (size.height / cellSizePx).toInt()

                            onDrawBehind {
                                if (gridEnabled) {
                                    for (i in 0..xLines) {
                                        val x = i * cellSizePx.toFloat()
                                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height))
                                    }
                                    for (i in 0..yLines) {
                                        val y = i * cellSizePx.toFloat()
                                        drawLine(gridColor, Offset(0f, y), Offset(0f, size.height))
                                    }
                                }

                                cachedBitmap?.let {
                                    drawImage(image = it, topLeft = Offset.Zero)
                                }

                                currentPath?.let {
                                    val startIdx = (currentPathBakedSize - 1).coerceAtLeast(0)
                                    val liveSegment = if (startIdx < it.path.size) it.path.subList(startIdx, it.path.size) else emptyList()
                                    drawPathScope(liveSegment, it.color, it.colorIndex, drawColorsState.value, debugPoints, it.isShape, it.fillColor, it.fillColorIndex)
                                }
                                cursorPos?.let { drawCursor(it) }

                                if (debugText && debugString.isNotEmpty()) {
                                    val textLayoutResult = textMeasurer.measure(
                                        text = debugString,
                                        style = TextStyle(fontSize = 14.sp)
                                    )
                                    val textWidth = textLayoutResult.size.width
                                    val textHeight = textLayoutResult.size.height
                                    val textOffset = Offset(
                                        x = (size.width - textWidth) / 2f,
                                        y = (size.height - textHeight) / 2f
                                    )

                                    drawText(
                                        textMeasurer = textMeasurer,
                                        text = debugString,
                                        topLeft = textOffset,
                                        style = TextStyle(fontSize = 14.sp, color = Color.White),
                                        blendMode = BlendMode.Difference
                                    )
                                }
                            }
                        }
                )
            }
        }
    }
}

internal fun snapZoomToDetents(
    rawScale: Float,
    currentScale: Float,
    detents: List<Float>,
    threshold: Float,
    min: Float,
    max: Float
): Float {
    val clamped = rawScale.coerceIn(min, max)
    if (detents.isEmpty() || threshold <= 0f) return clamped

    val restingDetent = detents.firstOrNull { abs(currentScale - it) <= 0.0001f }
    val approachTolerance = threshold * currentScale
    val releaseTolerance = approachTolerance * 1.5f

    if (restingDetent != null) {
        return if (abs(rawScale - restingDetent) > releaseTolerance) clamped else restingDetent
    }

    val nearest = detents.minByOrNull { detent -> abs(detent - clamped) } ?: return clamped
    val isApproaching = abs(clamped - nearest) <= approachTolerance
    val wasCrossed = nearest in minOf(currentScale, clamped)..maxOf(currentScale, clamped)

    return if (isApproaching || wasCrossed) nearest else clamped
}

private fun clampPan(
    pan: Offset,
    scale: Float,
    canvasSide: Float,
    viewport: Offset,
    edgeMargin: Float = 0f
): Offset {
    if (canvasSide <= 0f) return Offset.Zero
    val half = canvasSide * scale / 2f
    val maxX = abs(half - viewport.x / 2f) + edgeMargin
    val maxY = abs(half - viewport.y / 2f) + edgeMargin
    return Offset(
        pan.x.coerceIn(-maxX, maxX),
        pan.y.coerceIn(-maxY, maxY)
    )
}

// --- HELPER FUNCTIONS ---

private fun drawPathToCanvas(
    canvas: ComposeCanvas,
    paint: Paint,
    path: List<PathOffset>,
    color: Color,
    colorIndex: Int = -1,
    drawColors: List<Color> = emptyList(),
    isShape: Boolean = false,
    fillColor: Color = Color.Transparent,
    fillColorIndex: Int = -1
) {
    if (path.isEmpty()) return

    if (isShape && fillColor != Color.Transparent) {
        val resolvedFillColor = if (fillColorIndex in drawColors.indices) drawColors[fillColorIndex] else fillColor
        val fillPaint = Paint().apply {
            this.color = resolvedFillColor
            this.style = PaintingStyle.Fill
            this.isAntiAlias = true
        }
        val composePath = androidx.compose.ui.graphics.Path()
        composePath.moveTo(path[0].offset.x, path[0].offset.y)
        for (i in 1 until path.size) {
            composePath.lineTo(path[i].offset.x, path[i].offset.y)
        }
        composePath.close()
        canvas.drawPath(composePath, fillPaint)
    }

    val resolvedColor = if (colorIndex in drawColors.indices) {
        drawColors[colorIndex]
    } else {
        color
    }
    paint.color = resolvedColor
    paint.style = PaintingStyle.Fill

    if (path.size < 2) {
        val p = path.first()
        canvas.drawCircle(p.offset, p.thickness / 2, paint)
        return
    }

    for (i in 1..path.lastIndex) {
        val start = path[i - 1]
        val end = path[i]
        val distance = (end.offset - start.offset).getDistance()

        if (distance < 1f) continue

        val steps = ceil(distance / 2.5f).toInt().coerceAtLeast(2)

        var previousPoint = start.offset
        var previousThickness = start.thickness

        for (step in 1..steps) {
            val t = step.toFloat() / steps

            val currentPoint = when {
                end.controlPoint1 != Offset.Unspecified && end.controlPoint2 != Offset.Unspecified ->
                    cubicBezier(t, start.offset, end.controlPoint1, end.controlPoint2, end.offset)
                end.controlPoint1 != Offset.Unspecified ->
                    quadraticBezier(t, start.offset, end.controlPoint1, end.offset)
                else -> Offset(
                    lerp(start.offset.x, end.offset.x, t),
                    lerp(start.offset.y, end.offset.y, t)
                )
            }

            val currentThickness = lerp(start.thickness, end.thickness, t)

            paint.strokeWidth = (previousThickness + currentThickness) / 2f
            paint.strokeCap = StrokeCap.Round

            canvas.drawLine(previousPoint, currentPoint, paint)

            previousPoint = currentPoint
            previousThickness = currentThickness
        }
    }
}

private fun DrawScope.drawPathScope(
    path: List<PathOffset>,
    color: Color,
    colorIndex: Int = -1,
    drawColors: List<Color> = emptyList(),
    drawDebugPoints: Boolean = false,
    isShape: Boolean = false,
    fillColor: Color = Color.Transparent,
    fillColorIndex: Int = -1
) {
    if (path.isEmpty()) return

    if (isShape && fillColor != Color.Transparent) {
        val resolvedFillColor = if (fillColorIndex in drawColors.indices) drawColors[fillColorIndex] else fillColor
        val composePath = androidx.compose.ui.graphics.Path()
        composePath.moveTo(path[0].offset.x, path[0].offset.y)
        for (i in 1 until path.size) {
            composePath.lineTo(path[i].offset.x, path[i].offset.y)
        }
        composePath.close()
        drawPath(
            path = composePath,
            color = resolvedFillColor,
            style = androidx.compose.ui.graphics.drawscope.Fill
        )
    }

    val resolvedColor = if (colorIndex in drawColors.indices) {
        drawColors[colorIndex]
    } else {
        color
    }

    if (path.size < 2) {
        val p = path.first()
        drawCircle(resolvedColor, radius = p.thickness / 2, center = p.offset)
        return
    }

    for (i in 1..path.lastIndex) {
        val start = path[i - 1]
        val end = path[i]
        val distance = (end.offset - start.offset).getDistance()

        if (distance < 1f) {
            drawLine(
                color = resolvedColor,
                start = start.offset,
                end = end.offset,
                strokeWidth = (start.thickness + end.thickness) / 2f,
                cap = StrokeCap.Round
            )
            continue
        }

        val steps = ceil(distance / 2.5f).toInt().coerceAtLeast(2)
        var previousPoint = start.offset
        var previousThickness = start.thickness

        for (step in 1..steps) {
            val t = step.toFloat() / steps
            val currentPoint = when {
                end.controlPoint1 != Offset.Unspecified && end.controlPoint2 != Offset.Unspecified ->
                    cubicBezier(t, start.offset, end.controlPoint1, end.controlPoint2, end.offset)
                end.controlPoint1 != Offset.Unspecified ->
                    quadraticBezier(t, start.offset, end.controlPoint1, end.offset)
                else -> Offset(
                    lerp(start.offset.x, end.offset.x, t),
                    lerp(start.offset.y, end.offset.y, t)
                )
            }
            val currentThickness = lerp(start.thickness, end.thickness, t)

            drawLine(
                color = resolvedColor,
                start = previousPoint,
                end = currentPoint,
                strokeWidth = (previousThickness + currentThickness) / 2f,
                cap = StrokeCap.Round
            )
            previousPoint = currentPoint
            previousThickness = currentThickness
        }
    }

    if (drawDebugPoints) {
        drawPoints(path.filter { p -> p.controlPoint1 != Offset.Unspecified }.map { p -> p.controlPoint1 }, PointMode.Points, Color.Cyan, 4f)
        drawPoints(path.filter { p -> p.controlPoint2 != Offset.Unspecified }.map { p -> p.controlPoint2 }, PointMode.Points, Color.Cyan, 4f)
        drawPoints(path.map { p -> p.offset }, PointMode.Points, Color.Red, 2.5f)
    }
}

private fun DrawScope.drawCursor(cursor: Offset) {
    drawCircle(Color.LightGray, radius = 5f, center = cursor, style = Stroke())
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float = (1 - fraction) * start + fraction * stop
private fun cubicBezier(t: Float, p0: Offset, p1: Offset, p2: Offset, p3: Offset): Offset {
    val u = 1 - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    val x = uuu * p0.x + 3 * uu * t * p1.x + 3 * u * tt * p2.x + ttt * p3.x
    val y = uuu * p0.y + 3 * uu * t * p1.y + 3 * u * tt * p2.y + ttt * p3.y
    return Offset(x, y)
}
private fun quadraticBezier(t: Float, p0: Offset, p1: Offset, p2: Offset): Offset {
    val u = 1 - t
    val tt = t * t
    val uu = u * u
    val x = uu * p0.x + 2 * u * t * p1.x + tt * p2.x
    val y = uu * p0.y + 2 * u * t * p1.y + tt * p2.y
    return Offset(x, y)
}
