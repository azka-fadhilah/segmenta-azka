package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealDark
import com.example.ui.theme.DeepTealTint
import com.example.ui.theme.MintSoft
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCream

fun Modifier.segmentaWarmBackdrop(): Modifier = this
    .background(WarmCream)
    .drawBehind {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DeepTealTint.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.06f),
                radius = size.maxDimension * 0.55f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoralSoft.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(size.width * 0.08f, size.height * 0.22f),
                radius = size.maxDimension * 0.42f
            )
        )
    }

@Composable
fun SegmentaHeroSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = DeepTealDark.copy(alpha = 0.28f),
                spotColor = DeepTealDark.copy(alpha = 0.34f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF146070),
                        DeepTeal,
                        DeepTealDark
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 900f)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CoralAccent.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.15f),
                        radius = size.maxDimension * 0.52f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MintSoft.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.9f),
                        radius = size.maxDimension * 0.45f
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.06f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun SegmentaElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shadowMod = modifier.shadow(
        elevation = 4.dp,
        shape = shape,
        ambientColor = DeepTeal.copy(alpha = 0.08f),
        spotColor = DeepTeal.copy(alpha = 0.10f)
    )
    if (onClick != null) {
        Surface(
            modifier = shadowMod
                .clip(shape)
                .clickable(onClick = onClick),
            shape = shape,
            color = CardWhite,
            border = BorderStroke(1.dp, WarmBorder),
            content = content
        )
    } else {
        Surface(
            modifier = shadowMod,
            shape = shape,
            color = CardWhite,
            border = BorderStroke(1.dp, WarmBorder),
            content = content
        )
    }
}
