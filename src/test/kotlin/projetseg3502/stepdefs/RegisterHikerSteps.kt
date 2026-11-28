package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.RegisterHikerDto
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.SkillLevel
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RegisterHikerSteps(private val world: TestWorld) {

    private var pendingEmail: String = "visiteur@uottawa.ca"
    private var pendingInvitationCode: String = "INV-VALID"
    private var pendingDateOfBirth: LocalDate = LocalDate.of(2000, 1, 1)
    private var pendingGuardianName: String? = null
    private var pendingWaiverAccepted: Boolean = true

    @Etantdonné("qu'un visiteur fournit un courriel valide {string} et un mot de passe")
    fun visiteurFournitCourriel(email: String) {
        pendingEmail = email
        pendingInvitationCode = "INV-VALID"
        world.hikerRepository.addValidCode(pendingInvitationCode)
    }

    @Quand("il soumet sa demande d'inscription au système Cairn")
    fun soumetDemandeInscription() {
        world.capture {
            world.registerHiker.register(buildDto())
        }
    }

    @Alors("son compte de randonneur est créé avec un statut temporaire")
    fun compteCreeStatutTemporaire() {
        assertNull(world.lastException, "L'enregistrement aurait dû réussir : ${world.lastException?.message}")
        val hiker = world.hikerRepository.findByEmail(Email(pendingEmail))
        assertNotNull(hiker, "Le randonneur aurait dû être enregistré")
        assertEquals(MembershipStatus.TEMPORAIRE, hiker.status)
    }

    @Etantdonné("qu'un visiteur soumet un code d'invitation {string}")
    fun visiteurSoumetCode(code: String) {
        pendingInvitationCode = code
    }

    @Et("que ce code n'existe pas dans le système")
    fun codeNexistePas() {
        // Ne pas ajouter pendingInvitationCode dans world.hikerRepository
    }

    @Quand("il tente de s'enregistrer")
    fun tenteEnregistrer() {
        world.capture {
            world.registerHiker.register(buildDto())
        }
    }

    @Alors("l'enregistrement est refusé")
    fun enregistrementRefuse() {
        assertNotNull(world.lastException, "L'enregistrement aurait dû être refusé")
    }

    @Etantdonné("qu'un visiteur mineur tente de s'enregistrer")
    fun visiteurMineur() {
        pendingInvitationCode = "INV-VALID"
        world.hikerRepository.addValidCode(pendingInvitationCode)
        pendingDateOfBirth = world.clock.today().minusYears(16)
    }

    @Et("qu'aucun nom de tuteur légal n'est fourni")
    fun aucunTuteurLegal() {
        pendingGuardianName = null
    }

    @Quand("il soumet la décharge de responsabilité")
    fun soumetDecharge() {
        pendingWaiverAccepted = true
        world.capture {
            world.registerHiker.register(buildDto())
        }
    }

    @Etantdonné("qu'un randonneur existe déjà avec le courriel {string}")
    fun randonneurExisteDeja(email: String) {
        pendingEmail = email
        pendingInvitationCode = "INV-VALID"
        world.hikerRepository.addValidCode(pendingInvitationCode)
        val existingProfile = HikerProfile(
            email = Email(email),
            firstName = "Luc",
            lastName = "Charbonneau",
            phone = "613-555-0100",
            address = "Ottawa, ON",
            dateOfBirth = LocalDate.of(1999, 5, 10),
            skillLevel = SkillLevel.EXPERIMENTE,
            emergencyContact = EmergencyContact("Contact Urgence", "613-555-0199"),
        )
        val existingHiker = world.hikerFactory.create(existingProfile, projetseg3502.domain.membership.InvitationCode(pendingInvitationCode))
        world.hikerRepository.seed(existingHiker)
    }

    @Quand("un nouveau visiteur tente de s'enregistrer avec le même courriel")
    fun nouveauVisiteurMemeCourriel() {
        world.capture {
            world.registerHiker.register(buildDto())
        }
    }

    private fun buildDto() = RegisterHikerDto(
        invitationCode = pendingInvitationCode,
        email = pendingEmail,
        firstName = "Layth",
        lastName = "Zoukaghe",
        phone = "613-555-0123",
        address = "Ottawa, ON",
        dateOfBirth = pendingDateOfBirth,
        emergencyContactName = "Parent Urgence",
        emergencyContactPhone = "613-555-0199",
        skillLevel = "NOVICE",
        waiverAccepted = pendingWaiverAccepted,
        guardianName = pendingGuardianName,
    )
}
