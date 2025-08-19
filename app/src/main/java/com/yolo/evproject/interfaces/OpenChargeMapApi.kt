package com.yolo.evproject.interfaces

import com.yolo.evproject.dao.ChargingStation
import com.yolo.evproject.model.ChargeStation
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface OpenChargeMapApi {
    @GET("poi/")
    suspend fun getChargingStations(
        @Query("output") output: String = "json",
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("distance") distance: Int = 10,
        @Query("distanceunit") distanceUnit: String = "KM",
        @Query("maxresults") maxResults: Int = 20,
    ): List<ChargingStation>

    @GET("poi/{id}")
    suspend fun getStationDetails(
        @Path("id") stationId: Int
    ): List<ChargingStation>
}