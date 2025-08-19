package com.yolo.evproject.dao

data class ChargingStation(
    val ID: Int,
    val UUID: String?,
    val AddressInfo: AddressInfo?,
    val DataProvider: DataProvider?,
    val OperatorInfo: OperatorInfo?,
    val UsageType: UsageType?,
    val StatusType: StatusType?,
    val Connections: List<Connection>?,
    val NumberOfPoints: Int?,
    val UsageCost: String?,
    val DateLastVerified: String?,
    val DateLastStatusUpdate: String?
)