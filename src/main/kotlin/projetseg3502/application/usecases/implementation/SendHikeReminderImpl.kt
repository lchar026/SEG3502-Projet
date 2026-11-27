package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.SendHikeReminderDto
import projetseg3502.application.services.EmailMessage
import projetseg3502.application.services.EmailService
import projetseg3502.application.services.WeatherLookup
import projetseg3502.application.services.WeatherService
import projetseg3502.application.usecases.SendHikeReminder
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.membership.MembershipFacade

class SendHikeReminderImpl(
    private val hikeFacade: HikeLifecycleFacade,
    private val membership: MembershipFacade,
    private val emailService: EmailService,
    private val weatherService: WeatherService,
) : SendHikeReminder {
    override fun sendReminder(request: SendHikeReminderDto) {
        val hike = hikeFacade.find(HikeId(request.hikeId))
            ?: error("Randonnée introuvable : ${request.hikeId}")
        if (hike.status == HikeStatus.ANNULEE) return

        val forecast = weatherService.forecastFor(hike.trailId, hike.date.date())
        val warning = when (forecast) {
            is WeatherLookup.Available -> forecast.forecast.takeIf { it.precipitationExpected }?.summary
            WeatherLookup.Unavailable -> null
        }

        val recipients = hike.notifiedHikerIds().mapNotNull { membership.find(it) }
        val subject = "Rappel : ${hike.details.title}"
        val baseBody = "Rappel pour la randonnée du ${hike.date.date()}."
        val body = if (warning != null) "$baseBody\nAvertissement météo : $warning" else baseBody
        val messages = recipients.map { EmailMessage(it.email, subject, body) }

        emailService.sendAll(messages)
        hikeFacade.recordReminderSent(
            hikeId = hike.id,
            recipientCount = messages.size,
            weatherWarningIncluded = warning != null,
        )
    }
}
