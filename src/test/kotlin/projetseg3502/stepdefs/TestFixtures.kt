package projetseg3502.stepdefs

import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeDate
import projetseg3502.domain.hikelifecycle.HikeDetails
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.MaxParticipants
import projetseg3502.domain.hikelifecycle.RegistrationDeadline
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.OrganizerCertification
import projetseg3502.domain.membership.SkillLevel
import projetseg3502.domain.trailcatalog.ActivityType
import projetseg3502.domain.trailcatalog.Difficulty
import projetseg3502.domain.trailcatalog.ElevationMeters
import projetseg3502.domain.trailcatalog.LengthKm
import projetseg3502.domain.trailcatalog.OpenSeason
import projetseg3502.domain.trailcatalog.Trail
import projetseg3502.domain.trailcatalog.TrailId
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month

object TestFixtures {

    fun aTrail(
        id: String = "trail-cair",
        name: String = "Sentier du Cairn",
        difficulty: Difficulty = Difficulty.INTERMEDIAIRE,
        season: OpenSeason = OpenSeason.ANNEE,
        activities: Set<ActivityType> = setOf(ActivityType.RANDONNEE),
    ): Trail = Trail(
        id = TrailId(id),
        name = name,
        difficulty = difficulty,
        openSeason = season,
        length = LengthKm(5.0),
        elevation = ElevationMeters(100),
        permittedActivities = activities,
    )

    fun anOrganizer(
        id: String = "luc-123",
        level: SkillLevel = SkillLevel.EXPERIMENTE,
        certification: OrganizerCertification? = aCertification(level),
        status: MembershipStatus = MembershipStatus.ACTIF,
    ): Hiker = Hiker(
        id = HikerId(id),
        profile = aProfile(email = "$id@cairn.ca", level = level),
        status = status,
        certification = certification,
    )

    fun aHiker(
        id: String = "hiker-123",
        status: MembershipStatus = MembershipStatus.ACTIF,
        skillLevel: SkillLevel = SkillLevel.NOVICE,
    ): Hiker = Hiker(
        id = HikerId(id),
        profile = aProfile(email = "$id@cairn.ca", level = skillLevel),
        status = status,
    )

    fun aProfile(
        email: String = "hiker@cairn.ca",
        level: SkillLevel = SkillLevel.NOVICE,
    ): HikerProfile = HikerProfile(
        email = Email(email),
        firstName = "Alex",
        lastName = "Marcheur",
        phone = "613-555-0100",
        address = "123 rue du Pin, Gatineau",
        dateOfBirth = LocalDate.of(1990, 1, 1),
        skillLevel = level,
        emergencyContact = EmergencyContact("Pat Marcheur", "613-555-0199"),
    )

    fun aCertification(
        level: SkillLevel = SkillLevel.EXPERIMENTE,
        expiryDate: LocalDate = LocalDate.of(2027, 12, 31),
    ): OrganizerCertification = OrganizerCertification(
        certificateNumber = "CERT-${level.name}",
        level = level,
        issueDate = LocalDate.of(2024, 1, 1),
        expiryDate = expiryDate,
    )

    fun aHike(
        id: String = "hike-1",
        name: String = "Rando Gatineau",
        organizer: Hiker = anOrganizer(),
        trail: Trail = aTrail(),
        startDateTime: LocalDateTime = LocalDateTime.of(2026, Month.OCTOBER, 24, 9, 0),
        deadline: LocalDate = LocalDate.of(2026, Month.OCTOBER, 20),
        capacity: Int = 10,
    ): Hike = Hike(
        id = HikeId(id),
        organizerId = organizer.id,
        trailId = trail.id,
        details = HikeDetails(name, "Randonnée d'essai"),
        date = HikeDate(startDateTime, Duration.ofHours(3)),
        registrationDeadline = RegistrationDeadline(deadline),
        capacity = MaxParticipants(capacity),
    )
}
