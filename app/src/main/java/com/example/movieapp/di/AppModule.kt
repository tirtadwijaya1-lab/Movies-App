@file:Suppress("unused")
package com.example.movieapp.di

import com.example.movieapp.data.remote.api.DiscoverMovieApiService
import com.example.movieapp.data.remote.api.GenreMovieApiService
import com.example.movieapp.data.remote.api.MovieApiService
import com.example.movieapp.data.repository.DiscoverMovieRepositoryImpl
import com.example.movieapp.data.repository.GenreRepositoryImpl
import com.example.movieapp.data.repository.MovieRepositoryImpl
import com.example.movieapp.domain.repository.DiscoverMovieRepository
import com.example.movieapp.domain.repository.GenreRepository
import com.example.movieapp.domain.repository.MovieRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {
    /** Replace this with YOUR_THEMOVIEDB_API_KEY */
    private val apiKey = "f277e6dc5aacc1769808e0732f2fad27"
    private val baseUrl = "https://api.themoviedb.org/3/"
    private val jsonCustom = Json { ignoreUnknownKeys = true }


    @Provides
    @Singleton
    fun provideOkhttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder().addInterceptor { chain ->
            val original = chain.request()
            val urlWithApiKey = original.url.newBuilder()
                .addQueryParameter("api_key", apiKey)
                .build()
            val request = original.newBuilder()
                .url(urlWithApiKey)
                .build()
            chain.proceed(request)
        }
            .addInterceptor(logging)
            .build()
    }


    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder().baseUrl(baseUrl).client(okHttpClient)
            .addConverterFactory(jsonCustom.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun genreMovieApiService(retrofit: Retrofit): GenreMovieApiService {
        return retrofit.create(GenreMovieApiService::class.java)
    }

    @Provides
    @Singleton
    fun discoverMovieApiService(retrofit: Retrofit): DiscoverMovieApiService {
        return retrofit.create(DiscoverMovieApiService::class.java)
    }

    @Provides
    @Singleton
    fun movieApiService(retrofit: Retrofit): MovieApiService {
        return retrofit.create(MovieApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGenreRepository(
        impl: GenreRepositoryImpl
    ): GenreRepository

    @Binds
    @Singleton
    abstract fun bindDiscoverMovieRepository(
        impl: DiscoverMovieRepositoryImpl
    ): DiscoverMovieRepository

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        impl: MovieRepositoryImpl
    ): MovieRepository
}
