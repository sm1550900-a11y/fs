package com.parking.parking

import kotlinx.serialization.Serializable

@Serializable
data class ParkingSpotDto(
    val id: String,
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: String,
    val status: String
)
