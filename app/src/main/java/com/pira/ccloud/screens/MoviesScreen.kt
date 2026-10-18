package com.pira.ccloud.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pira.ccloud.components.CatalogSectionHeader
import com.pira.ccloud.components.ObsidianCaughtUpFooter
import com.pira.ccloud.components.ObsidianExploreHeader
import com.pira.ccloud.components.ObsidianMovieBentoCard
import com.pira.ccloud.components.ObsidianSecondaryFilterBar
import com.pira.ccloud.components.ObsidianTopHeader
import com.pira.ccloud.components.SpotlightPremiereCard
import com.pira.ccloud.data.model.FilterType
import com.pira.ccloud.data.model.Movie
import com.pira.ccloud.ui.movies.MoviesViewModel
import com.pira.ccloud.ui.theme.AmberContainer
import com.pira.ccloud.ui.theme.AmberPrimary
import com.pira.ccloud.ui.theme.ObsidianCanvas
import com.pira.ccloud.ui.theme.OnAmber
import com.pira.ccloud.ui.theme.TextMuted
import com.pira.ccloud.ui.theme.TextOnSurface
import com.pira.ccloud.utils.DeviceUtils
import com.pira.ccloud.utils.StorageUtils

import com.pira.ccloud.R
import com.pira.ccloud.components.CinifioClapperLoader
import androidx.compose.ui.res.stringResource

@Composable
fun MoviesScreen(
    viewModel: MoviesViewModel = viewModel(),
    navController: NavController? = null
) {
    val movies = viewModel.movies
    val isLoading = viewModel.isLoading
    val isLoadingMore = viewModel.isLoadingMore
    val errorMessage = viewModel.errorMessage
    val genres = viewModel.genres
    val selectedGenreId = viewModel.selectedGenreId
    val selectedFilterType = viewModel.selectedFilterType

    var selectedSubTab by remember { mutableStateOf("All") }
    var showSecondaryFilters by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (movies.isEmpty()) {
            viewModel.loadMovies()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        // 1. Top Glassmorphic App Bar
        ObsidianTopHeader(
            title = stringResource(R.string.app_name),
            deviceCount = stringResource(R.string.connected_device),
            onDeviceClick = {},
            onProfileClick = {
                navController?.navigate("settings")
            }
        )

        // 2. Explore Header with counter and sub-tabs
        ObsidianExploreHeader(
            title = stringResource(R.string.explore_movies),
            itemCount = movies.size,
            selectedTab = selectedSubTab,
            onTabSelected = { tab ->
                selectedSubTab = tab
                when (tab) {
                    "All" -> viewModel.selectFilterType(FilterType.DEFAULT)
                    "Trending Now" -> viewModel.selectFilterType(FilterType.DEFAULT)
                    "Top Rated" -> viewModel.selectFilterType(FilterType.BY_IMDB)
                    "Coming Soon" -> viewModel.selectFilterType(FilterType.BY_YEAR)
                }
            },
            onFilterToggleClick = {
                showSecondaryFilters = !showSecondaryFilters
            }
        )

        // 3. Secondary Quick Filter Bar
        AnimatedVisibility(
            visible = showSecondaryFilters,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ObsidianSecondaryFilterBar(
                genres = genres,
                selectedGenreId = selectedGenreId,
                selectedFilterType = selectedFilterType,
                onGenreSelected = { genreId -> viewModel.selectGenre(genreId) },
                onFilterTypeSelected = { filterType -> viewModel.selectFilterType(filterType) }
            )
        }

        // 4. Content Area: Loading, Error, or Movie Grid
        when {
            isLoading && movies.isEmpty() -> {
                ObsidianLoadingScreen()
            }
            errorMessage != null && movies.isEmpty() -> {
                ObsidianErrorScreen(
                    errorMessage = errorMessage,
                    onRetry = { viewModel.retry() }
                )
            }
            else -> {
                ObsidianMovieGrid(
                    movies = movies,
                    isLoadingMore = isLoadingMore,
                    errorMessage = errorMessage,
                    onRetry = { viewModel.retry() },
                    onLoadMore = { viewModel.loadMoreMovies() },
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun ObsidianMovieGrid(
    movies: List<Movie>,
    isLoadingMore: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    navController: NavController? = null
) {
    val context = LocalContext.current
    val columns = DeviceUtils.getGridColumns(LocalContext.current.resources)

    // First movie is featured in the Spotlight Premiere banner
    val spotlightMovie = movies.firstOrNull()
    val catalogMovies = if (movies.size > 1) movies.subList(1, movies.size) else movies

    val badges = listOf("4K UHD", "Dolby Vision", "HDR10+", "Exclusive", "Top Pick", "Trending #2")

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Spotlight Premiere Hero Card (spanning all columns)
        if (spotlightMovie != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SpotlightPremiereCard(
                    movie = spotlightMovie,
                    onWatchClick = {
                        StorageUtils.saveMovieToFile(context, spotlightMovie)
                        navController?.navigate("single_movie/${spotlightMovie.id}")
                    },
                    onDetailsClick = {
                        StorageUtils.saveMovieToFile(context, spotlightMovie)
                        navController?.navigate("single_movie/${spotlightMovie.id}")
                    }
                )
            }

            // Featured Catalog Section Header (spanning all columns)
            item(span = { GridItemSpan(maxLineSpan) }) {
                CatalogSectionHeader(
                    title = "Featured Catalog",
                    subtitle = "2025/2026 Releases"
                )
            }
        }

        // Bento Poster Cards Grid
        itemsIndexed(catalogMovies) { index, movie ->
            val badge = badges[index % badges.size]
            ObsidianMovieBentoCard(
                movie = movie,
                badgeType = badge,
                onClick = {
                    StorageUtils.saveMovieToFile(context, movie)
                    navController?.navigate("single_movie/${movie.id}")
                }
            )

            // Trigger load more near the end
            if (index >= catalogMovies.size - 3) {
                LaunchedEffect(Unit) {
                    onLoadMore()
                }
            }
        }

        // Loading more indicator
        if (isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ModernCircularProgressIndicator()
                }
            }
        }

        // Error item
        if (errorMessage != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberContainer)
                    ) {
                        Text("Retry", color = OnAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Caught up footer (spanning all columns)
        item(span = { GridItemSpan(maxLineSpan) }) {
            ObsidianCaughtUpFooter()
        }
    }
}

@Composable
fun ObsidianLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
        contentAlignment = Alignment.Center
    ) {
        CinifioClapperLoader(
            statusText = stringResource(R.string.loading_cinifio)
        )
    }
}

@Composable
fun ObsidianErrorScreen(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Unable to connect to stream catalog",
            color = TextOnSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = errorMessage,
            color = TextMuted,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberContainer,
                contentColor = OnAmber
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retry")
            Spacer(modifier = Modifier.size(8.dp))
            Text("Try Again", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ModernCircularProgressIndicator() {
    val transition = rememberInfiniteTransition(label = "progress")
    val progress by transition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        ),
        label = "progress_anim"
    )

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing)
        ),
        label = "rotation_anim"
    )

    CircularProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .size(46.dp)
            .rotate(rotation),
        strokeWidth = 3.5.dp,
        trackColor = ObsidianCanvas,
        color = AmberContainer
    )
}