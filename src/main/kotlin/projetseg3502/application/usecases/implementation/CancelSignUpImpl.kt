package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.CancelSignUpDto
import projetseg3502.application.usecases.CancelSignUp
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.hikelifecycle.RegistrationId
import projetseg3502.domain.membership.HikerId

class CancelSignUpImpl(
    private val hikeFacade: HikeLifecycleFacade,
    private val hikeRepository: HikeRepository,
) : CancelSignUp {
    override fun cancel(request: CancelSignUpDto) {
        val registrationId = RegistrationId(request.registrationId)
        val hike = hikeRepository.findByRegistrationId(registrationId)
            ?: error("Inscription introuvable : ${request.registrationId}")
        hikeFacade.cancelSignUp(hike.id, registrationId, HikerId(request.hikerId))
    }
}
