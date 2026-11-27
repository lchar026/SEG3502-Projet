package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.SendHikeReminderDto
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.aHiker
import projetseg3502.stepdefs.TestFixtures.anOrganizer

class SendHikeReminderSteps(private val world: TestWorld) {

    @Etantdonné("une randonnée planifiée requiert l'envoi d'un avis")
    fun randonneeRequiertAvis() {
        prepareHikeWithParticipants(name = "Rando Gatineau")
    }

    @Etantdonné("une randonnée a le statut {string}")
    fun randonneeAStatutSansNom(statutStr: String) {
        prepareHikeWithParticipants(name = "Rando Rappel")
        val hike = requireNotNull(world.currentHike)
        when (statutStr.lowercase()) {
            "annulée", "annulee" -> {
                hike.cancel(projetseg3502.domain.hikelifecycle.CancellationReason("Préparation du scénario"))
                world.hikeRepository.save(hike)
            }
            else -> error("Statut non supporté : $statutStr")
        }
    }

    @Quand("le système déclenche l'envoi du rappel pour cette randonnée")
    fun systemeDeclencheEnvoi() {
        val hike = requireNotNull(world.currentHike)
        world.capture {
            world.sendHikeReminder.sendReminder(SendHikeReminderDto(hikeId = hike.id.value))
        }
    }

    @Alors("une notification est transmise à l'ensemble des marcheurs inscrits")
    fun notificationTransmise() {
        check(world.lastException == null) { "Erreur lors de l'envoi : ${world.lastException?.message}" }
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val expected = hike.notifiedHikerIds().size
        check(world.email.sent.size == expected) {
            "Courriels envoyés : ${world.email.sent.size}, attendus : $expected"
        }
    }

    @Etantdonné("une randonnée est prévue demain")
    fun randonneePrevueDemain() {
        prepareHikeWithParticipants(name = "Rando Gatineau")
        val hike = requireNotNull(world.currentHike)
        world.clock.set(hike.date.startDateTime.minusDays(1).withHour(8).withMinute(0))
    }

    @Et("le service météo prévoit de la pluie au point de départ")
    fun servicePluie() {
        world.weather.setRain()
    }

    @Quand("le système envoie le rappel")
    fun systemeEnvoieRappel() {
        val hike = requireNotNull(world.currentHike)
        world.capture {
            world.sendHikeReminder.sendReminder(SendHikeReminderDto(hikeId = hike.id.value))
        }
    }

    @Alors("le courriel inclut un avertissement météorologique")
    fun courrielAvecAvertissement() {
        check(world.email.sent.isNotEmpty()) { "Aucun courriel envoyé" }
        check(world.email.sent.all { it.body.contains("Avertissement météo") }) {
            "Un courriel n'inclut pas l'avertissement météo : ${world.email.sent.map { it.body }}"
        }
    }

    @Et("le service météo ne répond pas")
    fun serviceMeteoIndisponible() {
        world.weather.setUnavailable()
    }

    @Alors("le courriel est envoyé sans avertissement météorologique")
    fun courrielSansAvertissement() {
        check(world.email.sent.isNotEmpty()) { "Aucun courriel envoyé" }
        check(world.email.sent.none { it.body.contains("Avertissement météo") }) {
            "Un courriel inclut un avertissement météo alors que le service est indisponible"
        }
    }

    @Quand("le système traite les rappels à envoyer")
    fun systemeTraiteLesRappels() {
        val hike = requireNotNull(world.currentHike)
        world.capture {
            world.sendHikeReminder.sendReminder(SendHikeReminderDto(hikeId = hike.id.value))
        }
    }

    @Alors("aucun courriel n'est envoyé pour cette randonnée")
    fun aucunCourrielEnvoye() {
        check(world.email.sent.isEmpty()) {
            "Des courriels ont été envoyés alors qu'aucun n'aurait dû l'être : ${world.email.sent.size}"
        }
    }

    private fun prepareHikeWithParticipants(name: String) {
        val organizer = anOrganizer(id = "org-reminder")
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = name, organizer = organizer, capacity = 5)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[name] = hike

        repeat(2) { idx ->
            val hiker = aHiker(id = "hiker-reminder-${idx + 1}")
            world.hikerRepository.seed(hiker)
            hike.registerHiker(
                registrationId = world.hikeFactory.nextRegistrationId(),
                hikerId = hiker.id,
                now = hike.date.startDateTime.minusDays(10),
            )
        }
        world.hikeRepository.save(hike)
    }
}
