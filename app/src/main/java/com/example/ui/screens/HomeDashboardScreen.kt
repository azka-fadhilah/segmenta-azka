package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityNotification
import com.example.data.model.AudienceSegment
import com.example.data.model.CategoryDistribution
import com.example.data.model.SegmentaEngine
import com.example.data.model.User
import com.example.ui.components.CategoryIndicatorBadge
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.HeroReachBarChart
import com.example.ui.components.PersonaAvatarIllustration
import com.example.ui.components.ScoreRingIndicator
import com.example.ui.components.SegmentDistributionDonutChart
import com.example.ui.components.SegmentaElevatedCard
import com.example.ui.components.SegmentaHeroSurface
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
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    user: User,
    totalReachFormatted: String,
    monthlyGrowthText: String,
    distribution: CategoryDistribution,
    segments: List<AudienceSegment>,
    notifications: List<ActivityNotification>,
    onOpenNotifications: () -> Unit,
    onOpenSavedSegments: () -> Unit,
    onOpenBuilder: () -> Unit,
    onOpenSegmentDetail: (AudienceSegment) -> Unit,
    onOpenAiAssistant: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp = 104.dp
) {
    var showNotificationsSheet by remember { mutableStateOf(false) }
    val unreadCount = notifications.count { it.isUnread }
    val topSegments = remember(segments) { segments.sortedByDescending { it.matchScore }.take(3) }
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 11 -> "Selamat pagi,"
            hour < 15 -> "Selamat siang,"
            hour < 18 -> "Selamat sore,"
            else -> "Selamat malam,"
        }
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Header greeting + avatar + notification bell
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PersonaAvatarIllustration(
                            avatarIndex = user.avatarIndex,
                            size = 48.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                            Text(
                                text = user.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge.copy(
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
                        DataSimulationBadge()
                        Box {
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("notifications_button"),
                                shape = CircleShape,
                                color = CardWhite,
                                border = BorderStroke(1.dp, WarmBorder),
                                onClick = {
                                    onOpenNotifications()
                                    showNotificationsSheet = true
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifikasi dan aktivitas terbaru",
                                        tint = TextPrimary
                                    )
                                }
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(CoralAccent)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Hero Reach Card (matching PDF Page 2, upgraded HD depth)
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
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Estimasi total jangkauan",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = totalReachFormatted,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = MintSoft,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = monthlyGrowthText,
                                        style = MaterialTheme.typography.labelMedium.copy(color = MintSoft)
                                    )
                                }
                            }
                        }

                        HeroReachBarChart(
                            modifier = Modifier
                                .width(126.dp)
                                .height(86.dp)
                        )
                    }
                }
            }

            // 3. Quick Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenBuilder,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_build_segment_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bangun Segmen", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(
                        onClick = onOpenAiAssistant,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_open_ai_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = MintSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = DeepTealDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Segmenta AI",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge.copy(color = DeepTealDark)
                            )
                        }
                    }
                }
            }

            // 4. Distribusi Segmen Donut Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Distribusi segmen",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, WarmBorder),
                        shadowElevation = 3.dp
                    ) {
                        SegmentDistributionDonutChart(
                            distribution = distribution,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            // 5. Segmen Teratas header + Lihat semua
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Segmen teratas",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    TextButton(
                        onClick = onOpenSavedSegments,
                        modifier = Modifier.testTag("see_all_segments_button")
                    ) {
                        Text(
                            text = "Lihat semua (${segments.size})",
                            style = MaterialTheme.typography.labelLarge.copy(color = CoralAccent)
                        )
                    }
                }
            }

            if (topSegments.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, WarmBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Belum ada segmen tersimpan",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = "Mulai bangun segmen pertamamu untuk melihat skor kecocokan dan persona.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                }
            } else {
                items(topSegments, key = { it.id }) { segment ->
                    SegmentaElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("top_segment_card_${segment.id}"),
                        shape = RoundedCornerShape(20.dp),
                        onClick = { onOpenSegmentDetail(segment) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PersonaAvatarIllustration(
                                avatarIndex = when (segment.primaryCategory.ordinal) {
                                    0 -> 1
                                    1 -> 2
                                    2 -> 3
                                    else -> 4
                                },
                                size = 50.dp,
                                ringColor = segment.primaryCategory.color
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = segment.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CategoryIndicatorBadge(
                                        label = segment.primaryCategory.displayName,
                                        color = segment.primaryCategory.color,
                                        softColor = segment.primaryCategory.softColor
                                    )
                                    Text(
                                        text = SegmentaEngine.formatAudienceCount(segment.audienceSize),
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                    )
                                }
                            }

                            ScoreRingIndicator(
                                score = segment.matchScore,
                                ringColor = segment.primaryCategory.color
                            )
                        }
                    }
                }
            }

            // 6. Aktivitas Terbaru Preview
            if (notifications.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Aktivitas & notifikasi terbaru",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                        val latest = notifications.first()
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showNotificationsSheet = true },
                            shape = RoundedCornerShape(18.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = latest.title,
                                        style = MaterialTheme.typography.titleSmall.copy(color = DeepTeal)
                                    )
                                    Text(
                                        text = latest.timeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = latest.description,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = WarmCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifikasi & Aktivitas Terbaru",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    IconButton(onClick = { showNotificationsSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                    }
                }
                notifications.take(8).forEach { notif ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, WarmBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall.copy(color = DeepTeal)
                                )
                                Text(
                                    text = notif.timeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = notif.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
