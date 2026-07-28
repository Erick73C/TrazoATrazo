package com.example.trazoatrazo.drawings.special

import android.graphics.Bitmap
import android.graphics.Paint
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.trazoatrazo.ui.components.BackMenuButton
import com.example.trazoatrazo.ui.components.DrawingButtons
import com.example.trazoatrazo.utils.ImageUtils
import com.example.trazoatrazo.utils.adaptiveColorFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

// ── Colores Festivos ────────────────────────────────────────────────
private val CakeBase = Color(0xFFF8BBD0)        // Rosa suave
private val FrostingColor = Color(0xFFFCE4EC)    // Rosa crema
private val CandleColor = Color(0xFFBA68C8)     // Púrpura suave
private val FlameColor = Color(0xFFFFD54F)      // Amarillo fuego
private val BgColor = Color(0xFFFFF8E1)         // Ámbar muy claro

private val BalloonColors = listOf(
    Color(0xFFFF8A80), Color(0xFFFFD54F), Color(0xFF81C784),
    Color(0xFF64B5F6), Color(0xFFBA68C8), Color(0xFFFFB74D)
)

data class Balloon(
    val id: Int,
    var x: Float,
    var y: Float,
    val color: Color,
    val speed: Float,
    val size: Float,
    var isPopped: Boolean = false,
    val driftOffset: Float = Random.nextFloat() * 10f
)

@Composable
fun BirthdayCakeScreen(onBack: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    var repetir by remember { mutableIntStateOf(0) }

    val baseAnim = remember { Animatable(0f) }
    val frostingAnim = remember { Animatable(0f) }
    val candlesAnim = remember { Animatable(0f) }
    val flameAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "flame")
    val flamePulse by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(400), RepeatMode.Reverse),
        label = "pulse"
    )

    // ── Sistema de Globos ──
    var balloons by remember { mutableStateOf(listOf<Balloon>()) }
    val time = rememberInfiniteTransition(label = "time").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)),
        label = "loop"
    )

    LaunchedEffect(repetir) {
        etapa = 0
        baseAnim.snapTo(0f); frostingAnim.snapTo(0f); candlesAnim.snapTo(0f); flameAnim.snapTo(0f)
        
        // Reiniciar globos
        val newBalloons = mutableListOf<Balloon>()
        repeat(12) { i ->
            newBalloons.add(
                Balloon(
                    id = i,
                    x = Random.nextFloat(),
                    y = 1.2f + Random.nextFloat() * 0.5f, // Aparecen abajo
                    color = BalloonColors.random(),
                    speed = 0.002f + Random.nextFloat() * 0.003f,
                    size = 30f + Random.nextFloat() * 15f
                )
            )
        }
        balloons = newBalloons

        delay(300)

        // 1. Base del pastel
        etapa = 1
        baseAnim.animateTo(1f, tween(800, easing = EaseOutBack))

        // 2. Cobertura/Frosting
        etapa = 2
        frostingAnim.animateTo(1f, tween(600, easing = EaseOutCubic))

        // 3. Velas
        etapa = 3
        candlesAnim.animateTo(1f, tween(500, easing = EaseOutBack))

        // 4. Llama
        etapa = 4
        flameAnim.animateTo(1f, tween(400, easing = EaseInExpo))
        etapa = 5
    }

    // Actualizar posiciones de globos
    SideEffect {
        balloons.forEach { b ->
            if (!b.isPopped) {
                if (b.y > 0.05f) { // Se detienen cerca del tope
                    b.y -= b.speed
                }
            }
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(BgColor)
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                val w = size.width.toFloat()
                val h = size.height.toFloat()
                balloons.forEach { b ->
                    if (!b.isPopped) {
                        val bx = b.x * w + sin(time.value * 2 * Math.PI + b.driftOffset).toFloat() * 20f
                        val by = b.y * h
                        val dist = (offset.x - bx) * (offset.x - bx) + (offset.y - by) * (offset.y - by)
                        if (dist < (b.size * 2) * (b.size * 2)) {
                            b.isPopped = true
                        }
                    }
                }
            }
        }
    ) {
        BirthdayCakeDrawing(
            modifier = Modifier.fillMaxSize(),
            baseProgress = baseAnim.value,
            frostingProgress = frostingAnim.value,
            candlesProgress = candlesAnim.value,
            flameProgress = flameAnim.value,
            flamePulse = flamePulse,
            balloons = balloons,
            time = time.value,
            etapa = etapa
        )

        val context = LocalContext.current
        val message = "🎂 ¡Feliz Cumpleaños! 🎂"
        val subMessage = "Un pastel lleno de deseos"

        DrawingButtons(
            visible = etapa >= 5,
            message = message,
            subMessage = subMessage,
            repeatEmoji = "🕯️",
            accentColor = Color(0xFFF06292).adaptiveColorFor(BgColor),
            backgroundColor = BgColor,
            onRepeat = { repetir++ },
            onBack = onBack,
            onSave = { includeText ->
                saveCakeAsImage(
                    context,
                    message,
                    subMessage,
                    BgColor,
                    includeText
                )
            }
        )

        Box(modifier = Modifier.align(Alignment.TopStart)) {
            BackMenuButton(onBack = onBack, tintColor = Color(0xFFF06292).adaptiveColorFor(BgColor))
        }
    }
}

