package com.example.appletracker.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDateTime

// User Data Models
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val lastLoginAt: LocalDateTime = LocalDateTime.now(),
    val isPremium: Boolean = false,
    val cloakMode: Boolean = false,
    val privacySettings: PrivacySettings = PrivacySettings(),
    val preferences: UserPreferences = UserPreferences()
)

data class PrivacySettings(
    val shareTreeProgress: Boolean = true,
    val allowSearch: Boolean = true,
    val showEmail: Boolean = false,
    val sharePhotos: Boolean = true,
    val shareGrowthData: Boolean = true
)

data class UserPreferences(
    val notifications: Boolean = true,
    val darkMode: Boolean = false,
    val measurementUnit: String = "metric", // metric or imperial
    val language: String = "en"
)

data class SharedTree(
    val treeId: String,
    val ownerId: String,
    val ownerName: String,
    val ownerEmail: String,
    val treeName: String,
    val variety: String,
    val sharedAt: LocalDateTime,
    val permissions: SharePermissions
)

data class SharePermissions(
    val canView: Boolean = true,
    val canComment: Boolean = false,
    val canEdit: Boolean = false
)

data class TreeShare(
    val id: String,
    val treeId: String,
    val sharedWithUserId: String,
    val sharedWithEmail: String,
    val permissions: SharePermissions,
    val sharedAt: LocalDateTime,
    val message: String = ""
)

data class PromoCode(
    val code: String,
    val type: PromoType,
    val discountPercent: Int = 0,
    val subscriptionTier: SubscriptionTier? = null,
    val durationDays: Int? = null,
    val expiresAt: LocalDateTime? = null,
    val maxUses: Int? = null,
    val currentUses: Int = 0,
    val isActive: Boolean = true
)

enum class PromoType {
    DISCOUNT,           // Percentage discount
    FREE_TRIAL,         // Free trial period
    PREMIUM_UPGRADE,    // Direct premium tier
    FEATURE_UNLOCK      // Unlock specific feature
}

data class PromoRedemption(
    val userId: String,
    val promoCode: String,
    val redeemedAt: LocalDateTime,
    val benefit: String
)

// Authentication Manager
object AuthManager {
    var currentUser by mutableStateOf<User?>(null)
        private set

    var authState by mutableStateOf(AuthState.UNAUTHENTICATED)
        private set

    // Simulated user database (in production, this would be Firebase/Backend)
    private val users = mutableMapOf<String, User>()

    // Shared trees database
    private val sharedTrees = mutableMapOf<String, MutableList<TreeShare>>()

    // Promo codes database
    private val promoCodes = mutableMapOf<String, PromoCode>()

    // Redeemed promos tracking
    private val redeemedPromos = mutableMapOf<String, MutableList<PromoRedemption>>()

    init {
        // Initialize empty - no preloaded codes
        // Codes will be managed through the admin interface
    }

    private fun initializePromoCodes() {
        // No preloaded codes - admin will create them
        // This method is kept for future initialization if needed
    }

    // Google Sign-In Simulation (In production, use Firebase Auth)
    fun signInWithGoogle(
        idToken: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        authState = AuthState.LOADING

        // Simulate API call delay
        try {
            // In production: Verify token with Google and get user info
            // For demo purposes, we'll simulate a successful sign-in
            val mockUser = User(
                id = "user_${System.currentTimeMillis()}",
                email = "user@example.com",
                displayName = "Tree Grower",
                photoUrl = null,
                isPremium = false,
                cloakMode = false
            )

            users[mockUser.id] = mockUser
            currentUser = mockUser
            authState = AuthState.AUTHENTICATED

            onSuccess(mockUser)
        } catch (e: Exception) {
            authState = AuthState.ERROR
            onError(e.message ?: "Authentication failed")
        }
    }

    // Sign out
    fun signOut() {
        currentUser = null
        authState = AuthState.UNAUTHENTICATED
    }

    // Update user privacy settings
    fun updatePrivacySettings(settings: PrivacySettings) {
        currentUser?.let { user ->
            val updatedUser = user.copy(privacySettings = settings)
            currentUser = updatedUser
            users[user.id] = updatedUser
        }
    }

