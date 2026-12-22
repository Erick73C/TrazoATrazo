package com.example.trazoatrazo.drawings.special

import androidx.activity.compose.BackHandler
import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.audio.soundClick
import com.example.trazoatrazo.data.PixelArtwork
import com.example.trazoatrazo.data.local.repository.PixelArtRepository
import com.example.trazoatrazo.presentation.pixeleditor.PixelArtViewModel
import com.example.trazoatrazo.ui.skin.SkinAwareSurface
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.skinAccent
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.skinTrack
import com.example.trazoatrazo.ui.theme.AppColors
import kotlinx.coroutines.launch
import kotlin.math.*


private val CheckerLight         = Color(0xFFE8E8E8)
private val CheckerDark          = Color(0xFFCCCCCC)
private val GridLineColor        = Color.Black.copy(alpha = 0.12f)
private val SelectionBorderColor = Color(0xFF29B6F6)

private val basePalette = listOf(
    Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFFE53935), Color(0xFFFB8C00),
    Color(0xFFFFEB3B), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFF8E24AA),
    Color(0xFFEC407A), Color(0xFF6D4C41), Color(0xFF9E9E9E)
)

private val gridSizes     = listOf(8, 16, 32)
private const val MIN_ZOOM = 1f
private const val MAX_ZOOM = 4f

// ── Herramientas disponibles ───────────────────────────────────────────────────
private enum class PixelTool(val emoji: String, val label: String) {
    PENCIL("✏️", "Lápiz"),
    MIRROR("🪞", "Espejo"),    // Herramienta de Simetría Horizontal
    LINE("📏", "Línea"),
    SQUARE("⬛", "Cuadrado"),
    CIRCLE("⚪", "Círculo"),
    SELECT("⬚", "Selección"),
    FILL("🪣", "Relleno"),
    SHADING("🌓", "Sombras"),  //  Herramienta para oscurecer
    ERASER("🧽", "Borrador"),
    EYEDROPPER("💧", "Gotero")
}

private enum class PostSaveAction { EXIT, REPLAY }

// ── Snapshot para deshacer/rehacer ─────────────────────────────────────────────
private data class EditorSnapshot(
    val pixels: List<Color?>,
    val paintOrder: List<PixelArtRepository.StrokeStep>
)

// ── Rectángulo de selección ────────────────────────────────────────────────────
private data class SelRect(val minRow: Int, val maxRow: Int, val minCol: Int, val maxCol: Int)

// ── Lo que se está "moviendo" en este instante ─────────────────────────────────
private data class MoveOverlay(val hiddenIndices: Set<Int>, val floatingPixels: List<Pair<Int, Color>>)

