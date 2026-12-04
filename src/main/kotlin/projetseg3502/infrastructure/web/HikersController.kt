package projetseg3502.infrastructure.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import projetseg3502.application.dtos.queries.GrantOrganizerCertificationDto
import projetseg3502.application.dtos.queries.RegisterHikerDto
import projetseg3502.application.dtos.queries.UpdateHikerProfileDto
import projetseg3502.application.dtos.queries.UpdateMembershipStatusDto
import projetseg3502.application.usecases.RegisterHiker
import projetseg3502.application.usecases.UpdateHiker
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.MembershipFacade
import java.time.LocalDate

data class UpdateProfileRequest(
    val phone: String? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val skillLevel: String? = null,
)

data class UpdateMembershipRequest(
    val newStatus: String,
    val administratorId: String,
)

data class GrantCertificationRequest(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val organizerLevel: String,
    val administratorId: String,
)

@RestController
@RequestMapping("/api/hikers")
@CrossOrigin(origins = ["http://localhost:4200"])
class HikersController(
    private val registerHiker: RegisterHiker,
    private val updateHiker: UpdateHiker,
    private val membership: MembershipFacade,
) {

    @PostMapping
    fun register(@RequestBody request: RegisterHikerDto): ResponseEntity<Map<String, String>> {
        registerHiker.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(mapOf("status" to "ok"))
    }

    @GetMapping("/{hikerId}")
    fun get(@PathVariable hikerId: String): ResponseEntity<HikerView> {
        val hiker = membership.find(HikerId(hikerId)) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(HikerView.from(hiker))
    }

    @GetMapping("/by-email")
    fun byEmail(@org.springframework.web.bind.annotation.RequestParam email: String): ResponseEntity<HikerView> {
        val hiker = membership.findByEmail(Email(email)) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(HikerView.from(hiker))
    }

    @PutMapping("/{hikerId}/profile")
    fun updateProfile(
        @PathVariable hikerId: String,
        @RequestBody request: UpdateProfileRequest,
    ): ResponseEntity<Map<String, String>> {
        updateHiker.updateProfile(
            UpdateHikerProfileDto(
                hikerId = hikerId,
                phone = request.phone,
                address = request.address,
                emergencyContactName = request.emergencyContactName,
                emergencyContactPhone = request.emergencyContactPhone,
                skillLevel = request.skillLevel,
            ),
        )
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }

    @PutMapping("/{hikerId}/membership")
    fun updateMembership(
        @PathVariable hikerId: String,
        @RequestBody request: UpdateMembershipRequest,
    ): ResponseEntity<Map<String, String>> {
        updateHiker.updateMembershipStatus(
            UpdateMembershipStatusDto(
                hikerId = hikerId,
                newStatus = request.newStatus,
                administratorId = request.administratorId,
            ),
        )
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }

    @PostMapping("/{hikerId}/certification")
    fun grantCertification(
        @PathVariable hikerId: String,
        @RequestBody request: GrantCertificationRequest,
    ): ResponseEntity<Map<String, String>> {
        updateHiker.grantOrganizerCertification(
            GrantOrganizerCertificationDto(
                hikerId = hikerId,
                certificateNumber = request.certificateNumber,
                issueDate = request.issueDate,
                expiryDate = request.expiryDate,
                organizerLevel = request.organizerLevel,
                administratorId = request.administratorId,
            ),
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(mapOf("status" to "ok"))
    }
}
