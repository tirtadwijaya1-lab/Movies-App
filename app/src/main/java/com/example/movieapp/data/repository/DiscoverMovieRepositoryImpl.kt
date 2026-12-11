package com.example.movieapp.data.repository

import com.example.movieapp.data.mapper.mapToDomain
import com.example.movieapp.data.remote.api.DiscoverMovieApiService
import com.example.movieapp.domain.model.MovieData
import com.example.movieapp.domain.repository.DiscoverMovieRepository
import javax.inject.Inject

class DiscoverMovieRepositoryImpl @Inject constructor(
    private val discoverMovieApi: DiscoverMovieApiService
) : DiscoverMovieRepository {
    override suspend fun discoverMoviesByGenre(genreId: Int, discoverPage: Int): Result<MovieData> {
        try {
            val response = discoverMovieApi.discoverMoviesByGenre(genreId, discoverPage)
            return Result.success(response.mapToDomain())
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }
}
