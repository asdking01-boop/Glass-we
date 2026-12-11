package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.DisplayMetrics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.BatterySnapshot
import com.example.data.GlassStyle
import com.example.data.StorageSnapshot
import com.example.data.WidgetFontStyle
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class WidgetRenderSurface(
    val widthPx: Int,
    val heightPx: Int,
    val effectiveDensity: Float
)

data class AnalogHandBitmaps(
    val hour: Bitmap,
    val minute: Bitmap,
    val second: Bitmap
)

object GlassBitmapRenderer {

    private const val MAX_BITMAP_SIDE_PX = 880
    private const val ANALOG_LAYER_SIZE_PX = 420

    /**
     * Computes exact aspect-matched bitmap pixel dimensions from Glance's LocalSize.current,
     * capping the longest edge safely for RemoteViews memory while keeping proportions distortion-free.
     */
    fun computeRenderSurface(
        context: Context,
        dpSize: DpSize,
        fallbackWidthDp: Float = 260f,
        fallbackHeightDp: Float = 150f
    ): WidgetRenderSurface {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val widthDp = if (dpSize.width != androidx.compose.ui.unit.Dp.Unspecified && dpSize.width.value > 20f) {
            dpSize.width.value
        } else {
            fallbackWidthDp
        }
        val heightDp = if (dpSize.height != androidx.compose.ui.unit.Dp.Unspecified && dpSize.height.value > 20f) {
            dpSize.height.value
        } else {
            fallbackHeightDp
        }

        val rawW = (widthDp * density).roundToInt().coerceAtLeast(160)
        val rawH = (heightDp * density).roundToInt().coerceAtLeast(120)
        val longest = max(rawW, rawH)
        val scale = if (longest > MAX_BITMAP_SIDE_PX) {
            MAX_BITMAP_SIDE_PX.toFloat() / longest.toFloat()
        } else {
            1f
        }

        val finalW = (rawW * scale).roundToInt().coerceAtLeast(120)
        val finalH = (rawH * scale).roundToInt().coerceAtLeast(90)
        return WidgetRenderSurface(
            widthPx = finalW,
            heightPx = finalH,
            effectiveDensity = density * scale
        )
    }

