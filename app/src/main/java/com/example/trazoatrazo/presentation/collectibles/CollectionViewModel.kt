package com.example.trazoatrazo.presentation.collectibles
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trazoatrazo.data.local.db.PixelArtDatabase
import com.example.trazoatrazo.data.local.repository.CollectionRepository
import com.example.trazoatrazo.domain.data.collectionsCatalog
import com.example.trazoatrazo.domain.data.figuresByCollectionId
import com.example.trazoatrazo.domain.model.colection.FigureProgress
import com.example.trazoatrazo.domain.model.colection.FigureVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.trazoatrazo.data.AppUsagePreferences
import com.example.trazoatrazo.domain.data.figuresCatalogByDrawingId
import com.example.trazoatrazo.domain.model.colection.FigureDefinition

/** Aviso de figura recién otorgada por completar un dibujo. */
data class FigureGrantedEvent(
    val figure: FigureDefinition,
    val wasNew: Boolean,
    val starLevel: Int
)


class CollectionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CollectionRepository(
        PixelArtDatabase.getInstance(application).figureInventoryDao()
    )

    init {
        viewModelScope.launch { repository.syncVariantUnlocks() }
    }

    private val usagePrefs = AppUsagePreferences(application)

    private val _figureGranted = MutableStateFlow<FigureGrantedEvent?>(null)

    /** Figura recién otorgada pendiente de mostrar al usuario; null si no hay ninguna. */
    val figureGranted: StateFlow<FigureGrantedEvent?> = _figureGranted

    // ── Estantería (todas las colecciones) ─────────────────────────────────

    val listState: StateFlow<CollectionListUiState> =
        repository.observeAllProgress()
            .map { progressMap -> buildListState(progressMap) }
            .stateIn(
                scope   = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = CollectionListUiState()
            )

    private fun buildListState(progressMap: Map<String, FigureProgress>): CollectionListUiState {
        val collections = collectionsCatalog.map { collection ->
            val figures = (figuresByCollectionId[collection.id] ?: emptyList()).map { figure ->
                val key = figureKey(figure.id, FigureVariant.BASE.id)
                FigureUiItem(
                    figure   = figure,
                    progress = progressMap[key] ?: FigureProgress(figureId = figure.id)
                )
            }
            CollectionUiItem(collection = collection, figures = figures)
        }
        return CollectionListUiState(collections = collections, isLoading = false)
    }

    fun clearFigureGranted() { _figureGranted.value = null }

    // ── Ficha de figura (diálogo) ───────────────────────────────────────────
    /**
     * Otorga la figura ligada a [drawingId] la PRIMERA vez que el usuario
     * termina ese dibujo. Si el dibujo no tiene figura, o ya se otorgó, no hace nada.
     * Reutiliza `notifiedIds` con prefijo "figure_" para no duplicar el mecanismo.
     */
    fun grantFigureForDrawing(drawingId: String) {
        val figure = figuresCatalogByDrawingId[drawingId] ?: return
        viewModelScope.launch {
            val key = "figure_$drawingId"
            if (usagePrefs.isAlreadyNotified(key)) return@launch
            val result = repository.registerFigureObtained(figure.id)
            usagePrefs.markAsNotified(key)
            _figureGranted.value = FigureGrantedEvent(
                figure    = figure,
                wasNew    = result.wasNewFigure,
                starLevel = result.progress.starLevel
            )
        }
    }

    private val _selectedFigureKey = MutableStateFlow<String?>(null)

    /** Figura actualmente mostrada en [com.example.trazoatrazo.ui.components.FigureDetailDialog], o null si no hay ninguna abierta. */
    val selectedFigure: StateFlow<FigureUiItem?> =
        combine(_selectedFigureKey, listState) { key, state ->
            if (key == null) return@combine null
            state.collections
                .flatMap { it.figures }
                .firstOrNull { figureKey(it.figure.id, it.progress.variantId) == key }
        }.stateIn(
            scope   = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun selectFigure(figureId: String, variantId: String = FigureVariant.BASE.id) {
        _selectedFigureKey.value = figureKey(figureId, variantId)
    }

    fun clearSelection() {
        _selectedFigureKey.value = null
    }

    fun toggleFavorite(figureId: String, variantId: String = FigureVariant.BASE.id) {
        viewModelScope.launch { repository.toggleFavorite(figureId, variantId) }
    }

    private fun figureKey(figureId: String, variantId: String) = "$figureId:$variantId"
}