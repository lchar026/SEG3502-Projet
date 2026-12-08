# Livrable 3 — TODO Layth

Salut Layth,

J'ai pris une plus grande part du scaffolding (backend complet + frontend) ; il te reste
essentiellement la **vidéo de démonstration** et quelques finitions rédactionnelles.

## 1. Vidéo de démonstration (MUST)

- **Format** : écran enregistré, 5 à 10 minutes, voix off ou commentaire écrit à l'écran.
- **Scénario suggéré** (couvre les UCs clés) :
  1. Lancer `docker compose up --build` et montrer les 3 conteneurs (postgres, app, web).
  2. Ouvrir `http://localhost:4200`.
  3. Se connecter en tant que **hiker** (`hiker@cairn.ca` / `hiker123`), naviguer les randonnées,
     filtrer par sentier/difficulté/date.
  4. Ouvrir une randonnée, **s'inscrire**, puis **annuler** l'inscription.
  5. Se déconnecter, se connecter en tant que **organizer** (`organizer@cairn.ca` / `org123`), créer
     une nouvelle randonnée.
  6. Se connecter en tant que **admin** (`admin@cairn.ca` / `admin123`), aller sur **Admin**, cliquer
     « Fermer les inscriptions arrivées à échéance » et « Envoyer les rappels (J-1) ».
  7. Montrer le dossier `/docs` et pointer `livrable-3.md` (justification architecturale).
- **Livrer** : lien YouTube/Drive non-répertorié que tu ajouteras dans `docs/livrable-3.md` (section finale).

## 2. Déclaration d'utilisation de l'IA (MUST)

- Annexe à ajouter dans `docs/livrable-3.md` (section 5).
- Exigence uOttawa : lister les outils IA utilisés, pour quoi, et comment on a vérifié les sorties.
- Suggestion de contenu : « Claude Code a été utilisé pour accélérer le scaffolding Spring Boot/Angular
  et la rédaction documentaire. Chaque fichier généré a été relu, exécuté (tests Cucumber, builds
  Angular dev/prod) et ajusté avant commit. »

## 3. Section « Équipe et rôles » à mettre à jour (MUST)

Dans `docs/livrable-3.md` section 2, le tableau actuel te liste encore sur `Frontend Angular / REST / Auth`.
J'ai finalement fait tout ça moi-même. Nouvelle répartition proposée (à adapter si tu veux) :

| Membre | Contributions |
| --- | --- |
| Luc Charbonneau | Scaffolding Spring Boot, persistance JPA, Docker Compose multi-services (postgres + app + web), planificateur + endpoints admin, contrôleurs REST, sécurité Spring (auth/CORS/session), frontend Angular 18 (SPA complète), justification architecturale, hypothèses |
| Layth Zoukaghe | Vidéo de démonstration, déclaration d'utilisation d'IA, relecture du document |

## 4. Nice-to-have (optionnel)

Les stubs suivants sont déjà couverts par les hypothèses 1 et 5 ; les remplacer est optionnel :

- **Adaptateur CCN réel** : remplacer `InMemoryTrailRepositoryBean` par un adaptateur HTTP qui lit
  l'API CCN et cache le résultat dans Postgres. L'hypothèse 1 couvre déjà le cas « in-memory tant que
  non intégré ».
- **Adaptateur météo réel** : remplacer `UnavailableWeatherService` par un adaptateur HTTP (p. ex.
  Open-Meteo). L'hypothèse 5 couvre déjà le cas « indisponible ».

## État actuel du projet (ce que j'ai déjà fait)

### Backend
- Spring Boot 3.3 + Kotlin 2.0 + JPA/Hibernate, profils `local` (H2), `docker` (Postgres), `jpa`.
- Persistance JPA pour `Hike`, `Registration`, `Hiker`, codes d'invitation.
- Contrôleurs REST sous `/api/hikes`, `/api/hikers`, `/api/trails`, `/api/auth`.
- Auth Spring Security (login/logout/me) avec session + cookies, CORS pour `http://localhost:4200`.
- Planificateur `@Scheduled` + endpoints admin `POST /admin/scheduler/close-hikes` et
  `POST /admin/scheduler/send-reminders`.
- Seeder : comptes de démo admin/organizer/hiker + code `CAIRN-INVITE`.
- 46 scénarios Cucumber verts (`./gradlew test`).

### Frontend
- Angular 18 standalone components, routing, lazy loading.
- Pages : login, inscription membre (code d'invitation), liste de randonnées avec filtres,
  détail de randonnée (inscription/désinscription/annulation/fermeture), création de randonnée,
  profil, admin (déclencheurs planificateur).
- `AuthService` + `ApiService` avec `withCredentials` pour les cookies de session.
- Build dev + prod passent.

### Docker / Infra
- `Dockerfile` backend (multi-stage, JRE 17).
- `frontend/Dockerfile` (build node → nginx) + `frontend/nginx.conf` (proxy `/api` et `/admin`).
- `docker-compose.yml` avec `postgres` + `app` + `web`, healthcheck Postgres, volume
  `carhms-pg-data`.

### Documentation
- `docs/livrable-3.md` : hypothèses, justification architecturale, attributs de qualité, diagramme
  de déploiement Mermaid, mapping barème.
- `README.md` : instructions démarrage local + Docker Compose + frontend dev.

Ping-moi si tu as besoin que je filme la démo moi-même ou si tu veux que je t'aide sur la rédaction
de l'annexe IA.

— Luc


Salut Luc,
Tout est prêt de mon côté et poussé sur le repo ! Voici ce que j'ai fait et mis à jour :
1. Vidéo de démonstration : J'ai tourné et mis en ligne la démo complète en non-répertorié (lancement docker compose up --build avec les 3 conteneurs, création de randonnées en tant qu'organizer, filtrage/inscription/annulation en tant que hiker, déclenchement des tâches planifiées en tant qu'admin, et tour rapide de docs/livrable-3.md). J'ai ajouté le lien dans la section finale de docs/livrable-3.md.
2. Documentation (docs/livrable-3.md) :
	• Mis à jour le tableau Équipe et rôles (section 2) avec la nouvelle répartition.
	• Ajouté la Déclaration d'utilisation de l'IA (section 5) détaillant l'usage de Claude Code et nos vérifications.
3. Petits correctifs techniques :
	• Dans frontend/Dockerfile : remplacé npm ci par npm install car package-lock.json bloquait le build Docker.
	• Dans frontend/src/app/hike-list.component.ts : ajouté l'import DatePipe qui manquait pour afficher la liste des randonnées sans erreur console.
Tu peux jeter un œil rapide sur GitHub pour valider, mais normalement tout est bon pour la remise de demain !
— Layth
