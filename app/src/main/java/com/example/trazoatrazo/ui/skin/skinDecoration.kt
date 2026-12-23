package com.example.trazoatrazo.ui.skin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.trazoatrazo.ui.theme.TrazoATrazoTheme

/**
 * Dibuja SOLO el personaje del Super Tema activo, asomando por el borde de un
 * componente que conserva su diseño propio (imágenes, degradados, transparencia).
 *
 * El personaje se pinta DETRÁS del contenido, así que lo que queda dentro del
 * rectángulo lo tapa el componente y solo se ve la parte que sobresale.
 *
 * Reglas de uso:
 * - Va ANTES (por fuera) de cualquier `.clip(...)`, o el clip lo recortaría.
 * - Necesita espacio libre arriba (~28dp) para no cortarse con un contenedor con scroll.
 * - Con skin DEFAULT no hace nada.
 *
 * Si el componente es translúcido, el personaje se transparenta por detrás.
 */
@Composable
fun Modifier.skinDecoration(
    role: SkinRole = SkinRole.FEATURED,
    skin: UiSkin = LocalUiSkin.current
): Modifier {
    if (skin == UiSkin.DEFAULT) return this
    return this.drawWithCache {
        val strokePx = 2.dp.toPx()
        // Paths reutilizables: se crean una vez por cambio de tamaño
        val path1 = Path()
        val path2 = Path()
        onDrawBehind {
            when (skin) {
                UiSkin.DEFAULT    -> Unit
                UiSkin.CAPYBARA   -> drawCapybaraCharacter(skin, role, strokePx, path1)
                UiSkin.FROG       -> drawFrogCharacter(skin, role, strokePx)
                UiSkin.CAT_DOG    -> drawCatDogCharacter(skin, role, strokePx, path1, path2)
                UiSkin.FACEPALM   -> drawFacepalmCharacter(skin, strokePx, path1, path2)
                UiSkin.HEART_PEPE -> drawHeartPepeCharacter(skin, strokePx, path1, path2)
            }
        }
    }
}

//Personajes (solo la parte que asoma, sin el cuerpo de la tarjeta)

/** Capibara recostado sobre el borde superior, con mandarina en la cabeza. */
private fun DrawScope.drawCapybaraCharacter(skin: UiSkin, role: SkinRole, strokePx: Float, capyPath: Path) {
    if (role == SkinRole.ACTION && size.width <= 100.dp.toPx()) return

    val capyHeight = 18.dp.toPx()
    val startX = 14.dp.toPx()
    val capyWidth = (size.width * 0.45f).coerceIn(65.dp.toPx(), 130.dp.toPx())
    val capyTop = -capyHeight + 2.dp.toPx()
    val tuck = 6.dp.toPx() // la base se mete detrás de la tarjeta para no dejar costura

    capyPath.reset()
    capyPath.moveTo(startX, tuck)
    capyPath.lineTo(startX, capyTop + 6.dp.toPx())
    capyPath.cubicTo(
        startX, capyTop - 2.dp.toPx(),
        startX + 10.dp.toPx(), capyTop - 3.dp.toPx(),
        startX + 18.dp.toPx(), capyTop
    )
    capyPath.lineTo(startX + capyWidth - 14.dp.toPx(), capyTop)
    capyPath.cubicTo(
        startX + capyWidth, capyTop + 2.dp.toPx(),
        startX + capyWidth, tuck,
        startX + capyWidth, tuck
    )
    capyPath.close()

    drawPath(capyPath, color = skin.bodyColor)
    drawPath(capyPath, color = skin.strokeColor, style = Stroke(strokePx))

    // Orejita
    drawCircle(skin.strokeColor, 2.5.dp.toPx(), Offset(startX + 12.dp.toPx(), capyTop + 3.dp.toPx()))
    // Ojo tranquilo
    drawLine(
        color = skin.strokeColor,
        start = Offset(startX + 6.dp.toPx(), capyTop + 7.dp.toPx()),
        end = Offset(startX + 10.dp.toPx(), capyTop + 7.dp.toPx()),
        strokeWidth = 1.8.dp.toPx()
    )
    // Hocico
    drawCircle(skin.strokeColor, 2.dp.toPx(), Offset(startX + 2.dp.toPx(), capyTop + 10.dp.toPx()))
    // Mandarina + hojita
    val orangeCenter = Offset(startX + 20.dp.toPx(), capyTop - 5.dp.toPx())
    drawCircle(skin.detailPrimary, 4.5.dp.toPx(), orangeCenter)
    drawCircle(skin.strokeColor, 4.5.dp.toPx(), orangeCenter, style = Stroke(1.dp.toPx()))
    drawCircle(skin.detailSecondary, 2.dp.toPx(), Offset(orangeCenter.x + 2.dp.toPx(), orangeCenter.y - 4.dp.toPx()))
}

