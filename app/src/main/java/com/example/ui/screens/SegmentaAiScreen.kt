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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AiChatMessage
import com.example.data.model.AudienceSegment
import com.example.ui.components.segmentaWarmBackdrop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream

@Composable
fun SegmentaAiScreen(
    segments: List<AudienceSegment>,
    selectedSegment: AudienceSegment?,
    messages: List<AiChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    isLiveGeminiEnabled: Boolean,
    onSelectSegment: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var segmentDropdownExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .segmentaWarmBackdrop(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "Segmenta AI",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                        )
                        Text(
                            text = "Asisten Analisis & Strategi Komunikasi",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }

                Button(
                    onClick = {
                        onSendMessage("Analisis audiens secara lengkap: karakteristik, kebutuhan, insight perilaku, platform, waktu publikasi, ide konten, key message, dan strategi kampanye.")
                    },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("analyze_audience_ai_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Analisis Audiens", style = MaterialTheme.typography.labelMedium)
                }
            }

            // Firebase AI Logic Notice Banner (when Firebase is not enabled)
            if (!isLiveGeminiEnabled) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = DeepTealTint,
                    border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = DeepTeal, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Fitur Gemini AI langsung memerlukan Firebase AI Logic. Saat ini Segmenta AI berjalan dengan respons contoh terstruktur berbasis data segmen Anda.",
                            style = MaterialTheme.typography.bodySmall.copy(color = DeepTealDark)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Segment context selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Konteks segmen:",
                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                )
                Box {
                    Surface(
                        onClick = { segmentDropdownExpanded = true },
                        shape = RoundedCornerShape(50),
                        color = CardWhite,
                        border = BorderStroke(1.dp, WarmBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedSegment?.name ?: "Belum ada segmen",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = DeepTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = DeepTeal)
                        }
                    }
                    DropdownMenu(
                        expanded = segmentDropdownExpanded,
                        onDismissRequest = { segmentDropdownExpanded = false }
                    ) {
                        segments.forEach { seg ->
                            DropdownMenuItem(
                                text = { Text("${seg.name} (${seg.matchScore}/100)") },
                                onClick = {
                                    segmentDropdownExpanded = false
                                    onSelectSegment(seg.id)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Quick Prompt Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Susun key message",
                    "Platform & jam tayang terbaik",
                    "Berikan 3 ide konten kreatif",
                    "Strategi kampanye & anggaran"
                ).forEach { prompt ->
                    Surface(
                        onClick = { if (!isLoading) onSendMessage(prompt) },
                        shape = RoundedCornerShape(50),
                        color = MintSoft.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = prompt,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DeepTealDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Chat list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 520.dp),
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (msg.isUser) 18.dp else 4.dp,
                                bottomEnd = if (msg.isUser) 4.dp else 18.dp
                            ),
                            color = if (msg.isUser) DeepTeal else CardWhite,
                            border = if (msg.isUser) null else BorderStroke(1.dp, WarmBorder)
                        ) {
                            Text(
                                text = msg.text,
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (msg.isUser) Color.White else TextPrimary
                                )
                            )
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, WarmBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CoralAccent)
                                Text("Menganalisis karakteristik audiens...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ErrorRed.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                            )
                        }
                    }
                }
            }

            // Input bar
            Surface(
                color = CardWhite,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Tanya strategi, konten, atau pesan utama...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_prompt_input"),
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepTeal)
                    )
                    Surface(
                        onClick = {
                            if (inputText.isNotBlank() && !isLoading) {
                                val text = inputText
                                inputText = ""
                                onSendMessage(text)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_send_button"),
                        shape = CircleShape,
                        color = if (inputText.isNotBlank() && !isLoading) CoralAccent else WarmBorder
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Kirim pertanyaan",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
