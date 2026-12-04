package projetseg3502.infrastructure.web

import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.Registration
import projetseg3502.domain.hikelifecycle.RegistrationStatus
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.trailcatalog.Trail
import java.time.LocalDate
import java.time.LocalDateTime

data class HikeView(
    val id: String,
    val title: String,
    val description: String,
    val trailId: String,
    val trailName: String?,
    val organizerId: String,
    val startDateTime: LocalDateTime,
    val registrationDeadline: LocalDate,
    val capacity: Int,
    val confirmedCount: Int,
    val waitingCount: Int,
    val status: HikeStatus,
    val cancellationReason: String?,
    val registrations: List<RegistrationView>,
) {
    companion object {
        fun from(hike: Hike, trail: Trail?): HikeView = HikeView(
            id = hike.id.value,
            title = hike.details.title,
            description = hike.details.description,
            trailId = hike.trailId.value,
            trailName = trail?.name,
            organizerId = hike.organizerId.value,
            startDateTime = hike.date.startDateTime,
            registrationDeadline = hike.registrationDeadline.value,
            capacity = hike.capacity.value,
            confirmedCount = hike.confirmedCount,
            waitingCount = hike.waitingCount,
            status = hike.status,
            cancellationReason = hike.cancellationReason?.value,
            registrations = hike.registrations.map(RegistrationView::from),
        )
    }
}

data class RegistrationView(
    val id: String,
    val hikerId: String,
    val status: RegistrationStatus,
    val waitlistPosition: Int?,
    val signUpDate: LocalDateTime,
) {
    companion object {
        fun from(reg: Registration): RegistrationView = RegistrationView(
            id = reg.id.value,
            hikerId = reg.hikerId.value,
            status = reg.status,
            waitlistPosition = reg.position?.value,
            signUpDate = reg.signUpDate,
        )
    }
}

data class TrailView(
    val id: String,
    val name: String,
    val difficulty: String,
    val lengthKm: Double,
    val elevationMeters: Int,
) {
    companion object {
        fun from(trail: Trail): TrailView = TrailView(
            id = trail.id.value,
            name = trail.name,
            difficulty = trail.difficulty.name,
            lengthKm = trail.length.value,
            elevationMeters = trail.elevation.value,
        )
    }
}

data class HikerView(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val skillLevel: String,
    val membershipStatus: String,
    val hasCertification: Boolean,
) {
    companion object {
        fun from(hiker: Hiker): HikerView = HikerView(
            id = hiker.id.value,
            email = hiker.email.value,
            firstName = hiker.profile.firstName,
            lastName = hiker.profile.lastName,
            skillLevel = hiker.profile.skillLevel.name,
            membershipStatus = hiker.status.name,
            hasCertification = hiker.certification != null,
        )
    }
}
