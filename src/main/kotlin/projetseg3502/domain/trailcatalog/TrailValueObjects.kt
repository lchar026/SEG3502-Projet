package projetseg3502.domain.trailcatalog

import projetseg3502.domain.membership.SkillLevel
import java.time.LocalDate
import java.time.Month

@JvmInline
value class TrailId(val value: String) {
    init { require(value.isNotBlank()) { "TrailId ne peut pas être vide" } }
}

@JvmInline
value class LengthKm(val value: Double) {
    init { require(value > 0.0) { "La longueur doit être positive" } }
}

@JvmInline
value class ElevationMeters(val value: Int) {
    init { require(value >= 0) { "L'élévation ne peut pas être négative" } }
}

enum class Difficulty {
    FACILE, INTERMEDIAIRE, DIFFICILE;

    fun requiredLevel(): SkillLevel = when (this) {
        FACILE -> SkillLevel.NOVICE
        INTERMEDIAIRE -> SkillLevel.INTERMEDIAIRE
        DIFFICILE -> SkillLevel.EXPERIMENTE
    }

    companion object {
        fun fromString(value: String): Difficulty = when (value.lowercase()) {
            "facile" -> FACILE
            "intermediaire", "intermédiaire" -> INTERMEDIAIRE
            "difficile" -> DIFFICILE
            else -> error("Difficulté inconnue : $value")
        }
    }
}

enum class OpenSeason {
    ETE, HIVER, ANNEE;

    fun isOpenOn(date: LocalDate): Boolean = when (this) {
        ANNEE -> true
        ETE -> date.month in listOf(Month.MAY, Month.JUNE, Month.JULY, Month.AUGUST, Month.SEPTEMBER, Month.OCTOBER)
        HIVER -> date.month in listOf(Month.NOVEMBER, Month.DECEMBER, Month.JANUARY, Month.FEBRUARY, Month.MARCH, Month.APRIL)
    }

    companion object {
        fun fromString(value: String): OpenSeason = when (value.lowercase()) {
            "ete", "été" -> ETE
            "hiver" -> HIVER
            "annee", "année", "toute l'annee", "toute l'année" -> ANNEE
            else -> error("Saison inconnue : $value")
        }
    }
}

enum class ActivityType { RANDONNEE, CYCLISME, SKI, EQUITATION }
