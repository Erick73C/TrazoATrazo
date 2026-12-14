package com.example.trazoatrazo.drawings.animals

import android.graphics.Bitmap
import android.graphics.Paint
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.trazoatrazo.ui.components.BackMenuButton
import com.example.trazoatrazo.ui.components.DrawingButtons
import com.example.trazoatrazo.utils.ImageUtils
import com.example.trazoatrazo.utils.adaptiveColorFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── Colores Refinados y Tiernos ──────────────────────────────────────
private val PuppyColor = Color(0xFFA1887F)      // Marrón Caramelo suave
private val PuppyDark = Color(0xFF6D4C41)       // Marrón Chocolate para detalles
private val NoseColor = Color(0xFF3E2723)       // Marrón muy oscuro
private val EarColor = Color(0xFF8D6E63)        // Marrón ligeramente más oscuro
private val TongueColor = Color(0xFFFF8A80)     // Rosa suave
private val BlushColor = Color(0xFFFFCDD2).copy(alpha = 0.6f) // Sonrojo tierno
private val CollarColor = Color(0xFFE57373)     // Rojo suave para el collar
private val TagColor = Color(0xFFFFD54F)        // Dorado para la medallita
private val ChestColor = Color(0xFFF5F5F5)      // Blanco/Crema para el pechito
private val BgColor = Color(0xFFFDF5E6)         // Old Lace (crema cálido)

// ── Cuerpo del Perrito ──────────────────────────────────────────────
private fun DrawScope.drawPuppyBody(cx: Float, cy: Float, scale: Float, progress: Float) {
    if (progress <= 0f) return
    val p = progress
    val bodyY = cy + 40f * scale

    withTransform({
        scale(p, p, Offset(cx, bodyY + 80f * scale))
    }) {
        // Cuerpo principal
        drawOval(
            color = PuppyColor,
            topLeft = Offset(cx - 65f * scale, bodyY),
            size = Size(130f * scale, 150f * scale)
        )

        // Mancha del pechito (blanco)
        if (p > 0.5f) {
            val chestP = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
            drawOval(
                color = ChestColor,
                topLeft = Offset(cx - 30f * scale, bodyY + 10f * scale),
                size = Size(60f * scale, 90f * scale * chestP)
            )
        }
        
        // Patas delanteras con almohadillas
        if (p > 0.8f) {
            val legP = ((p - 0.8f) * 5f).coerceIn(0f, 1f)
            val drawLeg = { xPos: Float ->
                drawCircle(PuppyColor, 22f * scale * legP, Offset(xPos, bodyY + 140f * scale))
                // Almohadilla pequeña
                drawCircle(PuppyDark.copy(alpha = 0.3f), 8f * scale * legP, Offset(xPos, bodyY + 145f * scale))
            }
            drawLeg(cx - 40f * scale)
            drawLeg(cx + 40f * scale)
        }
    }
}

