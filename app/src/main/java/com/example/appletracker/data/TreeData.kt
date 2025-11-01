package com.example.appletracker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.pow

// Premium subscription tiers with pricing
enum class SubscriptionTier(val displayName: String, val price: String) {
    FREE("Free", "$0"),
    WEEKLY("Weekly", "$1.99"),
    MONTHLY("Monthly", "$4.99"),
    YEARLY("Yearly", "$39.99"),
    LIFETIME("Lifetime", "$79.99")
}

data class SubscriptionInfo(
    val tier: SubscriptionTier,
    val expiryDate: LocalDate? = null,
    val purchaseDate: LocalDate? = null,
    val autoRenew: Boolean = false
)

// Apple Variety Database with enhanced details
data class AppleVariety(
    val name: String,
    val bestFor: String,
    val diseaseResistance: String,
    val flavorProfile: String,
    val timeToFruit: String,
    val resistanceLevel: ResistanceLevel,
    val hardinessZones: String,
    val pollination: String,
    val storageLife: String,
    val sunRequirement: String = "Full sun (6-8 hours)",
    val matureHeight: String = "15-20 feet",
    val resistantTo: List<String> = emptyList()
)

enum class ResistanceLevel {
    EXCELLENT, VERY_GOOD, GOOD, MODERATE
}

// Growth Stage for spray scheduling
enum class GrowthStage(val displayName: String, val description: String) {
    DORMANT("Dormant", "Late winter, buds closed"),
    GREEN_TIP("Green Tip", "First 1/4 inch leaf tissue visible"),
    PINK_BUD("Pink Bud", "Flower clusters visible, petals closed"),
    BLOOM("Bloom", "Flowers open - NO SPRAYING"),
    PETAL_FALL("Petal Fall", "75-90% petals dropped"),
    FRUIT_DEVELOPMENT("Fruit Development", "Young fruit growing")
}

data class SprayScheduleItem(
    val id: Int,
    val stage: GrowthStage,
    val timing: String,
    val target: String,
    val recommendedSpray: String,
    val notes: String,
    val safetyWarning: String = "",
    val isCompleted: Boolean = false,
    val completedDate: LocalDate? = null,
    val temperature: String = "",
    val organicOptions: List<String> = emptyList()
)

// Enhanced care tracking
data class CareGuideItem(
    val id: Int,
    val category: String,
    val title: String,
    val description: String,
    val importance: String,
    val frequency: String = "",
    val seasonalTips: Map<String, String> = emptyMap()
)

data class FAQItem(
    val id: Int,
    val question: String,
    val answer: String,
    val category: String,
    val relatedFAQs: List<Int> = emptyList(),
    val difficulty: String = "Beginner"
)

// Enhanced photo tracking
data class PhotoEntry(
    val id: Int,
    val dateTaken: LocalDateTime,
    val notes: String,
    val imageFilePath: String,
    val heightAtTime: Int? = null,
    val tags: List<String> = emptyList(),
    val weatherCondition: String? = null,
    val healthIssues: List<String> = emptyList(),
    val milestone: String? = null
)

// Enhanced task management
data class ToDoItem(
    val id: Int,
    val task: String,
    val dueDate: LocalDate,
    val isCompleted: Boolean = false,
    val description: String,
    val priority: Priority = Priority.MEDIUM,
    val category: TaskCategory = TaskCategory.GENERAL,
    val reminderEnabled: Boolean = false,
    val completedDate: LocalDate? = null,
    val recurringPattern: RecurringPattern? = null,
    val estimatedDuration: String = "",
    val materials: List<String> = emptyList()
)

enum class Priority(val displayName: String, val sortOrder: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4)
}

enum class TaskCategory(val displayName: String) {
    WATERING("Watering"),
    FERTILIZING("Fertilizing"),
    PRUNING("Pruning"),
    PEST_CONTROL("Pest Control"),
    TRANSPLANTING("Transplanting"),
    SPRAYING("Spraying"),
    OBSERVATION("Observation"),
    GENERAL("General")
}

data class RecurringPattern(
    val frequency: String, // "daily", "weekly", "monthly"
    val interval: Int = 1,
    val endDate: LocalDate? = null
)

// Growth and health tracking
data class GrowthMeasurement(
    val id: Int,
    val date: LocalDate,
    val heightCm: Int,
    val notes: String = "",
    val trunkDiameter: Double? = null,
    val leafCount: Int? = null,
    val branchCount: Int? = null
)

data class WateringLog(
    val id: Int,
    val date: LocalDate,
    val amount: String = "",
    val notes: String = "",
    val method: String = "Manual",
    val soilMoisture: String = ""
)

data class FertilizingLog(
    val id: Int,
    val date: LocalDate,
    val type: String,
    val amount: String,
    val npkRatio: String = "",
    val notes: String = ""
)

data class HealthEvent(
    val id: Int,
    val date: LocalDate,
    val issue: String,
    val severity: String, // "Minor", "Moderate", "Severe"
    val treatment: String = "",
    val resolved: Boolean = false,
    val photos: List<String> = emptyList()
)

data class WeatherData(
    val date: LocalDate,
    val temperature: Double,
    val humidity: Double,
    val rainfall: Double,
    val conditions: String
)

// Enhanced apple tree model
data class AppleTree(
    val id: Int = 1,
    val name: String = "My Apple Tree",
    val variety: String = "Unknown",
    val plantingDate: LocalDate,
    val currentHeightCm: Int,
    val lastWateringDate: LocalDate,
    val nextPruningSeason: String,
    val healthScore: Int = 85,
    val location: String = "Garden",
    val currentGrowthStage: GrowthStage = GrowthStage.DORMANT,
    val soilType: String = "Loamy",
    val sunExposure: String = "Full Sun",
    val containerSize: String = "6 inch pot",
    val isGrafted: Boolean = false,
    val rootstock: String? = null,
    val expectedHarvestYear: Int? = null,
    val notes: String = ""
)

// Achievement system
data class Achievement(
    val id: Int,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false,
    val unlockedDate: LocalDate? = null,
    val progress: Int = 0,
    val target: Int = 100
)

