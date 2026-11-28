package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.RegisterHikerDto
import projetseg3502.application.usecases.RegisterHiker
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.InvitationCode
import projetseg3502.domain.membership.LegalGuardian
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.membership.SkillLevel

class RegisterHikerImpl(
    private val membership: MembershipFacade,
) : RegisterHiker {
    override fun register(request: RegisterHikerDto) {
        require(request.waiverAccepted) { "La décharge de responsabilité doit être acceptée" }

        val profile = HikerProfile(
            email = Email(request.email),
            firstName = request.firstName,
            lastName = request.lastName,
            phone = request.phone,
            address = request.address,
            dateOfBirth = request.dateOfBirth,
            skillLevel = SkillLevel.fromString(request.skillLevel),
            emergencyContact = EmergencyContact(
                name = request.emergencyContactName,
                phone = request.emergencyContactPhone,
            ),
            legalGuardian = request.guardianName?.takeIf { it.isNotBlank() }?.let { LegalGuardian(it) },
        )

        membership.registerHiker(profile, InvitationCode(request.invitationCode))
    }
}
