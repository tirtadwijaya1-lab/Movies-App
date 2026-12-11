package com.example.movieapp.ui.screen.discover

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieapp.domain.model.Movie
import com.example.movieapp.ui.components.AppendErrorItem
import com.example.movieapp.ui.components.EmptyStateView
import com.example.movieapp.ui.components.FullScreenError
import com.example.movieapp.ui.components.FullScreenLoading
import com.example.movieapp.ui.theme.MovieAppTheme
import com.example.movieapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverMoviesScreen(
    genreName: String,
    onMovieClick: (movieId: Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: DiscoverMovieViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listGridState = rememberLazyGridState()
    val loadMore by remember {
        derivedStateOf {
            val layoutInfo = listGridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            /* Checks if user already reach end of scroll */
            totalItems > 0 && lastVisibleItemIndex >= totalItems - 4
        }
    }

    LaunchedEffect(loadMore) {
        if (loadMore) {
            viewModel.loadDiscoverMovieList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$genreName Movies") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is DiscoverMoviesUiState.Loading -> FullScreenLoading(Modifier.padding(padding))

            is DiscoverMoviesUiState.Failed -> FullScreenError(
                message = state.error,
                onRetry = { viewModel.loadDiscoverMovieList(isRetry = true) },
                modifier = Modifier.padding(padding)
            )

            is DiscoverMoviesUiState.Success -> {
                val movies = state.movieData.movies
                if (movies.isEmpty()) {
                    EmptyStateView(
                        "No movies available in this genre.",
                        Modifier.padding(padding)
                    )
                } else {
                    LazyVerticalGrid(
                        state = listGridState,
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(padding)
                    ) {
                        items(
                            count = movies.size,
                            key = { index -> movies[index].id }
                        ) { index ->
                            movies[index].let { movie ->
                                MovieGridItem(data = movie, onClick = { onMovieClick(movie.id) })
                            }
                        }

                        if (state.isAppending) {
                            item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
                        }

                        if (state.appendError != null) {
                            item {
                                AppendErrorItem(state.appendError) {
                                    viewModel.loadDiscoverMovieList(isRetry = true)
                                }
                            }
                        }
                    }

                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
private fun MovieGridItem(data: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                /* https://image.tmdb.org/t/p/original/c7btGYblBnfAaw713WvFM0Kimc7.jpg */
                //model = "https://tmdb.org/t/p/original/${data.posterPath}",
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://tmdb.org/t/p/w500${data.posterPath}")
                    .crossfade(true).build(),
                placeholder = painterResource(R.drawable.ic_launcher_foreground),
                error = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = data.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "★ ${String.format("%.1f", data.voteAverage)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Preview
@Composable
fun MovieGridItemPreview() {
    MovieAppTheme {
        MovieGridItem(
            data = Movie(
                id = 1003596,
                title = "Avengers: Doomsday",
                overview = "Beloved heroes from three distinct universes are set on a deadly collision course and face an existential threat unlike anything they've ever encountered.",
                adult = false,
                posterPath = "/jzPwsojjFStf5lR5Nm07w2hH56G.jpg",
                backdropPath = "/rObL4of4eFA8yWaN9pRFo9aOVNi.jpg",
                releaseDate = "2026-12-16",
                voteAverage = 0.0
            )
        ) { }
    }
}
