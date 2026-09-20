package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.trazoatrazo.presentation.collectibles.FigureUiItem
import com.example.trazoatrazo.ui.theme.AppColors

/**
 * Ficha de una figura desbloqueada — se abre como diálogo superpuesto,
 * mismo criterio que [RecuerdoDialog] en `LetterContentScreen`: no
 * necesita ruta de navegación propia.
 *
 * Diseño básico por ahora; se piensa reutilizar más adelante en la
 * animación de apertura de cajas (v5.3) y en la tienda, así que vive en
 * `ui/components` y no dentro de `collectibles/`.
 */
@Composable
fun FigureDetailDialog(
    item:             FigureUiItem,
    onDismiss:        () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val figure = item.figure
    val progress = item.progress

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.Sombra)
                .padding(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(figure.rarity.emoji, fontSize = 48.sp)

                Text(
                    text       = figure.name,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AppColors.Reversa,
                    textAlign  = TextAlign.Center
                )

                Text(
                    text     = "#${figure.collectionNumber.toString().padStart(3, '0')} · ${figure.franchise}",
                    fontSize = 11.sp,
                    color    = AppColors.Eco
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(figure.rarity.color.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text       = figure.rarity.label,
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = figure.rarity.color
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text     = "⭐".repeat(progress.starLevel) + "☆".repeat(5 - progress.starLevel),
                    fontSize = 16.sp
                )

                Text(
                    text     = "Obtenida ${progress.timesObtained} ${if (progress.timesObtained == 1) "vez" else "veces"}",
                    fontSize = 11.sp,
                    color    = AppColors.Eco
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.Dominio)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text("Cerrar", color = AppColors.Reversa, fontSize = 13.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (progress.isFavorite) AppColors.Maldicion else AppColors.Dominio)
                            .clickable(onClick = onToggleFavorite)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text     = if (progress.isFavorite) "★ Favorita" else "☆ Favorita",
                            color    = if (progress.isFavorite) androidx.compose.ui.graphics.Color.White else AppColors.Reversa,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}