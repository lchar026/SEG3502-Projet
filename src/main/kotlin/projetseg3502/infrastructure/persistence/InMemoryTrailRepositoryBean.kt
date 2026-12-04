package projetseg3502.infrastructure.persistence

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Repository
import projetseg3502.domain.trailcatalog.ActivityType
import projetseg3502.domain.trailcatalog.Difficulty
import projetseg3502.domain.trailcatalog.ElevationMeters
import projetseg3502.domain.trailcatalog.LengthKm
import projetseg3502.domain.trailcatalog.OpenSeason
import projetseg3502.domain.trailcatalog.Trail
import projetseg3502.domain.trailcatalog.TrailId
import projetseg3502.domain.trailcatalog.TrailRepository
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryTrailRepositoryBean : TrailRepository {
    private val storage = ConcurrentHashMap<TrailId, Trail>()

    @PostConstruct
    fun seedDefaults() {
        listOf(
            Trail(
                id = TrailId("trail-pink-lake"),
                name = "Sentier du lac Pink",
                difficulty = Difficulty.FACILE,
                openSeason = OpenSeason.ANNEE,
                length = LengthKm(2.5),
                elevation = ElevationMeters(120),
                permittedActivities = setOf(ActivityType.RANDONNEE),
            ),
            Trail(
                id = TrailId("trail-king-mountain"),
                name = "Montagne du Roi",
                difficulty = Difficulty.INTERMEDIAIRE,
                openSeason = OpenSeason.ETE,
                length = LengthKm(5.1),
                elevation = ElevationMeters(260),
                permittedActivities = setOf(ActivityType.RANDONNEE, ActivityType.CYCLISME),
            ),
            Trail(
                id = TrailId("trail-wolf"),
                name = "Sentier du Loup",
                difficulty = Difficulty.DIFFICILE,
                openSeason = OpenSeason.ETE,
                length = LengthKm(12.0),
                elevation = ElevationMeters(540),
                permittedActivities = setOf(ActivityType.RANDONNEE),
            ),
        ).forEach { storage[it.id] = it }
    }

    override fun findById(id: TrailId): Trail? = storage[id]
    override fun findAll(): List<Trail> = storage.values.toList()
}
