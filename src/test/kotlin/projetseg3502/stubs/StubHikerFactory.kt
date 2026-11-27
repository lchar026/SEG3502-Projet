package projetseg3502.stubs

import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerFactory
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.InvitationCode
import projetseg3502.domain.membership.MembershipStatus

class StubHikerFactory(private var counter: Int = 0) : HikerFactory {
    override fun create(profile: HikerProfile, invitationCode: InvitationCode): Hiker {
        val id = HikerId("hiker-${++counter}")
        return Hiker(id = id, profile = profile, status = MembershipStatus.TEMPORAIRE)
    }
}
