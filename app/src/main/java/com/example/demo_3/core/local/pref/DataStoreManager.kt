package com.example.demo_3.core.local.pref

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
    }

    val unitSystem: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.UNIT_SYSTEM] ?: "metric"
        }

    suspend fun updateUnitSystem(unit: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.UNIT_SYSTEM] = unit
        }
    }
}
