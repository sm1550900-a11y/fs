package com.parking.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object UsersTable : Table("users") {
    val id = uuid("id")
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = text("password_hash")
    val name = varchar("name", 120).nullable()
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}

object ParkingSpotsTable : Table("parking_spots") {
    val id = uuid("id")
    val title = varchar("title", 120)
    val latitude = double("latitude")
    val longitude = double("longitude")
    val pricePerHour = decimal("price_per_hour", 10, 2)
    val status = varchar("status", 20)
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object BookingsTable : Table("bookings") {
    val id = uuid("id")
    val userId = uuid("user_id").references(UsersTable.id)
    val parkingSpotId = uuid("parking_spot_id").references(ParkingSpotsTable.id)
    val startTime = timestamp("start_time")
    val endTime = timestamp("end_time")
    val totalPrice = decimal("total_price", 10, 2)
    val status = varchar("status", 20)
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}
