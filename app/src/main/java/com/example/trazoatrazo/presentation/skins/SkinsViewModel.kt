package com.example.trazoatrazo.presentation.skins

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trazoatrazo.domain.data.PersonalizationPreferences
import com.example.trazoatrazo.ui.skin.UiSkin
import com.example.trazoatrazo.ui.skin.isAlwaysUnlocked
import com.example.trazoatrazo.ui.skin.superThemes
import com.example.trazoatrazo.ui.skin.uiSkinFromId
import com.example.trazoatrazo.ui.skin.unlockHintFor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class SkinUiItem(
    val skin: UiSkin,
    val isUnlocked: Boolean,
    val isSelected: Boolean,
    val unlockHint: String        // "Llega al nivel 3 · Ilustrador", "Incluido", etc.
)

/**
 * Estado y selección de Super Temas. Instancia única compartida creada en
 * `AppNavigation`: [selectedSkin] se entrega a toda la app vía `LocalUiSkin`.
 *
 * El desbloqueo NO se hace aquí: lo entregan las recompensas de nivel/logro
 * (ver `AchievementsViewModel`), que escriben en [PersonalizationPreferences].
 */
class SkinsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PersonalizationPreferences(application)

    private val unlockedIds: StateFlow<Set<String>> = prefs.getUnlockedSkinIdsFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private fun isUnlocked(skin: UiSkin, unlocked: Set<String>) =
        isAlwaysUnlocked(skin) || skin.id in unlocked

    /**
     * Skin activo. Si el guardado no está desbloqueado (o su id ya no existe),
     * cae a DEFAULT, así nunca se muestra algo bloqueado.
     */
    val selectedSkin: StateFlow<UiSkin> = combine(
        prefs.getSelectedSkinIdFlow(),
        prefs.getUnlockedSkinIdsFlow()
    ) { id, unlocked ->
        uiSkinFromId(id).takeIf { isUnlocked(it, unlocked) } ?: UiSkin.DEFAULT
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiSkin.DEFAULT)

    /** Lista para la galería: cada Super Tema con su estado. */
    val items: StateFlow<List<SkinUiItem>> = combine(selectedSkin, unlockedIds) { selected, unlocked ->
        superThemes.map { skin ->
            SkinUiItem(
                skin       = skin,
                isUnlocked = isUnlocked(skin, unlocked),
                isSelected = skin == selected,
                unlockHint = unlockHintFor(skin)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Activa [skin] solo si está desbloqueado; si no, no hace nada. */
    fun selectSkin(skin: UiSkin) {
        if (!isUnlocked(skin, unlockedIds.value)) return
        viewModelScope.launch { prefs.selectSkin(skin.id) }
    }
}