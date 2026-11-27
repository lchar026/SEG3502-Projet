package projetseg3502.domain.hikelifecycle

import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.trailcatalog.TrailId
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

@JvmInline
value class HikeId(val value: String) {
    init { require(value.isNotBlank()) { "HikeId ne peut pas être vide" } }
}

@JvmInline
value class RegistrationId(val value: String) {
    init { require(value.isNotBlank()) { "RegistrationId ne peut pas être vide" } }
}

data class HikeDate(val startDateTime: LocalDateTime, val expectedDuration: Duration) {
    init {
        require(!expectedDuration.isZero && !expectedDuration.isNegative) {
            "La durée attendue doit être positive"
        }
    }
    fun date(): LocalDate = startDateTime.toLocalDate()
}

@JvmInline
value class RegistrationDeadline(val value: LocalDate)

@JvmInline
value class MaxParticipants(val value: Int) {
    init { require(value > 0) { "La capacité doit être strictement positive" } }
}

@JvmInline
value class WaitlistPosition(val value: Int) {
    init { require(value >= 1) { "La position en liste d'attente commence à 1" } }
}

@JvmInline
value class CancellationReason(val value: String) {
    init { require(value.isNotBlank()) { "Un motif d'annulation est requis" } }
}

enum class HikeStatus { OUVERTE, COMPLETE, FERMEE, ANNULEE, TERMINEE }

enum class RegistrationStatus { CONFIRMEE, EN_ATTENTE, ANNULEE }

data class HikeDetails(
    val title: String,
    val description: String,
) {
    init {
        require(title.isNotBlank()) { "Le titre est requis" }
    }
}

data class HikeDraft(
    val organizerId: HikerId,
    val trailId: TrailId,
    val details: HikeDetails,
    val date: HikeDate,
    val registrationDeadline: RegistrationDeadline,
    val capacity: MaxParticipants,
)
