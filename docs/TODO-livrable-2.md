# Livrable 2 — à faire

Ma part est dans `docs/livrable-2.md`. Le format Markdown n'est pas figé — le contenu peut être copié-collé hors de ce fichier et le `.md` supprimé si on préfère Word, PDF ou autre.

## Fait

- CI GitHub Actions (`.github/workflows/contracts.yml`)
- Sous-domaines `hikelifecycle`, `membership`, `trailcatalog`
- UC `CreateHike`, `CancelHike`, `CloseHike`, `SignUpForHike`, `CancelSignUp`, `SendHikeReminder` (impl + step defs + diagrammes)
- Hypothèses de conception (section 3)

## À faire

### UC (7 UC, 25 scénarios)

| UC | Fichier .feature |
| --- | --- |
| `BrowseHikes` | `browse_hikes.feature`, `search_hikes.feature`, `list_hikes_matching_hiker_skill.feature` |
| `RegisterHiker` | `register_hiker.feature` |
| `UpdateHiker` | `update_hiker_profile.feature`, `update_membership_status.feature`, `grant_organizer_certification.feature` |

Pour chacun : step defs dans `src/test/kotlin/projetseg3502/stepdefs/` et impl dans `src/main/kotlin/projetseg3502/application/usecases/implementation/`.

### Document

- Section 4 : sous-domaines `reporting`, `authentication`, `notifications`, `weather` (paragraphe + diagramme Mermaid)
- Section 5 : réalisations UC `BrowseHikes`, `RegisterHiker`, `UpdateHiker` (niveau 1 + niveau 2)
- Section 6 : déclaration d'utilisation de l'AI générative (5 pts)
- Section 7 : références
- Section 2 : numéros d'étudiants

## CI (bonus)

Après que tous les scénarios passent :

```bash
gh workflow run contracts.yml
```

Coller le lien du run vert dans la section 8.
