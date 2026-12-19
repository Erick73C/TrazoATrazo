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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.domain.data.boxesCatalogById
import com.example.trazoatrazo.domain.data.figuresCatalogById
import com.example.trazoatrazo.domain.model.AchievementReward
import com.example.trazoatrazo.ui.skin.uiSkinFromId
import com.example.trazoatrazo.ui.theme.AppColors
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.SkinnedSurface
import com.example.trazoatrazo.ui.skin.skinAccent
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.skinTrack

/** Logros + nivel de coleccionista. Sin lógica propia: todo viene de [AchievementsViewModel]. */
@Composable
fun AchievementsScreen(
    viewModel: AchievementsViewModel,
    onBack:    () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().background(AppColors.Vacio)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header ───────────────────────────────────────────────────────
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
                Text(
                    text = "Logros",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Reversa,
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                )
                Text(
                    text = "${state.claimedCount}/${state.achievements.size}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Tecnica
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ── Tarjeta de nivel ─────────────────────────────────────────
                item {
                    val c = state.collector
                    SkinnedSurface(modifier = Modifier.fillMaxWidth(), role = SkinRole.FEATURED) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.level.emoji, fontSize = 32.sp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Nivel ${c.level.level} · ${c.level.title}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = skinText()
                                    )
                                    Text("${c.xp} XP", fontSize = 11.sp, color = skinMuted())
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { c.progressFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = skinAccent(),
                                trackColor = skinTrack(AppColors.Vacio)
                            )
                            Spacer(Modifier.height(6.dp))
                            val next = c.nextLevel
                            Text(
                                text = if (next != null)
                                    "${c.xpIntoLevel}/${c.xpToNext} XP para ${next.emoji} ${next.title}" +
                                            rewardLabel(next.reward).let { if (it.isEmpty()) "" else "\nPremio: $it" }
                                else "¡Nivel máximo alcanzado!",
                                fontSize = 11.sp,
                                color = skinMuted(AppColors.ReversaSuave)
                            )
                            c.claimableLevels.firstOrNull()?.let { lvl ->
                                Spacer(Modifier.height(10.dp))
                                ClaimButton(
                                    text = "🎁 Reclamar nivel ${lvl.level} · ${rewardLabel(lvl.reward).ifEmpty { lvl.title }}",
                                    onClick = { viewModel.claimLevel(lvl.level) }
                                )
                            }
                        }
                    }
                }

                // Logros
                items(state.achievements, key = { it.definition.id }) { item ->
                    val def = item.definition

                    val pulse by rememberInfiniteTransition(label = "claimPulse").animateFloat(
                        initialValue = 0.35f, targetValue = 1f, label = "pulseAlpha",
                        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse)
                    )

                    SkinnedSurface(
                        modifier = Modifier.fillMaxWidth().alpha(if (item.isClaimed) 0.6f else 1f),
                        role = SkinRole.CONTAINER,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (item.isClaimable)
                                        Modifier.border(2.dp, Color(0xFFFFC857).copy(alpha = pulse), RoundedCornerShape(10.dp))
                                    else Modifier
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (item.status == AchievementStatus.LOCKED) "🔒" else def.emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = skinText())
                                Text(def.description, fontSize = 11.sp, color = skinMuted())
                                if (item.status == AchievementStatus.LOCKED) {
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { item.progressFraction },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = skinAccent(),
                                        trackColor = skinTrack(AppColors.Vacio)
                                    )
                                }
                                Text(
                                    text = "Premio: ${rewardLabel(def.reward)}",
                                    fontSize = 10.sp,
                                    color = skinMuted(AppColors.ReversaSuave),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                if (item.isClaimable) {
                                    Spacer(Modifier.height(8.dp))
                                    ClaimButton(text = "🎁 ¡Reclamar!", onClick = { viewModel.claimAchievement(def.id) })
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (item.status) {
                                    AchievementStatus.CLAIMED   -> "✅"
                                    AchievementStatus.CLAIMABLE -> "✨"
                                    AchievementStatus.LOCKED    -> "${item.shownCurrent}/${def.target}"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = skinAccent()
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Texto corto del premio, ej. "50 🪙 · 📦 Caja básica · Gato negro". */
private fun rewardLabel(r: AchievementReward): String = listOfNotNull(
    r.coins.takeIf { it > 0 }?.let { "$it 🪙" },
    r.boxId?.let { boxesCatalogById[it]?.let { b -> "${b.emoji} ${b.name}" } },
    r.figureId?.let { figuresCatalogById[it]?.name },
    r.themeId?.let { "🎭 ${uiSkinFromId(it).displayName}" }
).joinToString(" · ")


/** Botón dorado de "reclamar", visualmente distinto del resto de la UI. */
@Composable
private fun ClaimButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFFFC857))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B2A00))
    }
}