package com.example.appletracker.ui.admin

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appletracker.admin.*
import com.example.appletracker.auth.PromoCode
import com.example.appletracker.auth.PromoType
import com.example.appletracker.SubscriptionTier
import com.example.appletracker.ui.theme.AppleTrackerColors
import com.example.appletracker.ui.components.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoAdminScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(PromoFilter.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showStatsDialog by remember { mutableStateOf(false) }
    var selectedPromo by remember { mutableStateOf<PromoCode?>(null) }

    val allPromos = remember(PromoCodeManager.promoCodes) {
        PromoCodeManager.getAllPromoCodes()
    }

    val filteredPromos = remember(searchQuery, selectedFilter, allPromos) {
        val searched = if (searchQuery.isBlank()) {
            allPromos
        } else {
            PromoCodeManager.searchPromoCodes(searchQuery)
        }

        when (selectedFilter) {
            PromoFilter.ALL -> searched
            PromoFilter.ACTIVE -> searched.filter { it.isActive }
            PromoFilter.INACTIVE -> searched.filter { !it.isActive }
            PromoFilter.EXPIRED -> searched.filter { promo ->
                promo.expiresAt != null && LocalDateTime.now().isAfter(promo.expiresAt)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Promo Code Manager", fontWeight = FontWeight.Bold)
                        Text(
                            "${filteredPromos.size} codes",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showStatsDialog = true }) {
                        Icon(Icons.Default.BarChart, contentDescription = "Statistics")
                    }
                    IconButton(onClick = {
                        val csv = PromoCodeManager.exportPromoCodesAsCSV()
                        // In production: Save or share CSV file
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Export")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        floatingActionButton = {
            PremiumFAB(
                icon = Icons.Default.Add,
                text = "New Code",
                gradient = AppleTrackerColors.GradientGold,
                onClick = { showCreateDialog = true }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search and filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AppleTrackerColors.PrimaryGreen.copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search promo codes...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PromoFilter.values().forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Promo code list
            if (filteredPromos.isEmpty()) {
                EmptyPromoState(selectedFilter)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, bottom = 100.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPromos, key = { it.code }) { promo ->
                        PromoCodeAdminCard(
                            promo = promo,
                            onEdit = { selectedPromo = promo },
                            onToggle = {
                                PromoCodeManager.togglePromoCodeStatus(promo.code) {}
                            },
                            onDelete = {
                                PromoCodeManager.deletePromoCode(promo.code) {}
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePromoDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { showCreateDialog = false }
        )
    }

    if (showStatsDialog) {
        PromoStatisticsDialog(
            onDismiss = { showStatsDialog = false }
        )
    }

    selectedPromo?.let { promo ->
        EditPromoDialog(
            promo = promo,
            onDismiss = { selectedPromo = null },
            onUpdate = { selectedPromo = null }
        )
    }
}

@Composable
fun PromoCodeAdminCard(
    promo: PromoCode,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val isExpired = promo.expiresAt != null && LocalDateTime.now().isAfter(promo.expiresAt)
    val usagePercent = if (promo.maxUses != null) {
        (promo.currentUses.toFloat() / promo.maxUses * 100).toInt()
    } else 0

    GlassmorphicCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize(),
        gradient = when {
            !promo.isActive -> listOf(Color.Gray, Color.DarkGray)
            isExpired -> listOf(Color(0xFFE74C3C), Color(0xFFC0392B))
            else -> AppleTrackerColors.GradientGold
        }
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            promo.code,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PromoTypeBadge(promo.type)
                        if (!promo.isActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            PremiumBadge("DISABLED", listOf(Color.Gray, Color.DarkGray))
                        }
                        if (isExpired) {
                            Spacer(modifier = Modifier.width(4.dp))
                            PremiumBadge("EXPIRED", listOf(Color(0xFFE74C3C), Color(0xFFC0392B)))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        when (promo.type) {
                            PromoType.DISCOUNT -> "${promo.discountPercent}% discount"
                            PromoType.FREE_TRIAL -> "${promo.durationDays} days ${promo.subscriptionTier?.displayName}"
                            PromoType.PREMIUM_UPGRADE -> "${promo.subscriptionTier?.displayName} upgrade"
                            PromoType.FEATURE_UNLOCK -> "Feature unlock"
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.People,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "${promo.currentUses}${if (promo.maxUses != null) "/${promo.maxUses}" else ""}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (promo.expiresAt != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    promo.expiresAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            // Usage progress bar
            if (promo.maxUses != null && promo.maxUses > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Usage",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "$usagePercent%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                usagePercent >= 90 -> Color(0xFFE74C3C)
                                usagePercent >= 70 -> Color(0xFFFF9800)
                                else -> Color(0xFF4CAF50)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = promo.currentUses.toFloat() / promo.maxUses,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = when {
                            usagePercent >= 90 -> Color(0xFFE74C3C)
                            usagePercent >= 70 -> Color(0xFFFF9800)
                            else -> Color(0xFF4CAF50)
                        }
                    )
                }
            }

            // Expanded actions
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onToggle,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (promo.isActive) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (promo.isActive) "Disable" else "Enable", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFE74C3C)
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 13.sp)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFE74C3C),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Delete Promo Code?", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Are you sure you want to delete \"${promo.code}\"?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "This action cannot be undone.",
                        fontSize = 13.sp,
                        color = Color(0xFFE74C3C),
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE74C3C)
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun PromoTypeBadge(type: PromoType) {
    val (color, text) = when (type) {
        PromoType.DISCOUNT -> AppleTrackerColors.AccentOrange to "DISCOUNT"
        PromoType.FREE_TRIAL -> AppleTrackerColors.AccentBlue to "TRIAL"
        PromoType.PREMIUM_UPGRADE -> AppleTrackerColors.AccentGold to "PREMIUM"
        PromoType.FEATURE_UNLOCK -> AppleTrackerColors.AccentPurple to "UNLOCK"
    }

    PremiumBadge(text, listOf(color, color.copy(alpha = 0.7f)))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePromoDialog(
    onDismiss: () -> Unit,
    onCreate: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(PromoType.DISCOUNT) }
    var discountPercent by remember { mutableStateOf("25") }
    var subscriptionTier by remember { mutableStateOf(SubscriptionTier.MONTHLY) }
    var durationDays by remember { mutableStateOf("14") }
    var maxUses by remember { mutableStateOf("") }
    var expiryDays by remember { mutableStateOf("90") }
    var isActive by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showTemplates by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create Promo Code", fontWeight = FontWeight.Bold)
                IconButton(onClick = { showTemplates = !showTemplates }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Templates")
                }
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (showTemplates) {
                    item {
                        TemplateSelector(
                            onTemplateSelected = { template ->
                                code = template.suggestedCode
                                type = template.type
                                discountPercent = template.discountPercent.toString()
                                subscriptionTier = template.subscriptionTier ?: SubscriptionTier.MONTHLY
                                durationDays = template.durationDays?.toString() ?: "14"
                                maxUses = template.maxUses?.toString() ?: ""
                                expiryDays = template.expiryDays?.toString() ?: "90"
                                showTemplates = false
                            }
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = code,
                        onValueChange = {
                            code = it.uppercase()
                            errorMessage = null
                        },
                        label = { Text("Promo Code") },
                        placeholder = { Text("SUMMER2024") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters
                        ),
                        isError = errorMessage != null
                    )
                }

                if (errorMessage != null) {
                    item {
                        Text(
                            errorMessage!!,
                            fontSize = 12.sp,
                            color = Color(0xFFE74C3C)
                        )
                    }
                }

                item {
                    Text("Type", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PromoType.values().forEach { promoType ->
                            FilterChip(
                                selected = type == promoType,
                                onClick = { type = promoType },
                                label = {
                                    Text(
                                        promoType.name.replace("_", " "),
                                        fontSize = 11.sp
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                when (type) {
                    PromoType.DISCOUNT -> {
                        item {
                            OutlinedTextField(
                                value = discountPercent,
                                onValueChange = { discountPercent = it.filter { c -> c.isDigit() } },
                                label = { Text("Discount %") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                    PromoType.FREE_TRIAL, PromoType.PREMIUM_UPGRADE -> {
                        item {
                            Text("Subscription Tier", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(SubscriptionTier.WEEKLY, SubscriptionTier.MONTHLY, SubscriptionTier.YEARLY).forEach { tier ->
                                    FilterChip(
                                        selected = subscriptionTier == tier,
                                        onClick = { subscriptionTier = tier },
                                        label = { Text(tier.displayName, fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (type == PromoType.FREE_TRIAL) {
                            item {
                                OutlinedTextField(
                                    value = durationDays,
                                    onValueChange = { durationDays = it.filter { c -> c.isDigit() } },
                                    label = { Text("Trial Duration (days)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }
                    }
                    PromoType.FEATURE_UNLOCK -> {
                        // No additional fields
                    }
                }

                item {
                    OutlinedTextField(
                        value = maxUses,
                        onValueChange = { maxUses = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Uses (leave empty for unlimited)") },
                        placeholder = { Text("1000") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = expiryDays,
                        onValueChange = { expiryDays = it.filter { c -> c.isDigit() } },
                        label = { Text("Expires In (days)") },
                        placeholder = { Text("90") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isActive,
                            onCheckedChange = { isActive = it }
                        )
                        Text("Active immediately", fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    PromoCodeManager.createPromoCode(
                        code = code,
                        type = type,
                        discountPercent = discountPercent.toIntOrNull() ?: 0,
                        subscriptionTier = if (type != PromoType.DISCOUNT) subscriptionTier else null,
                        durationDays = if (type == PromoType.FREE_TRIAL) durationDays.toIntOrNull() else null,
                        maxUses = maxUses.toIntOrNull(),
                        expiresAt = if (expiryDays.isNotBlank()) {
                            LocalDateTime.now().plusDays(expiryDays.toLong())
                        } else null,
                        isActive = isActive,
                        onSuccess = onCreate,
                        onError = { errorMessage = it }
                    )
                },
                enabled = code.isNotBlank()
            ) {
                Text("Create")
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
fun TemplateSelector(onTemplateSelected: (PromoTemplate) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Quick Templates", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        listOf(
            "Welcome Trial" to PromoTemplates.welcomeTrialTemplate(),
            "Seasonal 25%" to PromoTemplates.seasonalDiscountTemplate(25),
            "Flash Sale" to PromoTemplates.flashSaleTemplate()
        ).forEach { (name, template) ->
            OutlinedButton(
                onClick = { onTemplateSelected(template) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(name, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun EditPromoDialog(
    promo: PromoCode,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit
) {
    var maxUses by remember { mutableStateOf(promo.maxUses?.toString() ?: "") }
    var expiryDays by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${promo.code}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = maxUses,
                    onValueChange = { maxUses = it.filter { c -> c.isDigit() } },
                    label = { Text("Max Uses") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = expiryDays,
                    onValueChange = { expiryDays = it.filter { c -> c.isDigit() } },
                    label = { Text("Extend Expiry (days)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    PromoCodeManager.updatePromoCode(
                        code = promo.code,
                        maxUses = maxUses.toIntOrNull(),
                        onSuccess = onUpdate
                    )
                    if (expiryDays.isNotBlank()) {
                        PromoCodeManager.extendPromoCodeExpiration(
                            code = promo.code,
                            additionalDays = expiryDays.toInt(),
                            onSuccess = onUpdate
                        )
                    }
                }
            ) {
                Text("Update")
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
fun PromoStatisticsDialog(onDismiss: () -> Unit) {
    val stats = PromoCodeManager.getPromoStatistics()

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(48.dp))
        },
        title = { Text("Promo Code Statistics", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    StatRow("Total Codes", stats.totalCodes.toString())
                    StatRow("Active", stats.activeCodes.toString(), Color(0xFF4CAF50))
                    StatRow("Inactive", stats.inactiveCodes.toString(), Color.Gray)
                    StatRow("Expired", stats.expiredCodes.toString(), Color(0xFFE74C3C))
                    StatRow("Total Redemptions", stats.totalRedemptions.toString(), AppleTrackerColors.AccentGold)
                }

                item {
                    Divider()
                }

                item {
                    Text("By Type", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    StatRow("Discount Codes", stats.discountCodes.toString())
                    StatRow("Trial Codes", stats.trialCodes.toString())
                    StatRow("Premium Codes", stats.premiumCodes.toString())
                    StatRow("Feature Unlock", stats.featureUnlockCodes.toString())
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

@Composable
fun StatRow(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun EmptyPromoState(filter: PromoFilter) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.LocalOffer,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            when (filter) {
                PromoFilter.ALL -> "No promo codes yet"
                PromoFilter.ACTIVE -> "No active promo codes"
                PromoFilter.INACTIVE -> "No inactive promo codes"
                PromoFilter.EXPIRED -> "No expired promo codes"
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Tap the '+' button to create your first promo code",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

enum class PromoFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    EXPIRED("Expired")
}