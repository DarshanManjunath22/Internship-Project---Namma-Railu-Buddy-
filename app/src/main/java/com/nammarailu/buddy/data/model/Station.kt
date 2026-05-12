package com.nammarailu.buddy.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stations")
data class Station(
    @PrimaryKey val code: String,       // e.g., "SBC"
    val name: String,                   // e.g., "KSR Bengaluru City Junction"
    val districtCode: String,
    val latitude: Double,
    val longitude: Double,
    val geofenceRadius: Float = 500f,
    val platformCount: Int = 4
)
