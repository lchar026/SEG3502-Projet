package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Etantdonné
import projetseg3502.domain.hikelifecycle.CancellationReason
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.anOrganizer

class CommonSteps(private val world: TestWorld) {

    @Etantdonné("une randonnée {string} a le statut {string}")
    fun randonneeAStatut(hikeName: String, statutStr: String) {
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike
        when (statutStr.lowercase()) {
            "terminée", "terminee" -> {
                hike.close(hike.registrationDeadline.value.plusDays(1))
                forceStatus(hike, HikeStatus.TERMINEE)
                world.hikeRepository.save(hike)
            }
            "fermée", "fermee" -> {
                hike.close(hike.registrationDeadline.value.plusDays(1))
                world.hikeRepository.save(hike)
            }
            "annulée", "annulee" -> {
                hike.cancel(CancellationReason("Préparation du scénario"))
                world.hikeRepository.save(hike)
            }
            "ouverte" -> { /* statut par défaut */ }
            else -> error("Statut non supporté pour l'initialisation : $statutStr")
        }
    }

    @Alors("le statut de la randonnée passe à {string}")
    fun statutRandonneePasseA(statutStr: String) {
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        val expected = toStatus(statutStr)
        check(hike.status == expected) { "Statut attendu $expected, obtenu ${hike.status}" }
    }

    @Alors("la demande est refusée")
    fun demandeRefusee() {
        check(world.lastException != null) { "La demande aurait dû être refusée" }
    }

    @Alors("l'inscription est refusée")
    fun inscriptionRefusee() {
        check(world.lastException != null) { "L'inscription aurait dû être refusée" }
    }

    @Alors("l'annulation est refusée")
    fun annulationRefusee() {
        check(world.lastException != null) { "L'annulation aurait dû être refusée" }
    }

    private fun toStatus(statutStr: String): HikeStatus = when (statutStr.lowercase()) {
        "annulée", "annulee" -> HikeStatus.ANNULEE
        "fermée", "fermee" -> HikeStatus.FERMEE
        "terminée", "terminee" -> HikeStatus.TERMINEE
        "ouverte" -> HikeStatus.OUVERTE
        "complète", "complete" -> HikeStatus.COMPLETE
        else -> error("Statut inconnu : $statutStr")
    }

    private fun forceStatus(hike: Hike, target: HikeStatus) {
        val field = hike.javaClass.getDeclaredField("status")
        field.isAccessible = true
        field.set(hike, target)
    }
}
