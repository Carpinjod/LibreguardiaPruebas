package com.libreguardia.routing.modules

import com.libreguardia.config.AUTH_SESSION
import com.libreguardia.config.authorized
import com.libreguardia.db.Role
import com.libreguardia.dto.PlaceCreateDTO
import com.libreguardia.dto.PlaceEditDTO
import com.libreguardia.service.PlaceService
import com.libreguardia.util.UUIDSerializer
import io.ktor.http.HttpStatusCode
import io.ktor.resources.*
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.resources.get
import io.ktor.server.resources.post
import io.ktor.server.resources.patch
import io.ktor.server.resources.delete
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Resource("/api/place")
class PlaceAPI

@Serializable
@Resource("/api/place/{uuid}")
class PlaceByUUID(
    @Serializable(with = UUIDSerializer::class) val uuid: UUID
) {
    @Resource("toggle-enabled")
    class ToggleEnabled(val parent: PlaceByUUID)
}

fun Route.placeRouting(service: PlaceService) {
    authenticate(AUTH_SESSION) {
        authorized(Role.ADMIN) {
            get<PlaceAPI> {
                call.respond(service.getAll())
            }
            post<PlaceAPI> {
                val dto = call.receive<PlaceCreateDTO>()
                service.create(dto)
                call.respond(HttpStatusCode.Created)
            }
            get<PlaceByUUID> {
                call.respond(service.getByUUID(it.uuid))
            }
            patch<PlaceByUUID> {
                val dto = call.receive<PlaceEditDTO>()
                service.update(it.uuid, dto)
                call.respond(HttpStatusCode.OK)
            }
            delete<PlaceByUUID> {
                service.delete(it.uuid)
                call.respond(HttpStatusCode.NoContent)
            }
            patch<PlaceByUUID.ToggleEnabled> {
                val enableOrDisable = call.receive<Boolean>()
                service.toggleEnabled(it.parent.uuid, enableOrDisable)
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}
