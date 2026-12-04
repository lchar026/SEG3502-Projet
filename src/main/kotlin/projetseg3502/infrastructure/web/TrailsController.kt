package projetseg3502.infrastructure.web

import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import projetseg3502.domain.trailcatalog.TrailCatalogFacade

@RestController
@RequestMapping("/api/trails")
@CrossOrigin(origins = ["http://localhost:4200"])
class TrailsController(
    private val trailCatalog: TrailCatalogFacade,
) {
    @GetMapping
    fun list(): List<TrailView> = trailCatalog.listAll().map(TrailView::from)
}
