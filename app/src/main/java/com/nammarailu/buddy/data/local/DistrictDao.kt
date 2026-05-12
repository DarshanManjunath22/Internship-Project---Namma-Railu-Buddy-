package com.nammarailu.buddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammarailu.buddy.data.model.District
import kotlinx.coroutines.flow.Flow

@Dao
interface DistrictDao {
    @Query("SELECT * FROM districts ORDER BY name ASC")
    fun observeAll(): Flow<List<District>>

    @Query("SELECT * FROM districts WHERE code = :code LIMIT 1")
    suspend fun findByCode(code: String): District?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<District>)

    @Query("SELECT COUNT(*) FROM districts")
    suspend fun count(): Int
}
