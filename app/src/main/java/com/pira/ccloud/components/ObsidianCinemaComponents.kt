package com.pira.ccloud.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.pira.ccloud.R
import com.pira.ccloud.data.model.FavoriteItem
import com.pira.ccloud.data.model.FilterType
import com.pira.ccloud.data.model.Genre
import com.pira.ccloud.data.model.Movie
import com.pira.ccloud.ui.theme.AmberContainer
import com.pira.ccloud.ui.theme.AmberPrimary
import com.pira.ccloud.ui.theme.CyanContainer
import com.pira.ccloud.ui.theme.CyanTertiary
import com.pira.ccloud.ui.theme.ObsidianCanvas
import com.pira.ccloud.ui.theme.ObsidianSurfaceContainer
import com.pira.ccloud.ui.theme.ObsidianSurfaceHigh
import com.pira.ccloud.ui.theme.ObsidianSurfaceHighest
import com.pira.ccloud.ui.theme.ObsidianSurfaceLow
import com.pira.ccloud.ui.theme.ObsidianSurfaceLowest
import com.pira.ccloud.ui.theme.OnAmber
import com.pira.ccloud.ui.theme.TextMuted
import com.pira.ccloud.ui.theme.TextOnSurface
import com.pira.ccloud.ui.theme.VioletContainer
import com.pira.ccloud.ui.theme.VioletSecondary
import com.pira.ccloud.utils.StorageUtils

/**
 * Top App Header matching Stitch "Nifa Movie" / "CCloud" glassmorphic bar
 */
@Composable
fun ObsidianTopHeader(
    title: String = "Cinifio",
    deviceCount: String = "1 Device",
    onDeviceClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(ObsidianCanvas.copy(alpha = 0.85f))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App brand logo & title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Neon play badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AmberContainer, Color(0xFFFF9500))
                        )
                    )
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(10.dp), spotColor = AmberContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Logo",
                    tint = OnAmber,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = title,
                color = TextOnSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
        }

        // Right side indicators (Connected device + Profile/Action)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cast / Connected pill with pulsating dot
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseAlpha"
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianSurfaceHigh.copy(alpha = 0.8f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onDeviceClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CyanTertiary.copy(alpha = pulseAlpha))
                )
                Icon(
                    imageVector = Icons.Default.CastConnected,
                    contentDescription = "Cast",
                    tint = CyanTertiary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = deviceCount,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Profile avatar / settings trigger
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, AmberContainer.copy(alpha = 0.5f), CircleShape)
                    .background(ObsidianSurfaceHigh)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Settings",
                    tint = AmberPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Explore Header: Title with counter badge, Filter button, and Sub-tabs
 */
@Composable
fun ObsidianExploreHeader(
    title: String = "Explore Movies",
    itemCount: Int,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onFilterToggleClick: () -> Unit
) {
    val tabs = listOf("All", "Trending Now", "Top Rated", "Coming Soon")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp)
    ) {
        // Title row with counter + Filter drawer button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    color = TextOnSurface,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                // Counter badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AmberContainer.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (itemCount > 0) String.format("%,d", itemCount) else "1,248",
                        color = AmberPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Filters button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianSurfaceContainer)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onFilterToggleClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Filters",
                    tint = AmberContainer,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Filters",
                    color = TextOnSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(AmberContainer)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal pill sub-tabs (All, Trending Now, Top Rated, Coming Soon)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab
                val bgModifier = if (isSelected) {
                    Modifier
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(20.dp),
                            spotColor = AmberContainer.copy(alpha = 0.4f)
                        )
                        .background(AmberContainer)
                } else {
                    Modifier
                        .background(ObsidianSurfaceLow)
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .then(bgModifier)
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) OnAmber else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Secondary Quick Filter row (Sort dropdown, Genre dropdown, Year pill, 4K HDR chip)
 */
