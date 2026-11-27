package com.example.profildeveloppeurinteractif

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Gère l'état principal de l'écran profil et les actions de l'utilisateur.
 * Il ne dépend d'aucun composant Compose de l'interface.
 */
class ProfileViewModel : ViewModel() {

    // État modifiable : PRIVÉ, seul le ViewModel peut le changer
    private val _uiState = MutableStateFlow(ProfileUiState())

    // Version publique en lecture seule, observée par l'interface
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Événement : le texte de recherche a changé. */
    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(searchQuery = query).withVisibleProjects()
        }
    }

    /** Événement : activer / désactiver le filtre « favoris uniquement ». */
    fun onToggleFavoriteFilter() {
        _uiState.update { state ->
            state.copy(showOnlyFavorites = !state.showOnlyFavorites).withVisibleProjects()
        }
    }

    /** Événement : ajouter le projet aux favoris, ou le retirer s'il y est déjà. */
    fun onFavoriteClick(projectId: Int) {
        _uiState.update { state ->
            val newFavorites = if (projectId in state.favoriteProjectIds) {
                state.favoriteProjectIds - projectId
            } else {
                state.favoriteProjectIds + projectId
            }
            state.copy(favoriteProjectIds = newFavorites).withVisibleProjects()
        }
    }

    // Recalcule la liste affichée à partir des autres états
    private fun ProfileUiState.withVisibleProjects(): ProfileUiState {
        return copy(
            visibleProjects = filterProjects(
                projects = profile.projects,
                searchQuery = searchQuery,
                showOnlyFavorites = showOnlyFavorites,
                favoriteProjectIds = favoriteProjectIds
            )
        )
    }
}
