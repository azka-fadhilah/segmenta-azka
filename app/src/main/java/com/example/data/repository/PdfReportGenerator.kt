package com.example.data.repository

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AudiencePersona
import com.example.data.model.AudienceSegment
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecommendation
import com.example.data.model.SegmentaEngine
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    fun generateSegmentReportToCache(
        context: Context,
        segment: AudienceSegment,
        persona: AudiencePersona,
        recommendation: CampaignRecommendation,
        insightText: String,
        campaign: Campaign? = null
    ): Uri {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = segment.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val outFile = File(reportsDir, "Segmenta_Laporan_${safeName}.pdf")
        FileOutputStream(outFile).use { fos ->
            writePdfReport(
                outputStream = fos,
                segment = segment,
                persona = persona,
                recommendation = recommendation,
                insightText = insightText,
                campaign = campaign
            )
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    fun writeSegmentReportToUri(
        context: Context,
        uri: Uri,
        segment: AudienceSegment,
        persona: AudiencePersona,
        recommendation: CampaignRecommendation,
        insightText: String,
        campaign: Campaign? = null
    ) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
            writePdfReport(
                outputStream = os,
                segment = segment,
                persona = persona,
                recommendation = recommendation,
                insightText = insightText,
                campaign = campaign
            )
        } ?: error("Tidak dapat membuka lokasi tujuan file PDF.")
    }

    private fun writePdfReport(
        outputStream: OutputStream,
        segment: AudienceSegment,
        persona: AudiencePersona,
        recommendation: CampaignRecommendation,
        insightText: String,
        campaign: Campaign?
    ) {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas

        val tealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#104F5C") }
        val coralPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF6B50") }
        val creamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F7F2E8") }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5DEC9")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitleWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8ECEF")
            textSize = 10.5f
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#104F5C")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A2E33")
            textSize = 10f
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#104F5C")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D6F74")
            textSize = 9.5f
        }

        // Cream page background
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), creamPaint)

        // Header banner
        canvas.drawRoundRect(
            RectF(MARGIN, 28f, PAGE_WIDTH - MARGIN, 108f),
            14f,
            14f,
            tealPaint
        )
        canvas.drawText("SEGMENTA — LAPORAN SEGMENTASI & KAMPANYE", MARGIN + 18f, 56f, titlePaint)
        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        canvas.drawText(
            "Segmen: ${segment.name}  •  Dibuat: $dateStr  •  Data Simulasi",
            MARGIN + 18f,
            76f,
            subtitleWhitePaint
        )

        // Score badge inside header
        val badgeRect = RectF(PAGE_WIDTH - MARGIN - 118f, 44f, PAGE_WIDTH - MARGIN - 16f, 90f)
        canvas.drawRoundRect(badgeRect, 12f, 12f, coralPaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SKOR ${segment.matchScore}/100", badgeRect.centerX(), 64f, badgeTextPaint)
        badgeTextPaint.textSize = 8.5f
        canvas.drawText(recommendation.feasibilityLabel, badgeRect.centerX(), 80f, badgeTextPaint)

        var y = 126f
        val contentWidth = PAGE_WIDTH - (MARGIN * 2)

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 44f) {
                drawFooter(canvas, mutedPaint)
                pdf.finishPage(page)
                page = pdf.startPage(pageInfo)
                canvas = page.canvas
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), creamPaint)
                y = 36f
            }
        }

        fun drawCardSection(title: String, lines: List<Pair<String, Boolean>>) {
            val wrapped = mutableListOf<Pair<String, Boolean>>()
            lines.forEach { (txt, isBold) ->
                val p = if (isBold) bodyBoldPaint else bodyPaint
                wrapText(txt, p, contentWidth - 28f).forEach { wLine ->
                    wrapped.add(wLine to isBold)
                }
            }
            val height = 34f + wrapped.size * 14f + 12f
            ensureSpace(height)
            val cardRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + height)
            canvas.drawRoundRect(cardRect, 12f, 12f, cardPaint)
            canvas.drawRoundRect(cardRect, 12f, 12f, borderPaint)
            canvas.drawText(title, MARGIN + 14f, y + 22f, sectionTitlePaint)
            var ly = y + 40f
            wrapped.forEach { (lineText, isBold) ->
                canvas.drawText(lineText, MARGIN + 14f, ly, if (isBold) bodyBoldPaint else bodyPaint)
                ly += 14f
            }
            y += height + 12f
        }

        // 1. Ringkasan Segmen & Ukuran Audiens
        drawCardSection(
            title = "1. Ringkasan & Kriteria Segmentasi",
            lines = listOf(
                "Nama Segmen: ${segment.name} (${segment.primaryCategory.displayName})" to true,
                "Ukuran Audiens: ${SegmentaEngine.formatAudienceCount(segment.audienceSize)}  |  Skor Kecocokan: ${segment.matchScore}/100  |  Engagement: ${segment.engagementRate}%  |  Share Rate: ${segment.shareRate}x" to false,
                "Demografis: Usia ${segment.ageMin}–${segment.ageMax} tahun, Gender ${segment.gender}, Status: ${segment.statuses.joinToString(", ").ifBlank { "-" }}, Pendapatan: ${segment.incomeLevels.joinToString(", ").ifBlank { "-" }}" to false,
                "Geografis: ${segment.locations.joinToString(", ").ifBlank { "Lintas wilayah" }}" to false,
                "Psikografis (Minat): ${segment.interests.joinToString(", ").ifBlank { "-" }}" to false,
                "Perilaku: ${segment.socialActivity}, ${segment.shoppingHabit}, Aktif ${segment.activeTimeWindow}, Platform: ${segment.preferredPlatforms.joinToString(", ")}" to false
            )
        )

        // 2. Persona Audiens
        drawCardSection(
            title = "2. Persona Audiens Utama",
            lines = listOf(
                "${persona.name}, ${persona.age} tahun — ${persona.headline}" to true,
                persona.bio to false,
                "Platform Paling Aktif: ${persona.topPlatforms.joinToString(" | ") { "${it.platform} ${it.percentage}%" }}" to false,
                "Tag Minat & Perilaku: ${(persona.interestTags + persona.behaviorTags).joinToString(", ")}" to false
            )
        )

        // 3. Insight Utama
        drawCardSection(
            title = "3. Insight Utama & Evaluasi Kelayakan",
            lines = listOf(
                "Kelayakan Kampanye: ${recommendation.feasibilityLabel} — ${recommendation.feasibilityReason}" to true,
                insightText to false
            )
        )

        // 4. Rekomendasi Kanal & Alokasi Anggaran
        val channelLines = recommendation.recommendedChannels.map {
            "• ${it.platform}: ${it.percentage}% (${it.formatNote})" to false
        }
        val budgetTotal = recommendation.budgetAllocation.sumOf { it.percentage }
        val budgetSummary = recommendation.budgetAllocation.joinToString("  |  ") {
            "${it.label}: ${it.percentage}%"
        }
        drawCardSection(
            title = "4. Rekomendasi Kanal & Alokasi Anggaran ($budgetTotal%)",
            lines = listOf("Kanal Komunikasi Disarankan:" to true) +
                channelLines +
                listOf("Alokasi Anggaran (Total $budgetTotal%): $budgetSummary" to true)
        )

        // 5. Ide Konten
        val ideaLines = recommendation.contentIdeas.flatMapIndexed { idx, idea ->
            listOf(
                "${idx + 1}. ${idea.title} [${idea.format} • ${idea.platform}]" to true,
                "   Tujuan: ${idea.communicationGoal} | CTA: ${idea.callToAction}" to false
            )
        }
        drawCardSection(
            title = "5. Ide Konten Kampanye",
            lines = ideaLines
        )

        // 6. Brief Kampanye (jika dicetak dari Campaign Brief)
        if (campaign != null) {
            drawCardSection(
                title = "6. Campaign Brief: ${campaign.name}",
                lines = listOf(
                    "Brand/Organisasi: ${campaign.brandOrOrg}  |  Tujuan: ${campaign.goal}  |  Periode: ${campaign.period}  |  Anggaran: ${SegmentaEngine.formatCurrencyIdr(campaign.budgetIdr)}" to true,
                    "Key Message: \"${campaign.keyMessage}\"" to false,
                    "Ringkasan: ${campaign.briefSummary}" to false,
                    "KPI Rekomendasi: ${campaign.kpis.joinToString("; ")}" to false
                )
            )
        }

        drawFooter(canvas, mutedPaint)
        pdf.finishPage(page)

        pdf.writeTo(outputStream)
        pdf.close()
    }

    private fun drawFooter(canvas: Canvas, paint: Paint) {
        canvas.drawText(
            "Dihasilkan oleh SEGMENTA — Smart Audience Segmentation & Campaign Planner (Data Simulasi)",
            MARGIN,
            PAGE_HEIGHT - 20f,
            paint
        )
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
