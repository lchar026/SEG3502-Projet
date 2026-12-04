# CAR-HMS

Système de gestion des randonnées du club Cairn (SEG 3502).

## Démarrer en local

Sans base de données (H2 en mémoire) :

```bash
./gradlew bootRun
```

L'app démarre sur `http://localhost:8080`. Profil actif par défaut : `local`.

## Démarrer avec Docker Compose (Postgres + web)

```bash
docker compose up --build
```

- `postgres` : Postgres 16 sur le port 5432 (user/password/db = `carhms`).
- `app` : l'application Spring Boot, profil `docker,jpa`, port 8080.
- `web` : frontend Angular servi par Nginx sur le port 4200, proxy `/api` et `/admin` vers `app`.

Pour tout arrêter et effacer le volume :

```bash
docker compose down -v
```

## Frontend en local (dev)

```bash
cd frontend
npm install
npx ng serve
```

L'app est disponible sur `http://localhost:4200` et appelle le backend sur `http://localhost:8080`.

Comptes de démo seedés au démarrage :

- `admin@cairn.ca` / `admin123`
- `organizer@cairn.ca` / `org123`
- `hiker@cairn.ca` / `hiker123`

## Tests

```bash
./gradlew test
```

Les scénarios Cucumber (français) se trouvent dans `src/test/resources/projetseg3502/contracts/`.

## Structure

- `src/main/kotlin/projetseg3502/domain/` — agrégats, objets-valeurs, façades (7 sous-domaines).
- `src/main/kotlin/projetseg3502/application/` — cas d'utilisation, services (interfaces), DTOs.
- `src/main/kotlin/projetseg3502/infrastructure/` — beans Spring, persistance JPA, services techniques.
- `src/test/kotlin/projetseg3502/stepdefs/` — step defs Cucumber.
- `src/test/kotlin/projetseg3502/stubs/` — stubs in-memory pour les tests.
- `frontend/` — Angular 18 (standalone components, routage, services, auth via cookies).

## Profils

- `local` (défaut) : H2 en mémoire, mode PostgreSQL.
- `docker` : connexion Postgres via variables d'environnement (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
- `jpa` : active les adaptateurs JPA (sinon repos in-memory).

## CI

GitHub Actions — `.github/workflows/contracts.yml` exécute les scénarios Cucumber à chaque push.