// ── Pantalla principal ─────────────────────────────────────────────────────────
@Composable
fun PixelEditorScreen(
    viewModel: PixelArtViewModel,
    existingArtworkId: Long? = null,
    onBack: () -> Unit,
    onReplay: (drawingId: Long) -> Unit
) {
    val editorState by viewModel.editorState.collectAsState()
    val uiScope = rememberCoroutineScope() //Scope general para resetear scrolls

    LaunchedEffect(existingArtworkId) {
        if (existingArtworkId != null) {
            viewModel.loadDrawing(existingArtworkId)
        } else {
            viewModel.initNewDrawing(canvasSize = 16, themeId = AppColors.currentThemeId)
        }
    }

    var gridSize by remember(existingArtworkId) { mutableIntStateOf(16) }
    var pendingGridSize by remember { mutableStateOf<Int?>(null) }

    val pixels     = remember(existingArtworkId) { mutableStateListOf<Color?>() }
    val paintOrder = remember(existingArtworkId) { mutableStateListOf<PixelArtRepository.StrokeStep>() }

    LaunchedEffect(editorState.drawingId, editorState.canvasSize, editorState.pixels) {
        if (editorState.pixels.isNotEmpty()) {
            gridSize = editorState.canvasSize
            pixels.clear()
            pixels.addAll(editorState.pixels)
            paintOrder.clear()
            paintOrder.addAll(editorState.paintOrder)
        } else {
            pixels.clear()
            paintOrder.clear()
            if (editorState.drawingId == null && !editorState.isSaving) {
                repeat(gridSize * gridSize) { pixels.add(null) }
            }
        }
    }

    val undoStack = remember(gridSize) { mutableStateListOf<EditorSnapshot>() }
    val redoStack = remember(gridSize) { mutableStateListOf<EditorSnapshot>() }

    var selectedColor    by remember { mutableStateOf(Color.Black) }
    var selectedTool     by remember { mutableStateOf(PixelTool.PENCIL) }
    var showGridLines    by remember { mutableStateOf(true) }
    var showColorPicker  by remember { mutableStateOf(false) }
    var showSaveDialog   by remember { mutableStateOf(false) }
    var showExitDialog   by remember { mutableStateOf(false) }
    var postSaveAction   by remember { mutableStateOf(PostSaveAction.EXIT) }

    var zoomLevel    by remember(gridSize) { mutableFloatStateOf(1f) }
    val hScrollState  = remember(gridSize) { ScrollState(0) }
    val vScrollState  = remember(gridSize) { ScrollState(0) }

    var shapeStartIndex by remember(gridSize) { mutableStateOf<Int?>(null) }
    var shapeEndIndex   by remember(gridSize) { mutableStateOf<Int?>(null) }
    var shapeFilled     by remember { mutableStateOf(false) }

    var selectionRect        by remember(gridSize) { mutableStateOf<SelRect?>(null) }
    var selDragStartIndex    by remember(gridSize) { mutableStateOf<Int?>(null) }
    var selDragCurrentIndex  by remember(gridSize) { mutableStateOf<Int?>(null) }
    var moveAnchorIndex      by remember(gridSize) { mutableStateOf<Int?>(null) }
    var moveDelta            by remember(gridSize) { mutableStateOf(0 to 0) }

    // Previene que herramientas de arrastre rápido (Sombreador/Espejo) spameen el mismo pixel
    var lastActedIndex by remember { mutableStateOf<Int?>(null) }

    val screenAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { screenAnim.animateTo(1f, tween(500, easing = EaseOutCubic)) }

    fun handleBack() {
        if (pixels.any { it != null }) showExitDialog = true else onBack()
    }

    BackHandler(enabled = true) { handleBack() }

    fun recordPaint(index: Int, color: Color) {
        paintOrder.add(PixelArtRepository.StrokeStep(pixelIndex = index, color = color))
    }
    fun recordErase(index: Int) {
        paintOrder.add(PixelArtRepository.StrokeStep(pixelIndex = index, color = null))
    }

    fun pushUndo() {
        if (undoStack.size >= 25) undoStack.removeAt(0)
        undoStack.add(EditorSnapshot(pixels.toList(), paintOrder.toList()))
        redoStack.clear()
    }
    fun undo() {
        val last = undoStack.removeLastOrNull() ?: return
        redoStack.add(EditorSnapshot(pixels.toList(), paintOrder.toList()))
        pixels.clear();     pixels.addAll(last.pixels)
        paintOrder.clear(); paintOrder.addAll(last.paintOrder)
    }
    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.add(EditorSnapshot(pixels.toList(), paintOrder.toList()))
        pixels.clear();     pixels.addAll(next.pixels)
        paintOrder.clear(); paintOrder.addAll(next.paintOrder)
    }
    fun clearCanvas() {
        if (pixels.any { it != null }) pushUndo()
        pixels.clear()
        repeat(gridSize * gridSize) { pixels.add(null) }
        paintOrder.clear()
        selectionRect = null
    }

    fun requestGridSizeChange(newSize: Int) {
        if (newSize == gridSize) return
        if (pixels.any { it != null }) pendingGridSize = newSize
        else {
            gridSize = newSize
            pixels.clear()
            repeat(newSize * newSize) { pixels.add(null) }
            paintOrder.clear()
        }
    }

    fun cancelAccidentalFirstTouch() {
        when (selectedTool) {
            PixelTool.PENCIL, PixelTool.ERASER, PixelTool.FILL,
            PixelTool.MIRROR, PixelTool.SHADING -> undo()
            PixelTool.LINE, PixelTool.SQUARE, PixelTool.CIRCLE -> {
                shapeStartIndex = null; shapeEndIndex = null
            }
            PixelTool.SELECT -> {
                selDragStartIndex = null; selDragCurrentIndex = null
                moveAnchorIndex = null; moveDelta = 0 to 0
            }
            PixelTool.EYEDROPPER -> { }
        }
    }

    fun applyToolAt(index: Int, isFirstTouch: Boolean) {
        if (index !in pixels.indices) return

        // Evita aplicar la herramienta mil veces por segundo en el mismo pixel al arrastrar
        if (isFirstTouch) lastActedIndex = null
        if (index == lastActedIndex && !isFirstTouch) return
        lastActedIndex = index

        when (selectedTool) {
            PixelTool.PENCIL -> {
                if (isFirstTouch) pushUndo()
                pixels[index] = selectedColor
                recordPaint(index, selectedColor)
            }
            // Lógica de la herramienta ESPEJO
            PixelTool.MIRROR -> {
                if (isFirstTouch) pushUndo()

                // Pintar pixel normal
                pixels[index] = selectedColor
                recordPaint(index, selectedColor)

                // Calcular y pintar pixel reflejado (Espejo Horizontal)
                val row = index / gridSize
                val col = index % gridSize
                val mirrorCol = (gridSize - 1) - col
                val mirrorIndex = row * gridSize + mirrorCol

                if (mirrorIndex in pixels.indices && mirrorIndex != index) {
                    pixels[mirrorIndex] = selectedColor
                    recordPaint(mirrorIndex, selectedColor)
                }
            }
            // Lógica de la herramienta SOMBREADOR
            PixelTool.SHADING -> {
                if (isFirstTouch) pushUndo()
                val currentColor = pixels.getOrNull(index)
                if (currentColor != null) {
                    val darkened = currentColor.darken(0.85f)
                    pixels[index] = darkened
                    recordPaint(index, darkened)
                }
            }
            PixelTool.ERASER -> {
                if (isFirstTouch) pushUndo()
                pixels[index] = null
                recordErase(index)
            }
            PixelTool.FILL -> {
                if (isFirstTouch) {
                    pushUndo()
                    val targetColor = pixels.getOrNull(index)
                    if (targetColor != selectedColor) {
                        floodFillIndices(pixels, gridSize, index).forEach { idx ->
                            pixels[idx] = selectedColor
                            recordPaint(idx, selectedColor)
                        }
                    }
                }
            }
            PixelTool.EYEDROPPER -> {
                if (isFirstTouch) {
                    pixels[index]?.let { selectedColor = it }
                    selectedTool = PixelTool.PENCIL
                }
            }
            PixelTool.LINE, PixelTool.SQUARE, PixelTool.CIRCLE -> {
                if (isFirstTouch) shapeStartIndex = index
                shapeEndIndex = index
            }
            PixelTool.SELECT -> { }
        }
    }

    fun commitShapeIfNeeded() {
        val start = shapeStartIndex
        val end   = shapeEndIndex
        if (start != null && end != null) {
            val indices = when (selectedTool) {
                PixelTool.LINE   -> bresenhamLine(start, end, gridSize)
                PixelTool.SQUARE -> rectangleIndices(start, end, gridSize, shapeFilled)
                PixelTool.CIRCLE -> ellipseIndices(start, end, gridSize, shapeFilled)
                else -> emptyList()
            }
            if (indices.isNotEmpty()) {
                pushUndo()
                indices.forEach { idx ->
                    if (idx in pixels.indices) {
                        pixels[idx] = selectedColor
                        recordPaint(idx, selectedColor)
                    }
                }
            }
        }
        shapeStartIndex = null; shapeEndIndex   = null
    }

    // ── Selección (No modificado, se mantiene igual) ───────────────────────────
    fun handleSelectDown(index: Int) {
        val rect = selectionRect
        val row = index / gridSize; val col = index % gridSize
        if (rect != null && row in rect.minRow..rect.maxRow && col in rect.minCol..rect.maxCol) {
            moveAnchorIndex = index; moveDelta = 0 to 0
        } else {
            selectionRect = null
            selDragStartIndex = index; selDragCurrentIndex = index
        }
    }

    fun handleSelectMove(index: Int) {
        val anchor = moveAnchorIndex; val rect = selectionRect
        if (anchor != null && rect != null) {
            val anchorRow = anchor / gridSize; val anchorCol = anchor % gridSize
            val curRow = index / gridSize;     val curCol = index % gridSize
            val dRow = (curRow - anchorRow).coerceIn(-rect.minRow, (gridSize - 1) - rect.maxRow)
            val dCol = (curCol - anchorCol).coerceIn(-rect.minCol, (gridSize - 1) - rect.maxCol)
            moveDelta = dRow to dCol
        } else if (selDragStartIndex != null) {
            selDragCurrentIndex = index
        }
    }

    fun commitMove() {
        val rect = selectionRect ?: return
        val (dRow, dCol) = moveDelta
        if (dRow == 0 && dCol == 0) return
        pushUndo()
        val moved = buildList {
            for (row in rect.minRow..rect.maxRow)
                for (col in rect.minCol..rect.maxCol)
                    add(Triple(row, col, pixels.getOrNull(row * gridSize + col)))
        }
        moved.forEach { (row, col, _) ->
            val idx = row * gridSize + col
            pixels[idx] = null
            paintOrder.add(PixelArtRepository.StrokeStep(pixelIndex = idx, color = null))
        }
        moved.forEach { (row, col, color) ->
            val newIdx = (row + dRow) * gridSize + (col + dCol)
            if (newIdx in pixels.indices) {
                pixels[newIdx] = color
                if (color != null) paintOrder.add(PixelArtRepository.StrokeStep(pixelIndex = newIdx, color = color))
            }
        }
        selectionRect = SelRect(
            minRow = rect.minRow + dRow, maxRow = rect.maxRow + dRow,
            minCol = rect.minCol + dCol, maxCol = rect.maxCol + dCol
        )
    }

    fun handleSelectUp() {
        if (moveAnchorIndex != null) {
            commitMove(); moveAnchorIndex = null; moveDelta = 0 to 0
        } else if (selDragStartIndex != null && selDragCurrentIndex != null) {
            val r0 = selDragStartIndex!! / gridSize; val c0 = selDragStartIndex!! % gridSize
            val r1 = selDragCurrentIndex!! / gridSize; val c1 = selDragCurrentIndex!! % gridSize
            selectionRect = SelRect(minOf(r0, r1), maxOf(r0, r1), minOf(c0, c1), maxOf(c0, c1))
            selDragStartIndex = null; selDragCurrentIndex = null
        }
    }

    val previewIndices = if (shapeStartIndex != null && shapeEndIndex != null) {
        when (selectedTool) {
            PixelTool.LINE   -> bresenhamLine(shapeStartIndex!!, shapeEndIndex!!, gridSize)
            PixelTool.SQUARE -> rectangleIndices(shapeStartIndex!!, shapeEndIndex!!, gridSize, shapeFilled)
            PixelTool.CIRCLE -> ellipseIndices(shapeStartIndex!!, shapeEndIndex!!, gridSize, shapeFilled)
            else -> emptyList()
        }
    } else emptyList()

    val displaySelectionRect: SelRect? = when {
        selDragStartIndex != null && selDragCurrentIndex != null -> {
            val r0 = selDragStartIndex!! / gridSize; val c0 = selDragStartIndex!! % gridSize
            val r1 = selDragCurrentIndex!! / gridSize; val c1 = selDragCurrentIndex!! % gridSize
            SelRect(minOf(r0, r1), maxOf(r0, r1), minOf(c0, c1), maxOf(c0, c1))
        }
        moveAnchorIndex != null && selectionRect != null -> {
            val rect = selectionRect!!
            val (dRow, dCol) = moveDelta
            SelRect(rect.minRow + dRow, rect.maxRow + dRow, rect.minCol + dCol, rect.maxCol + dCol)
        }
        else -> selectionRect
    }

    val moveOverlay: MoveOverlay? = if (moveAnchorIndex != null && selectionRect != null) {
        val rect = selectionRect!!
        val (dRow, dCol) = moveDelta
        val hidden   = mutableSetOf<Int>()
        val floating = mutableListOf<Pair<Int, Color>>()
        for (row in rect.minRow..rect.maxRow) {
            for (col in rect.minCol..rect.maxCol) {
                val origIdx = row * gridSize + col
                hidden.add(origIdx)
                pixels.getOrNull(origIdx)?.let { color ->
                    val newIdx = (row + dRow) * gridSize + (col + dCol)
                    if (newIdx in pixels.indices) floating.add(newIdx to color)
                }
            }
        }
        MoveOverlay(hidden, floating)
    } else null

    // ── Layout principal ────────────────────────────────────────────────────────
    Box(modifier = Modifier.fillMaxSize().background(AppColors.Vacio)) {
        Column(modifier = Modifier.fillMaxSize().alpha(screenAnim.value)) {
            PixelEditorHeader(
                onBack        = { handleBack() },
                gridSize      = gridSize,
                isSaving      = editorState.isSaving,
                canReplay     = paintOrder.isNotEmpty(),
                onSaveClick   = { postSaveAction = PostSaveAction.EXIT;   showSaveDialog = true },
                onReplayClick = { postSaveAction = PostSaveAction.REPLAY; showSaveDialog = true }
            )

            // Contenedor del Lienzo con sombra y estilo de marco
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(AppColors.Maldicion.copy(alpha = 0.6f), AppColors.Dominio.copy(alpha = 0.4f))),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    val canvasSize = this.maxWidth * zoomLevel

                    Box(
                        modifier = Modifier.fillMaxSize()
                            .horizontalScroll(hScrollState)
                            .verticalScroll(vScrollState)
                    ) {
                        PixelCanvas(
                            pixels         = pixels,
                            gridSize       = gridSize,
                            showGridLines  = showGridLines,
                            hScrollState   = hScrollState,
                            vScrollState   = vScrollState,
                            previewIndices = previewIndices,
                            previewColor   = selectedColor,
                            selectionRect  = displaySelectionRect,
                            moveOverlay    = moveOverlay,
                            onPointerDown  = { idx ->
                                if (selectedTool == PixelTool.SELECT) handleSelectDown(idx)
                                else applyToolAt(idx, isFirstTouch = true)
                            },
                            onPointerMove  = { idx ->
                                when {
                                    selectedTool == PixelTool.SELECT -> handleSelectMove(idx)
                                    selectedTool == PixelTool.PENCIL ||
                                            selectedTool == PixelTool.MIRROR ||
                                            selectedTool == PixelTool.SHADING ||
                                            selectedTool == PixelTool.ERASER ||
                                            selectedTool == PixelTool.LINE   ||
                                            selectedTool == PixelTool.SQUARE ||
                                            selectedTool == PixelTool.CIRCLE -> applyToolAt(idx, isFirstTouch = false)
                                    else -> Unit
                                }
                            },
                            onPointerUp   = {
                                if (selectedTool == PixelTool.SELECT) handleSelectUp()
                                else commitShapeIfNeeded()
                            },
                            onPanDetected = { cancelAccidentalFirstTouch() },
                            modifier      = Modifier.size(canvasSize)
                        )
                    }
                }
                
                // Indicador de Zoom flotante
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Sombra.copy(alpha = 0.8f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("${(zoomLevel * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                }
            }

            // ── PANEL DE CONTROL INFERIOR ──────────────────────────────────────────
            SkinAwareSurface(
                modifier = Modifier.fillMaxWidth(),
                role = SkinRole.FEATURED,
                cornerRadius = 28.dp,
                contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
                defaultLook = { mod, inner ->
                    Surface(
                        modifier = mod,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = AppColors.Sombra,
                        tonalElevation = 8.dp,
                        shadowElevation = 12.dp
                    ) {
                        Box(modifier = Modifier.padding(top = 20.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)) {
                            inner()
                        }
                    }
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Herramientas y Paleta Principal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Selector de color activo
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(selectedColor)
                                .border(2.dp, AppColors.Reversa.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .clickable { showColorPicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == Color.Transparent) {
                                Text("?", color = AppColors.Reversa)
                            }
                        }

                        // LazyRow de Herramientas (Más prominente)
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(PixelTool.entries) { tool ->
                                ToolButton(
                                    emoji      = tool.emoji,
                                    label      = tool.label,
                                    isSelected = tool == selectedTool,
                                    onClick    = {
                                        selectedTool    = tool
                                        shapeStartIndex = null; shapeEndIndex = null
                                        selDragStartIndex = null; selDragCurrentIndex = null
                                        moveAnchorIndex   = null; moveDelta = 0 to 0
                                        selectionRect     = null
                                    }
                                )
                            }
                        }
                    }

                    // 2. Paleta de colores rápida
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(basePalette) { color ->
                            ColorSwatchButton(
                                color = color,
                                isSelected = color == selectedColor,
                                onClick = { selectedColor = color }
                            )
                        }
                        item { CustomColorButton(onClick = { showColorPicker = true }) }
                    }

                    // 3. Controles Secundarios (Zoom, Grid, Undo/Redo)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Undo / Redo
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconActionButton("↩️", enabled = undoStack.isNotEmpty(), onClick = { undo() })
                            IconActionButton("↪️", enabled = redoStack.isNotEmpty(), onClick = { redo() })
                        }

                        // Zoom y Cuadrícula
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconActionButton("➖", enabled = zoomLevel > MIN_ZOOM) { zoomLevel = (zoomLevel - 0.5f).coerceAtLeast(MIN_ZOOM) }
                            IconActionButton("➕", enabled = zoomLevel < MAX_ZOOM) { zoomLevel = (zoomLevel + 0.5f).coerceAtMost(MAX_ZOOM) }
                            Spacer(Modifier.width(4.dp))
                            IconActionButton(if (showGridLines) "▦" else "▢", onClick = { showGridLines = !showGridLines })
                        }

                        // Tamaño y Basura
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppColors.Dominio)
                                    .clickable { 
                                        val nextIdx = (gridSizes.indexOf(gridSize) + 1) % gridSizes.size
                                        requestGridSizeChange(gridSizes[nextIdx])
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text("${gridSize}x${gridSize}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AppColors.ReversaSuave)
                            }
                            IconActionButton("🗑️", onClick = { clearCanvas() })
                        }
                    }

                    // Chips Condicionales (Modo de figura / Selección)
                    if ((selectedTool == PixelTool.SQUARE || selectedTool == PixelTool.CIRCLE) || (selectedTool == PixelTool.SELECT && selectionRect != null)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().animateContentSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (selectedTool == PixelTool.SQUARE || selectedTool == PixelTool.CIRCLE) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Estilo:", fontSize = 11.sp, color = skinMuted(), fontWeight = FontWeight.Medium)
                                    ShapeModeChip("Borde",   selected = !shapeFilled, onClick = { shapeFilled = false })
                                    ShapeModeChip("Relleno", selected = shapeFilled,  onClick = { shapeFilled = true })
                                }
                            }
                            if (selectedTool == PixelTool.SELECT && selectionRect != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Modo mover activo", fontSize = 11.sp, color = skinAccent(), fontWeight = FontWeight.Bold)
                                    IconActionButton(emoji = "✕", onClick = { selectionRect = null })
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(initialColor = selectedColor, onColorSelected = { selectedColor = it }, onDismiss = { showColorPicker = false })
    }

    pendingGridSize?.let { target ->
        ResizeConfirmDialog(
            targetSize = target,
            onConfirm  = {
                gridSize = target

                // Fix de UX, el zoom y scroll se reinician para evitar el efecto fantasma y perderse en el lienzo
                zoomLevel = 1f
                uiScope.launch {
                    hScrollState.scrollTo(0)
                    vScrollState.scrollTo(0)
                }

                pixels.clear()
                repeat(target * target) { pixels.add(null) }
                paintOrder.clear()
                undoStack.clear()
                redoStack.clear()
                selectionRect = null
                pendingGridSize = null
            },
            onDismiss  = { pendingGridSize = null }
        )
    }

    if (showSaveDialog) {
        SaveArtworkDialog(
            initialName = editorState.title.takeIf { it != "Mi pixel art" } ?: "",
            onConfirm   = { name ->
                viewModel.updateTitle(name)
                showSaveDialog = false
                viewModel.saveCurrentDrawing(
                    canvasSize         = gridSize,
                    pixelsSnapshot     = pixels.toList(),
                    paintOrderSnapshot = paintOrder.toList(),
                    onComplete = { savedId ->
                        when (postSaveAction) {
                            PostSaveAction.EXIT   -> onBack()
                            PostSaveAction.REPLAY -> onReplay(savedId)
                        }
                    }
                )
            },
            onDismiss = { showSaveDialog = false }
        )
    }

    if (showExitDialog) {
        ExitConfirmDialog(onConfirm = onBack, onDismiss = { showExitDialog = false })
    }
}

