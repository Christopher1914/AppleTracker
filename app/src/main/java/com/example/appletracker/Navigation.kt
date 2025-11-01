package com.example.appletracker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object PhotoLog : Screen("photo_log", "Photos", Icons.Default.PhotoCamera)
    object ToDo : Screen("todo", "Tasks", Icons.Default.List)
    object Analytics : Screen("analytics", "Insights", Icons.Default.Analytics)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Premium : Screen("premium", "Premium", Icons.Default.Star)
    object KnowledgeBase : Screen("knowledge", "Knowledge", Icons.Default.MenuBook)
    object SpraySchedule : Screen("spray_schedule", "Spray Guide", Icons.Default.Medication)
    object VarietyGuide : Screen("variety_guide", "Varieties", Icons.Default.LocalFlorist)
    object FAQ : Screen("faq", "FAQ", Icons.Default.Help)
    object CareGuide : Screen("care_guide", "Care Guide", Icons.Default.Info)
    object Achievements : Screen("achievements", "Achievements", Icons.Default.EmojiEvents)
    object HealthTracker : Screen("health_tracker", "Health Log", Icons.Default.HealthAndSafety)
    object SignIn : Screen("sign_in", "Sign In", Icons.Default.Login)
    object TreeSharing : Screen("tree_sharing", "Sharing", Icons.Default.Share)
    object ShareTree : Screen("share_tree", "Share Tree", Icons.Default.PersonAdd)
    object PromoCodes : Screen("promo_codes", "Promo Codes", Icons.Default.LocalOffer)
    object PromoAdmin : Screen("promo_admin", "Promo Manager", Icons.Default.AdminPanelSettings)
}

val navItems = listOf(
    Screen.Home,
    Screen.PhotoLog,
    Screen.ToDo,
    Screen.Analytics,
    Screen.Settings
).Default.Settings)
object Premium : Screen("premium", "Premium", Icons.Default.Star)
object KnowledgeBase : Screen("knowledge", "Knowledge", Icons.Default.MenuBook)
object SpraySchedule : Screen("spray_schedule", "Spray Guide", Icons.Default.Medication)
object VarietyGuide : Screen("variety_guide", "Varieties", Icons.Default.LocalFlorist)
object FAQ : Screen("faq", "FAQ", Icons.Default.Help)
object CareGuide : Screen("care_guide", "Care Guide", Icons.Default.Info)
}

val navItems = listOf(
    Screen.Home,
    Screen.PhotoLog,
    Screen.ToDo,
    Screen.Analytics,
    Screen.Settings
)