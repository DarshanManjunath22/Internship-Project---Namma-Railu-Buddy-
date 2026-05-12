package com.nammarailu.buddy.data.model

import androidx.room.Entity

/** Maps a train to every station in its route so we can query "which trains serve SBC". */
@Entity(tableName = "station_train", primaryKeys = ["stationCode", "trainNumber"])
data class StationTrainCrossRef(
    val stationCode: String,
    val trainNumber: String
)
