package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ActivityNotification
import com.example.data.model.AudienceSegment
import com.example.data.model.BudgetItem
import com.example.data.model.Campaign
import com.example.data.model.CategoryDistribution
import com.example.data.model.ChannelAllocation
import com.example.data.model.ContentIdea
import com.example.data.model.SegmentationCategory
import com.example.data.model.User
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "active_user",
    val name: String,
    val email: String,
    val role: String,
    val avatarIndex: Int,
    val isDemoMode: Boolean,
    val isLoggedIn: Boolean
)

@Entity(tableName = "audience_segments")
data class SegmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryCategory: String,
    val ageMin: Int,
    val ageMax: Int,
    val gender: String,
    val statusesJson: String,
    val incomeLevelsJson: String,
    val locationsJson: String,
    val interestsJson: String,
    val socialActivity: String,
    val shoppingHabit: String,
    val activeTimeWindow: String,
    val engagementFrequency: String,
    val preferredPlatformsJson: String,
    val audienceSize: Int,
    val matchScore: Int,
    val engagementRate: Double,
    val shareRate: Double,
    val conversionRate: Double,
    val psikoPct: Int,
    val perilakuPct: Int,
    val demoPct: Int,
    val geoPct: Int,
    val summary: String,
    val isSimulationData: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String,
    val name: String,
    val goal: String,
    val brandOrOrg: String,
    val segmentId: String,
    val segmentName: String,
    val keyMessage: String,
    val platformsJson: String,
    val budgetIdr: Long,
    val period: String,
    val briefSummary: String,
    val targetAudienceSummary: String,
    val kpisJson: String,
    val channelStrategyJson: String,
    val budgetAllocationJson: String,
    val contentIdeasJson: String,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "activity_notifications")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val category: String,
    val createdAt: Long
)

object EntityMappers {
    private fun encodeStringList(items: List<String>): String =
        JSONArray(items).toString()

