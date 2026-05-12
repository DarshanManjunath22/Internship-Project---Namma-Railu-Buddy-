package com.nammarailu.buddy.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "districts")
data class District(
    @PrimaryKey val code: String,      // e.g., "BLR"
    val name: String,                  // e.g., "Bengaluru"
    val nameKn: String = ""            // Kannada name
)
