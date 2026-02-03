package com.pressing

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.callloging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

private const val JWT_ISSUER = "pressing-api"
private const val JWT_AUDIENCE = "pressing-mobile"
private const val JWT_SECRET = "change-me"

@Serializable
data class RegisterRequest(
    val name: String,
    val phone: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class AuthResponse(val token: String, val userId: String)

@Serializable
data class GeoLocation(val latitude: Double, val longitude: Double)

@Serializable
data class Address(val label: String, val city: String, val postalCode: String, val country: String)

@Serializable
data class InventoryItem(
    val type: String,
    val quantity: Int,
    val treatment: String,
    val notes: String? = null
)

@Serializable
data class PickupRequestPayload(
    val location: GeoLocation?,
    val address: Address?,
    val items: List<InventoryItem>,
    val pickupDate: String
)

@Serializable
data class PickupRequestSummary(
    val id: String,
    val customerId: String,
    val status: String,
    val createdAt: String,
    val location: GeoLocation?,
    val address: Address?,
    val items: List<InventoryItem>,
    val pickupDate: String
)

@Serializable
data class StatusUpdate(val status: String)

@Serializable
data class ErrorResponse(val message: String)

data class User(val id: String, val name: String, val phone: String, val email: String, val password: String)

data class PickupRequest(
    val id: String,
    val customerId: String,
    var status: String,
    val createdAt: Instant,
    val location: GeoLocation?,
    val address: Address?,
    val items: List<InventoryItem>,
    val pickupDate: String
)

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    install(ContentNegotiation) { json() }
    install(CallLogging)

    val jwtAlgorithm = Algorithm.HMAC256(JWT_SECRET)

    install(Authentication) {
        jwt("auth-jwt") {
            verifier(JWT.require(jwtAlgorithm).withIssuer(JWT_ISSUER).withAudience(JWT_AUDIENCE).build())
            validate { credential -> JWTPrincipal(credential.payload) }
        }
    }

    val users = mutableListOf<User>()
    val requests = mutableListOf<PickupRequest>()

    routing {
        get("/") {
            call.respond(mapOf("status" to "ok"))
        }

        post("/auth/register") {
            val payload = call.receive<RegisterRequest>()
            if (users.any { it.email == payload.email }) {
                call.respond(HttpStatusCode.Conflict, ErrorResponse("Email already registered"))
                return@post
            }
            val user = User(UUID.randomUUID().toString(), payload.name, payload.phone, payload.email, payload.password)
            users.add(user)
            call.respond(HttpStatusCode.Created, AuthResponse(createToken(user.id, jwtAlgorithm), user.id))
        }

        post("/auth/login") {
            val payload = call.receive<LoginRequest>()
            val user = users.find { it.email == payload.email && it.password == payload.password }
            if (user == null) {
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
                return@post
            }
            call.respond(AuthResponse(createToken(user.id, jwtAlgorithm), user.id))
        }

        authenticate("auth-jwt") {
            post("/requests") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.subject
                if (userId == null) {
                    call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Missing user"))
                    return@post
                }
                val payload = call.receive<PickupRequestPayload>()
                val request = PickupRequest(
                    id = UUID.randomUUID().toString(),
                    customerId = userId,
                    status = "en_attente",
                    createdAt = Instant.now(),
                    location = payload.location,
                    address = payload.address,
                    items = payload.items,
                    pickupDate = payload.pickupDate
                )
                requests.add(request)
                sendEmailNotifications(request)
                call.respond(HttpStatusCode.Created, request.toSummary())
            }

            get("/requests") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.subject
                if (userId == null) {
                    call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Missing user"))
                    return@get
                }
                val userRequests = requests.filter { it.customerId == userId }.map { it.toSummary() }
                call.respond(userRequests)
            }
        }

        authenticate("auth-jwt") {
            route("/admin") {
                get("/requests") {
                    call.respond(requests.map { it.toSummary() })
                }

                patch("/requests/{id}/status") {
                    val id = call.parameters["id"]
                    val payload = call.receive<StatusUpdate>()
                    val request = requests.find { it.id == id }
                    if (request == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("Request not found"))
                        return@patch
                    }
                    request.status = payload.status
                    call.respond(request.toSummary())
                }
            }
        }
    }
}

private fun createToken(userId: String, algorithm: Algorithm): String {
    return JWT.create()
        .withIssuer(JWT_ISSUER)
        .withAudience(JWT_AUDIENCE)
        .withSubject(userId)
        .withClaim("role", "customer")
        .sign(algorithm)
}

private fun PickupRequest.toSummary(): PickupRequestSummary {
    return PickupRequestSummary(
        id = id,
        customerId = customerId,
        status = status,
        createdAt = createdAt.toString(),
        location = location,
        address = address,
        items = items,
        pickupDate = pickupDate
    )
}

private fun sendEmailNotifications(request: PickupRequest) {
    println("Email -> Pressing: Nouvelle demande ${request.id} pour ${request.customerId}")
    println("Email -> Client: Votre demande ${request.id} a bien ete enregistree")
}
