package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.GrantOrganizerCertificationDto
import projetseg3502.application.dtos.queries.UpdateHikerProfileDto
import projetseg3502.application.dtos.queries.UpdateMembershipStatusDto
import projetseg3502.application.usecases.UpdateHiker

class UpdateHikerImpl : UpdateHiker {
    override fun updateProfile(request: UpdateHikerProfileDto): Unit = TODO("Livrable 2 — coéquipier")
    override fun updateMembershipStatus(request: UpdateMembershipStatusDto): Unit = TODO("Livrable 2 — coéquipier")
    override fun grantOrganizerCertification(request: GrantOrganizerCertificationDto): Unit = TODO("Livrable 2 — coéquipier")
}
