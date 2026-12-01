package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AgeBucket
import com.example.data.model.AudienceSegment
import com.example.data.model.BudgetItem
import com.example.data.model.CategoryDistribution
import com.example.data.model.InsightPeriod
import com.example.data.model.SegmentaEngine
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CategoryGeografis
import com.example.ui.theme.CategoryPerilaku
import com.example.ui.theme.CategoryPsikografis
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamDark

@Composable
fun HeroReachBarChart(modifier: Modifier = Modifier) {
    val heights = listOf(0.34f, 0.50f, 0.38f, 0.65f, 0.52f, 0.90f, 0.75f)
    Canvas(modifier = modifier) {
        val count = heights.size
        val gap = 6.dp.toPx()
        val barWidth = (size.width - gap * (count - 1)) / count
        val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        heights.forEachIndexed { idx, frac ->
            val bh = size.height * frac
            val left = idx * (barWidth + gap)
            val top = size.height - bh
            val brush = if (idx == 5) {
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF9680), CoralAccent),
                    startY = top,
                    endY = size.height
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.14f)),
                    startY = top,
                    endY = size.height
                )
            }
            if (idx == 5) {
                drawRoundRect(
                    color = CoralAccent.copy(alpha = 0.25f),
                    topLeft = Offset(left - 2.dp.toPx(), top - 2.dp.toPx()),
                    size = Size(barWidth + 4.dp.toPx(), bh + 4.dp.toPx()),
                    cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                )
            }
            drawRoundRect(
                brush = brush,
                topLeft = Offset(left, top),
                size = Size(barWidth, bh),
                cornerRadius = corner
            )
        }
    }
}

@Composable
fun SegmentDistributionDonutChart(
    distribution: CategoryDistribution,
    modifier: Modifier = Modifier
) {
    val slices = listOf(
        Triple("Psikografis", distribution.psikografis, CategoryPsikografis),
        Triple("Perilaku", distribution.perilaku, CategoryPerilaku),
        Triple("Demografis", distribution.demografis, CategoryDemografis),
        Triple("Geografis", distribution.geografis, CategoryGeografis)
    )
    val total = slices.sumOf { it.second }.coerceAtLeast(1)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 22.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                drawArc(
                    color = WarmCream,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth + 4.dp.toPx(), cap = StrokeCap.Round)
                )
                var startAngle = -90f
                val gapDegrees = 2.5f
                slices.forEach { (_, value, color) ->
                    val sweep = (value.toFloat() / total.toFloat()) * 360f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - gapDegrees).coerceAtLeast(2f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "4",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "kategori",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            slices.forEach { (label, pct, color) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(color, color.copy(alpha = 0.72f)))
                                )
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreRingIndicator(
    score: Int,
    ringColor: Color,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 500),
        label = "scoreRing"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = WarmCreamDark,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(ringColor, ringColor.copy(alpha = 0.75f))
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Composable
fun AgeDistributionBarChart(
    buckets: List<AgeBucket>,
    modifier: Modifier = Modifier
) {
    val maxPct = (buckets.maxOfOrNull { it.percentage } ?: 100).coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        buckets.forEach { bucket ->
            val fraction = (bucket.percentage.toFloat() / maxPct.toFloat()).coerceIn(0.12f, 1f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "${bucket.percentage}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (bucket.isPeak) CoralAccent else TextMuted,
                        fontWeight = if (bucket.isPeak) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    )
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .width(26.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (bucket.isPeak) {
                                    Brush.verticalGradient(listOf(Color(0xFFFF8F7A), CoralAccent))
                                } else {
                                    Brush.verticalGradient(listOf(MintSoft, DeepTealTint))
                                }
                            )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = bucket.ageLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (bucket.isPeak) TextPrimary else TextSecondary,
                        fontWeight = if (bucket.isPeak) FontWeight.Bold else FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
fun HorizontalProgressStatBar(
    label: String,
    percentage: Int,
    barColor: Color,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (percentage / 100f).coerceIn(0.04f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "progressStat"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(50))
                .background(WarmCreamDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor, barColor.copy(alpha = 0.72f))
                        )
                    )
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }
    }
}

