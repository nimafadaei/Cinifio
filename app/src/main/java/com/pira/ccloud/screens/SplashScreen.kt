package com.pira.ccloud.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pira.ccloud.BuildConfig
import com.pira.ccloud.R
import com.pira.ccloud.utils.StorageUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val AmberAccent = Color(0xFFFFB800)
private val AmberLight = Color(0xFFFFDCA1)
private val ObsidianBg = Color(0xFF11131A)
private val GlassSurface = Color(0xFF181A24)
private val CyanGlow = Color(0xFF62F5FF)

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
    backgroundColor: Color
) {
    val context = LocalContext.current
    var showWelcomeSlider by remember { mutableStateOf(!StorageUtils.isWelcomeCompleted(context)) }
    var currentSlide by remember { mutableStateOf(0) }

    if (showWelcomeSlider) {
        WelcomeSliderScreen(
            currentSlide = currentSlide,
            onSlideChange = { currentSlide = it },
            onFinished = {
                StorageUtils.saveWelcomeCompleted(context)
                showWelcomeSlider = false
            },
            backgroundColor = backgroundColor
        )
    } else {
        CinifioAnimatedSplash(
            onTimeout = onTimeout
        )
    }
}

/**
 * Modern High-Impact Cinema Splash Screen with animated clapperboard,
 * glowing obsidian ambient lighting, and "Made with love by Nima Fadaei" badge.
 */
@Composable
fun CinifioAnimatedSplash(
    onTimeout: () -> Unit
) {
    val scaleAnim = remember { Animatable(0.7f) }
    val alphaAnim = remember { Animatable(0f) }
    val clapperRotation = remember { Animatable(-35f) }
    val textOffsetAnim = remember { Animatable(40f) }

    // Heart pulse animation for "Made with love"
    val infiniteTransition = rememberInfiniteTransition(label = "SplashLoop")
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HeartPulse"
    )

    // Ambient glow pulse
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowPulse"
    )

    LaunchedEffect(Unit) {
        // Entrance animation sequence
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(700, easing = FastOutSlowInEasing)
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            textOffsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        
        // Clapper snap sound timing / visual snap
        delay(400)
        clapperRotation.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioHighBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        
        // Slight snap back
        delay(600)
        clapperRotation.animateTo(
            targetValue = -12f,
            animationSpec = tween(250)
        )
        clapperRotation.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )

        // Hold splash screen to impress user with animations, then proceed
        delay(1400)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center
    ) {
        // Ambient Neon Backdrop Glow
        Box(
            modifier = Modifier
                .size(320.dp)
                .graphicsLayer {
                    alpha = glowAlpha
                    scaleX = 1.1f
                    scaleY = 1.1f
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AmberAccent.copy(alpha = 0.35f),
                            CyanGlow.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Main Center Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Cinema Clapperboard (کلاکت) Animated Emblem
            CinifioClapperSlate(
                clapperAngle = clapperRotation.value,
                modifier = Modifier.size(width = 170.dp, height = 135.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Main Brand Title: Cinifio
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                ),
                color = AmberLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    translationY = textOffsetAnim.value
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Cinema Tagline
            Text(
                text = stringResource(R.string.tagline_cinema),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Version Chip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GlassSurface.copy(alpha = 0.8f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Bottom Signature Card: "Made with love by Nima Fadaei"
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp, start = 20.dp, end = 20.dp)
                .graphicsLayer {
                    alpha = alphaAnim.value
                }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GlassSurface.copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            AmberAccent.copy(alpha = 0.5f),
                            Color(0xFFDBB8FF).copy(alpha = 0.3f),
                            AmberAccent.copy(alpha = 0.5f)
                        )
                    )
                ),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.made_with_love),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Animated Slate / Clapperboard (کلاکت) Vector Drawing
 */
@Composable
private fun CinifioClapperSlate(
    clapperAngle: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Slate Body & Flapping Top Stick
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val stickHeight = height * 0.22f
            val bodyHeight = height * 0.74f
            val bodyTop = height - bodyHeight

            // Draw Slate Main Body (Black / Deep Navy)
            drawRoundRect(
                color = Color(0xFF161822),
                topLeft = Offset(0f, bodyTop),
                size = Size(width, bodyHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
            )

            // Body Outer Border (Amber accent)
            drawRoundRect(
                color = AmberAccent.copy(alpha = 0.6f),
                topLeft = Offset(0f, bodyTop),
                size = Size(width, bodyHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )

            // Horizontal & Vertical Grid Lines on Slate
            val gridY = bodyTop + bodyHeight * 0.45f
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(12f, gridY),
                end = Offset(width - 12f, gridY),
                strokeWidth = 2f
            )

            val gridX1 = width * 0.33f
            val gridX2 = width * 0.66f
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(gridX1, bodyTop + 8f),
                end = Offset(gridX1, gridY),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(gridX2, bodyTop + 8f),
                end = Offset(gridX2, gridY),
                strokeWidth = 2f
            )

            // Base Stick (stationary lower part of hinge)
            drawRoundRect(
                color = Color(0xFF222533),
                topLeft = Offset(0f, bodyTop - stickHeight * 0.5f),
                size = Size(width, stickHeight * 0.5f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
            )
        }

        // Overlay Content on Slate (Production Info)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, start = 14.dp, end = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SCENE\n01",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TAKE\n01",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    ),
                    color = AmberAccent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "ROLL\n4K",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    ),
                    color = Color(0xFF62F5FF),
                    textAlign = TextAlign.Center
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CINIFIO PRODUCTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "DIR: NIMA FADAEI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AmberLight
                )
            }
        }

        // Upper Clapper Stick with Dynamic Snap Rotation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    rotationZ = clapperAngle
                    transformOrigin = TransformOrigin(0f, 1f)
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw stick body
                drawRoundRect(
                    color = Color(0xFF1E212D),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                )

                // Draw yellow/amber cinema zebra stripes
                val stripeCount = 6
                val stripeWidth = w / (stripeCount * 2)
                for (i in 0 until stripeCount) {
                    val x = i * stripeWidth * 2
                    val path = Path().apply {
                        moveTo(x + stripeWidth * 0.4f, 0f)
                        lineTo(x + stripeWidth * 1.4f, 0f)
                        lineTo(x + stripeWidth, h)
                        lineTo(x, h)
                        close()
                    }
                    drawPath(path = path, color = AmberAccent)
                }

                // Border
                drawRoundRect(
                    color = AmberAccent.copy(alpha = 0.5f),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                )

                // Hinge Pin on left
                drawCircle(
                    color = Color.White,
                    radius = 4f,
                    center = Offset(10f, h * 0.5f)
                )
            }
        }
    }
}

