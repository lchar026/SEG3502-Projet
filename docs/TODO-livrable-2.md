# Livrable 2 — ce qu'il reste à faire

Ma part est dans `docs/livrable-2.md` en tant que document unique. **Si on préfère un autre format (Word, PDF, document séparé par membre, etc.), le contenu peut être copié-collé hors de ce fichier et le `.md` supprimé.** Le `.md` n'est qu'une sortie Markdown — pas un livrable figé.

**Date de remise : 4 décembre 2026.**

---

## État actuel

```bash
./gradlew test
```

- 46 scénarios Cucumber au total
- **21 passent** (les 6 UC déjà faits : CreateHike, CancelHike, CloseHike, SignUpForHike, CancelSignUp, SendHikeReminder)
- **25 échouent** avec `UndefinedStepException` — ce sont les UC restants

Rapport HTML : `build/reports/tests/test/index.html`

---

## Ce qui est déjà fait (ne pas refaire)

- Workflow CI GitHub Actions (`.github/workflows/contracts.yml`, déclenchement manuel)
- Sous-domaines `hikelifecycle`, `membership`, `trailcatalog` — code + diagrammes Mermaid (sections 4.1 à 4.3 du doc)
- Hypothèses et décisions de conception (section 3)
- Implémentations UC + step defs Cucumber pour CreateHike, CancelHike, CloseHike, SignUpForHike, CancelSignUp, SendHikeReminder
- Diagrammes de séquence niveau 1 + niveau 2 pour ces 6 UC (sections 5.1 à 5.6)
- Squelette complet du document `docs/livrable-2.md` (table d'équipe, sommaire, sections numérotées)

---

## Ce qu'il reste à faire (~50 %)

### A. Cas d'utilisation à implémenter (7 UC, 25 scénarios)

| UC | Fichier .feature | Scénarios |
| --- | --- | --- |
| `BrowseHikes` — consultation | `src/test/resources/projetseg3502/contracts/browse_hikes.feature` | 3 |
| `BrowseHikes` — recherche | `src/test/resources/projetseg3502/contracts/search_hikes.feature` | 5 |
| `BrowseHikes` — liste adaptée au niveau | `src/test/resources/projetseg3502/contracts/list_hikes_matching_hiker_skill.feature` | 3 |
| `RegisterHiker` | `src/test/resources/projetseg3502/contracts/register_hiker.feature` | 4 |
| `UpdateHiker` — profil | `src/test/resources/projetseg3502/contracts/update_hiker_profile.feature` | 4 |
| `UpdateHiker` — statut adhésion | `src/test/resources/projetseg3502/contracts/update_membership_status.feature` | 3 |
| `UpdateHiker` — certification organisateur | `src/test/resources/projetseg3502/contracts/grant_organizer_certification.feature` | 3 |

Pour chacun :

1. Écrire les step definitions dans `src/test/kotlin/projetseg3502/stepdefs/` (un fichier par UC suggéré).
   - **Piège français** : les annotations `@Etantdonné`, `@Et`, `@Quand`, `@Alors` viennent de `io.cucumber.java.fr`. Cucumber **enlève le préfixe "que"/"qu'"** après le mot-clé. Donc pour `Étant donné qu'un randonneur …`, l'annotation doit être `@Etantdonné("un randonneur …")` et **non** `@Etantdonné("qu'un randonneur …")`. Voir `CreateHikeSteps.kt` comme exemple.
2. Compléter l'implémentation UC dans `src/main/kotlin/projetseg3502/application/usecases/implementation/` (squelettes avec `TODO("Livrable 2 — coéquipier")`).
3. Au besoin, ajouter des méthodes de requête à `HikeRepository` (ex : `findOpenHikes()`, `findHikesMatchingSkill(SkillLevel)`) et les implémenter dans `InMemoryHikeRepository`.

Modèles à copier : `CreateHikeImpl.kt`, `SignUpForHikeImpl.kt`, `CreateHikeSteps.kt`.

### B. Sous-domaines à documenter (section 4 du doc)

Quatre sections vides :

- 4.4 `reporting`
- 4.5 `authentication`
- 4.6 `notifications`
- 4.7 `weather`

Pour chacun : 2–3 phrases + un diagramme de classes Mermaid (comme les sections 4.1 à 4.3).

### C. Réalisations de cas d'utilisation (section 5 du doc)

Trois sections à compléter :

- 5.7 `BrowseHikes`
- 5.8 `RegisterHiker`
- 5.9 `UpdateHiker`

Pour chaque UC : **deux diagrammes de séquence Mermaid** — niveau 1 (acteur → UI → UC → façades) et niveau 2 (façade → entité / dépôt / factory / event emitter). Voir sections 5.1 à 5.6 comme modèle.

### D. Déclaration d'utilisation de l'AI générative (section 6)

**Obligatoire — 5 points** selon l'énoncé 2026. À décrire :

- Outils utilisés (ChatGPT, Claude Code, Copilot, etc.)
- Tâches précises (code, diagrammes, rédaction)
- Comment la sortie a été vérifiée / révisée
- Limitations rencontrées

### E. Références (section 7)

Au minimum : énoncé du livrable, documentation DDD, Mermaid, Cucumber, projet exemple SEG3102 (déjà listé).

### F. Finalisation

- Table d'équipe (section 2) : numéros d'étudiants, heures estimées.
- Professeur, date exacte de remise à confirmer dans l'en-tête.

---

## CI (bonus 10 %)

Une fois tous les scénarios Cucumber verts localement :

```bash
gh workflow run contracts.yml
```

Attendre le run vert, puis coller le lien dans la **section 8** du document sous *"Run final (tous les contrats réussissent)"*. Ne pas livrer sans ce lien si on vise le bonus.
