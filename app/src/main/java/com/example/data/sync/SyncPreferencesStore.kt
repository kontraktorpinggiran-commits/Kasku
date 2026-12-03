package com.example.data.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.syncDataStore: DataStore<Preferences> by preferencesDataStore(name = "kasku_sync_prefs")

class SyncPreferencesStore(private val context: Context) {

    private object Keys {
        val LINKED_FILE_URI = stringPreferencesKey("linked_file_uri")
        val LINKED_FILE_NAME = stringPreferencesKey("linked_file_name")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
    }

    val preferencesFlow: Flow<SyncPreferencesState> = context.syncDataStore.data.map { prefs ->
        SyncPreferencesState(
            linkedFileUri = prefs[Keys.LINKED_FILE_URI],
            linkedFileName = prefs[Keys.LINKED_FILE_NAME],
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT],
            autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: true,
            hideBalances = prefs[Keys.HIDE_BALANCES] ?: false
        )
    }

    suspend fun saveLinkedFile(uri: String, fileName: String) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.LINKED_FILE_URI] = uri
            prefs[Keys.LINKED_FILE_NAME] = fileName
        }
    }

    suspend fun clearLinkedFile() {
        context.syncDataStore.edit { prefs ->
            prefs.remove(Keys.LINKED_FILE_URI)
            prefs.remove(Keys.LINKED_FILE_NAME)
        }
    }

    suspend fun updateLastSyncedAt(timestamp: Long) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_AT] = timestamp
        }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.AUTO_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setHideBalances(hidden: Boolean) {
        context.syncDataStore.edit { prefs ->
            prefs[Keys.HIDE_BALANCES] = hidden
        }
    }
}
