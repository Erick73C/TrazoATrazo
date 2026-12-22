package com.example.trazoatrazo.drawings.special

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringPaletteColor
import com.example.trazoatrazo.domain.model.ColoringRegion
import com.example.trazoatrazo.domain.model.ColoringRenderMode
import com.example.trazoatrazo.presentation.coloring.ColoringTapFeedback
import com.example.trazoatrazo.presentation.coloring.ColoringViewModel
import com.example.trazoatrazo.ui.components.BackMenuButton
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.utils.saveColoringAsImage
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import com.example.trazoatrazo.domain.model.displayTitle
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.trazoatrazo.audio.soundClick
import androidx.compose.ui.window.Dialog
import com.example.trazoatrazo.ui.skin.SkinAwareSurface
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinAccent
import com.example.trazoatrazo.ui.skin.skinTrack

// ── Paleta interna de la pantalla (independiente del tema de la app) ──────────
private val UncoloredFill   = Color(0xFFF2F2F2)
private val UncoloredBorder = Color(0xFF9E9E9E)
private val GridLineColor   = Color(0xFFD8D8D8)
private val NumberTextColor = Color(0xFF3A3A3A)
private val ScreenBg        = Color(0xFF121212)

private fun clampPan(o: Offset, z: Float, w: Float, h: Float) =
    Offset(o.x.coerceIn(w * (1f - z), 0f), o.y.coerceIn(h * (1f - z), 0f))

private data class ConfettiPiece(
    val x: Float, val delay: Float, val speed: Float, val size: Float, val color: Color
)

private fun DrawScope.drawConfetti(p: Float, pieces: List<ConfettiPiece>) {
    pieces.forEach { c ->
        val t = ((p - c.delay) / (1f - c.delay)).coerceIn(0f, 1f)
        if (t <= 0f) return@forEach
        val x = c.x * size.width + sin(t * 6f + c.x * 10f) * 20f
        val y = -20f + t * c.speed * size.height
        drawCircle(c.color.copy(alpha = 1f - t * 0.8f), c.size, Offset(x, y))
    }
}

