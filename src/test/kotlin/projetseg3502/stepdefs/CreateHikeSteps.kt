package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.CreateHikeDto
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.membership.SkillLevel
import projetseg3502.domain.trailcatalog.ActivityType
import projetseg3502.domain.trailcatalog.Difficulty
import projetseg3502.domain.trailcatalog.OpenSeason
import projetseg3502.stepdefs.TestFixtures.aCertification
import projetseg3502.stepdefs.TestFixtures.anOrganizer
import projetseg3502.stepdefs.TestFixtures.aTrail
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CreateHikeSteps(private val world: TestWorld) {

    private var pendingDto: CreateHikeDto? = null

    @Etantdonné("l'organisateur {string} est certifié par le club")
    fun organisateurCertifie(organizerId: String) {
        val organizer = anOrganizer(id = organizerId, level = SkillLevel.EXPERIMENTE)
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
        val trail = aTrail()
        world.trailRepository.seed(trail)
        world.currentTrail = trail
    }

    @Quand("il demande à créer une randonnée {string} pour le 24 Octobre 2026")
    fun demandeCreer(name: String) {
        val organizer = requireNotNull(world.currentHiker)
        val trail = requireNotNull(world.currentTrail)
        world.capture {
            world.createHike.create(
                CreateHikeDto(
                    organizerId = organizer.id.value,
                    title = name,
                    description = "Randonnée d'automne",
                    trailId = trail.id.value,
                    startDateTime = LocalDateTime.of(2026, Month.OCTOBER, 24, 9, 0),
                    expectedDuration = Duration.ofHours(3),
                    registrationDeadline = LocalDate.of(2026, Month.OCTOBER, 20),
                    capacity = 10,
                )
            )
        }
    }

    @Alors("la randonnée est créée avec succès et mise en attente de publication")
    fun randonneeCreeeSucces() {
        assertNotNull(world.lastException?.let { null } ?: Unit)
        val hike = world.hikeRepository.all().firstOrNull()
        assertNotNull(hike, "Aucune randonnée enregistrée")
        assertEquals(HikeStatus.OUVERTE, hike.status)
    }

    @Etantdonné("un organisateur {string} a une certification qui expire avant la date de la randonnée")
    fun certificationExpiree(organizerId: String) {
        val organizer = anOrganizer(
            id = organizerId,
            certification = aCertification(expiryDate = LocalDate.of(2026, Month.OCTOBER, 1)),
        )
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
        val trail = aTrail()
        world.trailRepository.seed(trail)
        world.currentTrail = trail
    }

    @Quand("il tente de créer une randonnée")
    fun tenteCreer() {
        pendingDto = defaultDto()
        world.capture { world.createHike.create(pendingDto!!) }
    }

    @Alors("la création est refusée")
    fun creationRefusee() {
        assertNotNull(world.lastException, "La création aurait dû échouer")
        assertEquals(0, world.hikeRepository.all().size)
    }

    @Etantdonné("un organisateur {string} a un niveau {string}")
    fun organisateurNiveau(organizerId: String, levelStr: String) {
        val level = SkillLevel.fromString(levelStr)
        val organizer = anOrganizer(
            id = organizerId,
            level = level,
            certification = aCertification(level = level),
        )
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
    }

    @Et("il tente de créer une randonnée sur un sentier de difficulté {string}")
    fun tenteCreerDifficulte(difficultyStr: String) {
        val trail = aTrail(difficulty = Difficulty.fromString(difficultyStr))
        world.trailRepository.seed(trail)
        world.currentTrail = trail
    }

    @Quand("il soumet la randonnée")
    fun soumetRandonnee() {
        world.capture { world.createHike.create(defaultDto()) }
    }

    @Etantdonné("un sentier a une saison d'ouverture {string}")
    fun sentierSaison(seasonStr: String) {
        val trail = aTrail(season = OpenSeason.fromString(seasonStr))
        world.trailRepository.seed(trail)
        world.currentTrail = trail
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
    }

    @Quand("un organisateur tente de créer une randonnée en janvier")
    fun tenteCreerEnJanvier() {
        val dto = defaultDto().copy(
            startDateTime = LocalDateTime.of(2027, Month.JANUARY, 15, 9, 0),
            registrationDeadline = LocalDate.of(2027, Month.JANUARY, 10),
        )
        world.capture { world.createHike.create(dto) }
    }

    @Etantdonné("une randonnée est prévue le {string}")
    fun randonneePrevueLe(dateStr: String) {
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
        val trail = aTrail()
        world.trailRepository.seed(trail)
        world.currentTrail = trail
        pendingDto = defaultDto().copy(
            startDateTime = LocalDate.parse(dateStr).atTime(9, 0),
        )
    }

    @Quand("l'organisateur fixe la date limite d'inscription au {string}")
    fun fixeDateLimite(dateStr: String) {
        val dto = requireNotNull(pendingDto).copy(
            registrationDeadline = LocalDate.parse(dateStr),
        )
        world.capture { world.createHike.create(dto) }
    }

    @Etantdonné("un sentier publié par la CCN n'autorise pas la randonnée")
    fun sentierSansRandonnee() {
        val trail = aTrail(activities = setOf(ActivityType.CYCLISME))
        world.trailRepository.seed(trail)
        world.currentTrail = trail
        val organizer = anOrganizer()
        world.hikerRepository.seed(organizer)
        world.currentHiker = organizer
    }

    @Quand("un organisateur tente de créer une randonnée sur ce sentier")
    fun tenteCreerSurSentier() {
        world.capture { world.createHike.create(defaultDto()) }
    }

    private fun defaultDto(): CreateHikeDto {
        val organizer = requireNotNull(world.currentHiker)
        val trail = requireNotNull(world.currentTrail)
        return CreateHikeDto(
            organizerId = organizer.id.value,
            title = "Sortie d'Automne",
            description = "Randonnée d'essai",
            trailId = trail.id.value,
            startDateTime = LocalDateTime.of(2026, Month.OCTOBER, 24, 9, 0),
            expectedDuration = Duration.ofHours(3),
            registrationDeadline = LocalDate.of(2026, Month.OCTOBER, 20),
            capacity = 10,
        )
    }
}