    // Toggle cloak mode
    fun toggleCloakMode() {
        currentUser?.let { user ->
            val updatedUser = user.copy(cloakMode = !user.cloakMode)
            currentUser = updatedUser
            users[user.id] = updatedUser
        }
    }

    // Search users by email
    fun searchUserByEmail(email: String): User? {
        return users.values.find { user ->
            user.email.equals(email, ignoreCase = true) &&
                    !user.cloakMode &&
                    user.privacySettings.allowSearch
        }
    }

    // Share tree with another user
    fun shareTree(
        treeId: String,
        recipientEmail: String,
        permissions: SharePermissions,
        message: String = "",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentUserId = currentUser?.id ?: run {
            onError("Not authenticated")
            return
        }

        // Check if recipient exists
        val recipient = searchUserByEmail(recipientEmail)
        if (recipient == null) {
            onError("User not found or has cloak mode enabled")
            return
        }

        // Create share
        val share = TreeShare(
            id = "share_${System.currentTimeMillis()}",
            treeId = treeId,
            sharedWithUserId = recipient.id,
            sharedWithEmail = recipientEmail,
            permissions = permissions,
            sharedAt = LocalDateTime.now(),
            message = message
        )

        // Add to shared trees
        val userShares = sharedTrees.getOrPut(currentUserId) { mutableListOf() }
        userShares.add(share)

        onSuccess()
    }

    // Get trees shared with current user
    fun getSharedWithMe(): List<SharedTree> {
        val userId = currentUser?.id ?: return emptyList()

        return sharedTrees.values.flatten()
            .filter { it.sharedWithUserId == userId }
            .map { share ->
                val owner = users[share.treeId.split("_").firstOrNull() ?: ""]
                SharedTree(
                    treeId = share.treeId,
                    ownerId = owner?.id ?: "",
                    ownerName = owner?.displayName ?: "Unknown",
                    ownerEmail = share.sharedWithEmail,
                    treeName = "Shared Tree", // Would fetch from tree data
                    variety = "Unknown",
                    sharedAt = share.sharedAt,
                    permissions = share.permissions
                )
            }
    }

    // Get trees I've shared
    fun getSharedByMe(): List<TreeShare> {
        val userId = currentUser?.id ?: return emptyList()
        return sharedTrees[userId] ?: emptyList()
    }

    // Revoke tree share
    fun revokeShare(shareId: String, onSuccess: () -> Unit) {
        val userId = currentUser?.id ?: return
        sharedTrees[userId]?.removeIf { it.id == shareId }
        onSuccess()
    }

    // Validate promo code
    fun validatePromoCode(code: String): PromoValidationResult {
        val promo = promoCodes[code.uppercase()]
            ?: return PromoValidationResult.Invalid("Promo code not found")

        if (!promo.isActive) {
            return PromoValidationResult.Invalid("Promo code is no longer active")
        }

        if (promo.expiresAt != null && LocalDateTime.now().isAfter(promo.expiresAt)) {
            return PromoValidationResult.Invalid("Promo code has expired")
        }

        if (promo.maxUses != null && promo.currentUses >= promo.maxUses) {
            return PromoValidationResult.Invalid("Promo code has reached maximum uses")
        }

        // Check if user already redeemed this code
        val userId = currentUser?.id ?: return PromoValidationResult.Invalid("Not authenticated")
        val userRedemptions = redeemedPromos[userId] ?: emptyList()
        if (userRedemptions.any { it.promoCode == code.uppercase() }) {
            return PromoValidationResult.Invalid("You have already used this promo code")
        }

        return PromoValidationResult.Valid(promo)
    }

