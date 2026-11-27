package projetseg3502.stubs

import projetseg3502.application.services.EmailMessage
import projetseg3502.application.services.EmailService

class RecordingEmailService : EmailService {
    private val _sent = mutableListOf<EmailMessage>()
    val sent: List<EmailMessage> get() = _sent.toList()

    override fun send(message: EmailMessage) { _sent += message }
    override fun sendAll(messages: List<EmailMessage>) { _sent += messages }

    fun clear() = _sent.clear()
}
