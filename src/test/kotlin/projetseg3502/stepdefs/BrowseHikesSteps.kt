package projetseg3502.stepdefs

import io.cucumber.java.fr.Alors
import io.cucumber.java.fr.Et
import io.cucumber.java.fr.Etantdonné
import io.cucumber.java.fr.Quand
import projetseg3502.application.dtos.queries.BrowseHikesDto
import projetseg3502.application.dtos.queries.HikesForHikerDto
import projetseg3502.domain.hikelifecycle.CancellationReason
import projetseg3502.domain.hikelifecycle.Hike
import projetseg3502.domain.hikelifecycle.HikeDate
import projetseg3502.domain.hikelifecycle.HikeDetails
import projetseg3502.domain.hikelifecycle.HikeId
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.MaxParticipants
import projetseg3502.domain.hikelifecycle.RegistrationDeadline
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.EmergencyContact
import projetseg3502.domain.membership.Hiker
import projetseg3502.domain.membership.HikerId
import projetseg3502.domain.membership.HikerProfile
import projetseg3502.domain.membership.MembershipStatus
import projetseg3502.domain.membership.SkillLevel
import projetseg3502.domain.trailcatalog.ActivityType
import projetseg3502.domain.trailcatalog.Difficulty
import projetseg3502.domain.trailcatalog.ElevationMeters
import projetseg3502.domain.trailcatalog.LengthKm
import projetseg3502.domain.trailcatalog.OpenSeason
import projetseg3502.domain.trailcatalog.Trail
import projetseg3502.domain.trailcatalog.TrailId
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BrowseHikesSteps(private val world: TestWorld) {

    private var lastSearchedTrail: String? = null
    private var lastSearchedDate: LocalDate? = null
    private var hikerLevelForFilter: SkillLevel = SkillLevel.NOVICE

    @Etantdonné("^(?:qu')?il existe plusieurs randonnées ouvertes dans le système$")
    fun plusieursRandonneesOuvertes() {
        seedStandardCatalog()
    }

    @Quand("un visiteur demande la liste des randonnées ouvertes")
    fun visiteurDemandeListeOuvertes() {
        world.browseHikes.listOpenHikes()
    }

    @Alors("le système retourne toutes les randonnées ouvertes triées par date")
    fun retourneOuvertesTriees() {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.status == HikeStatus.OUVERTE })
        assertEquals(results.sortedBy { it.date.startDateTime }, results)
    }

    @Etantdonné("^(?:qu')?aucune randonnée n'a le statut \"([^\"]*)\"$")
    fun aucuneRandonneeStatut(statusStr: String) {
        val closedHike = makeHike(
            id = "hike-closed",
            trailId = "trail-facile",
            start = LocalDateTime.of(2026, 11, 10, 9, 0),
            status = HikeStatus.FERMEE,
        )
        world.hikeRepository.save(closedHike)
    }

    @Alors("le système retourne une liste vide")
    fun retourneListeVide() {
        assertTrue(world.browseHikes.lastResults.isEmpty())
    }

    @Etantdonné("^(?:qu')?il existe des randonnées avec les statuts \"([^\"]*)\", \"([^\"]*)\" et \"([^\"]*)\"$")
    fun randonneesStatutsVaries(s1: String, s2: String, s3: String) {
        seedTrail("trail-1", "Sentier A", Difficulty.FACILE)
        world.hikeRepository.save(makeHike("h-open", "trail-1", LocalDateTime.of(2026, 11, 12, 9, 0), HikeStatus.OUVERTE))
        world.hikeRepository.save(makeHike("h-closed", "trail-1", LocalDateTime.of(2026, 11, 13, 9, 0), HikeStatus.FERMEE))
        world.hikeRepository.save(makeHike("h-cancelled", "trail-1", LocalDateTime.of(2026, 11, 14, 9, 0), HikeStatus.ANNULEE))
    }

    @Alors("seules les randonnées avec le statut {string} sont retournées")
    fun seulesStatutOuverte(statusStr: String) {
        val results = world.browseHikes.lastResults
        assertEquals(1, results.size)
        assertEquals(HikeStatus.OUVERTE, results.first().status)
    }

    @Etantdonné("^(?:qu')?il existe plusieurs randonnées ouvertes$")
    @Etantdonné("^(?:qu')?il existe des randonnées ouvertes$")
    fun existePlusieursOuvertes() {
        seedStandardCatalog()
    }


    @Etantdonné("^(?:qu')?il existe des randonnées ouvertes à différentes dates$")
    fun existeDifferentesDates() {
        seedStandardCatalog()
    }

    @Etantdonné("^(?:qu')?il existe des randonnées de différentes difficultés$")
    fun existeDifferentesDifficultes() {
        seedStandardCatalog()
    }

    @Etantdonné("^(?:qu')?il existe des randonnées variées$")
    fun existeRandonneesVariees() {
        seedStandardCatalog()
    }

    @Quand("un utilisateur recherche des randonnées sur le sentier {string}")
    fun rechercheParSentier(trailName: String) {
        lastSearchedTrail = trailName
        world.browseHikes.searchHikes(BrowseHikesDto(trailName = trailName))
    }

    @Alors("le système retourne uniquement les randonnées sur ce sentier")
    fun retourneUniquementSentier() {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        val trails = world.trailRepository.findAll().associateBy { it.id }
        assertTrue(results.all { trails[it.trailId]?.name == lastSearchedTrail })
    }

    @Quand("un utilisateur recherche des randonnées pour la date {string}")
    fun rechercheParDate(dateStr: String) {
        lastSearchedDate = LocalDate.parse(dateStr)
        world.browseHikes.searchHikes(BrowseHikesDto(date = lastSearchedDate))
    }

    @Alors("le système retourne uniquement les randonnées prévues à cette date")
    fun retourneUniquementDate() {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.date.date() == lastSearchedDate })
    }

    @Quand("un utilisateur recherche des randonnées de difficulté {string}")
    fun rechercheParDifficulte(diffStr: String) {
        world.browseHikes.searchHikes(BrowseHikesDto(difficulty = diffStr))
    }

    @Alors("le système retourne uniquement les randonnées de cette difficulté")
    fun retourneUniquementDifficulte() {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        val trails = world.trailRepository.findAll().associateBy { it.id }
        assertTrue(results.all { trails[it.trailId]?.difficulty == Difficulty.INTERMEDIAIRE })
    }

    @Quand("un utilisateur recherche sur le sentier {string} à la date {string}")
    fun rechercheCombinee(trailName: String, dateStr: String) {
        lastSearchedTrail = trailName
        lastSearchedDate = LocalDate.parse(dateStr)
        world.browseHikes.searchHikes(BrowseHikesDto(trailName = trailName, date = lastSearchedDate))
    }

    @Alors("le système retourne les randonnées correspondant aux deux critères")
    fun retourneDeuxCriteres() {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        val trails = world.trailRepository.findAll().associateBy { it.id }
        assertTrue(results.all { trails[it.trailId]?.name == lastSearchedTrail && it.date.date() == lastSearchedDate })
    }

    @Quand("un utilisateur recherche avec des critères sans correspondance")
    fun rechercheSansCorrespondance() {
        world.browseHikes.searchHikes(BrowseHikesDto(trailName = "Sentier Inexistant"))
    }

    @Etantdonné("^(?:qu')?un randonneur \"([^\"]*)\" de niveau \"([^\"]*)\" est connecté$")
    fun randonneurNiveauConnecte(hikerId: String, levelStr: String) {
        hikerLevelForFilter = parseSkill(levelStr)
        seedHiker(hikerId, MembershipStatus.ACTIF, hikerLevelForFilter)
    }

    @Et("^(?:qu')?il existe des randonnées ouvertes de différentes difficultés$")
    fun existeOuvertesDifferentesDifficultes() {
        seedStandardCatalog()
    }

    @Et("^(?:qu')?aucune randonnée ouverte de niveau \"([^\"]*)\" n'existe$")
    fun aucuneRandonneeNiveauExpert(levelStr: String) {
        seedTrail("trail-facile", "Sentier Facile", Difficulty.FACILE)
        world.hikeRepository.save(makeHike("h-1", "trail-facile", LocalDateTime.of(2026, 11, 20, 9, 0), HikeStatus.OUVERTE))
    }

    @Quand("il demande les randonnées correspondant à son niveau")
    fun demandeRandonneesNiveau() {
        val hikerId = world.currentHiker?.id?.value ?: "hiker-123"
        world.browseHikes.listHikesMatchingHikerSkill(HikesForHikerDto(hikerId))
    }

    @Alors("le système retourne les randonnées de difficulté {string} ou un niveau au-dessus")
    fun retourneDifficulteOuAuDessus(levelStr: String) {
        val results = world.browseHikes.lastResults
        assertTrue(results.isNotEmpty())
        val trails = world.trailRepository.findAll().associateBy { it.id }
        assertTrue(results.all {
            val req = trails[it.trailId]!!.difficulty.requiredLevel()
            req.ordinal >= hikerLevelForFilter.ordinal
        })
    }

    private fun seedStandardCatalog() {
        seedTrail("trail-pink", "Sentier du Lac Pink", Difficulty.INTERMEDIAIRE)
        seedTrail("trail-facile", "Sentier de la Vallée", Difficulty.FACILE)
        seedTrail("trail-diff", "Sentier du Sommet", Difficulty.DIFFICILE)

        world.hikeRepository.save(makeHike("h-pink-1", "trail-pink", LocalDateTime.of(2026, 11, 15, 9, 0), HikeStatus.OUVERTE))
        world.hikeRepository.save(makeHike("h-facile-1", "trail-facile", LocalDateTime.of(2026, 11, 18, 9, 0), HikeStatus.OUVERTE))
        world.hikeRepository.save(makeHike("h-diff-1", "trail-diff", LocalDateTime.of(2026, 11, 22, 9, 0), HikeStatus.OUVERTE))
    }

    private fun seedTrail(id: String, name: String, difficulty: Difficulty) {
        world.trailRepository.seed(
            Trail(
                id = TrailId(id),
                name = name,
                difficulty = difficulty,
                openSeason = OpenSeason.ANNEE,
                length = LengthKm(5.0),
                elevation = ElevationMeters(150),
                permittedActivities = setOf(ActivityType.RANDONNEE),
)
)
}
private fun makeHike(id: String, trailId: String, start: LocalDateTime, status: HikeStatus): Hike {
val hike = Hike(
id = HikeId(id),
organizerId = HikerId("org-1"),
trailId = TrailId(trailId),
details = HikeDetails("Randonnée $id", "Description"),
date = HikeDate(start, Duration.ofHours(3)),
registrationDeadline = RegistrationDeadline(start.toLocalDate().minusDays(3)),
capacity = MaxParticipants(10),
)
when (status) {
HikeStatus.FERMEE -> hike.close(start.toLocalDate())
HikeStatus.ANNULEE -> hike.cancel(CancellationReason("Météo"))
else -> Unit
}
return hike
}
private fun seedHiker(id: String, status: MembershipStatus, level: SkillLevel) {
val profile = HikerProfile(
email = Email("$id@uottawa.ca"),
firstName = "Nom",
lastName = "Prenom",
phone = "613-555-0001",
address = "Ottawa, ON",
dateOfBirth = LocalDate.of(1998, 1, 1),
skillLevel = level,
emergencyContact = EmergencyContact("Contact", "613-555-0002"),
)
val hiker = Hiker(HikerId(id), profile, status)
world.hikerRepository.seed(hiker)
world.currentHiker = hiker
}
private fun parseSkill(raw: String): SkillLevel = when (raw.lowercase()) {
"novice", "débutant", "debutant" -> SkillLevel.NOVICE
"intermédiaire", "intermediaire" -> SkillLevel.INTERMEDIAIRE
"expérimenté", "experimente", "expert" -> SkillLevel.EXPERIMENTE
"avancé", "avance" -> SkillLevel.AVANCE
else -> SkillLevel.fromString(raw)
}
}
