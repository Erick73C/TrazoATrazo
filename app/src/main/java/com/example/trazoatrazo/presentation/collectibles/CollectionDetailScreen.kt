package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.domain.model.colection.FigureDefinition
import com.example.trazoatrazo.domain.model.colection.FigureProgress
import com.example.trazoatrazo.domain.model.colection.Rarity
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.SkinnedSurface
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.ui.theme.TrazoATrazoTheme

@Composable
fun CollectionDetailScreen(
    collectionId: String,
    viewModel:    CollectionViewModel,
    onBack:       () -> Unit
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val selectedFigure by viewModel.selectedFigure.collectAsStateWithLifecycle()

    val item = remember(state, collectionId) {
        state.collections.firstOrNull { it.collection.id == collectionId }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cargando...", color = AppColors.Eco, fontSize = 13.sp)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {

                // ── Header simple ──────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppColors.Sombra)
                            .clickable { onBack() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("← Atrás", fontSize = 13.sp, color = AppColors.ReversaSuave)
                    }

                    Column(
                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                    ) {
                        Text(
                            text       = "${item.collection.emoji} ${item.collection.title}",
                            fontSize   = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = AppColors.Reversa
                        )
                        Text(
                            text     = "${item.unlockedCount}/${item.totalCount} figuras",
                            fontSize = 11.sp,
                            color    = AppColors.Eco
                        )
                    }
                }

                // ── Grid de figuras ──────────────────────────────────────────
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(item.figures, key = { it.figure.id }) { figureItem ->
                        FigureSlot(
                            item    = figureItem,
                            onClick = {
                                if (figureItem.isUnlocked) {
                                    viewModel.selectFigure(figureItem.figure.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        selectedFigure?.let { figure ->
            FigureDetailDialog(
                item            = figure,
                onDismiss       = viewModel::clearSelection,
                onToggleFavorite = { viewModel.toggleFavorite(figure.figure.id) }
            )
        }
    }
}

@Composable
private fun FigureSlot(
    item:    FigureUiItem,
    onClick: () -> Unit
) {
    val figure = item.figure
    val isUnlocked = item.isUnlocked

    SkinnedSurface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.78f),
        role = SkinRole.CONTAINER,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(8.dp),
        onClick = if (isUnlocked) onClick else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Encabezado del Slot: #Número de colección y estrella de Favorito
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#${figure.collectionNumber.toString().padStart(2, '0')}",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = skinMuted()
                )
                if (isUnlocked && item.progress.isFavorite) {
                    Text("★", fontSize = 10.sp, color = AppColors.Maldicion)
                }
            }

            // Insignia / Previsualización de Imagen o Emoji en contenedor circular centrado
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) figure.rarity.color.copy(alpha = 0.18f)
                        else AppColors.Sombra.copy(alpha = 0.5f)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isUnlocked) figure.rarity.color.copy(alpha = 0.5f) else AppColors.Sombra,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    val imgRes = figure.imageRes
                    val emoji = figure.iconEmoji ?: figure.rarity.emoji
                    if (imgRes != null) {
                        Image(
                            painter = painterResource(id = imgRes),
                            contentDescription = figure.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = emoji,
                            fontSize = 26.sp
                        )
                    }
                } else {
                    Text(
                        text = "🔒",
                        fontSize = 22.sp,
                        modifier = Modifier.alpha(0.5f)
                    )
                }
            }

            // Pie del Slot: Nombre de la figura y Nivel de Estrellas
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isUnlocked) figure.name else "???",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) skinText() else skinMuted(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isUnlocked) "⭐".repeat(item.progress.starLevel) else "☆☆☆☆☆",
                    fontSize = 8.sp,
                    color = if (isUnlocked) AppColors.Reversa else skinMuted().copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun FigureSlotPreview() {
    TrazoATrazoTheme {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val sampleFigureUnlocked = FigureUiItem(
                figure = FigureDefinition(
                    id = "figure_girasol",
                    collectionNumber = 1,
                    name = "Girasol",
                    collectionId = "col_trazo_a_trazo",
                    franchise = "Trazo a Trazo",
                    rarity = Rarity.COMUN,
                    iconEmoji = "🌻"
                ),
                progress = FigureProgress(
                    figureId = "figure_girasol",
                    starLevel = 3,
                    timesObtained = 1,
                    isFavorite = true
                )
            )

            val sampleFigureLocked = FigureUiItem(
                figure = FigureDefinition(
                    id = "figure_batman_funko",
                    collectionNumber = 5,
                    name = "Batman Funko",
                    collectionId = "col_trazo_a_trazo",
                    franchise = "Trazo a Trazo",
                    rarity = Rarity.EPICA,
                    iconEmoji = "🦇"
                ),
                progress = FigureProgress(
                    figureId = "figure_batman_funko",
                    starLevel = 0
                )
            )

            Box(modifier = Modifier.weight(1f)) {
                FigureSlot(item = sampleFigureUnlocked, onClick = {})
            }
            Box(modifier = Modifier.weight(1f)) {
                FigureSlot(item = sampleFigureLocked, onClick = {})
            }
        }
    }
}