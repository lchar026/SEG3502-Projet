package projetseg3502.infrastructure.persistence.jpa

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.SkillLevel
import java.time.LocalDate

@Entity
@Table(name = "hikers")
class HikerEntity(
    @Id
    @Column(length = 64)
    var id: String = "",

    @Column(nullable = false, unique = true, length = 200)
    var email: String = "",

    @Column(nullable = false, length = 100)
    var firstName: String = "",

    @Column(nullable = false, length = 100)
    var lastName: String = "",

    @Column(nullable = false, length = 40)
    var phone: String = "",

    @Column(nullable = false, length = 300)
    var address: String = "",

    @Column(nullable = false)
    var dateOfBirth: LocalDate = LocalDate.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var skillLevel: SkillLevel = SkillLevel.NOVICE,

    @Column(nullable = false, length = 100)
    var emergencyContactName: String = "",

    @Column(nullable = false, length = 40)
    var emergencyContactPhone: String = "",

    @Column(length = 100)
    var legalGuardian: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var membershipStatus: MembershipStatus = MembershipStatus.TEMPORAIRE,

    @Column(length = 64)
    var certificateNumber: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var certificationLevel: SkillLevel? = null,

    @Column
    var certificationIssueDate: LocalDate? = null,

    @Column
    var certificationExpiryDate: LocalDate? = null,
)

@Entity
@Table(name = "invitation_codes")
class InvitationCodeEntity(
    @Id
    @Column(length = 64)
    var code: String = "",
)
