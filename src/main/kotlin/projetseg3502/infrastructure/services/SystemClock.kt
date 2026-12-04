package projetseg3502.infrastructure.services

import org.springframework.stereotype.Component
import projetseg3502.application.services.Clock
import java.time.LocalDateTime

@Component
class SystemClock : Clock {
    override fun now(): LocalDateTime = LocalDateTime.now()
}