object AppleVarietyDatabase {
    val varieties = listOf(
        AppleVariety(
            name = "Liberty",
            bestFor = "Fresh Eating, Pies, Sauce",
            diseaseResistance = "Immune to Scab, High resistance to Rust & Fire Blight",
            flavorProfile = "Crisp, juicy, classic sweet-tart balance with McIntosh heritage",
            timeToFruit = "3-4 years",
            resistanceLevel = ResistanceLevel.EXCELLENT,
            hardinessZones = "4-8",
            pollination = "Needs pollinator (Honeycrisp, Granny Smith work well)",
            storageLife = "3-4 months in cold storage",
            resistantTo = listOf("Apple Scab", "Cedar Apple Rust", "Fire Blight", "Mildew")
        ),
        AppleVariety(
            name = "Enterprise",
            bestFor = "Long-term Storage, Fresh Eating",
            diseaseResistance = "Immune to Scab, Good resistance to Powdery Mildew & Fire Blight",
            flavorProfile = "Mild, spicy flavor; firm texture; improves with storage",
            timeToFruit = "4-5 years",
            resistanceLevel = ResistanceLevel.EXCELLENT,
            hardinessZones = "4-8",
            pollination = "Needs pollinator (Liberty, GoldRush compatible)",
            storageLife = "6+ months - excellent keeper",
            resistantTo = listOf("Apple Scab", "Powdery Mildew", "Fire Blight")
        ),
        AppleVariety(
            name = "Pristine",
            bestFor = "Early Season, Cooking, Fresh Eating",
            diseaseResistance = "Immune to Scab, High resistance to Mildew",
            flavorProfile = "Tart and acidic, great for cooking; sweet when fully ripe",
            timeToFruit = "3-4 years",
            resistanceLevel = ResistanceLevel.EXCELLENT,
            hardinessZones = "4-7",
            pollination = "Needs pollinator (ripens July-August)",
            storageLife = "2-3 weeks - early season variety",
            resistantTo = listOf("Apple Scab", "Powdery Mildew", "Fire Blight")
        ),
        AppleVariety(
            name = "GoldRush",
            bestFor = "Super Crisp, Long Storage, Cider",
            diseaseResistance = "Highly resistant to Scab, Good Fire Blight resistance",
            flavorProfile = "Very crisp, complex sweet-tart, and spicy; improves in storage",
            timeToFruit = "4-5 years",
            resistanceLevel = ResistanceLevel.VERY_GOOD,
            hardinessZones = "5-8",
            pollination = "Needs pollinator (late season bloomer)",
            storageLife = "6+ months - exceptional storage",
            resistantTo = listOf("Apple Scab", "Fire Blight", "Cedar Apple Rust")
        ),
        AppleVariety(
            name = "Honeycrisp",
            bestFor = "Fresh Eating - Exceptional Texture",
            diseaseResistance = "Moderate resistance - requires more care",
            flavorProfile = "Explosively crisp, perfectly balanced sweet-tart, juicy",
            timeToFruit = "4-5 years",
            resistanceLevel = ResistanceLevel.MODERATE,
            hardinessZones = "3-6 (cold hardy)",
            pollination = "Needs pollinator (blooms mid-season)",
            storageLife = "7 months in cold storage",
            resistantTo = listOf("Cold hardiness")
        ),
        AppleVariety(
            name = "Crimson Crisp",
            bestFor = "Fresh Eating, Storage",
            diseaseResistance = "Excellent resistance to Scab, Mildew, and Fire Blight",
            flavorProfile = "Sweet-tart, very crisp, aromatic",
            timeToFruit = "3-4 years",
            resistanceLevel = ResistanceLevel.EXCELLENT,
            hardinessZones = "5-8",
            pollination = "Needs pollinator",
            storageLife = "5-6 months",
            resistantTo = listOf("Apple Scab", "Powdery Mildew", "Fire Blight", "Cedar Apple Rust")
        )
    )
}

object CareGuideDatabase {
    val firstYearCare = listOf(
        CareGuideItem(
            id = 1,
            category = "Sun & Air",
            title = "Full Sun & Air Circulation Required",
            description = "Provide 6-8 hours of direct sunlight daily. Use a fan indoors to simulate wind - this strengthens the stem and prevents damping off disease. Good airflow is critical for all young apple plants to prevent fungal rot.",
            importance = "Critical",
            frequency = "Daily monitoring",
            seasonalTips = mapOf(
                "Spring" to "Increase outdoor exposure gradually",
                "Summer" to "Monitor for sunburn on new outdoor plants",
                "Fall" to "Reduce hardening off as temperatures drop",
                "Winter" to "Indoor plants need artificial light supplementation"
            )
        ),
        CareGuideItem(
            id = 2,
            category = "Watering",
            title = "Deep Watering with Dry Periods",
            description = "Water deeply, then allow the top 1-2 inches of soil to dry out before watering again. Overwatering kills more seedlings than anything else. Use the finger test - stick your finger 2 inches into soil. If it's moist, don't water.",
            importance = "Critical",
            frequency = "Check every 2-3 days",
            seasonalTips = mapOf(
                "Spring" to "Increase frequency as growth accelerates",
                "Summer" to "Water early morning to reduce evaporation",
                "Fall" to "Reduce frequency as growth slows",
                "Winter" to "Water sparingly - soil stays moist longer"
            )
        ),
        CareGuideItem(
            id = 3,
            category = "Fertilizing",
            title = "Minimal First Year Fertilization Strategy",
            description = "DO NOT fertilize immediately after transplanting outdoors. Wait 3 weeks minimum. Then apply only a very light, balanced organic fertilizer (5-5-5 or 10-10-10 at half strength) if growth appears slow. Avoid fertilizers the first year to encourage deep root exploration rather than excessive top growth.",
            importance = "Important",
            frequency = "Optional: Once after 3 weeks, then monthly at half strength",
            seasonalTips = mapOf(
                "Spring" to "Wait 3 weeks post-transplant before first feeding",
                "Summer" to "Light feeding monthly if growth is slow",
                "Fall" to "Stop fertilizing 6 weeks before first frost",
                "Winter" to "No fertilization during dormancy"
            )
        ),
        CareGuideItem(
            id = 4,
            category = "Transplanting",
            title = "Hardening Off & Transplanting Protocol",
            description = "Move outdoors only after all danger of frost has passed (nighttime temps consistently above 45°F). MUST complete hardening off process: 1-2 weeks gradual sun exposure. Plant in a wide hole, no deeper than it grew in the pot. Stake if tall or in windy location.",
            importance = "Critical",
            frequency = "One-time process, typically late spring",
            seasonalTips = mapOf(
                "Spring" to "Ideal transplant time after last frost",
                "Early Summer" to "Acceptable if done carefully with extra water",
                "Fall" to "Not recommended - insufficient root establishment time",
                "Winter" to "Never transplant during winter"
            )
        ),
        CareGuideItem(
            id = 5,
            category = "Pest Management",
            title = "Proactive Pest Monitoring",
            description = "Check weekly for aphids, spider mites, caterpillars, and fungal issues. Inspect leaf undersides and new growth. Prevention is easier than treatment. Use yellow sticky traps to monitor flying pests.",
            importance = "Important",
            frequency = "Weekly inspections",
            seasonalTips = mapOf(
                "Spring" to "Watch for aphids on new growth",
                "Summer" to "Spider mites thrive in hot, dry conditions",
                "Fall" to "Caterpillars and leaf miners peak",
                "Winter" to "Indoor plants: check for scale and mealybugs"
            )
        )
    )

