# Profil développeur interactif

## Description

Cette application Android (Kotlin + Jetpack Compose) présente le portfolio interactif d'un développeur Android junior, Adem Fellah.
C'est la troisième version de l'application « Profil développeur » : après la fiche simple puis l'amélioration UI (listes et Material 3), l'écran est maintenant **interactif et réactif**.

L'utilisateur peut :
- **rechercher un projet** par titre, description, technologie (ex. « Kotlin », « HTML ») ou année (ex. « 2025 ») ;
- **ajouter ou retirer un projet des favoris** avec l'icône ♥ de chaque carte ;
- **afficher uniquement les projets favoris** avec l'interrupteur « Favoris uniquement » ;
- voir le **nombre de projets affichés** (« 5 projets affichés », « 1 projet affiché »), mis à jour avec la recherche et le filtre ;
- **afficher ou masquer les informations de contact** (email, localisation, disponibilité).

Les données restent locales, dans le code Kotlin (`ProfileData.kt`).

## États gérés par l'application

| État | Où il est stocké | Rôle |
|---|---|---|
| `searchQuery` | `ProfileUiState` (ViewModel) | Texte saisi dans le champ de recherche |
| `showOnlyFavorites` | `ProfileUiState` (ViewModel) | Filtre « favoris uniquement » activé ou non |
| `favoriteProjectIds` | `ProfileUiState` (ViewModel) | Identifiants des projets favoris (`Set<Int>`) |
| `visibleProjects` | `ProfileUiState` (ViewModel) | Liste réellement affichée, calculée à partir des trois états précédents |
| `profile` | `ProfileUiState` (ViewModel) | Données du profil (nom, rôle, compétences, projets…) |
| `isExpanded` | `ContactSection` (état local) | Zone de contact ouverte ou fermée |

Le nombre de projets affichés n'est pas un état séparé : c'est simplement `visibleProjects.size`, ce qui évite d'avoir deux valeurs à synchroniser.

## État local

> **Quel état avez-vous conservé directement dans un composable et pourquoi ?**

L'état **`isExpanded`** (afficher / masquer les informations de contact) reste dans le composable **`ContactSection`**, avec `rememberSaveable { mutableStateOf(false) }`.

C'est un état **purement visuel** : il ne concerne que cette zone de l'écran, aucun autre composable n'en a besoin et il ne fait partie d'aucune règle de l'application (recherche, favoris). Le placer dans le ViewModel compliquerait le code sans bénéfice.
J'ai choisi `rememberSaveable` plutôt que `remember` pour que la zone reste ouverte après une rotation de l'écran.

## State Hoisting

> **Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?**

`ProfileScreen` ne crée et ne stocke **aucun état principal** : il reçoit toutes les valeurs à afficher en paramètres (`searchQuery`, `showOnlyFavorites`, `favoriteProjectIds`, `visibleProjects`, `profile`) et toutes les actions sous forme de **callbacks** (`onSearchQueryChange`, `onToggleFavoriteFilter`, `onFavoriteClick`…).
Quand l'utilisateur tape du texte ou clique sur ♥, l'écran ne modifie rien lui-même : il **signale l'événement** vers le haut. L'état a été « remonté » (*hoisted*) jusqu'au ViewModel.
C'est ce qui permet de l'afficher dans les previews avec n'importe quel état, sans ViewModel.
Les composants enfants (`ProjectSearchField`, `FavoriteFilterRow`, `ProjectCard`, `FavoriteButton`) suivent le même principe.

## ViewModel

> **Quel est le rôle de votre ViewModel dans cette application ?**

`ProfileViewModel` est la **source de vérité** de l'écran. Il :
- détient l'état principal (`ProfileUiState`) ;
- reçoit les événements de l'interface : `onSearchQueryChange(query)`, `onToggleFavoriteFilter()`, `onFavoriteClick(projectId)` ;
- applique la logique (ajouter / retirer un favori, recalculer la liste filtrée avec `filterProjects`) ;
- publie le nouvel état.

Il ne dépend d'aucun composant Compose de l'interface, et il survit aux changements de configuration (rotation), donc la recherche et les favoris ne sont pas perdus.

## StateFlow

> **Comment l'interface est-elle informée lorsqu'un état change ?**

Dans le ViewModel, l'état est un `MutableStateFlow` **privé** (`_uiState`) : lui seul peut le modifier.
Il expose une version **publique en lecture seule** : `val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()`.

Quand une action arrive, le ViewModel crée une nouvelle copie de l'état avec `_uiState.update { it.copy(...) }`. Le `StateFlow` émet alors cette nouvelle valeur.
Dans `ProfileContainer`, `viewModel.uiState.collectAsState()` transforme ce flux en état Compose : à chaque nouvelle valeur, Compose **recompose** automatiquement les parties de l'écran concernées (liste, compteur, icônes ♥, interrupteur).

```
ProfileViewModel ──publie un état──▶ ProfileContainer ──collecte──▶ ProfileScreen
       ▲                                                                │
       └────────────────── événement (callback) ───────────────────────┘
```

## Organisation du code

| Élément | Fichier | Rôle |
|---|---|---|
| `ProjectUi`, `DeveloperProfile`, `sampleProfile()` | `ProfileData.kt` | Modèles et données locales (chaque projet a un `id`) |
| `ProfileUiState` | `ProfileUiState.kt` | Classe qui regroupe l'état principal de l'écran |
| `filterProjects()` | `ProfileUiState.kt` | Fonction pure qui calcule la liste affichée (utilisée par le ViewModel et les previews) |
| `ProfileViewModel` | `ProfileViewModel.kt` | Gère l'état principal et les actions, l'expose avec `StateFlow` |
| `ProfileContainer` | `MainActivity.kt` | Récupère le ViewModel, collecte l'état, transmet valeurs et callbacks |
| `ProfileScreen` | `MainActivity.kt` | Écran **stateless** : affiche l'état reçu |
| `ContactSection` | `MainActivity.kt` | Composable **stateful** : état local afficher / masquer le contact |
| `ProjectSearchField` | `MainActivity.kt` | Champ de recherche (avec bouton pour effacer) |
| `FavoriteFilterRow` | `MainActivity.kt` | Interrupteur « Favoris uniquement » |
| `ProjectCountText` | `MainActivity.kt` | « N projet(s) affiché(s) » avec accord singulier / pluriel |
| `ProjectCard` + `FavoriteButton` | `MainActivity.kt` | Carte projet réutilisable avec cœur plein / vide |
| `ProfileHeader`, `SkillRow`, `SkillChip`… | `MainActivity.kt` | Composables d'affichage conservés du devoir précédent |
| `ProfilDeveloppeurTheme` | `ui/theme/` | Thème Material 3 clair / sombre (couleurs, typographie, formes) |

## Previews

Les deux previews appellent directement `ProfileScreen` (stateless), **sans ViewModel** :

1. **`ProfileScreenDefaultPreview`** (thème clair) : recherche vide, aucun favori, les 5 projets affichés.
2. **`ProfileScreenFilteredPreview`** (thème sombre) : recherche « Kotlin », filtre favoris activé, 3 favoris → seuls les favoris qui utilisent Kotlin sont affichés (2 projets).

## Capture d'écran

![Previews : état par défaut et état filtré](docs/capture.png)
