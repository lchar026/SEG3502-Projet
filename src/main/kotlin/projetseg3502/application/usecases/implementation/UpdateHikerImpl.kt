package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.GrantOrganizerCertificationDto
import projetseg3502.application.dtos.queries.UpdateHikerProfileDto
import projetseg3502.application.dtos.queries.UpdateMembershipStatusDto
import projetseg3502.application.services.Clock
import projetseg3502.application.usecases.UpdateHiker
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.OrganizerCertification
import projetseg3502.domain.membership.SkillLevel

class UpdateHikerImpl(
    private val membership: MembershipFacade,
    private val clock: Clock,
) : UpdateHiker {

    private val issuedCertificates = mutableSetOf<String>()

    override fun updateProfile(request: UpdateHikerProfileDto) {
        val hiker = membership.find(HikerId(request.hikerId))
            ?: error("Randonneur introuvable : ${request.hikerId}")

        val updatedProfile = hiker.profile.copy(
            phone = request.phone ?: hiker.profile.phone,
            address = request.address ?: hiker.profile.address,
            skillLevel = request.skillLevel?.let { parseSkillLevel(it) } ?: hiker.profile.skillLevel,
            emergencyContact = if (request.emergencyContactName != null || request.emergencyContactPhone != null) {
                EmergencyContact(
                    name = request.emergencyContactName ?: hiker.profile.emergencyContact.name,
                    phone = request.emergencyContactPhone ?: hiker.profile.emergencyContact.phone,
                )
            } else {
                hiker.profile.emergencyContact
            },
        )

        membership.updateProfile(hiker.id, updatedProfile)
    }

    override fun updateMembershipStatus(request: UpdateMembershipStatusDto) {
        require(request.administratorId.isNotBlank() && request.administratorId != request.hikerId) {
            "Un administrateur autorisé est requis pour modifier le statut d'adhésion"
        }
        val status = parseMembershipStatus(request.newStatus)
        membership.changeMembershipStatus(
            hikerId = HikerId(request.hikerId),
            newStatus = status,
            administratorId = HikerId(request.administratorId),
        )
    }

    override fun grantOrganizerCertification(request: GrantOrganizerCertificationDto) {
        require(request.administratorId.isNotBlank() && request.administratorId != request.hikerId) {
            "Un administrateur autorisé est requis pour attribuer une certification"
        }
        require(request.expiryDate.isAfter(clock.today())) {
            "La certification est déjà expirée"
        }
        require(request.certificateNumber !in issuedCertificates) {
            "Ce numéro de certificat existe déjà : ${request.certificateNumber}"
        }

        val certification = OrganizerCertification(
            certificateNumber = request.certificateNumber,
            level = parseSkillLevel(request.organizerLevel),
            issueDate = request.issueDate,
            expiryDate = request.expiryDate,
        )

        membership.grantOrganizerCertification(
            hikerId = HikerId(request.hikerId),
            certification = certification,
            administratorId = HikerId(request.administratorId),
        )
        issuedCertificates += request.certificateNumber
    }

    private fun parseSkillLevel(raw: String): SkillLevel = when (raw.uppercase()) {
        "DEBUTANT", "DÉBUTANT", "NOVICE" -> SkillLevel.NOVICE
        "INTERMEDIAIRE", "INTERMÉDIAIRE" -> SkillLevel.INTERMEDIAIRE
        "EXPERIMENTE", "EXPÉRIMENTÉ" -> SkillLevel.EXPERIMENTE
        "AVANCE", "AVANCÉ" -> SkillLevel.AVANCE
        else -> SkillLevel.fromString(raw)
    }

    private fun parseMembershipStatus(raw: String): MembershipStatus = when (raw.uppercase()) {
        "TEMPORAIRE" -> MembershipStatus.TEMPORAIRE
        "ACTIF", "ACTIVE" -> MembershipStatus.ACTIF
        "SUSPENDU", "SUSPENDUE" -> MembershipStatus.SUSPENDU
        "EXPIRE", "EXPIRÉ", "EXPIREE", "EXPIRÉE" -> MembershipStatus.EXPIRE
        else -> MembershipStatus.fromString(raw)
    }
}
