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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.trazoatrazo.domain.data.boxesCatalog
import com.example.trazoatrazo.domain.data.isBoxAvailable
import com.example.trazoatrazo.domain.model.colection.BoxDefinition
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.SkinnedSurface
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.theme.AppColors

/** Tienda: compra de cajas con monedas. Reutiliza [BoxViewModel], sin lógica propia. */
@Composable
fun ShopScreen(
    viewModel: BoxViewModel,
    onBack:    () -> Unit
) {
    val coinBalance  by viewModel.coinBalance.collectAsStateWithLifecycle()
    val boxInventory by viewModel.boxInventory.collectAsStateWithLifecycle()

    // Solo las cajas que se pueden comprar con monedas
    val shopBoxes = remember { boxesCatalog.filter { it.coinCost != null && isBoxAvailable(it) } }
    var message by remember { mutableStateOf<String?>(null) }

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
                    text = "Tienda",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Reversa,
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                )
                // Botón de prueba temporal para pruebas (+999 Monedas)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFD700))
                        .clickable {
                            viewModel.addDebugCoins(999)
                            message = "🪙 ¡Sumaste 999 monedas para pruebas!"
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+999 🪙", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A1A1A))
                }

                Spacer(Modifier.width(8.dp))
                //BORAR HASTA AQUI
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Dominio)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("🪙 $coinBalance", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.Reversa)
                }
            }

            // ── Mensaje de resultado de la última compra ────────────────────
            message?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    color = AppColors.Tecnica,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // ── Artículos ────────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shopBoxes, key = { it.id }) { box ->
                    ShopItemRow(
                        box         = box,
                        owned       = boxInventory[box.id] ?: 0,
                        coinBalance = coinBalance,
                        onBuy       = {
                            viewModel.purchaseBox(box.id) { ok ->
                                message = if (ok) "✅ Compraste ${box.name}. ¡Ya está en tus cajas!"
                                else "No tienes monedas suficientes."
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemRow(
    box:         BoxDefinition,
    owned:       Int,
    coinBalance: Int,
    onBuy:       () -> Unit
) {
    val cost      = box.coinCost ?: return
    val canAfford = coinBalance >= cost

    SkinnedSurface(modifier = Modifier.fillMaxWidth(), role = SkinRole.FEATURED) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(box.emoji, fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(box.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = skinText())
                Text(box.description, fontSize = 11.sp, color = skinMuted())
                Text("Tienes: $owned", fontSize = 11.sp, color = skinMuted(AppColors.ReversaSuave))
            }
            Box(
                modifier = Modifier
                    .alpha(if (canAfford) 1f else 0.4f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Maldicion)
                    .then(if (canAfford) Modifier.clickable(onClick = onBuy) else Modifier)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("🪙 $cost", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}