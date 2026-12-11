package com.example.movieapp.domain.model

data class MovieTrailer(
    val trailers: List<Trailer>
)

data class Trailer(
    val id: String,

    /** YouTube ID */
    val key: String,

    val name: String,
    val site: String,
    val type: String
)
