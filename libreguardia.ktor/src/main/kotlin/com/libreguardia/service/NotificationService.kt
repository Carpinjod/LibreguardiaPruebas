package com.libreguardia.service

import com.libreguardia.db.model.NotificationEntity
import com.libreguardia.db.model.NotificationStatus
import com.libreguardia.db.model.NotificationType
import com.libreguardia.repository.NotificationRepository
import com.libreguardia.service.notification.template.welcomeEmailTemplate
import com.libreguardia.util.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.time.Clock

class NotificationService(
    private val emailService: EmailService,
    private val notificationRepository: NotificationRepository,
    private val clock: Clock.System
) {

    suspend fun sendWelcomeEmail(userUuid: UUID, userEmail: String, plainPassword: String) {
        val subject = "Bienvenido a LibreGuardia"
        val htmlBody = welcomeEmailTemplate(
            userEmail = userEmail,
            plainPassword = plainPassword
        )

        val notificationId = withTransaction {
            notificationRepository.create(
                userUuid = userUuid,
                type = NotificationType.WELCOME.name,
                recipient = userEmail,
                subject = subject,
                body = htmlBody,
                createdAt = clock.now()
            )
        }

        try {
            val providerId = withContext(Dispatchers.IO) {
                emailService.send(
                    to = userEmail,
                    subject = subject,
                    htmlBody = htmlBody
                )
            }
            withTransaction {
                notificationRepository.updateStatus(
                    uuid = notificationId,
                    status = NotificationStatus.SENT.name,
                    providerId = providerId,
                    sentAt = clock.now()
                )
            }
        } catch (e: Exception) {
            withTransaction {
                notificationRepository.updateStatus(
                    uuid = notificationId,
                    status = NotificationStatus.FAILED.name,
                    errorMessage = e.message
                )
            }
        }
    }

    suspend fun retry(notificationId: UUID): Boolean {
        val notification = withTransaction {
            notificationRepository.getByUUID(notificationId)
        } ?: return false

        if (notification.status != NotificationStatus.FAILED.name) return false

        return try {
            val providerId = withContext(Dispatchers.IO) {
                emailService.send(
                    to = notification.recipient,
                    subject = notification.subject,
                    htmlBody = notification.body
                )
            }
            withTransaction {
                notificationRepository.updateStatus(
                    uuid = notificationId,
                    status = NotificationStatus.SENT.name,
                    providerId = providerId,
                    sentAt = clock.now()
                )
            }
            true
        } catch (e: Exception) {
            withTransaction {
                notificationRepository.updateStatus(
                    uuid = notificationId,
                    status = NotificationStatus.FAILED.name,
                    errorMessage = e.message
                )
            }
            false
        }
    }

    suspend fun getAll(): List<NotificationEntity> =
        withTransaction {
            notificationRepository.getAll()
        }

    suspend fun getByStatus(status: String): List<NotificationEntity> =
        withTransaction {
            notificationRepository.getByStatus(status)
        }

    suspend fun getByUUID(uuid: UUID): NotificationEntity? =
        withTransaction {
            notificationRepository.getByUUID(uuid)
        }
}
