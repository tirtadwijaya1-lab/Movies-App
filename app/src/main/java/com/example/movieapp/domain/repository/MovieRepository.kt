package com.example.movieapp.domain.repository

import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieReviews
import com.example.movieapp.domain.model.MovieTrailer

interface MovieRepository {
    suspend fun getMovieDetails(movieId: Int): Result<Movie>
    suspend fun getMovieReviews(movieId: Int, reviewPage: Int): Result<MovieReviews>
    suspend fun getMovieTrailer(movieId: Int): Result<MovieTrailer>
}