    /**
     * Renders ONLY the frosted-glass card backdrop (for native <TextClock> widgets).
     */
    fun renderGlassBackdropOnly(
        context: Context,
        dpSize: DpSize,
        settings: WidgetSettings,
        fallbackWidthDp: Float = 260f,
        fallbackHeightDp: Float = 150f,
        isMusicCover: Boolean = false
    ): Bitmap {
        val surface = computeRenderSurface(context, dpSize, fallbackWidthDp, fallbackHeightDp)
        val bitmap = Bitmap.createBitmap(surface.widthPx, surface.heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawFrostedGlassCard(canvas, surface, settings, isMusicCover)
        return bitmap
    }

    /**
     * Renders the frosted glass card for a live <AnalogClock> widget.
     * - On API 31+, pass includeDialOnBackdrop = false (the dial is supplied separately to
     *   <AnalogClock> via setIcon("setDial", ...) so dial and hands scale in exact lockstep).
     *   For CLOCK_WIDE, the full-width top/bottom perimeter ticks are rendered onto the card.
     * - On API 26-30, pass includeDialOnBackdrop = true so the dial renders behind the XML hands.
     */
    fun renderAnalogBackdropWithOptionalDial(
        context: Context,
        kind: WidgetKind,
        dpSize: DpSize,
        settings: WidgetSettings,
        includeDialOnBackdrop: Boolean
    ): Bitmap {
        val fallbackW = if (kind.isWide) 310f else 176f
        val fallbackH = 176f
        val surface = computeRenderSurface(context, dpSize, fallbackW, fallbackH)
        val bitmap = Bitmap.createBitmap(surface.widthPx, surface.heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val inset = drawFrostedGlassCard(canvas, surface, settings, isMusicCover = false)

        val clipPath = Path().apply {
            val r = (settings.cornerRadiusDp * surface.effectiveDensity)
                .coerceAtMost(min(surface.widthPx, surface.heightPx) / 2f)
            addRoundRect(
                RectF(inset, inset, surface.widthPx - inset, surface.heightPx - inset),
                r,
                r,
                Path.Direction.CW
            )
        }
        val saveCount = canvas.save()
        canvas.clipPath(clipPath)

        val tint = settings.tintColorArgb.toInt()
        if (kind == WidgetKind.CLOCK_WIDE) {
            LiveClockBitmapDrawer.drawClockWidePerimeterTicks(canvas, surface, tint)
        }
        if (includeDialOnBackdrop) {
            LiveClockBitmapDrawer.drawAnalogDialOnly(
                canvas = canvas,
                cx = surface.widthPx / 2f,
                cy = surface.heightPx / 2f,
                minSidePx = min(surface.widthPx, surface.heightPx).toFloat(),
                kind = kind,
                tint = tint
            )
        }

        canvas.restoreToCount(saveCount)
        return bitmap
    }

    /**
     * Renders ONLY the transparent analog dial (ticks & numerals, NO hands) at square
     * ANALOG_LAYER_SIZE_PX for Android 12+ AnalogClock.setDial(Icon).
     * Using DENSITY_LOW guarantees uniform down-scaling inside AOSP AnalogClock to 100%
     * of the widget's inner square across every display density.
     */
    fun renderAnalogDialOnlyBitmap(
        kind: WidgetKind,
        settings: WidgetSettings,
        sizePx: Int = ANALOG_LAYER_SIZE_PX
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            density = DisplayMetrics.DENSITY_LOW
        }
        val canvas = Canvas(bitmap)
        LiveClockBitmapDrawer.drawAnalogDialOnly(
            canvas = canvas,
            cx = sizePx / 2f,
            cy = sizePx / 2f,
            minSidePx = sizePx.toFloat(),
            kind = kind,
            tint = settings.tintColorArgb.toInt()
        )
        return bitmap
    }

    /**
     * Renders vertical 12-o'clock Hour, Minute, and crimson Second hand bitmaps
     * matching renderAnalogDialOnlyBitmap's exact square size and density.
     */
    fun renderAnalogHandBitmaps(
        kind: WidgetKind,
        settings: WidgetSettings,
        sizePx: Int = ANALOG_LAYER_SIZE_PX
    ): AnalogHandBitmaps {
        val tint = settings.tintColorArgb.toInt()

        val hourBmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            density = DisplayMetrics.DENSITY_LOW
        }
        LiveClockBitmapDrawer.drawVerticalHourHand(Canvas(hourBmp), sizePx, kind, tint)

        val minuteBmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            density = DisplayMetrics.DENSITY_LOW
        }
        LiveClockBitmapDrawer.drawVerticalMinuteHand(Canvas(minuteBmp), sizePx, kind, tint)

