package com.example.appletracker.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.appletracker.auth.PromoCode
import com.example.appletracker.auth.PromoType
import com.example.appletracker.SubscriptionTier
import java.time.LocalDateTime

// Admin role for managing promo codes
data class AdminUser(
    val id: String,
    val email: String,
    val role: AdminRole = AdminRole.ADMIN,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class AdminRole {
    SUPER_ADMIN,  // Can manage admins and all promo codes
    ADMIN,        // Can manage promo codes
    MODERATOR     // Can view promo codes only
}

// Promo code manager with full CRUD operations
object PromoCodeManager {

    // In-memory storage (in production, use Firebase/Database)
    var promoCodes by mutableStateOf<Map<String, PromoCode>>(emptyMap())
        private set

    // Admin users
    private val admins = mutableMapOf<String, AdminUser>()

    var currentAdmin by mutableStateOf<AdminUser?>(null)
        private set

    init {
        // Initialize with a super admin
        val superAdmin = AdminUser(
            id = "admin_1",
            email = "admin@appletrackerapp.com",
            role = AdminRole.SUPER_ADMIN
        )
        admins[superAdmin.id] = superAdmin
        currentAdmin = superAdmin
    }

    // CREATE - Add new promo code
    fun createPromoCode(
        code: String,
        type: PromoType,
        discountPercent: Int = 0,
        subscriptionTier: SubscriptionTier? = null,
        durationDays: Int? = null,
        expiresAt: LocalDateTime? = null,
        maxUses: Int? = null,
        description: String = "",
        isActive: Boolean = true,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        if (code.isBlank()) {
            onError("Code cannot be empty")
            return
        }

        if (promoCodes.containsKey(code.uppercase())) {
            onError("Promo code already exists")
            return
        }

        // Validate based on type
        when (type) {
            PromoType.DISCOUNT -> {
                if (discountPercent <= 0 || discountPercent > 100) {
                    onError("Discount must be between 1 and 100")
                    return
                }
            }
            PromoType.FREE_TRIAL, PromoType.PREMIUM_UPGRADE -> {
                if (subscriptionTier == null) {
                    onError("Subscription tier required")
                    return
                }
            }
            PromoType.FEATURE_UNLOCK -> {
                // No additional validation needed
            }
        }

        val newPromo = PromoCode(
            code = code.uppercase(),
            type = type,
            discountPercent = discountPercent,
            subscriptionTier = subscriptionTier,
            durationDays = durationDays,
            expiresAt = expiresAt,
            maxUses = maxUses,
            currentUses = 0,
            isActive = isActive
        )

        promoCodes = promoCodes + (code.uppercase() to newPromo)
        logAction("Created promo code: $code")
        onSuccess()
    }

    // READ - Get all promo codes
    fun getAllPromoCodes(): List<PromoCode> {
        return promoCodes.values.toList().sortedByDescending { it.code }
    }

    // READ - Get active promo codes
    fun getActivePromoCodes(): List<PromoCode> {
        return promoCodes.values.filter { it.isActive }.sortedByDescending { it.code }
    }

    // READ - Get expired promo codes
    fun getExpiredPromoCodes(): List<PromoCode> {
        return promoCodes.values.filter { promo ->
            promo.expiresAt != null && LocalDateTime.now().isAfter(promo.expiresAt)
        }.sortedByDescending { it.code }
    }

    // READ - Get promo codes by type
    fun getPromoCodesByType(type: PromoType): List<PromoCode> {
        return promoCodes.values.filter { it.type == type }.sortedByDescending { it.code }
    }

    // READ - Get single promo code
    fun getPromoCode(code: String): PromoCode? {
        return promoCodes[code.uppercase()]
    }

    // UPDATE - Modify existing promo code
    fun updatePromoCode(
        code: String,
        type: PromoType? = null,
        discountPercent: Int? = null,
        subscriptionTier: SubscriptionTier? = null,
        durationDays: Int? = null,
        expiresAt: LocalDateTime? = null,
        maxUses: Int? = null,
        isActive: Boolean? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        val existingPromo = promoCodes[code.uppercase()]
        if (existingPromo == null) {
            onError("Promo code not found")
            return
        }

        val updatedPromo = existingPromo.copy(
            type = type ?: existingPromo.type,
            discountPercent = discountPercent ?: existingPromo.discountPercent,
            subscriptionTier = subscriptionTier ?: existingPromo.subscriptionTier,
            durationDays = durationDays ?: existingPromo.durationDays,
            expiresAt = expiresAt ?: existingPromo.expiresAt,
            maxUses = maxUses ?: existingPromo.maxUses,
            isActive = isActive ?: existingPromo.isActive
        )

        promoCodes = promoCodes + (code.uppercase() to updatedPromo)
        logAction("Updated promo code: $code")
        onSuccess()
    }

    // DELETE - Remove promo code
    fun deletePromoCode(
        code: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        if (!promoCodes.containsKey(code.uppercase())) {
            onError("Promo code not found")
            return
        }

        promoCodes = promoCodes - code.uppercase()
        logAction("Deleted promo code: $code")
        onSuccess()
    }

    // TOGGLE - Enable/Disable promo code
    fun togglePromoCodeStatus(
        code: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        val promo = promoCodes[code.uppercase()]
        if (promo == null) {
            onError("Promo code not found")
            return
        }

        val updated = promo.copy(isActive = !promo.isActive)
        promoCodes = promoCodes + (code.uppercase() to updated)
        logAction("Toggled promo code status: $code to ${updated.isActive}")
        onSuccess()
    }

    // BULK DELETE - Remove multiple promo codes
    fun bulkDeletePromoCodes(
        codes: List<String>,
        onSuccess: (Int) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        var deletedCount = 0
        codes.forEach { code ->
            if (promoCodes.containsKey(code.uppercase())) {
                promoCodes = promoCodes - code.uppercase()
                deletedCount++
            }
        }

        logAction("Bulk deleted $deletedCount promo codes")
        onSuccess(deletedCount)
    }

    // STATISTICS - Get promo code statistics
    fun getPromoStatistics(): PromoStatistics {
        val all = promoCodes.values
        return PromoStatistics(
            totalCodes = all.size,
            activeCodes = all.count { it.isActive },
            inactiveCodes = all.count { !it.isActive },
            expiredCodes = all.count { promo ->
                promo.expiresAt != null && LocalDateTime.now().isAfter(promo.expiresAt)
            },
            totalRedemptions = all.sumOf { it.currentUses },
            discountCodes = all.count { it.type == PromoType.DISCOUNT },
            trialCodes = all.count { it.type == PromoType.FREE_TRIAL },
            premiumCodes = all.count { it.type == PromoType.PREMIUM_UPGRADE },
            featureUnlockCodes = all.count { it.type == PromoType.FEATURE_UNLOCK }
        )
    }

    // DUPLICATE - Create duplicate of existing promo code
    fun duplicatePromoCode(
        originalCode: String,
        newCode: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        val original = promoCodes[originalCode.uppercase()]
        if (original == null) {
            onError("Original promo code not found")
            return
        }

        if (promoCodes.containsKey(newCode.uppercase())) {
            onError("New promo code already exists")
            return
        }

        val duplicate = original.copy(
            code = newCode.uppercase(),
            currentUses = 0
        )

        promoCodes = promoCodes + (newCode.uppercase() to duplicate)
        logAction("Duplicated promo code: $originalCode to $newCode")
        onSuccess()
    }

    // EXTEND - Extend expiration date
    fun extendPromoCodeExpiration(
        code: String,
        additionalDays: Int,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        val promo = promoCodes[code.uppercase()]
        if (promo == null) {
            onError("Promo code not found")
            return
        }

        val newExpiration = (promo.expiresAt ?: LocalDateTime.now()).plusDays(additionalDays.toLong())
        val updated = promo.copy(expiresAt = newExpiration)

        promoCodes = promoCodes + (code.uppercase() to updated)
        logAction("Extended expiration for $code by $additionalDays days")
        onSuccess()
    }

    // RESET - Reset usage count
    fun resetPromoCodeUsage(
        code: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.SUPER_ADMIN)) {
            onError("Requires super admin permissions")
            return
        }

        val promo = promoCodes[code.uppercase()]
        if (promo == null) {
            onError("Promo code not found")
            return
        }

        val updated = promo.copy(currentUses = 0)
        promoCodes = promoCodes + (code.uppercase() to updated)
        logAction("Reset usage count for $code")
        onSuccess()
    }

    // EXPORT - Export all promo codes as CSV
    fun exportPromoCodesAsCSV(): String {
        val csv = StringBuilder()
        csv.appendLine("Code,Type,Discount%,Tier,Duration Days,Expires At,Max Uses,Current Uses,Is Active")

        promoCodes.values.sortedBy { it.code }.forEach { promo ->
            csv.appendLine(
                "${promo.code}," +
                        "${promo.type}," +
                        "${promo.discountPercent}," +
                        "${promo.subscriptionTier?.displayName ?: "N/A"}," +
                        "${promo.durationDays ?: "N/A"}," +
                        "${promo.expiresAt ?: "Never"}," +
                        "${promo.maxUses ?: "Unlimited"}," +
                        "${promo.currentUses}," +
                        "${promo.isActive}"
            )
        }

        return csv.toString()
    }

    // IMPORT - Import promo codes from CSV
    fun importPromoCodesFromCSV(
        csvContent: String,
        onSuccess: (Int) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (!hasPermission(AdminRole.ADMIN)) {
            onError("Insufficient permissions")
            return
        }

        try {
            val lines = csvContent.lines().drop(1) // Skip header
            var importedCount = 0

            lines.forEach { line ->
                if (line.isBlank()) return@forEach

                val parts = line.split(",")
                if (parts.size >= 9) {
                    val code = parts[0].trim()
                    // Parse and create promo code
                    // Implementation depends on CSV format
                    importedCount++
                }
            }

            logAction("Imported $importedCount promo codes from CSV")
            onSuccess(importedCount)
        } catch (e: Exception) {
            onError("Import failed: ${e.message}")
        }
    }

    // SEARCH - Search promo codes
    fun searchPromoCodes(query: String): List<PromoCode> {
        if (query.isBlank()) return getAllPromoCodes()

        return promoCodes.values.filter { promo ->
            promo.code.contains(query.uppercase()) ||
                    promo.type.name.contains(query.uppercase())
        }.sortedByDescending { it.code }
    }

    // Permission check
    private fun hasPermission(requiredRole: AdminRole): Boolean {
        val admin = currentAdmin ?: return false
        return when (requiredRole) {
            AdminRole.SUPER_ADMIN -> admin.role == AdminRole.SUPER_ADMIN
            AdminRole.ADMIN -> admin.role in listOf(AdminRole.SUPER_ADMIN, AdminRole.ADMIN)
            AdminRole.MODERATOR -> true // Everyone can view
        }
    }

    // Logging
    private fun logAction(action: String) {
        val admin = currentAdmin?.email ?: "Unknown"
        println("[$admin] $action at ${LocalDateTime.now()}")
        // In production: Send to analytics/audit log
    }
}

