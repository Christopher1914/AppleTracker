package com.example.appletracker

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val appleTree = TreeRepository.treeState
    val isPremium = TreeRepository.isPremium()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = appleTree.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = appleTree.variety,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.KnowledgeBase.route) }) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = "Knowledge Base",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                    if (!isPremium) {
                        IconButton(onClick = { navController.navigate(Screen.Premium.route) }) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "Upgrade",
                                tint = Color(0xFFFFD700)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item { HealthScoreCard(appleTree.healthScore) }

            item { QuickActionsRow() }

            item {
                Text(
                    "Key Metrics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item { CoreMetricsSection() }

            item {
                Text(
                    "Quick Stats",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item { QuickStatsGrid() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Upcoming Tasks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { /* Navigate to tasks */ }) {
                        Text("View All")
                    }
                }
            }

            items(TreeRepository.todoListState.filter { !it.isCompleted }.take(3)) { task ->
                CompactTaskCard(task)
            }
        }
    }
}

@Composable
fun HealthScoreCard(score: Int) {
    var animatedScore by remember { mutableStateOf(0) }

    LaunchedEffect(score) {
        animate(
            initialValue = 0f,
            targetValue = score.toFloat(),
            animationSpec = tween(1000)
        ) { value, _ ->
            animatedScore = value.toInt()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = when {
                score >= 80 -> Color(0xFF4CAF50)
                score >= 60 -> Color(0xFFFFC107)
                else -> Color(0xFFF44336)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "Tree Health Score",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "$animatedScore/100",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    TreeRepository.getHealthTrend(),
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Icon(
                Icons.Default.Eco,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.White.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
fun QuickActionsRow() {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            QuickActionButton(
                icon = Icons.Default.WaterDrop,
                label = "Water",
                color = Color(0xFF2196F3)
            ) {
                TreeRepository.logWatering()
            }
        }
        item {
            QuickActionButton(
                icon = Icons.Default.PhotoCamera,
                label = "Photo",
                color = Color(0xFF9C27B0)
            ) {
                TreeRepository.addPhotoEntry("Quick capture")
            }
        }
        item {
            QuickActionButton(
                icon = Icons.Default.Height,
                label = "Measure",
                color = Color(0xFFFF9800)
            ) {
                // Open height dialog
            }
        }
        item {
            QuickActionButton(
                icon = Icons.Default.Add,
                label = "Task",
                color = Color(0xFF4CAF50)
            ) {
                // Open add task dialog
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CoreMetricsSection() {
    val appleTree = TreeRepository.treeState
    val treeAgeDays = TreeRepository.calculateAgeInDays(appleTree.plantingDate)
    val lastWateringString = when (appleTree.lastWateringDate) {
        LocalDate.now() -> "Today"
        LocalDate.now().minusDays(1) -> "Yesterday"
        else -> "${ChronoUnit.DAYS.between(appleTree.lastWateringDate, LocalDate.now())} days ago"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EnhancedMetricCard(
            title = "Age",
            value = "$treeAgeDays days",
            subtitle = "Since planting",
            icon = Icons.Default.CalendarMonth,
            color = Color(0xFF4CAF50),
            trend = "+${treeAgeDays} days"
        )

        EnhancedMetricCard(
            title = "Current Height",
            value = "${appleTree.currentHeightCm} cm",
            subtitle = String.format("%.1f inches", appleTree.currentHeightCm / 2.54),
            icon = Icons.Default.Height,
            color = Color(0xFFFF9800),
            trend = "+${String.format("%.2f", TreeRepository.getGrowthRate())} cm/day"
        )

        EnhancedMetricCard(
            title = "Last Watered",
            value = lastWateringString,
            subtitle = appleTree.lastWateringDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            icon = Icons.Default.WaterDrop,
            color = Color(0xFF2196F3),
            trend = "On schedule"
        )
    }
}

@Composable
fun EnhancedMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    trend: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                trend,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = color,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.1f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun QuickStatsGrid() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            "Photos",
            TreeRepository.photoLogState.size.toString(),
            Icons.Default.Image,
            Modifier.weight(1f)
        )
        StatCard(
            "Tasks",
            TreeRepository.todoListState.count { !it.isCompleted }.toString(),
            Icons.Default.CheckCircle,
            Modifier.weight(1f)
        )
        StatCard(
            "Growth",
            "${String.format("%.1f", TreeRepository.getGrowthRate())} cm/d",
            Icons.Default.TrendingUp,
            Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CompactTaskCard(task: ToDoItem) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = when (task.priority) {
                    Priority.URGENT -> Color.Red
                    Priority.HIGH -> Color.Orange
                    Priority.MEDIUM -> Color.Blue
                    Priority.LOW -> Color.Gray
                },
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.task,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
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