    // Redeem promo code
    fun redeemPromoCode(
        code: String,
        onSuccess: (PromoCode) -> Unit,
        onError: (String) -> Unit
    ) {
        when (val result = validatePromoCode(code)) {
            is PromoValidationResult.Valid -> {
                val promo = result.promo
                val userId = currentUser?.id ?: run {
                    onError("Not authenticated")
                    return
                }

                // Record redemption
                val redemption = PromoRedemption(
                    userId = userId,
                    promoCode = code.uppercase(),
                    redeemedAt = LocalDateTime.now(),
                    benefit = when (promo.type) {
                        PromoType.DISCOUNT -> "${promo.discountPercent}% discount"
                        PromoType.FREE_TRIAL -> "${promo.durationDays} days free trial"
                        PromoType.PREMIUM_UPGRADE -> "Premium ${promo.subscriptionTier?.displayName}"
                        PromoType.FEATURE_UNLOCK -> "Feature unlocked"
                    }
                )

                val userRedemptions = redeemedPromos.getOrPut(userId) { mutableListOf() }
                userRedemptions.add(redemption)

                // Update promo usage count
                promoCodes[code.uppercase()] = promo.copy(currentUses = promo.currentUses + 1)

                // Apply benefits
                when (promo.type) {
                    PromoType.FREE_TRIAL, PromoType.PREMIUM_UPGRADE -> {
                        promo.subscriptionTier?.let { tier ->
                            TreeRepository.upgradeSubscription(tier)
                        }
                    }
                    PromoType.DISCOUNT -> {
                        // Store discount for next purchase
                    }
                    PromoType.FEATURE_UNLOCK -> {
                        // Unlock specific feature
                    }
                }

                onSuccess(promo)
            }
            is PromoValidationResult.Invalid -> {
                onError(result.reason)
            }
        }
    }

    // Get user's redeemed promos
    fun getRedeemedPromos(): List<PromoRedemption> {
        val userId = currentUser?.id ?: return emptyList()
        return redeemedPromos[userId] ?: emptyList()
    }

    // Accept terms of service
    fun acceptTerms(version: String) {
        currentUser?.let { user ->
            // In production, store acceptance record
            val updatedUser = user.copy(
                preferences = user.preferences // Add terms acceptance field
            )
            currentUser = updatedUser
            users[user.id] = updatedUser
        }
    }
}

enum class AuthState {
    LOADING,
    AUTHENTICATED,
    UNAUTHENTICATED,
    ERROR
}

sealed class PromoValidationResult {
    data class Valid(val promo: PromoCode) : PromoValidationResult()
    data class Invalid(val reason: String) : PromoValidationResult()
}

// Legal Documents
object LegalDocuments {