// ── Pantalla principal ──────────────────────────────────────────────────────
@Composable
fun ColoringEditorScreen(
    drawingId: String,
    viewModel: ColoringViewModel = viewModel(),
    onBack:    () -> Unit
) {
    val state by viewModel.editorState.collectAsStateWithLifecycle()
    val textMeasurer = rememberTextMeasurer()
    val context = LocalContext.current

    var zoom by remember(drawingId) { mutableFloatStateOf(1f) }
    var pan  by remember(drawingId) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(drawingId) { viewModel.loadDrawing(drawingId) }

    // Tiempo jugado real: solo cuenta mientras la pantalla está visible
    LifecycleResumeEffect(drawingId) {
        viewModel.onScreenResumed()
        onPauseOrDispose { viewModel.onScreenPaused() }
    }

    // ── Revelado al terminar ────────────────────────────────────────────────
    val reveal = remember { Animatable(0f) }
    var showCompletion by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }//Mostrar alerta de reinicio

    LaunchedEffect(state.justCompleted) {
        if (state.justCompleted) {
            zoom = 1f; pan = Offset.Zero
            showCompletion = false
            reveal.snapTo(0f)
            reveal.animateTo(1f, tween(1600, easing = LinearEasing))
            delay(500)
            showCompletion = true
        }
    }

    // 0 = con cuadrícula y números · 1 = obra terminada y limpia
    val revealP = when {
        !state.progress.isCompleted -> 0f
        state.justCompleted         -> reveal.value
        else                        -> 1f
    }

    val confetti = remember {
        val r = Random(5)
        val colors = listOf(
            Color(0xFFFF4569), Color(0xFFFFD500), Color(0xFF4CAF50),
            Color(0xFF29B6F6), Color(0xFFAB47BC)
        )
        List(48) {
            ConfettiPiece(
                r.nextFloat(), r.nextFloat() * 0.5f, 0.6f + r.nextFloat() * 0.6f,
                3f + r.nextFloat() * 5f, colors.random(r)
            )
        }
    }

    val saveImage: () -> Unit = {
        state.drawing?.let {
            saveColoringAsImage(context, it, "🎨 ${it.title}", "⭐".repeat(state.progress.starsEarned))
        }
    }

    BackHandler(enabled = true) { onBack() }

    // ── Feedback de toque (flash correcto/incorrecto sobre una región) ────────
    var flashRegionId by remember { mutableStateOf<Int?>(null) }
    var flashIsCorrect by remember { mutableStateOf(true) }
    val flashAlpha = remember { Animatable(0f) }
    val shakeOffset = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current
    val tick = soundClick(delayMs = 0) { }          // reproduce el sonido configurado en Ajustes
    var lastFeedbackAt by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state.lastTapFeedback) {
        when (val feedback = state.lastTapFeedback) {
            is ColoringTapFeedback.Correct -> {
                val now = System.currentTimeMillis()
                if (now - lastFeedbackAt > 120) {        // evita vibrar sin parar al arrastrar
                    lastFeedbackAt = now
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    tick()
                }
                flashRegionId = feedback.regionId
                flashIsCorrect = true
                flashAlpha.snapTo(1f)
                flashAlpha.animateTo(0f, tween(450, easing = EaseOutCubic))
                viewModel.consumeTapFeedback()
            }
            is ColoringTapFeedback.Incorrect -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                flashRegionId = feedback.regionId
                flashIsCorrect = false
                flashAlpha.snapTo(1f)
                shakeOffset.snapTo(0f)
                repeat(3) {
                    shakeOffset.animateTo(10f, tween(45))
                    shakeOffset.animateTo(-10f, tween(45))
                }
                shakeOffset.animateTo(0f, tween(45))
                flashAlpha.animateTo(0f, tween(500, easing = EaseOutCubic))
                viewModel.consumeTapFeedback()
            }
            null -> Unit
        }
    }

    // ── Pista temporal ──────────────────────────────────────────────────────
    LaunchedEffect(state.hintActive) {
        if (state.hintActive) {
            delay(2000.milliseconds)
            viewModel.clearHint()
        }
    }

    val hintPulse = if (state.hintActive) {
        rememberInfiniteTransition(label = "hint").animateFloat(
            initialValue  = 0.35f,
            targetValue   = 0.85f,
            animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "hintPulse"
        ).value
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        if (state.isLoading || state.drawing == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("🎨", fontSize = 40.sp)
            }
            Box(modifier = Modifier.align(Alignment.TopStart)) {
                BackMenuButton(onBack = onBack, tintColor = Color.White)
            }
        } else {
            val drawing = state.drawing!!

            Column(modifier = Modifier.fillMaxSize()) {

                ColoringHeader(
                    title = drawing.displayTitle(state.progress),
                    onBack          = onBack,
                    showNumbers     = state.showNumbers,
                    fillZone        = state.fillZoneMode,
                    showSave        = state.progress.isCompleted,
                    onToggleNumbers = viewModel::toggleShowNumbers,
                    onToggleFill    = viewModel::toggleFillMode,
                    onSave          = saveImage,
                    onResetClick = {
                        if (state.progress.coloredCount > 0) showResetConfirm = true
                    },
                )

                ProgressIndicator(
                    coloredCount = state.progress.coloredCount,
                    totalCount   = state.totalRegions,
                    percent      = state.progressPercent
                )

                // ── Canvas del dibujo ────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    var lastActedRegionId by remember { mutableStateOf<Int?>(null) }
                    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

                    // Cache de Paths para modo VECTOR
                    val vectorPaths = remember(drawing, canvasSize) {
                        if (drawing.renderMode == ColoringRenderMode.VECTOR && canvasSize != IntSize.Zero) {
                            drawing.regions.associate { region ->
                                val path = Path().apply {
                                    region.outline.forEachIndexed { i, p ->
                                        val x = p.x * canvasSize.width
                                        val y = p.y * canvasSize.height
                                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                                    }
                                    close()
                                }
                                region.id to path
                            }
                        } else emptyMap()
                    }

                    // Cache de medidas de texto para evitar .measure() en el loop de dibujado
                    val textLayoutCache = remember(state.showNumbers, canvasSize, drawing.renderMode) {
                        mutableMapOf<Int, TextLayoutResult>()
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .offsetX(shakeOffset.value)
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(drawing.id) {
                                val slop = viewConfiguration.touchSlop
                                awaitEachGesture {
                                    lastActedRegionId = null
                                    val down     = awaitFirstDown()
                                    val viewSize = size.toSize()
                                    var multi    = false
                                    var painting = false
                                    fun toLocal(p: Offset) = (p - pan) / zoom

                                    while (true) {
                                        val event   = awaitPointerEvent()
                                        val pressed = event.changes.filter { it.pressed }
                                        if (pressed.isEmpty()) break

                                        if (pressed.size >= 2) {
                                            multi = true
                                            val a = pressed[0]; val b = pressed[1]
                                            val prevDist = (a.previousPosition - b.previousPosition).getDistance()
                                            val dist     = (a.position - b.position).getDistance()
                                            val prevC    = (a.previousPosition + b.previousPosition) / 2f
                                            val c        = (a.position + b.position) / 2f
                                            if (prevDist > 0f) {
                                                val newZoom = (zoom * dist / prevDist).coerceIn(1f, 6f)
                                                val ratio   = newZoom / zoom
                                                pan  = clampPan(c - (prevC - pan) * ratio, newZoom, viewSize.width, viewSize.height)
                                                zoom = newZoom
                                            }
                                            pressed.forEach { it.consume() }
                                        } else if (!multi) {
                                            val c = pressed.first()
                                            // Un dedo: se pinta solo al superar el slop (evita pintar al iniciar un zoom)
                                            if (!painting && drawing.renderMode == ColoringRenderMode.PIXEL_GRID &&
                                                (c.position - down.position).getDistance() > slop
                                            ) {
                                                painting = true
                                                hitRegionId(toLocal(down.position), viewSize, drawing)?.let {
                                                    lastActedRegionId = it
                                                    viewModel.onRegionTapped(it)
                                                }
                                            }
                                            if (painting) {
                                                val hit = hitRegionId(toLocal(c.position), viewSize, drawing)
                                                if (hit != null && hit != lastActedRegionId) {
                                                    lastActedRegionId = hit
                                                    viewModel.onRegionTapped(hit, isDrag = true)
                                                }
                                                c.consume()
                                            }
                                        }
                                    }
                                    // Toque simple (sin arrastre ni segundo dedo)
                                    if (!multi && !painting) {
                                        hitRegionId(toLocal(down.position), viewSize, drawing)
                                            ?.let { viewModel.onRegionTapped(it) }
                                    }
                                }
                            }
                            .graphicsLayer {
                                scaleX = zoom; scaleY = zoom
                                translationX = pan.x; translationY = pan.y
                                transformOrigin = TransformOrigin(0f, 0f)
                            }
                    ) {
                        if (canvasSize == IntSize.Zero) return@Canvas

                        when (drawing.renderMode) {
                            ColoringRenderMode.VECTOR -> drawVectorRegions(
                                regions        = drawing.regions,
                                paths          = vectorPaths,
                                paletteColorOf = { drawing.palette.colorFor(it) },
                                coloredIds     = state.progress.coloredRegionIds,
                                showNumbers    = state.showNumbers,
                                hintActive     = state.hintActive,
                                hintPulse      = hintPulse,
                                selectedNumber = state.selectedColorNumber,
                                flashRegionId  = flashRegionId,
                                flashIsCorrect = flashIsCorrect,
                                flashAlpha     = flashAlpha.value,
                                textMeasurer   = textMeasurer,
                                layoutCache    = textLayoutCache,
                                gridAlpha      = 1f - revealP
                            )
                            ColoringRenderMode.PIXEL_GRID -> drawPixelGridRegions(
                                regions        = drawing.regions,
                                gridWidth      = drawing.gridWidth.coerceAtLeast(1),
                                gridHeight     = drawing.gridHeight.coerceAtLeast(1),
                                paletteColorOf = { drawing.palette.colorFor(it) },
                                coloredIds     = state.progress.coloredRegionIds,
                                showNumbers    = state.showNumbers,
                                hintActive     = state.hintActive,
                                hintPulse      = hintPulse,
                                selectedNumber = state.selectedColorNumber,
                                flashRegionId  = flashRegionId,
                                flashIsCorrect = flashIsCorrect,
                                flashAlpha     = flashAlpha.value,
                                textMeasurer   = textMeasurer,
                                layoutCache    = textLayoutCache,
                                gridAlpha      = 1f - revealP
                            )
                        }

                        if (revealP in 0.01f..0.99f) drawConfetti(revealP, confetti)
                    }

                    if (zoom > 1.01f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .clickWithSound(onClick = { zoom = 1f; pan = Offset.Zero })
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) { Text("🔍 ${"%.1f".format(zoom)}x", fontSize = 11.sp, color = Color.White) }
                    }
                }

                val remainingByColor = remember(state.progress.coloredRegionIds, drawing) {
                    drawing.regions
                        .filter { it.id !in state.progress.coloredRegionIds }
                        .groupingBy { it.correctColorNumber }
                        .eachCount()
                }

                // ── Paleta + Pista ────────────────────────────────────────────────
                ColoringPaletteRow(
                    colors          = drawing.palette.colors,
                    selectedNumber  = state.selectedColorNumber,
                    remaining       = remainingByColor,
                    onColorSelected = viewModel::selectColor,
                    onHintClick     = viewModel::triggerHint,
                    hintEnabled     = state.selectedColorNumber != null
                )
            }

            // ── Diálogo de finalización (después del revelado) ───────────────────
            if (state.justCompleted && showCompletion) {
                CompletionDialog(
                    stars           = state.progress.starsEarned,
                    isNewBest       = state.isNewBest,
                    accuracyPercent = state.progress.accuracyPercent,
                    elapsedMillis   = state.progress.elapsedMillis(),
                    onSave          = saveImage,
                    drawingTitle = drawing.title,
                    onRepeat        = {
                        showCompletion = false
                        viewModel.consumeCompletion()
                        viewModel.resetCurrentDrawing()
                    },
                    onExit = {
                        showCompletion = false
                        viewModel.consumeCompletion()
                        onBack()
                    }
                )
            }
            if (showResetConfirm) {
                Dialog(onDismissRequest = { showResetConfirm = false }) {
                    SkinAwareSurface(
                        role = SkinRole.CONTAINER,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(22.dp),
                        defaultLook = { mod, inner ->
                            Box(
                                modifier = mod
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(AppColors.Sombra)
                                    .padding(22.dp)
                            ) { inner() }
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                "🔄 ¿Empezar de nuevo?",
                                fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                color = skinText(AppColors.Reversa)
                            )
                            Text(
                                "Se borrará lo que has coloreado. Tu mejor puntuación se conserva.",
                                fontSize = 13.sp, color = skinMuted(AppColors.Eco), lineHeight = 18.sp
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickWithSound(onClick = { showResetConfirm = false })
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) { Text("Cancelar", color = skinMuted(AppColors.Eco), fontSize = 13.sp) }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AppColors.Sukuna)
                                        .clickWithSound(onClick = {
                                            showResetConfirm = false
                                            viewModel.resetCurrentDrawing()
                                        })
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) { Text("Reiniciar", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Helper: desplazamiento horizontal simple para el shake ────────────────────
private fun Modifier.offsetX(dx: Float): Modifier =
    this.then(Modifier.offset { IntOffset(dx.roundToInt(), 0) })

// ── Point-in-polygon (ray casting), coordenadas normalizadas — modo VECTOR ────
private fun isPointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
    if (polygon.size < 3) return false
    var inside = false
    var j = polygon.size - 1
    for (i in polygon.indices) {
        val pi = polygon[i]
        val pj = polygon[j]
        val intersects = (pi.y > point.y) != (pj.y > point.y) &&
                point.x < (pj.x - pi.x) * (point.y - pi.y) / (pj.y - pi.y) + pi.x
        if (intersects) inside = !inside
        j = i
    }
    return inside
}

// ── Resuelve qué región corresponde a una posición del toque, según el modo ──
private fun hitRegionId(
    position: Offset,
    canvasSize: Size,
    drawing: ColoringDrawing
): Int? {
    return when (drawing.renderMode) {
        ColoringRenderMode.VECTOR -> {
            val nx = position.x / canvasSize.width
            val ny = position.y / canvasSize.height
            drawing.regions.firstOrNull { region ->
                isPointInPolygon(Offset(nx, ny), region.outline)
            }?.id
        }
        ColoringRenderMode.PIXEL_GRID -> {
            val gw   = drawing.gridWidth.coerceAtLeast(1)
            val gh   = drawing.gridHeight.coerceAtLeast(1)
            val cell = minOf(canvasSize.width / gw, canvasSize.height / gh)
            val offX = (canvasSize.width  - cell * gw) / 2f
            val offY = (canvasSize.height - cell * gh) / 2f
            val col  = floor((position.x - offX) / cell).toInt()
            val row  = floor((position.y - offY) / cell).toInt()
            if (col !in 0 until gw || row !in 0 until gh) return null
            drawing.regions.firstOrNull { it.cellRow == row && it.cellCol == col }?.id
        }
    }
}

// ── Dibujado modo VECTOR (polígonos) ───────────────────────────────────────
private fun DrawScope.drawVectorRegions(
    regions:        List<ColoringRegion>,
    paths:          Map<Int, Path>,
    paletteColorOf: (Int) -> Color?,
    coloredIds:     Set<Int>,
    showNumbers:    Boolean,
    hintActive:     Boolean,
    hintPulse:      Float,
    selectedNumber: Int?,
    flashRegionId:  Int?,
    flashIsCorrect: Boolean,
    flashAlpha:     Float,
    textMeasurer:   TextMeasurer,
    layoutCache:    MutableMap<Int, TextLayoutResult>,
    gridAlpha:      Float
) {
    regions.forEach { region ->
        val path = paths[region.id] ?: return@forEach
        val isColored = region.id in coloredIds
        val regionColor = paletteColorOf(region.correctColorNumber) ?: UncoloredFill

        drawPath(path = path, color = if (isColored) regionColor else UncoloredFill)

        if (hintActive && !isColored && region.correctColorNumber == selectedNumber) {
            drawPath(path = path, color = regionColor.copy(alpha = hintPulse))
        }

        if (region.id == flashRegionId && flashAlpha > 0.01f) {
            val flashColor = if (flashIsCorrect) Color(0xFF4CAF50) else Color(0xFFE53935)
            drawPath(path = path, color = flashColor.copy(alpha = flashAlpha * 0.55f))
        }

        // Borde: se desvanece al revelar la obra terminada
        if (gridAlpha > 0.01f) {
            drawPath(
                path = path,
                color = UncoloredBorder.copy(alpha = gridAlpha),
                style = Stroke(width = 1.6f)
            )
        }

        if (showNumbers && !isColored) {
            val labelX = region.labelPosition.x * size.width
            val labelY = region.labelPosition.y * size.height
            drawRegionNumber(textMeasurer, region.correctColorNumber, labelX, labelY, 15.sp, layoutCache)
        }
    }
}

// ── Dibujado modo PIXEL_GRID (celdas uniformes) ────────────────────────────
private fun DrawScope.drawPixelGridRegions(
    regions:        List<ColoringRegion>,
    gridWidth:      Int,
    gridHeight:     Int,
    paletteColorOf: (Int) -> Color?,
    coloredIds:     Set<Int>,
    showNumbers:    Boolean,
    hintActive:     Boolean,
    hintPulse:      Float,
    selectedNumber: Int?,
    flashRegionId:  Int?,
    flashIsCorrect: Boolean,
    flashAlpha:     Float,
    textMeasurer:   TextMeasurer,
    layoutCache:    MutableMap<Int, TextLayoutResult>,
    gridAlpha:      Float
) {
    val cell = minOf(size.width / gridWidth, size.height / gridHeight)
    val offX = (size.width  - cell * gridWidth)  / 2f
    val offY = (size.height - cell * gridHeight) / 2f

    // Al desvanecer la cuadrícula, se agranda un poco la celda para evitar rendijas
    val seam = if (gridAlpha < 1f) 0.7f else 0f

    regions.forEach { region ->
        val isColored   = region.id in coloredIds
        val regionColor = paletteColorOf(region.correctColorNumber) ?: UncoloredFill
        val left = offX + region.cellCol * cell
        val top  = offY + region.cellRow * cell
        val cellOffset = Offset(left, top)
        val cellSize   = Size(cell + seam, cell + seam)

        drawRect(
            color   = if (isColored) regionColor else UncoloredFill,
            topLeft = cellOffset,
            size    = cellSize
        )

        if (hintActive && !isColored && region.correctColorNumber == selectedNumber) {
            drawRect(
                color   = regionColor.copy(alpha = hintPulse),
                topLeft = cellOffset,
                size    = cellSize
            )
        }

        if (region.id == flashRegionId && flashAlpha > 0.01f) {
            val flashColor = if (flashIsCorrect) Color(0xFF4CAF50) else Color(0xFFE53935)
            drawRect(
                color   = flashColor.copy(alpha = flashAlpha * 0.55f),
                topLeft = cellOffset,
                size    = cellSize
            )
        }

        if (showNumbers && !isColored) {
            drawRegionNumber(
                textMeasurer = textMeasurer,
                number       = region.correctColorNumber,
                centerX      = left + cell / 2f,
                centerY      = top + cell / 2f,
                fontSize     = (cell * 0.42f).toSp(),
                layoutCache  = layoutCache
            )
        }
    }

    // Líneas de cuadrícula — encima de todas las celdas, se desvanecen al terminar
    if (gridAlpha > 0.01f) {
        val lineColor = GridLineColor.copy(alpha = gridAlpha)
        for (i in 0..gridWidth) {
            val x = offX + i * cell
            drawLine(lineColor, Offset(x, offY), Offset(x, offY + cell * gridHeight), strokeWidth = 1f)
        }
        for (j in 0..gridHeight) {
            val y = offY + j * cell
            drawLine(lineColor, Offset(offX, y), Offset(offX + cell * gridWidth, y), strokeWidth = 1f)
        }
    }
}

// ── Helper compartido: número guía centrado ────────────────────────────────
private fun DrawScope.drawRegionNumber(
    textMeasurer: TextMeasurer,
    number:       Int,
    centerX:      Float,
    centerY:      Float,
    fontSize:     TextUnit,
    layoutCache:  MutableMap<Int, TextLayoutResult>
) {
    val layout = layoutCache.getOrPut(number) {
        textMeasurer.measure(
            text  = number.toString(),
            style = TextStyle(
                fontSize   = fontSize,
                fontWeight = FontWeight.Bold,
                color      = NumberTextColor
            )
        )
    }
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(
            centerX - layout.size.width  / 2f,
            centerY - layout.size.height / 2f
        )
    )
}

/** Convierte px del Canvas a `sp` para que el número escale con el tamaño de celda. */
private fun Float.toSp(): TextUnit = TextUnit(this, TextUnitType.Sp)

// ── Header ──────────────────────────────────────────────────────────────────
@Composable
private fun ColoringHeader(
    title:           String,
    onBack:          () -> Unit,
    showNumbers:     Boolean,
    fillZone:        Boolean,
    showSave:        Boolean,
    onToggleNumbers: () -> Unit,
    onToggleFill:    () -> Unit,
    onSave:          () -> Unit,
    onResetClick:    () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.Sombra)
                .clickWithSound(onClick = onBack)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) { Text("← Menú", fontSize = 13.sp, color = Color.White) }

        Text(
            text       = title,
            fontSize   = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = Color.White,
            maxLines   = 1,
            modifier   = Modifier.weight(1f).padding(horizontal = 10.dp),
            textAlign  = TextAlign.Center
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showSave) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Maldicion)
                        .clickWithSound(onClick = onSave)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) { Text("💾", fontSize = 14.sp) }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppColors.Sombra)
                    .clickWithSound(onClick = onToggleNumbers)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) { Text(if (showNumbers) "👁️" else "🙈", fontSize = 14.sp) }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (fillZone) AppColors.Maldicion else AppColors.Sombra)
                    .clickWithSound(onClick = onToggleFill)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) { Text(if (fillZone) "🪣" else "✏️", fontSize = 14.sp) }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppColors.Sombra)
                    .clickWithSound(onClick = onResetClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) { Text("🔄", fontSize = 14.sp) }
        }
    }
}

