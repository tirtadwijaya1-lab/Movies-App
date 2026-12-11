package com.example.movieapp.data.repository

import com.example.movieapp.data.mapper.mapToDomain
import com.example.movieapp.data.remote.api.MovieApiService
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieReviews
import com.example.movieapp.domain.model.MovieTrailer
import com.example.movieapp.domain.repository.MovieRepository
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val movieApi: MovieApiService
) : MovieRepository {
    override suspend fun getMovieDetails(movieId: Int): Result<Movie> {
        try {
            val response = movieApi.getMovieDetails(movieId)
            return Result.success(response.mapToDomain())
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }

    override suspend fun getMovieReviews(movieId: Int, reviewPage: Int): Result<MovieReviews> {
        try {
            val response = movieApi.getMovieReviews(movieId, reviewPage)
            return Result.success(response.mapToDomain())
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }

    override suspend fun getMovieTrailer(movieId: Int): Result<MovieTrailer> {
        try {
            val response = movieApi.getMovieTrailer(movieId)
            return Result.success(response.mapToDomain())
        } catch (error: Exception) {
            return Result.failure(error)
        }
    }
}
