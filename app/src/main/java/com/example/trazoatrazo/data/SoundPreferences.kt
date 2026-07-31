package com.example.trazoatrazo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.trazoatrazo.audio.SoundType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// ── DataStore (extensión a nivel de archivo — no puede estar dentro de clase) ─
private val Context.soundDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trazoatrazo_sound_preferences"
)

// ── Keys ──────────────────────────────────────────────────────────────────────
private object SoundPrefKeys {
    val SOUNDS_ENABLED = booleanPreferencesKey("sounds_enabled")
    val VOLUME = intPreferencesKey("sound_volume")
    val SELECTED_SOUND_TYPE = stringPreferencesKey("selected_sound_type")
}

/**
 * SoundPreferences gestiona la persistencia de configuraciones de sonido usando DataStore.
 *
 * Maneja:
 * - soundsEnabled: Boolean → Activar/desactivar sonidos globales.
 * - volume: Int (0-100) → Nivel de volumen.
 * - selectedSoundType: String → Tipo de sonido seleccionado.
 *
 * Todos los métodos devuelven Flow<> para reactividad en Compose.
 *
 * Ejemplo:
 * ```
 * val soundPrefs = SoundPreferences(context)
 * soundPrefs.getSoundsEnabledFlow().collect { enabled ->
 *     println("Sonidos: $enabled")
 * }
 * soundPrefs.saveVolume(75)
 * ```
 *
 * @author Erick Omar Pérez González
 */
class SoundPreferences(private val context: Context) {

    // ── Flow Reactivo: Sonidos Activados ──────────────────────────────────────
    /**
     * Retorna un Flow que emite `true` si los sonidos están habilitados.
     * Valor por defecto: `true`
     */
    fun getSoundsEnabledFlow(): Flow<Boolean> =
        context.soundDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { prefs ->
                prefs[SoundPrefKeys.SOUNDS_ENABLED] ?: true  // Default: habilitado
            }

    // ── Flow Reactivo: Volumen ────────────────────────────────────────────────
    /**
     * Retorna un Flow que emite el volumen (0-100).
     * Valor por defecto: `100`
     */
    fun getVolumeFlow(): Flow<Int> =
        context.soundDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { prefs ->
                val vol = prefs[SoundPrefKeys.VOLUME] ?: 100
                vol.coerceIn(0, 100)  // Asegurar rango [0, 100]
            }

    // ── Flow Reactivo: Tipo de Sonido Seleccionado ────────────────────────────
    /**
     * Retorna un Flow que emite el tipo de sonido seleccionado.
     * Valor por defecto: `SoundType.SYSTEM`
     */
    fun getSelectedSoundTypeFlow(): Flow<SoundType> =
        context.soundDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { prefs ->
                val savedType = prefs[SoundPrefKeys.SELECTED_SOUND_TYPE]
                if (savedType != null) {
                    try { SoundType.valueOf(savedType) }
                    catch (e: IllegalArgumentException) { SoundType.SYSTEM }
                } else {
                    SoundType.SYSTEM  // Default: sonido del sistema
                }
            }

    // ── Guardar: Sonidos Activados ────────────────────────────────────────────
    /**
     * Guarda si los sonidos están habilitados o no.
     *
     * @param enabled `true` para activar, `false` para desactivar.
     */
    suspend fun saveSoundsEnabled(enabled: Boolean) {
        try {
            context.soundDataStore.edit { prefs ->
                prefs[SoundPrefKeys.SOUNDS_ENABLED] = enabled
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    // ── Guardar: Volumen ──────────────────────────────────────────────────────
    /**
     * Guarda el nivel de volumen (0-100).
     *
     * @param volume Valor entre 0 y 100. Se coercerá automáticamente.
     */
    suspend fun saveVolume(volume: Int) {
        try {
            val clampedVolume = volume.coerceIn(0, 100)
            context.soundDataStore.edit { prefs ->
                prefs[SoundPrefKeys.VOLUME] = clampedVolume
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    // ── Guardar: Tipo de Sonido ───────────────────────────────────────────────
    /**
     * Guarda el tipo de sonido seleccionado.
     *
     * @param soundType Tipo de sonido (SYSTEM, MINECRAFT_CLICK, etc.)
     */
    suspend fun saveSoundType(soundType: SoundType) {
        try {
            context.soundDataStore.edit { prefs ->
                prefs[SoundPrefKeys.SELECTED_SOUND_TYPE] = soundType.name
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    // ── Método auxiliar: Reset a valores por defecto ──────────────────────────
    /**
     * Reinicia todas las preferencias de sonido a sus valores por defecto.
     */
    suspend fun resetToDefaults() {
        try {
            context.soundDataStore.edit { prefs ->
                prefs[SoundPrefKeys.SOUNDS_ENABLED] = true
                prefs[SoundPrefKeys.VOLUME] = 100
                prefs[SoundPrefKeys.SELECTED_SOUND_TYPE] = SoundType.SYSTEM.name
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}