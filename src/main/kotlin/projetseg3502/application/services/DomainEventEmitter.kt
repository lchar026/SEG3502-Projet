package projetseg3502.application.services

interface DomainEventEmitter {
    fun emit(event: Any)
}
