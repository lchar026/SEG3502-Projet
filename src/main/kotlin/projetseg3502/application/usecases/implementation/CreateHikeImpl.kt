package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.CreateHikeDto
import projetseg3502.application.usecases.CreateHike
import projetseg3502.domain.hikelifecycle.HikeDate
import projetseg3502.domain.hikelifecycle.HikeDetails
import projetseg3502.domain.hikelifecycle.HikeDraft
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.MaxParticipants
import projetseg3502.domain.hikelifecycle.RegistrationDeadline
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.trailcatalog.TrailCatalogFacade
import projetseg3502.domain.trailcatalog.TrailId

class CreateHikeImpl(
    private val hikeFacade: HikeLifecycleFacade,
    private val membership: MembershipFacade,
    private val trailCatalog: TrailCatalogFacade,
) : CreateHike {
    override fun create(request: CreateHikeDto) {
        val organizer = membership.find(HikerId(request.organizerId))
            ?: error("Organisateur introuvable : ${request.organizerId}")
        val trail = trailCatalog.find(TrailId(request.trailId))
            ?: error("Sentier introuvable : ${request.trailId}")

        val draft = HikeDraft(
            organizerId = organizer.id,
            trailId = trail.id,
            details = HikeDetails(request.title, request.description),
            date = HikeDate(request.startDateTime, request.expectedDuration),
            registrationDeadline = RegistrationDeadline(request.registrationDeadline),
            capacity = MaxParticipants(request.capacity),
        )

        hikeFacade.createHike(draft, organizer, trail)
    }
}