@Composable
fun GroupedMetricsBarChart(
    segments: List<AudienceSegment>,
    period: InsightPeriod,
    selectedMetricIndex: Int? = null,
    modifier: Modifier = Modifier
) {
    val compared = segments.take(3)
    if (compared.isEmpty()) return

    val barColors = listOf(CategoryPsikografis, CategoryPerilaku, CategoryDemografis)
    val allMetrics = listOf("Reach", "Engage", "Share", "Konversi")
    val visibleMetricIndices = if (selectedMetricIndex != null && selectedMetricIndex in allMetrics.indices) {
        listOf(selectedMetricIndex)
    } else {
        allMetrics.indices.toList()
    }

    val periodScale = when (period) {
        InsightPeriod.DAYS_7 -> 0.88
        InsightPeriod.DAYS_30 -> 1.0
        InsightPeriod.DAYS_90 -> 1.12
    }

    fun rawMetricValue(seg: AudienceSegment, metricIndex: Int): Double {
        return when (metricIndex) {
            0 -> (seg.audienceSize / 5_000.0) * periodScale
            1 -> (seg.engagementRate * 12.0) * periodScale
            2 -> (seg.shareRate * 25.0) * periodScale
            else -> (seg.conversionRate * 14.0) * periodScale
        }
    }

    fun formattedMetricValue(seg: AudienceSegment, metricIndex: Int): String {
        val reachScaled = (seg.audienceSize * when (period) {
            InsightPeriod.DAYS_7 -> 0.35
            InsightPeriod.DAYS_30 -> 1.0
            InsightPeriod.DAYS_90 -> 2.4
        }).toInt()
        val engScaled = ((seg.engagementRate * when (period) {
            InsightPeriod.DAYS_7 -> 0.94
            InsightPeriod.DAYS_30 -> 1.0
            InsightPeriod.DAYS_90 -> 1.05
        }) * 10).toInt() / 10.0
        val shareScaled = ((seg.shareRate * when (period) {
            InsightPeriod.DAYS_7 -> 0.92
            InsightPeriod.DAYS_30 -> 1.0
            InsightPeriod.DAYS_90 -> 1.08
        }) * 10).toInt() / 10.0
        val convScaled = ((seg.conversionRate * when (period) {
            InsightPeriod.DAYS_7 -> 0.90
            InsightPeriod.DAYS_30 -> 1.0
            InsightPeriod.DAYS_90 -> 1.06
        }) * 10).toInt() / 10.0

        return when (metricIndex) {
            0 -> SegmentaEngine.formatAudienceCount(reachScaled)
            1 -> "${engScaled.toString().replace('.', ',')}% Eng"
            2 -> "${shareScaled.toString().replace('.', ',')}x Share"
            else -> "${convScaled.toString().replace('.', ',')}% Konv"
        }
    }

    val maxVal = visibleMetricIndices
        .flatMap { m -> compared.map { rawMetricValue(it, m) } }
        .maxOrNull()?.coerceAtLeast(1.0) ?: 100.0

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val lines = 4
                for (i in 0..lines) {
                    val y = (size.height - 24.dp.toPx()) * (i / lines.toFloat())
                    drawLine(
                        color = Color(0xFFEBE3D3),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                visibleMetricIndices.forEach { metricIdx ->
                    val metricName = allMetrics[metricIdx]
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (visibleMetricIndices.size == 1) 14.dp else 4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            compared.forEachIndexed { segIdx, seg ->
                                val frac = (rawMetricValue(seg, metricIdx) / maxVal).toFloat().coerceIn(0.12f, 1f)
                                val baseCol = barColors.getOrElse(segIdx) { DeepTeal }
                                Box(
                                    modifier = Modifier
                                        .width(if (visibleMetricIndices.size == 1) 28.dp else 13.dp)
                                        .fillMaxHeight(frac)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(baseCol, baseCol.copy(alpha = 0.72f))
                                            )
                                        )
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = metricName,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            compared.forEachIndexed { idx, seg ->
                val baseCol = barColors.getOrElse(idx) { DeepTeal }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(baseCol)
                        )
                        Text(
                            text = seg.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    val metricReadout = if (selectedMetricIndex != null) {
                        formattedMetricValue(seg, selectedMetricIndex)
                    } else {
                        "${formattedMetricValue(seg, 0)} • ${formattedMetricValue(seg, 1)}"
                    }
                    Text(
                        text = metricReadout,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveHoursHeatmap(
    heatmapValues: List<List<Int>>,
    selectedCell: Pair<Int, Int>?,
    onSelectCell: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hours = listOf("06", "09", "12", "15", "18", "21")
    val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        hours.forEachIndexed { rIdx, hour ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = hour,
                    modifier = Modifier.width(22.dp),
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                days.forEachIndexed { cIdx, _ ->
                    val score = heatmapValues.getOrNull(rIdx)?.getOrNull(cIdx) ?: 20
                    val alpha = (0.12f + (score / 100f) * 0.88f).coerceIn(0.12f, 1.0f)
                    val isSelected = selectedCell == (rIdx to cIdx)
                    val cellColor = if (score < 25) WarmCreamDark else CoralAccent.copy(alpha = alpha)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(cellColor)
                            .then(
                                if (isSelected) Modifier.border(2.dp, DeepTeal, RoundedCornerShape(7.dp))
                                else if (score >= 80) Modifier.border(0.75.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                                else Modifier
                            )
                            .clickable { onSelectCell(rIdx, cIdx) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Spacer(Modifier.width(22.dp))
            days.forEach { day ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            }
        }
    }
}

@Composable
fun StackedBudgetBar(
    items: List<BudgetItem>,
    modifier: Modifier = Modifier
) {
    val colorFor: (String) -> Color = { key ->
        when (key) {
            "coral" -> CoralAccent
            "purple" -> CategoryGeografis
            "blue" -> CategoryPerilaku
            else -> CategoryPsikografis
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val baseCol = colorFor(item.colorKey)
                Box(
                    modifier = Modifier
                        .weight(item.percentage.coerceAtLeast(1).toFloat())
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(baseCol, baseCol.copy(alpha = 0.78f))
                            )
                        )
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(colorFor(item.colorKey))
                    )
                    Column {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                        Text(
                            text = "${item.percentage}%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