// ── Cabeza y Rostro ──────────────────────────────────────────────────
private fun DrawScope.drawPuppyHead(
    cx: Float,
    cy: Float,
    scale: Float,
    progress: Float,
    earWiggle: Float
) {
    if (progress <= 0f) return
    val p = progress
    val headY = cy - 45f * scale

    withTransform({
        scale(p, p, Offset(cx, headY))
        rotate(earWiggle * 2.5f, Offset(cx, headY))
    }) {
        // Orejas más grandes y peluditas
        val drawEar = { isLeft: Boolean ->
            val sign = if (isLeft) -1f else 1f
            val wiggle = if (isLeft) -earWiggle else earWiggle
            
            withTransform({
                rotate(wiggle * 12f, Offset(cx + (55f * sign) * scale, headY - 15f * scale))
            }) {
                val earPath = Path().apply {
                    moveTo(cx + (35f * sign) * scale, headY - 35f * scale)
                    quadraticTo(
                        cx + (95f * sign) * scale, headY - 10f * scale,
                        cx + (80f * sign) * scale, headY + 85f * scale
                    )
                    quadraticTo(
                        cx + (45f * sign) * scale, headY + 100f * scale,
                        cx + (25f * sign) * scale, headY + 25f * scale
                    )
                    close()
                }
                drawPath(earPath, EarColor)
            }
        }
        drawEar(true)
        drawEar(false)

        // Collar (aparece antes de la cabeza principal para que quede "atrás" en el cuello)
        if (p > 0.9f) {
             drawArc(
                 color = CollarColor,
                 startAngle = 0f,
                 sweepAngle = 180f,
                 useCenter = false,
                 topLeft = Offset(cx - 50f * scale, headY + 55f * scale),
                 size = Size(100f * scale, 30f * scale),
                 style = Stroke(width = 10f * scale, cap = StrokeCap.Round)
             )
             // Medallita
             drawCircle(TagColor, 8f * scale, Offset(cx, headY + 85f * scale))
        }

        // Cabeza redonda
        drawCircle(
            color = PuppyColor,
            radius = 85f * scale,
            center = Offset(cx, headY)
        )

        // Hocico suave
        drawOval(
            color = ChestColor,
            topLeft = Offset(cx - 45f * scale, headY + 15f * scale),
            size = Size(90f * scale, 65f * scale)
        )

        // Ojos más grandes y tiernos
        if (p > 0.7f) {
            val eyeP = ((p - 0.7f) * 3.3f).coerceIn(0f, 1f)
            val drawEye = { xPos: Float ->
                // Ojo principal
                drawCircle(NoseColor, 14f * scale * eyeP, Offset(xPos, headY - 10f * scale))
                // Brillo principal
                drawCircle(Color.White, 5f * scale * eyeP, Offset(xPos - 5f * scale, headY - 14f * scale))
                // Brillo secundario
                drawCircle(Color.White, 2.5f * scale * eyeP, Offset(xPos + 4f * scale, headY - 6f * scale))
            }
            drawEye(cx - 30f * scale)
            drawEye(cx + 30f * scale)
        }

        // Sonrojo (mejillas)
        if (p > 0.8f) {
            val bP = ((p - 0.8f) * 5f).coerceIn(0f, 1f)
            drawCircle(BlushColor, 15f * scale * bP, Offset(cx - 55f * scale, headY + 25f * scale))
            drawCircle(BlushColor, 15f * scale * bP, Offset(cx + 55f * scale, headY + 25f * scale))
        }

        // Nariz
        if (p > 0.85f) {
            val nP = ((p - 0.85f) * 6f).coerceIn(0f, 1f)
            drawOval(
                color = NoseColor,
                topLeft = Offset(cx - 14f * scale, headY + 25f * scale),
                size = Size(28f * scale * nP, 20f * scale * nP)
            )
            
            // Lengua terna
            val tonguePath = Path().apply {
                moveTo(cx - 12f * scale, headY + 60f * scale)
                quadraticTo(cx, headY + 85f * scale, cx + 12f * scale, headY + 60f * scale)
                close()
            }
            drawPath(tonguePath, TongueColor)
        }
    }
}

// ── Cola ─────────────────────────────────────────────────────────────
private fun DrawScope.drawPuppyTail(cx: Float, cy: Float, scale: Float, progress: Float, wag: Float) {
    if (progress <= 0f) return
    val p = progress
    val tailBaseX = cx + 50f * scale
    val tailBaseY = cy + 145f * scale

    val tailPath = Path().apply {
        moveTo(tailBaseX, tailBaseY)
        quadraticTo(
            tailBaseX + 45f * scale + (wag * 25f), tailBaseY - 25f * scale,
            tailBaseX + 35f * scale + (wag * 35f), tailBaseY - 70f * scale
        )
    }
    
    drawPath(
        path = tailPath,
        color = PuppyColor,
        style = Stroke(width = 18f * scale * p, cap = StrokeCap.Round)
    )
}

