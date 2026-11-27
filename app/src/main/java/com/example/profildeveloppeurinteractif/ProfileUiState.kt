package com.example.profildeveloppeurinteractif

/**
 * État principal de l'écran profil, regroupé dans une seule classe.
 * Le ViewModel publie une nouvelle copie de cet objet à chaque changement.
 */
data class ProfileUiState(
    val profile: DeveloperProfile = sampleProfile(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: Set<Int> = emptySet(),
    val visibleProjects: List<ProjectUi> = profile.projects
)

/**
 * Calcule la liste affichée à partir de la recherche et du filtre.
 * Fonction Kotlin pure (sans Compose) : utilisée par le ViewModel et par les previews.
 *
 * La recherche porte sur le titre, la description, les technologies et l'année.
 */
fun filterProjects(
    projects: List<ProjectUi>,
    searchQuery: String,
    showOnlyFavorites: Boolean,
    favoriteProjectIds: Set<Int>
): List<ProjectUi> {
    val query = searchQuery.trim()

    return projects
        .filter { project ->
            !showOnlyFavorites || project.id in favoriteProjectIds
        }
        .filter { project ->
            query.isEmpty() ||
                project.title.contains(query, ignoreCase = true) ||
                project.description.contains(query, ignoreCase = true) ||
                project.technologies.any { it.contains(query, ignoreCase = true) } ||
                project.year.toString().contains(query)
        }
}
