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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HighQuality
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.pira.ccloud.R
import com.pira.ccloud.VideoPlayerActivity
import com.pira.ccloud.components.CinifioClapperLoader
import com.pira.ccloud.components.DownloadOptionsDialog
import com.pira.ccloud.components.ExpandableText
import com.pira.ccloud.data.model.FavoriteItem
import com.pira.ccloud.data.model.Movie
import com.pira.ccloud.data.model.Source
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
fun SingleMovieScreen(
    movieId: Int,
    navController: NavController
) {
    var movie by remember { mutableStateOf<Movie?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(movieId) {
        isLoading = true
        movie = StorageUtils.loadMovieFromFile(context, movieId)
        isLoading = false
    }

    if (isLoading) {
        CinifioClapperLoader(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas)
        )
    } else if (movie != null) {
        MovieDetailsContent(
            movie = movie!!,
            onBackClick = { navController.popBackStack() },
            onPlayClick = { source ->
                VideoPlayerActivity.start(context, source.url)
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        // Not found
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
                    text = "Movie not found",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextOnSurface,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

@Composable
fun MovieDetailsContent(
    movie: Movie,
    onBackClick: () -> Unit,
    onPlayClick: (Source) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSource by remember { mutableStateOf<Source?>(null) }
    var showSourceDialog by remember { mutableStateOf(false) }

    // Favorite state management
    var isFavorite by remember { mutableStateOf(false) }
    val movieId = movie.id

    LaunchedEffect(movieId) {
        isFavorite = StorageUtils.isFavorite(context, movieId, "movie")
    }

    fun toggleFavorite() {
        if (isFavorite) {
            StorageUtils.removeFavorite(context, movieId, "movie")
            isFavorite = false
            Toast.makeText(context, "Removed from favorites", Toast.LENGTH_SHORT).show()
        } else {
            val favoriteItem = FavoriteItem(
                id = movie.id,
                type = "movie",
                title = movie.title,
                description = movie.description,
                year = movie.year,
                imdb = movie.imdb,
                rating = movie.rating,
                duration = movie.duration,
                image = movie.image,
                cover = movie.cover,
                genres = movie.genres,
                country = movie.country,
                sources = movie.sources
            )
            StorageUtils.saveFavorite(context, favoriteItem)
            isFavorite = true
            Toast.makeText(context, "Saved to favorites! ❤️", Toast.LENGTH_SHORT).show()
        }
    }

    // Source selection dialog
    if (showSourceDialog && selectedSource != null) {
        SourceOptionsDialog(
            source = selectedSource!!,
            onDismiss = { showSourceDialog = false },
            onDownload = { source ->
                showSourceDialog = false
                DownloadUtils.openUrl(context, source.url)
            },
            onPlay = { source ->
                showSourceDialog = false
                onPlayClick(source)
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. HERO BACKDROP with Cinema Vignette Scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            // Backdrop Image
            Image(
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(LocalContext.current)
                        .data(if (movie.cover.isNotEmpty()) movie.cover else movie.image)
                        .crossfade(true)
                        .build()
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Multi-stage Cinema Gradient Scrim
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

            // Top Floating Navigation Bar (Back Button + High-Visibility Favorite Button)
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

                // PROMINENT FLOATING FAVORITE BUTTON (In Top Right)
                val favScale by animateFloatAsState(
                    targetValue = if (isFavorite) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "favScale"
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

            // Foreground Poster and Quick Title / Specs (Bottom of Hero)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .align(Alignment.BottomStart),
                verticalAlignment = Alignment.Bottom
            ) {
                // Bento Poster with Glowing Neon Border
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(movie.image)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = movie.title,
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

                // Title & Highlights
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Year and Duration
                    val yearStr = if (movie.year > 0) movie.year.toString() else ""
                    val durationStr = if (!movie.duration.isNullOrEmpty()) " • ${movie.duration}" else ""
                    Text(
                        text = "$yearStr$durationStr",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Rating & Tech Badges Row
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
                                    text = String.format("%.1f", movie.imdb),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AmberPrimary
                                )
                            }
                        }

                        // 4K UHD Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x3362F5FF),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanTertiary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "4K UHD",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = CyanTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. PRIMARY ACTION HUB (WATCH NOW + SUPER CLEAR FAVORITE BUTTON)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "Watch Now" Main Amber Button
            Button(
                onClick = {
                    if (movie.sources.isNotEmpty()) {
                        onPlayClick(movie.sources[0])
                    } else {
                        Toast.makeText(context, "No streaming source available", Toast.LENGTH_SHORT).show()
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

        // 3. GENRES TAGS
        if (movie.genres.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movie.genres) { genre ->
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

        // 4. SYNOPSIS / DESCRIPTION CARD
        if (movie.description.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Synopsis",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AmberPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        ExpandableText(
                            text = movie.description,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 5. STREAMING SOURCES & QUALITIES (کادر و لینک‌های پخش)
        if (movie.sources.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Streaming Sources & Quality",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AmberPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    movie.sources.forEach { source ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedSource = source
                                    showSourceDialog = true
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Quality Badge
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(AmberContainer.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.HighQuality,
                                            contentDescription = null,
                                            tint = AmberContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = source.quality,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Ultra Fast Streaming Server",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }

                                // Quick Play Icon Button
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(AmberContainer)
                                        .clickable { onPlayClick(source) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = OnAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SourceOptionsDialog(
    source: Source,
    onDismiss: () -> Unit,
    onDownload: (Source) -> Unit,
    onPlay: (Source) -> Unit
) {
    val context = LocalContext.current
    var showDownloadOptions by remember { mutableStateOf(false) }

    if (showDownloadOptions) {
        DownloadOptionsDialog(
            source = source,
            onDismiss = { showDownloadOptions = false },
            onCopyLink = { DownloadUtils.copyToClipboard(context, source.url) },
            onDownloadWithBrowser = { DownloadUtils.openUrl(context, source.url) },
            onDownloadWithADM = { DownloadUtils.openWithADM(context, source.url) },
            onOpenInVLC = { DownloadUtils.openWithVLC(context, source.url) },
            onOpenInMXPlayer = { DownloadUtils.openWithMXPlayer(context, source.url) },
            onOpenInKMPlayer = { DownloadUtils.openWithKMPlayer(context, source.url) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${source.quality} Streaming",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = AmberPrimary
            )
        },
        text = {
            Text(
                text = "Choose an action for this video quality",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Play in Cinifio
                Button(
                    onClick = { onPlay(source) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberContainer,
                        contentColor = OnAmber
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Play in Cinifio",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Download Options
                Button(
                    onClick = { showDownloadOptions = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianSurfaceHighest,
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download Options")
                }

                // Cancel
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
