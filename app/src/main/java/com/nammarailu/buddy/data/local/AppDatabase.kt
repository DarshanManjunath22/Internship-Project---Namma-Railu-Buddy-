package com.nammarailu.buddy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nammarailu.buddy.data.model.District
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.model.StationTrainCrossRef
import com.nammarailu.buddy.data.model.StringListConverter
import com.nammarailu.buddy.data.model.Train

@Database(
    entities = [District::class, Station::class, Train::class, StationTrainCrossRef::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun districtDao(): DistrictDao
    abstract fun stationDao(): StationDao
    abstract fun trainDao(): TrainDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_railu.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