    const val TERMS_OF_SERVICE = """
Apple Tracker - Terms of Service

Last Updated: December 2024

1. ACCEPTANCE OF TERMS
By accessing or using Apple Tracker ("the App"), you agree to be bound by these Terms of Service. If you do not agree to these terms, please do not use the App.

2. DESCRIPTION OF SERVICE
Apple Tracker is a mobile application designed to help users track and manage the growth of apple trees. The service includes:
- Growth tracking and measurements
- Photo journaling
- Task management
- Health monitoring
- Educational resources
- Optional premium features

3. USER ACCOUNTS
3.1 You must provide accurate and complete information when creating an account
3.2 You are responsible for maintaining the security of your account credentials
3.3 You must be at least 13 years old to use this service
3.4 One person or legal entity may maintain no more than one free account
3.5 You are responsible for all activity under your account

4. PREMIUM SUBSCRIPTIONS
4.1 Premium features are available through paid subscriptions
4.2 Subscription fees are charged in advance on a recurring basis
4.3 Subscriptions automatically renew unless cancelled
4.4 Cancellations take effect at the end of the current billing period
4.5 Refunds are provided in accordance with applicable law
4.6 We reserve the right to modify subscription pricing with 30 days notice

5. PROMO CODES
5.1 Promo codes are subject to specific terms and expiration dates
5.2 Promo codes are non-transferable and have no cash value
5.3 Only one promo code may be used per transaction
5.4 We reserve the right to cancel promo codes at any time

6. USER CONTENT
6.1 You retain ownership of content you create in the App
6.2 You grant us a license to store, display, and process your content
6.3 You are responsible for backing up your data
6.4 We are not liable for loss of user content
6.5 You may not upload illegal, harmful, or infringing content

7. SHARING FEATURES
7.1 You may share tree progress with other users
7.2 Shared content visibility is controlled by your privacy settings
7.3 You are responsible for managing your sharing permissions
7.4 Cloak Mode prevents others from finding you via search

8. PRIVACY AND DATA
8.1 Our Privacy Policy governs data collection and use
8.2 We use industry-standard security measures
8.3 You may request data export or deletion
8.4 We comply with GDPR, CCPA, and applicable privacy laws

9. PROHIBITED USES
You may not:
- Violate any laws or regulations
- Infringe intellectual property rights
- Transmit malware or harmful code
- Interfere with the App's operation
- Attempt unauthorized access
- Use the App for commercial purposes without permission
- Harass, abuse, or harm other users

10. INTELLECTUAL PROPERTY
10.1 The App and its content are protected by copyright and trademark
10.2 You may not copy, modify, or distribute our intellectual property
10.3 User-generated content remains your property

11. DISCLAIMERS
11.1 THE APP IS PROVIDED "AS IS" WITHOUT WARRANTIES
11.2 WE DO NOT GUARANTEE UNINTERRUPTED OR ERROR-FREE SERVICE
11.3 WE ARE NOT RESPONSIBLE FOR AGRICULTURAL OUTCOMES
11.4 INFORMATION PROVIDED IS FOR EDUCATIONAL PURPOSES ONLY

12. LIMITATION OF LIABILITY
TO THE MAXIMUM EXTENT PERMITTED BY LAW:
12.1 WE ARE NOT LIABLE FOR INDIRECT, INCIDENTAL, OR CONSEQUENTIAL DAMAGES
12.2 OUR TOTAL LIABILITY SHALL NOT EXCEED THE AMOUNT PAID IN THE LAST 12 MONTHS
12.3 SOME JURISDICTIONS DO NOT ALLOW LIABILITY LIMITATIONS

13. TERMINATION
13.1 We may suspend or terminate accounts for violations
13.2 You may delete your account at any time
13.3 Upon termination, your right to use the App ceases
13.4 Certain provisions survive termination

14. MODIFICATIONS
14.1 We may modify these terms at any time
14.2 Changes become effective upon posting
14.3 Continued use constitutes acceptance of new terms
14.4 Material changes will be notified via email or in-app

15. GOVERNING LAW
These terms are governed by the laws of [Your Jurisdiction], without regard to conflict of law provisions.

16. DISPUTE RESOLUTION
16.1 Disputes shall be resolved through binding arbitration
16.2 Class action waiver applies where permitted
16.3 You may opt out of arbitration within 30 days

17. CONTACT INFORMATION
For questions about these terms:
Email: legal@appletrackerapp.com
Address: [Your Company Address]

18. MISCELLANEOUS
18.1 These terms constitute the entire agreement
18.2 If any provision is invalid, others remain in effect
18.3 Our failure to enforce any right does not waive that right
18.4 You may not assign these terms without our consent
"""

