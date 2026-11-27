package projetseg3502.stubs

import projetseg3502.domain.trailcatalog.Trail
import projetseg3502.domain.trailcatalog.TrailId
import projetseg3502.domain.trailcatalog.TrailRepository

class InMemoryTrailRepository : TrailRepository {
    private val storage = mutableMapOf<TrailId, Trail>()

    override fun findById(id: TrailId): Trail? = storage[id]
    override fun findAll(): List<Trail> = storage.values.toList()

    fun seed(trail: Trail) { storage[trail.id] = trail }
    fun clear() = storage.clear()
}
