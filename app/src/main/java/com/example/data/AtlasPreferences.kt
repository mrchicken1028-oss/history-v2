package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.atlasDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ol_map_atlas_prefs"
)

data class UserStudyPreferences(
    val bookmarkedIds: Set<String> = emptySet(),
    val strictExaminerMode: Boolean = false,
    val hintsEnabled: Boolean = true,
    val showLabelsOnAtlas: Boolean = true
)

class AtlasPreferencesRepository(private val context: Context) {

    private object Keys {
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_location_ids")
        val STRICT_MODE = booleanPreferencesKey("strict_examiner_mode")
        val HINTS_ENABLED = booleanPreferencesKey("hints_enabled")
        val SHOW_LABELS = booleanPreferencesKey("show_labels_on_atlas")
    }

    val preferencesFlow: Flow<UserStudyPreferences> = context.atlasDataStore.data.map { prefs ->
        UserStudyPreferences(
            bookmarkedIds = prefs[Keys.BOOKMARKED_IDS] ?: emptySet(),
            strictExaminerMode = prefs[Keys.STRICT_MODE] ?: false,
            hintsEnabled = prefs[Keys.HINTS_ENABLED] ?: true,
            showLabelsOnAtlas = prefs[Keys.SHOW_LABELS] ?: true
        )
    }

    suspend fun toggleBookmark(locationId: String) {
        context.atlasDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            prefs[Keys.BOOKMARKED_IDS] = if (locationId in current) {
                current - locationId
            } else {
                current + locationId
            }
        }
    }

    suspend fun setStrictMode(enabled: Boolean) {
        context.atlasDataStore.edit { prefs ->
            prefs[Keys.STRICT_MODE] = enabled
        }
    }

    suspend fun setHintsEnabled(enabled: Boolean) {
        context.atlasDataStore.edit { prefs ->
            prefs[Keys.HINTS_ENABLED] = enabled
        }
    }

    suspend fun setShowLabels(enabled: Boolean) {
        context.atlasDataStore.edit { prefs ->
            prefs[Keys.SHOW_LABELS] = enabled
        }
    }
}