// ── Indicador de progreso ──────────────────────────────────────────────────
@Composable
private fun ProgressIndicator(coloredCount: Int, totalCount: Int, percent: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text     = "🎨 $coloredCount de $totalCount áreas",
                fontSize = 11.sp,
                color    = Color.White.copy(alpha = 0.75f)
            )
            Text(
                text       = "$percent%",
                fontSize   = 11.sp,
                fontWeight = FontWeight.Bold,
                color      = AppColors.Tecnica
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (percent / 100f).coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(AppColors.Maldicion)
            )
        }
    }
}

// ── Paleta con números + botón Pista ───────────────────────────────────────
@Composable
private fun ColoringPaletteRow(
    colors:          List<ColoringPaletteColor>,
    selectedNumber:  Int?,
    remaining:       Map<Int, Int>,
    onColorSelected: (Int) -> Unit,
    onHintClick:     () -> Unit,
    hintEnabled:     Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(colors, key = { it.number }) { paletteColor ->
                PaletteSwatch(
                    paletteColor = paletteColor,
                    isSelected   = paletteColor.number == selectedNumber,
                    remaining    = remaining[paletteColor.number] ?: 0,
                    onClick      = { onColorSelected(paletteColor.number) }
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (hintEnabled) AppColors.Maldicion else AppColors.Sombra)
                .then(
                    if (hintEnabled) Modifier.clickWithSound(onClick = onHintClick) else Modifier
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text("💡", fontSize = 16.sp)
        }
    }
}

