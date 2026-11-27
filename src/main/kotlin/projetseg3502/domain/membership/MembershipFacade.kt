package projetseg3502.domain.membership

import projetseg3502.application.services.Clock
import projetseg3502.application.services.DomainEventEmitter

class MembershipFacade(
    private val hikerFactory: HikerFactory,
    private val hikerRepository: HikerRepository,
    private val eventEmitter: DomainEventEmitter,
    private val clock: Clock,
) {
    fun registerHiker(profile: HikerProfile, invitationCode: InvitationCode): Hiker {
        require(hikerRepository.isInvitationCodeValid(invitationCode)) { "Code d'invitation invalide" }
        require(hikerRepository.findByEmail(profile.email) == null) { "Courriel déjà utilisé" }
        if (profile.isMinorOn(clock.today())) {
            require(profile.legalGuardian != null) { "Un tuteur légal est requis pour un randonneur mineur" }
        }

        val hiker = hikerFactory.create(profile, invitationCode)
        hikerRepository.save(hiker)
        eventEmitter.emit(HikerRegistered(hiker.id, hiker.email, clock.now()))
        return hiker
    }

    fun updateProfile(hikerId: HikerId, update: HikerProfile): Hiker {
        val hiker = hikerRepository.findById(hikerId) ?: error("Randonneur introuvable : $hikerId")
        hiker.updateProfile(update)
        hikerRepository.save(hiker)
        return hiker
    }

    fun changeMembershipStatus(hikerId: HikerId, newStatus: MembershipStatus, administratorId: HikerId): Hiker {
        val hiker = hikerRepository.findById(hikerId) ?: error("Randonneur introuvable : $hikerId")
        val previous = hiker.status
        hiker.changeStatus(newStatus)
        hikerRepository.save(hiker)
        eventEmitter.emit(MembershipStatusChanged(hiker.id, previous, newStatus, administratorId, clock.now()))
        return hiker
    }

    fun grantOrganizerCertification(
        hikerId: HikerId,
        certification: OrganizerCertification,
        administratorId: HikerId,
    ): Hiker {
        val hiker = hikerRepository.findById(hikerId) ?: error("Randonneur introuvable : $hikerId")
        hiker.grantCertification(certification)
        hikerRepository.save(hiker)
        eventEmitter.emit(OrganizerCertificationGranted(hiker.id, certification, administratorId, clock.now()))
        return hiker
    }

    fun find(hikerId: HikerId): Hiker? = hikerRepository.findById(hikerId)
    fun findByEmail(email: Email): Hiker? = hikerRepository.findByEmail(email)
}
