package projetseg3502.application.usecases.implementation

import projetseg3502.application.dtos.queries.BrowseHikesDto
import projetseg3502.application.dtos.queries.HikesForHikerDto
import projetseg3502.application.usecases.BrowseHikes

class BrowseHikesImpl : BrowseHikes {
    override fun listOpenHikes(): Unit = TODO("Livrable 2 — coéquipier")
    override fun searchHikes(query: BrowseHikesDto): Unit = TODO("Livrable 2 — coéquipier")
    override fun listHikesMatchingHikerSkill(query: HikesForHikerDto): Unit = TODO("Livrable 2 — coéquipier")
}