@Composable
fun BirthdayCakeDrawing(
    modifier: Modifier = Modifier,
    baseProgress: Float = 1f,
    frostingProgress: Float = 1f,
    candlesProgress: Float = 1f,
    flameProgress: Float = 1f,
    flamePulse: Float = 1f,
    balloons: List<Balloon> = emptyList(),
    time: Float = 0f,
    etapa: Int = 5
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.55f // Bajado un poco para dar espacio a globos arriba
        val scale = size.width / 400f

        // ── Globos ──
        balloons.forEach { b ->
            if (!b.isPopped) {
                val bx = b.x * size.width + sin(time * 2 * Math.PI + b.driftOffset).toFloat() * 20f
                val by = b.y * size.height
                val bSize = b.size * scale
                
                // Hilo
                drawLine(
                    color = Color.Black.copy(alpha = 0.2f),
                    start = Offset(bx, by + bSize),
                    end = Offset(bx, by + bSize * 2.5f),
                    strokeWidth = 1f * scale
                )
                
                // Cuerpo del globo
                drawOval(
                    color = b.color,
                    topLeft = Offset(bx - bSize * 0.8f, by - bSize),
                    size = Size(bSize * 1.6f, bSize * 2f)
                )
                
                // Brillo del globo
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = bSize * 0.3f,
                    center = Offset(bx - bSize * 0.3f, by - bSize * 0.4f)
                )
            }
        }

        // 1. Base (Capas del pastel)
        if (etapa >= 1) {
            val p = baseProgress
            val cakeW = 200f * scale
            val cakeH = 120f * scale * p
            
            drawRoundRect(
                color = CakeBase,
                topLeft = Offset(cx - cakeW / 2, cy - cakeH / 2 + 20f * scale),
                size = Size(cakeW, cakeH),
                cornerRadius = CornerRadius(10f * scale)
            )
            
            // Plato
            drawOval(
                color = Color.LightGray.copy(alpha = 0.5f),
                topLeft = Offset(cx - 130f * scale, cy + 100f * scale),
                size = Size(260f * scale, 20f * scale)
            )
        }

        // 2. Frosting (Churretes de crema)
        if (etapa >= 2) {
            val p = frostingProgress
            val frostY = cy - 40f * scale
            for (i in 0..5) {
                val x = cx - 90f * scale + (i * 36f * scale)
                drawCircle(
                    color = FrostingColor,
                    radius = 20f * scale * p,
                    center = Offset(x, frostY)
                )
            }
            drawRoundRect(
                color = FrostingColor,
                topLeft = Offset(cx - 100f * scale, frostY - 10f * scale),
                size = Size(200f * scale, 25f * scale * p),
                cornerRadius = CornerRadius(10f * scale)
            )
        }

        // 3. Velas
        val candleH = 45f * scale
        val candleY = cy - 85f * scale
        if (etapa >= 3) {
            val p = candlesProgress
            val candleW = 12f * scale
            val currentH = candleH * p
            
            val drawCandle = { xOff: Float ->
                drawRect(
                    color = CandleColor,
                    topLeft = Offset(cx + xOff - candleW / 2, candleY - currentH),
                    size = Size(candleW, currentH)
                )
            }
            drawCandle(-40f * scale)
            drawCandle(0f)
            drawCandle(40f * scale)
        }

        // 4. Llamas (Corregidas)
        if (etapa >= 4) {
            val p = flameProgress
            val flameSize = 12f * scale * p * flamePulse
            // La llama debe estar justo arriba del tope de la vela
            val finalFlameY = candleY - candleH - 5f * scale 
            
            val drawFlame = { xOff: Float ->
                withTransform({
                    // Posicionamos la llama en la punta de la vela
                    translate(cx + xOff, finalFlameY)
                    scale(p, p, Offset(0f, 0f))
                }) {
                    val path = Path().apply {
                        // Forma de gota apuntando hacia arriba
                        moveTo(0f, 0f) // Punta superior
                        quadraticTo(-flameSize * 0.8f, flameSize * 1.5f, 0f, flameSize * 2.5f) // Base
                        quadraticTo(flameSize * 0.8f, flameSize * 1.5f, 0f, 0f) // Volver a la punta
                        close()
                    }
                    // Dibujamos de abajo hacia arriba para que el (0,0) sea el tope
                    // Pero la lógica de translate sitúa el origen. Invertimos para que la llama suba.
                    withTransform({
                        scale(1f, -1f, Offset.Zero)
                    }) {
                        drawPath(path, FlameColor)
                    }
                }
            }
            drawFlame(-40f * scale)
            drawFlame(0f)
            drawFlame(40f * scale)
        }
    }
}

