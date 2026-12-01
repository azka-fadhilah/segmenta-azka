package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AudienceSegment
import com.example.data.model.InsightPeriod
import com.example.data.model.SegmentaEngine
import com.example.ui.components.ActiveHoursHeatmap
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.GroupedMetricsBarChart
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream

@Composable
fun InsightScreen(
    segments: List<AudienceSegment>,
    period: InsightPeriod,
    onPeriodChange: (InsightPeriod) -> Unit,
    onOpenAiAssistant: () -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    // 6 rows (06, 09, 12, 15, 18, 21) x 7 cols (Sen..Min)
    val heatmapValues = remember(period, segments) {
        SegmentaEngine.computeInsightHeatmap(segments, period)
    }

    var selectedMetricFilter by remember { mutableStateOf<Int?>(null) }
    var manualSelectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val hours = listOf("06.00", "09.00", "12.00", "15.00", "18.00", "21.00")
    val daysFull = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    val daysShort = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    val (peakRow, peakCol) = remember(heatmapValues) {
        var maxR = 5
        var maxC = 4
        var maxVal = -1
        heatmapValues.forEachIndexed { r, row ->
            row.forEachIndexed { c, v ->
                if (v > maxVal) {
                    maxVal = v; maxR = r; maxC = c
                }
            }
        }
        maxR to maxC
    }
    val activeSelectedCell = manualSelectedCell ?: (peakRow to peakCol)

    val computedInsight = remember(segments, period, peakRow, peakCol) {
        SegmentaEngine.generateInsightSummary(
            segments = segments,
            period = period,
            peakDay = daysFull[peakCol],
            peakHour = hours[peakRow].substringBefore(".")
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .segmentaWarmBackdrop(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Insight Segmen",
                            style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                        )
                        Text(
                            text = "Bandingkan performa antar segmen",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                    DataSimulationBadge()
                }
            }

            // Period filter chips (7 hari, 30 hari, 90 hari)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InsightPeriod.entries.forEach { p ->
                        SelectableChip(
                            label = p.label,
                            selected = period == p,
                            activeColor = DeepTeal,
                            onClick = { onPeriodChange(p) }
                        )
                    }
                }
            }

            // Grouped bar chart: Perbandingan metrik
            item {
                Text(
                    text = "Perbandingan metrik",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val metricOptions = listOf(
                        null to "Semua",
                        0 to "Reach",
                        1 to "Engage",
                        2 to "Share",
                        3 to "Konversi"
                    )
                    metricOptions.forEach { (idx, label) ->
                        SelectableChip(
                            label = label,
                            selected = selectedMetricFilter == idx,
                            activeColor = DeepTeal,
                            onClick = { selectedMetricFilter = idx }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    if (segments.isEmpty()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada data segmen untuk dibandingkan.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    } else {
                        GroupedMetricsBarChart(
                            segments = segments.sortedByDescending { it.matchScore },
                            period = period,
                            selectedMetricIndex = selectedMetricFilter,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            // Heatmap: Jam aktif audiens
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jam aktif audiens",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    val (r, c) = activeSelectedCell
                    val valScore = heatmapValues.getOrNull(r)?.getOrNull(c) ?: 0
                    Text(
                        text = "${daysShort[c]} ${hours[r]} WIB • Indeks $valScore",
                        style = MaterialTheme.typography.labelMedium.copy(color = CoralAccent)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    ActiveHoursHeatmap(
                        heatmapValues = heatmapValues,
                        selectedCell = activeSelectedCell,
                        onSelectCell = { r, c -> manualSelectedCell = r to c },
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Insight Segmenta AI Card (matching PDF Page 6)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MintSoft.copy(alpha = 0.72f)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DeepTealDark,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Insight Segmenta AI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DeepTealDark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Text(
                            text = computedInsight,
                            style = MaterialTheme.typography.bodyMedium.copy(color = DeepTealDark)
                        )

                        Button(
                            onClick = onOpenAiAssistant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("insight_open_ai_button"),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Diskusi Strategi dengan Segmenta AI")
                        }
                    }
                }
            }
        }
    }
}
