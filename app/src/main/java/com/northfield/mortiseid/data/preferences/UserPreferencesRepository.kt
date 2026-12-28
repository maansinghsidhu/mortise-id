package com.northfield.mortiseid.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.mortiseDataStore: DataStore<Preferences> by preferencesDataStore(name = "mortise_prefs")

data class UserPreferences(
    val dynamicColorEnabled: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val activeWalkthroughId: String = DEFAULT_WALKTHROUGH_ID,
    val defaultHourlyRateUsd: Double = 35.0,
) {
    companion object {
        const val DEFAULT_WALKTHROUGH_ID = "default-estate-walkthrough"
    }
}

class UserPreferencesRepository(
    private val context: Context,
) {
    private object Keys {
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val proPreview = booleanPreferencesKey("pro_preview_enabled")
        val activeWalkthrough = stringPreferencesKey("active_walkthrough_id")
        val hourlyRate = doublePreferencesKey("default_hourly_rate_usd")
    }

    val preferencesFlow: Flow<UserPreferences> = context.mortiseDataStore.data.map { prefs ->
        UserPreferences(
            dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
            proPreviewEnabled = prefs[Keys.proPreview] ?: false,
            activeWalkthroughId = prefs[Keys.activeWalkthrough] ?: UserPreferences.DEFAULT_WALKTHROUGH_ID,
            defaultHourlyRateUsd = prefs[Keys.hourlyRate] ?: 35.0,
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.mortiseDataStore.edit { it[Keys.dynamicColor] = enabled }
        }
    }

    suspend fun setProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.mortiseDataStore.edit { it[Keys.proPreview] = enabled }
        }
    }

    suspend fun setActiveWalkthrough(id: String) {
        withContext(Dispatchers.IO) {
            context.mortiseDataStore.edit { it[Keys.activeWalkthrough] = id }
        }
    }

    suspend fun setHourlyRate(rateUsd: Double) {
        withContext(Dispatchers.IO) {
            context.mortiseDataStore.edit { it[Keys.hourlyRate] = rateUsd.coerceIn(0.0, 250.0) }
        }
    }
}
