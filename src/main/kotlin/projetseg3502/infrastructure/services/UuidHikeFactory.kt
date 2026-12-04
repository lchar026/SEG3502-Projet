package projetseg3502.infrastructure.services

import org.springframework.stereotype.Component
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeDraft
import projetseg3502.domain.hikelifecycle.HikeFactory
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.RegistrationId
import java.util.UUID

@Component
class UuidHikeFactory : HikeFactory {
    override fun create(draft: HikeDraft): Hike = Hike(
        id = HikeId(UUID.randomUUID().toString()),
        organizerId = draft.organizerId,
        trailId = draft.trailId,
        details = draft.details,
        date = draft.date,
        registrationDeadline = draft.registrationDeadline,
        capacity = draft.capacity,
    )

    override fun nextRegistrationId(): RegistrationId = RegistrationId(UUID.randomUUID().toString())
}
