package com.example.trazoatrazo.ui.skin

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.trazoatrazo.ui.theme.AppColors

@Composable
fun SkinnedSurface(
    modifier: Modifier = Modifier,
    role: SkinRole = SkinRole.FEATURED,
    skin: UiSkin = LocalUiSkin.current,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    // Colores del skin DEFAULT: los mismos de la app, para que sin Super Tema
    // las pantallas se vean exactamente igual que antes.
    val defaultBg = when (role) {
        SkinRole.CONTAINER -> AppColors.Sombra
        SkinRole.FEATURED -> AppColors.Sombra
        SkinRole.ACTION -> AppColors.Dominio
    }
    val defaultFg = AppColors.Reversa

    val resolvedBg = if (skin == UiSkin.DEFAULT) defaultBg else skin.bodyColor
    val resolvedFg = if (skin == UiSkin.DEFAULT) defaultFg else skin.contentColor

    // Animación de toque en GPU (0 recomposiciones al presionar)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "pressScale"
    )

    val outerPadding = skinOuterPadding(skin, role)

    Box(
        modifier = modifier
            .padding(outerPadding)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val strokePx = 2.dp.toPx()

                // Paths reutilizables para optimizar rendimiento de dibujo
                val pathCache1 = Path()
                val pathCache2 = Path()

                onDrawBehind {
                    when (skin) {
                        UiSkin.DEFAULT -> drawDefault(resolvedBg, radiusPx)
                        UiSkin.CAPYBARA -> drawCapybara(resolvedBg, skin, role, radiusPx, strokePx, pathCache1)
                        UiSkin.FROG -> drawFrog(resolvedBg, skin, role, radiusPx, strokePx)
                        UiSkin.CAT_DOG -> drawCatDog(resolvedBg, skin, role, radiusPx, strokePx, pathCache1, pathCache2)
                        UiSkin.FACEPALM -> drawFacepalm(resolvedBg, skin, role, radiusPx, strokePx, pathCache1, pathCache2)
                        UiSkin.HEART_PEPE -> drawHeartPepe(resolvedBg, skin, role, radiusPx, strokePx, pathCache1, pathCache2)
                    }
                }
            }
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedFg) {
            content()
        }
    }
}

// FUNCIONES DETALLADAS DE DIBUJO POR PERSONAJE (Basadas en la imagen original)

/**
 * 1. DEFAULT: rectángulo redondeado simple, igual al fondo que ya usan las pantallas.
 */
private fun DrawScope.drawDefault(bg: Color, radius: Float) {
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius))
}

/**
 * 2. CAPYBARA: Cuerpo de capibara recostado a lo largo del borde superior de la tarjeta.
 */
