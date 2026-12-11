package com.example.movieapp.ui.screen.genre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.domain.repository.GenreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PickGenreViewModel @Inject constructor(
    private val genreRepository: GenreRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<PickGenreUiState>(PickGenreUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadMovieGenreList()
    }

    fun loadMovieGenreList() {
        viewModelScope.launch {
            genreRepository.getGenreMovies()
                .onSuccess { genreList -> _uiState.value = PickGenreUiState.Success(genreList) }
                .onFailure { error ->
                    _uiState.value = PickGenreUiState.Failed(error.message ?: "Load data failed")
                }
        }
    }
}
