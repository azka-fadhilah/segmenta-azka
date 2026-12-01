package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SegmentaDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun observeUser(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getUserOnce(): UserProfileEntity?

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Query("SELECT * FROM audience_segments ORDER BY matchScore DESC, updatedAt DESC")
    fun observeSegments(): Flow<List<SegmentEntity>>

    @Query("SELECT COUNT(*) FROM audience_segments")
    suspend fun countSegments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSegment(segment: SegmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSegments(segments: List<SegmentEntity>)

    @Query("DELETE FROM audience_segments WHERE id = :segmentId")
    suspend fun deleteSegment(segmentId: String)

    @Query("DELETE FROM audience_segments")
    suspend fun clearSegments()

    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT COUNT(*) FROM campaigns")
    suspend fun countCampaigns(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(campaign: CampaignEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaigns(campaigns: List<CampaignEntity>)

    @Query("DELETE FROM campaigns WHERE id = :campaignId")
    suspend fun deleteCampaign(campaignId: String)

    @Query("DELETE FROM campaigns")
    suspend fun clearCampaigns()

    @Query("SELECT * FROM activity_notifications ORDER BY createdAt DESC LIMIT 20")
    fun observeNotifications(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(activity: ActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(activities: List<ActivityEntity>)

    @Query("UPDATE activity_notifications SET isUnread = 0")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM activity_notifications")
    suspend fun clearNotifications()
}
