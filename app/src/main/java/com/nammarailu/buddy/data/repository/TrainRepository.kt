package com.nammarailu.buddy.data.repository

import com.nammarailu.buddy.data.local.AppDatabase
import com.nammarailu.buddy.data.local.SeedData
import com.nammarailu.buddy.data.model.District
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.model.Train
import kotlinx.coroutines.flow.Flow

class TrainRepository(private val db: AppDatabase) {

    suspend fun seedIfEmpty() {
        if (db.districtDao().count() == 0) {
            db.districtDao().insertAll(SeedData.districts)
            db.stationDao().insertAll(SeedData.stations)
            db.trainDao().insertTrains(SeedData.trains)
            db.trainDao().insertStationTrain(SeedData.buildCrossRefs())
        }
    }

    fun observeDistricts(): Flow<List<District>> = db.districtDao().observeAll()

    suspend fun stationsForDistrict(districtCode: String): List<Station> =
        db.stationDao().getByDistrict(districtCode)

    suspend fun trainsForStation(stationCode: String): List<Train> =
        db.trainDao().getTrainsServingStation(stationCode)

    suspend fun station(code: String): Station? = db.stationDao().findByCode(code)
    suspend fun stations(codes: List<String>): List<Station> = db.stationDao().findByCodes(codes)
    suspend fun train(number: String): Train? = db.trainDao().findByNumber(number)
}
