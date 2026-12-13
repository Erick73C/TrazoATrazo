package com.example.trazoatrazo.presentation.collectibles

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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.domain.data.boxesCatalog
import com.example.trazoatrazo.domain.model.colection.BoxDefinition
import com.example.trazoatrazo.ui.theme.AppColors

@Composable
fun BoxesInventoryScreen(
    viewModel:    BoxViewModel,
    onBack:       () -> Unit,
    onOpenBox:    (boxId: String) -> Unit,
    onShopClick:  () -> Unit
) {
    val coinBalance by viewModel.coinBalance.collectAsStateWithLifecycle()
    val boxInventory by viewModel.boxInventory.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Vacio)
    ) {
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
                    text       = "Cajas",
                    fontSize   = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AppColors.Reversa,
                    modifier   = Modifier.weight(1f).padding(start = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Maldicion)
                        .clickable { onShopClick() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("🛒 Tienda", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Dominio)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("🪙 $coinBalance", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                }
            }

            // ── Lista de cajas ───────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(boxesCatalog, key = { it.id }) { box ->
                    BoxRow(
                        box        = box,
                        owned      = boxInventory[box.id] ?: 0,
                        coinBalance = coinBalance,
                        viewModel  = viewModel,
                        onOpenBox  = { onOpenBox(box.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxRow(
    box: BoxDefinition,
    owned:       Int,
    coinBalance: Int,
    viewModel:   BoxViewModel,
    onOpenBox:   () -> Unit
) {
    var canClaimFree by remember(box.id) { mutableStateOf(false) }
    var isPurchasing by remember { mutableStateOf(false) }

    LaunchedEffect(box.id, owned) {
        canClaimFree = box.freeCooldownHours != null && viewModel.canClaimFreeBox(box.id)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Sombra)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(box.emoji, fontSize = 30.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(box.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Reversa)
                Text(box.description, fontSize = 11.sp, color = AppColors.Eco)
            }
            Text("×$owned", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.Tecnica)
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // Botón reclamar gratis
            if (box.freeCooldownHours != null) {
                Box(
                    modifier = Modifier
                        .alpha(if (canClaimFree) 1f else 0.4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Dominio)
                        .then(
                            if (canClaimFree) Modifier.clickable {
                                viewModel.claimFreeBox(box.id)
                                canClaimFree = false
                            } else Modifier
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (canClaimFree) "🎁 Reclamar gratis" else "⏳ En espera",
                        fontSize = 12.sp,
                        color = AppColors.Reversa
                    )
                }
            }

            // Botón comprar con monedas
            if (box.coinCost != null) {
                val canAfford = coinBalance >= box.coinCost
                Box(
                    modifier = Modifier
                        .alpha(if (canAfford && !isPurchasing) 1f else 0.4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Maldicion)
                        .then(
                            if (canAfford && !isPurchasing) Modifier.clickable {
                                isPurchasing = true
                                viewModel.purchaseBox(box.id) { isPurchasing = false }
                            } else Modifier
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text("🪙 ${box.coinCost}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                }
            }

            Spacer(Modifier.weight(1f))

            // Botón abrir (solo si hay al menos una)
            if (owned > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppColors.Tecnica)
                        .clickable(onClick = onOpenBox)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Abrir ▶", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                }
            }
        }
    }
}