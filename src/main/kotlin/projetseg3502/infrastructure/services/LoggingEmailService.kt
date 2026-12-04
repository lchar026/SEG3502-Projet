package projetseg3502.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import projetseg3502.application.services.EmailMessage
import projetseg3502.application.services.EmailService

@Component
class LoggingEmailService : EmailService {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(message: EmailMessage) {
        log.info("[email] to={} subject={}", message.to.value, message.subject)
    }

    override fun sendAll(messages: List<EmailMessage>) {
        messages.forEach(::send)
    }
}