@Composable
fun WelcomeSliderScreen(
    currentSlide: Int,
    onSlideChange: (Int) -> Unit,
    onFinished: () -> Unit,
    backgroundColor: Color
) {
    // Welcome slides data with bilingual string resources
    val slideTitles = listOf(
        R.string.welcome_slide_1,
        R.string.welcome_slide_2,
        R.string.welcome_slide_3,
        R.string.welcome_slide_4
    )
    val slideImages = listOf(
        R.drawable.s1,
        R.drawable.s2,
        R.drawable.s3,
        R.drawable.s4
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Current slide background
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(slideImages[currentSlide])
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.75f),
                            ObsidianBg
                        )
                    )
                )
        )

        // Slide Content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassSurface.copy(alpha = 0.85f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AmberAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(slideTitles[currentSlide]),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = AmberLight,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.made_with_love),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom navigation controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            // Page indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(4) { index ->
                    val isSelected = index == currentSlide
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (isSelected) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) AmberAccent
                                else Color.White.copy(alpha = 0.25f)
                            )
                    )
                }
            }

            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous button
                if (currentSlide > 0) {
                    Button(
                        onClick = { onSlideChange(currentSlide - 1) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassSurface,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_previous)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_previous))
                    }
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }

                // Next/Finish button
                Button(
                    onClick = {
                        if (currentSlide < 3) {
                            onSlideChange(currentSlide + 1)
                        } else {
                            onFinished()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberAccent,
                        contentColor = Color(0xFF11131A)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Text(
                        text = if (currentSlide < 3) stringResource(R.string.btn_next) else stringResource(R.string.btn_get_started),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    }
}