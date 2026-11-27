package com.example.profildeveloppeurinteractif

// =====================================================================
// Données locales (aucun appel réseau, aucune base de données)
// =====================================================================

data class ProjectUi(
    val id: Int,
    val title: String,
    val description: String,
    val technologies: List<String>,
    val year: Int
)

data class DeveloperProfile(
    val name: String,
    val role: String,
    val description: String,
    val skills: List<String>,
    val projects: List<ProjectUi>,
    val email: String,
    val location: String,
    val availability: String
)

fun sampleProfile(): DeveloperProfile {
    return DeveloperProfile(
        name = "Adem Fellah",
        role = "Développeur Android junior",
        description = "Étudiant en informatique passionné par le mobile. " +
                "Je crée des applications Android modernes avec Kotlin et Jetpack Compose.",
        skills = listOf("Kotlin", "Jetpack Compose", "Material 3", "ViewModel", "Git / GitHub"),
        projects = sampleProjects(),
        email = "adem.fellah@email.com",
        location = "Paris, France",
        availability = "Disponible pour une alternance"
    )
}

fun sampleProjects(): List<ProjectUi> {
    return listOf(
        ProjectUi(
            id = 1,
            title = "Product Explorer",
            description = "Catalogue de produits avec écran d'accueil, liste et thème clair / sombre.",
            technologies = listOf("Kotlin", "Compose", "Material 3"),
            year = 2026
        ),
        ProjectUi(
            id = 2,
            title = "Profil développeur",
            description = "Fiche de profil construite avec des composables réutilisables.",
            technologies = listOf("Kotlin", "Compose"),
            year = 2026
        ),
        ProjectUi(
            id = 3,
            title = "Snake",
            description = "Petit jeu du serpent réalisé pour apprendre la logique de jeu.",
            technologies = listOf("Kotlin"),
            year = 2025
        ),
        ProjectUi(
            id = 4,
            title = "Portfolio web",
            description = "Site personnel responsive présentant mes projets.",
            technologies = listOf("HTML", "CSS", "JavaScript"),
            year = 2025
        ),
        ProjectUi(
            id = 5,
            title = "Gestion de tâches",
            description = "Application de bureau pour organiser des tâches par priorité.",
            technologies = listOf("Java", "JavaFX"),
            year = 2024
        )
    )
}
