package projetseg3502.domain.membership

import java.time.LocalDateTime

sealed interface HikerDomainEvent {
    val occurredOn: LocalDateTime
    val hikerId: HikerId
}

data class HikerRegistered(
    override val hikerId: HikerId,
    val email: Email,
    override val occurredOn: LocalDateTime,
) : HikerDomainEvent

data class MembershipStatusChanged(
    override val hikerId: HikerId,
    val previousStatus: MembershipStatus,
    val newStatus: MembershipStatus,
    val administratorId: HikerId,
    override val occurredOn: LocalDateTime,
) : HikerDomainEvent

data class OrganizerCertificationGranted(
    override val hikerId: HikerId,
    val certification: OrganizerCertification,
    val administratorId: HikerId,
    override val occurredOn: LocalDateTime,
) : HikerDomainEvent
