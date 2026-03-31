package com.parking.db

import com.typesafe.config.ConfigFactory
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init() {
        val config = ConfigFactory.load()
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = config.getString("database.jdbcUrl")
            username = config.getString("database.user")
            password = config.getString("database.password")
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = config.getInt("database.maxPoolSize")
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val dataSource = HikariDataSource(hikariConfig)
        Database.connect(dataSource)

        transaction {
            SchemaUtils.create(UsersTable, ParkingSpotsTable, BookingsTable)
        }
    }
}
