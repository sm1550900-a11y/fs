package com.parking.auth

import at.favre.lib.crypto.bcrypt.BCrypt
import com.parking.common.ApiException
import com.parking.db.UsersTable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

class AuthService {
    fun register(request: RegisterRequest): AuthResponse {
        validateEmail(request.email)
        validatePassword(request.password)

        return transaction {
            val exists = UsersTable.selectAll().where { UsersTable.email eq request.email }.any()
            if (exists) throw ApiException("Email already registered")

            val id = UUID.randomUUID()
            val hash = BCrypt.withDefaults().hashToString(12, request.password.toCharArray())
            UsersTable.insert {
                it[UsersTable.id] = id
                it[email] = request.email
                it[passwordHash] = hash
                it[name] = request.name
                it[createdAt] = Instant.now()
            }
            AuthResponse(id.toString(), request.email)
        }
    }

    fun login(request: LoginRequest): AuthResponse {
        return transaction {
            val row = UsersTable.selectAll().where { UsersTable.email eq request.email }.singleOrNull()
                ?: throw ApiException("Invalid credentials")
            val verified = BCrypt.verifyer().verify(request.password.toCharArray(), row[UsersTable.passwordHash]).verified
            if (!verified) throw ApiException("Invalid credentials")
            AuthResponse(row[UsersTable.id].toString(), row[UsersTable.email])
        }
    }

    private fun validateEmail(email: String) {
        if (!Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$").matches(email)) {
            throw ApiException("Invalid email")
        }
    }

    private fun validatePassword(password: String) {
        val ok = password.length >= 8 && password.any { it.isUpperCase() } && password.any { it.isDigit() }
        if (!ok) throw ApiException("Password must be at least 8 chars with one uppercase letter and digit")
    }
}
