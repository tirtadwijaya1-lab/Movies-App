package com.example.movieapp.data.mapper

import com.example.movieapp.data.remote.dto.GenreListResponseDto
import com.example.movieapp.data.remote.dto.MovieDto
import com.example.movieapp.data.remote.dto.MovieListResponseDto
import com.example.movieapp.data.remote.dto.ReviewResponseDto
import com.example.movieapp.data.remote.dto.TrailerResponseDto
import com.example.movieapp.domain.model.Genre
import com.example.movieapp.domain.model.GenreData
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.domain.model.MovieData
import com.example.movieapp.domain.model.MovieReviews
import com.example.movieapp.domain.model.MovieTrailer
import com.example.movieapp.domain.model.Review
import com.example.movieapp.domain.model.Trailer

fun GenreListResponseDto.mapToDomain(): GenreData {
    val genreLists = genres.map { genre ->
        Genre(
            id = genre.id,
            name = genre.genreName
        )
    }

    return GenreData(genreLists = genreLists)
}

fun MovieListResponseDto.mapToDomain(): MovieData {
    return MovieData(
        pages = page,
        totalPages = totalPages,
        movies = results.map { it.mapToDomain() }
    )
}

fun MovieDto.mapToDomain(): Movie {
    return Movie(
        id = id,
        title = title,
        overview = overview,
        adult = adult,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage
    )
}

fun ReviewResponseDto.mapToDomain(): MovieReviews {
    val reviews = results.map { review ->
        Review(
            id = review.id,
            author = review.author,
            content = review.content,
            createdAt = review.createdAt
        )
    }

    return MovieReviews(
        page = page,
        totalPages = totalPages,
        reviews = reviews
    )
}

fun TrailerResponseDto.mapToDomain(): MovieTrailer {
    val trailers = results.map { trailer ->
        Trailer(
            id = trailer.id,
            key = trailer.key,
            name = trailer.name,
            site = trailer.site,
            type = trailer.type
        )
    }

    return MovieTrailer(trailers = trailers)
}
