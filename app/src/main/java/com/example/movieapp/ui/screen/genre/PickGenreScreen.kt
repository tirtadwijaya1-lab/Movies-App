@file:Suppress("unused")

package com.example.movieapp.ui.screen.genre

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.movieapp.domain.model.Genre
import com.example.movieapp.domain.model.GenreData
import com.example.movieapp.ui.components.EmptyStateView
import com.example.movieapp.ui.components.FullScreenError
import com.example.movieapp.ui.components.FullScreenLoading
import com.example.movieapp.ui.theme.MovieAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickGenreScreen(
    onGenreClick: (genreId: Int, genreName: String) -> Unit,
    viewModel: PickGenreViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Movie Genres") }) }
    ) { padding ->
        when (val state = uiState) {
            is PickGenreUiState.Loading -> FullScreenLoading(Modifier.padding(padding))
            is PickGenreUiState.Failed -> FullScreenError(
                message = state.error,
                onRetry = { viewModel.loadMovieGenreList() },
                modifier = Modifier.padding(padding)
            )

            is PickGenreUiState.Success -> {
                if (state.genreData.genreLists.isEmpty()) {
                    EmptyStateView("No Movie Genres found.", Modifier.padding(padding))
                } else {
                    PickGenreContent(
                        onGenreClick = onGenreClick,
                        data = state.genreData,
                        contentPaddingValues = padding
                    )
                }
            }
        }
    }
}

@Composable
fun PickGenreContent(
    onGenreClick: (genreId: Int, genreName: String) -> Unit,
    data: GenreData,
    contentPaddingValues: PaddingValues
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(contentPaddingValues)
    ) {
        item {
            Text(
                "Pick Your Favorite Genre",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            HorizontalDivider()
        }

        items(data.genreLists, key = { it.id }) { genre ->
            Card(
                modifier = Modifier
                    .width(250.dp)
                    .height(50.dp)
                    .clickable { onGenreClick(genre.id, genre.name) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = genre.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PickGenreScreenPreview() {
    MovieAppTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Movie Genres") }) }
        ) { padding ->
            PickGenreContent(
                onGenreClick = { id, name -> },
                data = GenreData(
                    genreLists = listOf(
                        Genre(1, "Action"),
                        Genre(2, "Horror"),
                        Genre(3, "Drama")
                    )
                ),
                contentPaddingValues = padding
            )
        }
    }
}
