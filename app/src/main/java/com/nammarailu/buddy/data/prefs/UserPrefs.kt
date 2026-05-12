package com.nammarailu.buddy.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPrefs(private val ctx: Context) {
    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val DISTRICT = stringPreferencesKey("district_code")
        val HOME_STATION = stringPreferencesKey("home_station")
        val ACTIVE_TRAIN = stringPreferencesKey("active_train")
        val DESTINATION = stringPreferencesKey("destination_station")
    }

    data class Snapshot(
        val onboarded: Boolean,
        val districtCode: String?,
        val homeStation: String?,
        val activeTrain: String?,
        val destination: String?
    )

    val snapshot: Flow<Snapshot> = ctx.dataStore.data.map { p ->
        Snapshot(
            onboarded = p[Keys.ONBOARDED] ?: false,
            districtCode = p[Keys.DISTRICT],
            homeStation = p[Keys.HOME_STATION],
            activeTrain = p[Keys.ACTIVE_TRAIN],
            destination = p[Keys.DESTINATION]
        )
    }

    suspend fun saveSelection(
        districtCode: String? = null,
        homeStation: String? = null,
        activeTrain: String? = null,
        destination: String? = null,
        onboarded: Boolean? = null
    ) {
        ctx.dataStore.edit { p ->
            districtCode?.let { p[Keys.DISTRICT] = it }
            homeStation?.let { p[Keys.HOME_STATION] = it }
            activeTrain?.let { p[Keys.ACTIVE_TRAIN] = it }
            destination?.let { p[Keys.DESTINATION] = it }
            onboarded?.let { p[Keys.ONBOARDED] = it }
        }
    }

    /** Wipe all onboarding/selection state. Used by dev reset & logout. */
    suspend fun clearAll() {
        ctx.dataStore.edit { it.clear() }
    }
}
