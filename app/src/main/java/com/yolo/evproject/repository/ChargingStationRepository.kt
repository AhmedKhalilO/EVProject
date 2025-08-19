package com.yolo.evproject.repository

import com.yolo.evproject.api.RetrofitInstance.api

import com.yolo.evproject.dao.ChargingStation

class ChargingStationRepository {
    suspend fun fetchChargePoints(latitude: Double, longitude: Double): List<ChargingStation> {
        return api.getChargingStations(
            latitude = latitude,
            longitude = longitude
        )
    }

/*
    suspend fun fetchStationDetails(stationId: Int): Result<ChargingStation> {
        return try {
            val station = api.getChargingStationDetails(stationId)
            Result.success(station)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }*/

    suspend fun fetchStationDetails(stationId: Int): ChargingStation? {
        return try {
            val result = api.getStationDetails(stationId)
            result.firstOrNull() // car l’API renvoie une liste
        } catch (e: Exception) {
            null
        }
    }
}
