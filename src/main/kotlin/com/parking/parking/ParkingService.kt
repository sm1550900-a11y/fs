package com.parking.parking

import com.parking.db.ParkingSpotsTable
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.lessEq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.math.BigDecimal

class ParkingService {
    fun list(maxPrice: BigDecimal?, status: String?): List<ParkingSpotDto> = transaction {
        val predicate = mutableListOf<Op<Boolean>>()
        if (maxPrice != null) predicate += (ParkingSpotsTable.pricePerHour lessEq maxPrice)
        if (status != null) predicate += (ParkingSpotsTable.status eq status)

        val query = ParkingSpotsTable.selectAll()
        val filtered = if (predicate.isEmpty()) query else query.where { predicate.reduce(Op<Boolean>::and) }
        filtered.map(::toDto)
    }

    private fun toDto(row: ResultRow) = ParkingSpotDto(
        id = row[ParkingSpotsTable.id].toString(),
        title = row[ParkingSpotsTable.title],
        latitude = row[ParkingSpotsTable.latitude],
        longitude = row[ParkingSpotsTable.longitude],
        pricePerHour = row[ParkingSpotsTable.pricePerHour].toPlainString(),
        status = row[ParkingSpotsTable.status]
    )
}