fun saveCakeAsImage(
    context: android.content.Context,
    message: String,
    subMessage: String,
    bgColor: Color,
    includeText: Boolean
) {
    try {
        val artSize = 1024
        val footerHeight = if (includeText) 180 else 0
        val bitmap = Bitmap.createBitmap(artSize, artSize + footerHeight, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        
        val drawScope = CanvasDrawScope()
        val size = Size(artSize.toFloat(), artSize.toFloat())
        
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(context),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = androidx.compose.ui.graphics.Canvas(canvas),
            size = size
        ) {
            drawRect(color = bgColor, size = size)
            
            val cx = artSize / 2f
            val cy = artSize * 0.55f
            val scale = artSize / 400f
            
            // Capas
            val cakeW = 200f * scale
            val cakeH = 120f * scale
            drawRoundRect(color = CakeBase, topLeft = Offset(cx - cakeW/2, cy - cakeH/2 + 20f*scale), size = Size(cakeW, cakeH), cornerRadius = CornerRadius(10f*scale))
            
            // Frosting
            val frostY = cy - 40f * scale
            for (i in 0..5) {
                val x = cx - 90f * scale + (i * 36f * scale)
                drawCircle(color = FrostingColor, radius = 20f * scale, center = Offset(x, frostY))
            }
            drawRoundRect(color = FrostingColor, topLeft = Offset(cx - 100f * scale, frostY - 10f * scale), size = Size(200f * scale, 25f * scale), cornerRadius = CornerRadius(10f * scale))

            // Velas y Llamas (Corregidas para el guardado)
            val candleW = 12f * scale
            val candleH = 45f * scale
            val candleY = cy - 85f * scale
            val flameSize = 12f * scale
            val finalFlameY = candleY - candleH - 5f * scale
            
            val drawFinalCandle = { xOff: Float ->
                drawRect(color = CandleColor, topLeft = Offset(cx + xOff - candleW/2, candleY - candleH), size = Size(candleW, candleH))
                
                val path = Path().apply {
                    moveTo(cx + xOff, finalFlameY) // Tope llama
                    quadraticTo(cx + xOff - flameSize * 0.8f, finalFlameY + flameSize * 1.5f, cx + xOff, finalFlameY + flameSize * 2.5f) // Base llama
                    quadraticTo(cx + xOff + flameSize * 0.8f, finalFlameY + flameSize * 1.5f, cx + xOff, finalFlameY)
                    close()
                }
                drawPath(path, FlameColor)
            }
            drawFinalCandle(-40f * scale); drawFinalCandle(0f); drawFinalCandle(40f * scale)
        }

        if (includeText) {
            val paint = Paint()
            paint.color = bgColor.toArgb()
            canvas.drawRect(0f, artSize.toFloat(), artSize.toFloat(), (artSize + footerHeight).toFloat(), paint)
            ImageUtils.drawFooterText(canvas, artSize, artSize.toFloat(), bgColor, message, subMessage)
        }

        ImageUtils.saveBitmapToGallery(context, bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

@Preview(showBackground = true)
@Composable
fun BirthdayCakePreview() {
    Box(modifier = Modifier.size(400.dp, 600.dp).background(BgColor)) {
        BirthdayCakeDrawing(modifier = Modifier.fillMaxSize())
    }
}
