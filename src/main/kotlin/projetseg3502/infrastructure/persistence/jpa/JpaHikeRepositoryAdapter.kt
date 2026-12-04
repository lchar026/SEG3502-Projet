package projetseg3502.infrastructure.persistence.jpa

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import projetseg3502.domain.hikelifecycle.CancellationReason
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeDate
import projetseg3502.domain.hikelifecycle.HikeDetails
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.MaxParticipants
import projetseg3502.domain.hikelifecycle.Registration
import projetseg3502.domain.hikelifecycle.RegistrationDeadline
import projetseg3502.domain.hikelifecycle.RegistrationId
import projetseg3502.domain.hikelifecycle.WaitlistPosition
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.trailcatalog.TrailId
import java.time.Duration
import java.time.LocalDate

@Repository
@Profile("jpa")
class JpaHikeRepositoryAdapter(
    private val jpa: HikeJpaRepository,
) : HikeRepository {

    override fun save(hike: Hike) {
        jpa.save(toEntity(hike))
    }

    override fun findById(id: HikeId): Hike? = jpa.findById(id.value).orElse(null)?.let(::toDomain)

    override fun findByRegistrationId(registrationId: RegistrationId): Hike? =
        jpa.findByRegistrationId(registrationId.value)?.let(::toDomain)

    override fun findOpenHikesReachingDeadlineOn(date: LocalDate): List<Hike> = jpa.findAll()
        .filter {
            (it.status == HikeStatus.OUVERTE || it.status == HikeStatus.COMPLETE) &&
                it.registrationDeadline == date
        }
        .map(::toDomain)

    override fun findRemindersDueOn(date: LocalDate): List<Hike> = jpa.findAll()
        .filter {
            it.status != HikeStatus.ANNULEE &&
                it.startDateTime.toLocalDate() == date.plusDays(1)
        }
        .map(::toDomain)

    override fun findAll(): List<Hike> = jpa.findAll().map(::toDomain)

    private fun toEntity(hike: Hike): HikeEntity = HikeEntity(
        id = hike.id.value,
        organizerId = hike.organizerId.value,
        trailId = hike.trailId.value,
        title = hike.details.title,
        description = hike.details.description,
        startDateTime = hike.date.startDateTime,
        expectedDurationSeconds = hike.date.expectedDuration.seconds,
        registrationDeadline = hike.registrationDeadline.value,
        capacity = hike.capacity.value,
        status = hike.status,
        cancellationReason = hike.cancellationReason?.value,
        registrations = hike.registrations.map { reg ->
            RegistrationEntity(
                id = reg.id.value,
                hikerId = reg.hikerId.value,
                signUpDate = reg.signUpDate,
                status = reg.status,
                waitlistPosition = reg.position?.value,
            )
        }.toMutableList(),
    )

    private fun toDomain(entity: HikeEntity): Hike = Hike.rehydrate(
        id = HikeId(entity.id),
        organizerId = HikerId(entity.organizerId),
        trailId = TrailId(entity.trailId),
        details = HikeDetails(entity.title, entity.description),
        date = HikeDate(entity.startDateTime, Duration.ofSeconds(entity.expectedDurationSeconds)),
        registrationDeadline = RegistrationDeadline(entity.registrationDeadline),
        capacity = MaxParticipants(entity.capacity),
        status = entity.status,
        cancellationReason = entity.cancellationReason?.let(::CancellationReason),
        registrations = entity.registrations.map { reg ->
            Registration.rehydrate(
                id = RegistrationId(reg.id),
                hikerId = HikerId(reg.hikerId),
                signUpDate = reg.signUpDate,
                status = reg.status,
                position = reg.waitlistPosition?.let(::WaitlistPosition),
            )
        },
    )
}
