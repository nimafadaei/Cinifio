package com.pira.ccloud.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pira.ccloud.BuildConfig
import com.pira.ccloud.R
import com.pira.ccloud.ui.theme.AmberContainer
import com.pira.ccloud.ui.theme.AmberPrimary
import com.pira.ccloud.ui.theme.ObsidianCanvas
import com.pira.ccloud.ui.theme.ObsidianSurfaceContainer
import com.pira.ccloud.ui.theme.ObsidianSurfaceHigh
import com.pira.ccloud.ui.theme.TextMuted
import com.pira.ccloud.ui.theme.TextOnSurface

@Composable
fun AboutScreen(navController: NavController?) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
    ) {
        // Modern Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController?.popBackStack() },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ObsidianSurfaceContainer)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextOnSurface
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = stringResource(R.string.about),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextOnSurface
            )
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // App Brand Logo with Glowing Halo
            Box(
                modifier = Modifier.size(130.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    AmberContainer.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(R.drawable.splash_logo)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Cinifio Logo",
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(
                            1.5.dp,
                            Brush.verticalGradient(
                                listOf(
                                    AmberContainer.copy(alpha = 0.8f),
                                    Color(0xFF62F5FF).copy(alpha = 0.4f)
                                )
                            ),
                            RoundedCornerShape(26.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App Name
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = AmberPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Made With ❤️by Nima Fadaei Capsule
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, AmberContainer.copy(alpha = 0.4f))
            ) {
                Text(
                    text = stringResource(R.string.made_with_love),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = AmberContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // App Version and Architecture
            Text(
                text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${getArchitecture()}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Developer Profile Card: Nima Fadaei
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Lead Designer & Developer",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = AmberContainer
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Nima Fadaei",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextOnSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Website Link
                    AboutLinkItem(
                        icon = Icons.Default.Language,
                        title = "Personal Website",
                        subtitle = "nimaafadaei.ir",
                        url = "https://nimaafadaei.ir/"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Gravatar Link
                    AboutLinkItem(
                        icon = Icons.Default.Person,
                        title = "Gravatar Profile",
                        subtitle = "gravatar.com/nimafadaei",
                        url = "https://gravatar.com/nimafadaei/"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // LinkedIn Link
                    AboutLinkItem(
                        icon = Icons.Default.Share,
                        title = "LinkedIn Profile",
                        subtitle = "linkedin.com/in/nimafadaei",
                        url = "https://www.linkedin.com/in/nimafadaei/"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // GitHub Link
                    AboutLinkItem(
                        icon = Icons.Default.Public,
                        title = "GitHub Profile",
                        subtitle = "github.com/nimafadaei",
                        url = "https://github.com/nimafadaei"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Forked Project Attribution Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = "Fork",
                            tint = Color(0xFF62F5FF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Forked Open-Source Project",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextOnSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Cinifio is a redesigned, modernized fork of the open-source CCloud project, enhanced with the Obsidian Cinema design system, clapper animations, bilingual Persian/English localization, and refined streaming experience.",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AboutLinkItem(
                        icon = Icons.Default.Public,
                        title = "Original Repository (CCloud)",
                        subtitle = "github.com/code3-dev/CCloud",
                        url = "https://github.com/code3-dev/CCloud"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Original base developed by Hossein Pira.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Copyright
            Text(
                text = "Cinifio Cinema Streaming • 2026\nMade With ❤️by Nima Fadaei",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun AboutLinkItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    url: String
) {
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AmberContainer.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AmberContainer,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextOnSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

private fun getArchitecture(): String {
    return try {
        android.os.Build.SUPPORTED_ABIS[0]
    } catch (e: Exception) {
        "Unknown"
    }
}