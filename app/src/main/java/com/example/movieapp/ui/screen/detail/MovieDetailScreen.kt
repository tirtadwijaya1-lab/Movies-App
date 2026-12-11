package com.example.movieapp.ui.screen.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.movieapp.domain.model.Review
import com.example.movieapp.ui.components.AppendErrorItem
import com.example.movieapp.ui.components.EmptyStateView
import com.example.movieapp.ui.components.FullScreenError
import com.example.movieapp.ui.components.FullScreenLoading
import com.example.movieapp.ui.components.YoutubeVideoPlayer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    onBackClick: () -> Unit,
    movieDetailViewModel: MovieDetailViewModel = hiltViewModel(),
    movieReviewViewModel: MovieReviewViewModel = hiltViewModel()
) {
    val movieDetailState by movieDetailViewModel.uiState.collectAsState()
    val movieReviewState by movieReviewViewModel.uiState.collectAsState()

    val columnState = rememberLazyListState()
    val loadMore by remember {
        derivedStateOf {
            val layout = columnState.layoutInfo
            val totalItems = layout.totalItemsCount
            val lastVisibleIndex = layout.visibleItemsInfo.lastOrNull()?.index ?: 0

            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
    }

    LaunchedEffect(loadMore) {
        if (loadMore) {
            movieReviewViewModel.loadMovieReviews()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movie Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val movieState = movieDetailState) {
            is MovieDetailUiState.Loading -> FullScreenLoading(Modifier.padding(padding))

            is MovieDetailUiState.Failed -> FullScreenError(
                message = movieState.error,
                onRetry = { movieDetailViewModel.loadMovieDetails() },
                modifier = Modifier.padding(padding)
            )

            is MovieDetailUiState.Success -> {
                val movie = movieState.movieDetail
                val trailerList = movieState.movieTrailer?.trailers?.filter {
                    it.site.equals("YouTube", ignoreCase = true) &&
                            it.type.equals("Trailer", ignoreCase = true)
                }
                val trailer = trailerList?.firstOrNull()
                var isTrailerStarted by remember(movie.id) { mutableStateOf(false) }

                LazyColumn(
                    state = columnState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    /* 1. Trailer or Backdrop Fallback */
                    item {
                        if (trailer != null && trailer.key.isNotEmpty()) {
                            YoutubeVideoPlayer(
                                youtubeVideoId = trailer.key,
                                backdropPath = movie.backdropPath ?: "",
                                isStarted = isTrailerStarted,
                                onStart = { isTrailerStarted = true }
                            )
                        } else {
                            AsyncImage(
                                /* https://image.tmdb.org/t/p/original/c7btGYblBnfAaw713WvFM0Kimc7.jpg */
                                //model = "https://tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}",
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data("https://tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}")
                                    .crossfade(true).build(),
                                contentDescription = movie.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                        }
                    }

                    /* 2. Primary Movie Information */
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "Release: ${movie.releaseDate ?: "N/A"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Rating: ★ ${
                                        String.format(
                                            Locale.getDefault(),
                                            "%.1f",
                                            movie.voteAverage
                                        )
                                    } / 10",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = movie.overview.ifBlank { "No overview available." },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                            Text(
                                text = "User Reviews",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    /* 3. Endless Scrolling Reviews */
                    when (val reviewState = movieReviewState) {
                        is MovieReviewUiState.Loading -> item {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp), Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        is MovieReviewUiState.Failed -> item {
                            AppendErrorItem(
                                message = "Failed to load reviews.",
                                onRetry = { movieReviewViewModel.loadMovieReviews(isRetry = true) }
                            )
                        }

                        is MovieReviewUiState.Success -> {
                            val reviews = reviewState.reviewData.reviews

                            if (reviews.isEmpty()) {
                                item { EmptyStateView("No user reviews yet for this movie.") }
                            } else {
                                items(
                                    count = reviews.size,
                                    key = { index -> reviews[index].id }
                                ) { index ->
                                    ReviewCard(reviews[index])
                                }

                                if (reviewState.isAppending) {
                                    item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
                                }

                                if (reviewState.appendError != null) {
                                    item {
                                        AppendErrorItem(reviewState.appendError) {
                                            movieReviewViewModel.loadMovieReviews(isRetry = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(data: Review) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = data.author,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = data.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis
            )
            if (data.content.length > 200) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(if (expanded) "Show less" else "Read more")
                }
            }
        }
    }
}
