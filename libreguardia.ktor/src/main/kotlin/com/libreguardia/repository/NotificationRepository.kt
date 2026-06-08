package com.libreguardia.repository

import com.libreguardia.db.model.NotificationEntity
import com.libreguardia.db.model.NotificationTable
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID
import kotlin.time.Instant

class NotificationRepository : BaseRepository<NotificationTable>(NotificationTable) {

    fun create(
        userUuid: UUID,
        type: String,
        recipient: String,
        subject: String,
        body: String,
        createdAt: Instant
    ): UUID {
        val uuid = UUID.randomUUID()
        NotificationTable.insert {
            it[id] = uuid
            it[user] = userUuid
            it[NotificationTable.type] = type
            it[NotificationTable.recipient] = recipient
            it[NotificationTable.subject] = subject
            it[NotificationTable.body] = body
            it[NotificationTable.createdAt] = createdAt
        }
        return uuid
    }

    fun updateStatus(
        uuid: UUID,
        status: String,
        providerId: String? = null,
        errorMessage: String? = null,
        sentAt: Instant? = null
    ) {
        NotificationTable.update({ NotificationTable.id eq uuid }) { row ->
            row[NotificationTable.status] = status
            providerId?.let { row[NotificationTable.providerId] = it }
            errorMessage?.let { row[NotificationTable.errorMessage] = it }
            sentAt?.let { row[NotificationTable.sentAt] = it }
        }
    }

    fun getByUUID(
        uuid: UUID
    ): NotificationEntity? =
        NotificationEntity.findById(uuid)

    fun getAll(): List<NotificationEntity> =
        NotificationEntity.all().toList()

    fun getByStatus(
        status: String
    ): List<NotificationEntity> =
        NotificationEntity.find { NotificationTable.status eq status }.toList()

    fun getFailed(): List<NotificationEntity> =
        getByStatus("FAILED")
}
