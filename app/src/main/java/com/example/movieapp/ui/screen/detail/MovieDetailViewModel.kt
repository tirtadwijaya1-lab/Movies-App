package com.example.movieapp.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.movieapp.domain.repository.MovieRepository
import com.example.movieapp.ui.navigation.MovieDetailScreenRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val route = savedStateHandle.toRoute<MovieDetailScreenRoute>()

    init {
        loadMovieDetails()
    }

    fun loadMovieDetails() {
        _uiState.value = MovieDetailUiState.Loading

        viewModelScope.launch {
            val detailDeferred = async {
                movieRepository.getMovieDetails(route.movieId)
            }

            val trailerDeferred = async {
                movieRepository.getMovieTrailer(route.movieId)
            }

            val detailResult = detailDeferred.await()
            val trailerResult = trailerDeferred.await()

            detailResult.fold(
                onSuccess = { data ->
                    _uiState.value = MovieDetailUiState.Success(
                        movieDetail = data,
                        movieTrailer = trailerResult.getOrNull()
                    )
                },
                onFailure = { error ->
                    _uiState.value = MovieDetailUiState.Failed(
                        error = error.message ?: "Load data failed"
                    )
                }
            )
        }
    }
}
