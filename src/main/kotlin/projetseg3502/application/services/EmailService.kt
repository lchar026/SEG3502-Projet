package projetseg3502.application.services

import projetseg3502.domain.membership.Email

data class EmailMessage(
    val to: Email,
    val subject: String,
    val body: String,
)

interface EmailService {
    fun send(message: EmailMessage)
    fun sendAll(messages: List<EmailMessage>)
}
