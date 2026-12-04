package projetseg3502.infrastructure.bootstrap

import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import projetseg3502.application.dtos.queries.RegisterHikerDto
import projetseg3502.application.usecases.RegisterHiker
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.OrganizerCertification
import projetseg3502.domain.membership.SkillLevel
import projetseg3502.infrastructure.auth.CredentialsStore
import java.time.LocalDate

@Component
class DemoDataSeeder(
    private val registerHiker: RegisterHiker,
    private val membership: MembershipFacade,
    private val credentialsStore: CredentialsStore,
) : CommandLineRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(vararg args: String?) {
        seedUser("admin@cairn.ca", "admin123", "ADMIN")
        seedHikerWithRole(
            email = "organizer@cairn.ca",
            password = "org123",
            role = "ORGANIZER",
            firstName = "Olga",
            lastName = "Organisatrice",
            skillLevel = "AVANCE",
            promote = true,
        )
        seedHikerWithRole(
            email = "hiker@cairn.ca",
            password = "hiker123",
            role = "HIKER",
            firstName = "Henri",
            lastName = "Randonneur",
            skillLevel = "INTERMEDIAIRE",
            promote = true,
        )
        log.info("[seed] demo accounts: admin@cairn.ca/admin123 | organizer@cairn.ca/org123 | hiker@cairn.ca/hiker123")
    }

    private fun seedUser(email: String, password: String, role: String) {
        if (credentialsStore.find(email) == null) {
            credentialsStore.register(email, password, role)
        }
    }

    private fun seedHikerWithRole(
        email: String,
        password: String,
        role: String,
        firstName: String,
        lastName: String,
        skillLevel: String,
        promote: Boolean,
    ) {
        seedUser(email, password, role)
        if (membership.findByEmail(Email(email)) != null) return

        runCatching {
            registerHiker.register(
                RegisterHikerDto(
                    invitationCode = "CAIRN-INVITE",
                    email = email,
                    firstName = firstName,
                    lastName = lastName,
                    phone = "555-0100",
                    address = "1 chemin du Cairn",
                    dateOfBirth = LocalDate.of(1990, 1, 1),
                    emergencyContactName = "Contact d'urgence",
                    emergencyContactPhone = "555-0199",
                    skillLevel = skillLevel,
                    waiverAccepted = true,
                ),
            )
        }.onFailure { log.warn("[seed] register failed for {}: {}", email, it.message) }

        val hiker = membership.findByEmail(Email(email)) ?: return

        if (promote && hiker.status != MembershipStatus.ACTIF) {
            runCatching {
                membership.changeMembershipStatus(hiker.id, MembershipStatus.ACTIF, hiker.id)
            }.onFailure { log.warn("[seed] activation failed for {}: {}", email, it.message) }
        }

        if (role == "ORGANIZER" && hiker.certification == null) {
            runCatching {
                membership.grantOrganizerCertification(
                    hikerId = hiker.id,
                    certification = OrganizerCertification(
                        certificateNumber = "CERT-${hiker.id.value}",
                        level = SkillLevel.AVANCE,
                        issueDate = LocalDate.now().minusMonths(6),
                        expiryDate = LocalDate.now().plusYears(1),
                    ),
                    administratorId = hiker.id,
                )
            }.onFailure { log.warn("[seed] certification failed for {}: {}", email, it.message) }
        }
    }
}
