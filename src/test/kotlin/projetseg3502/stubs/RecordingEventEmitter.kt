package projetseg3502.stubs

import projetseg3502.application.services.DomainEventEmitter

class RecordingEventEmitter : DomainEventEmitter {
    private val _events = mutableListOf<Any>()
    val events: List<Any> get() = _events.toList()

    override fun emit(event: Any) {
        _events += event
    }

    fun clear() = _events.clear()
    inline fun <reified T> last(): T? = events.filterIsInstance<T>().lastOrNull()
    inline fun <reified T> hasEmitted(): Boolean = events.any { it is T }
}