// ── Helpers Nativos y Extensiones ───────────────────────────────────────────────

// Función de extensión para oscurecer el color en el Sombreador
private fun Color.darken(factor: Float): Color {
    return Color(
        red = (this.red * factor).coerceIn(0f, 1f),
        green = (this.green * factor).coerceIn(0f, 1f),
        blue = (this.blue * factor).coerceIn(0f, 1f),
        alpha = this.alpha
    )
}

// ── Diálogo para nombrar y guardar ───────────────────────────────────────────────
@Composable
private fun SaveArtworkDialog(
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(AppColors.Sombra)
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("💾 Guardar creación", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                    OutlinedTextField(
                        value         = name,
                        onValueChange = { name = it },
                        placeholder   = { Text("Mi creación") },
                        singleLine    = true,
                        modifier      = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = soundClick { onDismiss() }) { Text("Cancelar", color = AppColors.Eco) }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = soundClick { onConfirm(name.ifBlank { "Mi creación" }) },
                            colors  = ButtonDefaults.buttonColors(containerColor = AppColors.Maldicion)
                        ) { Text("Guardar", color = Color.White) }
                    }
                }
            }
        }
    }
}

// ── Diálogo de confirmación de cambio de tamaño ──────────────────────────────────
@Composable
private fun ResizeConfirmDialog(targetSize: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.Sombra)
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("⚠️ Cambiar tamaño de cuadrícula", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                Text(
                    text       = "Cambiar a ${targetSize}×${targetSize} borrará tu dibujo actual. ¿Quieres continuar?",
                    fontSize   = 13.sp, color = AppColors.Eco, lineHeight = 18.sp
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = soundClick { onDismiss() }) { Text("Cancelar", color = AppColors.Eco) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = soundClick { onConfirm() },
                        colors  = ButtonDefaults.buttonColors(containerColor = AppColors.Sukuna)
                    ) { Text("Cambiar y borrar", color = Color.White) }
                }
            }
        }
    }
}