private fun DrawScope.drawCapybara(
    bg: Color,
    skin: UiSkin,
    role: SkinRole,
    radius: Float,
    strokePx: Float,
    capyPath: Path
) {
    // Dibujo del cuerpo principal de la tarjeta
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius))
    drawRoundRect(color = skin.strokeColor, cornerRadius = CornerRadius(radius), style = Stroke(strokePx))

    // Personaje Capibara recostado arriba (en FEATURED y CONTAINER)
    if (role != SkinRole.ACTION || size.width > 100.dp.toPx()) {
        val capyHeight = 18.dp.toPx()
        val startX = 14.dp.toPx()
        val capyWidth = (size.width * 0.45f).coerceIn(65.dp.toPx(), 130.dp.toPx())
        val capyTop = -capyHeight + 2.dp.toPx()

        capyPath.reset()
        // Cabeza redondeada a la izquierda (hocico)
        capyPath.moveTo(startX, 1.dp.toPx())
        capyPath.lineTo(startX, capyTop + 6.dp.toPx())
        capyPath.cubicTo(
            startX, capyTop - 2.dp.toPx(),
            startX + 10.dp.toPx(), capyTop - 3.dp.toPx(),
            startX + 18.dp.toPx(), capyTop
        )
        // Lomo/espalda recostada hacia la derecha
        capyPath.lineTo(startX + capyWidth - 14.dp.toPx(), capyTop)
        // Cuello/parte trasera redondeada
        capyPath.cubicTo(
            startX + capyWidth, capyTop + 2.dp.toPx(),
            startX + capyWidth, 1.dp.toPx(),
            startX + capyWidth, 1.dp.toPx()
        )
        capyPath.close()

        // Relleno y borde del capibara
        drawPath(capyPath, color = skin.bodyColor)
        drawPath(capyPath, color = skin.strokeColor, style = Stroke(strokePx))

        // Orejita del capibara
        val earCenter = Offset(startX + 12.dp.toPx(), capyTop + 3.dp.toPx())
        drawCircle(color = skin.strokeColor, radius = 2.5.dp.toPx(), center = earCenter)

        // Ojo cerrado/tranquilo (línea pequeña)
        drawLine(
            color = skin.strokeColor,
            start = Offset(startX + 6.dp.toPx(), capyTop + 7.dp.toPx()),
            end = Offset(startX + 10.dp.toPx(), capyTop + 7.dp.toPx()),
            strokeWidth = 1.8.dp.toPx()
        )

        // Hocico / nariz café
        drawCircle(
            color = skin.strokeColor,
            radius = 2.dp.toPx(),
            center = Offset(startX + 2.dp.toPx(), capyTop + 10.dp.toPx())
        )

        // Mandarina + hojita verde sobre la cabeza
        val orangeCenter = Offset(startX + 20.dp.toPx(), capyTop - 5.dp.toPx())
        drawCircle(color = skin.detailPrimary, radius = 4.5.dp.toPx(), center = orangeCenter)
        drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = orangeCenter, style = Stroke(1.dp.toPx()))
        // Hojita verde
        drawCircle(color = skin.detailSecondary, radius = 2.dp.toPx(), center = Offset(orangeCenter.x + 2.dp.toPx(), orangeCenter.y - 4.dp.toPx()))
    }
}

/**
 * 3. FROG: Ojos saltones arriba y barra inferior naranja/terracota.
 */
private fun DrawScope.drawFrog(
    bg: Color,
    skin: UiSkin,
    role: SkinRole,
    radius: Float,
    strokePx: Float
) {
    val eyeRadius = if (role == SkinRole.ACTION) 9.dp.toPx() else 13.dp.toPx()
    val eyeInsetX = (size.width * 0.22f).coerceIn(20.dp.toPx(), 45.dp.toPx())
    val eyeY = -4.dp.toPx()

    // 1. Ojos saltones verdes sobresaliendo arriba
    listOf(eyeInsetX, size.width - eyeInsetX).forEach { cx ->
        // Fondo verde de la oreja/ojo
        drawCircle(color = bg, radius = eyeRadius, center = Offset(cx, eyeY))
        drawCircle(color = skin.strokeColor, radius = eyeRadius, center = Offset(cx, eyeY), style = Stroke(strokePx))
        // Globo ocular blanco
        drawCircle(color = Color.White, radius = eyeRadius * 0.65f, center = Offset(cx, eyeY))
        drawCircle(color = skin.strokeColor, radius = eyeRadius * 0.65f, center = Offset(cx, eyeY), style = Stroke(1.dp.toPx()))
        // Pupila negra con destello brillante
        drawCircle(color = Color(0xFF0F172A), radius = eyeRadius * 0.35f, center = Offset(cx + 0.5.dp.toPx(), eyeY))
        drawCircle(color = Color.White, radius = eyeRadius * 0.12f, center = Offset(cx - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))
    }

    // 2. Cuerpo principal verde
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius))

    // 3. Barra inferior naranja/terracota (pecho/boca)
    val chinHeight = 8.dp.toPx()
    drawRoundRect(
        color = skin.detailPrimary,
        topLeft = Offset(0f, size.height - chinHeight),
        size = Size(size.width, chinHeight),
        cornerRadius = CornerRadius(radius)
    )
    // Línea separadora de la barra inferior
    drawLine(
        color = skin.strokeColor,
        start = Offset(0f, size.height - chinHeight),
        end = Offset(size.width, size.height - chinHeight),
        strokeWidth = strokePx
    )

    // Borde exterior negro/verde oscuro
    drawRoundRect(color = skin.strokeColor, cornerRadius = CornerRadius(radius), style = Stroke(strokePx))
}

/**
 * 4. CAT DOG: Michi naranja en esquina superior izquierda, Lomito azul en superior derecha, y patitas abajo.
 */
