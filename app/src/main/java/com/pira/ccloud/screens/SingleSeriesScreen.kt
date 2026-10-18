package com.pira.ccloud.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.pira.ccloud.R
import com.pira.ccloud.VideoPlayerActivity
import com.pira.ccloud.components.CinifioClapperLoader
import com.pira.ccloud.components.DownloadOptionsDialog
import com.pira.ccloud.components.ExpandableText
import com.pira.ccloud.data.model.Episode
import com.pira.ccloud.data.model.FavoriteItem
import com.pira.ccloud.data.model.Season
import com.pira.ccloud.data.model.Series
import com.pira.ccloud.data.model.Source
import com.pira.ccloud.ui.series.SeasonsViewModel
import com.pira.ccloud.ui.theme.AmberContainer
import com.pira.ccloud.ui.theme.AmberPrimary
import com.pira.ccloud.ui.theme.CyanTertiary
import com.pira.ccloud.ui.theme.ObsidianCanvas
import com.pira.ccloud.ui.theme.ObsidianSurfaceContainer
import com.pira.ccloud.ui.theme.ObsidianSurfaceHigh
import com.pira.ccloud.ui.theme.ObsidianSurfaceHighest
import com.pira.ccloud.ui.theme.OnAmber
import com.pira.ccloud.ui.theme.TextMuted
import com.pira.ccloud.ui.theme.TextOnSurface
import com.pira.ccloud.utils.DownloadUtils
import com.pira.ccloud.utils.StorageUtils

