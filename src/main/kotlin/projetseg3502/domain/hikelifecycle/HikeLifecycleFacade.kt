package projetseg3502.domain.hikelifecycle

import projetseg3502.application.services.Clock
import projetseg3502.application.services.DomainEventEmitter
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.trailcatalog.Trail
import java.time.temporal.ChronoUnit

class HikeLifecycleFacade(
    private val hikeFactory: HikeFactory,
    private val hikeRepository: HikeRepository,
    private val eventEmitter: DomainEventEmitter,
    private val clock: Clock,
) {
    fun createHike(draft: HikeDraft, organizer: Hiker, trail: Trail): Hike {
        require(organizer.id == draft.organizerId) { "L'organisateur ne correspond pas à l'id du brouillon" }
        require(trail.id == draft.trailId) { "Le sentier ne correspond pas à l'id du brouillon" }

        val hikeDate = draft.date.date()
        require(organizer.canOrganizeAtLevel(trail.difficulty.requiredLevel(), hikeDate)) {
            "Certification de l'organisateur insuffisante ou expirée"
        }
        require(trail.allowsHiking()) { "Ce sentier n'autorise pas la randonnée" }
        require(trail.isOpenOn(hikeDate)) { "Sentier fermé à la date demandée" }
        require(hikeDate.isAfter(draft.registrationDeadline.value)) {
            "La date limite d'inscription doit précéder la date de la randonnée"
        }
        val daysBetween = ChronoUnit.DAYS.between(draft.registrationDeadline.value, hikeDate)
        require(daysBetween <= 14) { "La date limite d'inscription doit être à moins de deux semaines de la randonnée" }

        val hike = hikeFactory.create(draft)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCreated(hike.id, hike.organizerId, hike.trailId, clock.now()))
        return hike
    }

    fun cancelHike(hikeId: HikeId, reason: CancellationReason): Hike {
        val hike = hikeRepository.findById(hikeId) ?: error("Randonnée introuvable : $hikeId")
        hike.cancel(reason)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeCancelled(hike.id, reason, hike.notifiedHikerIds(), clock.now()))
        return hike
    }

    fun closeHike(hikeId: HikeId): Hike {
        val hike = hikeRepository.findById(hikeId) ?: error("Randonnée introuvable : $hikeId")
        hike.close(clock.today())
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(hike.id, clock.now()))
        return hike
    }

    fun signUp(hikeId: HikeId, hiker: Hiker): Registration {
        require(hiker.status.canSignUpForHikes) { "Statut d'adhésion ne permet pas l'inscription : ${hiker.status}" }
        val hike = hikeRepository.findById(hikeId) ?: error("Randonnée introuvable : $hikeId")
        val registration = hike.registerHiker(
            registrationId = hikeFactory.nextRegistrationId(),
            hikerId = hiker.id,
            now = clock.now(),
        )
        hikeRepository.save(hike)
        eventEmitter.emit(
            HikerSignedUp(
                hikeId = hike.id,
                hikerId = hiker.id,
                registrationId = registration.id,
                waitlisted = registration.status == RegistrationStatus.EN_ATTENTE,
                occurredOn = clock.now(),
            )
        )
        return registration
    }

    fun cancelSignUp(hikeId: HikeId, registrationId: RegistrationId, requesterId: HikerId): Hike {
        val hike = hikeRepository.findById(hikeId) ?: error("Randonnée introuvable : $hikeId")
        hike.cancelRegistration(registrationId, requesterId)
        hikeRepository.save(hike)
        eventEmitter.emit(SignUpCancelled(hike.id, requesterId, registrationId, clock.now()))
        return hike
    }

    fun recordReminderSent(hikeId: HikeId, recipientCount: Int, weatherWarningIncluded: Boolean) {
        val hike = hikeRepository.findById(hikeId) ?: error("Randonnée introuvable : $hikeId")
        eventEmitter.emit(ReminderSent(hike.id, recipientCount, weatherWarningIncluded, clock.now()))
    }

    fun find(hikeId: HikeId): Hike? = hikeRepository.findById(hikeId)
    fun listAll(): List<Hike> = hikeRepository.findAll()

    
}
