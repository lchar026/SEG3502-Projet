# CAR-HMS — Livrable 2 : Domaine

**Équipe Cairn**

| Information | Valeur |
| --- | --- |
| Cours | SEG 3502 — Automne 2026 |
| Professeur | *(à compléter)* |
| Date de remise | 4 décembre 2026 |
| Numéro du livrable | 2 |

| Membre | GitHub | # étudiant |
| --- | --- | --- |
| Luc Charbonneau | `lchar026` | *(à compléter)* |
| Layth Zoukaghe | *(à compléter)* | *(à compléter)* |

---

## 1. Sommaire exécutif

Ce document décrit la conception tactique du système de gestion d'événements de randonnée Cairn (CAR-HMS) : modèle du domaine par sous-domaine et réalisations UML des cas d'utilisation. Il s'adresse au professeur et à l'équipe de développement, et accompagne l'implémentation Kotlin du dépôt.

---

## 2. Description de l'équipe et des rôles

| Membre | Contributions principales | Heures estimées |
| --- | --- | --- |
| Luc Charbonneau | Workflow CI, sous-domaines `hikelifecycle` / `membership` / `trailcatalog` (diagrammes + code), réalisations UC `CreateHike`, `CancelHike`, `CloseHike`, `SignUpForHike`, `CancelSignUp`, `SendHikeReminder`, section hypothèses, squelette du document | *(à compléter)* |
| Layth Zoukaghe | Sous-domaines `reporting` / `authentication` / `notifications` / `weather` (diagrammes + code), réalisations UC `BrowseHikes` (3), `RegisterHiker`, `UpdateHiker` (3), déclaration AI, références, finalisation du document | *(à compléter)* |

Répartition approximativement égale (50/50) en points et en complexité.

---

## 3. Hypothèses et décisions de conception

Les décisions suivantes ne découlent pas directement des contrats Cucumber ni des exigences, mais sont requises par la conception tactique.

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

## 4. Modèle du domaine

### 4.1 Sous-domaine `hikelifecycle` (cœur)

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

### 4.2 Sous-domaine `membership`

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

### 4.3 Sous-domaine `trailcatalog`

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

### 4.4 Sous-domaine `reporting` — *(coéquipier)*

### 4.5 Sous-domaine `authentication` — *(coéquipier)*

### 4.6 Sous-domaine `notifications` — *(coéquipier)*

### 4.7 Sous-domaine `weather` — *(coéquipier)*

---

## 5. Réalisations de cas d'utilisation

Cas d'utilisation exclus (selon la consigne) : `Se connecter`, `Se déconnecter`, `Générer le rapport d'utilisation des sentiers`.

Pour chaque cas d'utilisation, niveau 1 (vue d'ensemble façade + collaborations majeures) et niveau 2 (détail de chaque opération).

### 5.1 `CreateHike`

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

### 5.2 `CancelHike`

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

### 5.3 `CloseHike`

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

### 5.4 `SignUpForHike`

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

### 5.5 `CancelSignUp`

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

### 5.6 `SendHikeReminder`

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

### 5.7 `BrowseHikes` — *(coéquipier)*

### 5.8 `RegisterHiker` — *(coéquipier)*

### 5.9 `UpdateHiker` — *(coéquipier)*

---

## 6. Déclaration d'utilisation de l'AI générative

*(section à compléter par le coéquipier — décrire quels outils ont été utilisés, pour quoi, et comment les contributions ont été vérifiées)*

---

## 7. Références

*(section à compléter par le coéquipier)*

- Projet exemple : [SEG3102Fall2026/auction-system-tutorials — branche `uc_realization`](https://github.com/SEG3102Fall2026/auction-system-tutorials/tree/uc_realization)

---

## 8. Intégration continue (bonus)

Workflow GitHub Actions : `.github/workflows/contracts.yml` (déclenchement manuel).

- **Premier run (tous les contrats échouent, pré-implémentation)** : [run #46066833147](https://github.com/lchar026/SEG3502-Projet/actions/runs/46066833147) — 46 scénarios, 46 échecs
- **Run final (tous les contrats réussissent)** : *(à insérer à la fin)*