/** Dos ojos saltones asomando por arriba. */
private fun DrawScope.drawFrogCharacter(skin: UiSkin, role: SkinRole, strokePx: Float) {
    val eyeRadius = if (role == SkinRole.ACTION) 9.dp.toPx() else 13.dp.toPx()
    val eyeInsetX = (size.width * 0.22f).coerceIn(20.dp.toPx(), 45.dp.toPx())
    val eyeY = -4.dp.toPx()

    listOf(eyeInsetX, size.width - eyeInsetX).forEach { cx ->
        drawCircle(skin.bodyColor, eyeRadius, Offset(cx, eyeY))
        drawCircle(skin.strokeColor, eyeRadius, Offset(cx, eyeY), style = Stroke(strokePx))
        drawCircle(Color.White, eyeRadius * 0.65f, Offset(cx, eyeY))
        drawCircle(skin.strokeColor, eyeRadius * 0.65f, Offset(cx, eyeY), style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF0F172A), eyeRadius * 0.35f, Offset(cx + 0.5.dp.toPx(), eyeY))
        drawCircle(Color.White, eyeRadius * 0.12f, Offset(cx - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))
    }
}

/** Gato naranja arriba a la izquierda, perro azul arriba a la derecha y patitas abajo. */
private fun DrawScope.drawCatDogCharacter(
    skin: UiSkin, role: SkinRole, strokePx: Float, catEarPath: Path, dogEarPath: Path
) {
    // Gato
    val catCenterX = 22.dp.toPx()
    val catY = -5.dp.toPx()
    val catRadius = if (role == SkinRole.ACTION) 8.dp.toPx() else 11.dp.toPx()

    // 1. Orejitas de Gato (dibujadas primero para que la base quede limpia bajo la cabeza)
    listOf(-1, 1).forEach { dir ->
        val earBaseX = catCenterX + (dir * 3.5.dp.toPx())
        val earTipX = catCenterX + (dir * 5.dp.toPx())
        catEarPath.reset()
        catEarPath.moveTo(earBaseX - (dir * 4.5.dp.toPx()), catY - catRadius * 0.4f)
        catEarPath.lineTo(earTipX, catY - catRadius - 6.dp.toPx())
        catEarPath.lineTo(earBaseX + (dir * 2.5.dp.toPx()), catY - catRadius * 0.85f)
        catEarPath.close()
        drawPath(catEarPath, skin.detailPrimary)
        drawPath(catEarPath, skin.strokeColor, style = Stroke(strokePx))
    }

    // Cabeza de Gato
    drawCircle(skin.detailPrimary, catRadius, Offset(catCenterX, catY))
    drawCircle(skin.strokeColor, catRadius, Offset(catCenterX, catY), style = Stroke(strokePx))

    // Carita de Gato (ojos y hociquito)
    drawCircle(skin.strokeColor, 1.2.dp.toPx(), Offset(catCenterX - 3.5.dp.toPx(), catY - 1.dp.toPx()))
    drawCircle(skin.strokeColor, 1.2.dp.toPx(), Offset(catCenterX + 3.5.dp.toPx(), catY - 1.dp.toPx()))
    drawCircle(Color(0xFF7C2D12), 1.dp.toPx(), Offset(catCenterX, catY + 2.dp.toPx()))

    // Perro (solo si hay ancho suficiente)
    if (size.width > 90.dp.toPx()) {
        val dogCenterX = size.width - 22.dp.toPx()
        val dogY = -5.dp.toPx()
        val dogRadius = if (role == SkinRole.ACTION) 8.dp.toPx() else 11.dp.toPx()

        // 1. Orejas caídas y redondeadas de Perro (asomadas en los laterales)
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

            drawPath(dogEarPath, Color(0xFF3B82F6))
            drawPath(dogEarPath, skin.strokeColor, style = Stroke(strokePx))
        }

        // Cabeza de Perro
        drawCircle(skin.detailSecondary, dogRadius, Offset(dogCenterX, dogY))
        drawCircle(skin.strokeColor, dogRadius, Offset(dogCenterX, dogY), style = Stroke(strokePx))

        // Carita de Perro (DOS ojos: parche blanco en ojo izquierdo + pupilas + nariz)
        drawCircle(Color.White, 3.5.dp.toPx(), Offset(dogCenterX - 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(skin.strokeColor, 1.2.dp.toPx(), Offset(dogCenterX - 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(skin.strokeColor, 1.2.dp.toPx(), Offset(dogCenterX + 3.5.dp.toPx(), dogY - 1.dp.toPx()))
        drawCircle(skin.strokeColor, 1.5.dp.toPx(), Offset(dogCenterX, dogY + 2.dp.toPx()))
    }

    // Patitas asomando por abajo (solo en tarjetas grandes)
    if (role != SkinRole.ACTION) {
        val pawY = size.height
        listOf(18.dp.toPx(), 30.dp.toPx()).forEach { x ->
            drawCircle(skin.detailPrimary, 4.5.dp.toPx(), Offset(x, pawY))
            drawCircle(skin.strokeColor, 4.5.dp.toPx(), Offset(x, pawY), style = Stroke(1.2.dp.toPx()))
        }
        if (size.width > 110.dp.toPx()) {
            listOf(size.width - 30.dp.toPx(), size.width - 18.dp.toPx()).forEach { x ->
                drawCircle(skin.detailSecondary, 4.5.dp.toPx(), Offset(x, pawY))
                drawCircle(skin.strokeColor, 4.5.dp.toPx(), Offset(x, pawY), style = Stroke(1.2.dp.toPx()))
            }
        }
    }
}

/** Cabello negro arriba a la izquierda y la mano del facepalm asomando arriba a la derecha. */
private fun DrawScope.drawFacepalmCharacter(skin: UiSkin, strokePx: Float, hairPath: Path, handPath: Path) {
    val tuck = 4.dp.toPx()

    // Cabello
    val hairWidth = (size.width * 0.45f).coerceIn(40.dp.toPx(), 110.dp.toPx())
    hairPath.reset()
    hairPath.moveTo(8.dp.toPx(), tuck)
    hairPath.quadraticTo(hairWidth * 0.5f, -12.dp.toPx(), hairWidth, tuck)
    hairPath.close()
    drawPath(hairPath, Color.Black)

    // Mano (sube respecto al prototipo: aquí debe asomar, no quedar dentro)
    val handX = size.width - 30.dp.toPx()
    val handY = -10.dp.toPx()
    handPath.reset()
    handPath.moveTo(handX, handY)
    handPath.lineTo(handX + 12.dp.toPx(), handY - 4.dp.toPx())
    handPath.lineTo(handX + 16.dp.toPx(), handY + 14.dp.toPx())
    handPath.lineTo(handX + 2.dp.toPx(), handY + 18.dp.toPx())
    handPath.close()
    drawPath(handPath, Color.White)
    drawPath(handPath, Color.Black, style = Stroke(strokePx))

    // Dedos
    drawLine(Color.Black, Offset(handX + 5.dp.toPx(), handY + 2.dp.toPx()),
        Offset(handX + 6.dp.toPx(), handY + 14.dp.toPx()), 1.2.dp.toPx())
    drawLine(Color.Black, Offset(handX + 9.dp.toPx(), handY + 1.dp.toPx()),
        Offset(handX + 10.dp.toPx(), handY + 15.dp.toPx()), 1.2.dp.toPx())
}

/** Ranita asomando arriba a la izquierda y corazones rosas flotando. */
private fun DrawScope.drawHeartPepeCharacter(skin: UiSkin, strokePx: Float, heartPath1: Path, heartPath2: Path) {
    // Corazones
    drawHeartShape(heartPath1, Offset(size.width * 0.5f, -8.dp.toPx()), 7.dp.toPx(), skin.detailPrimary)
    drawHeartShape(heartPath2, Offset(size.width - 16.dp.toPx(), -8.dp.toPx()), 9.dp.toPx(), skin.detailPrimary)

    // Ranita (arriba a la izquierda, se ve la mitad superior de la cara)
    val pepeX = 22.dp.toPx()
    val pepeY = -6.dp.toPx()
    val pepeRadius = 12.dp.toPx()

    drawCircle(skin.detailSecondary, pepeRadius, Offset(pepeX, pepeY))
    drawCircle(skin.strokeColor, pepeRadius, Offset(pepeX, pepeY), style = Stroke(strokePx))
    listOf(pepeX - 5.dp.toPx(), pepeX + 5.dp.toPx()).forEach { ex ->
        drawCircle(Color.White, 4.5.dp.toPx(), Offset(ex, pepeY - 3.dp.toPx()))
        drawCircle(skin.strokeColor, 4.5.dp.toPx(), Offset(ex, pepeY - 3.dp.toPx()), style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF1E293B), 2.dp.toPx(), Offset(ex, pepeY - 2.dp.toPx()))
    }
    drawRoundRect(
        color = Color(0xFFF43F5E),
        topLeft = Offset(pepeX - 6.dp.toPx(), pepeY + 2.dp.toPx()),
        size = Size(12.dp.toPx(), 4.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx())
    )
}

private fun DrawScope.drawHeartShape(path: Path, center: Offset, size: Float, color: Color) {
    path.reset()
    val cx = center.x
    val cy = center.y
    path.moveTo(cx, cy + size * 0.4f)
    path.cubicTo(cx - size, cy - size * 0.6f, cx - size * 1.4f, cy + size * 0.5f, cx, cy + size * 1.3f)
    path.cubicTo(cx + size * 1.4f, cy + size * 0.5f, cx + size, cy - size * 0.6f, cx, cy + size * 0.4f)
    path.close()
    drawPath(path, color)
}

@Preview(showBackground = true, backgroundColor = 0xFFF3F4F6)
@Composable
fun CatDogSkinPreview() {
    TrazoATrazoTheme {
        CompositionLocalProvider(LocalUiSkin provides UiSkin.CAT_DOG) {
            Box(
                modifier = Modifier
                    .padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = UiSkin.CAT_DOG.bodyColor,
                    modifier = Modifier
                        .skinDecoration(role = SkinRole.FEATURED)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🐾 Skin Cat & Dog (Gato y Perro) 🐾",
                            color = UiSkin.CAT_DOG.contentColor
                        )
                    }
                }
            }
        }
    }
}