@Composable
private fun PaletteSwatch(
    paletteColor: ColoringPaletteColor,
    isSelected:   Boolean,
    remaining:    Int,
    onClick:      () -> Unit
) {
    val scaleAnim by animateFloatAsState(
        targetValue   = if (isSelected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "swatchScale"
    )
    val done = remaining == 0
    val fg   = textColorForSwatch(paletteColor.color)

    Box(
        modifier = Modifier
            .scale(scaleAnim)
            .size(50.dp)
            .alpha(if (done) 0.4f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(paletteColor.color)
            .clickWithSound(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (isSelected) {
                drawRoundRect(Color.White, cornerRadius = CornerRadius(12.dp.toPx()), style = Stroke(width = 3f))
            }
        }
        Text(
            text       = if (done) "✓" else paletteColor.number.toString(),
            fontSize   = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = fg
        )
        if (!done) {
            Text(
                text       = remaining.toString(),
                fontSize   = 8.sp,
                fontWeight = FontWeight.Bold,
                color      = fg.copy(alpha = 0.85f),
                modifier   = Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 2.dp)
            )
        }
    }
}

private fun textColorForSwatch(bg: Color): Color {
    val luminance = bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f
    return if (luminance > 0.55f) Color(0xFF1A1A1A) else Color.White
}

// ── Diálogo de finalización ─────────────────────────────────────────────────
@Composable
private fun CompletionDialog(
    stars:           Int,
    isNewBest:       Boolean,
    accuracyPercent: Int,
    elapsedMillis:   Long,
    onSave:          () -> Unit,
    onRepeat:        () -> Unit,
    onExit:          () -> Unit,
    drawingTitle: String
) {
    val timeText = remember(elapsedMillis) {
        val totalSeconds = elapsedMillis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        "%d:%02d".format(minutes, seconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter   = fadeIn(tween(300)) + scaleIn(tween(350), initialScale = 0.85f),
            exit    = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.9f)
        ) {
            SkinAwareSurface(
                modifier = Modifier.fillMaxWidth(0.85f),
                role = SkinRole.CONTAINER,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(24.dp),
                defaultLook = { mod, inner ->
                    Box(
                        modifier = mod
                            .clip(RoundedCornerShape(24.dp))
                            .background(AppColors.Sombra)
                            .padding(24.dp)
                    ) { inner() }
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("🎉", fontSize = 48.sp)
                    Text(
                        text = "¡Dibujo terminado!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.Reversa
                    )
                    Text(
                        text = "Era: $drawingTitle",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.Tecnica
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) { i ->
                            Text(if (i < stars) "⭐" else "☆", fontSize = 26.sp)
                        }
                    }

                    if (isNewBest) {
                        Text(
                            text = "🏆 ¡Nuevo récord!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.Tecnica
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatChip(emoji = "🎯", label = "$accuracyPercent% precisión")
                        StatChip(emoji = "⏱️", label = timeText)
                    }

                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.Dominio)
                            .clickWithSound(onClick = onSave)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("💾 Guardar imagen", color = AppColors.Reversa, fontSize = 13.sp) }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.Dominio)
                                .clickWithSound(onClick = onExit)
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) { Text("Volver", color = AppColors.Reversa, fontSize = 13.sp) }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.Maldicion)
                                .clickWithSound(onClick = onRepeat)
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            Text(
                                "🔄 Repetir",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(emoji: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(emoji, fontSize = 14.sp)
        Text(label, fontSize = 12.sp, color = skinMuted(AppColors.Eco), fontWeight = FontWeight.Medium)
    }
}