package projetseg3502.domain.membership

import java.time.LocalDate

class Hiker internal constructor(
    val id: HikerId,
    profile: HikerProfile,
    status: MembershipStatus,
    certification: OrganizerCertification? = null,
) {
    var profile: HikerProfile = profile
        private set

    var status: MembershipStatus = status
        private set

    var certification: OrganizerCertification? = certification
        private set

    val email: Email get() = profile.email

    fun updateProfile(updated: HikerProfile) {
        profile = updated
    }

    fun changeStatus(new: MembershipStatus) {
        check(status != new) { "Le statut est déjà $new" }
        status = new
    }

    fun grantCertification(new: OrganizerCertification) {
        certification = new
    }

    fun canOrganizeAtLevel(difficulty: SkillLevel, hikeDate: LocalDate): Boolean {
        val cert = certification ?: return false
        return cert.isValidOn(hikeDate) && cert.level.canOrganize(difficulty)
    }

    companion object {
        internal fun rehydrate(
            id: HikerId,
            profile: HikerProfile,
            status: MembershipStatus,
            certification: OrganizerCertification?,
        ): Hiker = Hiker(id, profile, status, certification)
    }
}
