package com.yolo.evproject.dao

data class Connection(
    val ID: Int?,
    val ConnectionType: ConnectionType?,
    val PowerKW: Double?,
    val CurrentType: CurrentType?,
    val Quantity: Int?,
    val Level: Level?
)