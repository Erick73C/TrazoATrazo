package com.example.trazoatrazo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.domain.model.UpdateNotes
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.ui.theme.LocalAppFont
import com.example.trazoatrazo.ui.theme.fontFamilyFor

/**
 * Componente de UI desacoplado que renderiza las notas de actualización
 * de la app cuando el usuario estrena una nueva versión.
 *
 * @param updateNotes Modelo con el título, versión, novedades y corrección de errores.
 * @param onDismiss Acción al presionar el botón de continuar o cerrar el recuadro.
 */
@Composable
fun UpdateNotesDialog(
    updateNotes: UpdateNotes,
    onDismiss: () -> Unit
) {
    val fontFamily = fontFamilyFor(LocalAppFont.current)
    val scrollState = rememberScrollState()

    val primaryGradient = listOf(
        AppColors.Tecnica,
        AppColors.KiEspiritual,
        AppColors.Eco
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(0.9f)
                .maxHeightFraction(0.85f)
                .clip(RoundedCornerShape(32.dp))
                .background(AppColors.Sombra)
                .border(
                    width = 2.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            AppColors.Tecnica,
                            AppColors.Tecnica.copy(alpha = 0.3f)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
                .clickable(enabled = false) { }
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header con ícono y insignia de versión
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AppColors.Tecnica.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.width / 1.1f
                            )
                        )
                    }
            ) {
                Text(
                    text = "🚀",
                    fontSize = 50.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            // Insignia de Versión
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppColors.Tecnica.copy(alpha = 0.18f))
                    .border(
                        width = 1.dp,
                        color = AppColors.Tecnica.copy(alpha = 0.4f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Versión ${updateNotes.version}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = AppColors.Tecnica
                )
            }

            Spacer(Modifier.height(12.dp))

            // Título principal
            Text(
                text = updateNotes.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontFamily = fontFamily,
                color = AppColors.Reversa,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )

            updateNotes.releaseDate?.let { date ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = date,
                    fontSize = 12.sp,
                    fontFamily = fontFamily,
                    color = AppColors.ReversaSuave.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(18.dp))

            // Contenido escroleable
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
            ) {
                // Seccion 1: Novedades
                if (updateNotes.features.isNotEmpty()) {
                    NotesCategorySection(
                        title = "🚀 Novedades",
                        items = updateNotes.features,
                        accentColor = AppColors.Tecnica,
                        fontFamily = fontFamily
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // Seccion 2: Corrección de Errores
                if (updateNotes.bugFixes.isNotEmpty()) {
                    NotesCategorySection(
                        title = "🛠️ Corrección de Errores",
                        items = updateNotes.bugFixes,
                        accentColor = AppColors.KiEspiritual,
                        fontFamily = fontFamily
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // Seccion 3: Mejoras (opcional)
                if (updateNotes.improvements.isNotEmpty()) {
                    NotesCategorySection(
                        title = "⚡ Mejoras",
                        items = updateNotes.improvements,
                        accentColor = AppColors.Eco,
                        fontFamily = fontFamily
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            // Botón de confirmación / Entendido
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(primaryGradient)
                    )
                    .clickWithSound(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "¡Entendido! ✨",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Sección reutilizable para cada grupo de notas (Novedades, Correcciones, Mejoras).
 */
@Composable
private fun NotesCategorySection(
    title: String,
    items: List<String>,
    accentColor: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.Vacio.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = fontFamily,
            color = accentColor
        )

        Spacer(Modifier.height(8.dp))

        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "• ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = accentColor
                )
                Text(
                    text = item,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = fontFamily,
                    color = AppColors.ReversaSuave,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

/**
 * Modifier helper para limitar la altura máxima manteniendo comportamiento flexible.
 */
private fun Modifier.maxHeightFraction(fraction: Float): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val maxHeight = (constraints.maxHeight * fraction).toInt()
        val placeable = measurable.measure(
            constraints.copy(maxHeight = maxHeight.coerceAtLeast(constraints.minHeight))
        )
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    }
)
