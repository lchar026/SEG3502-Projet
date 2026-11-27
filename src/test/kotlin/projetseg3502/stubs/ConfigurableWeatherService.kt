package projetseg3502.stubs

import projetseg3502.application.services.WeatherForecast
import projetseg3502.application.services.WeatherLookup
import projetseg3502.application.services.WeatherService
import projetseg3502.domain.trailcatalog.TrailId
import java.time.LocalDate

class ConfigurableWeatherService : WeatherService {
    var next: WeatherLookup = WeatherLookup.Available(WeatherForecast(false, "Ciel dégagé"))

    override fun forecastFor(trailId: TrailId, date: LocalDate): WeatherLookup = next

    fun setRain(summary: String = "Pluie prévue") {
        next = WeatherLookup.Available(WeatherForecast(true, summary))
    }

    fun setUnavailable() { next = WeatherLookup.Unavailable }

    fun setClear() { next = WeatherLookup.Available(WeatherForecast(false, "Ciel dégagé")) }
}
