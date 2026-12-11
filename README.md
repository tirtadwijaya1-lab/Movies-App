# 🎬 Movie App (Android)
Native Android app for browsing official TMDB movie genres, discovering movies by genre, viewing
movie details and user reviews, and playing YouTube trailers.

### App Architecture
This project follows **Google's Official App Architecture** combined with **Clean Architecture
principles** and **MVVM (Model-View-ViewModel)** with Unidirectional Data Flow (UDF):
```text
┌───────────────────────────────────────────────────────────────┐
│                         UI Layer                              │
│  MovieScreen (Compose) ◄──── StateFlow ──── WeatherViewModel  │
└───────────────────────────────────────────────────────────────┘
                               │
                               ▼ Calls Interface
┌─────────────────────────────────────────────────────────────┐
│                       Domain Layer                          │
│     MovieRepository (Interface) & Clean Domain Models       │
└─────────────────────────────────────────────────────────────┘
                               ▲
                               │ Implements & Maps DTOs
┌─────────────────────────────────────────────────────────────┐
│                        Data Layer                           │
│   MovieRepositoryImpl ────► WeatherApiService (Retrofit)    │
└─────────────────────────────────────────────────────────────┘
```

### Key Features

* **Official movie genres:** Lists TMDB movie genres from `GET genre/movie/list`.
* **Discover movies by genre**: 2-column grid showing movie poster, title, and rating from
  `GET discover/movie`.
* **Movie details**: Displays title, release date, rating, and overview from `GET movie/{movie_id}`,
  video trailers, and user reviews.
* **YouTube trailers**: Filters `GET movie/{movie_id}/videos` for YouTube trailers and plays them
  via `io.github.ilyapavlovskii:youtubeplayer-compose` (SimpleYouTubePlayerOptionsBuilder &
  YouTubePlayerHostState). Falls back to backdrop/poster imagery when unavailable.
* **Endless scroll**: Implements endless scrolling on Discover movie lists and user review lists
  with scroll-triggered pagination and deduplicated data with distinctBy `{ it.id }`.
* **Positive and Negative state handling:**
  * Explicit `Loading`, `Success`, and `Failed` states per screen.
  * Empty states when a genre has no movies or a movie has no reviews.
  * Append loading indicator and manual retry (`isRetry = true`) when next-page requests fail, without auto-retrying in a loop on `appendError`.
  * `Result` unwrapping with `getOrNull()` for trailer failures so missing trailers do not block movie details.
  * `placeholder`, `error`, and `fallback` drawables when TMDB image paths are `null` or fail to load.

## 📂 Project Structure

```text
com.example.movieapp
├── data
│   ├── mapper
│   │   └── MapperUtil.kt
│   ├── remote
│   │   ├── api
│   │   │   ├── GenreMovieApiService.kt
│   │   │   ├── DiscoverMovieApiService.kt
│   │   │   └── MovieApiService.kt
│   │   └── dto
│   │       ├── GenreListDto.kt
│   │       ├── MovieListDto.kt
│   │       ├── ReviewDto.kt
│   │       └── TrailerDto.kt
│   └── repository
│       ├── GenreRepositoryImpl.kt
│       ├── DiscoverMovieRepositoryImpl.kt
│       └── MovieRepositoryImpl.kt
├── di
│   └── AppModule.kt
├── domain
│   ├── model
│   │   ├── GenreData.kt
│   │   ├── MovieData.kt
│   │   ├── MovieReview.kt
│   │   └── MovieTrailer.kt
│   └── repository
│       ├── DiscoverMovieRepository.kt
│       ├── GenreRepository.kt
│       └── MovieRepository.kt
├── ui
│   ├── components
│   │   ├── SharedComponents.kt
│   │   └── YoutubeVideoPlayer.kt
│   ├── navigation
│   │   ├── AppNavigation.kt
│   │   └── AppRoutes.kt
│   ├── screen
│   │   ├── detail
│   │   │   ├── MovieDetailScreen.kt
│   │   │   ├── MovieDetailUiState.kt
│   │   │   ├── MovieDetailViewModel.kt
│   │   │   ├── MovieReviewUiState.kt
│   │   │   └── MovieReviewViewModel.kt
│   │   ├── discover
│   │   │   ├── DiscoverMoviesScreen.kt
│   │   │   ├── DiscoverMoviesUiState.kt
│   │   │   └── DiscoverMovieViewModel.kt
│   │   └── genre
│   │       ├── PickGenreScreen.kt
│   │       ├── PickGenreUiState.kt
│   │       └── PickGenreViewModel.kt
│   └── theme
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── MainActivity.kt
└── MovieApplication.kt
```

&nbsp;

## 🛠️ Tech Stack

* **Architecture:** MVVM + Clean Architecture + UDF
* **UI**: Jetpack Compose, Material 3, Coil
* **DI**: Dagger/Hilt
* **Networking**: Retrofit, OkHttp, Kotlin Serialization
* **Video**: `io.github.ilyapavlovskii:youtubeplayer-compose`

&nbsp;

## 🌐 API Endpoints

| Endpoint                   | Purpose                                                 |
|:---------------------------|:--------------------------------------------------------|
| `genre/movie/list`         | Fetch official movie genres                             |
| `discover/movie`           | Fetch paginated movies filtered by with_genres and page |
| `movie/{movie_id}`         | Fetch primary movie details                             |
| `movie/{movie_id}/reviews` | Fetch paginated user reviews by page                    |
| `movie/{movie_id}/videos`  | Fetch videos filtered for YouTube trailer               |

&nbsp;

## 🚀 Setup Instructions

1. Obtain an API key from [TheMovieDB](https://www.themoviedb.org).
2. Open `di/AppModule.kt` and replace `"YOUR_THEMOVIEDB_API_KEY"` with your active API key.
3. Sync Gradle and run the app on an Android device or emulator (API 26+).
