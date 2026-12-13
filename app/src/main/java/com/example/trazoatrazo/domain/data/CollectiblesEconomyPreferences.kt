package com.example.trazoatrazo.domain.data

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.collectiblesEconomyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trazoatrazo_collectibles_economy"
)

private object EconomyKeys {
    val COIN_BALANCE  = intPreferencesKey("coin_balance")
    val BOX_INVENTORY = stringPreferencesKey("box_inventory")        // "boxId:count,boxId:count"
    val FREE_CLAIMS   = stringPreferencesKey("free_claim_timestamps") // "boxId:millis,boxId:millis"
}

private const val ENTRY_SEP = ','
private const val KEY_SEP   = ':'

/**
 * DataStore de la economía de coleccionables: saldo de monedas, inventario
 * de cajas sin abrir y últimos reclamos de cajas gratuitas por tiempo.
 *
 * Mismo patrón que [AppUsagePreferences]: contadores simples viven en
 * DataStore, no en Room — el inventario de FIGURAS sí vive en Room
 * ([com.example.trazoatrazo.data.local.repository.CollectionRepository])
 * porque ahí sí hay forma relacional (figura + variante + estrellas).
 */
class CollectiblesEconomyPreferences(private val context: Context) {

    // ── Monedas ──────────────────────────────────────────────────────────────

    fun getCoinBalanceFlow(): Flow<Int> =
        context.collectiblesEconomyDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[EconomyKeys.COIN_BALANCE] ?: 0 }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.collectiblesEconomyDataStore.edit { prefs ->
            val current = prefs[EconomyKeys.COIN_BALANCE] ?: 0
            prefs[EconomyKeys.COIN_BALANCE] = current + amount
        }
    }

    /** Descuenta [amount] si hay saldo suficiente. Devuelve false sin modificar nada si no alcanza. */
    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.collectiblesEconomyDataStore.edit { prefs ->
            val current = prefs[EconomyKeys.COIN_BALANCE] ?: 0
            if (current >= amount) {
                prefs[EconomyKeys.COIN_BALANCE] = current - amount
                success = true
            }
        }
        return success
    }

    // ── Inventario de cajas ─────────────────────────────────────────────────

    fun getBoxInventoryFlow(): Flow<Map<String, Int>> =
        context.collectiblesEconomyDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> decodeIntMap(prefs[EconomyKeys.BOX_INVENTORY] ?: "") }

    suspend fun addBox(boxId: String, count: Int = 1) {
        if (count <= 0) return
        context.collectiblesEconomyDataStore.edit { prefs ->
            val current = decodeIntMap(prefs[EconomyKeys.BOX_INVENTORY] ?: "")
            val updated = current.toMutableMap().apply {
                this[boxId] = (this[boxId] ?: 0) + count
            }
            prefs[EconomyKeys.BOX_INVENTORY] = encodeIntMap(updated)
        }
    }

    /** Consume una unidad de [boxId] si hay al menos una disponible. Devuelve false si no había. */
    suspend fun consumeBox(boxId: String): Boolean {
        var success = false
        context.collectiblesEconomyDataStore.edit { prefs ->
            val current = decodeIntMap(prefs[EconomyKeys.BOX_INVENTORY] ?: "")
            val owned = current[boxId] ?: 0
            if (owned > 0) {
                val updated = current.toMutableMap().apply {
                    val remaining = owned - 1
                    if (remaining <= 0) remove(boxId) else this[boxId] = remaining
                }
                prefs[EconomyKeys.BOX_INVENTORY] = encodeIntMap(updated)
                success = true
            }
        }
        return success
    }

    // ── Cajas gratuitas por tiempo ──────────────────────────────────────────

    fun getFreeClaimsFlow(): Flow<Map<String, Long>> =
        context.collectiblesEconomyDataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> decodeLongMap(prefs[EconomyKeys.FREE_CLAIMS] ?: "") }

    /** Registra el reclamo de ahora mismo para [boxId] y entrega una unidad al inventario. */
    suspend fun claimFreeBox(boxId: String) {
        context.collectiblesEconomyDataStore.edit { prefs ->
            val claims = decodeLongMap(prefs[EconomyKeys.FREE_CLAIMS] ?: "").toMutableMap()
            claims[boxId] = System.currentTimeMillis()
            prefs[EconomyKeys.FREE_CLAIMS] = encodeLongMap(claims)

            val boxes = decodeIntMap(prefs[EconomyKeys.BOX_INVENTORY] ?: "").toMutableMap()
            boxes[boxId] = (boxes[boxId] ?: 0) + 1
            prefs[EconomyKeys.BOX_INVENTORY] = encodeIntMap(boxes)
        }
    }

    /**
     * true si ya pasaron [cooldownHours] desde el último reclamo de [boxId]
     * (o si nunca se reclamó). Misma protección contra reloj manipulado que
     * [AppUsagePreferences.registerAppOpenToday]: si el timestamp guardado
     * queda en el futuro respecto a ahora, se trata como disponible.
     */
    suspend fun canClaimFreeBox(boxId: String, cooldownHours: Int): Boolean {
        val lastClaim = getFreeClaimsFlow().first()[boxId] ?: return true
        val now = System.currentTimeMillis()
        if (now < lastClaim) return true
        val cooldownMillis = cooldownHours * 60 * 60 * 1000L
        return now - lastClaim >= cooldownMillis
    }

    // ── Codificación CSV simple (mismo criterio que PixelArtworkPreferences) ─

    private fun encodeIntMap(map: Map<String, Int>): String =
        map.entries.joinToString(ENTRY_SEP.toString()) { "${it.key}$KEY_SEP${it.value}" }

    private fun decodeIntMap(raw: String): Map<String, Int> =
        if (raw.isBlank()) emptyMap()
        else raw.split(ENTRY_SEP).mapNotNull { entry ->
            val parts = entry.split(KEY_SEP)
            if (parts.size != 2) null
            else parts[1].toIntOrNull()?.let { parts[0] to it }
        }.toMap()

    private fun encodeLongMap(map: Map<String, Long>): String =
        map.entries.joinToString(ENTRY_SEP.toString()) { "${it.key}$KEY_SEP${it.value}" }

    private fun decodeLongMap(raw: String): Map<String, Long> =
        if (raw.isBlank()) emptyMap()
        else raw.split(ENTRY_SEP).mapNotNull { entry ->
            val parts = entry.split(KEY_SEP)
            if (parts.size != 2) null
            else parts[1].toLongOrNull()?.let { parts[0] to it }
        }.toMap()
}