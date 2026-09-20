package com.example.trazoatrazo.presentation.collectibles
import android.app.Application
import androidx.compose.runtime.Immutable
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


class CollectionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CollectionRepository(
        PixelArtDatabase.getInstance(application).figureInventoryDao()
    )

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

    // ── Ficha de figura (diálogo) ───────────────────────────────────────────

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