@Composable
fun PuppyDrawing(
    modifier: Modifier = Modifier,
    bodyProgress: Float = 1f,
    headProgress: Float = 1f,
    tailProgress: Float = 1f,
    earWiggle: Float = 0f,
    tailWag: Float = 0f,
    etapa: Int = 4
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.45f
        val scale = size.width / 400f

        if (etapa >= 1) drawPuppyBody(cx, cy, scale, bodyProgress)
        if (etapa >= 3) drawPuppyTail(cx, cy, scale, tailProgress, if (etapa >= 4) tailWag else 0f)
        if (etapa >= 2) drawPuppyHead(
            cx, cy, scale,
            headProgress,
            if (etapa >= 4) tailWag * 0.35f else earWiggle
        )
    }
}

@Composable
fun PerritoScreen(onBack: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    var repetir by remember { mutableIntStateOf(0) }

    val bodyAnim = remember { Animatable(0f) }
    val headAnim = remember { Animatable(0f) }
    val tailAnim = remember { Animatable(0f) }
    val earWiggleAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "tail")
    val tailWag by infiniteTransition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(350, easing = LinearEasing), RepeatMode.Reverse),
        label = "wag"
    )

    LaunchedEffect(repetir) {
        etapa = 0
        bodyAnim.snapTo(0f); headAnim.snapTo(0f); tailAnim.snapTo(0f)
        delay(300)
        
        // 1. Cuerpo
        etapa = 1
        bodyAnim.animateTo(1f, tween(700, easing = EaseOutBack))
        
        // 2. Cabeza
        etapa = 2
        launch {
            repeat(3) {
                earWiggleAnim.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
                earWiggleAnim.animateTo(-1f, tween(150, easing = FastOutSlowInEasing))
            }
            earWiggleAnim.animateTo(0f, tween(150))
        }
        headAnim.animateTo(1f, tween(800, easing = EaseOutBack))
        
        // 3. Cola
        etapa = 3
        tailAnim.animateTo(1f, tween(600, easing = EaseOutCubic))
        etapa = 4
    }

    Box(modifier = Modifier.fillMaxSize().background(BgColor)) {
        PuppyDrawing(
            modifier = Modifier.fillMaxSize(),
            bodyProgress = bodyAnim.value,
            headProgress = headAnim.value,
            tailProgress = tailAnim.value,
            earWiggle = earWiggleAnim.value,
            tailWag = tailWag,
            etapa = etapa
        )

        val context = LocalContext.current
        val message = "🐶 ¡Hola, amiguito! 🐶"
        val subMessage = "Miraaaaa un perrito muy bonito :)"

        DrawingButtons(
            visible = etapa >= 4,
            message = message,
            subMessage = subMessage,
            repeatEmoji = "🦴",
            accentColor = PuppyDark.adaptiveColorFor(BgColor),
            backgroundColor = BgColor,
            onRepeat = { repetir++ },
            onBack = onBack,
            onSave = { includeText ->
                savePuppyAsImage(
                    context,
                    message,
                    subMessage,
                    BgColor,
                    includeText
                )
            }
        )

        Box(modifier = Modifier.align(Alignment.TopStart)) {
            BackMenuButton(onBack = onBack, tintColor = PuppyDark.adaptiveColorFor(BgColor))
        }
    }
}

fun savePuppyAsImage(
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
            val cy = artSize * 0.45f
            val scale = artSize / 400f
            
            drawPuppyBody(cx, cy, scale, 1f)
            drawPuppyTail(cx, cy, scale, 1f, 0f)
            drawPuppyHead(cx, cy, scale, 1f, 0f)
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
fun PerritoScreenPreview() {
    Box(modifier = Modifier.size(400.dp, 600.dp).background(BgColor)) {
        PuppyDrawing(
            modifier = Modifier.fillMaxSize(),
            bodyProgress = 1f,
            headProgress = 1f,
            tailProgress = 1f,
            tailWag = 0.5f,
            etapa = 4
        )
    }
}
