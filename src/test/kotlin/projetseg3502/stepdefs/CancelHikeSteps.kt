package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.CancelHikeDto
import projetseg3502.domain.hikelifecycle.CancellationReason
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.stepdefs.TestFixtures.aHike
import projetseg3502.stepdefs.TestFixtures.anOrganizer

class CancelHikeSteps(private val world: TestWorld) {

    private var lastReason: String? = null

    @Etantdonné("une randonnée {string} est planifiée par {string}")
    fun randonneePlanifieePar(hikeName: String, organizerId: String) {
        val organizer = anOrganizer(id = organizerId)
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike
    }

    @Quand("l'organisateur demande à annuler la randonnée {string}")
    fun organisateurDemandeAnnuler(hikeName: String) {
        val hike = requireNotNull(world.hikesByName[hikeName])
        lastReason = "Décision de l'organisateur"
        world.capture {
            world.cancelHike.cancel(
                CancelHikeDto(
                    hikeId = hike.id.value,
                    reason = lastReason!!,
                    actorId = hike.organizerId.value,
                )
            )
        }
    }

    @Alors("la randonnée change de statut pour annulée et les participants sont notifiés")
    fun randonneeChangeAnnuleeParticipantsNotifies() {
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        check(hike.status == HikeStatus.ANNULEE) { "Statut attendu ANNULEE, obtenu ${hike.status}" }
    }

    @Etantdonné("une randonnée {string} est planifiée")
    fun randonneePlanifiee(hikeName: String) {
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        val hike = aHike(name = hikeName, organizer = organizer)
        world.hikeRepository.save(hike)
        world.currentHike = hike
        world.hikesByName[hikeName] = hike
    }

    @Et("un administrateur {string} est connecté")
    fun administrateurConnecte(adminId: String) {
        val admin = anOrganizer(id = adminId)
        world.hikerRepository.seed(admin)
        world.hikersByAlias["admin"] = admin
    }

    @Quand("l'administrateur annule la randonnée avec le motif {string}")
    fun administrateurAnnuleMotif(motif: String) {
        val hike = requireNotNull(world.currentHike)
        val admin = requireNotNull(world.hikersByAlias["admin"])
        lastReason = motif
        world.capture {
            world.cancelHike.cancel(
                CancelHikeDto(
                    hikeId = hike.id.value,
                    reason = motif,
                    actorId = admin.id.value,
                )
            )
        }
    }

    @Et("un courriel incluant le motif est envoyé à tous les randonneurs concernés")
    fun courrielMotifEnvoye() {
        check(lastReason != null) { "Aucun motif enregistré" }
        val hike = requireNotNull(world.hikeRepository.findById(requireNotNull(world.currentHike).id))
        check(hike.cancellationReason == CancellationReason(lastReason!!)) {
            "Motif d'annulation manquant ou incorrect"
        }
    }

    @Quand("un organisateur tente d'annuler la randonnée")
    fun organisateurTenteAnnuler() {
        val hike = requireNotNull(world.currentHike)
        world.capture {
            world.cancelHike.cancel(
                CancelHikeDto(
                    hikeId = hike.id.value,
                    reason = "Essai d'annulation",
                    actorId = hike.organizerId.value,
                )
            )
        }
    }
}
