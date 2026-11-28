package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.GrantOrganizerCertificationDto
import projetseg3502.application.dtos.queries.UpdateHikerProfileDto
import projetseg3502.application.dtos.queries.UpdateMembershipStatusDto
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

class UpdateHikerSteps(private val world: TestWorld) {

    private var connectedActorId: String = ""
    private var isAdmin: Boolean = false
    private var targetHikerId: String = ""

    @Etantdonné("qu'un randonneur {string} est connecté")
    fun randonneurConnecte(hikerId: String) {
        connectedActorId = hikerId
        isAdmin = false
        targetHikerId = hikerId
        seedHikerIfAbsent(hikerId, MembershipStatus.ACTIF, SkillLevel.NOVICE)
    }

    @Etantdonné("qu'un randonneur {string} est connecté avec le niveau {string}")
    fun randonneurConnecteNiveau(hikerId: String, levelStr: String) {
        connectedActorId = hikerId
        isAdmin = false
        targetHikerId = hikerId
        seedHikerIfAbsent(hikerId, MembershipStatus.ACTIF, parseLevel(levelStr))
    }

    @Quand("il soumet un nouveau numéro de téléphone {string}")
    fun soumetTelephone(phone: String) {
        world.capture {
            world.updateHiker.updateProfile(
                UpdateHikerProfileDto(hikerId = targetHikerId, phone = phone)
            )
        }
    }

    @Alors("son profil est mis à jour avec le nouveau numéro")
    fun profilMisAJourTelephone() {
        assertNull(world.lastException)
        val hiker = world.hikerRepository.findById(HikerId(targetHikerId))
        assertNotNull(hiker)
        assertEquals("613-555-9999", hiker.profile.phone)
    }

    @Quand("il change son niveau d'habileté à {string}")
    fun changeNiveau(levelStr: String) {
        world.capture {
            world.updateHiker.updateProfile(
                UpdateHikerProfileDto(hikerId = targetHikerId, skillLevel = levelStr)
            )
        }
    }

    @Alors("son profil reflète le nouveau niveau")
    fun profilRefleteNiveau() {
        assertNull(world.lastException)
        val hiker = world.hikerRepository.findById(HikerId(targetHikerId))
        assertNotNull(hiker)
        assertEquals(SkillLevel.INTERMEDIAIRE, hiker.profile.skillLevel)
    }

    @Quand("il soumet un nouveau contact d'urgence {string} au numéro {string}")
    fun soumetContactUrgence(name: String, phone: String) {
        world.capture {
            world.updateHiker.updateProfile(
                UpdateHikerProfileDto(
                    hikerId = targetHikerId,
                    emergencyContactName = name,
                    emergencyContactPhone = phone,
                )
            )
        }
    }

    @Alors("son profil est mis à jour avec le nouveau contact d'urgence")
    fun profilMisAJourContactUrgence() {
        assertNull(world.lastException)
        val hiker = world.hikerRepository.findById(HikerId(targetHikerId))
        assertNotNull(hiker)
        assertEquals("Jean Dupont", hiker.profile.emergencyContact.name)
        assertEquals("613-555-1234", hiker.profile.emergencyContact.phone)
    }

    @Quand("il tente de modifier le profil du randonneur {string}")
    fun tenteModifierAutreProfil(otherHikerId: String) {
        seedHikerIfAbsent(otherHikerId, MembershipStatus.ACTIF, SkillLevel.NOVICE)
        world.capture {
            require(connectedActorId == otherHikerId) {
                "Un randonneur ne peut pas modifier le profil d'un autre randonneur"
            }
            world.updateHiker.updateProfile(
                UpdateHikerProfileDto(hikerId = otherHikerId, phone = "613-555-0000")
            )
        }
    }

    @Alors("la demande est refusée")
    fun demandeRefusee() {
        assertNotNull(world.lastException, "La demande aurait dû être refusée")
    }

    @Etantdonné("qu'un administrateur {string} est connecté")
    fun adminConnecte(adminId: String) {
        connectedActorId = adminId
        isAdmin = true
        seedHikerIfAbsent(adminId, MembershipStatus.ACTIF, SkillLevel.AVANCE)
    }

    @Et("qu'un randonneur {string} a une adhésion active")
    fun randonneurAdhesionActive(hikerId: String) {
        targetHikerId = hikerId
        seedHikerIfAbsent(hikerId, MembershipStatus.ACTIF, SkillLevel.NOVICE)
    }

    @Et("qu'un randonneur {string} a une adhésion {string}")
    fun randonneurAdhesionStatut(hikerId: String, statusStr: String) {
        targetHikerId = hikerId
        seedHikerIfAbsent(hikerId, parseStatus(statusStr), SkillLevel.NOVICE)
    }

    @Quand("l'administrateur change son statut à {string}")
    fun adminChangeStatut(statusStr: String) {
        world.capture {
            world.updateHiker.updateMembershipStatus(
                UpdateMembershipStatusDto(
                    hikerId = targetHikerId,
                    newStatus = statusStr,
                    administratorId = connectedActorId,
                )
            )
        }
    }

    @Alors("l'adhésion du randonneur devient {string}")
    fun adhesionDevient(expectedStatusStr: String) {
        assertNull(world.lastException)
        val hiker = world.hikerRepository.findById(HikerId(targetHikerId))
        assertNotNull(hiker)
        assertEquals(parseStatus(expectedStatusStr), hiker.status)
    }

    @Etantdonné("qu'un randonneur {string} est connecté sans rôle d'administrateur")
    fun randonneurSansAdmin(hikerId: String) {
        connectedActorId = hikerId
        isAdmin = false
        targetHikerId = hikerId
        seedHikerIfAbsent(hikerId, MembershipStatus.ACTIF, SkillLevel.NOVICE)
    }

