package projetseg3502.infrastructure.scheduler

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import projetseg3502.application.dtos.queries.CloseHikeDto
import projetseg3502.application.dtos.queries.SendHikeReminderDto
import projetseg3502.application.services.Clock
import projetseg3502.application.usecases.CloseHike
import projetseg3502.application.usecases.SendHikeReminder
import projetseg3502.domain.hikelifecycle.HikeRepository

@Component
class HikeScheduler(
    private val hikeRepository: HikeRepository,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${carhms.scheduler.close-hike-cron}")
    fun closeHikesWhoseDeadlinePassed() {
        val today = clock.today()
        val due = hikeRepository.findOpenHikesReachingDeadlineOn(today)
        log.info("[scheduler] closing {} hike(s) with deadline on {}", due.size, today)
        due.forEach { hike ->
            runCatching { closeHike.close(CloseHikeDto(hikeId = hike.id.value)) }
                .onFailure { log.warn("[scheduler] close failed for {}: {}", hike.id.value, it.message) }
        }
    }

    @Scheduled(cron = "\${carhms.scheduler.reminder-cron}")
    fun sendRemindersForTomorrow() {
        val today = clock.today()
        val reminders = hikeRepository.findRemindersDueOn(today)
        log.info("[scheduler] sending {} reminder(s) for hikes on {}", reminders.size, today.plusDays(1))
        reminders.forEach { hike ->
            runCatching { sendHikeReminder.sendReminder(SendHikeReminderDto(hikeId = hike.id.value)) }
                .onFailure { log.warn("[scheduler] reminder failed for {}: {}", hike.id.value, it.message) }
        }
    }
}
