package com.example.movieapp.ui.screen.detail

import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieTrailer

sealed interface MovieDetailUiState {
    data class Success(
        val movieDetail: Movie,
        val movieTrailer: MovieTrailer?,
    ) : MovieDetailUiState

    data class Failed(val error: String) : MovieDetailUiState
    object Loading : MovieDetailUiState
}
