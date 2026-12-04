package projetseg3502.domain.hikelifecycle

import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.trailcatalog.TrailId
import java.time.LocalDate
import java.time.LocalDateTime

class Hike internal constructor(
    val id: HikeId,
    val organizerId: HikerId,
    val trailId: TrailId,
    details: HikeDetails,
    val date: HikeDate,
    val registrationDeadline: RegistrationDeadline,
    val capacity: MaxParticipants,
) {
    var details: HikeDetails = details
        private set

    var status: HikeStatus = HikeStatus.OUVERTE
        private set

    var cancellationReason: CancellationReason? = null
        private set

    private val _registrations: MutableList<Registration> = mutableListOf()
    val registrations: List<Registration> get() = _registrations.toList()

    val confirmedCount: Int get() = _registrations.count { it.status == RegistrationStatus.CONFIRMEE }
    val waitingCount: Int get() = _registrations.count { it.status == RegistrationStatus.EN_ATTENTE }

    fun hasActiveRegistrationFor(hikerId: HikerId): Boolean =
        _registrations.any { it.hikerId == hikerId && it.isActive }

    fun registerHiker(
        registrationId: RegistrationId,
        hikerId: HikerId,
        now: LocalDateTime,
    ): Registration {
        check(status == HikeStatus.OUVERTE || status == HikeStatus.COMPLETE) {
            "Inscription impossible — statut $status"
        }
        require(!hasActiveRegistrationFor(hikerId)) { "Randonneur déjà inscrit" }
        require(!isDeadlinePassed(now.toLocalDate())) { "Date limite d'inscription dépassée" }

        val registration = if (confirmedCount < capacity.value) {
            Registration(registrationId, hikerId, now, RegistrationStatus.CONFIRMEE)
        } else {
            Registration(registrationId, hikerId, now, RegistrationStatus.EN_ATTENTE, WaitlistPosition(waitingCount + 1))
        }
        _registrations += registration
        if (confirmedCount == capacity.value && status == HikeStatus.OUVERTE) {
            status = HikeStatus.COMPLETE
        }
        return registration
    }

    fun cancelRegistration(registrationId: RegistrationId, requesterId: HikerId) {
        check(status == HikeStatus.OUVERTE || status == HikeStatus.COMPLETE) {
            "Annulation impossible — statut $status"
        }
        val registration = _registrations.firstOrNull { it.id == registrationId }
            ?: error("Inscription introuvable")
        require(registration.hikerId == requesterId) { "Seul le randonneur inscrit peut annuler" }

        registration.cancel()
        promoteFromWaitlist()
        if (confirmedCount < capacity.value && status == HikeStatus.COMPLETE) {
            status = HikeStatus.OUVERTE
        }
    }

    private fun promoteFromWaitlist() {
        while (confirmedCount < capacity.value) {
            val next = _registrations
                .filter { it.status == RegistrationStatus.EN_ATTENTE }
                .minByOrNull { it.position?.value ?: Int.MAX_VALUE } ?: break
            next.confirm()
        }
    }

    fun close(now: LocalDate) {
        check(status == HikeStatus.OUVERTE || status == HikeStatus.COMPLETE) {
            "Fermeture impossible — statut $status"
        }
        require(isDeadlinePassed(now)) { "La date limite d'inscription n'est pas atteinte" }
        status = HikeStatus.FERMEE
    }

    fun cancel(reason: CancellationReason) {
        check(status != HikeStatus.TERMINEE) { "Impossible d'annuler une randonnée terminée" }
        check(status != HikeStatus.ANNULEE) { "Randonnée déjà annulée" }
        status = HikeStatus.ANNULEE
        cancellationReason = reason
    }

    fun isDeadlinePassed(today: LocalDate): Boolean =
        !today.isBefore(registrationDeadline.value)

    fun notifiedHikerIds(): List<HikerId> =
        _registrations.filter { it.isActive }.map { it.hikerId }

    companion object {
        internal fun rehydrate(
            id: HikeId,
            organizerId: HikerId,
            trailId: TrailId,
            details: HikeDetails,
            date: HikeDate,
            registrationDeadline: RegistrationDeadline,
            capacity: MaxParticipants,
            status: HikeStatus,
            cancellationReason: CancellationReason?,
            registrations: List<Registration>,
        ): Hike {
            val hike = Hike(id, organizerId, trailId, details, date, registrationDeadline, capacity)
            hike.status = status
            hike.cancellationReason = cancellationReason
            hike._registrations.addAll(registrations)
            return hike
        }
    }
}
