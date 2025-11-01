package com.example.appletracker.ui.auth

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appletracker.auth.*
import com.example.appletracker.ui.theme.AppleTrackerColors
import com.example.appletracker.ui.components.*
import java.time.format.DateTimeFormatter

// Sign-In Screen
@Composable
fun SignInScreen(navController: NavController) {
    var showTerms by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    val authState = AuthManager.authState

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AppleTrackerColors.PrimaryGreen.copy(alpha = 0.1f),
                        Color.White
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo/Icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(AppleTrackerColors.GradientGreen)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "🍎",
                    fontSize = 64.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Apple Tracker",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppleTrackerColors.PrimaryGreen
            )

            Text(
                "Grow your trees with confidence",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Google Sign-In Button
            GoogleSignInButton(
                onClick = {
                    AuthManager.signInWithGoogle(
                        idToken = "mock_token",
                        onSuccess = { user ->
                            // Navigate to home
                        },
                        onError = { error ->
                            // Show error
                        }
                    )
                },
                isLoading = authState == AuthState.LOADING
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Terms and Privacy
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Text(
                    "By continuing, you agree to our ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Terms of Service",
                    fontSize = 12.sp,
                    color = AppleTrackerColors.PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showTerms = true }
                )
                Text(
                    " and ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Privacy Policy",
                    fontSize = 12.sp,
                    color = AppleTrackerColors.PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showPrivacy = true }
                )
            }
        }
    }

    if (showTerms) {
        LegalDocumentDialog(
            title = "Terms of Service",
            content = LegalDocuments.TERMS_OF_SERVICE,
            onDismiss = { showTerms = false }
        )
    }

    if (showPrivacy) {
        LegalDocumentDialog(
            title = "Privacy Policy",
            content = LegalDocuments.PRIVACY_POLICY,
            onDismiss = { showPrivacy = false }
        )
    }
}

@Composable
fun GoogleSignInButton(
    onClick: () -> Unit,
    isLoading: Boolean
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(28.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp
        ),
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = AppleTrackerColors.PrimaryGreen
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Google logo (simulated with icon)
                Icon(
                    Icons.Default.Google,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Continue with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun LegalDocumentDialog(
    title: String,
    content: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                item {
                    Text(
                        content,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// Tree Sharing Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeSharingScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Shared With Me", "My Shares")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tree Sharing", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("share_tree") }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Share Tree")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> SharedWithMeTab()
                1 -> MySharesTab()
            }
        }
    }
}

@Composable
fun SharedWithMeTab() {
    val sharedTrees = remember { AuthManager.getSharedWithMe() }

    if (sharedTrees.isEmpty()) {
        EmptyStateMessage(
            icon = Icons.Default.Share,
            message = "No trees shared with you yet",
            subtitle = "When others share their trees, they'll appear here"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sharedTrees) { tree ->
                SharedTreeCard(tree)
            }
        }
    }
}

@Composable
fun MySharesTab() {
    val myShares = remember { AuthManager.getSharedByMe() }

    if (myShares.isEmpty()) {
        EmptyStateMessage(
            icon = Icons.Default.Share,
            message = "You haven't shared any trees yet",
            subtitle = "Share your progress with friends and family"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(myShares) { share ->
                MyShareCard(share) {
                    AuthManager.revokeShare(share.id) {}
                }
            }
        }
    }
}

@Composable
fun SharedTreeCard(tree: SharedTree) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientGreen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(AppleTrackerColors.GradientGreen)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🌳", fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tree.treeName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "by ${tree.ownerName}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    tree.variety,
                    fontSize = 12.sp,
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