    val advancedCare = listOf(
        CareGuideItem(
            id = 6,
            category = "Pruning",
            title = "Formative Pruning for Strong Structure",
            description = "Begin light pruning in year 2-3. Remove crossing branches, maintain central leader, establish scaffold branches at 45-60° angles. Never remove more than 25% of canopy in one year.",
            importance = "Important",
            frequency = "Annually in late winter (dormant season)"
        ),
        CareGuideItem(
            id = 7,
            category = "Soil Health",
            title = "Maintain Optimal Soil Conditions",
            description = "pH 6.0-7.0 ideal. Add compost annually. Mulch 3-4 inches deep around base (keep 6 inches away from trunk). Test soil every 2-3 years.",
            importance = "Important",
            frequency = "Annual compost, biennial soil testing"
        )
    )
}

object FAQDatabase {
    val faqs = listOf(
        FAQItem(
            id = 1,
            question = "When should I start fertilizing my seedling?",
            answer = "Wait at least 3 weeks after transplanting outdoors before applying any fertilizer. Even then, use only a light, balanced organic fertilizer (5-5-5 or 10-10-10 at HALF strength) if growth appears slow. Avoid heavy fertilization in the first year to encourage deep root development rather than weak, rapid top growth. Too much fertilizer creates soft growth that's susceptible to pests and disease.",
            category = "First Year Care",
            relatedFAQs = listOf(4, 8),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 2,
            question = "Can I use dormant oil and sulfur together?",
            answer = "Absolutely NO! Never apply sulfur or Captan within 10-14 days of applying horticultural oil. This combination can cause severe phytotoxicity - chemical burning of foliage and fruit. The oil creates an impermeable layer that traps the sulfur's caustic effects. Always separate these applications by a minimum of two weeks. Mark your calendar!",
            category = "Spray Safety",
            relatedFAQs = listOf(3, 6),
            difficulty = "Intermediate"
        ),
        FAQItem(
            id = 3,
            question = "Should I spray during bloom?",
            answer = "Absolutely NEVER! Applying insecticides when blossoms are open kills essential pollinators like bees, which are critical for fruit set. Even 'bee-safe' products can harm pollinators during bloom. Focus your pest management on Pink Bud stage (before bloom opens) and Petal Fall stage (after 75% of petals drop). This protects pollinators while still controlling pests effectively.",
            category = "Spray Safety",
            relatedFAQs = listOf(2, 6),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 4,
            question = "How often should I water my seedling?",
            answer = "Water deeply when you do water (until water drains from bottom), but then let the top 1-2 inches of soil dry out completely before watering again. This typically means every 2-4 days depending on temperature, humidity, and pot size. Check soil moisture with your finger before each watering - if it feels moist at 2 inches deep, wait another day. Overwatering (constant wet soil) kills more seedlings than underwatering by causing root rot.",
            category = "First Year Care",
            relatedFAQs = listOf(1, 8),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 5,
            question = "When will my seedling produce fruit?",
            answer = "Apple seedlings typically take 7-10 years to produce their first fruit from seed. Important: The fruit will likely be completely different from the parent apple due to genetic variation - it may be small, bitter, or otherwise undesirable. For predictable fruit in 3-5 years, consider grafting a known variety onto your established seedling rootstock once it reaches pencil thickness (usually year 2-3).",
            category = "General",
            relatedFAQs = listOf(9, 10),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 6,
            question = "What temperature is safe for dormant oil application?",
            answer = "Apply dormant oil (horticultural oil) only when temperatures are consistently above 40°F (4°C) and will remain above freezing for at least 24 hours after application. Ideal application temperature is 45-70°F. Below 40°F, the oil doesn't spread properly and loses effectiveness. Above 85°F risks phytotoxicity (plant damage). Apply on a calm, dry day with no rain forecast for 24 hours.",
            category = "Spray Safety",
            relatedFAQs = listOf(2, 3),
            difficulty = "Intermediate"
        ),
        FAQItem(
            id = 7,
            question = "Which apple varieties need the least maintenance and are most disease-resistant?",
            answer = "Liberty is the gold standard - immune to Apple Scab with excellent resistance to rust and fire blight. Other top choices: Enterprise (immune to scab, great storage), Pristine (immune to scab, early ripening), and GoldRush (highly resistant, exceptional flavor). These varieties can reduce your spraying needs by 90% compared to susceptible varieties like McIntosh or Gala. For absolute lowest maintenance, Liberty is unmatched.",
            category = "Variety Selection",
            relatedFAQs = listOf(5),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 8,
            question = "What is hardening off and why is it absolutely critical?",
            answer = "Hardening off is the gradual acclimation process that prepares indoor seedlings for outdoor conditions. Start 1-2 weeks before transplanting: Day 1-2: 1-2 hours morning sun in shade. Day 3-4: 3-4 hours with partial sun. Day 5-7: 5-6 hours with more sun. Day 8-10: Brief full sun periods. Day 11-14: Full outdoor conditions. Skipping this process causes severe transplant shock, sunscald, and often death. Always bring plants indoors if temps drop below 45°F during hardening off.",
            category = "First Year Care",
            relatedFAQs = listOf(1, 4),
            difficulty = "Beginner"
        ),
        FAQItem(
            id = 9,
            question = "What is grafting and should I graft my seedling?",
            answer = "Grafting joins a desired variety (scion) to your seedling's rootstock, giving you predictable, quality fruit in 3-5 years instead of waiting 7-10 years for uncertain fruit. Wait until your seedling is 2-3 years old with a trunk diameter of pencil thickness. Best grafting time is early spring (dormant season). Liberty, Enterprise, or GoldRush scions are excellent choices for disease resistance. Many local orchards and garden clubs offer grafting workshops.",
            category = "Advanced",
            relatedFAQs = listOf(5, 7),
            difficulty = "Advanced"
        ),
        FAQItem(
            id = 10,
            question = "Do I need more than one apple tree for pollination?",
            answer = "Yes! Most apple varieties need cross-pollination from a different variety blooming at the same time. Plant at least 2 different varieties within 50 feet. If space-limited, consider: 1) Planting a crabapple (pollinates all apples), 2) Grafting 2-3 varieties on one tree, or 3) Checking if neighbors have compatible trees nearby. Some varieties like Granny Smith, Golden Delicious, and Liberty are good universal pollinators.",
            category = "General",
            relatedFAQs = listOf(7, 9),
            difficulty = "Intermediate"
        ),
        FAQItem(
            id = 11,
            question = "My leaves are turning yellow. What's wrong?",
            answer = "Yellow leaves (chlorosis) have several causes: 1) Overwatering (most common) - check if soil is soggy. 2) Nitrogen deficiency - older leaves yellow first. 3) Iron deficiency - new leaves yellow with green veins. 4) Root damage. 5) Natural fall leaf drop. Solution: Check soil moisture first. If not overwatered and it's growing season, apply balanced fertilizer at half strength. If only new growth is yellow, apply chelated iron.",
            category = "Troubleshooting",
            relatedFAQs = listOf(4, 1),
            difficulty = "Intermediate"
        ),
        FAQItem(
            id = 12,
            question = "When should I expect the first flowers?",
            answer = "Seedlings rarely flower before 5-7 years. Grafted trees bloom in 2-4 years depending on rootstock (dwarf rootstocks bloom sooner). First-year blooms should be removed to direct energy into growth, not fruit production. Full fruit production begins 1-2 years after first flowering. Patience pays off - a well-established tree will produce for 50+ years!",
            category = "General",
            relatedFAQs = listOf(5, 9),
            difficulty = "Beginner"
        )
    )
}