// ── Diálogo de confirmación de salida ───────────────────────────────────────
@Composable
private fun ExitConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.Sombra)
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("⚠️ ¿Salir sin guardar?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                Text(
                    text       = "Si sales ahora, perderás los cambios que no hayas guardado. ¿Quieres continuar?",
                    fontSize   = 13.sp, color = AppColors.Eco, lineHeight = 18.sp
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = soundClick { onDismiss() }) { Text("Cancelar", color = AppColors.Eco) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = soundClick { onConfirm() },
                        colors  = ButtonDefaults.buttonColors(containerColor = AppColors.Sukuna)
                    ) { Text("Salir y borrar", color = Color.White) }
                }
            }
        }
    }
}

// ── Header (atrás · título · ver trazo · guardar) ────────────────────────────────
@Composable
private fun PixelEditorHeader(
    onBack: () -> Unit,
    gridSize: Int,
    isSaving: Boolean,
    canReplay: Boolean,
    onSaveClick: () -> Unit,
    onReplayClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botón Atrás Refinado
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.Sombra)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text("←", fontSize = 18.sp, color = AppColors.ReversaSuave, fontWeight = FontWeight.Bold)
        }

        // Título Centralizado con mejor estilo
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Editor de Píxeles", 
                fontSize = 17.sp, 
                fontWeight = FontWeight.Black, 
                color = AppColors.Reversa,
                letterSpacing = (-0.5).sp
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(AppColors.Tecnica))
                Text("${gridSize}×${gridSize} px", fontSize = 11.sp, color = AppColors.Eco, fontWeight = FontWeight.Medium)
            }
        }

        // Acciones: Reproducir y Guardar
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // Replay
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (canReplay) 1f else 0.4f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Dominio)
                    .then(if (canReplay) Modifier.clickable { onReplayClick() } else Modifier),
                contentAlignment = Alignment.Center
            ) { Text("▶️", fontSize = 16.sp) }

            // Save
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .alpha(if (isSaving) 0.6f else 1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Maldicion)
                    .then(if (!isSaving) Modifier.clickable { onSaveClick() } else Modifier),
                contentAlignment = Alignment.Center
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("💾", fontSize = 18.sp, color = Color.White)
                }
            }
        }
    }
}

