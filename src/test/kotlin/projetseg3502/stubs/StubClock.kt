package projetseg3502.stubs

import projetseg3502.application.services.Clock
import java.time.LocalDateTime

class StubClock(var current: LocalDateTime = LocalDateTime.of(2026, 1, 1, 12, 0)) : Clock {
    override fun now(): LocalDateTime = current
    fun set(time: LocalDateTime) { current = time }
}
