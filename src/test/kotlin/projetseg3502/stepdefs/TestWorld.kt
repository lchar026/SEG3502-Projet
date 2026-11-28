package projetseg3502.stepdefs

import projetseg3502.application.services.EmailService
import projetseg3502.application.services.WeatherService
import projetseg3502.application.usecases.implementation.CancelHikeImpl
import projetseg3502.application.usecases.implementation.CancelSignUpImpl
import projetseg3502.application.usecases.implementation.CloseHikeImpl
import projetseg3502.application.usecases.implementation.CreateHikeImpl
import projetseg3502.application.usecases.implementation.SendHikeReminderImpl
import projetseg3502.application.usecases.implementation.SignUpForHikeImpl
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.Registration
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.trailcatalog.Trail
import projetseg3502.domain.trailcatalog.TrailCatalogFacade
import projetseg3502.stubs.ConfigurableWeatherService
import projetseg3502.stubs.InMemoryHikeRepository
import projetseg3502.stubs.InMemoryHikerRepository
import projetseg3502.stubs.InMemoryTrailRepository
import projetseg3502.stubs.RecordingEmailService
import projetseg3502.stubs.RecordingEventEmitter
import projetseg3502.stubs.StubClock
import projetseg3502.stubs.StubHikeFactory
import projetseg3502.stubs.StubHikerFactory
import projetseg3502.application.usecases.implementation.RegisterHikerImpl
import projetseg3502.application.usecases.implementation.UpdateHikerImpl
import projetseg3502.application.usecases.implementation.BrowseHikesImpl
class TestWorld {
    val clock = StubClock()
    val events = RecordingEventEmitter()

    val hikeRepository = InMemoryHikeRepository()
    val hikerRepository = InMemoryHikerRepository()
    val trailRepository = InMemoryTrailRepository()

    val hikeFactory = StubHikeFactory()
    val hikerFactory = StubHikerFactory()

    val email: RecordingEmailService = RecordingEmailService()
    val weather: ConfigurableWeatherService = ConfigurableWeatherService()

    val hikeFacade = HikeLifecycleFacade(hikeFactory, hikeRepository, events, clock)
    val membershipFacade = MembershipFacade(hikerFactory, hikerRepository, events, clock)
    val trailFacade = TrailCatalogFacade(trailRepository)

    val createHike = CreateHikeImpl(hikeFacade, membershipFacade, trailFacade)
    val cancelHike = CancelHikeImpl(hikeFacade)
    val closeHike = CloseHikeImpl(hikeFacade)
    val signUpForHike = SignUpForHikeImpl(hikeFacade, membershipFacade)
    val cancelSignUp = CancelSignUpImpl(hikeFacade, hikeRepository)
    val sendHikeReminder: SendHikeReminderImpl = SendHikeReminderImpl(hikeFacade, membershipFacade, email as EmailService, weather as WeatherService)
    val registerHiker = RegisterHikerImpl(membershipFacade)
    val updateHiker = UpdateHikerImpl(membershipFacade, clock)
    val browseHikes = BrowseHikesImpl(hikeFacade, trailFacade, membershipFacade)


    var lastException: Throwable? = null
    var currentHike: Hike? = null
    var currentHiker: Hiker? = null
    var currentTrail: Trail? = null
    var lastRegistration: Registration? = null
    val hikersByAlias = mutableMapOf<String, Hiker>()
    val hikesByName = mutableMapOf<String, Hike>()

    fun capture(block: () -> Unit) {
        lastException = null
        try {
            block()
        } catch (t: Throwable) {
            lastException = t
        }
    }
}
