package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate as drawScopeRotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.data.local.repository.CollectionRepository
import com.example.trazoatrazo.domain.data.figuresCatalogById
import com.example.trazoatrazo.ui.theme.AppColors

@Composable
fun BoxOpeningScreen(
    boxId:     String,
    viewModel: BoxViewModel,
    onBack:    () -> Unit
) {
    val openingState by viewModel.openingState.collectAsStateWithLifecycle()

    LaunchedEffect(boxId) {
        viewModel.openBox(boxId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio),
        contentAlignment = Alignment.Center
    ) {
        when (val state = openingState) {
            is BoxOpeningState.Idle -> {
                Text("Preparando...", color = AppColors.Eco, fontSize = 13.sp)
            }

            is BoxOpeningState.Opening -> {
                BoxOpeningAnimationContent(state = state)
            }

            is BoxOpeningState.Revealing -> {
                RevealingContent(
                    results = state.results,
                    onContinue = {
                        viewModel.consumeOpeningResult()
                        onBack()
                    }
                )
            }
        }
    }
}

/** Animación principal de la apertura de la caja con rayos giratorios, sacudida y brillo */
@Composable
private fun BoxOpeningAnimationContent(state: BoxOpeningState.Opening) {
    val infiniteTransition = rememberInfiniteTransition(label = "BoxOpeningRays")
    val raysRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "raysRotation"
    )

    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlow"
    )

    val boxScale = remember { Animatable(0.4f) }
    val boxRotation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Fase 1: Entrada suave (drop scale)
        boxScale.animateTo(1.15f, tween(300, easing = EaseOutBack))
        boxScale.animateTo(1.0f, tween(150))

        // Fase 2: Sacudida intensa y acelerada
        repeat(4) { cycle ->
            val duration = (180 - cycle * 25).coerceAtLeast(80)
            val angle = 12f + cycle * 3f
            val scaleTarget = 1.08f + cycle * 0.05f

            boxRotation.animateTo(angle, tween(duration, easing = EaseInOutSine))
            boxScale.animateTo(scaleTarget, tween(duration, easing = EaseInOutSine))
            boxRotation.animateTo(-angle, tween(duration, easing = EaseInOutSine))
            boxScale.animateTo(0.95f, tween(duration, easing = EaseInOutSine))
        }

        // Fase 3: Explosión previa a la revelación
        boxRotation.animateTo(0f, tween(100))
        boxScale.animateTo(1.4f, tween(200, easing = EaseOutBack))
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Rayos de luz mística giratorios en el fondo
        RotatingRaysCanvas(
            rotationAngle = raysRotation,
            rayColor = Color(0xFFFFB800).copy(alpha = 0.12f)
        )

        // Resplandor de fondo detrás de la caja
        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(pulseGlow)
                .clip(CircleShape)
                .background(Color(0xFFFFB800).copy(alpha = 0.18f))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.box.emoji,
                fontSize = 90.sp,
                modifier = Modifier
                    .scale(boxScale.value)
                    .rotate(boxRotation.value)
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = "¡Abriendo ${state.box.name}!",
                color = AppColors.Reversa,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Revelando recompensas... ✨",
                color = AppColors.Eco,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Dibuja rayos de luz en abanico girando alrededor del centro */
@Composable
private fun RotatingRaysCanvas(
    rotationAngle: Float,
    rayColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = maxOf(size.width, size.height)
        val rayCount = 12
        val sweepAngle = 360f / (rayCount * 2)

        drawScopeRotate(rotationAngle, center) {
            for (i in 0 until rayCount) {
                val startAngle = i * (360f / rayCount)
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(
                            center.x - radius,
                            center.y - radius,
                            center.x + radius,
                            center.y + radius
                        ),
                        startAngleDegrees = startAngle,
                        sweepAngleDegrees = sweepAngle,
                        forceMoveTo = false
                    )
                    close()
                }
                drawPath(path, rayColor)
            }
        }
    }
}

