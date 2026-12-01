package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudienceSegment
import com.example.data.model.SegmentBuilderDraft
import com.example.data.model.SegmentaEngine
import com.example.data.model.SegmentationCategory
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.ScoreRingIndicator
import com.example.ui.components.SegmentaHeroSurface
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CategoryGeografis
import com.example.ui.theme.CategoryPerilaku
import com.example.ui.theme.CategoryPsikografis
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SegmentBuilderScreen(
    draft: SegmentBuilderDraft,
    livePreview: AudienceSegment,
    savedCount: Int,
    onNameChange: (String) -> Unit,
    onCategoryOverrideChange: (SegmentationCategory?) -> Unit,
    onAgeRangeChange: (Int, Int) -> Unit,
    onGenderChange: (String) -> Unit,
    onToggleStatus: (String) -> Unit,
    onToggleIncome: (String) -> Unit,
    onToggleLocation: (String) -> Unit,
    onAddCustomLocation: (String) -> Unit,
    onToggleInterest: (String) -> Unit,
    onAddCustomInterest: (String) -> Unit,
    onSocialActivityChange: (String) -> Unit,
    onShoppingHabitChange: (String) -> Unit,
    onActiveTimeChange: (String) -> Unit,
    onEngagementFreqChange: (String) -> Unit,
    onTogglePlatform: (String) -> Unit,
    onResetDraft: () -> Unit,
    onSaveSegment: (customName: String?) -> Unit,
    onOpenSavedSegments: () -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var activeTabIndex by remember { mutableStateOf(0) }
    var addLocationDialog by remember { mutableStateOf(false) }
    var addInterestDialog by remember { mutableStateOf(false) }
    var saveDialog by remember { mutableStateOf(false) }

    val baseLocations = remember { listOf("Jakarta", "Bogor", "Depok", "Tangerang", "Bekasi") }
    val allLocations = remember(draft.customLocations) { (baseLocations + draft.customLocations).distinct() }

    val baseInterests = remember { listOf("Eco-friendly", "Kuliner", "Musik", "Fashion", "Gaming") }
    val allInterests = remember(draft.customInterests) { (baseInterests + draft.customInterests).distinct() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .segmentaWarmBackdrop(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = bottomContentPadding + 108.dp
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (draft.editingSegmentId != null) "Edit Segmen" else "Bangun Segmen",
                            style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Atur kriteria, lihat estimasi langsung",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onOpenSavedSegments,
                            modifier = Modifier.testTag("builder_saved_segments_button"),
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = "Segmen Tersimpan",
                                    tint = DeepTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tersimpan ($savedCount)",
                                    style = MaterialTheme.typography.labelMedium.copy(color = DeepTeal)
                                )
                            }
                        }
                    }
                }
            }

            // 4 Dimension Quick Jump Pills (Demografis, Geografis, Psikografis, Perilaku)
            item {
                val tabs = listOf(
                    "Demografis" to 3,
                    "Geografis" to 5,
                    "Psikografis" to 6,
                    "Perilaku" to 7
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, (label, itemIndex) ->
                        val selected = activeTabIndex == idx
                        Surface(
                            onClick = {
                                activeTabIndex = idx
                                scope.launch { listState.animateScrollToItem(itemIndex) }
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) DeepTeal else CardWhite,
                            border = if (selected) null else BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else TextPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Optional Segment Name Input
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nama Segmen",
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary)
                            )
                            TextButton(onClick = onResetDraft) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }
                        OutlinedTextField(
                            value = draft.name,
                            onValueChange = onNameChange,
                            placeholder = { Text("Otomatis: ${SegmentaEngine.buildSuggestedName(draft)}") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("segment_name_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepTeal)
                        )
                    }
                }
            }

            // A. Demografis: Rentang Usia
            item {
                BuilderSectionCard(title = "Rentang usia", trailing = "${draft.ageMin} - ${draft.ageMax} thn") {
                    RangeSlider(
                        value = draft.ageMin.toFloat()..draft.ageMax.toFloat(),
                        onValueChange = { range ->
                            onAgeRangeChange(range.start.roundToInt(), range.endInclusive.roundToInt())
                        },
                        valueRange = 13f..55f,
                        colors = SliderDefaults.colors(
                            thumbColor = CoralAccent,
                            activeTrackColor = CoralAccent,
                            inactiveTrackColor = WarmBorder
                        ),
                        modifier = Modifier.testTag("age_range_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("13", "25", "35", "45", "55+").forEach { lbl ->
                            Text(lbl, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        }
                    }
                }
            }

            // A. Demografis: Gender & Status & Pendapatan
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BuilderSectionCard(title = "Gender") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Semua", "Perempuan", "Laki-laki").forEach { g ->
                                SelectableChip(
                                    label = g,
                                    selected = draft.gender == g,
                                    activeColor = DeepTeal,
                                    onClick = { onGenderChange(g) }
                                )
                            }
                        }
                    }

                    BuilderSectionCard(title = "Status & pendapatan") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Mahasiswa", "Karyawan", "Wirausaha").forEach { status ->
                                SelectableChip(
                                    label = status,
                                    selected = status in draft.statuses,
                                    activeColor = DeepTeal,
                                    onClick = { onToggleStatus(status) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("< Rp3 jt", "Rp3–8 jt", "> Rp8 jt").forEach { income ->
                                SelectableChip(
                                    label = income,
                                    selected = income in draft.incomeLevels,
                                    activeColor = DeepTeal,
                                    onClick = { onToggleIncome(income) }
                                )
                            }
                        }
                    }
                }
            }

            // B. Geografis: Lokasi target
            item {
                BuilderSectionCard(title = "Lokasi target") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allLocations.forEach { loc ->
                            SelectableChip(
                                label = loc,
                                selected = loc in draft.locations,
                                activeColor = DeepTeal,
                                onClick = { onToggleLocation(loc) }
                            )
                        }
                        Surface(
                            onClick = { addLocationDialog = true },
                            modifier = Modifier.testTag("add_location_chip"),
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp), tint = DeepTeal)
                                Text("Tambah", style = MaterialTheme.typography.labelMedium.copy(color = DeepTeal))
                            }
                        }
                    }
                }
            }

            // C. Psikografis: Minat
            item {
                BuilderSectionCard(title = "Minat & gaya hidup") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allInterests.forEach { interest ->
                            SelectableChip(
                                label = interest,
                                selected = interest in draft.interests,
                                activeColor = CoralAccent,
                                onClick = { onToggleInterest(interest) }
                            )
                        }
                        Surface(
                            onClick = { addInterestDialog = true },
                            modifier = Modifier.testTag("add_interest_chip"),
                            shape = RoundedCornerShape(50),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp), tint = CoralAccent)
                                Text("Tambah", style = MaterialTheme.typography.labelMedium.copy(color = CoralAccent))
                            }
                        }
                    }
                }
            }

            // D. Perilaku Digital
            item {
                BuilderSectionCard(title = "Perilaku digital & engagement") {
                    Text("Aktivitas media sosial", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Aktif harian", "Sesekali", "Kreator konten").forEach { opt ->
                            SelectableChip(
                                label = opt,
                                selected = draft.socialActivity == opt,
                                activeColor = CategoryPerilaku,
                                onClick = { onSocialActivityChange(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Kebiasaan belanja online", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Beli via e-commerce", "Promo hunter", "Riset sebelum beli").forEach { opt ->
                            SelectableChip(
                                label = opt,
                                selected = draft.shoppingHabit == opt,
                                activeColor = CategoryPerilaku,
                                onClick = { onShoppingHabitChange(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Aktivitas pada jam tertentu", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Pagi (07.00–09.00 WIB)", "Siang (12.00–15.00 WIB)", "Malam (19.00–21.00 WIB)").forEach { opt ->
                            SelectableChip(
                                label = opt,
                                selected = draft.activeTimeWindow == opt,
                                activeColor = CategoryPerilaku,
                                onClick = { onActiveTimeChange(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Frekuensi engagement", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tinggi (>5x/hari)", "Sedang (2–4x/hari)", "Pasif").forEach { opt ->
                            SelectableChip(
                                label = opt,
                                selected = draft.engagementFrequency == opt,
                                activeColor = CategoryPerilaku,
                                onClick = { onEngagementFreqChange(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Preferensi platform digital", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TikTok", "Instagram", "YouTube", "X / Twitter", "LinkedIn").forEach { opt ->
                            SelectableChip(
                                label = opt,
                                selected = opt in draft.preferredPlatforms,
                                activeColor = DeepTeal,
                                onClick = { onTogglePlatform(opt) }
                            )
                        }
                    }
                }
            }

            // Live Breakdown Card (Skor, Distribusi 4 kategori, Ringkasan Karakteristik)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, WarmBorder),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ringkasan Segmen Real-Time",
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                                )
                                Spacer(Modifier.height(4.dp))
                                DataSimulationBadge()
                            }
                            ScoreRingIndicator(
                                score = livePreview.matchScore,
                                ringColor = livePreview.primaryCategory.color,
                                size = 54.dp
                            )
                        }

                        // 4 mini distribution bars
                        val distItems = listOf(
                            Triple("Psikografis", livePreview.distribution.psikografis, CategoryPsikografis),
                            Triple("Perilaku", livePreview.distribution.perilaku, CategoryPerilaku),
                            Triple("Demografis", livePreview.distribution.demografis, CategoryDemografis),
                            Triple("Geografis", livePreview.distribution.geografis, CategoryGeografis)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            distItems.forEach { (label, pct, col) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = col.copy(alpha = 0.12f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSecondary,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Kategori utama",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelectableChip(
                                label = "Otomatis",
                                selected = draft.primaryCategory == null,
                                activeColor = DeepTeal,
                                onClick = { onCategoryOverrideChange(null) }
                            )
                            SegmentationCategory.entries.forEach { cat ->
                                SelectableChip(
                                    label = cat.displayName,
                                    selected = draft.primaryCategory == cat,
                                    activeColor = cat.color,
                                    onClick = { onCategoryOverrideChange(cat) }
                                )
                            }
                        }

                        Text(
                            text = livePreview.summary,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        // Sticky Bottom Estimation + Save Bar (matching PDF Page 3, HD surface)
        SegmentaHeroSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 720.dp)
                .padding(start = 20.dp, end = 20.dp, bottom = bottomContentPadding + 6.dp),
            cornerRadius = 22.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Estimasi audiens • Skor ${livePreview.matchScore}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f))
                    )
                    Text(
                        text = SegmentaEngine.formatAudienceCount(livePreview.audienceSize),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Button(
                    onClick = { saveDialog = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_segment_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAccent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (draft.editingSegmentId != null) "Perbarui Segmen" else "Simpan Segmen",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (addLocationDialog) {
        AddManualChipDialog(
            title = "Tambah Lokasi Target",
            label = "Nama kota atau wilayah",
            placeholder = "Contoh: Bandung, Surabaya",
            onDismiss = { addLocationDialog = false },
            onAdd = { loc ->
                onAddCustomLocation(loc)
                addLocationDialog = false
            }
        )
    }

    if (addInterestDialog) {
        AddManualChipDialog(
            title = "Tambah Minat Audiens",
            label = "Topik minat atau gaya hidup",
            placeholder = "Contoh: Thrift, Kopi lokal, Fotografi",
            onDismiss = { addInterestDialog = false },
            onAdd = { interest ->
                onAddCustomInterest(interest)
                addInterestDialog = false
            }
        )
    }

    if (saveDialog) {
        var confirmedName by remember(livePreview.name) { mutableStateOf(draft.name.ifBlank { livePreview.name }) }
        AlertDialog(
            onDismissRequest = { saveDialog = false },
            containerColor = CardWhite,
            title = {
                Text(if (draft.editingSegmentId != null) "Perbarui Segmen Audiens" else "Simpan Segmen Audiens")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Estimasi ${SegmentaEngine.formatAudienceCount(livePreview.audienceSize)} audiens • Skor kecocokan ${livePreview.matchScore}/100",
                        style = MaterialTheme.typography.bodySmall.copy(color = DeepTeal)
                    )
                    OutlinedTextField(
                        value = confirmedName,
                        onValueChange = { confirmedName = it },
                        label = { Text("Nama Segmen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        saveDialog = false
                        onSaveSegment(confirmedName)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                ) {
                    Text(if (draft.editingSegmentId != null) "Perbarui" else "Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { saveDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun BuilderSectionCard(
    title: String,
    trailing: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (!trailing.isNullOrBlank()) {
                    Text(
                        text = trailing,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = CoralAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SelectableChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) activeColor else CardWhite,
        border = if (selected) null else BorderStroke(1.dp, WarmBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) Color.White else TextPrimary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun AddManualChipDialog(
    title: String,
    label: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (value.isNotBlank()) onAdd(value) },
                enabled = value.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
            ) {
                Text("Tambahkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
