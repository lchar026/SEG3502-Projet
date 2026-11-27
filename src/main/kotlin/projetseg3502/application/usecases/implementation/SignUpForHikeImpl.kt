package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.SignUpForHikeDto
import projetseg3502.application.usecases.SignUpForHike
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.MembershipFacade

class SignUpForHikeImpl(
    private val hikeFacade: HikeLifecycleFacade,
    private val membership: MembershipFacade,
) : SignUpForHike {
    override fun signUp(request: SignUpForHikeDto) {
        val hiker = membership.find(HikerId(request.hikerId))
            ?: error("Randonneur introuvable : ${request.hikerId}")
        hikeFacade.signUp(HikeId(request.hikeId), hiker)
    }
}