@Composable
private fun RevealingContent(
    results:    List<CollectionRepository.ObtainResult>,
    onContinue: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
    }

    val hasVariantUnlocked = remember(results) { results.any { it.unlockedVariant != null } }
    val hasVariantMastered = remember(results) { results.any { it.variantJustMastered } }
    val hasFeedsVariant    = remember(results) { results.any { it.feedsVariant } }
    val hasNew             = remember(results) { results.any { it.wasNewFigure } }
    val hasMastered        = remember(results) { results.any { it.justMastered } }

    val headerTitle = when {
        hasVariantUnlocked -> "🌈 ¡VARIANTE DESBLOQUEADA! 🌈"
        hasVariantMastered -> "🌈 ¡MAESTRÍA RAINBOW! 🌈"
        hasNew             -> "✨ ¡NUEVA FIGURA! ✨"
        hasMastered        -> "👑 ¡MAESTRÍA ALCANZADA! 👑"
        hasFeedsVariant    -> "🌈 ¡MEJORA DE VARIANTE! 🌈"
        results.size == 1  -> "¡Obtuviste tu figura!"
        else               -> "¡Obtuviste ${results.size} figuras!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(44.dp))

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { -40 }, animationSpec = tween(400))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = headerTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Reversa,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Añadida a tu estantería de colección",
                    fontSize = 12.sp,
                    color = AppColors.Eco,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        if (results.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No se pudo obtener ninguna figura.", color = AppColors.Eco, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(results) { index, result ->
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(300, delayMillis = index * 150)) +
                                scaleIn(initialScale = 0.8f, animationSpec = tween(350, delayMillis = index * 150, easing = EaseOutBack))
                    ) {
                        ResultCard(result = result)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(400, delayMillis = 300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.Maldicion)
                    .clickable(onClick = onContinue)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "¡Genial! Continuar",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ResultCard(result: CollectionRepository.ObtainResult) {
    val figure = figuresCatalogById[result.progress.figureId]
    val rarityColor = figure?.rarity?.color ?: Color(0xFFFFD700)
    val isMastered = result.progress.isMastered

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.Sombra)
            .border(
                width = if (isMastered) 2.5.dp else 1.5.dp,
                color = if (isMastered) Color(0xFFFFD700) else rarityColor.copy(alpha = 0.6f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Previsualización de Imagen o Emoji de la Figura
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(rarityColor.copy(alpha = 0.2f))
                    .border(
                        width = if (isMastered) 2.5.dp else 1.5.dp,
                        color = if (isMastered) Color(0xFFFFD700) else rarityColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val imgRes = figure?.imageRes
                val emoji = figure?.iconEmoji ?: figure?.rarity?.emoji ?: "🎁"
                if (imgRes != null) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = figure.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Text(text = emoji, fontSize = 32.sp)
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = figure?.name ?: result.progress.figureId,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.Reversa
                    )

                    // Insignia de Estado (¡NUEVA!, ¡MAESTRÍA!, VARIANTE, DUPLICADO)
                    val statusText = when {
                        result.unlockedVariant != null -> "✨ ¡Maestría! Variante 🌈 Rainbow desbloqueada"
                        result.variantJustMastered     -> "🌈 ¡Maestría Rainbow!"
                        result.feedsVariant            -> "🌈 Rainbow +1⭐"
                        result.wasNewFigure            -> "¡Nueva figura!"
                        result.justMastered            -> "¡Maestría alcanzada!"
                        else                           -> "Duplicado"
                    }
                    val statusBg = when {
                        result.unlockedVariant != null -> Color(0xFFFFD700)
                        result.variantJustMastered     -> Color(0xFFFFD700)
                        result.feedsVariant            -> Color(0xFFAB47BC)
                        result.wasNewFigure            -> Color(0xFF00C853)
                        result.justMastered            -> Color(0xFFFFD700)
                        else                           -> AppColors.Dominio
                    }
                    val statusColor = when {
                        result.unlockedVariant != null -> Color(0xFF1A1A1A)
                        result.variantJustMastered     -> Color(0xFF1A1A1A)
                        result.feedsVariant            -> Color.White
                        result.wasNewFigure            -> Color.White
                        result.justMastered            -> Color(0xFF1A1A1A)
                        else                           -> AppColors.Reversa
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = figure?.franchise ?: "Trazo a Trazo",
                    fontSize = 11.sp,
                    color = AppColors.Eco
                )

                Spacer(Modifier.height(6.dp))

                StarRatingBar(
                    starLevel = result.progress.starLevel,
                    starSize = 13.sp,
                    isUnlocked = true
                )
            }
        }
    }
}
