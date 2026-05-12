package com.nammarailu.buddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammarailu.buddy.data.model.Station

@Dao
interface StationDao {
    @Query("SELECT * FROM stations WHERE districtCode = :districtCode ORDER BY name ASC")
    suspend fun getByDistrict(districtCode: String): List<Station>

    @Query("SELECT * FROM stations WHERE code = :code LIMIT 1")
    suspend fun findByCode(code: String): Station?

    @Query("SELECT * FROM stations WHERE code IN (:codes)")
    suspend fun findByCodes(codes: List<String>): List<Station>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Station>)
}