// ── Canvas del lienzo + gestos de pintar / figura / selección / pan con 2 dedos ─
@Composable
private fun PixelCanvas(
    pixels: List<Color?>,
    gridSize: Int,
    showGridLines: Boolean,
    hScrollState: ScrollState,
    vScrollState: ScrollState,
    previewIndices: List<Int>,
    previewColor: Color,
    selectionRect: SelRect?,
    moveOverlay: MoveOverlay?,
    onPointerDown: (Int) -> Unit,
    onPointerMove: (Int) -> Unit,
    onPointerUp: () -> Unit,
    onPanDetected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    Canvas(
        modifier = modifier
            .pointerInput(gridSize) {
                awaitEachGesture {
                    val canvasPx = size.width.toFloat()
                    var enteredPanMode = false
                    var lastCentroid: Offset? = null

                    val down = awaitFirstDown()
                    offsetToIndex(down.position, canvasPx, gridSize)?.let(onPointerDown)

                    while (true) {
                        val event   = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        if (pressed.size >= 2) {
                            if (!enteredPanMode) onPanDetected()
                            enteredPanMode = true
                            val centroid = pressed.fold(Offset.Zero) { acc, c -> acc + c.position } / pressed.size.toFloat()
                            lastCentroid?.let { prev ->
                                val delta = centroid - prev
                                coroutineScope.launch {
                                    hScrollState.scrollBy(-delta.x)
                                    vScrollState.scrollBy(-delta.y)
                                }
                            }
                            lastCentroid = centroid
                            pressed.forEach { it.consume() }
                        } else {
                            lastCentroid = null
                            if (!enteredPanMode) {
                                val c = pressed.first()
                                offsetToIndex(c.position, canvasPx, gridSize)?.let(onPointerMove)
                                c.consume()
                            }
                        }
                    }
                    onPointerUp()
                }
            }
    ) {
        val cell          = size.width / gridSize
        val hiddenIndices = moveOverlay?.hiddenIndices ?: emptySet()

        // Píxeles del lienzo
        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val idx     = row * gridSize + col
                val checker = if ((row + col) % 2 == 0) CheckerLight else CheckerDark
                val color   = if (idx in hiddenIndices) null else pixels.getOrNull(idx)
                drawRect(color ?: checker, Offset(col * cell, row * cell), Size(cell, cell))
            }
        }

        // Vista previa de figura (línea/cuadrado/círculo) mientras se arrastra
        previewIndices.forEach { idx ->
            val row = idx / gridSize; val col = idx % gridSize
            drawRect(previewColor.copy(alpha = 0.55f), Offset(col * cell, row * cell), Size(cell, cell))
        }

        // Bloque flotante de la selección mientras se mueve
        moveOverlay?.floatingPixels?.forEach { (idx, color) ->
            val row = idx / gridSize; val col = idx % gridSize
            drawRect(color.copy(alpha = 0.92f), Offset(col * cell, row * cell), Size(cell, cell))
        }

        // Líneas de cuadrícula
        if (showGridLines) {
            for (i in 0..gridSize) {
                val pos = i * cell
                drawLine(GridLineColor, Offset(pos, 0f), Offset(pos, size.height), 1f)
                drawLine(GridLineColor, Offset(0f, pos), Offset(size.width, pos), 1f)
            }
        }

        // Borde punteado de la selección activa
        selectionRect?.let { rect ->
            drawRect(
                color   = SelectionBorderColor,
                topLeft = Offset(rect.minCol * cell, rect.minRow * cell),
                size    = Size((rect.maxCol - rect.minCol + 1) * cell, (rect.maxRow - rect.minRow + 1) * cell),
                style   = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
            )
        }
    }
}

