package com.example.appletracker

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appletracker.ui.theme.AppleTrackerColors
import com.example.appletracker.ui.theme.AppleTrackerDimens
import com.example.appletracker.ui.components.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenUltra(navController: NavController) {
    val appleTree = TreeRepository.treeState
    val isPremium = TreeRepository.isPremium()
    var showQuickActionMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            UltraPremiumTopBar(
                treeName = appleTree.name,
                variety = appleTree.variety,
                isPremium = isPremium,
                onKnowledgeClick = { navController.navigate(Screen.KnowledgeBase.route) },
                onPremiumClick = { navController.navigate(Screen.Premium.route) }
            )
        },
        floatingActionButton = {
            PremiumFAB(
                icon = Icons.Default.Add,
                text = "Quick Action",
                gradient = AppleTrackerColors.GradientGreen,
                onClick = { showQuickActionMenu = true }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppleTrackerColors.PrimaryGreenLight.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = AppleTrackerDimens.PaddingMedium,
                end = AppleTrackerDimens.PaddingMedium,
                top = AppleTrackerDimens.PaddingMedium,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(AppleTrackerDimens.PaddingMedium)
        ) {
            item {
                AnimatedWelcomeSection()
            }

            item {
                UltraHealthScoreCard(
                    score = appleTree.healthScore,
                    trend = TreeRepository.getHealthTrend()
                )
            }

            item {
                QuickActionsRowUltra(navController)
            }

            item {
                PremiumSectionHeader(
                    text = "Growth Metrics",
                    gradient = AppleTrackerColors.GradientGreen,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                MetricsGridUltra()
            }

            item {
                PremiumSectionHeader(
                    text = "Recent Activity",
                    gradient = AppleTrackerColors.GradientPurple,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                RecentActivityFeed()
            }

            if (!isPremium) {
                item {
                    UltraPremiumPromoCard {
                        navController.navigate(Screen.Premium.route)
                    }
                }
            }

            item {
                PremiumSectionHeader(
                    text = "Upcoming Tasks",
                    gradient = AppleTrackerColors.GradientOrange,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(TreeRepository.todoListState.filter { !it.isCompleted }.take(3)) { task ->
                CompactTaskCardUltra(task)
            }

            if (isPremium) {
                item {
                    AchievementsPreviewUltra(navController)
                }
            }
        }
    }

    if (showQuickActionMenu) {
        QuickActionMenuDialog(
            onDismiss = { showQuickActionMenu = false },
            onWater = {
                TreeRepository.logWatering()
                showQuickActionMenu = false
            },
            onPhoto = {
                TreeRepository.addPhotoEntry("Quick capture")
                showQuickActionMenu = false
            },
            onMeasure = {
                showQuickActionMenu = false
                // Navigate to measurement
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltraPremiumTopBar(
    treeName: String,
    variety: String,
    isPremium: Boolean,
    onKnowledgeClick: () -> Unit,
    onPremiumClick: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    treeName,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        variety,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isPremium) {
                        Spacer(modifier = Modifier.width(8.dp))
                        PremiumBadge(
                            text = "PRO",
                            gradient = AppleTrackerColors.GradientGold
                        )
                    }
                }
            }
        },
        actions = {
            AnimatedIconButton(
                icon = Icons.Default.MenuBook,
                contentDescription = "Knowledge Base",
                gradient = AppleTrackerColors.GradientGreen,
                onClick = onKnowledgeClick
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (!isPremium) {
                AnimatedIconButton(
                    icon = Icons.Default.Star,
                    contentDescription = "Upgrade",
                    gradient = AppleTrackerColors.GradientGold,
                    onClick = onPremiumClick
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@Composable
fun AnimatedWelcomeSection() {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(800)) + slideInVertically(
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    ) {
        Column {
            val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
            val greeting = when (currentHour) {
                in 0..11 -> "Good Morning! ☀️"
                in 12..16 -> "Good Afternoon! 🌤️"
                else -> "Good Evening! 🌙"
            }

            Text(
                greeting,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                "Your tree is thriving under your care",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun UltraHealthScoreCard(score: Int, trend: String) {
    var animatedScore by remember { mutableStateOf(0) }

    LaunchedEffect(score) {
        animate(
            initialValue = 0f,
            targetValue = score.toFloat(),
            animationSpec = tween(1500, easing = FastOutSlowInEasing)
        ) { value, _ ->
            animatedScore = value.toInt()
        }
    }

    val gradient = when {
        score >= 80 -> AppleTrackerColors.GradientGreen
        score >= 60 -> AppleTrackerColors.GradientOrange
        else -> listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
    }

    AnimatedGradientCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = gradient
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Tree Health",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "$animatedScore",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        lineHeight = 56.sp
                    )
                    Text(
                        "/100",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                AnimatedStatusChip(
                    text = trend,
                    icon = Icons.Default.TrendingUp,
                    gradient = listOf(Color.White.copy(alpha = 0.3f), Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            GradientCircularProgress(
                progress = animatedScore / 100f,
                size = 100.dp,
                strokeWidth = 10.dp,
                gradient = listOf(Color.White, Color.White.copy(alpha = 0.8f)),
                backgroundColor = Color.White.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
fun QuickActionsRowUltra(navController: NavController) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            QuickActionButtonUltra(
                icon = Icons.Default.WaterDrop,
                label = "Water",
                gradient = AppleTrackerColors.GradientBlue
            ) {
                TreeRepository.logWatering()
            }
        }
        item {
            QuickActionButtonUltra(
                icon = Icons.Default.PhotoCamera,
                label = "Photo",
                gradient = AppleTrackerColors.GradientPurple
            ) {
                TreeRepository.addPhotoEntry("Quick capture")
            }
        }
        item {
            QuickActionButtonUltra(
                icon = Icons.Default.Height,
                label = "Measure",
                gradient = AppleTrackerColors.GradientOrange
            ) {
                // Open measurement dialog
            }
        }
        item {
            QuickActionButtonUltra(
                icon = Icons.Default.Task,
                label = "Task",
                gradient = AppleTrackerColors.GradientGreen
            ) {
                navController.navigate(Screen.ToDo.route)
            }
        }
        item {
            QuickActionButtonUltra(
                icon = Icons.Default.Analytics,
                label = "Insights",
                gradient = AppleTrackerColors.GradientForest
            ) {
                navController.navigate(Screen.Analytics.route)
            }
        }
    }
}

@Composable
fun QuickActionButtonUltra(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    InteractivePremiumCard(
        gradient = gradient,
        modifier = Modifier
            .width(90.dp)
            .scale(scale),
        onClick = {
            pressed = true
            onClick()
            pressed = false
        }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = gradient.first().copy(alpha = 0.5f)
                    )
                    .background(
                        Brush.radialGradient(gradient),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = gradient.first()
            )
        }
    }
}

@Composable
fun MetricsGridUltra() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PremiumMetricCard(
                icon = Icons.Default.TrendingUp,
                label = "Growth Rate",
                value = String.format("%.2f", TreeRepository.getGrowthRate()),
                unit = "cm/day",
                gradient = AppleTrackerColors.GradientGreen,
                modifier = Modifier.weight(1f)
            )
            PremiumMetricCard(
                icon = Icons.Default.CalendarMonth,
                label = "Age",
                value = TreeRepository.calculateAgeInDays(TreeRepository.treeState.plantingDate).toString(),
                unit = "days",
                gradient = AppleTrackerColors.GradientBlue,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PremiumMetricCard(
                icon = Icons.Default.Height,
                label = "Current Height",
                value = TreeRepository.treeState.currentHeightCm.toString(),
                unit = "cm",
                gradient = AppleTrackerColors.GradientOrange,
                modifier = Modifier.weight(1f)
            )
            PremiumMetricCard(
                icon = Icons.Default.WaterDrop,
                label = "Waterings",
                value = TreeRepository.wateringHistory.size.toString(),
                unit = "total",
                gradient = AppleTrackerColors.GradientBlue,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RecentActivityFeed() {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientPurple
    ) {
        Text(
            "Activity Timeline",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val activities = remember {
            buildList {
                TreeRepository.photoLogState.take(2).forEach {
                    add(Triple("Photo", it.notes.take(40) + "...", it.dateTaken.toLocalDate()))
                }
                TreeRepository.wateringHistory.take(2).forEach {
                    add(Triple("Watered", it.amount, it.date))
                }
            }.sortedByDescending { it.third }
        }

        activities.take(4).forEach { (type, desc, date) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(AppleTrackerColors.GradientPurple.map { it.copy(alpha = 0.2f) })
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        when (type) {
                            "Photo" -> Icons.Default.PhotoCamera
                            else -> Icons.Default.WaterDrop
                        },
                        contentDescription = null,
                        tint = AppleTrackerColors.GradientPurple.first(),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        type,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        desc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    date.format(DateTimeFormatter.ofPattern("MMM dd")),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (activities.indexOf(Triple(type, desc, date)) < activities.size - 1) {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
fun UltraPremiumPromoCard(onClick: () -> Unit) {
    InteractivePremiumCard(
        gradient = AppleTrackerColors.GradientGold,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = AppleTrackerColors.AccentGold
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Unlock Premium",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppleTrackerColors.AccentGold
                )
                Text(
                    "Advanced analytics, AI predictions, and more",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = AppleTrackerColors.AccentGold
            )
        }
    }
}

@Composable
fun CompactTaskCardUltra(task: ToDoItem) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientOrange
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when (task.priority) {
                            Priority.URGENT -> AppleTrackerColors.HealthCritical
                            Priority.HIGH -> AppleTrackerColors.AccentOrange
                            Priority.MEDIUM -> AppleTrackerColors.AccentBlue
                            Priority.LOW -> Color.Gray
                        }.copy(alpha = 0.2f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Circle,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = when (task.priority) {
                        Priority.URGENT -> AppleTrackerColors.HealthCritical
                        Priority.HIGH -> AppleTrackerColors.AccentOrange
                        Priority.MEDIUM -> AppleTrackerColors.AccentBlue
                        Priority.LOW -> Color.Gray
                    }
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.task,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Due: ${task.dueDate.format(DateTimeFormatter.ofPattern("MMM dd"))}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AchievementsPreviewUltra(navController: NavController) {
    val achievements = TreeRepository.achievements.filter { it.isUnlocked }.take(3)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PremiumSectionHeader(
                text = "Achievements",
                gradient = AppleTrackerColors.GradientGold
            )
            TextButton(onClick = { navController.navigate(Screen.Achievements.route) }) {
                Text("View All", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(achievements) { achievement ->
                AchievementCardCompact(achievement)
            }
        }
    }
}

@Composable
fun AchievementCardCompact(achievement: Achievement) {
    GlassmorphicCard(
        modifier = Modifier.width(120.dp),
        gradient = AppleTrackerColors.GradientGold
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                achievement.icon,
                fontSize = 40.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                achievement.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun QuickActionMenuDialog(
    onDismiss: () -> Unit,
    onWater: () -> Unit,
    onPhoto: () -> Unit,
    onMeasure: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Quick Actions",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionMenuItem(
                    icon = Icons.Default.WaterDrop,
                    text = "Log Watering",
                    gradient = AppleTrackerColors.GradientBlue,
                    onClick = onWater
                )
                QuickActionMenuItem(
                    icon = Icons.Default.PhotoCamera,
                    text = "Take Photo",
                    gradient = AppleTrackerColors.GradientPurple,
                    onClick = onPhoto
                )
                QuickActionMenuItem(
                    icon = Icons.Default.Height,
                    text = "Record Height",
                    gradient = AppleTrackerColors.GradientOrange,
                    onClick = onMeasure
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun QuickActionMenuItem(
    icon: ImageVector,
    text: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    InteractivePremiumCard(
        gradient = gradient,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = gradient.first()
            )
        }
    }
}