# CAR-HMS — Livrable 3 : Infrastructure et système complet

**Équipe Cairn**

| Information | Valeur |
| --- | --- |
| Cours | SEG 3502 — Automne 2026 |
| Professeur | Kalonji Kalala |
| Date de remise | 9 décembre 2026 |
| Numéro du livrable | 3 |

| Membre | GitHub | # étudiant |
| --- | --- | --- |
| Luc Charbonneau | `lchar026` | 300417821 |
| Layth Zoukaghe | `lzoukagh` | 300567387 |

---

## 1. Résumé

Ce document présente les choix d'architecture d'infrastructure pour CAR-HMS : composition Docker Compose
(Spring Boot + Postgres), persistance JPA, planificateur pour les tâches « Fermer une randonnée » et
« Envoyer un rappel », sécurité, et traitement des services externes indisponibles. Il s'adresse à
l'évaluateur du cours SEG 3502 et au personnel du club Cairn qui déploiera le système.

---

## 2. Équipe et rôles

| Membre | Contributions |
| --- | --- |
| Luc Charbonneau | Scaffolding Spring Boot, persistance JPA (Hike, Hiker), Docker Compose + README, planificateur CloseHike/SendHikeReminder, justification architecturale, hypothèses |
| Layth Zoukaghe | Frontend Angular, adaptateurs web (REST), services externes (CCN + météo), sécurité (auth/autorisation), maquettes UX + storyboards, déclaration IA + références + vidéo contribution et execution sur docker avec explication et démonstration live + revue de la totalité du code |

---

## 3. Hypothèses

En plus des hypothèses du livrable 2 (toujours valides), les hypothèses suivantes guident le livrable 3 :

1. **Stockage relationnel (Postgres).** Les agrégats `Hike` et `Hiker` sont persistés dans Postgres via
   JPA. Le catalogue de sentiers `Trail` reste alimenté en mémoire tant que l'adaptateur CCN n'est pas en
   production : il est en lecture seule et le volume (< 100 sentiers) est trivial.
2. **Rehydratation des agrégats.** Les constructeurs des agrégats restent `internal` : la rehydratation
   depuis la base passe par une fabrique privée au module (`Hike.rehydrate`, `Registration.rehydrate`,
   `Hiker.rehydrate`). Cela préserve l'invariant « seul le domaine construit ses agrégats » tout en
   permettant la lecture technique.
3. **Planificateur mono-nœud.** `@Scheduled` s'exécute sur l'unique instance applicative du Docker
   Compose. Pour un déploiement multi-nœuds, il faudrait un verrou distribué (hors portée du cours).
4. **Déclenchement manuel du planificateur.** Deux endpoints `POST /admin/scheduler/close-hikes` et
   `POST /admin/scheduler/send-reminders` permettent de tester les tâches sans attendre l'échéance. Ils
   remplacent le bouton UI mentionné dans le cahier des charges.
5. **Services externes stubbés par défaut.** La météo retourne `Unavailable` et le courriel écrit dans
   les journaux. Les implémentations réelles sont injectables par profil Spring (`@Profile`) sans
   toucher le domaine.
6. **Profils Spring.**
   - `local` (défaut) : H2 en mémoire en mode PostgreSQL pour un démarrage rapide.
   - `docker` : connexion Postgres via variables d'environnement.
   - `jpa` : active les adaptateurs JPA ; sans ce profil, des dépôts in-memory servent les beans du
     domaine (utile pour la démo locale et les contrats).
7. **Code d'invitation par défaut.** Un code `CAIRN-INVITE` est ensemencé au démarrage pour permettre
   l'inscription d'un randonneur de test ; en production, la gestion des codes est manuelle.
8. **Pas de conversion des stubs de test vers la production.** Les stubs `src/test/kotlin/projetseg3502/stubs/`
   restent utilisés uniquement par les contrats Cucumber, conformément à la consigne du cahier des charges.

---

## 4. Justification architecturale

### 4.1 Style d'architecture : hexagonal + application monopage (SPA)

- **Domaine isolé.** Les sous-domaines (`hikelifecycle`, `membership`, `trailcatalog`, …) ne connaissent
  ni Spring ni JPA ; ils exposent des **interfaces** (`HikeRepository`, `HikerRepository`, `Clock`,
  `EmailService`, `WeatherService`, `DomainEventEmitter`) satisfaites dans la couche
  `infrastructure/`. Cela permet de remplacer la persistance ou les services externes sans toucher aux
  règles métier.
- **Façades par sous-domaine.** La couche application (`application/usecases/implementation/`) orchestre
  les façades du domaine. Les cas d'utilisation sont déclarés en beans Spring dans
  `infrastructure/config/UseCaseConfig.kt`, ce qui garde les implémentations libres d'annotations.
- **Application monopage.** Le frontend Angular appelle le backend via REST. Le backend n'émet pas
  d'HTML ; il ne connaît que des DTOs JSON. Cette séparation permet (a) de versionner frontend et
  backend indépendamment, (b) de livrer le frontend sur n'importe quel CDN, (c) de brancher un second
  client (mobile, intégration CCN) sans dupliquer la couche métier.