private fun DrawScope.drawCatDog(
    bg: Color,
    skin: UiSkin,
    role: SkinRole,
    radius: Float,
    strokePx: Float,
    catEarPath: Path,
    dogEarPath: Path
) {
    // 1. Cuerpo principal crema
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius))
    drawRoundRect(color = skin.strokeColor, cornerRadius = CornerRadius(radius), style = Stroke(strokePx))

    // 2. GATO NARANJA (Esquina superior izquierda)
    val catCenterX = 22.dp.toPx()
    val catY = -5.dp.toPx()
    val catRadius = if (role == SkinRole.ACTION) 8.dp.toPx() else 11.dp.toPx()

    // Orejitas puntiagudas de gato (dibujadas primero para que la base quede limpia bajo la cabeza)
    listOf(-1, 1).forEach { dir ->
        val earBaseX = catCenterX + (dir * 3.5.dp.toPx())
        val earTipX = catCenterX + (dir * 5.dp.toPx())
        catEarPath.reset()
        catEarPath.moveTo(earBaseX - (dir * 4.5.dp.toPx()), catY - catRadius * 0.4f)
        catEarPath.lineTo(earTipX, catY - catRadius - 6.dp.toPx())
        catEarPath.lineTo(earBaseX + (dir * 2.5.dp.toPx()), catY - catRadius * 0.85f)
        catEarPath.close()
        drawPath(catEarPath, color = skin.detailPrimary)
        drawPath(catEarPath, color = skin.strokeColor, style = Stroke(strokePx))
    }

    // Cabeza de gato
    drawCircle(color = skin.detailPrimary, radius = catRadius, center = Offset(catCenterX, catY))
    drawCircle(color = skin.strokeColor, radius = catRadius, center = Offset(catCenterX, catY), style = Stroke(strokePx))

    // Carita de gato (ojos y hociquito)
    drawCircle(color = skin.strokeColor, radius = 1.2.dp.toPx(), center = Offset(catCenterX - 3.5.dp.toPx(), catY - 1.dp.toPx()))
    drawCircle(color = skin.strokeColor, radius = 1.2.dp.toPx(), center = Offset(catCenterX + 3.5.dp.toPx(), catY - 1.dp.toPx()))
    drawCircle(color = Color(0xFF7C2D12), radius = 1.dp.toPx(), center = Offset(catCenterX, catY + 2.dp.toPx()))

    // 3. PERRO AZUL (Esquina superior derecha si hay espacio suficiente)
    if (size.width > 90.dp.toPx()) {
        val dogCenterX = size.width - 22.dp.toPx()
        val dogY = -5.dp.toPx()
        val dogRadius = if (role == SkinRole.ACTION) 8.dp.toPx() else 11.dp.toPx()

        // Orejas caídas y redondeadas de perro (asomadas en los laterales)
        listOf(-1, 1).forEach { dir ->
            dogEarPath.reset()
            val topAttachX = dogCenterX + (dir * 4.dp.toPx())
            val topAttachY = dogY - 8.dp.toPx()
            val tipX = dogCenterX + (dir * 14.dp.toPx())
            val tipY = dogY + 3.dp.toPx()
            val bottomAttachX = dogCenterX + (dir * 6.dp.toPx())
            val bottomAttachY = dogY + 3.dp.toPx()

            dogEarPath.moveTo(topAttachX, topAttachY)
            // Curva exterior suave hacia la punta redondeada
            dogEarPath.quadraticTo(
                dogCenterX + (dir * 17.dp.toPx()), dogY - 3.dp.toPx(),
                tipX, tipY
            )
            // Curva inferior redondeada volviendo a la cara
            dogEarPath.quadraticTo(
                dogCenterX + (dir * 10.dp.toPx()), dogY + 7.dp.toPx(),
                bottomAttachX, bottomAttachY
            )
            dogEarPath.close()

            drawPath(dogEarPath, color = Color(0xFF3B82F6))
            drawPath(dogEarPath, color = skin.strokeColor, style = Stroke(strokePx))
        }

        // Cabeza de perro azul
        drawCircle(color = skin.detailSecondary, radius = dogRadius, center = Offset(dogCenterX, dogY))
        drawCircle(color = skin.strokeColor, radius = dogRadius, center = Offset(dogCenterX, dogY), style = Stroke(strokePx))

        // Carita de perro (DOS ojos: parche blanco en ojo izquierdo + pupilas + nariz negra)
        drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = Offset(dogCenterX - 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(color = skin.strokeColor, radius = 1.2.dp.toPx(), center = Offset(dogCenterX - 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(color = skin.strokeColor, radius = 1.2.dp.toPx(), center = Offset(dogCenterX + 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(color = skin.strokeColor, radius = 1.5.dp.toPx(), center = Offset(dogCenterX, dogY + 2.dp.toPx()))
    }

    // 4. Patitas en la parte inferior solo en tarjetas principales (FEATURED y CONTAINER)
    if (role != SkinRole.ACTION) {
        val pawY = size.height
        // Patitas de gato abajo a la izquierda
        drawCircle(color = skin.detailPrimary, radius = 4.5.dp.toPx(), center = Offset(18.dp.toPx(), pawY))
        drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = Offset(18.dp.toPx(), pawY), style = Stroke(1.2.dp.toPx()))
        drawCircle(color = skin.detailPrimary, radius = 4.5.dp.toPx(), center = Offset(30.dp.toPx(), pawY))
        drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = Offset(30.dp.toPx(), pawY), style = Stroke(1.2.dp.toPx()))

        // Patitas de perro abajo a la derecha
        if (size.width > 110.dp.toPx()) {
            drawCircle(color = skin.detailSecondary, radius = 4.5.dp.toPx(), center = Offset(size.width - 30.dp.toPx(), pawY))
            drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = Offset(size.width - 30.dp.toPx(), pawY), style = Stroke(1.2.dp.toPx()))
            drawCircle(color = skin.detailSecondary, radius = 4.5.dp.toPx(), center = Offset(size.width - 18.dp.toPx(), pawY))
            drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = Offset(size.width - 18.dp.toPx(), pawY), style = Stroke(1.2.dp.toPx()))
        }
    }
}

