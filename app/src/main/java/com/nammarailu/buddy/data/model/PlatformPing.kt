package com.nammarailu.buddy.data.model

import com.google.firebase.database.PropertyName

/**
 * Simplified live platform-confirmation aggregate stored at
 *   /platform_pings/<train_number>
 *
 * Fields use snake_case in Firebase; @PropertyName maps them to camelCase Kotlin.
 * Var (not val) is required because the deserializer needs setters for @PropertyName.
 */
data class PlatformPing(
    @get:PropertyName("platform_number") @set:PropertyName("platform_number")
    var platformNumber: Int = 0,

    @get:PropertyName("ping_count") @set:PropertyName("ping_count")
    var pingCount: Int = 0,

    @get:PropertyName("last_pinged") @set:PropertyName("last_pinged")
    var lastPinged: Long = 0L
)
