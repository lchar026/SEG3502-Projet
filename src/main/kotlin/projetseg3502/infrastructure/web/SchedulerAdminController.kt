package projetseg3502.infrastructure.web

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import projetseg3502.infrastructure.scheduler.HikeScheduler

@RestController
@RequestMapping("/admin/scheduler")
class SchedulerAdminController(
    private val scheduler: HikeScheduler,
) {

    @PostMapping("/close-hikes")
    fun closeHikes(): ResponseEntity<Map<String, String>> {
        scheduler.closeHikesWhoseDeadlinePassed()
        return ResponseEntity.ok(mapOf("status" to "ok", "job" to "close-hikes"))
    }

    @PostMapping("/send-reminders")
    fun sendReminders(): ResponseEntity<Map<String, String>> {
        scheduler.sendRemindersForTomorrow()
        return ResponseEntity.ok(mapOf("status" to "ok", "job" to "send-reminders"))
    }
}
