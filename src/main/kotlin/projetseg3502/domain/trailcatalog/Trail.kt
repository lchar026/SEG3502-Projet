package projetseg3502.domain.trailcatalog

import java.time.LocalDate

class Trail internal constructor(
    val id: TrailId,
    val name: String,
    val difficulty: Difficulty,
    val openSeason: OpenSeason,
    val length: LengthKm,
    val elevation: ElevationMeters,
    val permittedActivities: Set<ActivityType>,
) {
    fun allowsHiking(): Boolean = ActivityType.RANDONNEE in permittedActivities
    fun isOpenOn(date: LocalDate): Boolean = openSeason.isOpenOn(date)
}
