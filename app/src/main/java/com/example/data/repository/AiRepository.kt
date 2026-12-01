package com.example.data.repository

import com.example.data.model.AudiencePersona
import com.example.data.model.AudienceSegment
import com.example.data.model.CampaignRecommendation
import com.example.data.model.SegmentaEngine
import kotlinx.coroutines.delay

/**
 * Kontrak repositori AI untuk Segmenta AI.
 * Saat Firebase AI Logic (Gemini) belum diaktifkan, aplikasi menggunakan
 * PlaceholderSegmentaAiRepository yang menghasilkan analisis terstruktur berbasis data segmen lokal.
 */
interface SegmentaAiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun analyzeSegment(
        segment: AudienceSegment?,
        persona: AudiencePersona?,
        recommendation: CampaignRecommendation?,
        userPrompt: String
    ): Result<String>
}

class PlaceholderSegmentaAiRepository : SegmentaAiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun analyzeSegment(
        segment: AudienceSegment?,
        persona: AudiencePersona?,
        recommendation: CampaignRecommendation?,
        userPrompt: String
    ): Result<String> {
        delay(450L)

        if (segment == null) {
            return Result.success(
                "[Respons Contoh • Memerlukan Firebase AI Logic untuk Gemini langsung]\n\n" +
                    "Data segmen belum dipilih atau masih kosong, sehingga rekomendasi masih bersifat perkiraan umum. " +
                    "Silakan buat atau pilih satu segmen audiens terlebih dahulu agar Segmenta AI dapat menganalisis karakteristik, kebutuhan, kanal terbaik, serta ide konten yang relevan."
            )
        }

        val criteriaCount = listOf(
            segment.statuses.isNotEmpty(),
            segment.incomeLevels.isNotEmpty(),
            segment.locations.isNotEmpty(),
            segment.interests.isNotEmpty(),
            segment.preferredPlatforms.isNotEmpty()
        ).count { it }

        val sparsityNotice = if (criteriaCount < 3) {
            "⚠️ Catatan Kelengkapan Data: Kriteria segmen '${segment.name}' masih terbatas ($criteriaCount dari 5 dimensi utama terisi), sehingga rekomendasi berikut masih bersifat perkiraan awal.\n\n"
        } else {
            ""
        }

        val lowerPrompt = userPrompt.lowercase()
        val personaName = persona?.name ?: "Audiens Utama"
        val personaAge = persona?.age ?: ((segment.ageMin + segment.ageMax) / 2)
        val topPlatform = recommendation?.recommendedChannels?.firstOrNull()?.platform
            ?: segment.preferredPlatforms.firstOrNull()
            ?: "TikTok"
        val secondPlatform = recommendation?.recommendedChannels?.getOrNull(1)?.platform
            ?: segment.preferredPlatforms.getOrNull(1)
            ?: "Instagram"
        val interestsText = segment.interests.ifEmpty { listOf("gaya hidup & edukasi") }.joinToString(", ")
        val locationsText = segment.locations.ifEmpty { listOf("area urban Indonesia") }.joinToString(", ")
        val sizeFormatted = SegmentaEngine.formatAudienceCount(segment.audienceSize)

        val body = when {
            lowerPrompt.contains("key message") || lowerPrompt.contains("pesan") -> {
                buildString {
                    appendLine("✍️ Rekomendasi Key Message untuk ${segment.name}")
                    appendLine("• Pesan Utama: \"Solusi relevan dan praktis untuk keseharianmu—dirancang khusus bagi kamu yang peduli pada $interestsText.\"")
                    appendLine("• Sudut Pandang Komunikasi: Gunakan bahasa yang akrab untuk usia ${segment.ageMin}–${segment.ageMax} tahun ($personaName, $personaAge thn) tanpa terkesan menggurui.")
                    appendLine("• Bukti Pendukung: Tekankan transparansi nilai, manfaat langsung, dan cerita komunitas di $locationsText.")
                    appendLine("• Call to Action: Ajak audiens ikut berpartisipasi melalui polling atau tantangan singkat di $topPlatform.")
                }
            }

            lowerPrompt.contains("platform") || lowerPrompt.contains("jam") || lowerPrompt.contains("waktu") -> {
                buildString {
                    appendLine("📡 Strategi Kanal & Waktu Publikasi (${segment.name})")
                    recommendation?.recommendedChannels?.forEach { ch ->
                        appendLine("• ${ch.platform} (${ch.percentage}%): ${ch.formatNote}")
                    }
                    appendLine("• Jam Publikasi Optimal: ${segment.activeTimeWindow} dengan frekuensi interaksi ${segment.engagementFrequency}.")
                    appendLine("• Pola Engagement: Share rate tercatat ${segment.shareRate.toString().replace('.', ',')}x dan engagement rate ${segment.engagementRate.toString().replace('.', ',')}% (Data Simulasi).")
                }
            }

            lowerPrompt.contains("ide konten") || lowerPrompt.contains("konten") -> {
                buildString {
                    appendLine("🎬 Ide Konten Prioritas untuk ${segment.name}")
                    recommendation?.contentIdeas?.forEachIndexed { idx, idea ->
                        appendLine("${idx + 1}. ${idea.title} (${idea.format} • ${idea.platform})")
                        appendLine("   Tujuan: ${idea.communicationGoal}")
                        appendLine("   CTA: ${idea.callToAction}")
                    }
                }
            }

            else -> {
                buildString {
                    appendLine("📊 Analisis Komprehensif Segmen: ${segment.name}")
                    appendLine("• Karakteristik & Persona: Diwakili oleh $personaName ($personaAge tahun) dari kelompok ${segment.statuses.joinToString("/").ifBlank { "umum" }} di $locationsText. Estimasi ukuran $sizeFormatted dengan skor kecocokan ${segment.matchScore}/100.")
                    appendLine("• Kebutuhan Audiens: Menginginkan konten dan produk yang selaras dengan minat ($interestsText) serta sesuai kebiasaan belanja '${segment.shoppingHabit}'.")
                    appendLine("• Insight Perilaku: Aktif pada ${segment.activeTimeWindow} dengan engagement ${segment.engagementRate.toString().replace('.', ',')}% dan share rate ${segment.shareRate.toString().replace('.', ',')}x.")
                    appendLine("• Platform & Strategi Kampanye: Prioritaskan $topPlatform dan $secondPlatform. Fokuskan 50% porsi pada konten kreatif otentik, perkuat dengan iklan berbayar tertarget dan kolaborator mikro.")
                    appendLine("• Rekomendasi Key Message: \"Jadikan pilihanmu bermakna dan relevan setiap hari bersama komunitas $locationsText.\"")
                }
            }
        }

        return Result.success(
            "$sparsityNotice$body\n\n—\n[Simulasi Segmenta AI • Untuk analisis generatif real-time dengan Gemini, aktifkan Firebase AI Logic]"
        )
    }
}
