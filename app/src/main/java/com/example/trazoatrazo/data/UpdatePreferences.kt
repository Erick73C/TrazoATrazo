package com.example.trazoatrazo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.updateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trazoatrazo_update_preferences"
)

private object UpdatePrefKeys {
    val LAST_SEEN_VERSION = stringPreferencesKey("last_seen_version")
}

/**
 * Gestor de almacenamiento en DataStore para verificar la última versión
 * que el usuario ya ha abierto y leído sus notas de actualización.
 */
class UpdatePreferences(private val context: Context) {

    /**
     * Retorna un Flow con la última versión registrada que vio el usuario.
     */
    fun getLastSeenVersionFlow(): Flow<String?> =
        context.updateDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { prefs ->
                prefs[UpdatePrefKeys.LAST_SEEN_VERSION]
            }

    /**
     * Guarda la versión actual en DataStore indicando que el usuario ya leyó sus notas.
     */
    suspend fun saveLastSeenVersion(versionName: String) {
        context.updateDataStore.edit { prefs ->
            prefs[UpdatePrefKeys.LAST_SEEN_VERSION] = versionName
        }
    }
}
