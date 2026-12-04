package projetseg3502.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import projetseg3502.application.services.Clock
import projetseg3502.application.services.DomainEventEmitter
import projetseg3502.domain.hikelifecycle.HikeFactory
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.membership.HikerFactory
import projetseg3502.domain.membership.HikerRepository
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.trailcatalog.TrailCatalogFacade
import projetseg3502.domain.trailcatalog.TrailRepository

@Configuration
class DomainConfig {

    @Bean
    fun hikeLifecycleFacade(
        hikeFactory: HikeFactory,
        hikeRepository: HikeRepository,
        eventEmitter: DomainEventEmitter,
        clock: Clock,
    ): HikeLifecycleFacade = HikeLifecycleFacade(hikeFactory, hikeRepository, eventEmitter, clock)

    @Bean
    fun membershipFacade(
        hikerFactory: HikerFactory,
        hikerRepository: HikerRepository,
        eventEmitter: DomainEventEmitter,
        clock: Clock,
    ): MembershipFacade = MembershipFacade(hikerFactory, hikerRepository, eventEmitter, clock)

    @Bean
    fun trailCatalogFacade(trailRepository: TrailRepository): TrailCatalogFacade =
        TrailCatalogFacade(trailRepository)
}
