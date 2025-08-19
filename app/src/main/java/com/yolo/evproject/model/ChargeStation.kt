package com.yolo.evproject.model

import com.google.gson.annotations.SerializedName


class ChargeStation {
    @SerializedName("ID")
    private val id: String? = null

    @SerializedName("AddressInfo")
    private val addressInfo: AddressInfo? = null

    @SerializedName("NumberOfPoints")
    private val numberOfPoints = 0

    // Getters et setters
    class AddressInfo {
        @SerializedName("Title")
        private val title: String? = null

        @SerializedName("Latitude")
        private val latitude = 0.0

        @SerializedName("Longitude")
        private val longitude = 0.0

        @SerializedName("Distance")
        private val distance = 0.0 // Getters et setters
    }
}