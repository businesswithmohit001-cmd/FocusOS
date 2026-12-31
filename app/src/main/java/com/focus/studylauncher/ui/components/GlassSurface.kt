package com.focus.studylauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.ui.theme.LocalFocusPalette

@Composable
fun FocusBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFocusPalette.current

    val backgroundModifier = if (palette.isDark) {
        modifier
            .fillMaxSize()
            .background(Color.Black)
    } else {
        modifier
            .fillMaxSize()
            .drawWithCache {
                val baseBrush = Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
                val topGlow = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.14f),
                    radius = size.maxDimension * 0.62f
                )
                val bottomGlow = Brush.radialGradient(
                    colors = listOf(
                        palette.bgAmbientGlow.copy(alpha = 0.70f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.84f),
                    radius = size.maxDimension * 0.65f
                )
                onDrawBehind {
                    drawRect(brush = baseBrush)
                    drawRect(brush = topGlow)
                    drawRect(brush = bottomGlow)
                }
            }
    }

    Box(modifier = backgroundModifier, content = content)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFocusPalette.current
    val fill = if (elevated) palette.cardFillElevated else palette.cardFill
    val interactionModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.then(interactionModifier),
        shape = shape,
        color = fill,
        border = BorderStroke(1.dp, palette.cardBorder),
        shadowElevation = 0.dp
    ) {
        Box(content = content)
    }
}

@Composable
fun MonochromeAppIcon(
    packageName: String,
    fallbackLabel: String,
    appRepository: AppRepository,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    val palette = LocalFocusPalette.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, packageName) {
        value = appRepository.loadIconBitmap(packageName, sizePx = 112)
    }

    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0f) }
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(palette.iconScrim),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = fallbackLabel,
                modifier = Modifier
                    .size(size * 0.72f)
                    .clip(RoundedCornerShape(cornerRadius * 0.65f)),
                contentScale = ContentScale.Fit,
                colorFilter = grayscaleFilter,
                alpha = if (palette.isDark) 0.88f else 0.80f
            )
        } else {
            Text(
                text = fallbackLabel.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                color = palette.textSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
