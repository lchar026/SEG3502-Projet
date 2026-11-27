package projetseg3502.domain.membership

interface HikerRepository {
    fun save(hiker: Hiker)
    fun findById(id: HikerId): Hiker?
    fun findByEmail(email: Email): Hiker?
    fun isInvitationCodeValid(code: InvitationCode): Boolean
}