@Composable
fun ObsidianSecondaryFilterBar(
    genres: List<Genre>,
    selectedGenreId: Int,
    selectedFilterType: FilterType,
    onGenreSelected: (Int) -> Unit,
    onFilterTypeSelected: (FilterType) -> Unit,
    is4kSelected: Boolean = false,
    on4kToggle: () -> Unit = {}
) {
    var sortExpanded by remember { mutableStateOf(false) }
    var genreExpanded by remember { mutableStateOf(false) }

    val selectedGenreTitle = genres.find { it.id == selectedGenreId }?.title ?: "Genres: All"

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Sort / Filter Type dropdown
        item {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurfaceHigh)
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                        .clickable { sortExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "★",
                        color = AmberContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (selectedFilterType) {
                            FilterType.DEFAULT -> "Default"
                            FilterType.BY_YEAR -> "Year"
                            FilterType.BY_IMDB -> "Top Rated"
                        },
                        color = TextOnSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Sort dropdown",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                    modifier = Modifier.background(ObsidianSurfaceContainer)
                ) {
                    DropdownMenuItem(
                        text = { Text("Default", color = TextOnSurface) },
                        onClick = {
                            onFilterTypeSelected(FilterType.DEFAULT)
                            sortExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Top Rated (IMDb)", color = TextOnSurface) },
                        onClick = {
                            onFilterTypeSelected(FilterType.BY_IMDB)
                            sortExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Newest (Year)", color = TextOnSurface) },
                        onClick = {
                            onFilterTypeSelected(FilterType.BY_YEAR)
                            sortExpanded = false
                        }
                    )
                }
            }
        }

        // 2. Genres dropdown
        item {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurfaceContainer)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .clickable { genreExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (selectedGenreId == 0) "Genres: All" else selectedGenreTitle,
                        color = if (selectedGenreId == 0) TextMuted else AmberPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Genres dropdown",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = genreExpanded,
                    onDismissRequest = { genreExpanded = false },
                    modifier = Modifier
                        .background(ObsidianSurfaceContainer)
                        .height(300.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("All Genres", color = TextOnSurface) },
                        onClick = {
                            onGenreSelected(0)
                            genreExpanded = false
                        }
                    )
                    genres.forEach { genre ->
                        DropdownMenuItem(
                            text = { Text(genre.title, color = TextOnSurface) },
                            onClick = {
                                onGenreSelected(genre.id)
                                genreExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // 3. Year pill
        item {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianSurfaceContainer)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Year: 2024–2026",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 4. 4K HDR chip
        item {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CyanTertiary.copy(alpha = 0.15f))
                    .border(1.dp, CyanTertiary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .clickable { on4kToggle() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "4K HDR",
                    color = CyanTertiary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Spotlight Premiere (Hero Banner Card)
 */
@Composable
fun SpotlightPremiereCard(
    movie: Movie,
    onWatchClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    val context = LocalContext.current
    var isFavorite by remember(movie.id) {
        mutableStateOf(StorageUtils.isFavorite(context, movie.id, "movie"))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianSurfaceLow)
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.06f),
                        Color.Transparent
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onDetailsClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Hero Image Area (16:10 aspect ratio)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(ObsidianSurfaceHighest)
            ) {
                val imageUrl = if (movie.cover.isNotEmpty()) movie.cover else movie.image
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(imageUrl)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Atmospheric dark gradient overlay from bottom to top
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ObsidianCanvas.copy(alpha = 0.35f),
                                    ObsidianCanvas.copy(alpha = 0.95f)
                                )
                            )
                        )
                )

                // Top-left floating chips: Rating + 4K Ultra HD badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rating glass chip
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianSurfaceLowest.copy(alpha = 0.85f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = AmberContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = String.format("%.1f", movie.imdb),
                            color = AmberPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // 4K Ultra HD badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ObsidianSurfaceLowest.copy(alpha = 0.75f))
                            .border(1.dp, CyanTertiary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "4K ULTRA HD",
                            color = CyanTertiary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Top-right floating bookmark button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurfaceLowest.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                        .clickable {
                            if (isFavorite) {
                                StorageUtils.removeFavorite(context, movie.id, "movie")
                                isFavorite = false
                            } else {
                                StorageUtils.saveFavorite(
                                    context,
                                    FavoriteItem(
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
                                )
                                isFavorite = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) AmberContainer else TextOnSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Info & Action Buttons (nested directly under backdrop)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Spotlight Premiere label & meta
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SPOTLIGHT PREMIERE",
                        color = AmberContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(TextMuted)
                    )
                    Text(
                        text = "${movie.year} • ${movie.duration ?: "2h 14m"}",
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Title
                Text(
                    text = movie.title,
                    color = TextOnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Genres
                if (movie.genres.isNotEmpty()) {
                    Text(
                        text = movie.genres.joinToString(" • ") { it.title },
                        color = TextMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Watch Now & Trailer Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "▶ Watch Now" Button
                    Button(
                        onClick = onWatchClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(22.dp),
                                spotColor = AmberContainer.copy(alpha = 0.5f)
                            ),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberContainer,
                            contentColor = OnAmber
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Watch Now",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Watch Now",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Movie details circular button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ObsidianSurfaceHigh)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                            .clickable(onClick = onDetailsClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = "Details",
                            tint = TextOnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Featured Catalog Section Header ("Featured Catalog 2025/2026 Releases")
 */
@Composable
fun CatalogSectionHeader(
    title: String = "Featured Catalog",
    subtitle: String = "2025/2026 Releases"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = TextOnSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Icon(
            imageVector = Icons.Default.GridView,
            contentDescription = "Grid View",
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Bento Poster Card (Aspect Ratio 2:3) matching Stitch design
 */
@Composable
fun ObsidianMovieBentoCard(
    movie: Movie,
    badgeType: String = "4K UHD",
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var isFavorite by remember(movie.id) {
        mutableStateOf(StorageUtils.isFavorite(context, movie.id, "movie"))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Outer glowing card container with subtle gradient border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color.Black.copy(alpha = 0.7f)
                )
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .background(ObsidianSurfaceLow)
        ) {
            // Poster Image (2:3 Aspect ratio)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(15.dp))
                    .background(ObsidianSurfaceHighest)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(movie.image)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Top & Bottom subtle dark gradients for badge legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    ObsidianSurfaceLowest.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Top-Left Rating Glass Chip
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurfaceLowest.copy(alpha = 0.82f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star",
                        tint = AmberContainer,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = String.format("%.1f", movie.imdb),
                        color = AmberPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Top-Right Bookmark Button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurfaceLowest.copy(alpha = 0.82f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                        .clickable {
                            if (isFavorite) {
                                StorageUtils.removeFavorite(context, movie.id, "movie")
                                isFavorite = false
                            } else {
                                StorageUtils.saveFavorite(
                                    context,
                                    FavoriteItem(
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
                                )
                                isFavorite = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isFavorite) AmberContainer else TextOnSurface,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Bottom Floating Badges (Left spec pill, Right year pill)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tech Badge (4K UHD / Dolby Vision / HDR10+ / Exclusive / Top Pick)
                    val (badgeBg, badgeBorder, badgeTextColor) = when (badgeType) {
                        "Dolby Vision" -> Triple(VioletContainer.copy(alpha = 0.8f), VioletSecondary.copy(alpha = 0.4f), VioletSecondary)
                        "Trending #2", "Top Pick" -> Triple(AmberContainer.copy(alpha = 0.85f), AmberPrimary.copy(alpha = 0.4f), OnAmber)
                        "Exclusive" -> Triple(Color(0xFF6807BA).copy(alpha = 0.8f), VioletSecondary.copy(alpha = 0.4f), VioletSecondary)
                        else -> Triple(ObsidianSurfaceHighest.copy(alpha = 0.85f), CyanTertiary.copy(alpha = 0.35f), CyanTertiary)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeBg)
                            .border(1.dp, badgeBorder, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeType,
                            color = badgeTextColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                    }

                    // Year badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AmberContainer.copy(alpha = 0.25f))
                            .border(1.dp, AmberContainer.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = movie.year.toString(),
                            color = AmberPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Details below poster: Title, Genres & Duration
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = movie.title,
            color = TextOnSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val genreText = if (movie.genres.isNotEmpty()) {
                movie.genres.take(2).joinToString(", ") { it.title }
            } else "Movie"

            Text(
                text = genreText,
                color = AmberPrimary.copy(alpha = 0.9f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Text(
                text = movie.duration ?: "4K",
                color = TextMuted.copy(alpha = 0.7f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

/**
 * End of list caught-up indicator
 */
@Composable
fun ObsidianCaughtUpFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ObsidianSurfaceContainer)
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MovieFilter,
                contentDescription = "Caught up",
                tint = AmberContainer,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.caught_up_title),
            color = TextOnSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.caught_up_desc),
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/**
 * Animated Cinema Clapperboard (کلاکت سینما) Loading Component
 * Features realistic clapping motion, diagonal stripes, amber neon glow,
 * and cinematic credits.
 */
@Composable
fun CinifioClapperLoader(
    modifier: Modifier = Modifier,
    statusText: String = "Loading Cinifio..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "clapper")

    // Clapper arm rotation (flapping snap)
    val clapperRotation by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "clapperRotation"
    )

    // Glow pulse animation
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Clapperboard graphic
        Box(
            modifier = Modifier
                .size(width = 110.dp, height = 95.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // 1. Moving Clapper Arm (Top Stick) with diagonal striped design
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .align(Alignment.TopCenter)
                    .rotate(clapperRotation)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ObsidianSurfaceLowest,
                                AmberContainer,
                                ObsidianSurfaceLowest,
                                AmberContainer,
                                ObsidianSurfaceLowest,
                                AmberContainer,
                                ObsidianSurfaceLowest
                            )
                        )
                    )
                    .border(1.dp, AmberContainer.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
            )

            // 2. Base Board (Main clapper slate)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(8.dp),
                        spotColor = AmberContainer.copy(alpha = glowPulse * 0.5f)
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurfaceContainer)
                    .border(1.5.dp, AmberContainer.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top header line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CINIFIO",
                            color = AmberContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "TAKE 1",
                            color = CyanTertiary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Divider line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.15f))
                    )

                    // Credit & Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "DIR: N. FADAEI",
                            color = TextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "4K HDR",
                            color = AmberPrimary,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Status text with glowing style
        Text(
            text = statusText,
            color = AmberPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Made With ❤️by Nima Fadaei",
            color = TextMuted.copy(alpha = 0.9f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

