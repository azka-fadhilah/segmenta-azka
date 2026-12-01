package com.example

import com.example.data.local.DemoSeedData
import com.example.data.model.BudgetItem
import com.example.data.model.InsightPeriod
import com.example.data.model.SegmentBuilderDraft
import com.example.data.model.SegmentaEngine
import com.example.data.model.SegmentationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SegmentaEngineTest {

    @Test
    fun `draft metrics recalculate dynamically when criteria change`() {
        val narrowDraft = SegmentBuilderDraft(
            ageMin = 18,
            ageMax = 21,
            gender = "Perempuan",
            statuses = setOf("Mahasiswa"),
            locations = setOf("Jakarta"),
            interests = setOf("Eco-friendly")
        )
        val wideDraft = SegmentBuilderDraft(
            ageMin = 18,
            ageMax = 45,
            gender = "Semua",
            statuses = setOf("Mahasiswa", "Karyawan", "Wirausaha"),
            locations = setOf("Jakarta", "Bogor", "Depok", "Tangerang", "Bekasi"),
            interests = setOf("Eco-friendly", "Kuliner", "Musik")
        )

        val narrowSeg = SegmentaEngine.calculateDraftMetrics(narrowDraft)
        val wideSeg = SegmentaEngine.calculateDraftMetrics(wideDraft)

        assertTrue(wideSeg.audienceSize > narrowSeg.audienceSize)
        val narrowDistSum = narrowSeg.distribution.psikografis +
            narrowSeg.distribution.perilaku +
            narrowSeg.distribution.demografis +
            narrowSeg.distribution.geografis
        assertEquals(100, narrowDistSum)
    }

    @Test
    fun `campaign recommendations always sum to 100 percent for channels and budget`() {
        val demoSegments = DemoSeedData.demoSegments()
        demoSegments.forEach { seg ->
            val rec = SegmentaEngine.generateRecommendation(seg)
            assertEquals(100, rec.recommendedChannels.sumOf { it.percentage })
            assertEquals(100, rec.budgetAllocation.sumOf { it.percentage })
            assertTrue(rec.contentIdeas.size >= 3)
        }
    }

    @Test
    fun `edited demo segment dynamically updates persona and campaign recommendation`() {
        val original = DemoSeedData.demoSegments().first { it.id == "seg-mahasiswa-lingkungan" }
        val edited = original.copy(
            ageMin = 28,
            ageMax = 38,
            gender = "Laki-laki",
            primaryCategory = SegmentationCategory.PERILAKU,
            interests = listOf("Teknologi", "Kopi"),
            preferredPlatforms = listOf("LinkedIn", "YouTube")
        )

        val persona = SegmentaEngine.generatePersona(edited)
        val rec = SegmentaEngine.generateRecommendation(edited)

        assertNotEquals("Nadia", persona.name)
        assertTrue(persona.age in 28..38)
        assertEquals("LinkedIn", rec.recommendedChannels.first().platform)
        assertTrue(rec.contentIdeas.any { it.title.contains("Teknologi") })
    }

    @Test
    fun `rebalanceBudgetAllocation keeps total at 100 percent and respects bounds`() {
        var items = listOf(
            BudgetItem("Konten kreatif", 50, "coral"),
            BudgetItem("Iklan berbayar", 30, "purple"),
            BudgetItem("Kolaborator", 20, "blue")
        )

        repeat(10) {
            items = SegmentaEngine.rebalanceBudgetAllocation(items, changedIndex = 0, delta = 5)
            assertEquals(100, items.sumOf { it.percentage })
            assertTrue(items.all { it.percentage in 10..80 })
        }
        assertEquals(80, items[0].percentage)
        assertEquals(10, items[1].percentage)
        assertEquals(10, items[2].percentage)

        items = SegmentaEngine.rebalanceBudgetAllocation(items, changedIndex = 0, delta = -15)
        assertEquals(100, items.sumOf { it.percentage })
        assertEquals(65, items[0].percentage)
    }

    @Test
    fun `insight heatmap adapts to segment active time windows`() {
        val baseSeg = DemoSeedData.demoSegments().first()
        val morningSegments = listOf(
            baseSeg.copy(activeTimeWindow = "Pagi (07.00–09.00 WIB)"),
            baseSeg.copy(id = "s2", activeTimeWindow = "Pagi (07.00–09.00 WIB)")
        )
        val nightSegments = listOf(
            baseSeg.copy(activeTimeWindow = "Malam (19.00–21.00 WIB)"),
            baseSeg.copy(id = "s2", activeTimeWindow = "Malam (19.00–21.00 WIB)")
        )

        val morningHeatmap = SegmentaEngine.computeInsightHeatmap(morningSegments, InsightPeriod.DAYS_30)
        val nightHeatmap = SegmentaEngine.computeInsightHeatmap(nightSegments, InsightPeriod.DAYS_30)

        // Row 1 (09:00) should be higher for morningSegments than nightSegments
        assertTrue(morningHeatmap[1][1] > nightHeatmap[1][1])
    }

    @Test
    fun `insight summary handles empty and populated segment lists safely`() {
        val emptyMsg = SegmentaEngine.generateInsightSummary(
            segments = emptyList(),
            period = InsightPeriod.DAYS_30,
            peakDay = "Jumat",
            peakHour = "21"
        )
        assertTrue(emptyMsg.contains("Belum ada segmen"))

        val populatedMsg = SegmentaEngine.generateInsightSummary(
            segments = DemoSeedData.demoSegments(),
            period = InsightPeriod.DAYS_30,
            peakDay = "Jumat",
            peakHour = "21"
        )
        assertTrue(populatedMsg.contains("19.00–21.00 WIB"))
        assertTrue(populatedMsg.contains("Data Simulasi"))
    }
}
