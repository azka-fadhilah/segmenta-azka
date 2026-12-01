package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AudienceSegment
import com.example.data.model.SegmentSortOption
import com.example.data.model.SegmentaEngine
import com.example.data.model.SegmentationCategory
import com.example.ui.components.CategoryIndicatorBadge
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamDark

@Composable
fun SavedSegmentsScreen(
    segments: List<AudienceSegment>,
    searchQuery: String,
    categoryFilter: SegmentationCategory?,
    sortOption: SegmentSortOption,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (SegmentationCategory?) -> Unit,
    onSortOptionChange: (SegmentSortOption) -> Unit,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenDetail: (AudienceSegment) -> Unit,
    onEditSegment: (AudienceSegment) -> Unit,
    onDeleteSegment: (AudienceSegment) -> Unit,
    onUseForCampaign: (AudienceSegment) -> Unit,
    bottomContentPadding: Dp = 104.dp
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var segmentToDelete by remember { mutableStateOf<AudienceSegment?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = TextPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Segmen Tersimpan",
                                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                                )
                                Text(
                                    text = "${segments.size} segmen | urut ${sortOption.label.lowercase()}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }

                        Surface(
                            onClick = onCreateNew,
                            shape = CircleShape,
                            color = CoralAccent,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("saved_create_new_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Bangun segmen baru", tint = Color.White)
                            }
                        }
                    }
                    DataSimulationBadge(modifier = Modifier.padding(start = 48.dp))
                }
            }

            // Search bar + Sort dropdown
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Cari segmen...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_segments_input"),
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite,
                            focusedBorderColor = DeepTeal,
                            unfocusedBorderColor = WarmBorder
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filter & Urutan",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                        )
                        Box {
                            Surface(
                                onClick = { sortMenuExpanded = true },
                                modifier = Modifier.testTag("sort_segments_button"),
                                shape = RoundedCornerShape(50),
                                color = CardWhite,
                                border = BorderStroke(1.dp, WarmBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Urut: ${sortOption.label}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = DeepTeal)
                                    )
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = DeepTeal)
                                }
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false }
                            ) {
                                SegmentSortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            sortMenuExpanded = false
                                            onSortOptionChange(option)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectableChip(
                        label = "Semua",
                        selected = categoryFilter == null,
                        activeColor = DeepTeal,
                        onClick = { onCategoryFilterChange(null) }
                    )
                    SegmentationCategory.entries.forEach { cat ->
                        SelectableChip(
                            label = cat.displayName,
                            selected = categoryFilter == cat,
                            activeColor = DeepTeal,
                            onClick = { onCategoryFilterChange(cat) }
                        )
                    }
                }
            }

            if (segments.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Tidak ada segmen yang cocok",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = "Coba ubah kata kunci pencarian, reset filter kategori, atau bangun segmen audiens baru.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TextButton(onClick = {
                                    onSearchQueryChange("")
                                    onCategoryFilterChange(null)
                                }) {
                                    Text("Reset Filter", color = DeepTeal)
                                }
                                Button(
                                    onClick = onCreateNew,
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                                ) {
                                    Text("Bangun Segmen")
                                }
                            }
                        }
                    }
                }
            } else {
                items(segments, key = { it.id }) { segment ->
                    SavedSegmentCard(
                        segment = segment,
                        onOpenDetail = { onOpenDetail(segment) },
                        onEdit = { onEditSegment(segment) },
                        onUseForCampaign = { onUseForCampaign(segment) },
                        onDelete = { segmentToDelete = segment }
                    )
                }
            }
        }
    }

    segmentToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { segmentToDelete = null },
            containerColor = CardWhite,
            title = { Text("Hapus Segmen?") },
            text = { Text("Segmen \"${target.name}\" akan dihapus permanen dari daftar tersimpan.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSegment(target)
                        segmentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { segmentToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SavedSegmentCard(
    segment: AudienceSegment,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onUseForCampaign: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenDetail() }
            .testTag("saved_segment_card_${segment.id}"),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryIndicatorBadge(
                        label = segment.primaryCategory.displayName,
                        color = segment.primaryCategory.color,
                        softColor = segment.primaryCategory.softColor
                    )
                    Text(
                        text = segment.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("segment_menu_${segment.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(WarmCream),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Menu aksi segmen",
                                tint = TextPrimary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Lihat Detail & Persona") },
                            leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null) },
                            onClick = { menuExpanded = false; onOpenDetail() }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit Segmen") },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = { menuExpanded = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text("Gunakan untuk Kampanye") },
                            leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, tint = CoralAccent) },
                            onClick = { menuExpanded = false; onUseForCampaign() }
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus Segmen", color = ErrorRed) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ErrorRed) },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column {
                        Text("Ukuran", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        Text(
                            text = SegmentaEngine.formatAudienceCount(segment.audienceSize),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Column {
                        Text("Engagement", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        Text(
                            text = "${segment.engagementRate.toString().replace('.', ',')}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(WarmCreamDark)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((segment.matchScore / 100f).coerceIn(0.1f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(segment.primaryCategory.color)
                        )
                    }
                    Text(
                        text = "${segment.matchScore}/100",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
