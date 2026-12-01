package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.DataSimulationBadge
import com.example.ui.components.OnboardingConstellationArt
import com.example.ui.components.SegmentaLogoMark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingAuthScreen(
    onStartDemo: () -> Unit,
    onLoginOrRegisterLocal: (name: String, email: String, role: String, isRegister: Boolean) -> Unit
) {
    var authDialogMode by remember { mutableStateOf<Boolean?>(null) } // null = closed, false = Masuk, true = Daftar
    val pagerState = rememberPagerState(pageCount = { 3 })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF135C6B), DeepTeal, DeepTealDark)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CoralAccent.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.16f),
                        radius = size.maxDimension * 0.48f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MintSoft.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.52f),
                        radius = size.maxDimension * 0.45f
                    )
                )
            }
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with logo & Mode Demo info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SegmentaLogoMark()
                DataSimulationBadge(label = "Mode Demo Tersedia", darkSurface = true)
            }

            Spacer(Modifier.height(16.dp))

            // Hero Constellation Visual + Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (page == 0) {
                        OnboardingConstellationArt(
                            modifier = Modifier
                                .size(252.dp)
                                .padding(4.dp)
                        )
                    } else {
                        val (icon, tag, desc) = if (page == 1) {
                            Triple(
                                Icons.Rounded.Insights,
                                "Persona & Insight Otomatis",
                                "Ubah kriteria demografis, geografis, psikografis, dan perilaku menjadi skor kecocokan serta persona audiens."
                            )
                        } else {
                            Triple(
                                Icons.Rounded.RocketLaunch,
                                "Rekomendasi & Campaign Brief PDF",
                                "Dapatkan saran kanal, alokasi anggaran 100%, ide konten, hingga ekspor laporan PDF profesional."
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .size(236.dp)
                                .padding(8.dp)
                                .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = DeepTealDark.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(32.dp),
                            color = DeepTealDark.copy(alpha = 0.65f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tag,
                                    tint = CategoryDemografis,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = tag,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = desc,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White.copy(alpha = 0.82f),
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Headline & Subheadline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) {
                            append("Kenali audiensmu,\n")
                        }
                        withStyle(SpanStyle(color = CategoryDemografis)) {
                            append("bagi jadi segmen yang tepat.")
                        }
                    },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 27.sp,
                        lineHeight = 34.sp
                    )
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Gabungkan data demografis, geografis, psikografis, dan perilaku untuk menemukan siapa yang paling relevan dengan kampanyemu.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 22.sp
                    )
                )
            }

            Spacer(Modifier.height(18.dp))

            // Pager dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 22.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) CoralAccent else Color.White.copy(alpha = 0.3f))
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // CTAs: Mulai Sekarang, Masuk, Daftar Akun
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartDemo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_demo_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAccent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Mulai Sekarang",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { authDialogMode = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.35f)
                        )
                    ) {
                        Text("Masuk")
                    }

                    OutlinedButton(
                        onClick = { authDialogMode = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("register_button"),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.35f)
                        )
                    ) {
                        Text("Daftar Akun")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Firebase belum dikonfigurasi — tersedia Mode Demo & penyimpanan lokal perangkat.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.65f)
                )
            )
        }
    }

    authDialogMode?.let { isRegister ->
        LocalAuthDialog(
            isRegister = isRegister,
            onDismiss = { authDialogMode = null },
            onToggleMode = { authDialogMode = !isRegister },
            onSubmit = { name, email, role ->
                authDialogMode = null
                onLoginOrRegisterLocal(name, email, role, isRegister)
            }
        )
    }
}

@Composable
private fun LocalAuthDialog(
    isRegister: Boolean,
    onDismiss: () -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: (name: String, email: String, role: String) -> Unit
) {
    var name by remember { mutableStateOf(if (isRegister) "" else "Raden Azka") }
    var email by remember { mutableStateOf(if (isRegister) "" else "azka@segmenta.id") }
    var role by remember { mutableStateOf("Mahasiswa / Digital Marketer") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRegister) "Daftar Akun Lokal" else "Masuk ke Segmenta",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepTealTint
                ) {
                    Text(
                        text = "Firebase Auth belum diaktifkan. Profil dan seluruh data segmen Anda akan disimpan dengan aman secara lokal di perangkat.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall.copy(color = DeepTeal)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Nama Lengkap") },
                    placeholder = { Text("Contoh: Raden Azka") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepTeal)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email") },
                    placeholder = { Text("nama@kampus.ac.id") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepTeal)
                )

                if (isRegister) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Peran / Profesi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepTeal)
                    )
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
                    )
                }

                Button(
                    onClick = {
                        if (name.isBlank() || !email.contains("@")) {
                            errorMsg = "Masukkan nama lengkap dan email yang valid."
                        } else {
                            onSubmit(name, email, role)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_submit_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent)
                ) {
                    Text(if (isRegister) "Buat Akun & Masuk" else "Masuk Sekarang")
                }

                TextButton(
                    onClick = onToggleMode,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = if (isRegister) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar Akun",
                        color = DeepTeal
                    )
                }
            }
        }
    }
}
