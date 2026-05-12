package com.nammarailu.buddy.data.model

import com.google.firebase.database.PropertyName

/**
 * Live platform info pulled from Firebase RTDB.
 * Firebase stores snake_case keys; @PropertyName maps them to camelCase Kotlin fields.
 * Fields are var (not val) because Firebase's reflection-based deserializer needs setters
 * when @PropertyName is applied.
 */
data class PlatformInfo(
    @get:PropertyName("train_number") @set:PropertyName("train_number")
    var trainNumber: String = "",

    @get:PropertyName("train_name") @set:PropertyName("train_name")
    var trainName: String = "",

    @get:PropertyName("source") @set:PropertyName("source")
    var source: String = "",

    @get:PropertyName("destination") @set:PropertyName("destination")
    var destination: String = "",

    @get:PropertyName("scheduled_arrival") @set:PropertyName("scheduled_arrival")
    var scheduledArrival: String = "",

    @get:PropertyName("expected_arrival") @set:PropertyName("expected_arrival")
    var expectedArrival: String = "",

    @get:PropertyName("platform_number") @set:PropertyName("platform_number")
    var platformNumber: Int = 0,

    @get:PropertyName("platform_confirmations") @set:PropertyName("platform_confirmations")
    var platformConfirmations: Int = 0,

    @get:PropertyName("general_coach_position") @set:PropertyName("general_coach_position")
    var generalCoachPosition: String = "FRONT",

    @get:PropertyName("ladies_coach_position") @set:PropertyName("ladies_coach_position")
    var ladiesCoachPosition: String = "MIDDLE",

    @get:PropertyName("handicapped_coach_position") @set:PropertyName("handicapped_coach_position")
    var handicappedCoachPosition: String = "MIDDLE",

    @get:PropertyName("luggage_position") @set:PropertyName("luggage_position")
    var luggagePosition: String = "REAR",

    @get:PropertyName("crowd_level") @set:PropertyName("crowd_level")
    var crowdLevel: String = "UNKNOWN", // LIGHT / MODERATE / HEAVY

    @get:PropertyName("last_updated") @set:PropertyName("last_updated")
    var lastUpdated: Long = 0L
)
