package dev.dotscreen.callscreening.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "dotscreen_settings")

data class ScreeningSettings(
    val enabled: Boolean = true,
    val allowContacts: Boolean = true,
    val blockUnknown: Boolean = false,
    val blockHiddenNumber: Boolean = true,
    val silentlyBlock: Boolean = true,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ENABLED = booleanPreferencesKey("enabled")
        val ALLOW_CONTACTS = booleanPreferencesKey("allow_contacts")
        val BLOCK_UNKNOWN = booleanPreferencesKey("block_unknown")
        val BLOCK_HIDDEN = booleanPreferencesKey("block_hidden")
        val SILENT_BLOCK = booleanPreferencesKey("silent_block")
    }

    val settingsFlow: Flow<ScreeningSettings> = context.dataStore.data.map { prefs ->
        ScreeningSettings(
            enabled = prefs[Keys.ENABLED] ?: true,
            allowContacts = prefs[Keys.ALLOW_CONTACTS] ?: true,
            blockUnknown = prefs[Keys.BLOCK_UNKNOWN] ?: false,
            blockHiddenNumber = prefs[Keys.BLOCK_HIDDEN] ?: true,
            silentlyBlock = prefs[Keys.SILENT_BLOCK] ?: true,
        )
    }

    suspend fun setEnabled(value: Boolean) = context.dataStore.edit { it[Keys.ENABLED] = value }
    suspend fun setAllowContacts(value: Boolean) = context.dataStore.edit { it[Keys.ALLOW_CONTACTS] = value }
    suspend fun setBlockUnknown(value: Boolean) = context.dataStore.edit { it[Keys.BLOCK_UNKNOWN] = value }
    suspend fun setBlockHiddenNumber(value: Boolean) = context.dataStore.edit { it[Keys.BLOCK_HIDDEN] = value }
    suspend fun setSilentlyBlock(value: Boolean) = context.dataStore.edit { it[Keys.SILENT_BLOCK] = value }
}
