package projetseg3502.stubs

import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeDraft
import projetseg3502.domain.hikelifecycle.HikeFactory
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.RegistrationId

class StubHikeFactory(
    private var hikeCounter: Int = 0,
    private var registrationCounter: Int = 0,
) : HikeFactory {
    override fun create(draft: HikeDraft): Hike {
        val id = HikeId("hike-${++hikeCounter}")
        return Hike(
            id = id,
            organizerId = draft.organizerId,
            trailId = draft.trailId,
            details = draft.details,
            date = draft.date,
            registrationDeadline = draft.registrationDeadline,
            capacity = draft.capacity,
        )
    }

    override fun nextRegistrationId(): RegistrationId = RegistrationId("reg-${++registrationCounter}")
}
