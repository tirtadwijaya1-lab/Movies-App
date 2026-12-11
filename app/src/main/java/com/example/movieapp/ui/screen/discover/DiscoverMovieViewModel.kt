package com.example.movieapp.ui.screen.discover

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.movieapp.domain.repository.DiscoverMovieRepository
import com.example.movieapp.ui.navigation.DiscoverMovieScreenRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoverMovieViewModel @Inject constructor(
    private val discoverMovieRepository: DiscoverMovieRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow<DiscoverMoviesUiState>(DiscoverMoviesUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val route = savedStateHandle.toRoute<DiscoverMovieScreenRoute>()
    private var pagination = 1

    init {
        loadDiscoverMovieList()
    }

    fun loadDiscoverMovieList(isRetry: Boolean = false) {
        val currentState = _uiState.value

        /**
         *  Prevent Duplicate Calls when load next page,
         *  reach end of pagination, and retry fetch if data already loaded
         *  */
        if (currentState is DiscoverMoviesUiState.Success
            && (currentState.isAppending || currentState.endReached
                    || (!isRetry && currentState.appendError != null))
        ) return

        viewModelScope.launch {
            /* Change State when screen loads more movie */
            if (currentState is DiscoverMoviesUiState.Success)
                _uiState.value = currentState.copy(isAppending = true, appendError = null)
            else
                _uiState.value = DiscoverMoviesUiState.Loading

            discoverMovieRepository.discoverMoviesByGenre(route.genreId, pagination)
                .onSuccess { data ->
                    val currentMovies = (currentState as? DiscoverMoviesUiState.Success)
                        ?.movieData?.movies.orEmpty()

                    val newMovies = (currentMovies + data.movies).distinctBy { it.id }

                    _uiState.value = DiscoverMoviesUiState.Success(
                        movieData = data.copy(movies = newMovies),
                        isAppending = false,
                        endReached = data.pages >= data.totalPages
                    )

                    /* increment pagination value */
                    pagination++
                }
                .onFailure { error ->
                    val message = error.message ?: "Load data Failed"

                    if (currentState is DiscoverMoviesUiState.Success) {
                        _uiState.value =
                            currentState.copy(isAppending = false, appendError = message)
                    } else {
                        _uiState.value = DiscoverMoviesUiState.Failed(message)
                    }
                }
        }
    }
}
