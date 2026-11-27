package projetseg3502.stubs

import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerRepository
import projetseg3502.domain.membership.InvitationCode

class InMemoryHikerRepository : HikerRepository {
    private val storage = mutableMapOf<HikerId, Hiker>()
    private val validCodes = mutableSetOf<String>()

    override fun save(hiker: Hiker) { storage[hiker.id] = hiker }
    override fun findById(id: HikerId): Hiker? = storage[id]
    override fun findByEmail(email: Email): Hiker? = storage.values.firstOrNull { it.email == email }
    override fun isInvitationCodeValid(code: InvitationCode): Boolean = code.value in validCodes

    fun seed(hiker: Hiker) { storage[hiker.id] = hiker }
    fun addValidCode(code: String) { validCodes += code }
    fun clear() { storage.clear(); validCodes.clear() }
}