/**
 * 5. FACEPALM: Tarjeta blanca con contorno negro, cabello negro arriba y mano cubriendo el rostro a la derecha.
 */
private fun DrawScope.drawFacepalm(
    bg: Color,
    skin: UiSkin,
    role: SkinRole,
    radius: Float,
    strokePx: Float,
    hairPath: Path,
    handPath: Path
) {
    // 1. Cuerpo blanco con borde negro
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius))
    drawRoundRect(color = skin.strokeColor, cornerRadius = CornerRadius(radius), style = Stroke(strokePx))

    // 2. Cabello negro estilizado en la parte superior izquierda
    val hairWidth = (size.width * 0.45f).coerceIn(40.dp.toPx(), 110.dp.toPx())
    hairPath.reset()
    hairPath.moveTo(8.dp.toPx(), 0f)
    hairPath.quadraticTo(
        hairWidth * 0.5f, -10.dp.toPx(),
        hairWidth, 0f
    )
    hairPath.quadraticTo(
        hairWidth * 0.6f, 6.dp.toPx(),
        8.dp.toPx(), 0f
    )
    hairPath.close()

    drawPath(hairPath, color = Color.Black)

    // Perfil de la cabeza (línea de la frente en negro)
    drawLine(
        color = Color.Black,
        start = Offset(8.dp.toPx(), 0f),
        end = Offset(4.dp.toPx(), 12.dp.toPx()),
        strokeWidth = strokePx
    )

    // 3. Mano en facepalm en la esquina superior derecha
    val handX = size.width - 10.dp.toPx()
    val handY = 8.dp.toPx()

    handPath.reset()
    handPath.moveTo(handX, handY)
    handPath.lineTo(handX + 12.dp.toPx(), handY - 4.dp.toPx())
    handPath.lineTo(handX + 16.dp.toPx(), handY + 14.dp.toPx())
    handPath.lineTo(handX + 2.dp.toPx(), handY + 18.dp.toPx())
    handPath.close()

    // Dibujar mano blanca con borde negro
    drawPath(handPath, color = Color.White)
    drawPath(handPath, color = Color.Black, style = Stroke(strokePx))

    // Detalle de dedos
    drawLine(
        color = Color.Black,
        start = Offset(handX + 5.dp.toPx(), handY + 2.dp.toPx()),
        end = Offset(handX + 6.dp.toPx(), handY + 14.dp.toPx()),
        strokeWidth = 1.2.dp.toPx()
    )
    drawLine(
        color = Color.Black,
        start = Offset(handX + 9.dp.toPx(), handY + 1.dp.toPx()),
        end = Offset(handX + 10.dp.toPx(), handY + 15.dp.toPx()),
        strokeWidth = 1.2.dp.toPx()
    )
}