@Composable
fun MyShareCard(share: TreeShare, onRevoke: () -> Unit) {
    var showRevokeDialog by remember { mutableStateOf(false) }

    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientPurple
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Shared with:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        share.sharedWithEmail,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "Shared ${share.sharedAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showRevokeDialog = true }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Revoke",
                        tint = Color(0xFFE74C3C)
                    )
                }
            }

            if (share.message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "\"${share.message}\"",
                    fontSize = 13.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PermissionChip("View", share.permissions.canView)
                PermissionChip("Comment", share.permissions.canComment)
                PermissionChip("Edit", share.permissions.canEdit)
            }
        }
    }

    if (showRevokeDialog) {
        AlertDialog(
            onDismissRequest = { showRevokeDialog = false },
            title = { Text("Revoke Access?") },
            text = { Text("${share.sharedWithEmail} will no longer be able to view this tree.") },
            confirmButton = {
                Button(
                    onClick = {
                        onRevoke()
                        showRevokeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE74C3C)
                    )
                ) {
                    Text("Revoke")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevokeDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun PermissionChip(label: String, enabled: Boolean) {
    Box(
        modifier = Modifier
            .background(
                if (enabled) AppleTrackerColors.PrimaryGreen.copy(alpha = 0.2f)
                else Color.Gray.copy(alpha = 0.1f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) AppleTrackerColors.PrimaryGreen else Color.Gray
        )
    }
}

// Share Tree Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareTreeDialog(
    onDismiss: () -> Unit,
    onShare: (String, SharePermissions, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var canView by remember { mutableStateOf(true) }
    var canComment by remember { mutableStateOf(false) }
    var canEdit by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var searchResult by remember { mutableStateOf<User?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Share Tree", fontWeight = FontWeight.Bold)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            searchResult = null
                        },
                        label = { Text("Email Address") },
                        placeholder = { Text("friend@example.com") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    isSearching = true
                                    searchResult = AuthManager.searchUserByEmail(email)
                                    isSearching = false
                                }
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                        }
                    )
                }

                if (searchResult != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = AppleTrackerColors.PrimaryGreen.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = AppleTrackerColors.PrimaryGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        "User found!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        searchResult!!.displayName,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else if (isSearching) {
                    item {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }

                item {
                    Text(
                        "Permissions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = canView,
                            onCheckedChange = { canView = it },
                            enabled = false // Always true
                        )
                        Text("Can View", fontSize = 14.sp)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = canComment,
                            onCheckedChange = { canComment = it }
                        )
                        Text("Can Comment", fontSize = 14.sp)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = canEdit,
                            onCheckedChange = { canEdit = it }
                        )
                        Text("Can Edit", fontSize = 14.sp)
                    }
                }

                item {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message (Optional)") },
                        placeholder = { Text("Check out my tree!") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val permissions = SharePermissions(
                        canView = canView,
                        canComment = canComment,
                        canEdit = canEdit
                    )
                    onShare(email, permissions, message)
                },
                enabled = email.isNotBlank() && searchResult != null
            ) {
                Text("Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Promo Code Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoCodeScreen(navController: NavController) {
    var promoCode by remember { mutableStateOf("") }
    var isValidating by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }
    val redeemedPromos = remember { AuthManager.getRedeemedPromos() }
    val availableCodes = remember(com.example.appletracker.admin.PromoCodeManager.promoCodes) {
        com.example.appletracker.admin.PromoCodeManager.getActivePromoCodes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Promo Codes", fontWeight = FontWeight.Bold) },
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
                AnimatedGradientCard(
                    modifier = Modifier.fillMaxWidth(),
                    gradient = AppleTrackerColors.GradientGold
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalOffer,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Enter Promo Code",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Unlock premium features, discounts, and free trials",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = {
                        promoCode = it.uppercase()
                        validationMessage = null
                    },
                    label = { Text("Promo Code") },
                    placeholder = { Text("ENTER CODE HERE") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        if (isValidating) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                )
            }

            if (validationMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSuccess)
                                AppleTrackerColors.HealthExcellent.copy(alpha = 0.1f)
                            else
                                AppleTrackerColors.HealthCritical.copy(alpha = 0.1f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (isSuccess) AppleTrackerColors.HealthExcellent else AppleTrackerColors.HealthCritical
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                validationMessage!!,
                                fontSize = 14.sp,
                                color = if (isSuccess) AppleTrackerColors.HealthExcellent else AppleTrackerColors.HealthCritical
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        isValidating = true
                        AuthManager.redeemPromoCode(
                            code = promoCode,
                            onSuccess = { promo ->
                                isSuccess = true
                                validationMessage = "Promo code applied successfully!"
                                promoCode = ""
                                isValidating = false
                            },
                            onError = { error ->
                                isSuccess = false
                                validationMessage = error
                                isValidating = false
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = promoCode.isNotBlank() && !isValidating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppleTrackerColors.PrimaryGreen
                    )
                ) {
                    Text("Redeem Code", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (redeemedPromos.isNotEmpty()) {
                item {
                    PremiumSectionHeader(
                        text = "Redeemed Codes",
                        gradient = AppleTrackerColors.GradientGold
                    )
                }

                items(redeemedPromos) { redemption ->
                    RedeemedPromoCard(redemption)
                }
            }

            if (availableCodes.isNotEmpty()) {
                item {
                    PremiumSectionHeader(
                        text = "Available Promo Codes",
                        gradient = AppleTrackerColors.GradientPurple
                    )
                }

                items(availableCodes.take(5)) { promo ->
                    AvailablePromoCard(promo)
                }

                if (availableCodes.size > 5) {
                    item {
                        Text(
                            "...and ${availableCodes.size - 5} more",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AvailablePromoCard(promo: com.example.appletracker.auth.PromoCode) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientPurple
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocalOffer,
                contentDescription = null,
                tint = AppleTrackerColors.AccentPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    promo.code,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                Text(
                    when (promo.type) {
                        com.example.appletracker.auth.PromoType.DISCOUNT -> "${promo.discountPercent}% discount"
                        com.example.appletracker.auth.PromoType.FREE_TRIAL -> "${promo.durationDays} days free trial"
                        com.example.appletracker.auth.PromoType.PREMIUM_UPGRADE -> "Premium upgrade"
                        com.example.appletracker.auth.PromoType.FEATURE_UNLOCK -> "Feature unlock"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (promo.expiresAt != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Expires",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        promo.expiresAt.format(DateTimeFormatter.ofPattern("MMM dd")),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RedeemedPromoCard(redemption: PromoRedemption) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth(),
        gradient = AppleTrackerColors.GradientGreen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = AppleTrackerColors.PrimaryGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    redemption.promoCode,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    redemption.benefit,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Redeemed ${redemption.redeemedAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PromoCodeHint(code: String, benefit: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocalOffer,
                contentDescription = null,
                tint = AppleTrackerColors.AccentGold,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    code,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                Text(
                    benefit,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyStateMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            message,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            subtitle,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}