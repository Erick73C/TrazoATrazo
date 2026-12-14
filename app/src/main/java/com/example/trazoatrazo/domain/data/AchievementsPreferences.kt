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
    val UNLOCKED_IDS         = stringSetPreferencesKey("unlocked_achievement_ids")
    val LAST_REWARDED_LEVEL  = intPreferencesKey("last_rewarded_level")

    /** Un contador por métrica de evento: "counter_BOXES_OPENED", etc. */
    fun counter(metric: AchievementMetric) = intPreferencesKey("counter_${metric.name}")
}

/**
 * DataStore de logros y nivel de coleccionista.
 *
 * Guarda SOLO lo que no se puede derivar de otros datos:
 * - contadores de eventos (cajas abiertas, dibujos coloreados/guardados),
 * - ids de logros ya desbloqueados (y pagados),
 * - último nivel de coleccionista cuya recompensa ya se entregó.
 *
 * Las métricas derivables (figuras, estrellas, racha...) NO se guardan aquí:
 * se leen de Room / [AppUsagePreferences].
 */
class AchievementsPreferences(private val context: Context) {

    // ── Contadores de eventos ───────────────────────────────────────────────

    /** Contadores de todas las métricas de evento; las que nunca se incrementaron valen 0. */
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

    // ── Logros desbloqueados ────────────────────────────────────────────────

    fun getUnlockedIdsFlow(): Flow<Set<String>> =
        context.achievementsDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[AchievementKeys.UNLOCKED_IDS] ?: emptySet() }

    /**
     * Marca [id] como desbloqueado. Devuelve `true` SOLO si era nuevo:
     * la comprobación y la escritura ocurren dentro del mismo `edit`
     * (atómico), así que dos evaluaciones simultáneas no pagan dos veces
     * la misma recompensa.
     */
    suspend fun markUnlocked(id: String): Boolean {
        var isNew = false
        context.achievementsDataStore.edit { prefs ->
            val current = prefs[AchievementKeys.UNLOCKED_IDS] ?: emptySet()
            if (id !in current) {
                prefs[AchievementKeys.UNLOCKED_IDS] = current + id
                isNew = true
            }
        }
        return isNew
    }

    // ── Recompensas de nivel ────────────────────────────────────────────────

    /** Último nivel cuya recompensa ya se pagó. El nivel 1 no da premio, por eso el valor base es 1. */
    fun getLastRewardedLevelFlow(): Flow<Int> =
        context.achievementsDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[AchievementKeys.LAST_REWARDED_LEVEL] ?: 1 }

    /**
     * Registra que se va a pagar la recompensa de [level]. Devuelve `true`
     * solo si [level] es mayor que el último pagado (atómico). Si el usuario
     * sube varios niveles de golpe, se llama una vez por nivel, en orden.
     */
    suspend fun markLevelRewarded(level: Int): Boolean {
        var isNew = false
        context.achievementsDataStore.edit { prefs ->
            val last = prefs[AchievementKeys.LAST_REWARDED_LEVEL] ?: 1
            if (level > last) {
                prefs[AchievementKeys.LAST_REWARDED_LEVEL] = level
                isNew = true
            }
        }
        return isNew
    }
}