package projetseg3502.infrastructure.persistence

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerRepository
import projetseg3502.domain.membership.InvitationCode
import java.util.concurrent.ConcurrentHashMap

@Repository
@Profile("!jpa")
class InMemoryHikerRepositoryBean : HikerRepository {
    private val storage = ConcurrentHashMap<HikerId, Hiker>()
    private val validCodes = mutableSetOf("CAIRN-INVITE")

    override fun save(hiker: Hiker) { storage[hiker.id] = hiker }
    override fun findById(id: HikerId): Hiker? = storage[id]
    override fun findByEmail(email: Email): Hiker? = storage.values.firstOrNull { it.email == email }
    override fun isInvitationCodeValid(code: InvitationCode): Boolean = code.value in validCodes
}
