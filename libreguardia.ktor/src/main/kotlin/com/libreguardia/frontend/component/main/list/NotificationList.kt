package com.libreguardia.frontend.component.main.list

import com.libreguardia.db.model.NotificationEntity
import io.ktor.htmx.html.hx
import io.ktor.utils.io.ExperimentalKtorApi
import kotlinx.html.*

@OptIn(ExperimentalKtorApi::class)
fun FlowContent.notificationList(
    notifications: List<NotificationEntity>,
    currentStatus: String = ""
) {
    div("table-container") {
        div("table-header") {
            h2("table-title") { text("Notificaciones") }
            select {
                attributes["class"] = "form-field-select"
                attributes["style"] = "padding: 8px 12px; border: 1px solid var(--border); border-radius: var(--radius-md); font-size: 0.875rem; color: var(--text); background: var(--surface);"
                attributes.hx {
                    get = "/notification"
                    target = "#notification-table-body"
                    swap = "innerHTML"
                }
                attributes["name"] = "status"
                option {
                    value = ""
                    if (currentStatus.isBlank()) attributes["selected"] = "selected"
                    text("Todos")
                }
                option {
                    value = "PENDING"
                    if (currentStatus == "PENDING") attributes["selected"] = "selected"
                    text("PENDING")
                }
                option {
                    value = "SENT"
                    if (currentStatus == "SENT") attributes["selected"] = "selected"
                    text("SENT")
                }
                option {
                    value = "FAILED"
                    if (currentStatus == "FAILED") attributes["selected"] = "selected"
                    text("FAILED")
                }
            }
        }
        table("schedule-table") {
            thead {
                tr {
                    th { text("Destinatario") }
                    th { text("Tipo") }
                    th { text("Asunto") }
                    th { text("Estado") }
                    th { text("Fecha creación") }
                    th { text("Fecha envío") }
                    th { text("") }
                }
            }
            tbody {
                id = "notification-table-body"
                for (notification in notifications) {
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
