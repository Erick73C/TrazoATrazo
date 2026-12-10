package com.example.trazoatrazo.presentation.coloring

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trazoatrazo.data.local.db.PixelArtDatabase
import com.example.trazoatrazo.data.local.repository.ColoringRepository
import com.example.trazoatrazo.domain.data.coloringCatalog
import com.example.trazoatrazo.domain.data.coloringCatalogById
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.trazoatrazo.domain.model.starsFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

// ── Estado de la lista/catálogo ────────────────────────────────────────────

/**
 * Envoltorio de un [ColoringDrawing] con su estado derivado, listo para
 * pintar una tarjeta en [com.example.trazoatrazo.presentation.coloring.ColoringListScreen]
 * sin que la UI tenga que cruzar catálogo + progreso por su cuenta.
 *
 * [isUnlocked] combina las dos formas de bloqueo que soporta el dibujo:
 * [ColoringDrawing.requiredPreviousId] (secuencial) y
 * [ColoringDrawing.unlockRequirement] (racha de uso, ya resuelto afuera
 * porque requiere `daysOpenedCount` del [com.example.trazoatrazo.presentation.usage.AppUsageViewModel]).
 */
@Immutable
data class ColoringDrawingUiItem(
    val drawing: ColoringDrawing,
    val progress: ColoringProgress,
    val isUnlocked: Boolean
) {
    val isCompleted: Boolean get() = progress.isCompleted
    val progressPercent: Int get() = progress.progressPercent(drawing.totalRegions)
}

data class ColoringListUiState(
    val items: List<ColoringDrawingUiItem> = emptyList(),
    val isLoading: Boolean = true
)

// ── Estado del editor ────────────────────────────────────────────────────

/**
 * Resultado del último toque del usuario sobre una región — consumido una
 * sola vez por la UI para disparar feedback visual (shake, flash, etc.) y
 * luego reseteado a `null`, mismo patrón que `unlockBannerMessage` en
 * `HomeScreen`.
 */
sealed class ColoringTapFeedback {
    data class Correct(val regionId: Int) : ColoringTapFeedback()
    data class Incorrect(val regionId: Int) : ColoringTapFeedback()
}

data class ColoringEditorUiState(
    val drawing: ColoringDrawing? = null,
    val progress: ColoringProgress = ColoringProgress(drawingId = ""),
    val selectedColorNumber: Int? = null,
    val showNumbers: Boolean = true,
    val hintActive: Boolean = false,
    val lastTapFeedback: ColoringTapFeedback? = null,
    val justCompleted: Boolean = false,
    val isLoading: Boolean = true
) {
    val totalRegions: Int get() = drawing?.totalRegions ?: 0
    val progressPercent: Int get() = progress.progressPercent(totalRegions)
}

// ── ViewModel ────────────────────────────────────────────────────────────

class ColoringViewModel(application: Application) : AndroidViewModel(application) {

    private var persistJob: Job? = null

