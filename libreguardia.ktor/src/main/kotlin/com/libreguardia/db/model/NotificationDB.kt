package com.libreguardia.db.model

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.dao.java.UUIDEntity
import org.jetbrains.exposed.v1.dao.java.UUIDEntityClass
import org.jetbrains.exposed.v1.datetime.timestamp
import java.util.UUID

enum class NotificationType { WELCOME, SERVICE_ASSIGNMENT }
enum class NotificationStatus { PENDING, SENT, FAILED }

object NotificationTable : UUIDTable(
    name = "notification_log"
) {
    val user = reference(
        name = "user_id",
        foreign = UserTable,
        onDelete = ReferenceOption.CASCADE,
        onUpdate = ReferenceOption.RESTRICT
    )
    val type = varchar(
        name = "type",
        length = 50
    )
    val recipient = varchar(
        name = "recipient",
        length = 100
    )
    val subject = varchar(
        name = "subject",
        length = 200
    )
    val body = text(
        name = "body"
    )
    val status = varchar(
        name = "status",
        length = 20
    ).default("PENDING")
    val providerId = varchar(
        name = "provider_id",
        length = 255
    ).nullable()
    val errorMessage = text(
        name = "error_message"
    ).nullable()
    val createdAt = timestamp(
        name = "created_at"
    )
    val sentAt = timestamp(
        name = "sent_at"
    ).nullable()
}

class NotificationEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<NotificationEntity>(NotificationTable)

    var user by UserEntity referencedOn NotificationTable.user
    var type by NotificationTable.type
    var recipient by NotificationTable.recipient
    var subject by NotificationTable.subject
    var body by NotificationTable.body
    var status by NotificationTable.status
    var providerId by NotificationTable.providerId
    var errorMessage by NotificationTable.errorMessage
    var createdAt by NotificationTable.createdAt
    var sentAt by NotificationTable.sentAt
}
