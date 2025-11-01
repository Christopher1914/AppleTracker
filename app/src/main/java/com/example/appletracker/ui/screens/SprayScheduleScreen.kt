package com.example.appletracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SprayScheduleScreen(navController: NavController) {
    val spraySchedule = TreeRepository.spraySchedule
    val currentStage = TreeRepository.treeState.currentGrowthStage
    var showStageSelector by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Spray Schedule Guide", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showStageSelector = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Update stage")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CurrentStageCard(currentStage) { showStageSelector = true }
            }

            item {
                SafetyWarningCard()
            }

            item {
                Text(
                    "Spray Schedule by Growth Stage",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(spraySchedule) { item ->
                SprayScheduleCard(
                    item = item,
                    isCurrentStage = item.stage == currentStage,
                    onComplete = { TreeRepository.completeSprayTask(item.id) }
                )
            }

            item {
                CompatibilityWarningCard()
            }
        }
    }

    if (showStageSelector) {
        GrowthStageSelector(
            currentStage = currentStage,
            onDismiss = { showStageSelector = false },
            onSelect = { stage ->
                TreeRepository.updateGrowthStage(stage)
                showStageSelector = false
            }
        )
    }
}

@Composable
fun CurrentStageCard(stage: GrowthStage, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2196F3).copy(alpha = 0.15f)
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
                    .size(48.dp)
                    .background(Color(0xFF2196F3).copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Eco,
                    contentDescription = null,
                    tint = Color(0xFF2196F3),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Current Growth Stage",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1976D2)
                )
                Text(
                    stage.name.replace("_", " ").lowercase().capitalize(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
            }
            Icon(
                Icons.Default.Edit,
                contentDescription = "Update",
                tint = Color(0xFF2196F3)
            )
        }
    }
}

@Composable
fun SafetyWarningCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFFF6F00),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Critical Safety Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFFE65100)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            SafetyPoint("NEVER spray insecticides during bloom - protect pollinators!")
            SafetyPoint("Apply dormant oil only when temps are above 40°F")
            SafetyPoint("Wait 10-14 days between oil and sulfur applications")
        }
    }
}

@Composable
fun SafetyPoint(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .offset(y = 8.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF6F00))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text,
            fontSize = 13.sp,
            color = Color(0xFFE65100),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SprayScheduleCard(
    item: SprayScheduleItem,
    isCurrentStage: Boolean,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                item.isCompleted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                isCurrentStage -> Color(0xFFE8F5E9)
                item.stage == GrowthStage.BLOOM -> Color(0xFFFFF3E0)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCurrentStage) 4.dp else 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            item.stage.name.replace("_", " ").uppercase(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = when {
                                item.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
                                isCurrentStage -> Color(0xFF2E7D32)
                                item.stage == GrowthStage.BLOOM -> Color(0xFFE65100)
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (isCurrentStage) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "CURRENT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Text(
                        item.timing,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    </Column>

                    if (!item.isCompleted && item.stage != GrowthStage.BLOOM) {
                        IconButton(onClick = onComplete) {
                            Icon(
                                Icons.Default.CheckCircleOutline,
                                contentDescription = "Mark complete",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                    } else if (item.isCompleted) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                DetailRow(Icons.Default.BugReport, "Target", item.target)
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow(Icons.Default.Medication, "Spray", item.recommendedSpray)

                if (item.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.stage == GrowthStage.BLOOM)
                                Color(0xFFFFE0B2)
                            else
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (item.stage == GrowthStage.BLOOM)
                                    Color(0xFFE65100)
                                else
                                    MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                item.notes,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (item.isCompleted && item.completedDate != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Completed: ${item.completedDate}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    @Composable
    fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    @Composable
    fun CompatibilityWarningCard() {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFEBEE)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Dangerous,
                        contentDescription = null,
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Spray Compatibility Warning",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFFB71C1C)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Never apply sulfur or Captan within 10-14 days of horticultural oil application. This combination can severely damage foliage and fruit!",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFC62828)
                )
            }
        }
    }

    @Composable
    fun GrowthStageSelector(
        currentStage: GrowthStage,
        onDismiss: () -> Unit,
        onSelect: (GrowthStage) -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Update Growth Stage", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GrowthStage.values().forEach { stage ->
                        FilterChip(
                            selected = stage == currentStage,
                            onClick = { onSelect(stage) },
                            label = {
                                Text(
                                    stage.name.replace("_", " ").lowercase().capitalize(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }