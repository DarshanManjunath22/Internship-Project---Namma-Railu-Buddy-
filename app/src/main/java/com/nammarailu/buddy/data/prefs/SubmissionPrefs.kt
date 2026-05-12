package com.nammarailu.buddy.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nammarailu.buddy.data.model.CrowdLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Per-device record of which trains the user has already pinged / reported crowd for.
 * Used purely to suppress spam-incrementing Firebase counters from one device.
 *
 * Stored in a SEPARATE DataStore from UserPrefs so resetting onboarding does not
 * also wipe this submission history (and vice versa).
 */
private val Context.submissionDataStore by preferencesDataStore(name = "submission_prefs")

class SubmissionPrefs(private val ctx: Context) {

    private object Keys {
        /** train_numbers the user has already pinged from this device. */
        val PINGED_TRAINS = stringSetPreferencesKey("pinged_trains")
        /**
         * Crowd reports submitted from this device, encoded as
         *   "<trainNumber>=<LEVEL>;<trainNumber>=<LEVEL>;..."
         */
        val CROWD_REPORTS = stringPreferencesKey("crowd_reports")
    }

    val pingedTrains: Flow<Set<String>> = ctx.submissionDataStore.data.map {
        it[Keys.PINGED_TRAINS] ?: emptySet()
    }

    val crowdReports: Flow<Map<String, CrowdLevel>> = ctx.submissionDataStore.data.map {
        decode(it[Keys.CROWD_REPORTS])
    }

    suspend fun markPinged(trainNumber: String) {
        ctx.submissionDataStore.edit { p ->
            p[Keys.PINGED_TRAINS] = (p[Keys.PINGED_TRAINS] ?: emptySet()) + trainNumber
        }
    }

    suspend fun markCrowdReported(trainNumber: String, level: CrowdLevel) {
        ctx.submissionDataStore.edit { p ->
            val cur = decode(p[Keys.CROWD_REPORTS]).toMutableMap()
            cur[trainNumber] = level
            p[Keys.CROWD_REPORTS] = encode(cur)
        }
    }

    private fun encode(m: Map<String, CrowdLevel>): String =
        m.entries.joinToString(";") { (k, v) -> "$k=${v.name}" }

    private fun decode(raw: String?): Map<String, CrowdLevel> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(';').mapNotNull { entry ->
            val parts = entry.split('=', limit = 2)
            if (parts.size != 2) return@mapNotNull null
            val level = runCatching { CrowdLevel.valueOf(parts[1]) }.getOrNull()
                ?: return@mapNotNull null
            parts[0] to level
        }.toMap()
    }
}
