package io.github.pau1fitz.irishradio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favourites")

private val FAVOURITE_IDS = stringSetPreferencesKey("favourite_ids")

class FavouritesRepository(private val context: Context) {

    val favouriteIds: Flow<Set<String>> =
        context.dataStore.data.map { prefs -> prefs[FAVOURITE_IDS] ?: emptySet() }

    suspend fun toggle(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[FAVOURITE_IDS] ?: emptySet()
            prefs[FAVOURITE_IDS] = if (id in current) current - id else current + id
        }
    }
}
