package com.example.appletracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareGuideScreen(navController: NavController) {
    val careGuides = CareGuideDatabase.firstYearCare

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("First Year Seedling Care", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F2FD)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Seedling Success Tips",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFF0D47A1)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "The first year is critical for establishing a strong root system. Focus on these key areas to ensure your seedling thrives.",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFF0D47A1)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF8E1)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFFF57F17),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Patience is Key",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFFF57F17)
                            )
                            Text(
                                "Apple seedlings take 7-10 years to produce fruit. The fruit will likely differ from the parent apple.",
                                fontSize = 13.sp,
                                color = Color(0xFFF57F17)
                            )
                        }
                    }
                }
            }

            items(careGuides) { guide ->
                CareGuideCard(guide)
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Psychology,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Pro Growing Tips",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        ProTipItem("Use a fan indoors to simulate wind - this strengthens the stem")
                        ProTipItem("Check soil moisture with your finger before each watering")
                        ProTipItem("Overwatering is the #1 killer of young seedlings")
                        ProTipItem("Good airflow prevents 90% of fungal issues")
                        ProTipItem("Wait 3 weeks after transplanting before any fertilization")
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Hardening Off Checklist",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        HardeningOffStep("Day 1-2", "1-2 hours morning sun, shaded area")
                        HardeningOffStep("Day 3-4", "3-4 hours sun, partial shade")
                        HardeningOffStep("Day 5-7", "5-6 hours sun, monitor closely")
                        HardeningOffStep("Day 8-10", "Full sun exposure, brief periods")
                        HardeningOffStep("Day 11-14", "Full outdoor conditions")
                        HardeningOffStep("After Day 14", "Ready for permanent transplant!")

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Always bring seedling indoors if temperatures drop below 45°F or strong weather is expected.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CareGuideCard(guide: CareGuideItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                when (guide.category) {
                                    "Sun & Air" -> Color(0xFFFFA726).copy(alpha = 0.15f)
                                    "Watering" -> Color(0xFF42A5F5).copy(alpha = 0.15f)
                                    "Fertilizing" -> Color(0xFF66BB6A).copy(alpha = 0.15f)
                                    else -> Color(0xFF9575CD).copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when (guide.category) {
                                "Sun & Air" -> Icons.Default.WbSunny
                                "Watering" -> Icons.Default.WaterDrop
                                "Fertilizing" -> Icons.Default.Grass
                                else -> Icons.Default.Agriculture
                            },
                            contentDescription = null,
                            tint = when (guide.category) {
                                "Sun & Air" -> Color(0xFFF57C00)
                                "Watering" -> Color(0xFF1976D2)
                                "Fertilizing" -> Color(0xFF388E3C)
                                else -> Color(0xFF7B1FA2)
                            },
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        guide.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ImportanceBadge(guide.importance)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                guide.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                guide.description,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ImportanceBadge(importance: String) {
    val (color, icon) = when (importance) {
        "Critical" -> Color(0xFFF44336) to Icons.Default.Error
        "Important" -> Color(0xFFFF9800) to Icons.Default.Warning
        else -> Color(0xFF2196F3) to Icons.Default.Info
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = color
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            importance.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun ProTipItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF4CAF50),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Color(0xFF1B5E20)
        )
    }
}

@Composable
fun HardeningOffStep(day: String, instructions: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF4CAF50).copy(alpha = 0.15f), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                day,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF2E7D32)
            )
            Text(
                instructions,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}