    private fun persistProgress(progress: ColoringProgress, immediate: Boolean = false) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            if (!immediate) delay(400)
            repository.saveProgress(progress)
        }
    }

    private val repository = ColoringRepository(
        PixelArtDatabase.getInstance(application).coloringDrawingDao()
    )

    // ── Lista/catálogo ──────────────────────────────────────────────────────

    /**
     * Cruza [coloringCatalog] (estático) con el progreso persistido en Room
     * para armar la lista completa lista para UI. El bloqueo por
     * [ColoringDrawing.unlockRequirement] (racha) NO se resuelve aquí — se
     * aplica en la pantalla con `daysOpenedCount` del `AppUsageViewModel`
     * compartido, igual que ya hace `HomeScreen` con `drawingCatalog`.
     */
    val listState: StateFlow<ColoringListUiState> =
        repository.observeAllProgress()
            .combine(MutableStateFlow(coloringCatalog)) { progressMap, catalog ->
                val items = catalog.map { drawing ->
                    val progress =
                        progressMap[drawing.id] ?: ColoringProgress(drawingId = drawing.id)
                    val previousCompleted = drawing.requiredPreviousId
                        ?.let { progressMap[it]?.isCompleted == true }
                        ?: true
                    ColoringDrawingUiItem(
                        drawing = drawing,
                        progress = progress,
                        isUnlocked = previousCompleted // la racha se aplica después, en la UI
                    )
                }
                ColoringListUiState(items = items, isLoading = false)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = ColoringListUiState()
            )

    // ── Editor ───────────────────────────────────────────────────────────────

    private val _editorState = MutableStateFlow(ColoringEditorUiState())
    val editorState: StateFlow<ColoringEditorUiState> = _editorState.asStateFlow()

    /**
     * Carga un dibujo en el editor: busca su definición estática en el
     * catálogo y su progreso persistido, luego marca el inicio ([ColoringRepository.ensureStarted])
     * si es la primera vez que se abre.
     */
    fun loadDrawing(drawingId: String) {
        _editorState.value = ColoringEditorUiState(isLoading = true)
        val drawing = coloringCatalogById[drawingId] ?: run {
            _editorState.value = ColoringEditorUiState(isLoading = false); return
        }
        viewModelScope.launch {
            persistJob?.join()                       // espera el guardado pendiente
            repository.ensureStarted(drawingId)
            val progress = repository.getProgress(drawingId)
            _editorState.value =
                ColoringEditorUiState(drawing = drawing, progress = progress, isLoading = false)
        }
    }

    /** Cambia el color activo en la paleta — el usuario debe elegirlo antes de tocar regiones. */
    fun selectColor(number: Int) {
        _editorState.update { it.copy(selectedColorNumber = number, hintActive = false) }
    }

    /** Alterna mostrar/ocultar los números guía dentro del dibujo (👁️ / 🙈). */
    fun toggleShowNumbers() {
        _editorState.update { it.copy(showNumbers = !it.showNumbers) }
    }

    /**
     * Activa la pista (💡): resalta temporalmente las regiones que
     * corresponden al color seleccionado. La UI decide cuánto dura el
     * resaltado (ej. 2s) y llama [clearHint] al terminar — el ViewModel
     * solo guarda el flag, sin manejar el temporizador.
     */
    fun triggerHint() {
        if (_editorState.value.selectedColorNumber == null) return
        _editorState.update { it.copy(hintActive = true) }
    }

    fun clearHint() {
        _editorState.update { it.copy(hintActive = false) }
    }

    /** Limpia el feedback del último toque una vez que la UI ya reaccionó a él. */
    fun consumeTapFeedback() {
        _editorState.update { it.copy(lastTapFeedback = null) }
    }

    /** Limpia el flag de finalización una vez que la UI ya mostró la animación/diálogo. */
    fun consumeCompletion() {
        _editorState.update { it.copy(justCompleted = false) }
    }

    /**
     * El usuario toca una región del Canvas.
     *
     * - Si la región ya estaba coloreada, no hace nada (evita doble conteo
     *   de aciertos/errores por toques repetidos sobre zonas ya resueltas).
     * - Si no hay color seleccionado, no hace nada — la UI debe forzar la
     *   selección de un color antes de permitir tocar el lienzo.
     * - Compara [ColoringRegion.correctColorNumber] contra el color activo
     *   y delega en el [ColoringRepository] correspondiente.
     */
    fun onRegionTapped(regionId: Int, isDrag: Boolean = false) {
        val state = _editorState.value
        val drawing = state.drawing ?: return
        val selected = state.selectedColorNumber ?: return
        val current = state.progress

        if (regionId in current.coloredRegionIds) return
        val region = drawing.regions.firstOrNull { it.id == regionId } ?: return
        val now = System.currentTimeMillis()

        if (region.correctColorNumber == selected) {
            val colored = current.coloredRegionIds + regionId
            val correct = current.correctAttempts + 1
            val done = colored.size >= drawing.totalRegions
            val updated = current.copy(
                coloredRegionIds = colored,
                correctAttempts = correct,
                completedAt = if (done) now else current.completedAt,
                starsEarned = if (done)
                    starsFor(correct.toFloat() / (correct + current.incorrectAttempts))
                else current.starsEarned,
                updatedAt = now
            )
            _editorState.update {
                it.copy(
                    progress = updated,
                    lastTapFeedback = ColoringTapFeedback.Correct(regionId),
                    justCompleted = !current.isCompleted && updated.isCompleted
                )
            }
            persistProgress(updated, immediate = done)
        } else {
            if (isDrag) return          // arrastrar sobre otras celdas no penaliza
            val updated = current.copy(
                incorrectAttempts = current.incorrectAttempts + 1,
                updatedAt = now
            )
            _editorState.update {
                it.copy(
                    progress = updated,
                    lastTapFeedback = ColoringTapFeedback.Incorrect(regionId)
                )
            }
            persistProgress(updated)
        }
    }

    /** Reinicia el progreso del dibujo actual (borra Room y recarga en blanco). */
    fun resetCurrentDrawing() {
        val drawingId = _editorState.value.drawing?.id ?: return
        persistJob?.cancel()                         // evita que un guardado viejo reviva el progreso
        viewModelScope.launch {
            repository.resetProgress(drawingId)
            loadDrawing(drawingId)
        }
    }
}