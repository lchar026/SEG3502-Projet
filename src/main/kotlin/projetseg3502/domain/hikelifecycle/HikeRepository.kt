package projetseg3502.domain.hikelifecycle

import java.time.LocalDate

interface HikeRepository {
    fun save(hike: Hike)
    fun findById(id: HikeId): Hike?
    fun findByRegistrationId(registrationId: RegistrationId): Hike?
    fun findOpenHikesReachingDeadlineOn(date: LocalDate): List<Hike>
    fun findRemindersDueOn(date: LocalDate): List<Hike>
    fun findAll(): List<Hike>

}
