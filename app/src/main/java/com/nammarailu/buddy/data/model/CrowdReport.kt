package com.nammarailu.buddy.data.model

import com.google.firebase.database.PropertyName

/**
 * Aggregated crowd report stored at /crowd_reports/<train_number>.
 *
 * `density_score` is a running weighted average of all reports for this train:
 *   LIGHT  -> 0.2
 *   MODERATE -> 0.5
 *   HEAVY -> 1.0
 *
 * Stored with snake_case keys for Firebase; mapped via @PropertyName.
 */
data class CrowdReport(
    @get:PropertyName("density_score") @set:PropertyName("density_score")
    var densityScore: Double = 0.0,

    @get:PropertyName("report_count") @set:PropertyName("report_count")
    var reportCount: Int = 0,

    @get:PropertyName("last_updated") @set:PropertyName("last_updated")
    var lastUpdated: Long = 0L
)

/** User-selectable crowd report level with its weight on the density scale. */
enum class CrowdLevel(val weight: Double, val label: String) {
    LIGHT(0.2, "Light"),
    MODERATE(0.5, "Moderate"),
    HEAVY(1.0, "Heavy")
}
