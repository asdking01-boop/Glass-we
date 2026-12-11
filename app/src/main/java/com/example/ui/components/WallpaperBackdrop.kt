package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.GlassWallpaper
import com.example.data.WallpaperSource

/**
 * Renders a curated generated wallpaper, a user-picked Photo Picker wallpaper URI,
 * or one of Glassify's procedural glowing glass-arch / pleated-wave wallpapers.
 */
@Composable
fun WallpaperBackdrop(
    wallpaper: GlassWallpaper,
    customUri: String? = null,
    contentDescription: String = "Wallpaper backdrop",
    modifier: Modifier = Modifier
) {
    if (!customUri.isNullOrBlank()) {
        AsyncImage(
            model = customUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    when (val src = wallpaper.source) {
        is WallpaperSource.Drawable -> {
            Image(
                painter = painterResource(id = src.resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier.fillMaxSize()
            )
        }
        is WallpaperSource.ProceduralArch -> {
            ProceduralGlassArchWallpaper(
                baseColor = Color(src.baseHex),
                glowColor = Color(src.glowHex),
                secondaryColor = Color(src.secondaryHex),
                modifier = modifier
            )
        }
        is WallpaperSource.ProceduralPleats -> {
            ProceduralPleatedWavesWallpaper(
                palette = src.colors.map { Color(it) },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ProceduralGlassArchWallpaper(
    baseColor: Color,
    glowColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft ambient halo behind the glowing glass capsule loop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.55f),
                        secondaryColor.copy(alpha = 0.35f),
                        baseColor
                    ),
                    center = Offset(w * 0.52f, h * 0.24f),
                    radius = h * 0.65f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.48f, h * 0.78f),
                    radius = h * 0.55f
                )
            )

            // Signature diagonal glowing pill arch matching Glassify Walls screenshot
            rotate(degrees = 24f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val pillW = w * 0.52f
                val pillH = h * 0.92f
                val left = (w - pillW) / 2f
                val top = (h - pillH) / 2f
                val cr = CornerRadius(pillW / 2f, pillW / 2f)

                // Outer diffused neon bloom
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.65f),
                            secondaryColor.copy(alpha = 0.25f),
                            glowColor.copy(alpha = 0.55f)
                        ),
                        start = Offset(left, top),
                        end = Offset(left + pillW, top + pillH)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(pillW, pillH),
                    cornerRadius = cr,
                    style = Stroke(width = w * 0.085f)
                )

                // Dark glossy core inside loop
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            baseColor.copy(alpha = 0.92f),
                            secondaryColor.copy(alpha = 0.65f),
                            baseColor.copy(alpha = 0.96f)
                        )
                    ),
                    topLeft = Offset(left + w * 0.015f, top + w * 0.015f),
                    size = Size(pillW - w * 0.03f, pillH - w * 0.03f),
                    cornerRadius = cr
                )

                // Razor-crisp bright rim highlight
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            glowColor.copy(alpha = 0.50f),
                            Color.White.copy(alpha = 0.45f)
                        ),
                        start = Offset(left, top),
                        end = Offset(left + pillW, top + pillH)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(pillW, pillH),
                    cornerRadius = cr,
                    style = Stroke(width = w * 0.016f)
                )
            }
        }
    }
}

@Composable
private fun ProceduralPleatedWavesWallpaper(
    palette: List<Color>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val safeColors = if (palette.size >= 3) palette else listOf(Color.Cyan, Color.Blue, Color.Black)

        drawRect(
            brush = Brush.linearGradient(
                colors = safeColors,
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        val ribCount = 6
        for (i in 0 until ribCount) {
            val fraction = i.toFloat() / ribCount
            val xOffset = w * (fraction * 1.15f - 0.15f)
            val path = Path().apply {
                moveTo(xOffset, 0f)
                cubicTo(
                    xOffset + w * 0.35f, h * 0.32f,
                    xOffset - w * 0.18f, h * 0.68f,
                    xOffset + w * 0.28f, h
                )
                lineTo(xOffset + w * 0.55f, h)
                lineTo(xOffset + w * 0.55f, 0f)
                close()
            }
            val colorA = safeColors[i % safeColors.size]
            val colorB = safeColors[(i + 1) % safeColors.size]
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colorA.copy(alpha = 0.72f),
                        colorB.copy(alpha = 0.88f),
                        Color.Black.copy(alpha = 0.30f)
                    ),
                    start = Offset(xOffset, 0f),
                    end = Offset(xOffset + w * 0.38f, h)
                )
            )
        }
    }
}
