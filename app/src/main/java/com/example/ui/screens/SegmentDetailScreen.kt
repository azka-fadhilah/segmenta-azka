package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudienceSegment
import com.example.data.model.SegmentaEngine
import com.example.ui.components.AgeDistributionBarChart
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.HorizontalProgressStatBar
import com.example.ui.components.PersonaAvatarIllustration
import com.example.ui.components.SegmentaHeroSurface
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SegmentDetailScreen(
    segment: AudienceSegment?,
    onBack: () -> Unit,
    onEdit: (AudienceSegment) -> Unit,
    onUseForCampaign: (AudienceSegment) -> Unit,
    onAskAi: (AudienceSegment) -> Unit,
    onExportPdf: (AudienceSegment) -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    if (segment == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Segmen tidak ditemukan", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onBack) { Text("Kembali") }
            }
        }
        return
    }

    val persona = remember(segment) { SegmentaEngine.generatePersona(segment) }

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
                top = 12.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = TextPrimary
                            )
                        }
                        Text(
                            text = "Detail Segmen",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onEdit(segment) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit segmen", tint = DeepTeal)
                        }
                        IconButton(onClick = { onExportPdf(segment) }) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Ekspor PDF", tint = CoralAccent)
                        }
                    }
                }
            }

            // Hero Persona Card (matching PDF Page 5, HD depth)
            item {
                SegmentaHeroSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PersonaAvatarIllustration(
                                avatarIndex = persona.avatarIndex,
                                size = 84.dp,
                                ringColor = segment.primaryCategory.color
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PERSONA UTAMA",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = CategoryDemografis,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${persona.name}, ${persona.age} tahun",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = segment.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = segment.primaryCategory.displayName,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = CoralAccent
                                    ) {
                                        Text(
                                            text = "Skor ${segment.matchScore}/100",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PersonaStatItem(
                                value = SegmentaEngine.formatAudienceCount(segment.audienceSize),
                                label = "Ukuran"
                            )
                            PersonaStatItem(
                                value = "${segment.engagementRate.toString().replace('.', ',')}%",
                                label = "Engagement"
                            )
                            PersonaStatItem(
                                value = "${segment.shareRate.toString().replace('.', ',')}x",
                                label = "Share rate"
                            )
                        }
                    }
                }
            }

            // Ringkasan + Simulasi badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Distribusi usia",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    DataSimulationBadge()
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    AgeDistributionBarChart(
                        buckets = persona.ageDistribution,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }

            // Platform paling aktif
            item {
                Text(
                    text = "Platform paling aktif",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        persona.topPlatforms.forEach { p ->
                            HorizontalProgressStatBar(
                                label = p.platform,
                                percentage = p.percentage,
                                barColor = Color(p.colorHex)
                            )
                        }
                    }
                }
            }

            // Minat & perilaku
            item {
                Text(
                    text = "Minat & perilaku",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            persona.interestTags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = DeepTeal
                                ) {
                                    Text(
                                        text = tag,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            persona.behaviorTags.forEach { bTag ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, WarmBorder)
                                ) {
                                    Text(
                                        text = bTag,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
                                    )
                                }
                            }
                        }

                        Text(
                            text = persona.bio,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            }

            // Primary CTAs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onUseForCampaign(segment) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("use_for_campaign_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Gunakan untuk Kampanye",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAskAi(segment) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_ask_ai_button"),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, DeepTeal)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Segmenta AI", color = DeepTeal)
                        }

                        OutlinedButton(
                            onClick = { onExportPdf(segment) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_export_pdf_button"),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, DeepTeal)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor PDF", color = DeepTeal)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonaStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.78f))
        )
    }
}
