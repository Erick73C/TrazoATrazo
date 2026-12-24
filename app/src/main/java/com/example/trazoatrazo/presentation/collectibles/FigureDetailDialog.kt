package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.trazoatrazo.ui.theme.AppColors

/**
 * Ficha de una figura desbloqueada — se abre como diálogo superpuesto.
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Previsualización central (Imagen o Emoji) en círculo con resplandor de rareza
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(figure.rarity.color.copy(alpha = 0.2f))
                        .border(if (progress.isMastered) 3.dp else 2.dp,
                            if (progress.isMastered) Color(0xFFFFD700) else figure.rarity.color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val imgRes = figure.imageRes
                    val emoji = figure.iconEmoji ?: figure.rarity.emoji
                    if (imgRes != null) {
                        Image(
                            painter = painterResource(id = imgRes),
                            contentDescription = figure.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Text(text = emoji, fontSize = 42.sp)
                    }
                }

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

                StarRatingBar(
                    starLevel = progress.starLevel,
                    starSize = 18.sp,
                    isUnlocked = true
                )

                if (progress.isMastered) {
                    Text("👑 ¡Maestría!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD700))
                }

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