// ── Helpers de mapeo, relleno y figuras ──────────────────────────────────────────
private fun offsetToIndex(offset: Offset, canvasPx: Float, gridSize: Int): Int? {
    if (canvasPx <= 0f) return null
    val cell = canvasPx / gridSize
    val col  = (offset.x / cell).toInt().coerceIn(0, gridSize - 1)
    val row  = (offset.y / cell).toInt().coerceIn(0, gridSize - 1)
    return row * gridSize + col
}

private fun floodFillIndices(list: List<Color?>, gridSize: Int, startIndex: Int): List<Int> {
    if (startIndex !in list.indices) return emptyList()
    val target  = list[startIndex]
    val visited = BooleanArray(list.size)
    val order   = mutableListOf<Int>()
    val queue   = ArrayDeque<Int>()
    queue.add(startIndex); visited[startIndex] = true

    while (queue.isNotEmpty()) {
        val idx = queue.removeFirst()
        order.add(idx)
        val row = idx / gridSize; val col = idx % gridSize
        if (col > 0)            tryEnqueueMatch(list, queue, visited, idx - 1,       target)
        if (col < gridSize - 1) tryEnqueueMatch(list, queue, visited, idx + 1,       target)
        if (row > 0)            tryEnqueueMatch(list, queue, visited, idx - gridSize, target)
        if (row < gridSize - 1) tryEnqueueMatch(list, queue, visited, idx + gridSize, target)
    }
    return order
}

