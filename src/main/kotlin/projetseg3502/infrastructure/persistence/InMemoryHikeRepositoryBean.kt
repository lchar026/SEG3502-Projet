package projetseg3502.infrastructure.persistence

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.RegistrationId
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

@Repository
@Profile("!jpa")
class InMemoryHikeRepositoryBean : HikeRepository {
    private val storage = ConcurrentHashMap<HikeId, Hike>()

    override fun save(hike: Hike) { storage[hike.id] = hike }
    override fun findById(id: HikeId): Hike? = storage[id]
    override fun findByRegistrationId(registrationId: RegistrationId): Hike? =
        storage.values.firstOrNull { h -> h.registrations.any { it.id == registrationId } }

    override fun findOpenHikesReachingDeadlineOn(date: LocalDate): List<Hike> =
        storage.values.filter {
            (it.status == HikeStatus.OUVERTE || it.status == HikeStatus.COMPLETE) &&
                it.registrationDeadline.value == date
        }

    override fun findRemindersDueOn(date: LocalDate): List<Hike> =
        storage.values.filter {
            it.status != HikeStatus.ANNULEE && it.date.date() == date.plusDays(1)
        }

    override fun findAll(): List<Hike> = storage.values.toList()
}