/**
 * 6. HEART PEPE: Ranita Pepe llorando/tierna en esquina inferior izquierda y corazones rosas flotando arriba.
 */
private fun DrawScope.drawHeartPepe(
    bg: Color,
    skin: UiSkin,
    role: SkinRole,
    radius: Float,
    strokePx: Float,
    heartPath1: Path,
    heartPath2: Path
) {
    // 1. Cuerpo rosa pastel
    drawRoundRect(color = bg, cornerRadius = CornerRadius(radius * 1.2f))
    drawRoundRect(color = skin.strokeColor, cornerRadius = CornerRadius(radius * 1.2f), style = Stroke(strokePx))

    // 2. Corazones flotantes arriba
    // Corazón izquierdo pequeño
    drawHeartShape(heartPath1, center = Offset(16.dp.toPx(), -6.dp.toPx()), size = 7.dp.toPx(), color = skin.detailPrimary)
    // Corazón derecho más grande
    drawHeartShape(heartPath2, center = Offset(size.width - 16.dp.toPx(), -6.dp.toPx()), size = 9.dp.toPx(), color = skin.detailPrimary)

    // 3. Pepe Frog en la esquina inferior izquierda
    val pepeX = 14.dp.toPx()
    val pepeY = size.height - 4.dp.toPx()
    val pepeRadius = 12.dp.toPx()

    // Cabeza verde de Pepe
    drawCircle(color = skin.detailSecondary, radius = pepeRadius, center = Offset(pepeX, pepeY))
    drawCircle(color = skin.strokeColor, radius = pepeRadius, center = Offset(pepeX, pepeY), style = Stroke(strokePx))

    // Ojos tristes de Pepe (ojos inclinados característicos)
    listOf(pepeX - 5.dp.toPx(), pepeX + 5.dp.toPx()).forEach { ex ->
        drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(ex, pepeY - 3.dp.toPx()))
        drawCircle(color = skin.strokeColor, radius = 4.5.dp.toPx(), center = Offset(ex, pepeY - 3.dp.toPx()), style = Stroke(1.dp.toPx()))
        // Pupila con párpado triste
        drawCircle(color = Color(0xFF1E293B), radius = 2.dp.toPx(), center = Offset(ex, pepeY - 2.dp.toPx()))
    }

    // Labios grandes de Pepe
    drawRoundRect(
        color = Color(0xFFF43F5E),
        topLeft = Offset(pepeX - 6.dp.toPx(), pepeY + 2.dp.toPx()),
        size = Size(12.dp.toPx(), 4.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx())
    )
    drawRoundRect(
        color = skin.strokeColor,
        topLeft = Offset(pepeX - 6.dp.toPx(), pepeY + 2.dp.toPx()),
        size = Size(12.dp.toPx(), 4.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx()),
        style = Stroke(1.dp.toPx())
    )
}

/**
 * Función auxiliar para dibujar corazones en DrawScope
 */
private fun DrawScope.drawHeartShape(path: Path, center: Offset, size: Float, color: Color) {
    path.reset()
    val cx = center.x
    val cy = center.y
    path.moveTo(cx, cy + size * 0.4f)
    path.cubicTo(cx - size, cy - size * 0.6f, cx - size * 1.4f, cy + size * 0.5f, cx, cy + size * 1.3f)
    path.cubicTo(cx + size * 1.4f, cy + size * 0.5f, cx + size, cy - size * 0.6f, cx, cy + size * 0.4f)
    path.close()

    drawPath(path, color = color)
}

/** Márgenes exteriores que reserva [SkinnedSurface] para que el personaje quepa. */
fun skinOuterPadding(skin: UiSkin, role: SkinRole): PaddingValues =
    if (role == SkinRole.CONTAINER && skin != UiSkin.DEFAULT) PaddingValues(top = 8.dp)
    else skin.outerMargins