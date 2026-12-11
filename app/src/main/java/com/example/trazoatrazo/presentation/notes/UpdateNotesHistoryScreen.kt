package com.example.trazoatrazo.presentation.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.domain.data.UpdateNotesCatalog
import com.example.trazoatrazo.domain.model.UpdateNotes
import com.example.trazoatrazo.ui.components.UpdateNotesDialog
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.ui.theme.LocalAppFont
import com.example.trazoatrazo.ui.theme.fontFamilyFor

/**
 * Pantalla que lista el historial de todas las notas de actualización registradas
 * en [UpdateNotesCatalog.releaseNotesList].
 * Permite al usuario tocar cualquier versión para volver a abrir el diálogo modal [UpdateNotesDialog].
 */
@Composable
fun UpdateNotesHistoryScreen(
    onBack: () -> Unit
) {
    var selectedNotes by remember { mutableStateOf<UpdateNotes?>(null) }
    val fontFamily = fontFamilyFor(LocalAppFont.current)
    val notesList = remember { UpdateNotesCatalog.releaseNotesList }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Header / Barra Superior ─────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Sombra)
                        .clickWithSound(onClick = onBack)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "← Atrás",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        color = AppColors.ReversaSuave
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "Historial de Cambios 📜",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = fontFamily,
                    color = AppColors.Reversa,
                    modifier = Modifier.weight(1f)
                )
            }

            // Subtítulo explicativo
            Text(
                text = "Toca cualquier versión para abrir y releer sus notas de actualización.",
                fontSize = 13.sp,
                fontFamily = fontFamily,
                color = AppColors.ReversaSuave.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            Spacer(Modifier.height(8.dp))

            // ── Lista de Versiones ──────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(notesList, key = { it.version }) { notes ->
                    VersionNoteCard(
                        notes = notes,
                        fontFamily = fontFamily,
                        onClick = {
                            selectedNotes = notes
                        }
                    )
                }
            }
        }

        // ── Diálogo Modal con la versión seleccionada ───────────────────────
        selectedNotes?.let { notes ->
            UpdateNotesDialog(
                updateNotes = notes,
                onDismiss = { selectedNotes = null }
            )
        }
    }
}

/**
 * Tarjeta individual que muestra el resumen de la versión en la lista del historial.
 */
@Composable
private fun VersionNoteCard(
    notes: UpdateNotes,
    fontFamily: androidx.compose.ui.text.font.FontFamily?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Sombra)
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        AppColors.Tecnica.copy(alpha = 0.4f),
                        AppColors.Tecnica.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickWithSound(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Chip de Versión
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppColors.Tecnica.copy(alpha = 0.18f))
                    .border(
                        width = 1.dp,
                        color = AppColors.Tecnica.copy(alpha = 0.4f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Versión ${notes.version}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = AppColors.Tecnica
                )
            }

            notes.releaseDate?.let { date ->
                Text(
                    text = date,
                    fontSize = 12.sp,
                    fontFamily = fontFamily,
                    color = AppColors.ReversaSuave.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Título de la actualización
        Text(
            text = notes.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = fontFamily,
            color = AppColors.Reversa
        )

        Spacer(Modifier.height(8.dp))

        // Novedades destacadas (primeros 2 elementos)
        if (notes.features.isNotEmpty()) {
            Text(
                text = "✨ Novedades principales:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                color = AppColors.KiEspiritual
            )
            Spacer(Modifier.height(4.dp))
            notes.features.take(2).forEach { feature ->
                Text(
                    text = " • $feature",
                    fontSize = 12.sp,
                    fontFamily = fontFamily,
                    color = AppColors.ReversaSuave,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Indicador de acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Releer notas completas ✨ →",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                color = AppColors.Tecnica
            )
        }
    }
}
