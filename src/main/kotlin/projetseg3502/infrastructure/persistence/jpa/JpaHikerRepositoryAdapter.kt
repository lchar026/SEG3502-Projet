package projetseg3502.infrastructure.persistence.jpa

import jakarta.annotation.PostConstruct
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Repository
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.HikerRepository
import projetseg3502.domain.membership.InvitationCode
import projetseg3502.domain.membership.LegalGuardian
import projetseg3502.domain.membership.OrganizerCertification

@Repository
@Profile("jpa")
class JpaHikerRepositoryAdapter(
    private val hikerJpa: HikerJpaRepository,
    private val invitationJpa: InvitationCodeJpaRepository,
) : HikerRepository {

    @PostConstruct
    fun seedDefaultInvitationCode() {
        val defaultCode = "CAIRN-INVITE"
        if (!invitationJpa.existsById(defaultCode)) {
            invitationJpa.save(InvitationCodeEntity(code = defaultCode))
        }
    }

    override fun save(hiker: Hiker) {
        hikerJpa.save(toEntity(hiker))
    }

    override fun findById(id: HikerId): Hiker? = hikerJpa.findById(id.value).orElse(null)?.let(::toDomain)

    override fun findByEmail(email: Email): Hiker? = hikerJpa.findByEmail(email.value)?.let(::toDomain)

    override fun isInvitationCodeValid(code: InvitationCode): Boolean = invitationJpa.existsById(code.value)

    private fun toEntity(hiker: Hiker): HikerEntity = HikerEntity(
        id = hiker.id.value,
        email = hiker.profile.email.value,
        firstName = hiker.profile.firstName,
        lastName = hiker.profile.lastName,
        phone = hiker.profile.phone,
        address = hiker.profile.address,
        dateOfBirth = hiker.profile.dateOfBirth,
        skillLevel = hiker.profile.skillLevel,
        emergencyContactName = hiker.profile.emergencyContact.name,
        emergencyContactPhone = hiker.profile.emergencyContact.phone,
        legalGuardian = hiker.profile.legalGuardian?.name,
        membershipStatus = hiker.status,
        certificateNumber = hiker.certification?.certificateNumber,
        certificationLevel = hiker.certification?.level,
        certificationIssueDate = hiker.certification?.issueDate,
        certificationExpiryDate = hiker.certification?.expiryDate,
    )

    private fun toDomain(entity: HikerEntity): Hiker = Hiker.rehydrate(
        id = HikerId(entity.id),
        profile = HikerProfile(
            email = Email(entity.email),
            firstName = entity.firstName,
            lastName = entity.lastName,
            phone = entity.phone,
            address = entity.address,
            dateOfBirth = entity.dateOfBirth,
            skillLevel = entity.skillLevel,
            emergencyContact = EmergencyContact(entity.emergencyContactName, entity.emergencyContactPhone),
            legalGuardian = entity.legalGuardian?.let(::LegalGuardian),
        ),
        status = entity.membershipStatus,
        certification = entity.certificateNumber?.let { number ->
            OrganizerCertification(
                certificateNumber = number,
                level = requireNotNull(entity.certificationLevel),
                issueDate = requireNotNull(entity.certificationIssueDate),
                expiryDate = requireNotNull(entity.certificationExpiryDate),
            )
        },
    )
}
