package com.example.trazoatrazo.presentation.coloring

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.domain.model.ColoringCategory
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringRenderMode
import com.example.trazoatrazo.presentation.usage.AppUsageViewModel
import com.example.trazoatrazo.ui.theme.AppColors
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.trazoatrazo.domain.model.displayTitle
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import com.example.trazoatrazo.ui.skin.LocalUiSkin
import com.example.trazoatrazo.ui.skin.UiSkin
import com.example.trazoatrazo.ui.skin.SkinAwareSurface
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinAccent

/**
 * Pantalla de catálogo de "Dibujos para colorear" rediseñada.
 * Ahora muestra una vista previa real del dibujo en cada tarjeta y usa
 * una estética más llamativa y lúdica.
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

    var lockedMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lockedMessage) {
        if (lockedMessage != null) { delay(2600.milliseconds); lockedMessage = null }
    }

// Solo categorías que tienen dibujos (SHAPES está vacía)
    val visibleCategories = remember(listState.items) {
        ColoringCategory.entries.filter { c -> listState.items.any { it.drawing.category == c } }
    }

// A medias primero · sin empezar · completados · bloqueados (el orden dentro de cada grupo se mantiene)
    val sortedItems = remember(filteredItems, daysOpenedCount) {
        filteredItems.sortedBy { item ->
            val req = item.drawing.unlockRequirement
            val locked = !item.isUnlocked || (req != null && daysOpenedCount < req.requiredDaysOpened)
            when {
                locked                        -> 3
                item.progressPercent in 1..99 -> 0
                item.isCompleted              -> 2
                else                          -> 1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
        // Decoración de fondo sutil
        BackgroundDecorations()

        Column(modifier = Modifier.fillMaxSize()) {
            ColoringListHeader(onBack = onBack, totalCount = listState.items.size)

            CategoryFilterRow(
                selectedCategory = selectedCategory,
                categories = visibleCategories,
                onCategorySelected = { cat ->
                    selectedCategory = if (selectedCategory == cat) null else cat
                }
            )

            if (listState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingState()
                }
            } else if (filteredItems.isEmpty()) {
                EmptyColoringState(modifier = Modifier.weight(1f))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 32.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(sortedItems, key = { it.drawing.id }) { item ->
                        val raceLocked = remember(item.drawing.id, daysOpenedCount) {
                            val req = item.drawing.unlockRequirement
                            req != null && daysOpenedCount < req.requiredDaysOpened
                        }
                        val fullyUnlocked = item.isUnlocked && !raceLocked

                        ColoringDrawingCard(
                            item = item,
                            isLocked = !fullyUnlocked,
                            onClick = {
                                if (fullyUnlocked) onDrawingClick(item.drawing.id)
                                else lockedMessage = if (!item.isUnlocked) {
                                    "🔒 Completa el dibujo anterior para desbloquear este"
                                } else {
                                    val req  = item.drawing.unlockRequirement!!
                                    val left = req.requiredDaysOpened - daysOpenedCount
                                    "${req.lockedMessage} (faltan $left ${if (left == 1) "día" else "días"})"
                                }
                            }
                        )
                    }
                }
            }
        }

        lockedMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(msg, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

// ── Componentes de UI ─────────────────────────────────────────────────────

@Composable
private fun BackgroundDecorations() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val color = AppColors.Eco.copy(alpha = 0.05f)
        drawCircle(color = color, radius = 120.dp.toPx(), center = Offset(0f, 150.dp.toPx()))
        drawCircle(
            color = color,
            radius = 180.dp.toPx(),
            center = Offset(size.width, 450.dp.toPx())
        )
        drawCircle(
            color = color,
            radius = 90.dp.toPx(),
            center = Offset(size.width * 0.15f, size.height * 0.85f)
        )
    }
}

@Composable
private fun LoadingState() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    Text("🎨", fontSize = 48.sp, modifier = Modifier.scale(scale))
}

@Composable
private fun ColoringListHeader(onBack: () -> Unit, totalCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(42.dp)
                .clip(CircleShape)
                .background(AppColors.Sombra)
                .clickWithSound(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text("←", fontSize = 20.sp, color = AppColors.Reversa, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ESTUDIO DE ARTE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.Tecnica,
                letterSpacing = 2.sp
            )
            Text(
                text = "Colorear",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.Reversa
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.Maldicion.copy(alpha = 0.1f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$totalCount",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Maldicion
            )
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: ColoringCategory?,
    categories: List<ColoringCategory>,
    onCategorySelected: (ColoringCategory) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            val accentColor = getCategoryAccent(category)

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else AppColors.Sombra.copy(alpha = 0.7f),
                label = "catBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else AppColors.Eco,
                label = "catText"
            )
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.05f else 1f,
                label = "catScale"
            )

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .clickWithSound(onClick = { onCategorySelected(category) })
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = category.emoji, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = category.label,
                        fontSize = 12.sp,
                        color = textColor,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ColoringDrawingCard(
    item: ColoringDrawingUiItem,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    val drawing = item.drawing
    val cardAnim = remember { Animatable(0.9f) }
    LaunchedEffect(drawing.id) {
        cardAnim.animateTo(1f, tween(350, easing = EaseOutBack))
    }

    val backgroundColor = getCategoryBg(drawing.category).copy(alpha = 0.15f)
    val accentColor = getCategoryAccent(drawing.category)
    val skinned = LocalUiSkin.current != UiSkin.DEFAULT
    val shownAccent = if (skinned) skinAccent(accentColor) else accentColor

    SkinAwareSurface(
        modifier = Modifier
            .scale(cardAnim.value)
            .fillMaxWidth()
            .aspectRatio(0.82f),
        role = SkinRole.CONTAINER,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
        defaultLook = { mod, inner ->
            Box(
                modifier = mod
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppColors.Sombra)
                    .clickWithSound(onClick = onClick)
            ) {
                // Fondo con gradiente sutil (solo look original)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(backgroundColor, Color.Transparent)))
                )
                inner()
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Vista previa del dibujo — Contenedor con fondo blanco fijo (papel)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                ColoringDrawingPreview(
                    drawing = drawing,
                    coloredIds = item.progress.coloredRegionIds,
                    isLocked = isLocked,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )

                if (isLocked) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔒", fontSize = 14.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = drawing.displayTitle(item.progress),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isLocked) skinMuted(AppColors.Eco) else skinText(AppColors.Reversa),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(Modifier.height(6.dp))

            when {
                isLocked -> Text(
                    text = "Bloqueado",
                    fontSize = 10.sp,
                    color = skinMuted(AppColors.Eco),
                    fontWeight = FontWeight.Medium
                )
                item.progressPercent in 1..99 -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProgressPill(percent = item.progressPercent, accentColor = shownAccent)
                        Text(
                            text = "▶ CONTINUAR",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                item.progress.bestStars > 0 -> StarsRow(stars = item.progress.bestStars)
                else -> Text(
                    text = "¡A COLOR!",
                    fontSize = 9.sp,
                    color = accentColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ColoringDrawingPreview(
    drawing: ColoringDrawing,
    coloredIds: Set<Int>,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    val silhouette = Color(0xFFEDEDED)
    val lockedGray = Color(0xFFD9D9D9)

    fun colorOf(regionId: Int, number: Int): Color = when {
        isLocked -> lockedGray
        regionId in coloredIds -> drawing.palette.colorFor(number) ?: silhouette
        else -> silhouette
    }

    val bitmap = remember(drawing.id, coloredIds, isLocked) {
        if (drawing.renderMode != ColoringRenderMode.PIXEL_GRID || drawing.gridWidth <= 0) null
        else {
            val bmp = ImageBitmap(drawing.gridWidth, drawing.gridHeight)
            val canvas = androidx.compose.ui.graphics.Canvas(bmp)
            val paint = androidx.compose.ui.graphics.Paint()
            drawing.regions.forEach { r ->
                paint.color = colorOf(r.id, r.correctColorNumber)
                canvas.drawRect(
                    r.cellCol.toFloat(), r.cellRow.toFloat(),
                    r.cellCol + 1f, r.cellRow + 1f, paint
                )
            }
            bmp
        }
    }

    Canvas(modifier = modifier) {
        if (bitmap != null) {
            val cell = minOf(size.width / drawing.gridWidth, size.height / drawing.gridHeight)
            val w = (cell * drawing.gridWidth).toInt()
            val h = (cell * drawing.gridHeight).toInt()
            drawImage(
                image = bitmap,
                dstOffset = IntOffset(
                    ((size.width - w) / 2f).toInt(),
                    ((size.height - h) / 2f).toInt()
                ),
                dstSize = IntSize(w, h),
                filterQuality = FilterQuality.None
            )
        } else {
            drawing.regions.forEach { region ->
                val path = Path().apply {
                    region.outline.forEachIndexed { i, o ->
                        if (i == 0) moveTo(o.x * size.width, o.y * size.height)
                        else lineTo(o.x * size.width, o.y * size.height)
                    }
                    close()
                }
                drawPath(path, color = colorOf(region.id, region.correctColorNumber))
                drawPath(
                    path,
                    color = Color(0xFF333333).copy(alpha = 0.2f),
                    style = Stroke(1.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun StarsRow(stars: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(3) { i ->
            Text(
                text = "⭐",
                fontSize = 12.sp,
                modifier = Modifier.alpha(if (i < stars) 1f else 0.2f)
            )
        }
    }
}

@Composable
private fun ProgressPill(percent: Int, accentColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "$percent%",
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor
        )
    }
}

@Composable
private fun EmptyColoringState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text("🎨", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "¡Muy pronto!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Reversa,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Estamos preparando nuevos dibujos mágicos para ti.",
                fontSize = 14.sp,
                color = AppColors.Eco,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────

private fun getCategoryAccent(category: ColoringCategory): Color = when (category) {
    ColoringCategory.FLOWERS -> AppColors.FlowersAccent
    ColoringCategory.ANIMALS -> AppColors.AnimalsAccent
    ColoringCategory.NATURE -> AppColors.SpringAccent
    ColoringCategory.OBJECTS -> AppColors.WinterAccent
    ColoringCategory.SHAPES -> AppColors.CartoonsAccent
    ColoringCategory.CHARACTERS -> AppColors.CartoonsAccent
}

private fun getCategoryBg(category: ColoringCategory): Color = when (category) {
    ColoringCategory.FLOWERS -> AppColors.FlowersBg
    ColoringCategory.ANIMALS -> AppColors.AnimalsBg
    ColoringCategory.NATURE -> AppColors.SpringBg
    ColoringCategory.OBJECTS -> AppColors.WinterBg
    ColoringCategory.SHAPES -> AppColors.CartoonsBg
    ColoringCategory.CHARACTERS -> AppColors.CartoonsBg
}