private fun tryEnqueueMatch(
    list: List<Color?>, queue: ArrayDeque<Int>, visited: BooleanArray, idx: Int, target: Color?
) {
    if (!visited[idx] && list[idx] == target) { visited[idx] = true; queue.add(idx) }
}

private fun bresenhamLine(startIdx: Int, endIdx: Int, gridSize: Int): List<Int> {
    var x0 = startIdx % gridSize; var y0 = startIdx / gridSize
    val x1 = endIdx % gridSize;   val y1 = endIdx / gridSize
    val points = mutableListOf<Int>()
    val dx = abs(x1 - x0); val dy = abs(y1 - y0)
    val sx = if (x1 >= x0) 1 else -1; val sy = if (y1 >= y0) 1 else -1
    var err = dx - dy
    while (true) {
        points.add(y0 * gridSize + x0)
        if (x0 == x1 && y0 == y1) break
        val e2 = 2 * err
        if (e2 > -dy) { err -= dy; x0 += sx }
        if (e2 < dx)  { err += dx; y0 += sy }
    }
    return points
}

private fun rectangleIndices(startIdx: Int, endIdx: Int, gridSize: Int, filled: Boolean): List<Int> {
    val r0 = startIdx / gridSize; val c0 = startIdx % gridSize
    val r1 = endIdx / gridSize;   val c1 = endIdx % gridSize
    val minR = minOf(r0, r1); val maxR = maxOf(r0, r1)
    val minC = minOf(c0, c1); val maxC = maxOf(c0, c1)
    if (filled) {
        val result = mutableListOf<Int>()
        for (row in minR..maxR) for (col in minC..maxC) result.add(row * gridSize + col)
        return result
    }
    val ordered = LinkedHashSet<Int>()
    for (c in minC..maxC)     ordered.add(minR * gridSize + c)
    for (r in minR..maxR)     ordered.add(r * gridSize + maxC)
    for (c in maxC downTo minC) ordered.add(maxR * gridSize + c)
    for (r in maxR downTo minR) ordered.add(r * gridSize + minC)
    return ordered.toList()
}

