package com.example.trazoatrazo.presentation.collectibles

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trazoatrazo.data.local.db.PixelArtDatabase
import com.example.trazoatrazo.data.local.repository.CollectionRepository
import com.example.trazoatrazo.domain.data.AchievementsPreferences
import com.example.trazoatrazo.domain.data.CollectiblesEconomyPreferences
import com.example.trazoatrazo.domain.data.boxesCatalogById
import com.example.trazoatrazo.domain.data.drawFigureFor
import com.example.trazoatrazo.domain.data.drawRarity
import com.example.trazoatrazo.domain.model.AchievementMetric
import com.example.trazoatrazo.domain.model.colection.BoxDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.trazoatrazo.domain.data.isBoxAvailable

// ── Estado de la apertura ──────────────────────────────────────────────────

sealed class BoxOpeningState {
    data object Idle : BoxOpeningState()
    data class Opening(val box: BoxDefinition) : BoxOpeningState()
    data class Revealing(
        val box:     BoxDefinition,
        val results: List<CollectionRepository.ObtainResult>
    ) : BoxOpeningState()
}

/**
 * Maneja la economía de coleccionables (monedas + inventario de cajas) y la
 * apertura en sí — delega en [CollectionRepository.registerFigureObtained]
 * para que la regla de estrellas/duplicados viva en un solo lugar, igual
 * que ya hace [CollectionViewModel] para la estantería.
 */
class BoxViewModel(application: Application) : AndroidViewModel(application) {

    private val economyPrefs = CollectiblesEconomyPreferences(application)

    private val achievementsPrefs = AchievementsPreferences(application)
    private val collectionRepository = CollectionRepository(
        PixelArtDatabase.getInstance(application).figureInventoryDao()
    )

    val coinBalance: StateFlow<Int> = economyPrefs.getCoinBalanceFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val boxInventory: StateFlow<Map<String, Int>> = economyPrefs.getBoxInventoryFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _openingState = MutableStateFlow<BoxOpeningState>(BoxOpeningState.Idle)
    val openingState: StateFlow<BoxOpeningState> = _openingState.asStateFlow()


    // ── Cajas gratuitas ──────────────────────────────────────────────────────

    /** true si [boxId] (según su [BoxDefinition.freeCooldownHours]) ya se puede reclamar de nuevo. */
    suspend fun canClaimFreeBox(boxId: String): Boolean {
        val box = boxesCatalogById[boxId] ?: return false
        val cooldown = box.freeCooldownHours ?: return false
        return economyPrefs.canClaimFreeBox(boxId, cooldown)
    }

    fun claimFreeBox(boxId: String) {
        viewModelScope.launch { economyPrefs.claimFreeBox(boxId) }
    }

    /** Función de prueba temporal: agrega monedas para testing. */
    fun addDebugCoins(amount: Int = 999) {
        viewModelScope.launch { economyPrefs.addCoins(amount) }
    }

    // ── Compra con monedas ───────────────────────────────────────────────────

    /** Descuenta el costo de [boxId] y la agrega al inventario. [onResult] recibe false si no alcanzó el saldo. */
    fun purchaseBox(boxId: String, onResult: (Boolean) -> Unit = {}) {
        val box = boxesCatalogById[boxId] ?: return onResult(false)
        if (!isBoxAvailable(box)) return onResult(false)
        val cost = box.coinCost ?: return onResult(false)
        viewModelScope.launch {
            val success = economyPrefs.spendCoins(cost)
            if (success) economyPrefs.addBox(boxId)
            onResult(success)
        }
    }

    // ── Apertura ─────────────────────────────────────────────────────────────

    /**
     * Consume una unidad de [boxId] del inventario, sortea sus figuras según
     * [BoxDefinition.rarityWeights] y las otorga vía [CollectionRepository].
     * No hace nada si no queda ninguna caja de ese tipo.
     */
    fun openBox(boxId: String) {
        val box = boxesCatalogById[boxId] ?: return
        viewModelScope.launch {
            val consumed = economyPrefs.consumeBox(boxId)
            if (!consumed) return@launch

            achievementsPrefs.increment(AchievementMetric.BOXES_OPENED)

            _openingState.value = BoxOpeningState.Opening(box)
            kotlinx.coroutines.delay(2000)

            val results = (0 until box.figuresPerOpening).mapNotNull {
                val rarity = drawRarity(box)
                val figure = drawFigureFor(rarity, box.seasonalCollectionId) ?: return@mapNotNull null
                collectionRepository.registerFigureObtained(figure.id)
            }

            _openingState.value = BoxOpeningState.Revealing(box, results)
        }
    }

    /** Cierra la pantalla de resultados y vuelve a [BoxOpeningState.Idle]. */
    fun consumeOpeningResult() {
        _openingState.value = BoxOpeningState.Idle
    }
}