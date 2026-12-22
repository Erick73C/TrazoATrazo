package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.data.local.repository.CollectionRepository
import com.example.trazoatrazo.domain.data.figuresCatalogById
import com.example.trazoatrazo.ui.theme.AppColors

/**
 * Diseño simple por ahora — el "shake" de la caja usa una sola animación
 * de escala en vez de las 8 fases de Canvas planeadas para la versión
 * pulida (ver roadmap). Esto ya deja el flujo funcional de punta a punta:
 * abrir → revelar → volver.
 */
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

    val shakeScale = remember { Animatable(1f) }
    LaunchedEffect(openingState) {
        if (openingState is BoxOpeningState.Opening) {
            repeat(3) {
                shakeScale.animateTo(1.12f, tween(180, easing = EaseInOutSine))
                shakeScale.animateTo(0.95f, tween(180, easing = EaseInOutSine))
            }
            shakeScale.animateTo(1f, tween(150))
        }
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.box.emoji,
                        fontSize = 72.sp,
                        modifier = Modifier.scale(shakeScale.value)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Abriendo...", color = AppColors.ReversaSuave, fontSize = 14.sp)
                }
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

@Composable
private fun RevealingContent(
    results:    List<CollectionRepository.ObtainResult>,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))

        Text(
            text = if (results.size == 1) "¡Obtuviste!" else "¡Obtuviste ${results.size} figuras!",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AppColors.Reversa,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        if (results.isEmpty()) {
            Text("No se pudo obtener ninguna figura.", color = AppColors.Eco, fontSize = 13.sp)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results) { result ->
                    ResultRow(result)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppColors.Maldicion)
                .clickable(onClick = onContinue)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Continuar", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ResultRow(result: CollectionRepository.ObtainResult) {
    val figure = figuresCatalogById[result.progress.figureId]
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Sombra)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⭐".repeat(result.progress.starLevel), fontSize = 14.sp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = figure?.name ?: result.progress.figureId,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Reversa
            )
            Text(
                text = when {
                    result.wasNewFigure -> "¡Nueva figura!"
                    result.justMastered -> "¡Maestría alcanzada!"
                    else -> "Duplicado"
                },
                fontSize = 11.sp,
                color = AppColors.Eco
            )
        }
    }
}