        val secondBmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            density = DisplayMetrics.DENSITY_LOW
        }
        LiveClockBitmapDrawer.drawVerticalSecondHand(Canvas(secondBmp), sizePx, kind)

        return AnalogHandBitmaps(hour = hourBmp, minute = minuteBmp, second = secondBmp)
    }

    /**
     * Master entry point: renders the complete frosted-glass Home Screen widget card
     * (matte frosted glass surface + sheen + 1dp specular border + actual WidgetKind content)
     * at the exact Home Screen widget bounds so corners, borders, and text never distort.
     */
    fun renderWidgetCard(
        context: Context,
        kind: WidgetKind,
        dpSize: DpSize,
        settings: WidgetSettings,
        nowTime: LocalTime,
        nowDate: LocalDate,
        battery: BatterySnapshot,
        storage: StorageSnapshot
    ): Bitmap {
        val fallbackW = if (kind.isWide) 310f else 176f
        val fallbackH = if (kind.isCompactBanner) 96f else 166f
        val surface = computeRenderSurface(context, dpSize, fallbackW, fallbackH)

        val bitmap = Bitmap.createBitmap(surface.widthPx, surface.heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val inset = drawFrostedGlassCard(
            canvas = canvas,
            surface = surface,
            settings = settings,
            isMusicCover = kind == WidgetKind.MUSIC_COVER
        )

        // Clip content cleanly inside the rounded glass card bounds
        val clipPath = Path().apply {
            val r = (settings.cornerRadiusDp * surface.effectiveDensity)
                .coerceAtMost(min(surface.widthPx, surface.heightPx) / 2f)
            addRoundRect(
                RectF(inset, inset, surface.widthPx - inset, surface.heightPx - inset),
                r,
                r,
                Path.Direction.CW
            )
        }
        val saveCount = canvas.save()
        canvas.clipPath(clipPath)

        val fonts = loadTypefaces(context)
        GlassWidgetContentDrawer.drawContent(
            canvas = canvas,
            surface = surface,
            kind = kind,
            settings = settings,
            fonts = fonts,
            nowTime = nowTime,
            nowDate = nowDate,
            battery = battery,
            storage = storage
        )

        canvas.restoreToCount(saveCount)
        return bitmap
    }

    /**
     * Draws a crisp matte frosted-glass surface:
     * - GlassStyle.DARK: charcoal #1B1C22 matte frosted fill with effective alpha 0.65..0.88,
     *   diagonal frosted sheen gradient, subtle top-left radial frost glow, and crisp 1dp border.
     * - GlassStyle.LIGHT: luminous frosted white fill (alpha 0.30..0.70) with bright specular border.
     */
    fun drawFrostedGlassCard(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        settings: WidgetSettings,
        isMusicCover: Boolean = false
    ): Float {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val d = surface.effectiveDensity
        val glow = settings.borderGlowIntensity.coerceIn(0.0f, 1.0f)

        val strokePx = ((0.95f + 0.55f * glow) * d).coerceAtLeast(1.8f)
        val inset = strokePx / 2f
        val rect = RectF(inset, inset, w - inset, h - inset)
        val radiusPx = (settings.cornerRadiusDp * d).coerceAtMost(min(w, h) / 2f)

        val normalizedOpacity = ((settings.opacity.coerceIn(0.10f, 0.60f) - 0.10f) / 0.50f)
            .coerceIn(0f, 1f)

        // Effective matte frosted alpha so Dark Glass is rich & visible on dark wallpapers (0.65..0.88)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = when {
                isMusicCover -> {
                    val alpha = ((0.76f + 0.16f * normalizedOpacity) * 255f).roundToInt()
                    LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(
                            Color.argb(alpha, 78, 42, 118),
                            Color.argb(alpha, 26, 94, 134),
                            Color.argb((alpha * 1.06f).roundToInt().coerceAtMost(245), 16, 19, 30)
                        ),
                        floatArrayOf(0f, 0.52f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                settings.glassStyle == GlassStyle.DARK -> {
                    val effectiveAlpha = 0.65f + (0.23f * normalizedOpacity) // 0.65 .. 0.88
                    val topA = ((effectiveAlpha + 0.04f).coerceAtMost(0.92f) * 255f).roundToInt()
                    val midA = (effectiveAlpha * 255f).roundToInt()
                    val botA = ((effectiveAlpha + 0.06f).coerceAtMost(0.94f) * 255f).roundToInt()
                    LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(
                            Color.argb(topA, 42, 44, 54),  // frosted top-left lift
                            Color.argb(midA, 27, 28, 34),  // matte charcoal #1B1C22
                            Color.argb(botA, 18, 19, 25)   // deep obsidian base
                        ),
                        floatArrayOf(0f, 0.48f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                else -> {
                    val effectiveAlpha = 0.30f + (0.40f * normalizedOpacity) // 0.30 .. 0.70
                    val topA = ((effectiveAlpha + 0.08f).coerceAtMost(0.82f) * 255f).roundToInt()
                    val botA = ((effectiveAlpha - 0.05f).coerceAtLeast(0.22f) * 255f).roundToInt()
                    LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(
                            Color.argb(topA, 255, 255, 255),
                            Color.argb(botA, 224, 232, 245)
                        ),
                        floatArrayOf(0f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
            }
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, fillPaint)

        // Subtle inner frosted specular sheen bloom in the upper-left corner
        val sheenAlpha = when (settings.glassStyle) {
            GlassStyle.DARK -> (26 + (22 * glow)).roundToInt()
            GlassStyle.LIGHT -> (50 + (32 * glow)).roundToInt()
        }
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = RadialGradient(
                w * 0.18f,
                h * 0.14f,
                max(w, h) * 0.78f,
                intArrayOf(
                    Color.argb(sheenAlpha, 255, 255, 255),
                    Color.argb(sheenAlpha / 3, 255, 255, 255),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, sheenPaint)

        // Crisp 1dp diagonal light-reflection glass border
        val effectiveGlow = max(glow, 0.18f)
        val borderColors = when (settings.glassStyle) {
            GlassStyle.LIGHT -> intArrayOf(
                Color.argb((235 * effectiveGlow).roundToInt().coerceIn(35, 245), 255, 255, 255),
                Color.argb((95 * effectiveGlow).roundToInt().coerceIn(18, 140), 255, 255, 255),
                Color.argb((45 * effectiveGlow).roundToInt().coerceIn(10, 75), 255, 255, 255)
            )
            GlassStyle.DARK -> intArrayOf(
                Color.argb((175 * effectiveGlow).roundToInt().coerceIn(40, 210), 255, 255, 255),
                Color.argb((68 * effectiveGlow).roundToInt().coerceIn(18, 95), 255, 255, 255),
                Color.argb((34 * effectiveGlow).roundToInt().coerceIn(12, 55), 255, 255, 255)
            )
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            shader = LinearGradient(
                0f, 0f, w, h,
                borderColors,
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, borderPaint)

        return inset
    }

    private fun loadTypefaces(context: Context): WidgetTypefaceSet {
        val jakarta = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull()
            ?: Typeface.SANS_SERIF
        val bebas = runCatching { ResourcesCompat.getFont(context, R.font.bebas_neue) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        val playfair = runCatching { ResourcesCompat.getFont(context, R.font.playfair_display) }.getOrNull()
            ?: Typeface.SERIF
        val grotesk = runCatching { ResourcesCompat.getFont(context, R.font.space_grotesk) }.getOrNull()
            ?: Typeface.SANS_SERIF
        val amiri = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull()
            ?: Typeface.SERIF
        val arefRuqaa = runCatching { ResourcesCompat.getFont(context, R.font.aref_ruqaa) }.getOrNull()
            ?: amiri
        return WidgetTypefaceSet(
            jakarta = jakarta,
            bebas = bebas,
            playfair = playfair,
            grotesk = grotesk,
            amiri = amiri,
            arefRuqaa = arefRuqaa
        )
    }
}

data class WidgetTypefaceSet(
    val jakarta: Typeface,
    val bebas: Typeface,
    val playfair: Typeface,
    val grotesk: Typeface,
    val amiri: Typeface,
    val arefRuqaa: Typeface
) {
    fun forStyle(style: WidgetFontStyle): Typeface = when (style) {
        WidgetFontStyle.GEOMETRIC -> jakarta
        WidgetFontStyle.CONDENSED -> bebas
        WidgetFontStyle.EDITORIAL -> playfair
        WidgetFontStyle.TECH -> grotesk
        WidgetFontStyle.ARABIC -> amiri
    }
}
