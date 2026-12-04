package projetseg3502.infrastructure.services

import org.springframework.stereotype.Component
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerFactory
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.InvitationCode
import projetseg3502.domain.membership.MembershipStatus
import java.util.UUID

@Component
class UuidHikerFactory : HikerFactory {
    override fun create(profile: HikerProfile, invitationCode: InvitationCode): Hiker = Hiker(
        id = HikerId(UUID.randomUUID().toString()),
        profile = profile,
        status = MembershipStatus.TEMPORAIRE,
    )
}
