# CAR-HMS — Livrable 2 : Domaine

**Équipe Cairn**

| Information | Valeur |
| --- | --- |
| Cours | SEG 3502 — Automne 2026 |
| Professeur | Kalonji Kalala |
| Date de remise | 4 décembre 2026 |
| Numéro du livrable | 2 |

| Membre | GitHub | # étudiant |
| --- | --- | --- |
| Luc Charbonneau | `lchar026` | 300417821 |
| Layth Zoukaghe | *(à compléter)* | *(à compléter)* |

---

## 1. Équipe

| Membre | Contributions |
| --- | --- |
| Luc Charbonneau | CI, sous-domaines `hikelifecycle` / `membership` / `trailcatalog`, UC `CreateHike`, `CancelHike`, `CloseHike`, `SignUpForHike`, `CancelSignUp`, `SendHikeReminder`, hypothèses |
| Layth Zoukaghe | Sous-domaines `reporting` / `authentication` / `notifications` / `weather`, UC `BrowseHikes`, `RegisterHiker`, `UpdateHiker`, déclaration AI, références |

---

## 2. Hypothèses et décisions de conception

1. **Agrégats et racines**
   - `Hike` (dans `hikelifecycle`) est racine : seule entité par laquelle on crée, modifie ou annule une randonnée. Les `Registration` sont **à l'intérieur de l'agrégat** `Hike` parce que leurs invariants (unicité du randonneur, respect de `maxParticipants`, bascule vers la liste d'attente) ne peuvent être garantis qu'en traversant le même état cohérent.
   - `Hiker` (dans `membership`) est racine de son propre agrégat.
   - `Trail` (dans `trailcatalog`) est racine ; ce sous-domaine est **lecture seule** (données importées de la CCN).

2. **Références entre agrégats par id**
   - `Hike` référence `organizerId: HikerId` et `trailId: TrailId` plutôt que les entités elles-mêmes.
   - Chaque `Registration` référence `hikerId: HikerId`.
   - Ceci respecte la règle « une référence par id entre agrégats » (une liste d'ids lorsque la multiplicité est plusieurs).

3. **Liste d'attente modélisée comme `Registration` en état `EN_ATTENTE`**
   - Plutôt qu'une entité `Waitlist` séparée, chaque inscription conserve son rang via `WaitlistPosition` et bascule à `CONFIRMEE` lorsqu'une place se libère. Ceci simplifie les invariants et évite deux agrégats avec cohérence croisée.

4. **Événements de domaine émis dans les postconditions**
   - Chaque changement d'état dans un cas d'utilisation émet un événement (`HikeCreated`, `HikerSignedUp`, etc.) via un `DomainEventEmitter` injecté dans la façade. Les gestionnaires (ex. envoi de courriel) sont hors du domaine.

5. **Services externes exposés comme interfaces**
   - `EmailService` et `WeatherService` sont déclarés dans `application.services`. Le domaine ne connaît que leurs interfaces ; les implémentations réelles viendront au livrable 3.

6. **Validation des règles d'invariants inter-agrégats dans la façade**
   - Exemples : vérification que la certification de l'organisateur n'expire pas avant la date de la randonnée, que le niveau de l'organisateur ≥ difficulté du sentier, que la randonnée est permise sur ce sentier. Ces vérifications traversent deux agrégats (`Hiker` + `Trail`) et sont donc effectuées dans la **façade** `HikeLifecycleFacade`, pas dans l'entité `Hike` elle-même.

7. **Dégradation gracieuse de la météo**
   - Si `WeatherService` est indisponible lors de l'envoi d'un rappel, le courriel est envoyé **sans** avertissement météo (contrat `send_hike_reminder`). Le service météo n'est jamais bloquant.

8. **Objets-valeurs immuables**
   - Tous les objets-valeurs (`HikeStatus`, `Email`, `SkillLevel`, `OrganizerCertification`, etc.) sont implémentés comme `data class` Kotlin ou `enum class`, sans setters.

9. **Fabriques et dépôts comme interfaces dans le domaine**
   - Au livrable 2, les fabriques et dépôts sont des **interfaces** dans le paquetage du sous-domaine. Les implémentations réelles arrivent au livrable 3 ; pour l'instant, les tests utilisent des **stubs** sous `src/test/kotlin/projetseg3502/stubs/`.

10. **Patron façade par sous-domaine**
    - Chaque sous-domaine expose ses opérations à la couche application via une unique façade (`HikeLifecycleFacade`, `MembershipFacade`, `TrailCatalogFacade`, etc.). Les implémentations de cas d'utilisation composent plusieurs façades au besoin.

---

## 3. Modèle du domaine

### 3.1 Sous-domaine `hikelifecycle` (cœur)

Agrégat racine : `Hike`. Les `Registration` vivent à l'intérieur de l'agrégat. Les références vers les autres sous-domaines (`Hiker`, `Trail`) sont modélisées par id.

```mermaid
classDiagram
    direction LR

    class Hike {
        <<Entité racine>>
        -id: HikeId
        -name: String
        -date: HikeDate
        -registrationDeadline: RegistrationDeadline
        -status: HikeStatus
        -maxParticipants: MaxParticipants
        -cancellationReason: CancellationReason?
        -organizerId: HikerId
        -trailId: TrailId
    }

    class Registration {
        <<Entité>>
        -id: RegistrationId
        -hikerId: HikerId
        -signUpDate: DateTime
        -status: RegistrationStatus
        -position: WaitlistPosition?
    }

    class HikeId { <<Objet-valeur>> }
    class HikeDate { <<Objet-valeur>> }
    class RegistrationDeadline { <<Objet-valeur>> }
    class HikeStatus {
        <<Objet-valeur>>
        OUVERTE
        COMPLETE
        FERMEE
        ANNULEE
        TERMINEE
    }
    class MaxParticipants { <<Objet-valeur>> }
    class CancellationReason { <<Objet-valeur>> }
    class RegistrationId { <<Objet-valeur>> }
    class RegistrationStatus {
        <<Objet-valeur>>
        CONFIRMEE
        EN_ATTENTE
        ANNULEE
    }
    class WaitlistPosition { <<Objet-valeur>> }

    Hike "1" o-- "*" Registration : contient
    Hike --> HikeId
    Hike --> HikeDate
    Hike --> RegistrationDeadline
    Hike --> HikeStatus
    Hike --> MaxParticipants
    Hike --> CancellationReason
    Registration --> RegistrationId
    Registration --> RegistrationStatus
    Registration --> WaitlistPosition

    note for Hike "organizerId, trailId : références par id\nvers Hiker (membership) et Trail (trailcatalog)"
    note for Registration "hikerId : référence par id vers Hiker"
```

**Événements de domaine** : `HikeCreated`, `HikeCancelled`, `HikeClosed`, `HikerSignedUp`, `SignUpCancelled`, `ReminderSent`.

### 3.2 Sous-domaine `membership`

Agrégat racine : `Hiker`. Contient le profil, le statut d'adhésion, le niveau de compétence et, pour les organisateurs, la certification.

```mermaid
classDiagram
    direction LR

    class Hiker {
        <<Entité racine>>
        -id: HikerId
        -email: Email
        -name: String
        -birthDate: Date
        -skillLevel: SkillLevel
        -membershipStatus: MembershipStatus
        -certification: OrganizerCertification?
        -emergencyContact: EmergencyContact?
        -legalGuardian: LegalGuardian?
    }

    class HikerId { <<Objet-valeur>> }
    class Email { <<Objet-valeur>> }
    class SkillLevel {
        <<Objet-valeur>>
        NOVICE
        INTERMEDIAIRE
        EXPERIMENTE
        AVANCE
    }
    class MembershipStatus {
        <<Objet-valeur>>
        TEMPORAIRE
        ACTIF
        SUSPENDU
        EXPIRE
    }
    class OrganizerCertification {
        <<Objet-valeur>>
        -level: SkillLevel
        -expirationDate: Date
    }
    class EmergencyContact {
        <<Objet-valeur>>
        -name: String
        -phone: String
    }
    class LegalGuardian {
        <<Objet-valeur>>
        -name: String
    }

    Hiker --> HikerId
    Hiker --> Email
    Hiker --> SkillLevel
    Hiker --> MembershipStatus
    Hiker "1" --> "0..1" OrganizerCertification
    Hiker "1" --> "0..1" EmergencyContact
    Hiker "1" --> "0..1" LegalGuardian
```

**Événements de domaine** : `HikerRegistered`, `MembershipStatusChanged`, `OrganizerCertificationGranted`.

### 3.3 Sous-domaine `trailcatalog`

Agrégat racine : `Trail`. Les sentiers sont importés depuis la CCN ; le sous-domaine est **lecture seule** (pas de fabrique, pas de modification côté domaine).

```mermaid
classDiagram
    direction LR

    class Trail {
        <<Entité racine>>
        -id: TrailId
        -name: String
        -difficulty: Difficulty
        -openSeason: OpenSeason
        -length: Length
        -elevation: Elevation
        -permittedActivities: Set~ActivityType~
    }

    class TrailId { <<Objet-valeur>> }
    class Difficulty {
        <<Objet-valeur>>
        FACILE
        INTERMEDIAIRE
        DIFFICILE
    }
    class OpenSeason {
        <<Objet-valeur>>
        ETE
        HIVER
        ANNEE
    }
    class Length { <<Objet-valeur>> }
    class Elevation { <<Objet-valeur>> }
    class ActivityType {
        <<Objet-valeur>>
        RANDONNEE
        CYCLISME
        SKI
        EQUITATION
    }

    Trail --> TrailId
    Trail --> Difficulty
    Trail --> OpenSeason
    Trail --> Length
    Trail --> Elevation
    Trail "1" --> "*" ActivityType : permet
```

Note : la méthode `allowsHiking()` retourne `true` si `RANDONNEE ∈ permittedActivities`. Utilisée par `CreateHike` pour valider qu'un sentier CCN autorise la randonnée.

### 3.4 Sous-domaine `reporting` (Support)

Le sous-domaine `reporting` est un sous-domaine de **support** chargé de produire les rapports administratifs du club, en particulier le rapport d'utilisation des sentiers sur une période donnée (nombre de randonnées planifiées, nombre total de participants et taux ou nombre de randonnées annulées). Il agrège en lecture seule les données provenant du cycle de vie des randonnées (`hikelifecycle`) et du catalogue des sentiers (`trailcatalog`) sans en modifier l'état.

```mermaid
classDiagram
    class ReportingFacade {
        +generateTrailUsageReport(period: DatePeriod) TrailUsageReport
    }
    class TrailUsageReport {
        +DatePeriod period
        +List~TrailUsageEntry~ entries
        +int totalHikes
        +int totalParticipants
        +int cancelledHikes
    }
    class TrailUsageEntry {
        +TrailId trailId
        +String trailName
        +int hikeCount
        +int participantCount
        +int cancelledCount
    }
    class DatePeriod {
        +LocalDate startDate
        +LocalDate endDate
    }
    ReportingFacade --> TrailUsageReport : produit
    TrailUsageReport *-- TrailUsageEntry
    TrailUsageReport --> DatePeriod
```

### 3.5 Sous-domaine `authentication` (Générique)

Le sous-domaine `authentication` est un sous-domaine **générique** qui gère l'authentification des utilisateurs (connexion, déconnexion, gestion de session) ainsi que le contrôle d'accès fondé sur les rôles du système : visiteur, randonneur, organisateur et administrateur. Comme il ne comporte pas d'avantage concurrentiel propre au club, il repose sur une solution standard éprouvée (telle que Spring Security) plutôt que sur un développement sur mesure.

```mermaid
classDiagram
    class AuthenticationService {
        <<interface>>
        +authenticate(email: Email, rawPassword: String) AuthSession
        +logout(sessionId: String) void
        +hasRole(hikerId: HikerId, role: SystemRole) boolean
    }
    class AuthSession {
        +String sessionId
        +HikerId hikerId
        +Set~SystemRole~ roles
        +LocalDateTime expiresAt
    }
    class SystemRole {
        <<enumeration>>
        VISITEUR
        RANDONNEUR
        ORGANISATEUR
        ADMINISTRATEUR
    }
    AuthenticationService --> AuthSession : émet
    AuthSession --> SystemRole
```

### 3.6 Sous-domaine `notifications` (Générique)

Le sous-domaine `notifications` est un sous-domaine **générique** responsable de l'envoi des communications par courriel aux randonneurs lors des événements clés du domaine : confirmations d'inscription, attribution d'une position en liste d'attente, rappels avant une randonnée et avis d'annulation. Il délègue l'acheminement technique à un service de messagerie externe (`EmailService`) sans embarquer de logique métier propre au club.

```mermaid
classDiagram
    class EmailService {
        <<interface>>
        +sendEmail(recipient: Email, subject: String, body: String) void
    }
    class NotificationDispatcher {
        +onHikerSignedUp(event: HikerSignedUp) void
        +onHikeCancelled(event: HikeCancelled) void
        +sendReminder(recipient: Email, hikeDetails: String, weatherAlert: String?) void
    }
    class EmailMessage {
        +Email to
        +String subject
        +String body
    }
    NotificationDispatcher --> EmailService : délègue
    NotificationDispatcher ..> EmailMessage : construit
```

### 3.7 Sous-domaine `weather` (Générique)

Le sous-domaine `weather` est un sous-domaine **générique** qui fournit les prévisions météorologiques au point de départ d'un sentier pour une date donnée afin d'enrichir les rappels envoyés aux participants. Il s'appuie sur un fournisseur météorologique externe (`WeatherService`) et applique une dégradation gracieuse : en cas d'indisponibilité du service externe, les rappels sont tout de même expédiés sans avertissement météorologique.

```mermaid
classDiagram
    class WeatherService {
        <<interface>>
        +getForecast(trailId: TrailId, date: LocalDate) WeatherForecast?
    }
    class WeatherForecast {
        +TrailId trailId
        +LocalDate date
        +String condition
        +double temperatureCelsius
        +boolean isHazardous
    }
    WeatherService --> WeatherForecast : retourne
```


---

## 4. Réalisations de cas d'utilisation

### 4.1 `CreateHike`

**Niveau 1 — Vue d'ensemble**

```mermaid
sequenceDiagram
    actor Organisateur
    participant UI as Système (UI)
    participant UC as CreateHikeImpl
    participant HF as HikeLifecycleFacade
    participant MF as MembershipFacade
    participant TF as TrailCatalogFacade

    Organisateur->>UI: saisir données randonnée
    UI->>UC: create(dto)
    UC->>MF: find(organizerId)
    MF-->>UC: Hiker
    UC->>TF: find(trailId)
    TF-->>UC: Trail
    UC->>HF: createHike(draft, organizer, trail)
    HF-->>UC: Hike créée
    UC-->>UI: confirmation
```

**Niveau 2 — `HikeLifecycleFacade.createHike`**

```mermaid
sequenceDiagram
    participant UC as CreateHikeImpl
    participant HF as HikeLifecycleFacade
    participant H as Hiker
    participant T as Trail
    participant Factory as HikeFactory
    participant Repo as HikeRepository
    participant Events as DomainEventEmitter

    UC->>HF: createHike(draft, organizer, trail)
    HF->>H: canOrganizeAtLevel(difficulty, date)
    H-->>HF: true
    HF->>T: allowsHiking()
    T-->>HF: true
    HF->>T: isOpenOn(date)
    T-->>HF: true
    Note over HF: vérifier deadline < date \net deadline à moins de 14 jours
    HF->>Factory: create(draft)
    Factory-->>HF: Hike
    HF->>Repo: save(hike)
    HF->>Events: emit(HikeCreated)
    HF-->>UC: Hike
```

### 4.2 `CancelHike`

**Niveau 1**

```mermaid
sequenceDiagram
    actor Acteur as Organisateur ou Admin
    participant UI
    participant UC as CancelHikeImpl
    participant HF as HikeLifecycleFacade

    Acteur->>UI: annuler randonnée + motif
    UI->>UC: cancel(dto)
    UC->>HF: cancelHike(hikeId, reason)
    HF-->>UC: Hike annulée
    UC-->>UI: notification aux participants
```

**Niveau 2 — `HikeLifecycleFacade.cancelHike`**

```mermaid
sequenceDiagram
    participant UC as CancelHikeImpl
    participant HF as HikeLifecycleFacade
    participant Repo as HikeRepository
    participant Hike
    participant Events as DomainEventEmitter

    UC->>HF: cancelHike(hikeId, reason)
    HF->>Repo: findById(hikeId)
    Repo-->>HF: Hike
    HF->>Hike: cancel(reason)
    Note over Hike: vérifier statut ≠ TERMINEE et ≠ ANNULEE
    HF->>Repo: save(hike)
    HF->>Events: emit(HikeCancelled)
```

### 4.3 `CloseHike`

**Niveau 1**

```mermaid
sequenceDiagram
    participant Scheduler as Déclencheur temporel
    participant UC as CloseHikeImpl
    participant HF as HikeLifecycleFacade

    Scheduler->>UC: close(dto)
    UC->>HF: closeHike(hikeId)
    HF-->>UC: Hike fermée
```

**Niveau 2 — `HikeLifecycleFacade.closeHike`**

```mermaid
sequenceDiagram
    participant UC as CloseHikeImpl
    participant HF as HikeLifecycleFacade
    participant Repo as HikeRepository
    participant Hike
    participant Clock
    participant Events as DomainEventEmitter

    UC->>HF: closeHike(hikeId)
    HF->>Repo: findById(hikeId)
    Repo-->>HF: Hike
    HF->>Clock: today()
    Clock-->>HF: today
    HF->>Hike: close(today)
    Note over Hike: vérifier deadline atteinte \net statut ∈ {OUVERTE, COMPLETE}
    HF->>Repo: save(hike)
    HF->>Events: emit(HikeClosed)
```

### 4.4 `SignUpForHike`

**Niveau 1**

```mermaid
sequenceDiagram
    actor Marcheur
    participant UI
    participant UC as SignUpForHikeImpl
    participant MF as MembershipFacade
    participant HF as HikeLifecycleFacade

    Marcheur->>UI: s'inscrire à une randonnée
    UI->>UC: signUp(dto)
    UC->>MF: find(hikerId)
    MF-->>UC: Hiker
    UC->>HF: signUp(hikeId, hiker)
    HF-->>UC: Registration
    UC-->>UI: confirmation ou mise en liste d'attente
```

**Niveau 2 — `HikeLifecycleFacade.signUp`**

```mermaid
sequenceDiagram
    participant UC as SignUpForHikeImpl
    participant HF as HikeLifecycleFacade
    participant Repo as HikeRepository
    participant Hike
    participant Clock
    participant Events as DomainEventEmitter

    UC->>HF: signUp(hikeId, hiker)
    Note over HF: vérifier hiker.status.canSignUpForHikes
    HF->>Repo: findById(hikeId)
    Repo-->>HF: Hike
    HF->>Clock: now()
    Clock-->>HF: now
    HF->>Hike: registerHiker(regId, hikerId, now)
    Note over Hike: vérifier statut, deadline, \nnon déjà inscrit
    alt Capacité disponible
        Hike-->>HF: Registration CONFIRMEE
    else Capacité atteinte
        Hike-->>HF: Registration EN_ATTENTE
    end
    HF->>Repo: save(hike)
    HF->>Events: emit(HikerSignedUp)
```

### 4.5 `CancelSignUp`

**Niveau 1**

```mermaid
sequenceDiagram
    actor Marcheur
    participant UI
    participant UC as CancelSignUpImpl
    participant Repo as HikeRepository
    participant HF as HikeLifecycleFacade

    Marcheur->>UI: annuler mon inscription
    UI->>UC: cancel(dto)
    UC->>Repo: findByRegistrationId(regId)
    Repo-->>UC: Hike
    UC->>HF: cancelSignUp(hikeId, regId, requesterId)
    HF-->>UC: Hike (mise à jour)
```

**Niveau 2 — `HikeLifecycleFacade.cancelSignUp`**

```mermaid
sequenceDiagram
    participant UC as CancelSignUpImpl
    participant HF as HikeLifecycleFacade
    participant Repo as HikeRepository
    participant Hike
    participant Events as DomainEventEmitter

    UC->>HF: cancelSignUp(hikeId, regId, requesterId)
    HF->>Repo: findById(hikeId)
    Repo-->>HF: Hike
    HF->>Hike: cancelRegistration(regId, requesterId)
    Note over Hike: vérifier statut ∈ {OUVERTE, COMPLETE}, \nrequester == inscrit
    Note over Hike: promouvoir premier en \nliste d'attente si places libres
    HF->>Repo: save(hike)
    HF->>Events: emit(SignUpCancelled)
```

### 4.6 `SendHikeReminder`

**Niveau 1**

```mermaid
sequenceDiagram
    participant Scheduler
    participant UC as SendHikeReminderImpl
    participant HF as HikeLifecycleFacade
    participant Weather as WeatherService
    participant MF as MembershipFacade
    participant Email as EmailService

    Scheduler->>UC: sendReminder(dto)
    UC->>HF: find(hikeId)
    HF-->>UC: Hike
    Note over UC: si Hike ANNULEE, retour
    UC->>Weather: forecastFor(trailId, date)
    Weather-->>UC: WeatherLookup
    UC->>MF: find(hikerId) * N
    MF-->>UC: Hikers
    UC->>Email: sendAll(messages)
    UC->>HF: recordReminderSent(hikeId, count, warningIncluded)
```

**Niveau 2 — Logique de l'implémentation**

```mermaid
sequenceDiagram
    participant UC as SendHikeReminderImpl
    participant Hike
    participant Weather as WeatherService
    participant Email as EmailService
    participant HF as HikeLifecycleFacade

    UC->>Hike: notifiedHikerIds()
    Hike-->>UC: List<HikerId>
    UC->>Weather: forecastFor(trailId, date)
    alt Available(forecast) et précipitation
        Weather-->>UC: Available(forecast)
        Note over UC: body + "Avertissement météo : …"
    else Available(forecast) sans pluie
        Weather-->>UC: Available(forecast)
        Note over UC: body de base
    else Unavailable
        Weather-->>UC: Unavailable
        Note over UC: body de base (dégradation gracieuse)
    end
    UC->>Email: sendAll(messages)
    UC->>HF: recordReminderSent(…)
    Note over HF: emit(ReminderSent)
```

### 4.7 Cas d'utilisation `BrowseHikes`

#### Niveau 1 — Vue d'ensemble (Architecture)

```mermaid
sequenceDiagram
    actor Utilisateur
    participant App as BrowseHikesImpl
    participant HikeFacade as HikeLifecycleFacade
    participant TrailFacade as TrailCatalogFacade
    participant MemberFacade as MembershipFacade

    Utilisateur->>App: listOpenHikes() / searchHikes(query) / listHikesMatchingHikerSkill(query)
    alt Recherche ou consultation ouverte
        App->>HikeFacade: listAll()
        App->>TrailFacade: listAll()
    else Filtrage selon le niveau du randonneur
        App->>MemberFacade: find(hikerId)
        App->>HikeFacade: listAll()
        App->>TrailFacade: listAll()
    end
    App-->>Utilisateur: Liste filtrée et triée des randonnées ouvertes
```

#### Niveau 2 — Logique détaillée

```mermaid
sequenceDiagram
    participant App as BrowseHikesImpl
    participant HikeRepo as HikeRepository
    participant TrailRepo as TrailRepository
    participant MemberRepo as HikerRepository

    App->>MemberRepo: findById(hikerId)
    MemberRepo-->>App: hiker
    alt Statut d'adhésion != ACTIF
        App-->>App: lastResults = emptyList()
    else Statut d'adhésion == ACTIF
        App->>HikeRepo: findAll()
        HikeRepo-->>App: hikes
        App->>TrailRepo: findAll()
        TrailRepo-->>App: trails
        loop Pour chaque randonnée
            App->>App: Vérifier status == OUVERTE et trail.difficulty.requiredLevel() >= hiker.skillLevel
        end
        App->>App: Trier par startDateTime croissant
    end
```

---

### 4.8 Cas d'utilisation `RegisterHiker`

#### Niveau 1 — Vue d'ensemble (Architecture)

```mermaid
sequenceDiagram
    actor Visiteur
    participant App as RegisterHikerImpl
    participant MemberFacade as MembershipFacade
    participant Emitter as DomainEventEmitter

    Visiteur->>App: register(RegisterHikerDto)
    App->>App: Vérifier waiverAccepted == true
    App->>MemberFacade: registerHiker(profile, invitationCode)
    MemberFacade->>Emitter: emit(HikerRegistered)
    MemberFacade-->>App: Hiker (statut TEMPORAIRE)
    App-->>Visiteur: Compte créé
```

#### Niveau 2 — Logique détaillée

```mermaid
sequenceDiagram
    participant App as RegisterHikerImpl
    participant Facade as MembershipFacade
    participant Repo as HikerRepository
    participant Factory as HikerFactory
    participant Clock as Clock
    participant Emitter as DomainEventEmitter

    App->>App: require(request.waiverAccepted)
    App->>Facade: registerHiker(profile, invitationCode)
    Facade->>Repo: isInvitationCodeValid(invitationCode)
    Repo-->>Facade: true
    Facade->>Repo: findByEmail(profile.email)
    Repo-->>Facade: null
    Facade->>Clock: today()
    Clock-->>Facade: currentDate
    alt profile.isMinorOn(currentDate)
        Facade->>Facade: require(profile.legalGuardian != null)
    end
    Facade->>Factory: create(profile, invitationCode)
    Factory-->>Facade: hiker (TEMPORAIRE)
    Facade->>Repo: save(hiker)
    Facade->>Emitter: emit(HikerRegistered)
```

---

### 4.9 Cas d'utilisation `UpdateHiker`

#### Niveau 1 — Vue d'ensemble (Architecture)

```mermaid
sequenceDiagram
    actor Acteur as Randonneur / Administrateur
    participant App as UpdateHikerImpl
    participant MemberFacade as MembershipFacade
    participant Emitter as DomainEventEmitter

    alt Mise à jour du profil
        Acteur->>App: updateProfile(UpdateHikerProfileDto)
        App->>MemberFacade: updateProfile(hikerId, updatedProfile)
    else Changement de statut d'adhésion
        Acteur->>App: updateMembershipStatus(UpdateMembershipStatusDto)
        App->>MemberFacade: changeMembershipStatus(hikerId, newStatus, adminId)
        MemberFacade->>Emitter: emit(MembershipStatusChanged)
    else Attribution d'une certification d'organisateur
        Acteur->>App: grantOrganizerCertification(GrantOrganizerCertificationDto)
        App->>MemberFacade: grantOrganizerCertification(hikerId, certification, adminId)
        MemberFacade->>Emitter: emit(OrganizerCertificationGranted)
    end
```

#### Niveau 2 — Logique détaillée

```mermaid
sequenceDiagram
    participant App as UpdateHikerImpl
    participant Facade as MembershipFacade
    participant Repo as HikerRepository
    participant Hiker as Hiker
    participant Clock as Clock
    participant Emitter as DomainEventEmitter

    Note over App,Emitter: Scénario : Attribution d'une certification d'organisateur
    App->>App: require(adminId.isNotBlank() && adminId != hikerId)
    App->>Clock: today()
    Clock-->>App: today
    App->>App: require(expiryDate.isAfter(today))
    App->>App: require(certificateNumber !in issuedCertificates)
    App->>Facade: grantOrganizerCertification(hikerId, certification, adminId)
    Facade->>Repo: findById(hikerId)
    Repo-->>Facade: hiker
    Facade->>Hiker: grantCertification(certification)
    Facade->>Repo: save(hiker)
    Facade->>Emitter: emit(OrganizerCertificationGranted)
```


---

## 5. Déclaration d'utilisation de l'AI générative
Dans le cadre de ce livrable, un assistant d'intelligence artificielle générative (**Gemini**) a été utilisé comme outil d'aide au développement et à la documentation, conformément aux règles académiques du cours SEG3502 :

* **Tâches assistées :**
  * Génération des squelettes initiaux des définitions de pas Cucumber (`RegisterHikerSteps.kt`, `UpdateHikerSteps.kt`, `BrowseHikesSteps.kt`) à partir des fichiers `.feature` existants.
  * Assistance à la rédaction des implémentations des cas d'utilisation (`RegisterHikerImpl.kt`, `UpdateHikerImpl.kt`, `BrowseHikesImpl.kt`) en respectant les façades et objets-valeurs du domaine déjà conçus.
  * Mise en forme de la syntaxe des diagrammes de classes et de séquence en Mermaid pour les sections 3 et 4 du rapport.
* **Vérification et validation humaine :**
  * Chaque classe et chaque test généré a été relu, adapté aux conventions du dépôt et validé par l'exécution automatisée de la suite complète des **46 scénarios Cucumber** via Gradle et GitHub Actions (`contracts.yml`).
  * Les diagrammes Mermaid ont été vérifiés manuellement afin d'assurer leur cohérence exacte avec les signatures et les règles d'affaires du code source.



---

## 6. Références

- [SEG3102Fall2026/auction-system-tutorials — branche `uc_realization`](https://github.com/SEG3102Fall2026/auction-system-tutorials/tree/uc_realization)
1. **Documentation officielle Kotlin (v2.0)** — Types de données, classes de valeurs (`@JvmInline value class`) et collections standard.
2. **Documentation Cucumber-JVM & Gherkin (v7.18)** — Syntaxe Gherkin en français (`# language: fr`) et annotations `io.cucumber.java.fr`.
3. **Documentation Mermaid.js** — Diagrammes de classes (`classDiagram`) et diagrammes de séquence (`sequenceDiagram`).
4. **Spécifications du système CAR-HMS** — Documents de besoins et modèles du Livrable 1 du cours SEG3502 (Université d'Ottawa, Automne 2026).

---

## 7. Intégration continue (bonus)

Workflow : `.github/workflows/contracts.yml` (déclenchement manuel).

- Premier run (pré-implémentation) : [run #46066833147](https://github.com/lchar026/SEG3502-Projet/actions/runs/46066833147) — 46 échecs
- Run final : * **Exécution réussie du workflow GitHub Actions (`contracts.yml` — 46/46 scénarios réussis) :** [Run #46105223116](https://github.com)
