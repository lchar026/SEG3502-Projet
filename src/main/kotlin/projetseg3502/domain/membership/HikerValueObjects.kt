package projetseg3502.domain.membership

import java.time.LocalDate
import java.time.Period

@JvmInline
value class HikerId(val value: String) {
    init { require(value.isNotBlank()) { "HikerId ne peut pas être vide" } }
}

@JvmInline
value class Email(val value: String) {
    init {
        require(value.contains("@") && value.contains(".")) { "Format de courriel invalide : $value" }
    }
}

enum class SkillLevel {
    NOVICE, INTERMEDIAIRE, EXPERIMENTE, AVANCE;

    fun canOrganize(trailDifficulty: SkillLevel): Boolean = this.ordinal >= trailDifficulty.ordinal

    companion object {
        fun fromString(value: String): SkillLevel = when (value.uppercase()) {
            "NOVICE" -> NOVICE
            "INTERMEDIAIRE", "INTERMÉDIAIRE" -> INTERMEDIAIRE
            "EXPERIMENTE", "EXPÉRIMENTÉ" -> EXPERIMENTE
            "AVANCE", "AVANCÉ" -> AVANCE
            else -> error("Niveau inconnu : $value")
        }
    }
}

enum class MembershipStatus {
    TEMPORAIRE, ACTIF, SUSPENDU, EXPIRE;

    val canSignUpForHikes: Boolean get() = this == ACTIF

    companion object {
        fun fromString(value: String): MembershipStatus = when (value.uppercase()) {
            "TEMPORAIRE" -> TEMPORAIRE
            "ACTIF" -> ACTIF
            "SUSPENDU" -> SUSPENDU
            "EXPIRE", "EXPIRÉ" -> EXPIRE
            else -> error("Statut d'adhésion inconnu : $value")
        }
    }
}

data class OrganizerCertification(
    val certificateNumber: String,
    val level: SkillLevel,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
) {
    init {
        require(expiryDate.isAfter(issueDate)) { "La date d'expiration doit suivre la date d'émission" }
    }
    fun isValidOn(date: LocalDate): Boolean = !date.isAfter(expiryDate)
}

data class EmergencyContact(val name: String, val phone: String) {
    init {
        require(name.isNotBlank()) { "Nom du contact d'urgence requis" }
        require(phone.isNotBlank()) { "Téléphone du contact d'urgence requis" }
    }
}

@JvmInline
value class LegalGuardian(val name: String) {
    init { require(name.isNotBlank()) { "Nom du tuteur légal requis" } }
}

@JvmInline
value class InvitationCode(val value: String) {
    init { require(value.isNotBlank()) }
}

data class HikerProfile(
    val email: Email,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val address: String,
    val dateOfBirth: LocalDate,
    val skillLevel: SkillLevel,
    val emergencyContact: EmergencyContact,
    val legalGuardian: LegalGuardian? = null,
) {
    fun isMinorOn(date: LocalDate): Boolean = Period.between(dateOfBirth, date).years < 18
}
