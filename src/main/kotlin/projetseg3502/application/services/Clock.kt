package projetseg3502.application.services

import java.time.LocalDate
import java.time.LocalDateTime

interface Clock {
    fun now(): LocalDateTime
    fun today(): LocalDate = now().toLocalDate()
}
