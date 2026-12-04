package projetseg3502.infrastructure.web

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import projetseg3502.application.dtos.queries.BrowseHikesDto
import projetseg3502.application.dtos.queries.CancelHikeDto
import projetseg3502.application.dtos.queries.CancelSignUpDto
import projetseg3502.application.dtos.queries.CloseHikeDto
import projetseg3502.application.dtos.queries.CreateHikeDto
import projetseg3502.application.dtos.queries.HikesForHikerDto
import projetseg3502.application.dtos.queries.SignUpForHikeDto
import projetseg3502.application.usecases.BrowseHikes
import projetseg3502.application.usecases.CancelHike
import projetseg3502.application.usecases.CancelSignUp
import projetseg3502.application.usecases.CloseHike
import projetseg3502.application.usecases.CreateHike
import projetseg3502.application.usecases.SignUpForHike
import projetseg3502.application.usecases.implementation.BrowseHikesImpl
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeLifecycleFacade
import projetseg3502.domain.trailcatalog.TrailCatalogFacade
import projetseg3502.domain.trailcatalog.TrailId
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

data class CreateHikeRequest(
    val organizerId: String,
    val title: String,
    val description: String,
    val trailId: String,
    val startDateTime: LocalDateTime,
    val expectedDurationMinutes: Long,
    val registrationDeadline: LocalDate,
    val capacity: Int,
)

data class CancelHikeRequest(val reason: String, val actorId: String)
data class SignUpRequest(val hikerId: String)
data class CancelSignUpRequest(val hikerId: String, val registrationId: String)

@RestController
@RequestMapping("/api/hikes")
@CrossOrigin(origins = ["http://localhost:4200"])
class HikesController(
    private val browseHikes: BrowseHikes,
    private val createHike: CreateHike,
    private val cancelHike: CancelHike,
    private val closeHike: CloseHike,
    private val signUpForHike: SignUpForHike,
    private val cancelSignUp: CancelSignUp,
    private val hikeFacade: HikeLifecycleFacade,
    private val trailCatalog: TrailCatalogFacade,
) {

    @GetMapping
    fun list(
        @RequestParam(required = false) trailName: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
        @RequestParam(required = false) difficulty: String?,
        @RequestParam(required = false) hikerId: String?,
    ): List<HikeView> {
        val impl = browseHikes as BrowseHikesImpl
        when {
            hikerId != null -> impl.listHikesMatchingHikerSkill(HikesForHikerDto(hikerId))
            trailName != null || date != null || difficulty != null ->
                impl.searchHikes(BrowseHikesDto(trailName, date, difficulty))
            else -> impl.listOpenHikes()
        }
        val trailsById = trailCatalog.listAll().associateBy { it.id }
        return impl.lastResults.map { HikeView.from(it, trailsById[it.trailId]) }
    }

    @GetMapping("/{hikeId}")
    fun get(@PathVariable hikeId: String): ResponseEntity<HikeView> {
        val hike = hikeFacade.find(HikeId(hikeId)) ?: return ResponseEntity.notFound().build()
        val trail = trailCatalog.find(hike.trailId)
        return ResponseEntity.ok(HikeView.from(hike, trail))
    }

    @PostMapping
    fun create(@RequestBody request: CreateHikeRequest): ResponseEntity<Map<String, String>> {
        createHike.create(
            CreateHikeDto(
                organizerId = request.organizerId,
                title = request.title,
                description = request.description,
                trailId = request.trailId,
                startDateTime = request.startDateTime,
                expectedDuration = Duration.ofMinutes(request.expectedDurationMinutes),
                registrationDeadline = request.registrationDeadline,
                capacity = request.capacity,
            ),
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(mapOf("status" to "ok"))
    }

    @PostMapping("/{hikeId}/cancel")
    fun cancel(@PathVariable hikeId: String, @RequestBody request: CancelHikeRequest): ResponseEntity<Map<String, String>> {
        cancelHike.cancel(CancelHikeDto(hikeId = hikeId, reason = request.reason, actorId = request.actorId))
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }

    @PostMapping("/{hikeId}/close")
    fun close(@PathVariable hikeId: String): ResponseEntity<Map<String, String>> {
        closeHike.close(CloseHikeDto(hikeId = hikeId))
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }

    @PostMapping("/{hikeId}/signups")
    fun signUp(@PathVariable hikeId: String, @RequestBody request: SignUpRequest): ResponseEntity<Map<String, String>> {
        signUpForHike.signUp(SignUpForHikeDto(hikerId = request.hikerId, hikeId = hikeId))
        return ResponseEntity.status(HttpStatus.CREATED).body(mapOf("status" to "ok"))
    }

    @DeleteMapping("/{hikeId}/signups/{registrationId}")
    fun cancelSignUp(
        @PathVariable hikeId: String,
        @PathVariable registrationId: String,
        @RequestParam hikerId: String,
    ): ResponseEntity<Map<String, String>> {
        cancelSignUp.cancel(CancelSignUpDto(registrationId = registrationId, hikerId = hikerId))
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }
}
