package com.example.movieapp.ui.screen.detail

import com.example.movieapp.domain.model.MovieReviews

sealed interface MovieReviewUiState {
    data class Success(
        val reviewData: MovieReviews,
        val isAppending: Boolean = false,
        val endReached: Boolean = false,
        val appendError: String? = null
    ) : MovieReviewUiState

    data class Failed(val error: String) : MovieReviewUiState

    object Loading : MovieReviewUiState
}
