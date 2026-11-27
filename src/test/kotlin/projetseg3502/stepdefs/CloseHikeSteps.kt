package projetseg3502.stepdefs

import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.CancelSignUpDto
import projetseg3502.application.dtos.queries.CloseHikeDto
import projetseg3502.application.dtos.queries.SignUpForHikeDto
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.aHiker
import projetseg3502.stepdefs.TestFixtures.anOrganizer

class CloseHikeSteps(private val world: TestWorld) {

    @Etantdonné("une randonnée {string} est ouverte")
    fun randonneeOuverte(hikeName: String) {
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike
    }

    @Et("sa date limite d'inscription est atteinte")
    fun dateLimiteAtteinte() {
        val hike = requireNotNull(world.currentHike)
        world.clock.set(hike.registrationDeadline.value.plusDays(1).atTime(8, 0))
    }

    @Quand("le système ferme la randonnée")
    fun systemeFermeRandonnee() {
        val hike = requireNotNull(world.currentHike)
        world.capture {
            world.closeHike.close(CloseHikeDto(hikeId = hike.id.value))
        }
    }

    @Quand("un randonneur tente de s'y inscrire")
    fun randonneurTenteSinscrire() {
        val hike = requireNotNull(world.currentHike)
        val hiker = aHiker(id = "hiker-close-1")
        world.hikerRepository.seed(hiker)
        world.capture {
            world.signUpForHike.signUp(
                SignUpForHikeDto(hikerId = hiker.id.value, hikeId = hike.id.value)
            )
        }
    }

    @Quand("un randonneur tente d'annuler son inscription")
    fun randonneurTenteAnnulerSonInscription() {
        val hike = requireNotNull(world.currentHike)
        val registration = hike.registrations.firstOrNull()
        val hiker = world.hikersByAlias["participant"] ?: aHiker(id = "hiker-close-1").also {
            world.hikerRepository.seed(it)
        }
        world.capture {
            world.cancelSignUp.cancel(
                CancelSignUpDto(
                    registrationId = registration?.id?.value ?: "reg-inconnu",
                    hikerId = hiker.id.value,
                )
            )
        }
    }
}
