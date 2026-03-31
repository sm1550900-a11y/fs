package com.parking.booking

import com.parking.common.ApiException
import com.parking.db.BookingsTable
import com.parking.db.ParkingSpotsTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.UUID

class BookingService {
    fun create(request: CreateBookingRequest): BookingDto = transaction {
        val spotId = UUID.fromString(request.parkingSpotId)
        val userId = UUID.fromString(request.userId)
        val start = Instant.parse(request.startTime)
        val end = Instant.parse(request.endTime)

        if (!end.isAfter(start)) throw ApiException("End time must be after start time")

        val hasOverlap = BookingsTable.selectAll().where {
            (BookingsTable.parkingSpotId eq spotId) and
                (BookingsTable.status eq "ACTIVE") and
                (
                    ((BookingsTable.startTime lessEq start) and (BookingsTable.endTime greater start)) or
                        ((BookingsTable.startTime less end) and (BookingsTable.endTime greaterEq end)) or
                        ((BookingsTable.startTime greaterEq start) and (BookingsTable.endTime lessEq end))
                    )
        }.any()

        if (hasOverlap) throw ApiException("Parking spot already booked in selected interval")

        val pricePerHour = ParkingSpotsTable.selectAll().where { ParkingSpotsTable.id eq spotId }
            .singleOrNull()?.get(ParkingSpotsTable.pricePerHour)
            ?: throw ApiException("Parking spot not found")

        val hours = Duration.between(start, end).toMinutes().toBigDecimal().divide(BigDecimal(60))
        val total = pricePerHour.multiply(hours)

        val id = UUID.randomUUID()
        BookingsTable.insert {
            it[BookingsTable.id] = id
            it[BookingsTable.userId] = userId
            it[parkingSpotId] = spotId
            it[startTime] = start
            it[endTime] = end
            it[totalPrice] = total
            it[status] = "ACTIVE"
            it[createdAt] = Instant.now()
        }

        getById(id) ?: throw ApiException("Booking create failed")
    }

    fun my(userId: String): List<BookingDto> = transaction {
        BookingsTable.selectAll().where { BookingsTable.userId eq UUID.fromString(userId) }
            .map(::toDto)
    }

    fun cancel(bookingId: String) {
        transaction {
            val deleted = BookingsTable.deleteWhere { BookingsTable.id eq UUID.fromString(bookingId) }
            if (deleted == 0) throw ApiException("Booking not found")
        }
    }

    private fun getById(id: UUID): BookingDto? {
        return BookingsTable.selectAll().where { BookingsTable.id eq id }.singleOrNull()?.let(::toDto)
    }

    private fun toDto(row: ResultRow) = BookingDto(
        id = row[BookingsTable.id].toString(),
        userId = row[BookingsTable.userId].toString(),
        parkingSpotId = row[BookingsTable.parkingSpotId].toString(),
        startTime = row[BookingsTable.startTime].toString(),
        endTime = row[BookingsTable.endTime].toString(),
        totalPrice = row[BookingsTable.totalPrice].toPlainString(),
        status = row[BookingsTable.status]
    )
}
