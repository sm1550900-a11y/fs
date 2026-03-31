package com.parking

import com.parking.auth.AuthService
import com.parking.auth.LoginRequest
import com.parking.auth.RegisterRequest
import com.parking.booking.BookingService
import com.parking.booking.CreateBookingRequest
import com.parking.common.ApiException
import com.parking.db.DatabaseFactory
import com.parking.parking.ParkingService
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()

    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; prettyPrint = true })
    }

    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to cause.message))
        }
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (cause.message ?: "Internal error")))
        }
    }

    val authService = AuthService()
    val parkingService = ParkingService()
    val bookingService = BookingService()

    routing {
        route("/auth") {
            post("/register") {
                call.respond(authService.register(call.receive<RegisterRequest>()))
            }
            post("/login") {
                call.respond(authService.login(call.receive<LoginRequest>()))
            }
        }

        get("/parking-spots") {
            val maxPrice = call.request.queryParameters["maxPrice"]?.toBigDecimalOrNull()
            val status = call.request.queryParameters["status"]
            call.respond(parkingService.list(maxPrice, status))
        }

        route("/bookings") {
            post {
                call.respond(bookingService.create(call.receive<CreateBookingRequest>()))
            }
            get("/my") {
                val userId = call.request.queryParameters["userId"]
                    ?: throw ApiException("userId query param is required")
                call.respond(bookingService.my(userId))
            }
            delete("/{id}") {
                val id = call.parameters["id"] ?: throw ApiException("id is required")
                bookingService.cancel(id)
                call.respond(mapOf("status" to "cancelled"))
            }
            patch("/{id}") {
                call.respond(HttpStatusCode.NotImplemented, mapOf("message" to "Use cancel+create for MVP"))
            }
        }
    }
}
