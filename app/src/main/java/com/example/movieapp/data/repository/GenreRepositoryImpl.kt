package com.example.movieapp.data.repository

import com.example.movieapp.data.mapper.mapToDomain
import com.example.movieapp.data.remote.api.GenreMovieApiService
import com.example.movieapp.domain.model.GenreData
import com.example.movieapp.domain.repository.GenreRepository
import javax.inject.Inject

class GenreRepositoryImpl @Inject constructor(
    private val genreApi: GenreMovieApiService
) : GenreRepository {
    override suspend fun getGenreMovies(): Result<GenreData> {
        try {
            val response = genreApi.getGenreMovies()
            return Result.success(response.mapToDomain())
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }
}
