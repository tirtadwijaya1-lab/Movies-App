package com.example.movieapp.ui.screen.discover

import com.example.movieapp.domain.model.MovieData

sealed interface DiscoverMoviesUiState {
    data class Success(
        val movieData: MovieData,
        val isAppending: Boolean = false,
        val endReached: Boolean = false,
        val appendError: String? = null
    ) : DiscoverMoviesUiState

    data class Failed(val error: String) : DiscoverMoviesUiState
    object Loading : DiscoverMoviesUiState
}