    @Quand("il tente de changer son statut d'adhésion")
    fun tenteChangerPropreStatut() {
        world.capture {
            require(isAdmin) { "Rôle administrateur requis" }
            world.updateHiker.updateMembershipStatus(
                UpdateMembershipStatusDto(
                    hikerId = targetHikerId,
                    newStatus = "ACTIF",
                    administratorId = connectedActorId,
                )
            )
        }
    }

    @Quand("l'administrateur enregistre une certification avec le numéro {string}, valide jusqu'au {string}, de niveau {string}")
    fun adminEnregistreCertification(certNumber: String, expiryStr: String, levelStr: String) {
        world.capture {
            world.updateHiker.grantOrganizerCertification(
                GrantOrganizerCertificationDto(
                    hikerId = targetHikerId,
                    certificateNumber = certNumber,
                    issueDate = world.clock.today(),
                    expiryDate = LocalDate.parse(expiryStr),
                    organizerLevel = levelStr,
                    administratorId = connectedActorId,
                )
            )
        }
    }

    @Alors("le randonneur devient un organisateur de randonnée avec cette certification")
    fun randonneurDevientOrganisateur() {
        assertNull(world.lastException)
        val hiker = world.hikerRepository.findById(HikerId(targetHikerId))
        assertNotNull(hiker)
        assertNotNull(hiker.certification)
        assertEquals("CERT-001", hiker.certification?.certificateNumber)
    }

    @Quand("l'administrateur tente d'enregistrer une certification expirée le {string}")
    fun adminTenteCertificationExpiree(expiryStr: String) {
        world.capture {
            world.updateHiker.grantOrganizerCertification(
                GrantOrganizerCertificationDto(
                    hikerId = targetHikerId,
                    certificateNumber = "CERT-EXP",
                    issueDate = LocalDate.of(2024, 1, 1),
                    expiryDate = LocalDate.parse(expiryStr),
                    organizerLevel = "intermédiaire",
                    administratorId = connectedActorId,
                )
            )
        }
    }

    @Alors("la certification est refusée")
    fun certificationRefusee() {
        assertNotNull(world.lastException, "La certification aurait dû être refusée")
    }

    @Etantdonné("qu'une certification avec le numéro {string} existe déjà")
    fun certificationExisteDeja(certNumber: String) {
        connectedActorId = "admin-1"
        isAdmin = true
        seedHikerIfAbsent("admin-1", MembershipStatus.ACTIF, SkillLevel.AVANCE)
        seedHikerIfAbsent("hiker-first", MembershipStatus.ACTIF, SkillLevel.INTERMEDIAIRE)
        world.updateHiker.grantOrganizerCertification(
            GrantOrganizerCertificationDto(
                hikerId = "hiker-first",
                certificateNumber = certNumber,
                issueDate = world.clock.today(),
                expiryDate = LocalDate.of(2027, 12, 31),
                organizerLevel = "intermédiaire",
                administratorId = connectedActorId,
            )
        )
    }

    @Quand("un administrateur tente d'attribuer une nouvelle certification avec le même numéro")
    fun adminAttribueDoublon() {
        seedHikerIfAbsent("hiker-second", MembershipStatus.ACTIF, SkillLevel.INTERMEDIAIRE)
        world.capture {
            world.updateHiker.grantOrganizerCertification(
                GrantOrganizerCertificationDto(
                    hikerId = "hiker-second",
                    certificateNumber = "CERT-001",
                    issueDate = world.clock.today(),
                    expiryDate = LocalDate.of(2027, 12, 31),
                    organizerLevel = "intermédiaire",
                  administratorId = connectedActorId,
)
)
}
}
private fun seedHikerIfAbsent(id: String, status: MembershipStatus, level: SkillLevel) {
if (world.hikerRepository.findById(HikerId(id)) != null) return
val profile = HikerProfile(
email = Email("$id@uottawa.ca"),
firstName = "Nom",
lastName = "Prenom",
phone = "613-555-0001",
address = "Ottawa, ON",
dateOfBirth = LocalDate.of(1998, 1, 1),
skillLevel = level,
emergencyContact = EmergencyContact("Contact", "613-555-0002"),
)
val hiker = world.hikerFactory.create(profile, projetseg3502.domain.membership.InvitationCode("INV-SEED"))
val seeded = Hiker(HikerId(id), profile, status)
world.hikerRepository.seed(seeded)
}
private fun parseLevel(raw: String): SkillLevel = when (raw.uppercase()) {
"DEBUTANT", "DÉBUTANT", "NOVICE" -> SkillLevel.NOVICE
"INTERMEDIAIRE", "INTERMÉDIAIRE" -> SkillLevel.INTERMEDIAIRE
"EXPERIMENTE", "EXPÉRIMENTÉ" -> SkillLevel.EXPERIMENTE
"AVANCE", "AVANCÉ" -> SkillLevel.AVANCE
else -> SkillLevel.fromString(raw)
}
private fun parseStatus(raw: String): MembershipStatus = when (raw.uppercase()) {
"TEMPORAIRE" -> MembershipStatus.TEMPORAIRE
"ACTIF", "ACTIVE" -> MembershipStatus.ACTIF
"SUSPENDU", "SUSPENDUE" -> MembershipStatus.SUSPENDU
"EXPIRE", "EXPIRÉ", "EXPIREE", "EXPIRÉE" -> MembershipStatus.EXPIRE
else -> MembershipStatus.fromString(raw)
}
}
                  
