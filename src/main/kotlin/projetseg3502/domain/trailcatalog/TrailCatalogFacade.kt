package projetseg3502.domain.trailcatalog

class TrailCatalogFacade(
    private val trailRepository: TrailRepository,
) {
    fun find(trailId: TrailId): Trail? = trailRepository.findById(trailId)
    fun listAll(): List<Trail> = trailRepository.findAll()
}
