package projetseg3502.domain.trailcatalog

interface TrailRepository {
    fun findById(id: TrailId): Trail?
    fun findAll(): List<Trail>
}
