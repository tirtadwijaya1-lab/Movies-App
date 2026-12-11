package com.example.movieapp.ui.screen.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.movieapp.domain.repository.MovieRepository
import com.example.movieapp.ui.navigation.MovieDetailScreenRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieReviewViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MovieReviewUiState>(MovieReviewUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val route = savedStateHandle.toRoute<MovieDetailScreenRoute>()
    private var pagination = 1

    init {
        loadMovieReviews()
    }

    fun loadMovieReviews(isRetry: Boolean = false) {
        val currentState = _uiState.value
        if (currentState is MovieReviewUiState.Success
            && (currentState.isAppending || currentState.endReached
                    || (!isRetry && currentState.appendError == null))
        ) return

        viewModelScope.launch {
            if (currentState is MovieReviewUiState.Success)
                _uiState.value = currentState.copy(isAppending = true, appendError = null)
            else
                _uiState.value = MovieReviewUiState.Loading

            movieRepository.getMovieReviews(route.movieId, pagination)
                .onSuccess { data ->
                    Log.d("MovieReviewViewModel", "${data.totalPages}")
                    val currentReviews = (currentState as? MovieReviewUiState.Success)
                        ?.reviewData?.reviews.orEmpty()

                    val newReviews = (currentReviews + data.reviews).distinctBy { it.id }

                    _uiState.value = MovieReviewUiState.Success(
                        reviewData = data.copy(reviews = newReviews),
                        isAppending = false,
                        endReached = data.page == data.totalPages
                    )

                    pagination++
                }
                .onFailure { error ->
                    val message = error.message ?: "Load data Failed"
                    if (currentState is MovieReviewUiState.Success) {
                        _uiState.value =
                            currentState.copy(isAppending = false, appendError = message)
                    } else {
                        _uiState.value = MovieReviewUiState.Failed(message)
                    }
                }
        }
    }
}
