package com.libreguardia.routing.module

import com.libreguardia.config.AUTH_SESSION
import com.libreguardia.config.UserPrincipal
import com.libreguardia.config.authorized
import com.libreguardia.db.Role
import com.libreguardia.db.model.NotificationEntity
import com.libreguardia.db.model.NotificationStatus
import com.libreguardia.frontend.component.main.list.notificationList
import com.libreguardia.routing.respondHtmlPage
import com.libreguardia.service.NotificationService
import com.libreguardia.util.UUIDSerializer
import io.ktor.htmx.html.hx
import io.ktor.resources.*
import io.ktor.server.auth.*
import io.ktor.server.html.respondHtmlFragment
import io.ktor.server.routing.*
import io.ktor.server.resources.get
import io.ktor.server.resources.post
import kotlinx.html.*
import kotlinx.serialization.Serializable

@Serializable
@Resource("/notification")
class NotificationAPI {
    @Serializable
    @Resource("{uuid}")
    class ByUUID(
        val parent: NotificationAPI = NotificationAPI(),
        @Serializable(with = UUIDSerializer::class) val uuid: java.util.UUID
    ) {
        @Serializable
        @Resource("retry")
        class Retry(val parent: ByUUID)
    }
}

fun Route.notificationRouting(
    notificationService: NotificationService?
) {
    if (notificationService == null) return

    authenticate(AUTH_SESSION) {
        authorized(Role.ADMIN) {
            get<NotificationAPI> {
                val userRole = call.principal<UserPrincipal>()?.userRole
                    ?: throw IllegalArgumentException("Unauthorized")

                val statusParam = call.request.queryParameters["status"]
                val notifications: List<NotificationEntity> = if (!statusParam.isNullOrBlank()) {
                    notificationService.getByStatus(statusParam)
                } else {
                    notificationService.getAll()
                }

                respondHtmlPage(
                    role = userRole,
                    content = {
                        notificationList(
                            notifications = notifications,
                            currentStatus = statusParam ?: ""
                        )
                    }
                )
            }

            post<NotificationAPI.ByUUID.Retry> { retryRoute ->
                val notificationUuid = retryRoute.parent.uuid
                notificationService.retry(notificationUuid)

                val notification = notificationService.getByUUID(notificationUuid)
                if (notification != null) {
                    call.respondHtmlFragment {
                        table {
                            tbody {
                                tr {
                                    td("td-filled") { text(notification.recipient) }
                                    td { text(notification.type) }
                                    td { text(notification.subject) }
                                    td {
                                        span("badge badge-${notification.status.lowercase()}") {
                                            text(notification.status)
                                        }
                                    }
                                    td { text(notification.createdAt.toString().replace("T", " ").take(19)) }
                                    td { text(notification.sentAt?.toString()?.replace("T", " ")?.take(19) ?: "—") }
                                    td("table-actions") {
                                        if (notification.status == "FAILED") {
                                            button {
                                                attributes["class"] = "btn btn-edit btn-sm"
                                                attributes.hx {
                                                    post = "/notification/${notification.id.value}/retry"
                                                    target = "closest tr"
                                                    swap = "outerHTML"
                                                }
                                                text("Reenviar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
