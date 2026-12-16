package com.example.trazoatrazo.domain.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.personalizationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trazoatrazo_personalization"
)

private object PersonalizationKeys {
    val UNLOCKED_SKIN_IDS = stringSetPreferencesKey("unlocked_skin_ids")
    val SELECTED_SKIN_ID  = stringPreferencesKey("selected_skin_id")
}

/**
 * DataStore de personalización por recompensas: qué Super Temas
 * ([com.example.trazoatrazo.ui.skin.UiSkin]) están desbloqueados y cuál está
 * activo. Guarda ids (`UiSkin.id`), no el enum, para tolerar cambios futuros.
 */
class PersonalizationPreferences(private val context: Context) {

    fun getUnlockedSkinIdsFlow(): Flow<Set<String>> =
        context.personalizationDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[PersonalizationKeys.UNLOCKED_SKIN_IDS] ?: emptySet() }

    /** Id del skin activo; "default" si nunca se eligió ninguno. */
    fun getSelectedSkinIdFlow(): Flow<String> =
        context.personalizationDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[PersonalizationKeys.SELECTED_SKIN_ID] ?: "default" }

    /** Desbloquea [skinId]. Devuelve `true` solo si era nuevo (atómico). */
    suspend fun unlockSkin(skinId: String): Boolean {
        var isNew = false
        context.personalizationDataStore.edit { prefs ->
            val current = prefs[PersonalizationKeys.UNLOCKED_SKIN_IDS] ?: emptySet()
            if (skinId !in current) {
                prefs[PersonalizationKeys.UNLOCKED_SKIN_IDS] = current + skinId
                isNew = true
            }
        }
        return isNew
    }

    suspend fun selectSkin(skinId: String) {
        context.personalizationDataStore.edit { it[PersonalizationKeys.SELECTED_SKIN_ID] = skinId }
    }
}