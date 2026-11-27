package projetseg3502.application.services

import projetseg3502.domain.trailcatalog.TrailId
import java.time.LocalDate

data class WeatherForecast(
    val precipitationExpected: Boolean,
    val summary: String,
)

sealed interface WeatherLookup {
    data class Available(val forecast: WeatherForecast) : WeatherLookup
    data object Unavailable : WeatherLookup
}

interface WeatherService {
    fun forecastFor(trailId: TrailId, date: LocalDate): WeatherLookup
}
