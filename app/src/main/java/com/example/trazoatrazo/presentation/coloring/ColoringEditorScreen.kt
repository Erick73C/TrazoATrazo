package com.example.trazoatrazo.presentation.coloring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.domain.model.ColoringCategory
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.presentation.usage.AppUsageViewModel
import com.example.trazoatrazo.ui.components.BackMenuButton
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.utils.UnlockUtils

/**
 * Pantalla de catálogo de "Dibujos para colorear" — lista organizada por
 * categorías (tabs), donde cada tarjeta muestra el estado del dibujo
 * (bloqueado / disponible / en progreso / completado con estrellas).
 *
 * El bloqueo por racha de uso ([ColoringDrawing.unlockRequirement]) se
 * resuelve AQUÍ (no en el ViewModel) cruzando contra [AppUsageViewModel.daysOpenedCount],
 * igual patrón que ya usa `HomeScreen`/`DrawingsPage` con `drawingCatalog`.
 * El bloqueo secuencial ([ColoringDrawing.requiredPreviousId]) ya viene
 * resuelto en [ColoringDrawingUiItem.isUnlocked] desde el ViewModel.
 */
@Composable
fun ColoringListScreen(
    viewModel: ColoringViewModel = viewModel(),
    appUsageViewModel: AppUsageViewModel,
    onBack: () -> Unit,
    onDrawingClick: (drawingId: String) -> Unit
) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val daysOpenedCount by appUsageViewModel.daysOpenedCount.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf<ColoringCategory?>(null) }

    val filteredItems = remember(listState.items, selectedCategory) {
        if (selectedCategory == null) listState.items
        else listState.items.filter { it.drawing.category == selectedCategory }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ColoringListHeader(onBack = onBack, totalCount = listState.items.size)

            CategoryFilterRow(
                selectedCategory = selectedCategory,
                onCategorySelected = { cat ->
                    selectedCategory = if (selectedCategory == cat) null else cat
                }
            )

            if (listState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("🎨", fontSize = 40.sp)
                }
            } else if (filteredItems.isEmpty()) {
                EmptyColoringState(modifier = Modifier.weight(1f))
            } else {
                LazyVerticalGrid(
                    columns             = GridCells.Fixed(2),
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement   = Arrangement.spacedBy(12.dp),
                    modifier            = Modifier.weight(1f)
                ) {
                    items(filteredItems, key = { it.drawing.id }) { item ->
                        val raceLocked = remember(item.drawing.id, daysOpenedCount) {
                            item.drawing.unlockRequirement != null &&
                                    UnlockUtils.isDrawingLocked(item.drawing.id, daysOpenedCount)
                        }
                        val fullyUnlocked = item.isUnlocked && !raceLocked

                        ColoringDrawingCard(
                            item        = item,
                            isLocked    = !fullyUnlocked,
                            onClick     = {
                                if (fullyUnlocked) onDrawingClick(item.drawing.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

// ── Header ────────────────────────────────────────────────────────────────
@Composable
private fun ColoringListHeader(onBack: () -> Unit, totalCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 52.dp, start = 20.dp, end = 20.dp, bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.Sombra)
                .clickWithSound(onClick = onBack)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text("← Atrás", fontSize = 13.sp, color = AppColors.ReversaSuave)
        }

        Column(
            modifier            = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text       = "🎨 Colorear",
                fontSize   = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = AppColors.Reversa
            )
            Text(
                text     = "$totalCount dibujos disponibles",
                fontSize = 11.sp,
                color    = AppColors.Eco
            )
        }
    }
}

// ── Filtro de categorías ──────────────────────────────────────────────────
@Composable
private fun CategoryFilterRow(
    selectedCategory:   ColoringCategory?,
    onCategorySelected: (ColoringCategory) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
    ) {
        items(ColoringCategory.entries) { category ->
            val isSelected = category == selectedCategory
            val bgColor by animateColorAsState(
                targetValue   = if (isSelected) AppColors.Maldicion.copy(alpha = 0.85f) else AppColors.Sombra,
                animationSpec = tween(200),
                label = "catBg"
            )
            val textColor by animateColorAsState(
                targetValue   = if (isSelected) Color.White else AppColors.Eco,
                animationSpec = tween(200),
                label = "catText"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickWithSound(onClick = { onCategorySelected(category) })
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text       = "${category.emoji} ${category.label}",
                    fontSize   = 11.sp,
                    color      = textColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

// ── Tarjeta de dibujo ─────────────────────────────────────────────────────
@Composable
private fun ColoringDrawingCard(
    item:     ColoringDrawingUiItem,
    isLocked: Boolean,
    onClick:  () -> Unit
) {
    val drawing = item.drawing

    val cardAnim = remember { Animatable(0.9f) }
    LaunchedEffect(drawing.id) {
        cardAnim.animateTo(1f, tween(300, easing = EaseOutBack))
    }

    Box(
        modifier = Modifier
            .scale(cardAnim.value)
            .fillMaxWidth()
            .aspectRatio(0.85f)
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.Sombra)
            .alpha(if (isLocked) 0.55f else 1f)
            .clickWithSound(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text     = if (isLocked) "🔒" else drawing.thumbnailEmoji,
                fontSize = 44.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text       = drawing.title,
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color      = AppColors.Reversa,
                textAlign  = TextAlign.Center,
                maxLines   = 2
            )

            Spacer(Modifier.height(8.dp))

            when {
                isLocked -> {
                    Text(
                        text     = "Bloqueado",
                        fontSize = 10.sp,
                        color    = AppColors.Eco
                    )
                }
                item.isCompleted -> {
                    StarsRow(stars = item.progress.starsEarned)
                }
                item.progressPercent > 0 -> {
                    ProgressPill(percent = item.progressPercent)
                }
                else -> {
                    Text(
                        text     = "Toca para empezar",
                        fontSize = 10.sp,
                        color    = AppColors.Eco.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StarsRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(3) { i ->
            Text(
                text  = if (i < stars) "⭐" else "☆",
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ProgressPill(percent: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AppColors.Maldicion.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text       = "$percent%",
            fontSize   = 10.sp,
            fontWeight = FontWeight.Bold,
            color      = AppColors.Tecnica
        )
    }
}

// ── Estado vacío ──────────────────────────────────────────────────────────
@Composable
private fun EmptyColoringState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.padding(32.dp)
        ) {
            Text("🎨", fontSize = 52.sp)
            Spacer(Modifier.height(14.dp))
            Text(
                text       = "Próximamente",
                fontSize   = 17.sp,
                fontWeight = FontWeight.Bold,
                color      = AppColors.Reversa,
                textAlign  = TextAlign.Center
            )
            Text(
                text      = "Nuevos dibujos para esta categoría",
                fontSize  = 13.sp,
                color     = AppColors.Eco,
                textAlign = TextAlign.Center,
                modifier  = Modifier.padding(top = 8.dp)
            )
        }
    }
}