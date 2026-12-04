package projetseg3502.infrastructure.services

import org.springframework.stereotype.Component
import projetseg3502.application.services.WeatherLookup
import projetseg3502.application.services.WeatherService
import projetseg3502.domain.trailcatalog.TrailId
import java.time.LocalDate

@Component
class UnavailableWeatherService : WeatherService {
    override fun forecastFor(trailId: TrailId, date: LocalDate): WeatherLookup = WeatherLookup.Unavailable
}