    const val PRIVACY_POLICY = """
Apple Tracker - Privacy Policy

Last Updated: December 2024
Effective Date: December 2024

1. INTRODUCTION
Apple Tracker ("we," "our," or "us") respects your privacy. This Privacy Policy explains how we collect, use, disclose, and safeguard your information when you use our mobile application.

2. INFORMATION WE COLLECT

2.1 Information You Provide
- Account Information: Name, email address, profile photo (via Google Sign-In)
- Tree Data: Growth measurements, photos, notes, tasks, health events
- User Preferences: Settings, notification preferences, units of measurement
- Payment Information: Processed securely through third-party payment processors
- Communications: Support requests, feedback, survey responses

2.2 Automatically Collected Information
- Device Information: Device type, operating system, unique device identifiers
- Usage Data: Features used, time spent, actions taken, error logs
- Location Data: Approximate location (if you grant permission)
- Analytics: App performance, crash reports, feature usage statistics

2.3 Information from Third Parties
- Google Sign-In: Email, name, profile picture (with your consent)
- Payment Processors: Transaction confirmations (no credit card details stored)

3. HOW WE USE YOUR INFORMATION

We use collected information to:
- Provide and maintain the App
- Process subscriptions and transactions
- Send important notifications and updates
- Respond to support requests
- Improve app features and user experience
- Analyze usage patterns and trends
- Prevent fraud and ensure security
- Comply with legal obligations
- Send marketing communications (with your consent)

4. DATA SHARING AND DISCLOSURE

4.1 We DO NOT sell your personal information

4.2 We may share information with:
- Service Providers: Cloud hosting, analytics, payment processing
- Other Users: Only information you explicitly share (via sharing features)
- Legal Requirements: When required by law or to protect rights
- Business Transfers: In connection with mergers or acquisitions

4.3 Cloak Mode
- When enabled, prevents other users from finding you via email search
- Your shared trees remain accessible to those you've already shared with
- Does not affect our ability to provide core services

5. SHARING FEATURES

5.1 Tree Sharing
- You control what you share and with whom
- Recipients can only access what you explicitly share
- You can revoke access at any time
- Shared data includes: growth measurements, photos, notes (based on your settings)

5.2 Privacy Controls
- Granular permissions for each shared tree
- Option to make profile unsearchable
- Control over photo and data visibility
- Manage sharing from Settings > Privacy

6. DATA RETENTION

- Active Accounts: Data retained while account is active
- Deleted Accounts: Data permanently deleted within 30 days
- Backup Copies: May persist in backups for up to 90 days
- Legal Requirements: Data retained as required by law
- You may request data export before deletion

7. DATA SECURITY

We implement industry-standard security measures:
- Encryption in transit (TLS/SSL)
- Encryption at rest for sensitive data
- Secure authentication (Google Sign-In)
- Regular security audits
- Access controls and monitoring
- Secure payment processing (PCI-DSS compliant partners)

However, no method is 100% secure. Use at your own risk.

8. YOUR RIGHTS AND CHOICES

8.1 Account Management
- Access and update your information
- Delete your account and data
- Export your data (JSON/CSV format)
- Opt out of marketing emails

8.2 Privacy Settings
- Toggle Cloak Mode
- Manage sharing permissions
- Control notification preferences
- Set data sharing preferences

8.3 Legal Rights (varies by jurisdiction)
- Right to access personal data
- Right to correction
- Right to erasure ("right to be forgotten")
- Right to data portability
- Right to object to processing
- Right to restrict processing
- Right to withdraw consent

9. CHILDREN'S PRIVACY

- App is not intended for children under 13
- We do not knowingly collect data from children under 13
- If we learn of such collection, we will delete the data
- Parents: contact us if you believe your child provided information

10. INTERNATIONAL DATA TRANSFERS

- Data may be processed in countries outside your residence
- We ensure adequate protection through standard contractual clauses
- By using the App, you consent to such transfers

11. CALIFORNIA PRIVACY RIGHTS (CCPA)

California residents have additional rights:
- Right to know what personal information is collected
- Right to know if personal information is sold or disclosed
- Right to say no to the sale of personal information (we don't sell data)
- Right to deletion
- Right to non-discrimination for exercising rights

To exercise rights: privacy@appletrackerapp.com

12. EUROPEAN PRIVACY RIGHTS (GDPR)

EU/EEA residents have additional rights:
- Legal basis for processing: Consent, contract, legitimate interests
- Data Protection Officer: dpo@appletrackerapp.com
- Right to lodge complaint with supervisory authority
- Specific consent required for sensitive data

13. COOKIES AND TRACKING

- We use essential cookies for functionality
- Analytics cookies (with consent)
- You may disable cookies in device settings
- Some features may not work without cookies

14. THIRD-PARTY SERVICES

We use third-party services:
- Google Sign-In (Google Privacy Policy applies)
- Firebase/Cloud Services (for data storage)
- Analytics Services (anonymized data)
- Payment Processors (Stripe/Google Pay/Apple Pay)

We are not responsible for third-party privacy practices.

15. CHANGES TO THIS POLICY

- We may update this policy periodically
- Material changes will be notified via email or in-app
- "Last Updated" date will be revised
- Continued use after changes constitutes acceptance

16. CONTACT US

For privacy questions or requests:
Email: privacy@appletrackerapp.com
Address: [Your Company Address]
Data Protection Officer: dpo@appletrackerapp.com

Response time: Within 30 days

17. DATA BREACH NOTIFICATION

- We will notify affected users within 72 hours of discovery
- Notification includes: nature of breach, data affected, steps taken
- We will also notify relevant authorities as required

18. DO NOT TRACK

- We currently do not respond to Do Not Track signals
- This may change as standards develop

19. YOUR CONSENT

By using the App, you consent to this Privacy Policy.
"""
}

import com.example.appletracker.SubscriptionTier
import com.example.appletracker.TreeRepository