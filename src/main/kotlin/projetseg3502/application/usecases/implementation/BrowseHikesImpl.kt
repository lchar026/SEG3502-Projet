package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.BrowseHikesDto
import projetseg3502.application.dtos.queries.HikesForHikerDto
import projetseg3502.application.usecases.BrowseHikes
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.MembershipFacade
import projetseg3502.domain.membership.SkillLevel
import projetseg3502.domain.trailcatalog.Difficulty
import projetseg3502.domain.trailcatalog.TrailCatalogFacade

class BrowseHikesImpl(
    private val hikeFacade: HikeLifecycleFacade,
    private val trailCatalog: TrailCatalogFacade,
    private val membership: MembershipFacade,
) : BrowseHikes {

    var lastResults: List<Hike> = emptyList()
        private set

    override fun listOpenHikes() {
        lastResults = hikeFacade.listAll()
            .filter { it.status == HikeStatus.OUVERTE }
            .sortedBy { it.date.startDateTime }
    }

    override fun searchHikes(query: BrowseHikesDto) {
        val trailsById = trailCatalog.listAll().associateBy { it.id }
        val targetDifficulty = query.difficulty?.let { parseDifficulty(it) }

        lastResults = hikeFacade.listAll()
            .filter { it.status == HikeStatus.OUVERTE }
            .filter { hike ->
                val trail = trailsById[hike.trailId]
                val matchesTrail = query.trailName == null ||
                    trail?.name?.equals(query.trailName, ignoreCase = true) == true
                val matchesDate = query.date == null ||
                    hike.date.date() == query.date
                val matchesDifficulty = targetDifficulty == null ||
                    trail?.difficulty == targetDifficulty
                matchesTrail && matchesDate && matchesDifficulty
            }
            .sortedBy { it.date.startDateTime }
    }

    override fun listHikesMatchingHikerSkill(query: HikesForHikerDto) {
        val hiker = membership.find(HikerId(query.hikerId))
            ?: error("Randonneur introuvable : ${query.hikerId}")

        if (!hiker.status.canSignUpForHikes) {
            lastResults = emptyList()
            return
        }

        val trailsById = trailCatalog.listAll().associateBy { it.id }
        val hikerLevel = hiker.profile.skillLevel

        lastResults = hikeFacade.listAll()
            .filter { it.status == HikeStatus.OUVERTE }
            .filter { hike ->
                val trail = trailsById[hike.trailId] ?: return@filter false
                trail.difficulty.requiredLevel().ordinal >= hikerLevel.ordinal
            }
            .sortedBy { it.date.startDateTime }
    }

    private fun parseDifficulty(raw: String): Difficulty = when (raw.lowercase()) {
        "facile" -> Difficulty.FACILE
        "modere", "modéré", "intermediaire", "intermédiaire" -> Difficulty.INTERMEDIAIRE
        "difficile", "expert", "avance", "avancé" -> Difficulty.DIFFICILE
        else -> Difficulty.fromString(raw)
    }
}
