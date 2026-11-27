package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.CancelHikeDto
import projetseg3502.application.usecases.CancelHike
import projetseg3502.domain.hikelifecycle.CancellationReason
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade

class CancelHikeImpl(
    private val hikeFacade: HikeLifecycleFacade,
) : CancelHike {
    override fun cancel(request: CancelHikeDto) {
        hikeFacade.cancelHike(
            hikeId = HikeId(request.hikeId),
            reason = CancellationReason(request.reason),
        )
    }
}
