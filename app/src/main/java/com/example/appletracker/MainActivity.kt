package com.example.appletracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appletracker.ui.theme.AppleTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppleTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppleTrackerApp()
                }
            }
        }
    }
}

@Composable
fun AppleTrackerApp() {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in navItems.map { it.route }) {
                AppleTrackerBottomBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreenUltra(navController)
            }
            composable(Screen.PhotoLog.route) {
                PhotoLogScreen()
            }
            composable(Screen.ToDo.route) {
                ToDoScreen()
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen(navController)
            }
            composable(Screen.Premium.route) {
                PremiumScreen(navController)
            }
            composable(Screen.KnowledgeBase.route) {
                KnowledgeBaseScreen(navController)
            }
            composable(Screen.SpraySchedule.route) {
                SprayScheduleScreen(navController)
            }
            composable(Screen.VarietyGuide.route) {
                VarietyGuideScreen(navController)
            }
            composable(Screen.FAQ.route) {
                FAQScreen(navController)
            }
            composable(Screen.CareGuide.route) {
                CareGuideScreen(navController)
            }
            composable(Screen.Achievements.route) {
                AchievementsScreen(navController)
            }
            composable(Screen.HealthTracker.route) {
                HealthTrackerScreen(navController)
            }
            composable(Screen.SignIn.route) {
                SignInScreen(navController)
            }
            composable(Screen.TreeSharing.route) {
                TreeSharingScreen(navController)
            }
            composable(Screen.ShareTree.route) {
                // Show share dialog as a full screen
                Box(modifier = Modifier.fillMaxSize()) {
                    ShareTreeDialog(
                        onDismiss = { navController.popBackStack() },
                        onShare = { email, permissions, message ->
                            com.example.appletracker.auth.AuthManager.shareTree(
                                treeId = "tree_1",
                                recipientEmail = email,
                                permissions = permissions,
                                message = message,
                                onSuccess = { navController.popBackStack() },
                                onError = { /* Show error */ }
                            )
                        }
                    )
                }
            }
            composable(Screen.PromoCodes.route) {
                PromoCodeScreen(navController)
            }
            composable(Screen.PromoAdmin.route) {
                PromoAdminScreen(navController)
            }
        }
    }
}

@Composable
fun AppleTrackerBottomBar(
    navController: androidx.navigation.NavController,
    currentRoute: String?
) {
    NavigationBar {
        navItems.forEach { screen ->
            val selected = currentRoute == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title
                    )
                },
                label = {
                    Text(text = screen.title)
                }
            )
        }
    }
}