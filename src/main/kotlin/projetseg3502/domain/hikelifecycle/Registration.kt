package projetseg3502.domain.hikelifecycle

import projetseg3502.domain.membership.HikerId
import java.time.LocalDateTime

class Registration internal constructor(
    val id: RegistrationId,
    val hikerId: HikerId,
    val signUpDate: LocalDateTime,
    status: RegistrationStatus,
    position: WaitlistPosition? = null,
) {
    var status: RegistrationStatus = status
        private set

    var position: WaitlistPosition? = position
        private set

    internal fun confirm() {
        check(status == RegistrationStatus.EN_ATTENTE) { "Seule une inscription en attente peut être confirmée" }
        status = RegistrationStatus.CONFIRMEE
        position = null
    }

    internal fun cancel() {
        check(status != RegistrationStatus.ANNULEE) { "Inscription déjà annulée" }
        status = RegistrationStatus.ANNULEE
    }

    val isActive: Boolean
        get() = status != RegistrationStatus.ANNULEE

    companion object {
        internal fun rehydrate(
            id: RegistrationId,
            hikerId: HikerId,
            signUpDate: LocalDateTime,
            status: RegistrationStatus,
            position: WaitlistPosition?,
        ): Registration = Registration(id, hikerId, signUpDate, status, position)
    }
}
