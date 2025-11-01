package com.example.appletracker.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Premium Color Palette
object AppleTrackerColors {
    // Primary Colors - Vibrant Green Spectrum
    val PrimaryGreen = Color(0xFF2ECC71)
    val PrimaryGreenDark = Color(0xFF27AE60)
    val PrimaryGreenLight = Color(0xFF58D68D)

    // Accent Colors - Gold & Orange
    val AccentGold = Color(0xFFFFD700)
    val AccentOrange = Color(0xFFFF6B35)
    val AccentPurple = Color(0xFF9B59B6)
    val AccentBlue = Color(0xFF3498DB)

    // Health Status Colors
    val HealthExcellent = Color(0xFF27AE60)
    val HealthGood = Color(0xFF2ECC71)
    val HealthFair = Color(0xFFF39C12)
    val HealthPoor = Color(0xFFE67E22)
    val HealthCritical = Color(0xFFE74C3C)

    // Severity Colors
    val SeverityMinor = Color(0xFF3498DB)
    val SeverityModerate = Color(0xFFF39C12)
    val SeveritySevere = Color(0xFFE74C3C)

    // Glassmorphism
    val GlassWhite = Color(0xFFFFFFFF).copy(alpha = 0.1f)
    val GlassDark = Color(0xFF000000).copy(alpha = 0.2f)

    // Gradients
    val GradientGreen = listOf(Color(0xFF11998e), Color(0xFF38ef7d))
    val GradientPurple = listOf(Color(0xFF667eea), Color(0xFF764ba2))
    val GradientOrange = listOf(Color(0xFFFF6B35), Color(0xFFF7931E))
    val GradientBlue = listOf(Color(0xFF3498DB), Color(0xFF2980B9))
    val GradientGold = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
    val GradientSunset = listOf(Color(0xFFFF6B6B), Color(0xFFFFE66D))
    val GradientOcean = listOf(Color(0xFF2E3192), Color(0xFF1BFFFF))
    val GradientForest = listOf(Color(0xFF134E5E), Color(0xFF71B280))

    // Background Colors
    val BackgroundLight = Color(0xFFF8F9FA)
    val BackgroundDark = Color(0xFF121212)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceDark = Color(0xFF1E1E1E)

    // Category Colors
    val CategoryWatering = Color(0xFF3498DB)
    val CategoryFertilizing = Color(0xFF2ECC71)
    val CategoryPruning = Color(0xFF9B59B6)
    val CategoryPestControl = Color(0xFFE67E22)
    val CategoryTransplanting = Color(0xFF1ABC9C)
    val CategorySpraying = Color(0xFFE74C3C)
    val CategoryObservation = Color(0xFF3498DB)
    val CategoryGeneral = Color(0xFF95A5A6)
}

private val LightColorScheme = lightColorScheme(
    primary = AppleTrackerColors.PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = AppleTrackerColors.PrimaryGreenLight.copy(alpha = 0.2f),
    onPrimaryContainer = AppleTrackerColors.PrimaryGreenDark,
    secondary = AppleTrackerColors.AccentGold,
    onSecondary = Color.Black,
    secondaryContainer = AppleTrackerColors.AccentGold.copy(alpha = 0.2f),
    tertiary = AppleTrackerColors.AccentPurple,
    background = AppleTrackerColors.BackgroundLight,
    surface = AppleTrackerColors.SurfaceLight,
    error = AppleTrackerColors.HealthCritical,
)

private val DarkColorScheme = darkColorScheme(
    primary = AppleTrackerColors.PrimaryGreenLight,
    onPrimary = Color.Black,
    primaryContainer = AppleTrackerColors.PrimaryGreen.copy(alpha = 0.3f),
    onPrimaryContainer = AppleTrackerColors.PrimaryGreenLight,
    secondary = AppleTrackerColors.AccentGold,
    onSecondary = Color.Black,
    secondaryContainer = AppleTrackerColors.AccentGold.copy(alpha = 0.3f),
    tertiary = AppleTrackerColors.AccentPurple,
    background = AppleTrackerColors.BackgroundDark,
    surface = AppleTrackerColors.SurfaceDark,
    error = AppleTrackerColors.HealthCritical,
)

@Composable
fun AppleTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Animation Specs
object AppleTrackerAnimations {
    val FastSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessHigh
    )

    val MediumSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )

    val SlowSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )

    val QuickFade = tween<Float>(
        durationMillis = 200,
        easing = FastOutSlowInEasing
    )

    val MediumFade = tween<Float>(
        durationMillis = 400,
        easing = FastOutSlowInEasing
    )

    val SlowFade = tween<Float>(
        durationMillis = 600,
        easing = FastOutSlowInEasing
    )

    val PulseAnimation = infiniteRepeatable<Float>(
        animation = tween(1000, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    )
}

// Dimensions
object AppleTrackerDimens {
    val PaddingTiny = 4.dp
    val PaddingSmall = 8.dp
    val PaddingMedium = 16.dp
    val PaddingLarge = 24.dp
    val PaddingXLarge = 32.dp

    val CornerRadiusSmall = 8.dp
    val CornerRadiusMedium = 16.dp
    val CornerRadiusLarge = 24.dp
    val CornerRadiusXLarge = 32.dp

    val IconSizeSmall = 16.dp
    val IconSizeMedium = 24.dp
    val IconSizeLarge = 32.dp
    val IconSizeXLarge = 48.dp
    val IconSizeXXLarge = 64.dp

    val ElevationSmall = 2.dp
    val ElevationMedium = 4.dp
    val ElevationLarge = 8.dp
    val ElevationXLarge = 16.dp
}

// Typography (Premium)
private val Typography = Typography(
    displayLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 57.sp,
        lineHeight = 64.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    displayMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 45.sp,
        lineHeight = 52.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    displaySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    headlineSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    titleLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    ),
    titleMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    ),
    titleSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    ),
    bodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
    ),
    bodyMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
    ),
    bodySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
    ),
    labelLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    ),
    labelMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    ),
    labelSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
)