package projetseg3502.domain.hikelifecycle

import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.trailcatalog.TrailId
import java.time.LocalDateTime

sealed interface HikeDomainEvent {
    val occurredOn: LocalDateTime
    val hikeId: HikeId
}

data class HikeCreated(
    override val hikeId: HikeId,
    val organizerId: HikerId,
    val trailId: TrailId,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent

data class HikeCancelled(
    override val hikeId: HikeId,
    val reason: CancellationReason,
    val notifiedHikers: List<HikerId>,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent

data class HikeClosed(
    override val hikeId: HikeId,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent

data class HikerSignedUp(
    override val hikeId: HikeId,
    val hikerId: HikerId,
    val registrationId: RegistrationId,
    val waitlisted: Boolean,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent

data class SignUpCancelled(
    override val hikeId: HikeId,
    val hikerId: HikerId,
    val registrationId: RegistrationId,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent

data class ReminderSent(
    override val hikeId: HikeId,
    val recipientCount: Int,
    val weatherWarningIncluded: Boolean,
    override val occurredOn: LocalDateTime,
) : HikeDomainEvent
