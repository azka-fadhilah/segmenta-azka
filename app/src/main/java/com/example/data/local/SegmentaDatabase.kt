package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.EntityMappers.toEntity
import com.example.data.model.AudienceSegment
import com.example.data.model.BudgetItem
import com.example.data.model.Campaign
import com.example.data.model.CategoryDistribution
import com.example.data.model.ChannelAllocation
import com.example.data.model.ContentIdea
import com.example.data.model.SegmentationCategory
import com.example.data.model.User

@Database(
    entities = [
        UserProfileEntity::class,
        SegmentEntity::class,
        CampaignEntity::class,
        ActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SegmentaDatabase : RoomDatabase() {
    abstract fun segmentaDao(): SegmentaDao

    companion object {
        @Volatile
        private var INSTANCE: SegmentaDatabase? = null

        fun getInstance(context: Context): SegmentaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SegmentaDatabase::class.java,
                    "segmenta_local.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object DemoSeedData {
    fun defaultUser(isLoggedIn: Boolean = false): User = User(
        id = "active_user",
        name = "Raden Azka",
        email = "azka@segmenta.id",
        role = "Mahasiswa & Digital Strategist",
        avatarIndex = 0,
        isDemoMode = true,
        isLoggedIn = isLoggedIn
    )

    fun demoSegments(): List<AudienceSegment> {
        val now = System.currentTimeMillis()
        return listOf(
            AudienceSegment(
                id = "seg-mahasiswa-lingkungan",
                name = "Mahasiswa Peduli Lingkungan",
                primaryCategory = SegmentationCategory.PSIKOGRAFIS,
                ageMin = 18,
                ageMax = 24,
                gender = "Semua",
                statuses = listOf("Mahasiswa"),
                incomeLevels = listOf("< Rp3 jt", "Rp3–8 jt"),
                locations = listOf("Jakarta", "Depok", "Bogor", "Tangerang"),
                interests = listOf("Zero-waste", "Thrift", "Kopi lokal", "Aktivisme"),
                socialActivity = "Aktif harian",
                shoppingHabit = "Beli via e-commerce",
                activeTimeWindow = "Malam (19.00–21.00 WIB)",
                engagementFrequency = "Tinggi (>5x/hari)",
                preferredPlatforms = listOf("TikTok", "Instagram"),
                audienceSize = 482_000,
                matchScore = 88,
                engagementRate = 6.2,
                shareRate = 3.1,
                conversionRate = 4.1,
                distribution = CategoryDistribution(
                    psikografis = 42,
                    perilaku = 24,
                    demografis = 18,
                    geografis = 16
                ),
                summary = "Mahasiswa usia 18–24 tahun di Jabodetabek yang memiliki kepedulian tinggi terhadap gaya hidup berkelanjutan, gemar berburu thrift, kopi lokal, dan paling aktif berinteraksi di TikTok & Instagram pada malam hari.",
                isSimulationData = true,
                updatedAt = now
            ),
            AudienceSegment(
                id = "seg-pekerja-komuter",
                name = "Pekerja Muda Komuter",
                primaryCategory = SegmentationCategory.PERILAKU,
                ageMin = 23,
                ageMax = 32,
                gender = "Semua",
                statuses = listOf("Karyawan"),
                incomeLevels = listOf("Rp3–8 jt", "> Rp8 jt"),
                locations = listOf("Jakarta", "Bekasi", "Tangerang", "Depok"),
                interests = listOf("Produktivitas", "Kopi lokal", "Podcast", "Kuliner"),
                socialActivity = "Aktif harian",
                shoppingHabit = "Promo hunter",
                activeTimeWindow = "Pagi (07.00–09.00 WIB)",
                engagementFrequency = "Tinggi (>5x/hari)",
                preferredPlatforms = listOf("Instagram", "TikTok", "X / Twitter"),
                audienceSize = 360_000,
                matchScore = 82,
                engagementRate = 5.4,
                shareRate = 2.2,
                conversionRate = 4.8,
                distribution = CategoryDistribution(
                    psikografis = 26,
                    perilaku = 36,
                    demografis = 20,
                    geografis = 18
                ),
                summary = "Karyawan muda komuter KRL/MRT di koridor Jabodetabek yang mengonsumsi konten singkat saat perjalanan pagi dan sore serta responsif terhadap promo praktis dan solusi efisiensi waktu.",
                isSimulationData = true,
                updatedAt = now - 10_000
            ),
            AudienceSegment(
                id = "seg-keluarga-urban",
                name = "Keluarga Muda Urban",
                primaryCategory = SegmentationCategory.DEMOGRAFIS,
                ageMin = 27,
                ageMax = 38,
                gender = "Semua",
                statuses = listOf("Karyawan", "Wirausaha"),
                incomeLevels = listOf("> Rp8 jt"),
                locations = listOf("Jakarta", "Tangerang", "Bekasi"),
                interests = listOf("Parenting", "Kuliner", "Keuangan", "Kesehatan"),
                socialActivity = "Aktif harian",
                shoppingHabit = "Riset sebelum beli",
                activeTimeWindow = "Malam (19.00–21.00 WIB)",
                engagementFrequency = "Sedang (2–4x/hari)",
                preferredPlatforms = listOf("Instagram", "YouTube"),
                audienceSize = 295_000,
                matchScore = 79,
                engagementRate = 4.8,
                shareRate = 1.9,
                conversionRate = 3.6,
                distribution = CategoryDistribution(
                    psikografis = 28,
                    perilaku = 22,
                    demografis = 34,
                    geografis = 16
                ),
                summary = "Pasangan muda perkotaan dengan daya beli mapan yang melakukan riset mendalam lewat ulasan Instagram & YouTube sebelum memutuskan pembelian kebutuhan keluarga.",
                isSimulationData = true,
                updatedAt = now - 20_000
            ),
            AudienceSegment(
                id = "seg-kuliner-lokal",
                name = "Komunitas Kuliner Lokal",
                primaryCategory = SegmentationCategory.GEOGRAFIS,
                ageMin = 20,
                ageMax = 34,
                gender = "Semua",
                statuses = listOf("Mahasiswa", "Karyawan", "Wirausaha"),
                incomeLevels = listOf("Rp3–8 jt"),
                locations = listOf("Jakarta", "Bogor", "Depok"),
                interests = listOf("Kuliner", "Kopi lokal", "Wisata akhir pekan"),
                socialActivity = "Kreator konten",
                shoppingHabit = "Beli via e-commerce",
                activeTimeWindow = "Siang (12.00–15.00 WIB)",
                engagementFrequency = "Tinggi (>5x/hari)",
                preferredPlatforms = listOf("TikTok", "Instagram"),
                audienceSize = 210_000,
                matchScore = 75,
                engagementRate = 4.1,
                shareRate = 2.5,
                conversionRate = 3.2,
                distribution = CategoryDistribution(
                    psikografis = 32,
                    perilaku = 20,
                    demografis = 18,
                    geografis = 30
                ),
                summary = "Penjelajah kuliner dan kedai lokal di area Jakarta–Bogor–Depok yang gemar menyimpan rekomendasi tempat makan dan membagikan ulasan visual pendek.",
                isSimulationData = true,
                updatedAt = now - 30_000
            ),
            AudienceSegment(
                id = "seg-gamer-jabodetabek",
                name = "Gamer Kasual Jabodetabek",
                primaryCategory = SegmentationCategory.PERILAKU,
                ageMin = 17,
                ageMax = 27,
                gender = "Laki-laki",
                statuses = listOf("Mahasiswa", "Karyawan"),
                incomeLevels = listOf("< Rp3 jt", "Rp3–8 jt"),
                locations = listOf("Jakarta", "Bekasi", "Depok", "Tangerang"),
                interests = listOf("Gaming", "Musik", "Esports", "Teknologi"),
                socialActivity = "Aktif harian",
                shoppingHabit = "Promo hunter",
                activeTimeWindow = "Malam (19.00–21.00 WIB)",
                engagementFrequency = "Tinggi (>5x/hari)",
                preferredPlatforms = listOf("TikTok", "YouTube"),
                audienceSize = 178_000,
                matchScore = 71,
                engagementRate = 3.9,
                shareRate = 2.0,
                conversionRate = 2.9,
                distribution = CategoryDistribution(
                    psikografis = 30,
                    perilaku = 38,
                    demografis = 18,
                    geografis = 14
                ),
                summary = "Pemain gim kasual dan penggemar konten esports di Jabodetabek yang aktif menonton livestream malam hari serta tertarik dengan bundle promo digital.",
                isSimulationData = true,
                updatedAt = now - 40_000
            )
        )
    }

    fun demoCampaigns(): List<Campaign> {
        val now = System.currentTimeMillis()
        return listOf(
            Campaign(
                id = "camp-beresin-jejakmu",
                name = "Gerakan Kampus #BeresinJejakmu",
                goal = "Engagement & Advokasi Komunitas",
                brandOrOrg = "Komunitas Bumi Muda ID",
                segmentId = "seg-mahasiswa-lingkungan",
                segmentName = "Mahasiswa Peduli Lingkungan",
                keyMessage = "Satu langkah kecil bereskan jejakmu di kantin, satu perubahan besar untuk kampus hijau.",
                platforms = listOf("TikTok", "Instagram", "YouTube Shorts"),
                budgetIdr = 12_000_000L,
                period = "30 hari",
                briefSummary = "Kampanye aktivasi digital berbasis tantangan UGC untuk mahasiswa Jabodetabek guna mendorong budaya bawa tumbler dan memilah sampah di area nongkrong kampus.",
                targetAudienceSummary = "Mahasiswa 18–24 tahun di Jakarta, Depok, Bogor, Tangerang dengan minat zero-waste, thrift, dan kopi lokal.",
                kpis = listOf(
                    "Reach simulasi >= 350 rb impresi organik & berbayar",
                    "Engagement rate minimal 5,8% pada TikTok & Reels",
                    "Minimal 450 unggahan UGC menggunakan tagar #BeresinJejakmu"
                ),
                channelStrategy = listOf(
                    ChannelAllocation("TikTok", 45, "Video POV 15–20 detik & tantangan tagar"),
                    ChannelAllocation("Instagram", 35, "Reels kolaborasi BEM & Story polling"),
                    ChannelAllocation("YouTube Shorts", 20, "Repurpose video edukasi singkat")
                ),
                budgetAllocation = listOf(
                    BudgetItem("Konten kreatif", 50, "coral"),
                    BudgetItem("Iklan berbayar", 30, "purple"),
                    BudgetItem("Kolaborator", 20, "blue")
                ),
                contentIdeas = listOf(
                    ContentIdea(
                        id = "c-idea-1",
                        title = "POV sebelum vs sesudah nongkrong",
                        format = "Reels / TikTok 18 detik",
                        platform = "TikTok & Instagram",
                        communicationGoal = "Menunjukkan aksi nyata ramah lingkungan tanpa menggurui",
                        callToAction = "Tag 2 teman nongkrongmu!"
                    ),
                    ContentIdea(
                        id = "c-idea-2",
                        title = "Polling kebersihan meja kantin",
                        format = "Instagram Story Interaktif",
                        platform = "Instagram",
                        communicationGoal = "Memicu diskusi dan kesadaran bersama di lingkungan kampus",
                        callToAction = "Vote kondisi kantin kampusmu hari ini"
                    )
                ),
                status = "Aktif",
                createdAt = now - 50_000
            )
        )
    }

    fun demoNotifications(): List<ActivityEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            ActivityEntity(
                id = "notif-1",
                title = "Skor Segmen Tertinggi: 88/100",
                description = "Segmen Mahasiswa Peduli Lingkungan memiliki share rate 1,7x lebih tinggi pukul 19.00–21.00 WIB (Data Simulasi).",
                timeLabel = "Baru saja",
                isUnread = true,
                category = "Insight",
                createdAt = now
            ),
            ActivityEntity(
                id = "notif-2",
                title = "Kampanye #BeresinJejakmu Siap Dijalankan",
                description = "Alokasi anggaran 50% Konten Kreatif, 30% Iklan, 20% Kolaborator telah tersusun.",
                timeLabel = "2 jam lalu",
                isUnread = true,
                category = "Kampanye",
                createdAt = now - 7_200_000
            ),
            ActivityEntity(
                id = "notif-3",
                title = "Mode Demo Lokal Aktif",
                description = "Seluruh perubahan segmen dan kampanye disimpan lokal di perangkat Anda.",
                timeLabel = "Hari ini",
                isUnread = false,
                category = "Sistem",
                createdAt = now - 14_400_000
            )
        )
    }
}
