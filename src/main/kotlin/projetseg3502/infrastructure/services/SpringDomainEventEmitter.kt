package projetseg3502.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import projetseg3502.application.services.DomainEventEmitter

@Component
class SpringDomainEventEmitter(
    private val publisher: ApplicationEventPublisher,
) : DomainEventEmitter {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun emit(event: Any) {
        log.debug("Emitted domain event: {}", event)
        publisher.publishEvent(event)
    }
}
