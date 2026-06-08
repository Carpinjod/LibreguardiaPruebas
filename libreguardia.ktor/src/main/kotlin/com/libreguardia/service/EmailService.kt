package com.libreguardia.service

import jakarta.mail.Authenticator
import jakarta.mail.Message
import jakarta.mail.MessagingException
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.Transport
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage

class EmailService(
    private val smtpHost: String,
    private val smtpPort: Int,
    private val smtpUsername: String,
    private val smtpPassword: String,
    private val fromAddress: String,
    private val fromName: String
) {
    private val session: Session by lazy {
        val props = java.util.Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.host", smtpHost)
            put("mail.smtp.port", smtpPort.toString())
        }
        Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication =
                PasswordAuthentication(smtpUsername, smtpPassword)
        })
    }

    fun send(to: String, subject: String, htmlBody: String): String {
        try {
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(fromAddress, fromName))
                setRecipient(Message.RecipientType.TO, InternetAddress(to))
                setSubject(subject, "UTF-8")
                setContent(htmlBody, "text/html; charset=utf-8")
            }
            Transport.send(message)
            return message.messageID ?: ""
        } catch (e: MessagingException) {
            throw EmailSendException("Failed to send email to $to", e)
        }
    }
}

class EmailSendException(message: String, cause: Throwable?) : RuntimeException(message, cause)
