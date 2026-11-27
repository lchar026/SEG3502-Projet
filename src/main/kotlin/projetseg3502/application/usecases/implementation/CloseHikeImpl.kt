package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.CloseHikeDto
import projetseg3502.application.usecases.CloseHike
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade

class CloseHikeImpl(
    private val hikeFacade: HikeLifecycleFacade,
) : CloseHike {
    override fun close(request: CloseHikeDto) {
        hikeFacade.closeHike(HikeId(request.hikeId))
    }
}
