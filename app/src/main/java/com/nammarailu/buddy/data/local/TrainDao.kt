package com.nammarailu.buddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammarailu.buddy.data.model.StationTrainCrossRef
import com.nammarailu.buddy.data.model.Train

@Dao
interface TrainDao {
    @Query("SELECT * FROM trains WHERE number = :number LIMIT 1")
    suspend fun findByNumber(number: String): Train?

    @Query(
        """
        SELECT t.* FROM trains t
        INNER JOIN station_train st ON st.trainNumber = t.number
        WHERE st.stationCode = :stationCode
        ORDER BY t.name ASC
        """
    )
    suspend fun getTrainsServingStation(stationCode: String): List<Train>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrains(items: List<Train>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStationTrain(items: List<StationTrainCrossRef>)
}
