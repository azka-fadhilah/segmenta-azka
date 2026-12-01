package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CategoryDemografisSoft
import com.example.ui.theme.CategoryGeografis
import com.example.ui.theme.CategoryGeografisSoft
import com.example.ui.theme.CategoryPerilaku
import com.example.ui.theme.CategoryPerilakuSoft
import com.example.ui.theme.CategoryPsikografis
import com.example.ui.theme.CategoryPsikografisSoft

enum class SegmentationCategory(
    val displayName: String,
    val color: Color,
    val softColor: Color,
    val description: String
) {
    PSIKOGRAFIS(
        displayName = "Psikografis",
        color = CategoryPsikografis,
        softColor = CategoryPsikografisSoft,
        description = "Minat, gaya hidup, nilai, dan kepribadian audiens"
    ),
    PERILAKU(
        displayName = "Perilaku",
        color = CategoryPerilaku,
        softColor = CategoryPerilakuSoft,
        description = "Kebiasaan digital, pola belanja, dan frekuensi interaksi"
    ),
    DEMOGRAFIS(
        displayName = "Demografis",
        color = CategoryDemografis,
        softColor = CategoryDemografisSoft,
        description = "Rentang usia, gender, pekerjaan, dan pendapatan"
    ),
    GEOGRAFIS(
        displayName = "Geografis",
        color = CategoryGeografis,
        softColor = CategoryGeografisSoft,
        description = "Kota, wilayah Jabodetabek, dan domisili target"
    )
}

enum class SegmentSortOption(val label: String) {
    MATCH_SCORE("Skor kecocokan"),
    AUDIENCE_SIZE("Ukuran audiens"),
    ENGAGEMENT("Engagement rate")
}

enum class InsightPeriod(val label: String, val multiplier: Float) {
    DAYS_7("7 hari", 0.34f),
    DAYS_30("30 hari", 1.0f),
    DAYS_90("90 hari", 2.65f)
}

data class User(
    val id: String = "demo-user",
    val name: String = "Raden Azka",
    val email: String = "azka@segmenta.id",
    val role: String = "Mahasiswa & Digital Strategist",
    val avatarIndex: Int = 0,
    val isDemoMode: Boolean = true,
    val isLoggedIn: Boolean = false
)

data class CategoryDistribution(
    val psikografis: Int,
    val perilaku: Int,
    val demografis: Int,
    val geografis: Int
)

data class AudienceSegment(
    val id: String,
    val name: String,
    val primaryCategory: SegmentationCategory,
    val ageMin: Int,
    val ageMax: Int,
    val gender: String,
    val statuses: List<String>,
    val incomeLevels: List<String>,
    val locations: List<String>,
    val interests: List<String>,
    val socialActivity: String,
    val shoppingHabit: String,
    val activeTimeWindow: String,
    val engagementFrequency: String,
    val preferredPlatforms: List<String>,
    val audienceSize: Int,
    val matchScore: Int,
    val engagementRate: Double,
    val shareRate: Double,
    val conversionRate: Double,
    val distribution: CategoryDistribution,
    val summary: String,
    val isSimulationData: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

data class AgeBucket(
    val ageLabel: String,
    val percentage: Int,
    val isPeak: Boolean = false
)

data class PlatformActivity(
    val platform: String,
    val percentage: Int,
    val colorHex: Long
)

data class AudiencePersona(
    val segmentId: String,
    val name: String,
    val age: Int,
    val headline: String,
    val bio: String,
    val ageDistribution: List<AgeBucket>,
    val topPlatforms: List<PlatformActivity>,
    val interestTags: List<String>,
    val behaviorTags: List<String>,
    val avatarIndex: Int
)

data class ChannelAllocation(
    val platform: String,
    val percentage: Int,
    val formatNote: String
)

data class BudgetItem(
    val label: String,
    val percentage: Int,
    val colorKey: String
)

data class ContentIdea(
    val id: String,
    val title: String,
    val format: String,
    val platform: String,
    val communicationGoal: String,
    val callToAction: String
)

data class CampaignRecommendation(
    val segmentId: String,
    val segmentName: String,
    val matchScore: Int,
    val feasibilityLabel: String,
    val feasibilityReason: String,
    val recommendedChannels: List<ChannelAllocation>,
    val budgetAllocation: List<BudgetItem>,
    val contentIdeas: List<ContentIdea>
)

data class Campaign(
    val id: String,
    val name: String,
    val goal: String,
    val brandOrOrg: String,
    val segmentId: String,
    val segmentName: String,
    val keyMessage: String,
    val platforms: List<String>,
    val budgetIdr: Long,
    val period: String,
    val briefSummary: String,
    val targetAudienceSummary: String,
    val kpis: List<String>,
    val channelStrategy: List<ChannelAllocation>,
    val budgetAllocation: List<BudgetItem>,
    val contentIdeas: List<ContentIdea>,
    val status: String = "Aktif",
    val createdAt: Long = System.currentTimeMillis()
)

data class ActivityNotification(
    val id: String,
    val title: String,
    val description: String,
    val timeLabel: String,
    val isUnread: Boolean = true,
    val category: String = "Sistem"
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SegmentBuilderDraft(
    val editingSegmentId: String? = null,
    val name: String = "",
    val primaryCategory: SegmentationCategory? = null,
    val ageMin: Int = 18,
    val ageMax: Int = 24,
    val gender: String = "Semua",
    val statuses: Set<String> = setOf("Mahasiswa"),
    val incomeLevels: Set<String> = setOf("Rp3–8 jt"),
    val locations: Set<String> = setOf("Jakarta", "Bogor", "Depok", "Tangerang"),
    val customLocations: List<String> = emptyList(),
    val interests: Set<String> = setOf("Eco-friendly", "Musik"),
    val customInterests: List<String> = emptyList(),
    val socialActivity: String = "Aktif harian",
    val shoppingHabit: String = "Beli via e-commerce",
    val activeTimeWindow: String = "Malam (19.00–21.00 WIB)",
    val engagementFrequency: String = "Tinggi (>5x/hari)",
    val preferredPlatforms: Set<String> = setOf("TikTok", "Instagram")
)
