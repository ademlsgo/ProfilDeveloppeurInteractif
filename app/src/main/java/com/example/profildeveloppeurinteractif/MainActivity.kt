package com.example.profildeveloppeurinteractif

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.profildeveloppeurinteractif.ui.theme.ProfilDeveloppeurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilDeveloppeurTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProfileContainer(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// =====================================================================
// CONTAINER : connecte le ViewModel à Compose
// =====================================================================

/**
 * 1. récupère le ViewModel
 * 2. collecte le StateFlow
 * 3. transmet les valeurs à l'écran
 * 4. transmet les fonctions du ViewModel comme callbacks
 */
@Composable
fun ProfileContainer(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        profile = uiState.profile,
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        visibleProjects = uiState.visibleProjects,
        onContactClick = {
            // Plus tard : ouvrir l'application mail
        },
        onPortfolioClick = {
            // Plus tard : ouvrir le portfolio
        },
        modifier = modifier
    )
}

// =====================================================================
// ÉCRAN : stateless (reçoit des valeurs + des callbacks)
// =====================================================================

@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    visibleProjects: List<ProjectUi>,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ProfileHeader(name = profile.name, role = profile.role)
        }
        item {
            ProfileDescription(description = profile.description)
        }
        item {
            Column {
                SectionTitle(title = "Compétences")
                Spacer(modifier = Modifier.height(8.dp))
                SkillRow(skills = profile.skills)
            }
        }
        item {
            Column {
                SectionTitle(title = "Projets")
                Spacer(modifier = Modifier.height(8.dp))
                ProjectSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange
                )
                Spacer(modifier = Modifier.height(8.dp))
                FavoriteFilterRow(
                    showOnlyFavorites = showOnlyFavorites,
                    onToggle = onToggleFavoriteFilter
                )
                ProjectCountText(count = visibleProjects.size)
            }
        }
        if (visibleProjects.isEmpty()) {
            item {
                EmptyProjectsMessage(showOnlyFavorites = showOnlyFavorites)
            }
        } else {
            items(
                items = visibleProjects,
                key = { project -> project.id }
            ) { project ->
                ProjectCard(
                    project = project,
                    isFavorite = project.id in favoriteProjectIds,
                    onFavoriteClick = { onFavoriteClick(project.id) }
                )
            }
        }
        item {
            ContactSection(
                email = profile.email,
                location = profile.location,
                availability = profile.availability
            )
        }
        item {
            ProfileActions(
                onContactClick = onContactClick,
                onPortfolioClick = onPortfolioClick
            )
        }
    }
}

// =====================================================================
// En-tête : avatar + badge (Box) et identité
// =====================================================================

@Composable
fun ProfileHeader(
    name: String,
    role: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(name = name)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = role,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ProfileAvatar(
    name: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(88.dp)) {
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Image(
                imageVector = Icons.Default.Person,
                contentDescription = "Avatar de $name",
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
                modifier = Modifier.padding(12.dp)
            )
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary
        ) {
            Text(
                text = "Dispo",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun ProfileDescription(
    description: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

// =====================================================================
// Compétences : LazyRow + SkillChip
// =====================================================================

@Composable
fun SkillRow(
    skills: List<String>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(skills) { skill ->
            SkillChip(label = skill)
        }
    }
}

@Composable
fun SkillChip(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

// =====================================================================
// Contact : ÉTAT LOCAL (rememberSaveable) – afficher / masquer
// =====================================================================

/**
 * Composable STATEFUL : il garde lui-même l'état "ouvert / fermé".
 * Cet état ne concerne que l'affichage de cette zone : il n'a pas besoin du ViewModel.
 * rememberSaveable le conserve aussi lors d'une rotation de l'écran.
 */
@Composable
fun ContactSection(
    email: String,
    location: String,
    availability: String,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            TextButton(onClick = { isExpanded = !isExpanded }) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isExpanded) {
                        "Masquer les informations de contact"
                    } else {
                        "Afficher les informations de contact"
                    }
                )
            }
            if (isExpanded) {
                ContactDetails(
                    email = email,
                    location = location,
                    availability = availability,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ContactDetails(
    email: String,
    location: String,
    availability: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = email,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = "Email") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Email, contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Localisation",
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = location,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ) {
            Text(
                text = "✅ $availability",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun ProfileActions(
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Button(
            onClick = onContactClick,
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = Icons.Default.Email, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Contacter")
        }
        Spacer(modifier = Modifier.width(12.dp))
        OutlinedButton(
            onClick = onPortfolioClick,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = "Portfolio")
        }
    }
}

// =====================================================================
// Projets : recherche, filtre, compteur, cartes (tous stateless)
// =====================================================================

@Composable
fun ProjectSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(text = "Rechercher un projet") },
        placeholder = { Text(text = "Titre, technologie, année…") },
        singleLine = true,
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Effacer la recherche"
                    )
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun FavoriteFilterRow(
    showOnlyFavorites: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Favoris uniquement",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = showOnlyFavorites,
            onCheckedChange = { onToggle() }
        )
    }
}

@Composable
fun ProjectCountText(
    count: Int,
    modifier: Modifier = Modifier
) {
    val label = if (count <= 1) "projet affiché" else "projets affichés"
    Text(
        text = "$count $label",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
    )
}

@Composable
fun EmptyProjectsMessage(
    showOnlyFavorites: Boolean,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (showOnlyFavorites) {
            "Aucun projet favori ne correspond. Ajoutez un favori avec le ♥."
        } else {
            "Aucun projet ne correspond à votre recherche."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Composable
fun ProjectCard(
    project: ProjectUi,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 16.dp, end = 4.dp)) {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = project.technologies.joinToString(" • ") + " — ${project.year}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            FavoriteButton(
                isFavorite = isFavorite,
                projectTitle = project.title,
                onClick = onFavoriteClick
            )
        }
    }
}

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    projectTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) {
                "Retirer $projectTitle des favoris"
            } else {
                "Ajouter $projectTitle aux favoris"
            },
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

// =====================================================================
// PREVIEWS : utilisent directement l'écran stateless (pas de ViewModel)
// =====================================================================

@Preview(showBackground = true, name = "1 - Recherche vide, aucun favori (clair)")
@Composable
fun ProfileScreenDefaultPreview() {
    val profile = sampleProfile()
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(
            profile = profile,
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = emptySet(),
            onFavoriteClick = {},
            visibleProjects = profile.projects,
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}

@Preview(showBackground = true, name = "2 - Recherche « Kotlin » + favoris uniquement (sombre)")
@Composable
fun ProfileScreenFilteredPreview() {
    val profile = sampleProfile()
    val favorites = setOf(1, 3, 4)
    ProfilDeveloppeurTheme(darkTheme = true) {
        ProfileScreen(
            profile = profile,
            searchQuery = "Kotlin",
            onSearchQueryChange = {},
            showOnlyFavorites = true,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = favorites,
            onFavoriteClick = {},
            visibleProjects = filterProjects(
                projects = profile.projects,
                searchQuery = "Kotlin",
                showOnlyFavorites = true,
                favoriteProjectIds = favorites
            ),
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}