object TreeRepository {
    private val initialPlantingDate = LocalDate.now().minusDays(36)
    private val initialLastWateringDate = LocalDate.now().minusDays(1)

    var subscriptionState by mutableStateOf(
        SubscriptionInfo(tier = SubscriptionTier.FREE)
    )

    var treeState by mutableStateOf(
        AppleTree(
            id = 1,
            name = "Green Apple",
            variety = "Liberty",
            plantingDate = initialPlantingDate,
            currentHeightCm = 15,
            lastWateringDate = initialLastWateringDate,
            nextPruningSeason = "Winter 2026",
            healthScore = 92,
            location = "Backyard Garden",
            currentGrowthStage = GrowthStage.DORMANT,
            soilType = "Loamy, well-draining",
            sunExposure = "Full Sun (8 hours)",
            containerSize = "6 inch pot",
            isGrafted = false,
            expectedHarvestYear = LocalDate.now().year + 8
        )
    )

    var spraySchedule by mutableStateOf(
        listOf(
            SprayScheduleItem(
                id = 1,
                stage = GrowthStage.DORMANT,
                timing = "Late Winter/Early Spring, before buds swell",
                target = "Overwintering Eggs (Scale, Mites, Aphids)",
                recommendedSpray = "Dormant Oil (Horticultural Oil)",
                notes = "Apply when temperatures are above 40°F for at least 24 hours. First spray of the season. Use superior-type horticultural oil.",
                temperature = "40-70°F",
                organicOptions = listOf("Horticultural Oil", "Neem Oil"),
                safetyWarning = "Do not apply if rain expected within 24 hours"
            ),
            SprayScheduleItem(
                id = 2,
                stage = GrowthStage.GREEN_TIP,
                timing = "When 1/4 inch of leaf tissue shows",
                target = "Apple Scab, Powdery Mildew",
                recommendedSpray = "Sulfur (Fungicide)",
                notes = "CRITICAL: Wait 10-14 days after dormant oil application. This is your primary scab prevention spray.",
                temperature = "50-80°F",
                organicOptions = listOf("Wettable Sulfur", "Lime Sulfur"),
                safetyWarning = "Never within 14 days of oil spray"
            ),
            SprayScheduleItem(
                id = 3,
                stage = GrowthStage.PINK_BUD,
                timing = "Flower clusters visible, petals still closed (CRUCIAL TIMING)",
                target = "Scab, Cedar-Apple Rust, Caterpillars",
                recommendedSpray = "Sulfur; Bt (Bacillus thuringiensis) or Spinosad for caterpillars",
                notes = "Critical timing! Last chance before bloom. Most important fungicide application for scab control.",
                temperature = "50-80°F",
                organicOptions = listOf("Sulfur", "Bt", "Spinosad"),
                safetyWarning = "Final spray before bloom - timing is everything"
            ),
            SprayScheduleItem(
                id = 4,
                stage = GrowthStage.BLOOM,
                timing = "Any open blossoms present",
                target = "PROTECT POLLINATORS - NO PESTS",
                recommendedSpray = "NO INSECTICIDES OR FUNGICIDES!",
                notes = "Never spray during bloom period. Wait for petal fall. Even 'organic' sprays harm beneficial pollinators. Enjoy the flowers!",
                safetyWarning = "CRITICAL: Absolutely no spraying during bloom",
                organicOptions = emptyList()
            ),
            SprayScheduleItem(
                id = 5,
                stage = GrowthStage.PETAL_FALL,
                timing = "When 75-90% of petals have dropped (CRUCIAL)",
                target = "Codling Moth, Plum Curculio, Apple Maggot, Scab",
                recommendedSpray = "Spinosad or Kaolin Clay (Surround WP)",
                notes = "Critical for pest prevention. Resume spraying after bloom. Codling moth larvae are your primary concern.",
                temperature = "60-85°F",
                organicOptions = listOf("Spinosad", "Kaolin Clay", "Neem Oil", "Pyrethrins"),
                safetyWarning = "Resume spraying promptly after petal drop"
            ),
            SprayScheduleItem(
                id = 6,
                stage = GrowthStage.FRUIT_DEVELOPMENT,
                timing = "Throughout fruit growth",
                target = "Ongoing pest and disease management",
                recommendedSpray = "Continue rotation: Kaolin Clay, Spinosad, Sulfur (alternate)",
                notes = "Spray every 10-14 days. Stop all sprays 7-14 days before harvest depending on product.",
                temperature = "60-85°F",
                organicOptions = listOf("Kaolin Clay", "Spinosad", "Sulfur", "Copper Fungicides"),
                safetyWarning = "Follow PHI (Pre-Harvest Interval) for each product"
            )
        )
    )

