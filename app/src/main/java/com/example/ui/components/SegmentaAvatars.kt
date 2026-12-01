package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CategoryDemografis
import com.example.ui.theme.CategoryGeografis
import com.example.ui.theme.CategoryPerilaku
import com.example.ui.theme.CategoryPsikografis
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.MintSoft

@Composable
fun SegmentaLogoMark(
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(36.dp)) {
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .shadow(4.dp, CircleShape, ambientColor = CoralAccent.copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CoralAccent, Color(0xFFFF8C73))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .padding(start = 13.dp)
                    .size(21.dp)
                    .shadow(4.dp, CircleShape, ambientColor = CategoryDemografis.copy(alpha = 0.4f))
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CategoryDemografis, Color(0xFFFFDA7B))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "SEGMENTA",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                color = textColor
            )
        )
    }
}

@Composable
fun OnboardingConstellationArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CoralAccent.copy(alpha = 0.28f),
                        CategoryDemografis.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.58f
                )
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize(0.88f)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = DeepTealDark.copy(alpha = 0.6f),
                    spotColor = CoralAccent.copy(alpha = 0.35f)
                ),
            shape = RoundedCornerShape(32.dp),
            color = DeepTealDark
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f),
                                CoralAccent.copy(alpha = 0.35f),
                                MintSoft.copy(alpha = 0.25f)
                            )
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_hero),
                    contentDescription = "Ilustrasi konstelasi segmentasi audiens Segmenta",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun PersonaAvatarIllustration(
    avatarIndex: Int,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    ringColor: Color? = null
) {
    val normalized = ((avatarIndex % 5) + 5) % 5
    val drawableRes = when (normalized) {
        0 -> R.drawable.img_avatar_strategist
        1 -> R.drawable.img_avatar_student
        2 -> R.drawable.img_avatar_commuter
        3 -> R.drawable.img_avatar_entrepreneur
        else -> R.drawable.img_avatar_commuter
    }
    val resolvedRingColor = ringColor ?: when (normalized) {
        0 -> CoralAccent
        1 -> CategoryPsikografis
        2 -> CategoryPerilaku
        3 -> CategoryDemografis
        else -> CategoryGeografis
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (size >= 64.dp) 10.dp else 4.dp,
                shape = CircleShape,
                ambientColor = DeepTealDark.copy(alpha = 0.25f),
                spotColor = resolvedRingColor.copy(alpha = 0.35f)
            )
            .clip(CircleShape)
            .border(
                width = if (size >= 64.dp) 2.5.dp else 1.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        resolvedRingColor.copy(alpha = 0.78f)
                    )
                ),
                shape = CircleShape
            )
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "Avatar persona audiens",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun DataSimulationBadge(
    modifier: Modifier = Modifier,
    label: String = "Data Simulasi",
    darkSurface: Boolean = false
) {
    val bg = if (darkSurface) Color.White.copy(alpha = 0.15f) else DeepTealTint
    val fg = if (darkSurface) Color.White else DeepTeal
    val borderColor = if (darkSurface) Color.White.copy(alpha = 0.28f) else DeepTeal.copy(alpha = 0.18f)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Science,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun CategoryIndicatorBadge(
    label: String,
    color: Color,
    softColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(softColor)
            .border(0.75.dp, color.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = DeepTealDark,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
