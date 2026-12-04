package projetseg3502.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import projetseg3502.application.services.Clock
import projetseg3502.application.services.EmailService
import projetseg3502.application.services.WeatherService
import projetseg3502.application.usecases.BrowseHikes
import projetseg3502.application.usecases.CancelHike
import projetseg3502.application.usecases.CancelSignUp
import projetseg3502.application.usecases.CloseHike
import projetseg3502.application.usecases.CreateHike
import projetseg3502.application.usecases.RegisterHiker
import projetseg3502.application.usecases.SendHikeReminder
import projetseg3502.application.usecases.SignUpForHike
import projetseg3502.application.usecases.UpdateHiker
import projetseg3502.application.usecases.implementation.BrowseHikesImpl
import projetseg3502.application.usecases.implementation.CancelHikeImpl
import projetseg3502.application.usecases.implementation.CancelSignUpImpl
import projetseg3502.application.usecases.implementation.CloseHikeImpl
import projetseg3502.application.usecases.implementation.CreateHikeImpl
import projetseg3502.application.usecases.implementation.RegisterHikerImpl
import projetseg3502.application.usecases.implementation.SendHikeReminderImpl
import projetseg3502.application.usecases.implementation.SignUpForHikeImpl
import projetseg3502.application.usecases.implementation.UpdateHikerImpl
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.HikeRepository
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.trailcatalog.TrailCatalogFacade

@Configuration
class UseCaseConfig {

    @Bean
    fun createHike(
        hikeFacade: HikeLifecycleFacade,
        membership: MembershipFacade,
        trailCatalog: TrailCatalogFacade,
    ): CreateHike = CreateHikeImpl(hikeFacade, membership, trailCatalog)

    @Bean
    fun cancelHike(hikeFacade: HikeLifecycleFacade): CancelHike = CancelHikeImpl(hikeFacade)

    @Bean
    fun closeHike(hikeFacade: HikeLifecycleFacade): CloseHike = CloseHikeImpl(hikeFacade)

    @Bean
    fun signUpForHike(
        hikeFacade: HikeLifecycleFacade,
        membership: MembershipFacade,
    ): SignUpForHike = SignUpForHikeImpl(hikeFacade, membership)

    @Bean
    fun cancelSignUp(
        hikeFacade: HikeLifecycleFacade,
        hikeRepository: HikeRepository,
    ): CancelSignUp = CancelSignUpImpl(hikeFacade, hikeRepository)

    @Bean
    fun sendHikeReminder(
        hikeFacade: HikeLifecycleFacade,
        membership: MembershipFacade,
        emailService: EmailService,
        weatherService: WeatherService,
    ): SendHikeReminder = SendHikeReminderImpl(hikeFacade, membership, emailService, weatherService)

    @Bean
    fun browseHikes(
        hikeFacade: HikeLifecycleFacade,
        trailCatalog: TrailCatalogFacade,
        membership: MembershipFacade,
    ): BrowseHikes = BrowseHikesImpl(hikeFacade, trailCatalog, membership)

    @Bean
    fun registerHiker(membership: MembershipFacade): RegisterHiker = RegisterHikerImpl(membership)

    @Bean
    fun updateHiker(
        membership: MembershipFacade,
        clock: Clock,
    ): UpdateHiker = UpdateHikerImpl(membership, clock)
}
