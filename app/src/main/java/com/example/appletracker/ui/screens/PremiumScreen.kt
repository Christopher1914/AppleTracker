package com.example.appletracker

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(navController: NavController) {
    var selectedPlan by remember { mutableStateOf(SubscriptionTier.MONTHLY) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upgrade to Premium", fontWeight = FontWeight.Bold) },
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
            contentPadding = PaddingValues(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFFD700),
                                    Color(0xFFFFA500)
                                )
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Apple Tracker Pro",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            "Grow smarter with premium features",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            item {
                Text(
                    "Premium Features",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumFeatureItem(
                        Icons.Default.CloudUpload,
                        "Cloud Backup & Sync",
                        "Never lose your data across all devices"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Image,
                        "Unlimited Photo Storage",
                        "Capture every growth moment"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Psychology,
                        "AI Growth Predictions",
                        "Smart insights and recommendations"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Cloud,
                        "Weather Integration",
                        "Real-time weather data and alerts"
                    )
                    PremiumFeatureItem(
                        Icons.Default.AccountTree,
                        "Multiple Trees",
                        "Track unlimited trees in your orchard"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Download,
                        "Export & Reporting",
                        "PDF reports and CSV data exports"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Notifications,
                        "Smart Reminders",
                        "Personalized care notifications"
                    )
                    PremiumFeatureItem(
                        Icons.Default.Lock,
                        "Privacy & Security",
                        "Enhanced data protection"
                    )
                }
            }

            item {
                Text(
                    "Choose Your Plan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SubscriptionCard(
                        tier = SubscriptionTier.WEEKLY,
                        title = "Weekly",
                        price = "$1.99",
                        period = "per week",
                        savings = null,
                        isSelected = selectedPlan == SubscriptionTier.WEEKLY,
                        onClick = { selectedPlan = SubscriptionTier.WEEKLY }
                    )

                    SubscriptionCard(
                        tier = SubscriptionTier.MONTHLY,
                        title = "Monthly",
                        price = "$4.99",
                        period = "per month",
                        savings = "Save 37%",
                        isSelected = selectedPlan == SubscriptionTier.MONTHLY,
                        isPopular = true,
                        onClick = { selectedPlan = SubscriptionTier.MONTHLY }
                    )

                    SubscriptionCard(
                        tier = SubscriptionTier.YEARLY,
                        title = "Yearly",
                        price = "$39.99",
                        period = "per year",
                        savings = "Save 62%",
                        priceDetail = "Only $3.33/month",
                        isSelected = selectedPlan == SubscriptionTier.YEARLY,
                        isBestValue = true,
                        onClick = { selectedPlan = SubscriptionTier.YEARLY }
                    )

                    SubscriptionCard(
                        tier = SubscriptionTier.LIFETIME,
                        title = "Lifetime",
                        price = "$79.99",
                        period = "one-time",
                        savings = "Best Investment",
                        priceDetail = "Pay once, own forever",
                        isSelected = selectedPlan == SubscriptionTier.LIFETIME,
                        onClick = { selectedPlan = SubscriptionTier.LIFETIME }
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        TreeRepository.upgradeSubscription(selectedPlan)
                        showSuccessDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD700)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Start Premium Now",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "• Cancel anytime • Money-back guarantee",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Secure payment • Privacy protected",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showSuccessDialog) {
        SuccessDialog(
            onDismiss = {
                showSuccessDialog = false
                navController.popBackStack()
            }
        )
    }
}

@Composable
fun PremiumFeatureItem(
    icon: ImageVector,
    title: String,
    description: String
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
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF4CAF50).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SubscriptionCard(
    tier: SubscriptionTier,
    title: String,
    price: String,
    period: String,
    savings: String?,
    priceDetail: String? = null,
    isPopular: Boolean = false,
    isBestValue: Boolean = false,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) Color(0xFFFFD700) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                Color(0xFFFFFBE6)
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isPopular) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "POPULAR",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF2196F3))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (isBestValue) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "BEST VALUE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF4CAF50))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        period,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    </Column>

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            price,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4CAF50)
                        )
                        if (savings != null) {
                            Text(
                                savings,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF5722)
                            )
                        }
                    }
                }

                if (priceDetail != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        priceDetail,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    @Composable
    fun SuccessDialog(onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    "Welcome to Premium!",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    "You now have access to all premium features. Start growing smarter today!",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Get Started")
                }
            }
        )
    }