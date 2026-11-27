package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.SignUpForHikeDto
import projetseg3502.domain.hikelifecycle.RegistrationStatus
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.aHiker
import projetseg3502.stepdefs.TestFixtures.anOrganizer

class SignUpForHikeSteps(private val world: TestWorld) {

    @Etantdonné("un marcheur avec l'identifiant {string} est connecté au système")
    fun marcheurConnecte(hikerId: String) {
        val hiker = aHiker(id = hikerId)
        world.hikerRepository.seed(hiker)
        world.currentHiker = hiker
    }

    @Et("il existe une randonnée nommée {string} avec des places disponibles")
    fun randonneeAvecPlaces(hikeName: String) {
        val organizer = anOrganizer(id = "org-signup")
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer, capacity = 10)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike
    }

    @Quand("le marcheur demande à s'inscrire à la randonnée {string}")
    fun marcheurDemandeInscription(hikeName: String) {
        val hike = requireNotNull(world.hikesByName[hikeName])
        val hiker = requireNotNull(world.currentHiker)
        world.capture {
            world.signUpForHike.signUp(
                SignUpForHikeDto(hikerId = hiker.id.value, hikeId = hike.id.value)
            )
        }
    }

    @Alors("l'inscription doit être confirmée et le marcheur est ajouté à la liste des participants")
    fun inscriptionConfirmee() {
        check(world.lastException == null) { "Inscription refusée : ${world.lastException?.message}" }
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val hiker = requireNotNull(world.currentHiker)
        val reg = hike.registrations.firstOrNull { it.hikerId == hiker.id }
        checkNotNull(reg) { "Aucune inscription enregistrée pour ${hiker.id.value}" }
        check(reg.status == RegistrationStatus.CONFIRMEE) {
            "Statut d'inscription attendu CONFIRMEE, obtenu ${reg.status}"
        }
    }
}
