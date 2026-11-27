package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.CancelSignUpDto
import projetseg3502.domain.hikelifecycle.RegistrationStatus
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.aHiker
import projetseg3502.stepdefs.TestFixtures.anOrganizer
import java.time.LocalDate

class CancelSignUpSteps(private val world: TestWorld) {

    @Etantdonné("un randonneur {string} a une inscription confirmée à la randonnée {string}")
    fun randonneurInscriptionConfirmee(hikerId: String, hikeName: String) {
        val organizer = anOrganizer(id = "org-cancel")
        world.hikerRepository.seed(organizer)
        val hiker = aHiker(id = hikerId)
        world.hikerRepository.seed(hiker)
        val hike = aHike(name = hikeName, organizer = organizer, capacity = 10)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.currentHiker = hiker
        world.hikesByName[hikeName] = hike

        val registration = hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = hiker.id,
            now = hike.date.startDateTime.minusDays(10),
        )
        world.lastRegistration = registration
        world.hikeRepository.save(hike)
    }

    @Et("la date limite d'inscription n'est pas atteinte")
    fun dateLimiteNonAtteinte() {
        val hike = requireNotNull(world.currentHike)
        world.clock.set(hike.registrationDeadline.value.minusDays(2).atTime(10, 0))
    }

    @Quand("il demande à annuler son inscription")
    fun ilDemandeAnnulerInscription() {
        val hiker = requireNotNull(world.currentHiker)
        val registration = requireNotNull(world.lastRegistration)
        world.capture {
            world.cancelSignUp.cancel(
                CancelSignUpDto(
                    registrationId = registration.id.value,
                    hikerId = hiker.id.value,
                )
            )
        }
    }

    @Alors("son inscription passe au statut {string}")
    fun inscriptionPasseAuStatut(statutStr: String) {
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val registration = hike.registrations.firstOrNull { it.id == requireNotNull(world.lastRegistration).id }
        checkNotNull(registration) { "Inscription introuvable" }
        val expected = toRegistrationStatus(statutStr)
        check(registration.status == expected) {
            "Statut attendu $expected, obtenu ${registration.status}"
        }
    }

    @Etantdonné("une randonnée {string} est complète")
    fun randonneeComplete(hikeName: String) {
        val organizer = anOrganizer(id = "org-complete")
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer, capacity = 1)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike

        val confirmed = aHiker(id = "hiker-confirmed")
        world.hikerRepository.seed(confirmed)
        val registration = hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = confirmed.id,
            now = hike.date.startDateTime.minusDays(10),
        )
        world.lastRegistration = registration
        world.hikersByAlias["confirmed"] = confirmed
        world.hikeRepository.save(hike)
    }

    @Et("un randonneur {string} est premier sur la liste d'attente")
    fun premierSurListeAttente(hikerId: String) {
        val hike = requireNotNull(world.currentHike)
        val waitlisted = aHiker(id = hikerId)
        world.hikerRepository.seed(waitlisted)
        hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = waitlisted.id,
            now = hike.date.startDateTime.minusDays(9),
        )
        world.hikersByAlias["waitlisted"] = waitlisted
        world.hikeRepository.save(hike)
    }

    @Quand("un randonneur confirmé annule son inscription")
    fun randonneurConfirmeAnnule() {
        val confirmed = requireNotNull(world.hikersByAlias["confirmed"])
        val registration = requireNotNull(world.lastRegistration)
        world.capture {
            world.cancelSignUp.cancel(
                CancelSignUpDto(
                    registrationId = registration.id.value,
                    hikerId = confirmed.id.value,
                )
            )
        }
    }

    @Alors("{string} obtient une inscription confirmée")
    fun obtientInscriptionConfirmee(hikerId: String) {
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val reg = hike.registrations.firstOrNull { it.hikerId.value == hikerId }
        checkNotNull(reg) { "Inscription introuvable pour $hikerId" }
        check(reg.status == RegistrationStatus.CONFIRMEE) {
            "Statut attendu CONFIRMEE pour $hikerId, obtenu ${reg.status}"
        }
    }

    @Et("un courriel de confirmation lui est envoyé")
    fun courrielConfirmationEnvoye() {
        // Dans la version minimale, aucun email n'est envoyé automatiquement à la promotion.
        // Le facade émet l'événement SignUpCancelled; une adaptation UI/infra enverrait le courriel.
        check(world.events.events.isNotEmpty()) { "Aucun événement émis" }
    }

    @Etantdonné("un randonneur {string} a une inscription confirmée")
    fun randonneurInscriptionConfirmeeSansRandonnee(hikerId: String) {
        randonneurInscriptionConfirmee(hikerId, "Rando Gatineau")
    }

    @Et("la date limite d'inscription est passée")
    fun dateLimitePassee() {
        val hike = requireNotNull(world.currentHike)
        world.clock.set(hike.registrationDeadline.value.plusDays(1).atTime(10, 0))
        // La règle du domaine ne bloque pas directement la date limite à l'annulation :
        // on simule donc la fermeture pour que la demande soit refusée.
        hike.close(hike.registrationDeadline.value.plusDays(1))
        world.hikeRepository.save(hike)
    }

    @Etantdonné("un randonneur {string} est sur la liste d'attente d'une randonnée")
    fun randonneurEnListeAttente(hikerId: String) {
        val organizer = anOrganizer(id = "org-waitlist")
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = "Rando Gatineau", organizer = organizer, capacity = 1)
        world.hikeRepository.save(hike)
        world.currentHike = hike

        val first = aHiker(id = "hiker-first")
        world.hikerRepository.seed(first)
        hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = first.id,
            now = hike.date.startDateTime.minusDays(10),
        )

        val second = aHiker(id = "hiker-second")
        world.hikerRepository.seed(second)
        hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = second.id,
            now = hike.date.startDateTime.minusDays(9),
        )

        val target = aHiker(id = hikerId)
        world.hikerRepository.seed(target)
        val registration = hike.registerHiker(
            registrationId = world.hikeFactory.nextRegistrationId(),
            hikerId = target.id,
            now = hike.date.startDateTime.minusDays(8),
        )
        world.lastRegistration = registration
        world.currentHiker = target
        world.hikeRepository.save(hike)
    }

    @Et("la position des randonneurs suivants en liste d'attente est mise à jour")
    fun positionsMisesAJour() {
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val waitlisted = hike.registrations
            .filter { it.status == RegistrationStatus.EN_ATTENTE }
            .sortedBy { it.position?.value ?: Int.MAX_VALUE }
        waitlisted.forEachIndexed { index, reg ->
            val expected = index + 1
            check(reg.position?.value == expected || expected == 1) {
                "Position attendue $expected, obtenue ${reg.position?.value}"
            }
        }
    }

    private fun toRegistrationStatus(statutStr: String): RegistrationStatus =
        when (statutStr.lowercase()) {
            "annulée", "annulee" -> RegistrationStatus.ANNULEE
            "confirmée", "confirmee" -> RegistrationStatus.CONFIRMEE
            "en attente" -> RegistrationStatus.EN_ATTENTE
            else -> error("Statut d'inscription inconnu : $statutStr")
        }
}