private fun ellipseIndices(startIdx: Int, endIdx: Int, gridSize: Int, filled: Boolean): List<Int> {
    val r0 = startIdx / gridSize; val c0 = startIdx % gridSize
    val r1 = endIdx / gridSize;   val c1 = endIdx % gridSize
    val minR = minOf(r0, r1); val maxR = maxOf(r0, r1)
    val minC = minOf(c0, c1); val maxC = maxOf(c0, c1)
    val cx = (minC + maxC) / 2f; val cy = (minR + maxR) / 2f
    val rx = ((maxC - minC) / 2f).coerceAtLeast(0.5f)
    val ry = ((maxR - minR) / 2f).coerceAtLeast(0.5f)
    if (filled) {
        val result = mutableListOf<Int>()
        for (row in minR..maxR) for (col in minC..maxC) {
            val nx = (col - cx) / rx; val ny = (row - cy) / ry
            if (nx * nx + ny * ny <= 1f) result.add(row * gridSize + col)
        }
        return result
    }
    val ordered = LinkedHashSet<Int>()
    val steps = (8 * maxOf(rx, ry)).toInt().coerceAtLeast(24)
    for (i in 0 until steps) {
        val angle = 2.0 * PI * i / steps
        val col = (cx + rx * cos(angle)).roundToInt().coerceIn(minC, maxC)
        val row = (cy + ry * sin(angle)).roundToInt().coerceIn(minR, maxR)
        ordered.add(row * gridSize + col)
    }
    return ordered.toList()
}

// ── Componentes de UI ─────────────────────────────────────────────────────────────

@Composable
private fun ToolButton(emoji: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor     by animateColorAsState(if (isSelected) AppColors.Maldicion.copy(alpha = 0.25f) else Color.Transparent, label = "toolBg")
    val borderColor by animateColorAsState(if (isSelected) skinAccent(AppColors.Maldicion) else skinMuted().copy(alpha = 0.15f), label = "toolBorder")
    val contentColor by animateColorAsState(if (isSelected) skinText() else skinMuted(), label = "toolContent")
    
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickWithSound(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(emoji, fontSize = 22.sp)
        Text(
            text = label, 
            fontSize = 9.sp, 
            color = contentColor, 
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}


@Composable
private fun ShapeModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AppColors.Maldicion else skinTrack(AppColors.Sombra))
            .clickWithSound(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 12.sp, color = if (selected) Color.White else skinMuted())
    }
}

@Composable
private fun IconActionButton(emoji: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.Dominio.copy(alpha = 0.5f))
            .border(1.dp, AppColors.Eco.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .then(
                if (enabled) Modifier.clickWithSound(onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) { Text(emoji, fontSize = 18.sp) }
}

@Composable
private fun ColorSwatchButton(color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) AppColors.Tecnica else AppColors.Eco.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickWithSound(onClick = onClick)
    )
}

@Composable
private fun CustomColorButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.sweepGradient(listOf(Color(0xFFE53935), Color(0xFFFFEB3B), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFE53935))))
            .border(1.dp, AppColors.Eco.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .clickWithSound(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
}

@Composable
private fun ColorPickerDialog(initialColor: Color, onColorSelected: (Color) -> Unit, onDismiss: () -> Unit) {
    val initialHsv = remember {
        val out = FloatArray(3)
        AndroidColor.colorToHSV(initialColor.toArgb(), out)
        out
    }
    var hue        by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2]) }
    val currentColor = remember(hue, saturation, brightness) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    }
    Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(AppColors.Sombra).padding(22.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("🎨 Color personalizado", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                Box(modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(12.dp)).background(currentColor).border(1.dp, AppColors.Reversa.copy(alpha = 0.2f), RoundedCornerShape(12.dp)))
                ColorSliderRow("Tono",       hue,        0f..360f, { hue = it })
                ColorSliderRow("Saturación", saturation, 0f..1f,   { saturation = it })
                ColorSliderRow("Brillo",     brightness, 0f..1f,   { brightness = it })
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = soundClick { onDismiss() }) { Text("Cancelar", color = AppColors.Eco) }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = soundClick { onColorSelected(currentColor); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Maldicion)) {
                        Text("Usar color", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onValue: (Float) -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = AppColors.Eco)
        Slider(
            value = value, onValueChange = onValue, valueRange = range,
            colors = SliderDefaults.colors(thumbColor = AppColors.Tecnica, activeTrackColor = AppColors.Maldicion, inactiveTrackColor = AppColors.Dominio)
        )
    }
}