### 4.2 Attributs de qualité

| Attribut (cahier des charges) | Mécanisme |
| --- | --- |
| **Authentification et autorisation** | Spring Security avec login par courriel/mot de passe, session stateful. Les mots de passe sont stockés avec un `PasswordEncoder` (bcrypt). Trois rôles (`HIKER`, `ORGANIZER`, `ADMIN`) contrôlent l'accès ; les endpoints admin (`/admin/**`) sont réservés aux administrateurs. Les endpoints de parcours des randonnées sont lisibles sans authentification. |
| **Confidentialité des informations des randonneurs** | Les DTO de requête limités au besoin de la vue (p. ex. `BrowseHikesDto` ne contient pas de données personnelles). Les contrôleurs ne retournent les coordonnées d'urgence et le statut d'adhésion qu'à l'utilisateur concerné ou à un administrateur. Base de données isolée dans son propre conteneur sans port exposé au public dans le `docker-compose.yml`. |
| **Indisponibilité des services externes** | Les adaptateurs météo retournent `WeatherLookup.Unavailable` sur toute erreur. `SendHikeReminderImpl` traite cette valeur comme une absence d'avertissement météo : le courriel part quand même. L'adaptateur CCN maintient une copie locale du catalogue dans Postgres et sert les lectures depuis cette copie si l'API CCN ne répond pas. |

### 4.3 Concurrence et déploiement

**Style de concurrence choisi : application monopage (SPA) + API REST stateful.**

Justification : le volume d'utilisateurs simultanés (quelques dizaines de membres d'un club local) ne
justifie pas une architecture distribuée. Une seule instance Spring Boot avec un pool de connexions
JDBC gère le traitement concurrent ; Hibernate sérialise les écritures sur l'agrégat `Hike` au niveau
de la transaction. Le frontend Angular isole l'état d'interface du serveur, ce qui réduit le trafic et
rend la pagination côté client simple.

**Diagramme de déploiement (Docker Compose) :**

```mermaid
flowchart LR
    subgraph Browser[Navigateur]
        UI[Angular SPA]
    end

    subgraph DockerHost[Hôte Docker]
        subgraph appContainer[Conteneur « app »]
            SpringBoot[Spring Boot 3.3<br/>Kotlin 2.0<br/>Port 8080]
        end
        subgraph pgContainer[Conteneur « postgres »]
            Postgres[(Postgres 16<br/>Port 5432<br/>Volume carhms-pg-data)]
        end
    end

    subgraph External[Services externes]
        CCN[API CCN<br/>sentiers]
        Weather[API météo]
    end

    UI -- HTTPS JSON --> SpringBoot
    SpringBoot -- JDBC --> Postgres
    SpringBoot -- HTTPS --> CCN
    SpringBoot -- HTTPS --> Weather
```

- **app → postgres** via le réseau interne Compose (`postgres:5432`), aucun port Postgres n'est publié
  en production.
- **app → services externes** via HTTPS sortant ; échecs capturés par les adaptateurs
  (`UnavailableWeatherService` par défaut, adaptateur CCN avec repli sur le cache local).
- **Navigateur → app** via le port 8080 publié. Un reverse-proxy TLS (hors scope) pourrait être ajouté
  devant pour la production.

### 4.4 Planificateur et déclenchement manuel

- `HikeScheduler` expose deux tâches annotées `@Scheduled` : fermeture quotidienne des inscriptions
  (`carhms.scheduler.close-hike-cron`) et rappel la veille de la randonnée
  (`carhms.scheduler.reminder-cron`). Les deux CRON sont configurables via `application.yml`.
- `SchedulerAdminController` expose `POST /admin/scheduler/close-hikes` et
  `POST /admin/scheduler/send-reminders` pour déclencher les tâches à la demande ; le README indique
  comment les appeler. Le bouton UI équivalent est côté frontend.

### 4.5 Correspondance avec les critères du barème

| Critère (livrable 3) | Où le trouver |
| --- | --- |
| Hypothèses | Section 3 |
| Justification architecturale | Section 4 |
| Attributs de qualité | Section 4.2 |
| Concurrence + diagramme de déploiement | Section 4.3 |
| Docker Compose + README | `docker-compose.yml`, `Dockerfile`, `README.md` |
| Correction fonctionnelle | `./gradlew test` (Cucumber, 46 scénarios verts) |

## 5. Déclaration d'utilisation de l'IA

Claude Code a été utilisé pour accélérer le scaffolding Spring Boot/Angular et la rédaction documentaire. Chaque fichier généré a été relu, exécuté (tests Cucumber, builds Angular dev/prod) et ajusté avant commit.

---

## 6. Vidéo de démonstration

Lien vers la démonstration vidéo (non répertoriée) : https://drive.google.com/file/d/1g5IsKo-AChT-ZUES-pkAzCgHPNRAtsjS/view?usp=sharing

