package projetseg3502.domain.membership

interface HikerFactory {
    fun create(profile: HikerProfile, invitationCode: InvitationCode): Hiker
}
