package com.parking.booking

import kotlinx.serialization.Serializable

@Serializable
data class CreateBookingRequest(
    val userId: String,
    val parkingSpotId: String,
    val startTime: String,
    val endTime: String
)

@Serializable
data class BookingDto(
    val id: String,
    val userId: String,
    val parkingSpotId: String,
    val startTime: String,
    val endTime: String,
    val totalPrice: String,
    val status: String
)