@Composable
fun SingleSeriesScreen(
    seriesId: Int,
    navController: NavController
) {
    var series by remember { mutableStateOf<Series?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val seasonsViewModel: SeasonsViewModel = viewModel()
    var selectedEpisode by remember { mutableStateOf<Episode?>(null) }
    var showSourceDialog by remember { mutableStateOf(false) }
    var showDownloadMenu by remember { mutableStateOf(false) }
    var downloadSources by remember { mutableStateOf<List<Source>>(emptyList()) }
    var selectedSeasonIndex by remember { mutableStateOf(0) }

    LaunchedEffect(seriesId) {
        isLoading = true
        series = StorageUtils.loadSeriesFromFile(context, seriesId)
        seasonsViewModel.loadSeasons(seriesId)
        isLoading = false
    }

    // Source selection dialog
    if (showSourceDialog && selectedEpisode != null && series != null && seasonsViewModel.seasons.isNotEmpty()) {
        val selectedSeason = seasonsViewModel.seasons.getOrElse(selectedSeasonIndex) { seasonsViewModel.seasons[0] }
        SeriesSourceOptionsDialog(
            episode = selectedEpisode!!,
            series = series!!,
            season = selectedSeason,
            onDismiss = { showSourceDialog = false },
            onDownload = { source ->
                showSourceDialog = false
                DownloadUtils.openUrl(context, source.url)
            },
            onPlay = { source ->
                showSourceDialog = false
                VideoPlayerActivity.startWithEpisodeInfo(
                    context,
                    source.url,
                    series!!.id,
                    selectedSeason.id,
                    selectedEpisode!!.id
                )
            }
        )
    }

    // Download menu
    if (showDownloadMenu && downloadSources.isNotEmpty()) {
        SeriesDownloadMenu(
            sources = downloadSources,
            onDismiss = { showDownloadMenu = false },
            onDownload = { source ->
                showDownloadMenu = false
                DownloadUtils.openUrl(context, source.url)
            }
        )
    }

    if (isLoading) {
        CinifioClapperLoader(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas)
        )
    } else if (series != null) {
        SeriesDetailsContent(
            series = series!!,
            seasonsViewModel = seasonsViewModel,
            selectedSeasonIndex = selectedSeasonIndex,
            onSeasonSelected = { selectedSeasonIndex = it },
            onBackClick = { navController.popBackStack() },
            onEpisodeClick = { episode ->
                if (episode.sources.isNotEmpty() && series != null && seasonsViewModel.seasons.isNotEmpty()) {
                    val selectedSeason = seasonsViewModel.seasons.getOrElse(selectedSeasonIndex) { seasonsViewModel.seasons[0] }
                    if (episode.sources.size > 1) {
                        selectedEpisode = episode
                        showSourceDialog = true
                    } else {
                        VideoPlayerActivity.startWithEpisodeInfo(
                            context,
                            episode.sources[0].url,
                            series!!.id,
                            selectedSeason.id,
                            episode.id
                        )
                    }
                }
            },
            onDownloadClick = { episode ->
                if (episode.sources.isNotEmpty()) {
                    downloadSources = episode.sources
                    showDownloadMenu = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextOnSurface
                    )
                }
                Text(
                    text = "Series not found",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextOnSurface,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
fun SeriesDetailsContent(
    series: Series,
    seasonsViewModel: SeasonsViewModel,
    selectedSeasonIndex: Int,
    onSeasonSelected: (Int) -> Unit,
    onBackClick: () -> Unit,
    onEpisodeClick: (Episode) -> Unit,
    onDownloadClick: (Episode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEpisodeImageDialog by remember { mutableStateOf(false) }
    var episodeImageUrl by remember { mutableStateOf("") }

    // Favorite state management
    var isFavorite by remember { mutableStateOf(false) }
    val seriesId = series.id

    LaunchedEffect(seriesId) {
        isFavorite = StorageUtils.isFavorite(context, seriesId, "series")
    }

    fun toggleFavorite() {
        if (isFavorite) {
            StorageUtils.removeFavorite(context, seriesId, "series")
            isFavorite = false
            Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
        } else {
            val favoriteItem = FavoriteItem(
                id = series.id,
                type = "series",
                title = series.title,
                description = series.description,
                year = series.year,
                imdb = series.imdb,
                rating = series.rating,
                duration = series.duration,
                image = series.image,
                cover = series.cover,
                genres = series.genres,
                country = series.country
            )
            StorageUtils.saveFavorite(context, favoriteItem)
            isFavorite = true
            Toast.makeText(context, "Saved to favorites! ❤️", Toast.LENGTH_SHORT).show()
        }
    }

    // Episode image zoom dialog
    if (showEpisodeImageDialog && episodeImageUrl.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showEpisodeImageDialog = false },
            confirmButton = {
                TextButton(onClick = { showEpisodeImageDialog = false }) {
                    Text("Close", color = AmberPrimary)
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(LocalContext.current)
                                .data(episodeImageUrl)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = "Episode preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            },
            containerColor = ObsidianSurfaceContainer,
            shape = RoundedCornerShape(24.dp)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        // 1. HERO BACKDROP with Multi-stage Cinema Gradient Scrim
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                // Backdrop cover
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(if (series.cover.isNotEmpty()) series.cover else series.image)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Multi-stage Cinema Scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.7f),
                                    0.35f to Color.Transparent,
                                    0.75f to ObsidianCanvas.copy(alpha = 0.85f),
                                    1.0f to ObsidianCanvas
                                )
                            )
                        )
                )

                // Top Floating Bar (Back Button + High-Visibility Favorite Button)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular Frosted Glass Back Button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0x99181A24))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // PROMINENT FLOATING FAVORITE BUTTON (Top Right)
                    val favScale by animateFloatAsState(
                        targetValue = if (isFavorite) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "favScaleSeries"
                    )

                    Box(
                        modifier = Modifier
                            .scale(favScale)
                            .size(46.dp)
                            .shadow(
                                elevation = if (isFavorite) 14.dp else 6.dp,
                                shape = CircleShape,
                                spotColor = if (isFavorite) AmberContainer else Color.Black
                            )
                            .clip(CircleShape)
                            .background(
                                if (isFavorite) AmberContainer else Color(0x99181A24)
                            )
                            .border(
                                width = 1.5.dp,
                                brush = if (isFavorite) {
                                    Brush.linearGradient(listOf(Color.White, AmberContainer))
                                } else {
                                    Brush.linearGradient(listOf(AmberContainer.copy(alpha = 0.6f), Color.White.copy(alpha = 0.2f)))
                                },
                                shape = CircleShape
                            )
                            .clickable(onClick = { toggleFavorite() }),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFF11131A) else AmberContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Foreground Bento Poster & Series Details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .align(Alignment.BottomStart),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Poster with Glowing Amber/Cyan Neon Border
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(LocalContext.current)
                                .data(series.image)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = series.title,
                        modifier = Modifier
                            .width(115.dp)
                            .height(165.dp)
                            .shadow(16.dp, RoundedCornerShape(18.dp), spotColor = Color.Black)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                1.5.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        AmberContainer.copy(alpha = 0.75f),
                                        CyanTertiary.copy(alpha = 0.45f)
                                    )
                                ),
                                RoundedCornerShape(18.dp)
                            ),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Title & Specs
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = series.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                lineHeight = 26.sp
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val yearStr = if (series.year > 0) series.year.toString() else ""
                        val countryStr = if (series.country.isNotEmpty()) " • ${series.country.first().title}" else ""
                        Text(
                            text = "$yearStr$countryStr",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tech & Rating Badges
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // IMDB Chip
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianSurfaceHighest.copy(alpha = 0.9f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AmberContainer.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = AmberContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format("%.1f", series.imdb),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = AmberPrimary
                                    )
                                }
                            }

                            // TV SERIES Badge
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0x3362F5FF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyanTertiary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LiveTv,
                                        contentDescription = null,
                                        tint = CyanTertiary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "SERIES",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = CyanTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. PRIMARY ACTION HUB (WATCH FIRST EPISODE + PROMINENT FAVORITE BUTTON)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "Watch Now" Main Amber Button (Starts first episode of current season)
                Button(
                    onClick = {
                        val currentSeason = seasonsViewModel.seasons.getOrNull(selectedSeasonIndex)
                            ?: seasonsViewModel.seasons.firstOrNull()
                        val firstEp = currentSeason?.episodes?.firstOrNull()
                        if (firstEp != null) {
                            onEpisodeClick(firstEp)
                        } else {
                            Toast.makeText(context, "No episodes available", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .shadow(12.dp, RoundedCornerShape(25.dp), spotColor = AmberContainer.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberContainer,
                        contentColor = OnAmber
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Watch",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.watch_now),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // "FAVORITE / SAVED" PROMINENT COMPANION PILL BUTTON
                Button(
                    onClick = { toggleFavorite() },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFavorite) ObsidianSurfaceHighest else ObsidianSurfaceContainer,
                        contentColor = if (isFavorite) AmberContainer else Color.White
                    ),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (isFavorite) AmberContainer else Color.White.copy(alpha = 0.2f)
                    )
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isFavorite) AmberContainer else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFavorite) "Saved ✓" else "+ Favorite",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 3. GENRES TAGS
        if (series.genres.isNotEmpty()) {
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(series.genres) { genre ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianSurfaceContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Text(
                                text = genre.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. SYNOPSIS BENTO CARD
        if (series.description.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianSurfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.synopsis),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            ExpandableText(
                                text = series.description,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 5. SEASONS SELECTOR CHIPS
        if (seasonsViewModel.seasons.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = "Seasons",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AmberPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(seasonsViewModel.seasons.size) { index ->
                            val season = seasonsViewModel.seasons[index]
                            val isSelected = selectedSeasonIndex == index

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) AmberContainer else ObsidianSurfaceContainer,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) AmberPrimary else Color.White.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier.clickable { onSeasonSelected(index) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = season.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) OnAmber else Color.White
                                    )
                                    if (season.episodes.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected) OnAmber.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.1f)
                                        ) {
                                            Text(
                                                text = "${season.episodes.size}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isSelected) OnAmber else TextMuted,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. EPISODES OF SELECTED SEASON
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (seasonsViewModel.isLoading) {
                    CinifioClapperLoader(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                } else if (seasonsViewModel.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Error: ${seasonsViewModel.errorMessage}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { seasonsViewModel.loadSeasons(series.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberContainer)
                            ) {
                                Text("Retry", color = OnAmber)
                            }
                        }
                    }
                } else if (seasonsViewModel.seasons.isNotEmpty()) {
                    val selectedSeason = seasonsViewModel.seasons.getOrElse(selectedSeasonIndex) { seasonsViewModel.seasons[0] }

                    Text(
                        text = "${selectedSeason.title} • ${selectedSeason.episodes.size} Episodes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        selectedSeason.episodes.forEach { episode ->
                            val isEpisodeWatched = StorageUtils.isEpisodeWatched(
                                context,
                                series.id,
                                selectedSeason.id,
                                episode.id
                            )
                            ModernEpisodeItem(
                                episode = episode,
                                isWatched = isEpisodeWatched,
                                onPlayClick = { onEpisodeClick(episode) },
                                onDownloadClick = { onDownloadClick(episode) },
                                onImageClick = { imageUrl ->
                                    episodeImageUrl = imageUrl
                                    showEpisodeImageDialog = true
                                }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "No episodes available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun ModernEpisodeItem(
    episode: Episode,
    isWatched: Boolean,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onImageClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isWatched) ObsidianSurfaceContainer.copy(alpha = 0.6f) else ObsidianSurfaceContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isWatched) AmberContainer.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.08f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlayClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail / Clapper Frame with Play Overlay
            Box(
                modifier = Modifier
                    .size(width = 84.dp, height = 62.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurfaceHighest)
                    .clickable {
                        if (episode.image.isNotEmpty()) onImageClick(episode.image) else onPlayClick()
                    }
            ) {
                if (episode.image.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(LocalContext.current)
                                .data(episode.image)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = episode.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = AmberContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Watched badge overlay
                if (isWatched) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .background(AmberContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Watched",
                            tint = OnAmber,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Episode Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (episode.sources.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyanTertiary.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanTertiary.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${episode.sources.size} Qualities",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyanTertiary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (isWatched) {
                        Text(
                            text = "Watched ✓",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AmberContainer
                        )
                    }
                }
            }

            // Quick Play & Download Actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Download
                if (episode.sources.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ObsidianSurfaceHighest)
                            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                            .clickable(onClick = onDownloadClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Play
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AmberContainer)
                        .clickable(onClick = onPlayClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = OnAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesSourceOptionsDialog(
    episode: Episode,
    series: Series,
    season: Season,
    onDismiss: () -> Unit,
    onDownload: (Source) -> Unit,
    onPlay: (Source) -> Unit
) {
    val context = LocalContext.current
    var selectedSource by remember { mutableStateOf<Source?>(null) }
    var showDownloadOptions by remember { mutableStateOf(false) }

    if (showDownloadOptions && selectedSource != null) {
        DownloadOptionsDialog(
            source = selectedSource!!,
            onDismiss = { showDownloadOptions = false },
            onCopyLink = { DownloadUtils.copyToClipboard(context, selectedSource!!.url) },
            onDownloadWithBrowser = { DownloadUtils.openUrl(context, selectedSource!!.url) },
            onDownloadWithADM = { DownloadUtils.openWithADM(context, selectedSource!!.url) },
            onOpenInVLC = { DownloadUtils.openWithVLC(context, selectedSource!!.url) },
            onOpenInMXPlayer = { DownloadUtils.openWithMXPlayer(context, selectedSource!!.url) },
            onOpenInKMPlayer = { DownloadUtils.openWithKMPlayer(context, selectedSource!!.url) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${episode.title} - Select Quality",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = AmberPrimary
            )
        },
        text = {
            Text(
                text = "Choose quality to stream or download for this episode",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                episode.sources.forEach { source ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceHighest,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlay(source) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(AmberContainer.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HighQuality,
                                        contentDescription = null,
                                        tint = AmberContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = source.quality,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = {
                                        selectedSource = source
                                        showDownloadOptions = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download",
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(AmberContainer)
                                        .clickable { onPlay(source) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = OnAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel", color = TextMuted)
                }
            }
        },
        containerColor = ObsidianSurfaceContainer,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun SeriesDownloadMenu(
    sources: List<Source>,
    onDismiss: () -> Unit,
    onDownload: (Source) -> Unit
) {
    val context = LocalContext.current
    var selectedSource by remember { mutableStateOf<Source?>(null) }
    var showDownloadOptions by remember { mutableStateOf(false) }

    LaunchedEffect(sources) {
        if (sources.size == 1) {
            selectedSource = sources[0]
            showDownloadOptions = true
        }
    }

    if (showDownloadOptions && selectedSource != null) {
        DownloadOptionsDialog(
            source = selectedSource!!,
            onDismiss = {
                showDownloadOptions = false
                if (sources.size == 1) onDismiss()
            },
            onCopyLink = { DownloadUtils.copyToClipboard(context, selectedSource!!.url) },
            onDownloadWithBrowser = { DownloadUtils.openUrl(context, selectedSource!!.url) },
            onDownloadWithADM = { DownloadUtils.openWithADM(context, selectedSource!!.url) },
            onOpenInVLC = { DownloadUtils.openWithVLC(context, selectedSource!!.url) },
            onOpenInMXPlayer = { DownloadUtils.openWithMXPlayer(context, selectedSource!!.url) },
            onOpenInKMPlayer = { DownloadUtils.openWithKMPlayer(context, selectedSource!!.url) }
        )
    }

    if (sources.size > 1) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Select Quality to Download",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = AmberPrimary
                )
            },
            text = {
                Text(
                    text = "Choose quality option for download",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sources.forEach { source ->
                        Button(
                            onClick = {
                                selectedSource = source
                                showDownloadOptions = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianSurfaceHighest,
                                contentColor = Color.White
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                modifier = Modifier.size(18.dp),
                                tint = AmberContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(source.quality)
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            },
            containerColor = ObsidianSurfaceContainer,
            shape = RoundedCornerShape(24.dp)
        )
    }
}
