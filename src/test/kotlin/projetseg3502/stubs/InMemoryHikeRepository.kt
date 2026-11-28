package projetseg3502.stubs

import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.RegistrationId
import java.time.LocalDate

class InMemoryHikeRepository : HikeRepository {
    private val storage = mutableMapOf<HikeId, Hike>()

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


    fun clear() = storage.clear()
    fun all(): Collection<Hike> = storage.values
}
