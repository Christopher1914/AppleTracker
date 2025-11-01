package com.example.appletracker

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val isPremium = TreeRepository.isPremium()
    val subscription = TreeRepository.subscriptionState
    var showEditTreeDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Premium Status
            item {
                if (isPremium) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFD700).copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Premium Active",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    when (subscription.tier) {
                                        SubscriptionTier.LIFETIME -> "Lifetime access"
                                        else -> "Expires ${subscription.expiryDate?.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) ?: "Never"}"
                                    },
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (subscription.tier != SubscriptionTier.LIFETIME) {
                                TextButton(onClick = { /* Manage subscription */ }) {
                                    Text("Manage")
                                }
                            }
                        }
                    }
                }
            }

            // Tree Profile Section
            item {
                SectionHeader("Tree Profile")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Edit,
                    title = "Edit Tree Details",
                    subtitle = TreeRepository.treeState.name,
                    onClick = { showEditTreeDialog = true }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Height,
                    title = "Update Height",
                    subtitle = "${TreeRepository.treeState.currentHeightCm} cm",
                    onClick = { /* Show height update dialog */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.LocationOn,
                    title = "Location",
                    subtitle = TreeRepository.treeState.location,
                    onClick = { /* Edit location */ }
                )
            }

            // Privacy & Sharing Section
            item {
                SectionHeader("Privacy & Sharing")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.VisibilityOff,
                    title = "Cloak Mode",
                    subtitle = if (AuthManager.currentUser?.cloakMode == true)
                        "Enabled - Others cannot find you"
                    else
                        "Disabled - Searchable by email",
                    onClick = { AuthManager.toggleCloakMode() }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Share,
                    title = "Sharing Settings",
                    subtitle = "Manage tree shares and permissions",
                    onClick = { navController.navigate("tree_sharing") }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Security,
                    title = "Privacy Policy",
                    subtitle = "How we protect your data",
                    onClick = { /* Show privacy policy */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Article,
                    title = "Terms of Service",
                    subtitle = "User agreement",
                    onClick = { /* Show terms */ }
                )
            }

            // Promo Codes Section
            item {
                SectionHeader("Promotions")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.LocalOffer,
                    title = "Promo Codes",
                    subtitle = "Enter codes for discounts and trials",
                    onClick = { navController.navigate(Screen.PromoCodes.route) }
                )
            }

            // Admin Section (only if admin user)
            if (com.example.appletracker.admin.PromoCodeManager.currentAdmin != null) {
                item {
                    SectionHeader("Administration")
                }

                item {
                    SettingsItem(
                        icon = Icons.Default.AdminPanelSettings,
                        title = "Promo Code Manager",
                        subtitle = "Create and manage promo codes",
                        onClick = { navController.navigate(Screen.PromoAdmin.route) }
                    )
                }
            }

            // Features Section
            item {
                SectionHeader("Features")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.EmojiEvents,
                    title = "Achievements",
                    subtitle = if (isPremium) "${TreeRepository.getUnlockedAchievementsCount()} unlocked" else "Premium feature",
                    onClick = { if (isPremium) navController.navigate(Screen.Achievements.route) },
                    enabled = isPremium,
                    showLock = !isPremium
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.HealthAndSafety,
                    title = "Health Tracker",
                    subtitle = if (isPremium) "${TreeRepository.healthEvents.count { !it.resolved }} active issues" else "Premium feature",
                    onClick = { if (isPremium) navController.navigate(Screen.HealthTracker.route) },
                    enabled = isPremium,
                    showLock = !isPremium
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Medication,
                    title = "Spray Schedule",
                    subtitle = if (isPremium) "Organic pest management" else "Premium feature",
                    onClick = { if (isPremium) navController.navigate(Screen.SpraySchedule.route) },
                    enabled = isPremium,
                    showLock = !isPremium
                )
            }

            // App Settings Section
            item {
                SectionHeader("Preferences")
            }

            item {
                SettingsSwitchItem(
                    icon = Icons.Default.Notifications,
                    title = "Push Notifications",
                    subtitle = "Receive care reminders",
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )
            }

            item {
                SettingsSwitchItem(
                    icon = Icons.Default.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Use dark theme",
                    checked = darkModeEnabled,
                    onCheckedChange = { darkModeEnabled = it }
                )
            }

            // Data Management Section
            item {
                SectionHeader("Data Management")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Download,
                    title = "Export Data",
                    subtitle = if (isPremium) "Export as CSV or PDF" else "Premium feature",
                    onClick = { if (isPremium) showExportDialog = true },
                    enabled = isPremium,
                    showLock = !isPremium
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Backup,
                    title = "Backup & Sync",
                    subtitle = if (isPremium) "Last synced: Today" else "Premium feature",
                    onClick = { /* Backup */ },
                    enabled = isPremium,
                    showLock = !isPremium
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Delete,
                    title = "Clear All Data",
                    subtitle = "Remove all photos and logs",
                    onClick = { /* Show confirmation */ },
                    isDestructive = true
                )
            }

            // About Section
            item {
                SectionHeader("About")
            }

            item {
                SettingsItem(
                    icon = Icons.Default.MenuBook,
                    title = "Knowledge Base",
                    subtitle = "Growing guides and resources",
                    onClick = { navController.navigate(Screen.KnowledgeBase.route) }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "About Apple Tracker",
                    subtitle = "Version 2.0.0",
                    onClick = { /* Show about */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Policy,
                    title = "Privacy Policy",
                    subtitle = "How we protect your data",
                    onClick = { /* Open privacy policy */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Article,
                    title = "Terms of Service",
                    subtitle = "User agreement",
                    onClick = { /* Open terms */ }
                )
            }

            item {
                SettingsItem(
                    icon = Icons.Default.Help,
                    title = "Help & Support",
                    subtitle = "Get help using the app",
                    onClick = { /* Open support */ }
                )
            }

            if (!isPremium) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { /* Navigate to premium */ },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFD700).copy(alpha = 0.15f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Upgrade to Premium",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "Unlock all features for better tracking",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null
                            )
                        }
                    }
                }
            }

            // App info at bottom
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Apple Tracker Pro",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Made with ❤️ for plant lovers",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showEditTreeDialog) {
        EditTreeDialog(
            onDismiss = { showEditTreeDialog = false },
            onSave = { name, variety, location ->
                TreeRepository.treeState = TreeRepository.treeState.copy(
                    name = name,
                    variety = variety,
                    location = location
                )
                showEditTreeDialog = false
            }
        )
    }

    if (showExportDialog) {
        ExportDataDialog(
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = Color(0xFF4CAF50)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    showLock: Boolean = false,
    isDestructive: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isDestructive)
                            Color(0xFFF44336).copy(alpha = 0.15f)
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (isDestructive) Color(0xFFF44336) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Medium,
                    color = if (enabled)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (enabled) 1f else 0.5f
                    )
                )
            }

            if (showLock) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Premium feature",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTreeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val tree = TreeRepository.treeState
    var name by remember { mutableStateOf(tree.name) }
    var variety by remember { mutableStateOf(tree.variety) }
    var location by remember { mutableStateOf(tree.location) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Tree Details", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tree Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = variety,
                    onValueChange = { variety = it },
                    label = { Text("Variety") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, variety, location) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExportDataDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Download, contentDescription = null) },
        title = { Text("Export Data", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose export format:")
                Button(
                    onClick = { /* Export as CSV */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export as CSV")
                }
                Button(
                    onClick = { /* Export as PDF */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export as PDF Report")
                }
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