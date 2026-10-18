package com.pira.ccloud.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.pira.ccloud.ui.theme.AmberContainer

private val GlassDockBg = Color(0xC010131C) // 75% translucent obsidian acrylic glass
private val GlassInactiveIcon = Color(0x8AFFFFFF) // 54% white
private val GlassBorderLight = Color(0x45FFFFFF) // 27% specular white border
private val GlassBorderSubtle = Color(0x10FFFFFF) // 6% bottom border

@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        // Floating Liquid Glass Acrylic Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = Color.Black.copy(alpha = 0.85f),
                    ambientColor = AmberContainer.copy(alpha = 0.15f)
                )
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassBorderLight,
                            GlassBorderSubtle
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .background(GlassDockBg)
        ) {
            // Specular Top Glare Line (Liquid Glass effect)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Icon-only Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppScreens.screens.filter { it.showBottomBar }.forEach { screen ->
                    val isSelected = currentRoute == screen.route

                    // Spring Bouncy Scale Animation on Touch / Active State
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.18f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "iconScale"
                    )

                    // Color Transition
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) AmberContainer else GlassInactiveIcon,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                        label = "iconTint"
                    )

                    // Capsule Indicator Width & Glow
                    val capsuleWidth by animateDpAsState(
                        targetValue = if (isSelected) 48.dp else 40.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "capsuleWidth"
                    )

                    val capsuleBg = if (isSelected) {
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        AmberContainer.copy(alpha = 0.6f),
                                        AmberContainer.copy(alpha = 0.15f)
                                    )
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        AmberContainer.copy(alpha = 0.25f),
                                        AmberContainer.copy(alpha = 0.05f),
                                        Color.Transparent
                                    )
                                )
                            )
                    } else {
                        Modifier.clip(RoundedCornerShape(20.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(capsuleWidth)
                            .height(44.dp)
                            .then(capsuleBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Animated Icon
                            Icon(
                                imageVector = screen.icon ?: Icons.Default.Movie,
                                contentDescription = stringResource(screen.resourceId),
                                tint = iconTint,
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(iconScale)
                            )

                            // Animated Luminous Indicator Dot
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .size(width = 12.dp, height = 3.dp)
                                        .clip(CircleShape)
                                        .background(AmberContainer)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
