package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AudienceSegment
import com.example.data.model.BudgetItem
import com.example.data.model.Campaign
import com.example.data.model.ContentIdea
import com.example.data.model.SegmentaEngine
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.HorizontalProgressStatBar
import com.example.ui.components.SegmentaHeroSurface
import com.example.ui.components.StackedBudgetBar
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryGeografis
import com.example.ui.theme.CategoryPerilaku
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CampaignHubScreen(
    segments: List<AudienceSegment>,
    selectedSegment: AudienceSegment?,
    campaigns: List<Campaign>,
    initialShowCreateSheet: Boolean = false,
    onConsumeCreateTrigger: () -> Unit = {},
    onSelectSegment: (String) -> Unit,
    onCreateCampaign: (
        name: String,
        goal: String,
        brandOrOrg: String,
        segment: AudienceSegment,
        keyMessage: String,
        platforms: List<String>,
        budgetIdr: Long,
        period: String,
        budgetAllocation: List<BudgetItem>,
        onDone: (Campaign) -> Unit
    ) -> Unit,
    onDeleteCampaign: (Campaign) -> Unit,
    onExportSegmentPdf: (AudienceSegment, Campaign?) -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    var activeSubTab by remember { mutableStateOf(0) } // 0 = Rekomendasi, 1 = Kampanye Saya
    var showCreateForm by remember { mutableStateOf(initialShowCreateSheet) }
    var activeBriefCampaign by remember { mutableStateOf<Campaign?>(null) }
    var segmentMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(initialShowCreateSheet) {
        if (initialShowCreateSheet) {
            showCreateForm = true
        }
    }

    val recommendation = remember(selectedSegment) {
        selectedSegment?.let { SegmentaEngine.generateRecommendation(it) }
    }
    var customBudgetAllocation by remember(selectedSegment?.id, recommendation) {
        mutableStateOf(recommendation?.budgetAllocation ?: emptyList())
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
            // Header + SubTab Toggle
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeSubTab == 0) "Rekomendasi Kampanye" else "Kampanye Saya",
                                style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = if (activeSubTab == 0) {
                                    "Berdasarkan segmen: ${selectedSegment?.name ?: "Belum dipilih"}"
                                } else {
                                    "${campaigns.size} campaign brief tersimpan"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                        DataSimulationBadge()
                    }

                    // Segmented switch
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardWhite,
                        border = BorderStroke(1.dp, WarmBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            listOf("Rekomendasi", "Kampanye Saya (${campaigns.size})").forEachIndexed { idx, title ->
                                val selected = activeSubTab == idx
                                Surface(
                                    onClick = { activeSubTab = idx },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) DeepTeal else Color.Transparent
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (selected) Color.White else TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeSubTab == 0) {
                // Segment switcher
                if (segments.isNotEmpty()) {
                    item {
                        Box {
                            Surface(
                                onClick = { segmentMenuExpanded = true },
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, WarmBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Segmen aktif: ${selectedSegment?.name ?: "-"}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = DeepTeal)
                                    )
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Pilih segmen", tint = DeepTeal)
                                }
                            }
                            DropdownMenu(
                                expanded = segmentMenuExpanded,
                                onDismissRequest = { segmentMenuExpanded = false }
                            ) {
                                segments.forEach { seg ->
                                    DropdownMenuItem(
                                        text = { Text("${seg.name} (Skor ${seg.matchScore})") },
                                        onClick = {
                                            segmentMenuExpanded = false
                                            onSelectSegment(seg.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (recommendation == null || selectedSegment == null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = "Pilih atau buat segmen terlebih dahulu untuk melihat rekomendasi kampanye.",
                                modifier = Modifier.padding(24.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                } else {
                    // A. Skor kecocokan kampanye (matching PDF Page 7, HD hero)
                    item {
                        SegmentaHeroSurface(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Skor kecocokan",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)) {
                                                append("${recommendation.matchScore}")
                                            }
                                            withStyle(SpanStyle(fontSize = 18.sp, color = Color.White.copy(alpha = 0.75f))) {
                                                append(" /100")
                                            }
                                        }
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = CoralAccent
                                    ) {
                                        Text(
                                            text = recommendation.feasibilityLabel,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = recommendation.feasibilityReason,
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f))
                                    )
                                }
                            }
                        }
                    }

                    // B. Kanal yang disarankan
                    item {
                        Text(
                            text = "Kanal yang disarankan",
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
                            val barColors = listOf(CoralAccent, CategoryGeografis, CategoryPerilaku)
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                recommendation.recommendedChannels.forEachIndexed { idx, ch ->
                                    HorizontalProgressStatBar(
                                        label = ch.platform,
                                        percentage = ch.percentage,
                                        barColor = barColors.getOrElse(idx) { DeepTeal },
                                        subtitle = ch.formatNote
                                    )
                                }
                            }
                        }
                    }

                    // C. Alokasi anggaran (100% & interaktif)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Alokasi anggaran",
                                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                            )
                            if (customBudgetAllocation != recommendation.budgetAllocation) {
                                TextButton(onClick = { customBudgetAllocation = recommendation.budgetAllocation }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset")
                                }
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
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StackedBudgetBar(items = customBudgetAllocation)
                                InteractiveBudgetAdjusters(
                                    items = customBudgetAllocation,
                                    onAdjust = { index, delta ->
                                        customBudgetAllocation = SegmentaEngine.rebalanceBudgetAllocation(
                                            items = customBudgetAllocation,
                                            changedIndex = index,
                                            delta = delta
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // D. Ide konten
                    item {
                        Text(
                            text = "Ide konten",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                        )
                    }

                    items(recommendation.contentIdeas.indices.toList(), key = { recommendation.contentIdeas[it].id }) { idx ->
                        val idea = recommendation.contentIdeas[idx]
                        ContentIdeaCard(number = idx + 1, idea = idea)
                    }

                    // Bottom Action Buttons: Ekspor PDF & Buat Kampanye
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onExportSegmentPdf(selectedSegment, null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("export_pdf_button"),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.4.dp, DeepTeal)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ekspor PDF", color = DeepTeal, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showCreateForm = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("open_create_campaign_button"),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                            ) {
                                Text("Buat Kampanye", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Kampanye Saya List
                item {
                    Button(
                        onClick = { showCreateForm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("new_campaign_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Buat Kampanye Baru", fontWeight = FontWeight.Bold)
                    }
                }

                if (campaigns.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Belum ada kampanye", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Buat kampanye pertamamu untuk menghasilkan campaign brief lengkap dan KPI yang direkomendasikan.",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                } else {
                    items(campaigns, key = { it.id }) { camp ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { activeBriefCampaign = camp },
                            shape = RoundedCornerShape(20.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = MintSoft) {
                                        Text(
                                            text = camp.status,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = DeepTealDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCampaign(camp) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus kampanye", tint = ErrorRed)
                                    }
                                }
                                Text(
                                    text = camp.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${camp.brandOrOrg} • Segmen: ${camp.segmentName}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = DeepTeal)
                                )
                                Text(
                                    text = "${SegmentaEngine.formatCurrencyIdr(camp.budgetIdr)} • ${camp.period} • ${camp.platforms.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                                )
                                Text(
                                    text = "Ketuk untuk buka Campaign Brief & Ekspor PDF →",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CoralAccent, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateForm && selectedSegment != null) {
        key(selectedSegment.id) {
            CreateCampaignSheet(
                segments = segments,
                initialSegment = selectedSegment,
                initialBudgetAllocation = customBudgetAllocation.ifEmpty {
                    recommendation?.budgetAllocation ?: emptyList()
                },
                onDismiss = {
                    showCreateForm = false
                    onConsumeCreateTrigger()
                },
                onSubmit = { name, goal, brand, seg, keyMsg, platforms, budget, period, allocation ->
                    onCreateCampaign(name, goal, brand, seg, keyMsg, platforms, budget, period, allocation) { created ->
                        showCreateForm = false
                        onConsumeCreateTrigger()
                        activeSubTab = 1
                        activeBriefCampaign = created
                    }
                }
            )
        }
    }

    activeBriefCampaign?.let { campaign ->
        val segForCamp = segments.firstOrNull { it.id == campaign.segmentId } ?: selectedSegment
        CampaignBriefDialog(
            campaign = campaign,
            onDismiss = { activeBriefCampaign = null },
            onExportPdf = {
                if (segForCamp != null) onExportSegmentPdf(segForCamp, campaign)
            }
        )
    }
}

@Composable
private fun ContentIdeaCard(number: Int, idea: ContentIdea) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DeepTealDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = idea.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${idea.format} • ${idea.platform}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Detail ide konten",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp, start = 46.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Tujuan Komunikasi: ${idea.communicationGoal}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                    )
                    Text(
                        text = "Call to Action: ${idea.callToAction}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CoralAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveBudgetAdjusters(
    items: List<BudgetItem>,
    onAdjust: (index: Int, delta: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Sesuaikan proporsi (total selalu 100%)",
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
        )
        items.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { onAdjust(idx, -5) },
                        enabled = item.percentage > 10,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi alokasi ${item.label}",
                            tint = if (item.percentage > 10) DeepTeal else TextSecondary.copy(alpha = 0.4f)
                        )
                    }
                    Text(
                        text = "${item.percentage}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepTeal,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    IconButton(
                        onClick = { onAdjust(idx, 5) },
                        enabled = item.percentage < 80,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah alokasi ${item.label}",
                            tint = if (item.percentage < 80) CoralAccent else TextSecondary.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateCampaignSheet(
    segments: List<AudienceSegment>,
    initialSegment: AudienceSegment,
    initialBudgetAllocation: List<BudgetItem>,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        goal: String,
        brandOrOrg: String,
        segment: AudienceSegment,
        keyMessage: String,
        platforms: List<String>,
        budgetIdr: Long,
        period: String,
        budgetAllocation: List<BudgetItem>
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("Engagement & Kesadaran Merek") }
    var brand by remember { mutableStateOf("") }
    var chosenSegment by remember(initialSegment.id) { mutableStateOf(initialSegment) }
    var keyMessage by remember { mutableStateOf("") }
    var selectedPlatforms by remember(initialSegment.id) {
        mutableStateOf(initialSegment.preferredPlatforms.ifEmpty { listOf("TikTok", "Instagram") }.toSet())
    }
    var sheetBudgetAllocation by remember(initialSegment.id) {
        mutableStateOf(
            initialBudgetAllocation.ifEmpty {
                SegmentaEngine.generateRecommendation(initialSegment).budgetAllocation
            }
        )
    }
    var budgetMillionText by remember { mutableStateOf("10") }
    var period by remember { mutableStateOf("30 hari") }
    var segMenu by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WarmCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Buat Kampanye & Brief", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Tutup") }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Nama Kampanye") },
                placeholder = { Text("Contoh: Kampus Hijau #BeresinJejakmu") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campaign_name_input")
            )

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it; errorMsg = null },
                label = { Text("Brand atau Organisasi") },
                placeholder = { Text("Contoh: Komunitas Bumi Muda") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tujuan Kampanye", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Brand Awareness", "Engagement & Kesadaran Merek", "Konversi Penjualan", "Advokasi Komunitas").forEach { g ->
                    SelectableChip(label = g, selected = goal == g, activeColor = DeepTeal, onClick = { goal = g })
                }
            }

            Text("Segmen Target", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
            Box {
                Surface(
                    onClick = { segMenu = true },
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(chosenSegment.name, style = MaterialTheme.typography.bodyMedium.copy(color = DeepTeal, fontWeight = FontWeight.Bold))
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                }
                DropdownMenu(expanded = segMenu, onDismissRequest = { segMenu = false }) {
                    segments.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.name) },
                            onClick = {
                                segMenu = false
                                chosenSegment = s
                                selectedPlatforms = s.preferredPlatforms.ifEmpty { listOf("TikTok", "Instagram") }.toSet()
                                sheetBudgetAllocation = SegmentaEngine.generateRecommendation(s).budgetAllocation
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = keyMessage,
                onValueChange = { keyMessage = it; errorMsg = null },
                label = { Text("Pesan Utama (Key Message)") },
                placeholder = { Text("Pesan inti yang ingin diingat audiens...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Text("Platform Komunikasi", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("TikTok", "Instagram", "YouTube Shorts", "X / Twitter", "LinkedIn").forEach { p ->
                    SelectableChip(
                        label = p,
                        selected = p in selectedPlatforms,
                        activeColor = CoralAccent,
                        onClick = {
                            val next = selectedPlatforms.toMutableSet()
                            if (p in next && next.size > 1) next.remove(p) else next.add(p)
                            selectedPlatforms = next
                        }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = budgetMillionText,
                    onValueChange = { budgetMillionText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Anggaran (Juta Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Periode", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("14 hari", "30 hari", "3 bulan").forEach { pr ->
                            SelectableChip(label = pr, selected = period == pr, activeColor = DeepTeal, onClick = { period = pr })
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Alokasi Anggaran Brief",
                        style = MaterialTheme.typography.labelLarge.copy(color = DeepTeal, fontWeight = FontWeight.Bold)
                    )
                    StackedBudgetBar(items = sheetBudgetAllocation)
                    InteractiveBudgetAdjusters(
                        items = sheetBudgetAllocation,
                        onAdjust = { index, delta ->
                            sheetBudgetAllocation = SegmentaEngine.rebalanceBudgetAllocation(
                                items = sheetBudgetAllocation,
                                changedIndex = index,
                                delta = delta
                            )
                        }
                    )
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
            }

            Button(
                onClick = {
                    val budgetJt = budgetMillionText.toLongOrNull() ?: 0L
                    when {
                        name.isBlank() -> errorMsg = "Nama kampanye wajib diisi."
                        brand.isBlank() -> errorMsg = "Nama brand atau organisasi wajib diisi."
                        keyMessage.isBlank() -> errorMsg = "Pesan utama kampanye wajib diisi."
                        budgetJt <= 0L -> errorMsg = "Masukkan nominal anggaran yang valid."
                        else -> onSubmit(
                            name,
                            goal,
                            brand,
                            chosenSegment,
                            keyMessage,
                            selectedPlatforms.toList(),
                            budgetJt * 1_000_000L,
                            period,
                            sheetBudgetAllocation
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_campaign_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
            ) {
                Text("Hasilkan Campaign Brief & Simpan", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CampaignBriefDialog(
    campaign: Campaign,
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 600.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardWhite
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CAMPAIGN BRIEF",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = CoralAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = campaign.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = DeepTeal,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${campaign.brandOrOrg} • ${campaign.period} • ${campaign.status}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup brief", tint = TextPrimary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BriefSection("1. Ringkasan Kampanye", campaign.briefSummary)
                    BriefSection("2. Target Audiens", campaign.targetAudienceSummary)
                    BriefSection("3. Tujuan & Key Message", "${campaign.goal}\n\"${campaign.keyMessage}\"")
                    BriefSection(
                        "4. Strategi Kanal",
                        campaign.channelStrategy.joinToString("\n") { "• ${it.platform} (${it.percentage}%): ${it.formatNote}" }
                    )
                    BriefSection(
                        "5. Alokasi Anggaran (${SegmentaEngine.formatCurrencyIdr(campaign.budgetIdr)})",
                        campaign.budgetAllocation.joinToString(" | ") { "${it.label} ${it.percentage}%" }
                    )
                    BriefSection(
                        "6. Ide Konten (${campaign.contentIdeas.size})",
                        campaign.contentIdeas.mapIndexed { idx, i -> "${idx + 1}. ${i.title} (${i.platform}) — ${i.callToAction}" }.joinToString("\n")
                    )
                    BriefSection(
                        "7. KPI yang Direkomendasikan",
                        campaign.kpis.joinToString("\n") { "✓ $it" }
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Tutup", color = DeepTeal)
                    }
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor PDF", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BriefSection(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = WarmCream
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(color = DeepTeal, fontWeight = FontWeight.Bold))
            Text(body, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
        }
    }
}