    var photoLogState by mutableStateOf(
        listOf(
            PhotoEntry(
                id = 1,
                dateTaken = LocalDateTime.now().minusDays(30),
                notes = "First sprout after stratification! Healthy white root visible, cotyledons emerging.",
                imageFilePath = "placeholder_sprout.jpg",
                heightAtTime = 3,
                tags = listOf("germination", "milestone", "roots"),
                milestone = "First Germination"
            ),
            PhotoEntry(
                id = 2,
                dateTaken = LocalDateTime.now().minusDays(20),
                notes = "First true leaves emerging. Growth accelerating rapidly. Stem strengthening well.",
                imageFilePath = "placeholder_leaves.jpg",
                heightAtTime = 8,
                tags = listOf("leaves", "growth", "healthy"),
                milestone = "First True Leaves"
            ),
            PhotoEntry(
                id = 3,
                dateTaken = LocalDateTime.now().minusDays(10),
                notes = "Repotted into 6-inch container. Strong root system observed. Root ball well-developed.",
                imageFilePath = "placeholder_repot.jpg",
                heightAtTime = 12,package com.example.appletracker

                    import androidx.compose.runtime.getValue
                    import androidx.compose.runtime.mutableStateOf
                    import androidx.compose.runtime.setValue
                    import java.time.LocalDate
                    import java.time.LocalDateTime
                    import java.time.temporal.ChronoUnit

// Premium subscription tiers
                    enum class SubscriptionTier {
                FREE, WEEKLY, MONTHLY, YEARLY, LIFETIME
        }

                data class SubscriptionInfo(
            val tier: SubscriptionTier,
            val expiryDate: LocalDate? = null,
            val purchaseDate: LocalDate? = null
        )

// Apple Variety Database
                data class AppleVariety(
            val name: String,
            val bestFor: String,
            val diseaseResistance: String,
            val flavorProfile: String,
            val timeToFruit: String,
            val resistanceLevel: ResistanceLevel
        )

                enum class ResistanceLevel {
            EXCELLENT, VERY_GOOD, GOOD, MODERATE
        }

// Growth Stage for spray scheduling
                enum class GrowthStage {
            DORMANT, GREEN_TIP, PINK_BUD, BLOOM, PETAL_FALL, FRUIT_DEVELOPMENT
        }

                data class SprayScheduleItem(
            val id: Int,
            val stage: GrowthStage,
            val timing: String,
            val target: String,
            val recommendedSpray: String,
            val notes: String,
            val isCompleted: Boolean = false,
            val completedDate: LocalDate? = null
        )

                data class CareGuideItem(
            val id: Int,
            val category: String,
            val title: String,
            val description: String,
            val importance: String
        )

                data class FAQItem(
            val id: Int,
            val question: String,
            val answer: String,
            val category: String
        )

                data class PhotoEntry(
            val id: Int,
            val dateTaken: LocalDateTime,
            val notes: String,
            val imageFilePath: String,
            val heightAtTime: Int? = null,
            val tags: List<String> = emptyList()
        )

                data class ToDoItem(
            val id: Int,
            val task: String,
            val dueDate: LocalDate,
            val isCompleted: Boolean = false,
            val description: String,
            val priority: Priority = Priority.MEDIUM,
            val category: TaskCategory = TaskCategory.GENERAL,
            val reminderEnabled: Boolean = false
        )

                enum class Priority {
            LOW, MEDIUM, HIGH, URGENT
        }

                enum class TaskCategory {
            WATERING, FERTILIZING, PRUNING, PEST_CONTROL, TRANSPLANTING, SPRAYING, GENERAL
        }

                data class GrowthMeasurement(
            val id: Int,
            val date: LocalDate,
            val heightCm: Int,
            val notes: String = ""
        )

                data class WateringLog(
            val id: Int,
            val date: LocalDate,
            val amount: String = "",
            val notes: String = ""
        )

                data class WeatherData(
            val date: LocalDate,
            val temperature: Double,
            val humidity: Double,
            val rainfall: Double
        )

                data class AppleTree(
            val id: Int = 1,
            val name: String = "My Apple Tree",
            val variety: String = "Unknown",
            val plantingDate: LocalDate,
            val currentHeightCm: Int,
            val lastWateringDate: LocalDate,
            val nextPruningSeason: String,
            val healthScore: Int = 85,
            val location: String = "Garden",
            val currentGrowthStage: GrowthStage = GrowthStage.DORMANT
        )

        object AppleVarietyDatabase {
            val varieties = listOf(
                AppleVariety(
                    name = "Liberty",
                    bestFor = "Fresh Eating, Pies",
                    diseaseResistance = "Immune to Scab, High resistance to Rust & Fire Blight",
                    flavorProfile = "Crisp, juicy, classic sweet-tart balance",
                    timeToFruit = "3-4 years",
                    resistanceLevel = ResistanceLevel.EXCELLENT
                ),
                AppleVariety(
                    name = "Enterprise",
                    bestFor = "Long-term Storage",
                    diseaseResistance = "Immune to Scab, good resistance to Powdery Mildew",
                    flavorProfile = "Mild, spicy flavor; firm texture; keeps for 6+ months",
                    timeToFruit = "4-5 years",
                    resistanceLevel = ResistanceLevel.EXCELLENT
                ),
                AppleVariety(
                    name = "Pristine",
                    bestFor = "Early Season",
                    diseaseResistance = "Immune to Scab, High resistance to Mildew",
                    flavorProfile = "Tart and acidic, great for cooking; ripens early",
                    timeToFruit = "3-4 years",
                    resistanceLevel = ResistanceLevel.EXCELLENT
                ),
                AppleVariety(
                    name = "GoldRush",
                    bestFor = "Super Crisp, Keeper",
                    diseaseResistance = "Highly resistant to Scab, good Fire Blight resistance",
                    flavorProfile = "Very crisp, complex sweet-tart, and spicy",
                    timeToFruit = "4-5 years",
                    resistanceLevel = ResistanceLevel.VERY_GOOD
                )
            )
        }

        object CareGuideDatabase {
            val firstYearCare = listOf(
                CareGuideItem(
                    id = 1,
                    category = "Sun & Air",
                    title = "Full Sun Required",
                    description = "Provide 6-8 hours of direct sunlight daily. Use a fan indoors to strengthen the stem and prevent damping off. Good airflow is critical for all young apple plants to prevent rot.",
                    importance = "Critical"
                ),
                CareGuideItem(
                    id = 2,
                    category = "Watering",
                    title = "Water Deeply, Then Wait",
                    description = "Water deeply, then allow the top 1-2 inches of soil to dry out before watering again. Overwatering kills more seedlings than anything else.",
                    importance = "Critical"
                ),
                CareGuideItem(
                    id = 3,
                    category = "Fertilizing",
                    title = "Minimal First Year Fertilization",
                    description = "DO NOT fertilize immediately after transplanting outdoors. Wait 3 weeks, then apply a very light, balanced organic fertilizer or compost if growth is slow. Avoid fertilizers the first year to encourage deep root exploration rather than top growth.",
                    importance = "Important"
                ),
                CareGuideItem(
                    id = 4,
                    category = "Transplanting",
                    title = "Hardening Off Process",
                    description = "Move outdoors only after all danger of frost has passed, and only after hardening off (gradually introducing it to full sun over 1-2 weeks). Plant in a wide hole, no deeper than it grew in the pot. Stake the seedling if it is tall or in a windy location.",
                    importance = "Critical"
                )
            )
        }

        object FAQDatabase {
            val faqs = listOf(
                FAQItem(
                    id = 1,
                    question = "When should I start fertilizing my seedling?",
                    answer = "Wait at least 3 weeks after transplanting outdoors before applying any fertilizer. Even then, use only a light, balanced organic fertilizer if growth appears slow. Avoid fertilizers in the first year to encourage deep root development.",
                    category = "First Year Care"
                ),
                FAQItem(
                    id = 2,
                    question = "Can I use dormant oil and sulfur together?",
                    answer = "NO! Never apply sulfur or Captan within 10-14 days of applying horticultural oil, as the combination can severely damage the tree's foliage and fruit. Always separate these applications by at least two weeks.",
                    category = "Spray Safety"
                ),
                FAQItem(
                    id = 3,
                    question = "Should I spray during bloom?",
                    answer = "Absolutely NOT! Never apply insecticides when blossoms are open. This protects essential pollinators like bees. Focus on spraying at Pink Bud (before bloom) and Petal Fall (after bloom) stages instead.",
                    category = "Spray Safety"
                ),
                FAQItem(
                    id = 4,
                    question = "How often should I water my seedling?",
                    answer = "Water deeply when you do water, but then let the top 1-2 inches of soil dry out before watering again. Overwatering kills more seedlings than underwatering. Check soil moisture with your finger before each watering.",
                    category = "First Year Care"
                ),
                FAQItem(
                    id = 5,
                    question = "When will my seedling produce fruit?",
                    answer = "Apple seedlings typically take 7-10 years to produce fruit. The fruit will likely be different from the parent apple. For faster fruit production (3-5 years), consider grafting a desired variety onto your seedling once it's established.",
                    category = "General"
                ),
                FAQItem(
                    id = 6,
                    question = "What temperature is safe for dormant oil?",
                    answer = "Apply dormant oil only when temperatures are above 40°F (4°C). This ensures the oil spreads properly and doesn't damage the tree.",
                    category = "Spray Safety"
                ),
                FAQItem(
                    id = 7,
                    question = "Which apple varieties need the least maintenance?",
                    answer = "Liberty, Enterprise, Pristine, and GoldRush are excellent disease-resistant varieties. Liberty is particularly outstanding with immunity to Apple Scab and high resistance to rust and fire blight, making it ideal for low-maintenance growing.",
                    category = "Variety Selection"
                ),
                FAQItem(
                    id = 8,
                    question = "What is hardening off and why is it important?",
                    answer = "Hardening off is the process of gradually introducing your indoor seedling to outdoor conditions over 1-2 weeks. Start with 1-2 hours of morning sun, then slowly increase exposure daily. This prevents shock and sunburn that can kill your seedling.",
                    category = "First Year Care"
                )
            )
        }

        object TreeRepository {
            private val initialPlantingDate = LocalDate.now().minusDays(36)
            private val initialLastWateringDate = LocalDate.now().minusDays(1)

            var subscriptionState by mutableStateOf(
                SubscriptionInfo(tier = SubscriptionTier.FREE)
            )

            var treeState by mutableStateOf(
                AppleTree(
                    id = 1,
                    name = "Green Apple",
                    variety = "Liberty",
                    plantingDate = initialPlantingDate,
                    currentHeightCm = 15,
                    lastWateringDate = initialLastWateringDate,
                    nextPruningSeason = "Winter 2026",
                    healthScore = 92,
                    location = "Backyard Garden",
                    currentGrowthStage = GrowthStage.DORMANT
                )
            )

            var spraySchedule by mutableStateOf(
                listOf(
                    SprayScheduleItem(
                        id = 1,
                        stage = GrowthStage.DORMANT,
                        timing = "Late Winter/Early Spring, before buds swell",
                        target = "Overwintering Eggs (Scale, Mites, Aphids)",
                        recommendedSpray = "Dormant Oil (Horticultural Oil)",
                        notes = "Apply when temperatures are above 40°F. First spray of the season."
                    ),
                    SprayScheduleItem(
                        id = 2,
                        stage = GrowthStage.GREEN_TIP,
                        timing = "When 1/4 inch of leaf tissue shows",
                        target = "Apple Scab, Powdery Mildew",
                        recommendedSpray = "Sulfur (Fungicide)",
                        notes = "Wait 10-14 days after dormant oil application."
                    ),
                    SprayScheduleItem(
                        id = 3,
                        stage = GrowthStage.PINK_BUD,
                        timing = "Flower clusters visible, petals still closed (CRUCIAL)",
                        target = "Scab, Cedar-Apple Rust, Caterpillars",
                        recommendedSpray = "Sulfur; Bt or Spinosad for caterpillars",
                        notes = "Critical timing! Last chance before bloom."
                    ),
                    SprayScheduleItem(
                        id = 4,
                        stage = GrowthStage.BLOOM,
                        timing = "Any open blossoms",
                        target = "PROTECT POLLINATORS!",
                        recommendedSpray = "NO INSECTICIDES!",
                        notes = "Never spray during bloom. Wait for petal fall."
                    ),
                    SprayScheduleItem(
                        id = 5,
                        stage = GrowthStage.PETAL_FALL,
                        timing = "When 75-90% of petals have dropped (CRUCIAL)",
                        target = "Codling Moth, Plum Curculio, Apple Maggot",
                        recommendedSpray = "Spinosad or Kaolin Clay",
                        notes = "Critical for pest prevention. Resume spraying after bloom."
                    )
                )
            )

            var photoLogState by mutableStateOf(
                listOf(
                    PhotoEntry(
                        id = 1,
                        dateTaken = LocalDateTime.now().minusDays(30),
                        notes = "First sprout after stratification! Healthy white root visible.",
                        imageFilePath = "placeholder_sprout.jpg",
                        heightAtTime = 3,
                        tags = listOf("germination", "milestone")
                    ),
                    PhotoEntry(
                        id = 2,
                        dateTaken = LocalDateTime.now().minusDays(20),
                        notes = "First true leaves emerging. Growth accelerating.",
                        imageFilePath = "placeholder_leaves.jpg",
                        heightAtTime = 8,
                        tags = listOf("leaves", "growth")
                    ),
                    PhotoEntry(
                        id = 3,
                        dateTaken = LocalDateTime.now().minusDays(10),
                        notes = "Repotted into 6-inch container. Strong root system.",
                        imageFilePath = "placeholder_repot.jpg",
                        heightAtTime = 12,
                        tags = listOf("repotting", "roots")
                    )
                )
            )

            var todoListState by mutableStateOf(
                listOf(
                    ToDoItem(
                        id = 1,
                        task = "Cold Stratification Complete",
                        dueDate = LocalDate.now().minusDays(90),
                        isCompleted = true,
                        description = "Successfully stratified seeds at 35-40°F for 70 days.",
                        priority = Priority.HIGH,
                        category = TaskCategory.GENERAL
                    ),
                    ToDoItem(
                        id = 2,
                        task = "Weekly Watering Schedule",
                        dueDate = LocalDate.now().plusDays(2),
                        isCompleted = false,
                        description = "Water deeply, then allow top 1-2 inches of soil to dry before next watering. Check soil moisture with finger test.",
                        priority = Priority.HIGH,
                        category = TaskCategory.WATERING,
                        reminderEnabled = true
                    ),
                    ToDoItem(
                        id = 3,
                        task = "Hardening Off Process",
                        dueDate = LocalDate.now().plusDays(5),
                        isCompleted = false,
                        description = "Gradually introduce seedling to outdoor conditions over 1-2 weeks. Start with 1-2 hours morning sun, increase daily.",
                        priority = Priority.URGENT,
                        category = TaskCategory.TRANSPLANTING
                    ),
                    ToDoItem(
                        id = 4,
                        task = "Inspect for Pests",
                        dueDate = LocalDate.now().plusDays(3),
                        isCompleted = false,
                        description = "Check leaves and stems for aphids, spider mites, or disease. Good airflow prevents most issues.",
                        priority = Priority.MEDIUM,
                        category = TaskCategory.PEST_CONTROL
                    )
                )
            )

            var growthHistory by mutableStateOf(
                listOf(
                    GrowthMeasurement(1, LocalDate.now().minusDays(30), 3, "First measurement"),
                    GrowthMeasurement(2, LocalDate.now().minusDays(20), 8, "Rapid growth phase"),
                    GrowthMeasurement(3, LocalDate.now().minusDays(10), 12, "Steady progress"),
                    GrowthMeasurement(4, LocalDate.now().minusDays(5), 14, "Slight slowdown"),
                    GrowthMeasurement(5, LocalDate.now(), 15, "Current height")
                )
            )

            var wateringHistory by mutableStateOf(
                listOf(
                    WateringLog(1, LocalDate.now().minusDays(3), "500ml", "Morning watering"),
                    WateringLog(2, LocalDate.now().minusDays(1), "500ml", "Evening watering"),
                )
            )

            // Premium Features Check
            fun isPremium(): Boolean = subscriptionState.tier != SubscriptionTier.FREE

            fun canAccessFeature(feature: String): Boolean {
                return when (feature) {
                    "unlimited_photos" -> isPremium()
                    "advanced_analytics" -> isPremium()
                    "weather_integration" -> isPremium()
                    "export_data" -> isPremium()
                    "multiple_trees" -> isPremium()
                    "cloud_backup" -> isPremium()
                    "spray_schedule" -> isPremium()
                    "variety_database" -> isPremium()
                    else -> true
                }
            }

            // Data Management Functions
            fun updateHeight(newHeightCm: Int) {
                treeState = treeState.copy(currentHeightCm = newHeightCm)
                val newMeasurement = GrowthMeasurement(
                    id = growthHistory.size + 1,
                    date = LocalDate.now(),
                    heightCm = newHeightCm
                )
                growthHistory = growthHistory + newMeasurement
            }

            fun updateGrowthStage(stage: GrowthStage) {
                treeState = treeState.copy(currentGrowthStage = stage)
            }

            fun completeSprayTask(itemId: Int) {
                spraySchedule = spraySchedule.map {
                    if (it.id == itemId) {
                        it.copy(isCompleted = true, completedDate = LocalDate.now())
                    } else {
                        it
                    }
                }
            }

            fun logWatering(amount: String = "500ml", notes: String = "") {
                treeState = treeState.copy(lastWateringDate = LocalDate.now())
                val newLog = WateringLog(
                    id = wateringHistory.size + 1,
                    date = LocalDate.now(),
                    amount = amount,
                    notes = notes
                )
                wateringHistory = wateringHistory + newLog
            }

            fun calculateAgeInDays(plantingDate: LocalDate): Long {
                return ChronoUnit.DAYS.between(plantingDate, LocalDate.now())
            }

            fun addPhotoEntry(notes: String, tags: List<String> = emptyList()) {
                val newId = photoLogState.lastOrNull()?.id?.plus(1) ?: 1
                val newEntry = PhotoEntry(
                    id = newId,
                    dateTaken = LocalDateTime.now(),
                    notes = notes,
                    imageFilePath = "photo_$newId.jpg",
                    heightAtTime = treeState.currentHeightCm,
                    tags = tags
                )
                photoLogState = listOf(newEntry) + photoLogState
            }

            fun toggleTodoCompletion(itemId: Int) {
                todoListState = todoListState.map {
                    if (it.id == itemId) {
                        it.copy(isCompleted = !it.isCompleted)
                    } else {
                        it
                    }
                }
            }

            fun addTask(task: String, dueDate: LocalDate, description: String,
                        priority: Priority, category: TaskCategory) {
                val newId = todoListState.maxOfOrNull { it.id }?.plus(1) ?: 1
                val newTask = ToDoItem(
                    id = newId,
                    task = task,
                    dueDate = dueDate,
                    description = description,
                    priority = priority,
                    category = category
                )
                todoListState = todoListState + newTask
            }

            fun getGrowthRate(): Double {
                if (growthHistory.size < 2) return 0.0
                val first = growthHistory.first()
                val last = growthHistory.last()
                val days = ChronoUnit.DAYS.between(first.date, last.date)
                return if (days > 0) (last.heightCm - first.heightCm).toDouble() / days else 0.0
            }

            fun getHealthTrend(): String {
                val completedTasks = todoListState.count { it.isCompleted }
                val totalTasks = todoListState.size
                val completionRate = if (totalTasks > 0) completedTasks.toDouble() / totalTasks else 0.0

                return when {
                    completionRate >= 0.8 -> "Excellent"
                    completionRate >= 0.6 -> "Good"
                    completionRate >= 0.4 -> "Fair"
                    else -> "Needs Attention"
                }
            }

            fun upgradeSubscription(tier: SubscriptionTier) {
                val expiryDate = when (tier) {
                    SubscriptionTier.WEEKLY -> LocalDate.now().plusWeeks(1)
                    SubscriptionTier.MONTHLY -> LocalDate.now().plusMonths(1)
                    SubscriptionTier.YEARLY -> LocalDate.now().plusYears(1)
                    SubscriptionTier.LIFETIME -> null
                    else -> null
                }
                subscriptionState = SubscriptionInfo(
                    tier = tier,
                    expiryDate = expiryDate,
                    purchaseDate = LocalDate.now()
                )
            }
        }Task = ToDoItem(
                id = newId,
        task = task,
        dueDate = dueDate,
        description = description,
        priority = priority,
        category = category
    )
    todoListState = todoListState + newTask
}

fun getGrowthRate(): Double {
    if (growthHistory.size < 2) return 0.0
    val first = growthHistory.first()
    val last = growthHistory.last()
    val days = ChronoUnit.DAYS.between(first.date, last.date)
    return if (days > 0) (last.heightCm - first.heightCm).toDouble() / days else 0.0
}

fun getHealthTrend(): String {
    val completedTasks = todoListState.count { it.isCompleted }
    val totalTasks = todoListState.size
    val completionRate = if (totalTasks > 0) completedTasks.toDouble() / totalTasks else 0.0

    return when {
        completionRate >= 0.8 -> "Excellent"
        completionRate >= 0.6 -> "Good"
        completionRate >= 0.4 -> "Fair"
        else -> "Needs Attention"
    }
}

fun upgradeSubscription(tier: SubscriptionTier) {
    val expiryDate = when (tier) {
        SubscriptionTier.WEEKLY -> LocalDate.now().plusWeeks(1)
        SubscriptionTier.MONTHLY -> LocalDate.now().plusMonths(1)
        SubscriptionTier.YEARLY -> LocalDate.now().plusYears(1)
        SubscriptionTier.LIFETIME -> null
        else -> null
    }
    subscriptionState = SubscriptionInfo(
        tier = tier,
        expiryDate = expiryDate,
        purchaseDate = LocalDate.now()
    )
}
}