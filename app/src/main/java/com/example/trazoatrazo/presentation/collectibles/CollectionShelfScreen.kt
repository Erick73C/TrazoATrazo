package com.example.trazoatrazo.presentation.collectibles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.SkinnedSurface
import com.example.trazoatrazo.ui.skin.skinAccent
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.skinTrack
import com.example.trazoatrazo.domain.model.colection.CollectorLevel
import androidx.compose.ui.draw.alpha
import com.example.trazoatrazo.utils.EventCollectionResolver

import androidx.compose.ui.tooling.preview.Preview
import com.example.trazoatrazo.ui.theme.TrazoATrazoTheme

@Composable
fun CollectionShelfScreen(
    viewModel:            CollectionViewModel,
    collectorLevel: CollectorLevel,
    onBack:               () -> Unit,
    onCollectionClick:    (collectionId: String) -> Unit,
    hasClaimable: Boolean,
    onAchievementsClick:  () -> Unit
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header simple ──────────────────────────────────────────────
            CollectionShelfHeader(
                collectorLevel = collectorLevel,
                hasClaimable = hasClaimable,
                onBack = onBack,
                onAchievementsClick = onAchievementsClick
            )

            // ── Lista de colecciones ────────────────────────────────────────
            if (state.collections.isEmpty() && !state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aún no hay colecciones", color = AppColors.Eco, fontSize = 13.sp)
                }
            } else {
                // Temporada activa primero; las expiradas sin ninguna figura obtenida se ocultan.
                val visibleCollections = remember(state.collections) {
                    state.collections
                        .filter {
                            !it.collection.isTemporary ||
                                    EventCollectionResolver.isCollectionActive(it.collection.id) ||
                                    it.unlockedCount > 0
                        }
                        .sortedByDescending {
                            it.collection.isTemporary && EventCollectionResolver.isCollectionActive(it.collection.id)
                        }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleCollections, key = { it.collection.id }) { item ->
                        CollectionRow(
                            item    = item,
                            onClick = { onCollectionClick(item.collection.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionShelfHeader(
    collectorLevel: CollectorLevel,
    hasClaimable: Boolean,
    onBack: () -> Unit,
    onAchievementsClick: () -> Unit
) {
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
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text       = "Colecciones",
                fontSize   = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = AppColors.Reversa
            )
            Text(
                text       = "${collectorLevel.emoji} Nv.${collectorLevel.level} • ${collectorLevel.title}",
                fontSize   = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color      = AppColors.Eco
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.Dominio)
                .clickable { onAchievementsClick() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text       = if (hasClaimable) "🏆 Logros ●" else "🏆 Logros",
                fontSize   = 13.sp,
                fontWeight = FontWeight.Bold,
                color      = AppColors.Reversa
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun CollectionShelfHeaderPreview() {
    TrazoATrazoTheme {
        CollectionShelfHeader(
            collectorLevel = CollectorLevel(2, "Dibujante", "✏️", 50, com.example.trazoatrazo.domain.model.AchievementReward()),
            hasClaimable = true,
            onBack = {},
            onAchievementsClick = {}
        )
    }
}

@Composable
private fun CollectionRow(
    item:    CollectionUiItem,
    onClick: () -> Unit
) {
    val isTemporary = item.collection.isTemporary
    val daysLeft = remember(item.collection.id) {
        if (isTemporary) EventCollectionResolver.daysRemaining(item.collection.id) else null
    }
    val seasonLabel: String? = when {
        !isTemporary     -> null
        daysLeft == null -> "Finalizada"
        daysLeft == 0    -> "⏳ ¡Último día!"
        daysLeft == 1    -> "⏳ Queda 1 día"
        else             -> "⏳ Quedan $daysLeft días"
    }
    val expired = isTemporary && daysLeft == null

    SkinnedSurface(
        modifier = Modifier.fillMaxWidth().alpha(if (expired) 0.6f else 1f),
        role     = SkinRole.FEATURED,
        onClick  = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.collection.emoji, fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = item.collection.title,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = skinText()
                    )
                    Text(
                        text     = item.collection.franchise,
                        fontSize = 11.sp,
                        color    = skinMuted()
                    )

                    if (seasonLabel != null) {
                        Text(
                            text       = seasonLabel,
                            fontSize   = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color      = if (expired) skinMuted() else skinAccent()
                        )
                    }
                }
                Text(
                    text       = "${item.unlockedCount}/${item.totalCount}",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = skinAccent()
                )
            }

            Spacer(Modifier.height(10.dp))

            val progress = if (item.totalCount > 0) item.unlockedCount / item.totalCount.toFloat() else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color      = skinAccent(AppColors.Maldicion),
                trackColor = skinTrack()
            )
        }
    }
}