package com.example.trazoatrazo.domain.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.trazoatrazo.domain.model.AchievementMetric
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.achievementsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trazoatrazo_achievements"
)

private object AchievementKeys {
    // Claves "claimed_*": las antiguas ("unlocked_achievement_ids",
    // "last_rewarded_level") quedan sin uso a propósito = reinicio de recompensas.
    val CLAIMED_ACHIEVEMENT_IDS = stringSetPreferencesKey("claimed_achievement_ids")
    val CLAIMED_LEVELS          = stringSetPreferencesKey("claimed_levels")

    /** Un contador por métrica de evento: "counter_BOXES_OPENED", etc. */
    fun counter(metric: AchievementMetric) = intPreferencesKey("counter_${metric.name}")
}

/**
 * DataStore de logros y nivel de coleccionista.
 *
 * Guarda SOLO lo que no se puede derivar de otros datos:
 * - contadores de eventos (cajas abiertas, dibujos coloreados/guardados),
 * - ids de logros cuya recompensa ya fue RECLAMADA por el usuario,
 * - niveles de coleccionista cuya recompensa ya fue reclamada.
 *
 * Las métricas derivables (figuras, estrellas, racha...) NO se guardan aquí.
 */
class AchievementsPreferences(private val context: Context) {

    // ── Contadores de eventos ───────────────────────────────────────────────

    fun getCountersFlow(): Flow<Map<AchievementMetric, Int>> =
        context.achievementsDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs ->
                AchievementMetric.entries.associateWith { prefs[AchievementKeys.counter(it)] ?: 0 }
            }

    suspend fun increment(metric: AchievementMetric, by: Int = 1) {
        if (by <= 0) return
        context.achievementsDataStore.edit { prefs ->
            val key = AchievementKeys.counter(metric)
            prefs[key] = (prefs[key] ?: 0) + by
        }
    }

    // ── Logros reclamados ───────────────────────────────────────────────────

    fun getClaimedIdsFlow(): Flow<Set<String>> =
        context.achievementsDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[AchievementKeys.CLAIMED_ACHIEVEMENT_IDS] ?: emptySet() }

    /**
     * Marca [id] como reclamado. Devuelve `true` SOLO si era nuevo: la
     * comprobación y la escritura van en el mismo `edit` (atómico), así que
     * un doble toque no paga dos veces.
     */
    suspend fun markClaimed(id: String): Boolean {
        var isNew = false
        context.achievementsDataStore.edit { prefs ->
            val current = prefs[AchievementKeys.CLAIMED_ACHIEVEMENT_IDS] ?: emptySet()
            if (id !in current) {
                prefs[AchievementKeys.CLAIMED_ACHIEVEMENT_IDS] = current + id
                isNew = true
            }
        }
        return isNew
    }

    // ── Niveles reclamados ──────────────────────────────────────────────────

    fun getClaimedLevelsFlow(): Flow<Set<Int>> =
        context.achievementsDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs ->
                (prefs[AchievementKeys.CLAIMED_LEVELS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
            }

    /** Igual que [markClaimed], para la recompensa de un nivel. */
    suspend fun markLevelClaimed(level: Int): Boolean {
        var isNew = false
        context.achievementsDataStore.edit { prefs ->
            val current = prefs[AchievementKeys.CLAIMED_LEVELS] ?: emptySet()
            if (level.toString() !in current) {
                prefs[AchievementKeys.CLAIMED_LEVELS] = current + level.toString()
                isNew = true
            }
        }
        return isNew
    }
}