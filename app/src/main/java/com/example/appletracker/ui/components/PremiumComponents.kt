package com.example.appletracker.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appletracker.ui.theme.AppleTrackerColors
import com.example.appletracker.ui.theme.AppleTrackerDimens

// Glassmorphic Card with blur effect simulation
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    gradient: List<Color> = AppleTrackerColors.GradientGreen,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = AppleTrackerDimens.ElevationMedium,
                shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
                ambientColor = gradient.first().copy(alpha = 0.3f),
                spotColor = gradient.last().copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = gradient.map { it.copy(alpha = 0.05f) }
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppleTrackerDimens.PaddingMedium),
                content = content
            )
        }
    }
}

// Animated gradient card with shimmer effect
@Composable
fun AnimatedGradientCard(
    modifier: Modifier = Modifier,
    gradient: List<Color>,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Card(
        modifier = modifier
            .shadow(
                elevation = AppleTrackerDimens.ElevationLarge,
                shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
                ambientColor = gradient.first().copy(alpha = 0.4f)
            ),
        shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = gradient.map { color ->
                            color.copy(alpha = 0.8f + shimmer * 0.2f)
                        }
                    )
                )
                .padding(AppleTrackerDimens.PaddingLarge),
            content = content
        )
    }
}

// Premium metric card with icon and animated value
@Composable
fun PremiumMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String = "",
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    var scale by remember { mutableStateOf(1f) }

    LaunchedEffect(value) {
        scale = 1.1f
        kotlinx.coroutines.delay(100)
        scale = 1f
    }

    Card(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .scale(scale),
        shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = AppleTrackerDimens.ElevationMedium
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = gradient.map { it.copy(alpha = 0.1f) }
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppleTrackerDimens.PaddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = gradient.map { it.copy(alpha = 0.2f) }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(AppleTrackerDimens.IconSizeLarge),
                        tint = gradient.first()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        value,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = gradient.first()
                    )
                    if (unit.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            unit,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = gradient.first().copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Floating action button with gradient and pulse animation
@Composable
fun PremiumFAB(
    icon: ImageVector,
    text: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = Modifier
            .scale(pulse)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = gradient.first().copy(alpha = 0.5f)
            ),
        containerColor = Color.Transparent,
        contentColor = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(gradient),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// Premium badge with glow effect
@Composable
fun PremiumBadge(
    text: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = gradient.first().copy(alpha = 0.6f)
            )
            .background(
                Brush.linearGradient(gradient),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            letterSpacing = 1.sp
        )
    }
}

// Circular progress indicator with gradient
@Composable
fun GradientCircularProgress(
    progress: Float,
    size: Dp = 120.dp,
    strokeWidth: Dp = 12.dp,
    gradient: List<Color>,
    backgroundColor: Color = Color.LightGray.copy(alpha = 0.2f)
) {
    var animatedProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(progress) {
        animate(
            initialValue = animatedProgress,
            targetValue = progress,
            animationSpec = tween(1000, easing = FastOutSlowInEasing)
        ) { value, _ ->
            animatedProgress = value
        }
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Background circle
        CircularProgressIndicator(
            progress = 1f,
            modifier = Modifier.size(size),
            strokeWidth = strokeWidth,
            color = backgroundColor
        )

        // Gradient progress
        CircularProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier.size(size),
            strokeWidth = strokeWidth,
            color = gradient.first()
        )

        // Center text
        Text(
            "${(animatedProgress * 100).toInt()}%",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = gradient.first()
        )
    }
}

// Animated icon button with ripple effect
@Composable
fun AnimatedIconButton(
    icon: ImageVector,
    contentDescription: String?,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    IconButton(
        onClick = {
            pressed = true
            onClick()
            pressed = false
        },
        modifier = Modifier
            .scale(scale)
            .size(48.dp)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = gradient.first().copy(alpha = 0.3f)
            )
            .background(
                Brush.linearGradient(gradient),
                CircleShape
            )
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

// Premium section header with gradient underline
@Composable
fun PremiumSectionHeader(
    text: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(4.dp)
                .background(
                    Brush.horizontalGradient(gradient),
                    RoundedCornerShape(2.dp)
                )
        )
    }
}

// Animated status chip
@Composable
fun AnimatedStatusChip(
    text: String,
    icon: ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = gradient.first().copy(alpha = 0.4f)
            )
            .background(
                Brush.linearGradient(gradient.map { it.copy(alpha = alpha) }),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = Color.White
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// Premium card with hover effect simulation
@Composable
fun InteractivePremiumCard(
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val elevation by animateDpAsState(
        targetValue = if (pressed) 2.dp else 8.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "elevation"
    )

    Card(
        modifier = modifier
            .clickable {
                pressed = true
                onClick()
                pressed = false
            },
        shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = gradient.map { it.copy(alpha = 0.1f) }
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(gradient.map { it.copy(alpha = 0.3f) }),
                    shape = RoundedCornerShape(AppleTrackerDimens.CornerRadiusLarge)
                )
                .padding(AppleTrackerDimens.PaddingMedium),
            content = content
        )
    }
}