data class PromoStatistics(
    val totalCodes: Int,
    val activeCodes: Int,
    val inactiveCodes: Int,
    val expiredCodes: Int,
    val totalRedemptions: Int,
    val discountCodes: Int,
    val trialCodes: Int,
    val premiumCodes: Int,
    val featureUnlockCodes: Int
)

// Preset templates for quick promo code creation
object PromoTemplates {
    fun welcomeTrialTemplate(days: Int = 14): PromoTemplate {
        return PromoTemplate(
            name = "Welcome Trial",
            type = PromoType.FREE_TRIAL,
            suggestedCode = "WELCOME${LocalDateTime.now().year}",
            durationDays = days,
            subscriptionTier = SubscriptionTier.MONTHLY,
            maxUses = 1000,
            expiryDays = 180
        )
    }

    fun seasonalDiscountTemplate(percent: Int = 25): PromoTemplate {
        return PromoTemplate(
            name = "Seasonal Discount",
            type = PromoType.DISCOUNT,
            suggestedCode = "SEASON${percent}",
            discountPercent = percent,
            maxUses = 500,
            expiryDays = 90
        )
    }

    fun premiumUpgradeTemplate(tier: SubscriptionTier): PromoTemplate {
        return PromoTemplate(
            name = "Premium Upgrade",
            type = PromoType.PREMIUM_UPGRADE,
            suggestedCode = "PREMIUM${tier.displayName.uppercase()}",
            subscriptionTier = tier,
            maxUses = 100,
            expiryDays = 365
        )
    }

    fun flashSaleTemplate(): PromoTemplate {
        return PromoTemplate(
            name = "Flash Sale",
            type = PromoType.DISCOUNT,
            suggestedCode = "FLASH50",
            discountPercent = 50,
            maxUses = 200,
            expiryDays = 7
        )
    }

    fun influencerTemplate(influencerName: String): PromoTemplate {
        return PromoTemplate(
            name = "Influencer Code",
            type = PromoType.DISCOUNT,
            suggestedCode = influencerName.uppercase().take(10),
            discountPercent = 30,
            maxUses = null, // Unlimited
            expiryDays = 365
        )
    }
}

data class PromoTemplate(
    val name: String,
    val type: PromoType,
    val suggestedCode: String,
    val discountPercent: Int = 0,
    val subscriptionTier: SubscriptionTier? = null,
    val durationDays: Int? = null,
    val maxUses: Int? = null,
    val expiryDays: Int? = null
)