    private fun decodeStringList(raw: String): List<String> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { arr.getString(it) }
    }.getOrDefault(emptyList())

    fun UserProfileEntity.toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        role = role,
        avatarIndex = avatarIndex,
        isDemoMode = isDemoMode,
        isLoggedIn = isLoggedIn
    )

    fun User.toEntity(): UserProfileEntity = UserProfileEntity(
        id = id,
        name = name,
        email = email,
        role = role,
        avatarIndex = avatarIndex,
        isDemoMode = isDemoMode,
        isLoggedIn = isLoggedIn
    )

    fun SegmentEntity.toDomain(): AudienceSegment = AudienceSegment(
        id = id,
        name = name,
        primaryCategory = SegmentationCategory.entries.firstOrNull { it.name == primaryCategory }
            ?: SegmentationCategory.PSIKOGRAFIS,
        ageMin = ageMin,
        ageMax = ageMax,
        gender = gender,
        statuses = decodeStringList(statusesJson),
        incomeLevels = decodeStringList(incomeLevelsJson),
        locations = decodeStringList(locationsJson),
        interests = decodeStringList(interestsJson),
        socialActivity = socialActivity,
        shoppingHabit = shoppingHabit,
        activeTimeWindow = activeTimeWindow,
        engagementFrequency = engagementFrequency,
        preferredPlatforms = decodeStringList(preferredPlatformsJson),
        audienceSize = audienceSize,
        matchScore = matchScore,
        engagementRate = engagementRate,
        shareRate = shareRate,
        conversionRate = conversionRate,
        distribution = CategoryDistribution(
            psikografis = psikoPct,
            perilaku = perilakuPct,
            demografis = demoPct,
            geografis = geoPct
        ),
        summary = summary,
        isSimulationData = isSimulationData,
        updatedAt = updatedAt
    )

    fun AudienceSegment.toEntity(): SegmentEntity = SegmentEntity(
        id = id,
        name = name,
        primaryCategory = primaryCategory.name,
        ageMin = ageMin,
        ageMax = ageMax,
        gender = gender,
        statusesJson = encodeStringList(statuses),
        incomeLevelsJson = encodeStringList(incomeLevels),
        locationsJson = encodeStringList(locations),
        interestsJson = encodeStringList(interests),
        socialActivity = socialActivity,
        shoppingHabit = shoppingHabit,
        activeTimeWindow = activeTimeWindow,
        engagementFrequency = engagementFrequency,
        preferredPlatformsJson = encodeStringList(preferredPlatforms),
        audienceSize = audienceSize,
        matchScore = matchScore,
        engagementRate = engagementRate,
        shareRate = shareRate,
        conversionRate = conversionRate,
        psikoPct = distribution.psikografis,
        perilakuPct = distribution.perilaku,
        demoPct = distribution.demografis,
        geoPct = distribution.geografis,
        summary = summary,
        isSimulationData = isSimulationData,
        updatedAt = updatedAt
    )

    fun Campaign.toEntity(): CampaignEntity {
        val channelsArr = JSONArray().apply {
            channelStrategy.forEach {
                put(JSONObject().apply {
                    put("platform", it.platform)
                    put("percentage", it.percentage)
                    put("formatNote", it.formatNote)
                })
            }
        }
        val budgetArr = JSONArray().apply {
            budgetAllocation.forEach {
                put(JSONObject().apply {
                    put("label", it.label)
                    put("percentage", it.percentage)
                    put("colorKey", it.colorKey)
                })
            }
        }
        val ideasArr = JSONArray().apply {
            contentIdeas.forEach {
                put(JSONObject().apply {
                    put("id", it.id)
                    put("title", it.title)
                    put("format", it.format)
                    put("platform", it.platform)
                    put("communicationGoal", it.communicationGoal)
                    put("callToAction", it.callToAction)
                })
            }
        }
        return CampaignEntity(
            id = id,
            name = name,
            goal = goal,
            brandOrOrg = brandOrOrg,
            segmentId = segmentId,
            segmentName = segmentName,
            keyMessage = keyMessage,
            platformsJson = encodeStringList(platforms),
            budgetIdr = budgetIdr,
            period = period,
            briefSummary = briefSummary,
            targetAudienceSummary = targetAudienceSummary,
            kpisJson = encodeStringList(kpis),
            channelStrategyJson = channelsArr.toString(),
            budgetAllocationJson = budgetArr.toString(),
            contentIdeasJson = ideasArr.toString(),
            status = status,
            createdAt = createdAt
        )
    }

    fun CampaignEntity.toDomain(): Campaign {
        val channels = runCatching {
            val arr = JSONArray(channelStrategyJson)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                ChannelAllocation(
                    platform = obj.optString("platform"),
                    percentage = obj.optInt("percentage"),
                    formatNote = obj.optString("formatNote")
                )
            }
        }.getOrDefault(emptyList())

        val budgets = runCatching {
            val arr = JSONArray(budgetAllocationJson)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                BudgetItem(
                    label = obj.optString("label"),
                    percentage = obj.optInt("percentage"),
                    colorKey = obj.optString("colorKey")
                )
            }
        }.getOrDefault(emptyList())

        val ideas = runCatching {
            val arr = JSONArray(contentIdeasJson)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                ContentIdea(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    format = obj.optString("format"),
                    platform = obj.optString("platform"),
                    communicationGoal = obj.optString("communicationGoal"),
                    callToAction = obj.optString("callToAction")
                )
            }
        }.getOrDefault(emptyList())

        return Campaign(
            id = id,
            name = name,
            goal = goal,
            brandOrOrg = brandOrOrg,
            segmentId = segmentId,
            segmentName = segmentName,
            keyMessage = keyMessage,
            platforms = decodeStringList(platformsJson),
            budgetIdr = budgetIdr,
            period = period,
            briefSummary = briefSummary,
            targetAudienceSummary = targetAudienceSummary,
            kpis = decodeStringList(kpisJson),
            channelStrategy = channels,
            budgetAllocation = budgets,
            contentIdeas = ideas,
            status = status,
            createdAt = createdAt
        )
    }

    fun ActivityEntity.toDomain(): ActivityNotification = ActivityNotification(
        id = id,
        title = title,
        description = description,
        timeLabel = timeLabel,
        isUnread = isUnread,
        category = category
    )
}
