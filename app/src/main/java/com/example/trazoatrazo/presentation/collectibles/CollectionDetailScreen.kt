package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.SkinnedSurface
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.theme.AppColors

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
    SkinnedSurface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.85f),
        role = SkinRole.CONTAINER,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(10.dp),
        onClick = if (item.isUnlocked) onClick else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text     = if (item.isUnlocked) item.figure.rarity.emoji else "❓",
                fontSize = 30.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text       = if (item.isUnlocked) item.figure.name else "???",
                fontSize   = 11.sp,
                fontWeight = FontWeight.Medium,
                color      = if (item.isUnlocked) skinText() else skinMuted(),
                maxLines   = 1
            )
            if (item.isUnlocked) {
                Text(
                    text     = "⭐".repeat(item.progress.starLevel),
                    fontSize = 9.sp
                )
            }
        }
    }
}