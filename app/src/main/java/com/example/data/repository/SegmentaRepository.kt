package com.example.data.repository

import com.example.data.local.ActivityEntity
import com.example.data.local.DemoSeedData
import com.example.data.local.EntityMappers.toDomain
import com.example.data.local.EntityMappers.toEntity
import com.example.data.local.SegmentaDao
import com.example.data.model.ActivityNotification
import com.example.data.model.AudienceSegment
import com.example.data.model.Campaign
import com.example.data.model.SegmentaEngine
import com.example.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SegmentaRepository(private val dao: SegmentaDao) {

    val userFlow: Flow<User?> = dao.observeUser().map { it?.toDomain() }

    val segmentsFlow: Flow<List<AudienceSegment>> = dao.observeSegments().map { list ->
        list.map { it.toDomain() }
    }

    val campaignsFlow: Flow<List<Campaign>> = dao.observeCampaigns().map { list ->
        list.map { it.toDomain() }
    }

    val notificationsFlow: Flow<List<ActivityNotification>> = dao.observeNotifications().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (dao.countUsers() == 0) {
            dao.upsertUser(DemoSeedData.defaultUser(isLoggedIn = false).toEntity())
        }
        if (dao.countSegments() == 0) {
            dao.upsertSegments(DemoSeedData.demoSegments().map { it.toEntity() })
        }
        if (dao.countCampaigns() == 0) {
            dao.upsertCampaigns(DemoSeedData.demoCampaigns().map { it.toEntity() })
        }
        dao.insertNotifications(DemoSeedData.demoNotifications())
    }

    suspend fun enterDemoMode() {
        ensureSeeded()
        val existing = dao.getUserOnce()
        if (existing == null) {
            dao.upsertUser(DemoSeedData.defaultUser(isLoggedIn = true).toEntity())
        } else {
            dao.upsertUser(existing.copy(isDemoMode = true, isLoggedIn = true))
        }
    }

    suspend fun loginOrRegisterLocal(name: String, email: String, role: String, isRegister: Boolean) {
        ensureSeeded()
        val existing = dao.getUserOnce()
        val cleanName = name.trim().ifBlank { existing?.name ?: "Raden Azka" }
        val cleanEmail = email.trim().ifBlank { existing?.email ?: "pengguna@segmenta.id" }
        val cleanRole = role.trim().ifBlank { existing?.role ?: "Digital Marketer & Praktisi PR" }
        dao.upsertUser(
            User(
                id = "active_user",
                name = cleanName,
                email = cleanEmail,
                role = cleanRole,
                avatarIndex = existing?.avatarIndex ?: 0,
                isDemoMode = true,
                isLoggedIn = true
            ).toEntity()
        )
        logActivity(
            title = if (isRegister) "Akun Lokal Terdaftar" else "Masuk Berhasil",
            description = "Selamat datang, $cleanName ($cleanEmail) di workspace Segmenta.",
            category = "Akun"
        )
    }

    suspend fun updateProfile(user: User) {
        dao.upsertUser(user.toEntity())
        logActivity(
            title = "Profil Diperbarui",
            description = "Informasi profil ${user.name} berhasil disimpan secara lokal.",
            category = "Akun"
        )
    }

    suspend fun logout(currentUser: User) {
        dao.upsertUser(currentUser.copy(isLoggedIn = false).toEntity())
    }

    suspend fun saveSegment(segment: AudienceSegment, isEdit: Boolean) {
        dao.upsertSegment(segment.toEntity())
        logActivity(
            title = if (isEdit) "Segmen Diperbarui" else "Segmen Baru Disimpan",
            description = "${segment.name} (${SegmentaEngine.formatAudienceCount(segment.audienceSize)} • Skor ${segment.matchScore}/100).",
            category = "Segmen"
        )
    }

    suspend fun deleteSegment(segment: AudienceSegment) {
        dao.deleteSegment(segment.id)
        logActivity(
            title = "Segmen Dihapus",
            description = "Segmen ${segment.name} telah dihapus dari daftar tersimpan.",
            category = "Segmen"
        )
    }

    suspend fun saveCampaign(campaign: Campaign) {
        dao.upsertCampaign(campaign.toEntity())
        logActivity(
            title = "Campaign Brief Dibuat",
            description = "${campaign.name} untuk segmen ${campaign.segmentName} siap dijalankan.",
            category = "Kampanye"
        )
    }

    suspend fun deleteCampaign(campaign: Campaign) {
        dao.deleteCampaign(campaign.id)
        logActivity(
            title = "Kampanye Dihapus",
            description = "${campaign.name} telah dihapus dari Kampanye Saya.",
            category = "Kampanye"
        )
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun logActivity(title: String, description: String, category: String) {
        val now = System.currentTimeMillis()
        dao.insertNotification(
            ActivityEntity(
                id = "act-$now",
                title = title,
                description = description,
                timeLabel = "Baru saja",
                isUnread = true,
                category = category,
                createdAt = now
            )
        )
    }

    suspend fun resetDemoData(keepLoggedIn: Boolean = true) {
        dao.clearSegments()
        dao.clearCampaigns()
        dao.clearNotifications()
        dao.upsertUser(DemoSeedData.defaultUser(isLoggedIn = keepLoggedIn).toEntity())
        dao.upsertSegments(DemoSeedData.demoSegments().map { it.toEntity() })
        dao.upsertCampaigns(DemoSeedData.demoCampaigns().map { it.toEntity() })
        dao.insertNotifications(DemoSeedData.demoNotifications())
    }
}
