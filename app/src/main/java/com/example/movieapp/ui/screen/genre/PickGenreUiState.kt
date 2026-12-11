package com.example.movieapp.ui.screen.genre

import com.example.movieapp.domain.model.GenreData

sealed interface PickGenreUiState {
    data class Success(val genreData: GenreData) : PickGenreUiState
    data class Failed(val error: String) : PickGenreUiState
    object Loading : PickGenreUiState
}
