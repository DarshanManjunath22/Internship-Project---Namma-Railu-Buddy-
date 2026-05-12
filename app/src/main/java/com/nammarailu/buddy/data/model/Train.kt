package com.nammarailu.buddy.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

enum class TrainType { LOCAL_PASSENGER, EXPRESS }

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")
}

@Entity(tableName = "trains")
@TypeConverters(StringListConverter::class)
data class Train(
    @PrimaryKey val number: String,          // e.g., "56264"
    val name: String,                        // e.g., "Kaveri Passenger"
    val type: String,                        // TrainType.name
    val sourceStation: String,               // station code
    val destinationStation: String,          // station code
    val routeStations: List<String>,         // ordered station codes
    val coachLayout: String = "STANDARD_LOCAL"
)
