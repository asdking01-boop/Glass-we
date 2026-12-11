package com.example.widget

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.data.WidgetCatalog
import com.example.data.WidgetSettings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Full-fidelity Canvas renderers for the Arabic calligraphy date widgets and
 * minimalist Prayer Pair / Prayer Pill banners so Home Screen Glance widgets
 * match the in-app Compose previews at SizeMode.Exact.
 */
internal object CalligraphyAndPrayerBitmapDrawer {

    fun drawDateDays(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val base = min(w, h)

        val arabicDay = WidgetCatalog.arabicDaysOfWeek[nowDate.dayOfWeek] ?: "الجُمُعَة"
        val shortDate = WidgetCatalog.formatDigits(
            nowDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US)).uppercase(Locale.US),
            settings.arabicDigits
        )

        val calligraphyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = (base * 0.23f).coerceAtLeast(24f)
            typeface = Typeface.create(fonts.arefRuqaa, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(base * 0.03f, 0f, base * 0.015f, Color.argb(95, 0, 0, 0))
        }
        fitTextWidth(calligraphyPaint, arabicDay, w * 0.84f)
        drawCenteredText(canvas, arabicDay, w / 2f, h * 0.45f, calligraphyPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.80f)
            textSize = (base * 0.078f).coerceAtLeast(14f)
            typeface = fonts.jakarta
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.20f
            setShadowLayer(base * 0.015f, 0f, base * 0.008f, Color.argb(75, 0, 0, 0))
        }
        drawCenteredText(canvas, shortDate, w / 2f, h * 0.68f, subPaint)
    }

    fun drawDateMonths(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val base = min(w, h)

        val dayNum = WidgetCatalog.formatDigits(nowDate.dayOfMonth.toString(), settings.arabicDigits)
        val monthAr = WidgetCatalog.gregorianMonthsAr[(nowDate.monthValue - 1).coerceIn(0, 11)]

        // Oversized translucent day-of-month watermark behind the calligraphy
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.14f)
            textSize = (base * 0.64f).coerceAtLeast(48f)
            typeface = Typeface.create(fonts.grotesk, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = -0.05f
        }
        fitTextWidth(watermarkPaint, dayNum, w * 0.86f)
        drawCenteredText(canvas, dayNum, w / 2f, h * 0.50f, watermarkPaint)

        // Centered ornate Arabic month calligraphy
        val calligraphyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = (base * 0.23f).coerceAtLeast(24f)
            typeface = Typeface.create(fonts.arefRuqaa, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(base * 0.035f, 0f, base * 0.018f, Color.argb(110, 0, 0, 0))
        }
        fitTextWidth(calligraphyPaint, monthAr, w * 0.84f)
        drawCenteredText(canvas, monthAr, w / 2f, h * 0.50f, calligraphyPaint)
    }

    fun drawDateBannerDual(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val adjusted = nowDate.plusDays(settings.hijriOffsetDays.toLong())
        val hijri = HijrahDate.from(adjusted)
        val hDay = WidgetCatalog.formatDigits(
            hijri.get(ChronoField.DAY_OF_MONTH).toString(),
            settings.arabicDigits
        )
        val hMonthIdx = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val hMonthAr = WidgetCatalog.hijriMonthsAr[hMonthIdx]

        val gDay = WidgetCatalog.formatDigits(nowDate.dayOfMonth.toString(), settings.arabicDigits)
        val gMonthAr = WidgetCatalog.gregorianMonthsAr[(nowDate.monthValue - 1).coerceIn(0, 11)]

        val cy = h / 2f
        val halfW = w / 2f
        val padX = w * 0.055f

        // Center hairline divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.18f)
            strokeWidth = (1.1f * surface.effectiveDensity).coerceAtLeast(1.8f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(halfW, h * 0.25f, halfW, h * 0.75f, divPaint)

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.56f)
            textSize = min(h * 0.42f, w * 0.115f).coerceAtLeast(20f)
            typeface = fonts.bebas
            textAlign = Paint.Align.CENTER
        }

        val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = min(h * 0.30f, w * 0.088f).coerceAtLeast(18f)
            typeface = Typeface.create(fonts.arefRuqaa, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(4f, 0f, 2f, Color.argb(90, 0, 0, 0))
        }

        val maxMonthW = (halfW - padX) * 0.62f

        // Left half: [Hijri Day]  [Hijri Month]
        val leftDayX = padX + (halfW - padX) * 0.18f
        val leftMonthX = padX + (halfW - padX) * 0.58f
        drawCenteredText(canvas, hDay, leftDayX, cy, numPaint)
        val leftMonthPaint = Paint(monthPaint).also { fitTextWidth(it, hMonthAr, maxMonthW) }
        drawCenteredText(canvas, hMonthAr, leftMonthX, cy, leftMonthPaint)

        // Right half: [Gregorian Month]  [Gregorian Day]
        val rightMonthX = halfW + (halfW - padX) * 0.42f
        val rightDayX = halfW + (halfW - padX) * 0.82f
        val rightMonthPaint = Paint(monthPaint).also { fitTextWidth(it, gMonthAr, maxMonthW) }
        drawCenteredText(canvas, gMonthAr, rightMonthX, cy, rightMonthPaint)
        drawCenteredText(canvas, gDay, rightDayX, cy, numPaint)
    }

    fun drawPrayerPair(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.075f

        val prayers = WidgetCatalog.obligatoryPrayers
        val nextIndex = prayers.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
        val nextPrayer = prayers[nextIndex]
        val remaining = if (nextPrayer.time.isAfter(nowTime)) {
            Duration.between(nowTime, nextPrayer.time)
        } else {
            Duration.between(nowTime, LocalTime.MAX).plusSeconds(1).plus(Duration.between(LocalTime.MIN, nextPrayer.time))
        }
        val totalSec = remaining.seconds.coerceAtLeast(0L)
        val hrs = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L

        val countdownStr = WidgetCatalog.formatDigits(
            String.format(Locale.US, "In %d:%02d:%02d", hrs, mins, secs),
            settings.arabicDigits
        )
        val timeFmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "hh:mm", Locale.US)
        val prayerTimeStr = WidgetCatalog.formatDigits(nextPrayer.time.format(timeFmt), settings.arabicDigits)

        val countdownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = min(h * 0.24f, w * 0.068f).coerceAtLeast(18f)
            typeface = Typeface.create(fonts.jakarta, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
            setShadowLayer(4f, 0f, 2f, Color.argb(85, 0, 0, 0))
        }
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.68f)
            textSize = min(h * 0.22f, w * 0.062f).coerceAtLeast(16f)
            typeface = fonts.grotesk
            textAlign = Paint.Align.LEFT
        }
        drawCenteredText(canvas, countdownStr, padX, h * 0.37f, countdownPaint)
        drawCenteredText(canvas, prayerTimeStr, padX, h * 0.65f, timePaint)

        val prayerArPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = min(h * 0.42f, w * 0.125f).coerceAtLeast(24f)
            typeface = Typeface.create(fonts.arefRuqaa, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
            setShadowLayer(5f, 0f, 2f, Color.argb(95, 0, 0, 0))
        }
        fitTextWidth(prayerArPaint, nextPrayer.nameAr, w * 0.42f)
        drawCenteredText(canvas, nextPrayer.nameAr, w - padX, h * 0.50f, prayerArPaint)
    }

    fun drawPrayerPill(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.045f

        val prayers = WidgetCatalog.obligatoryPrayers
        val nextIndex = prayers.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
        val timeFmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "h:mm", Locale.US)

        val colW = (w - 2f * padX) / prayers.size
        val nameY = h * 0.35f
        val timeY = h * 0.63f

        val nameSize = min(h * 0.145f, colW * 0.22f).coerceAtLeast(13f)
        val timeSize = min(h * 0.165f, colW * 0.24f).coerceAtLeast(14f)

        prayers.forEachIndexed { idx, slot ->
            val active = idx == nextIndex
            val cx = padX + colW * (idx + 0.5f)
            val timeStr = WidgetCatalog.formatDigits(slot.time.format(timeFmt), settings.arabicDigits)

            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (active) withAlpha(tint, 0.90f) else subTint
                textSize = nameSize
                typeface = Typeface.create(fonts.jakarta, if (active) Typeface.BOLD else Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            drawCenteredText(canvas, slot.nameEn, cx, nameY, namePaint)

            val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = tint
                textSize = timeSize
                typeface = Typeface.create(fonts.grotesk, if (active) Typeface.BOLD else Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }

            if (active) {
                val pillW = (timePaint.measureText(timeStr) + colW * 0.32f).coerceAtMost(colW * 0.92f)
                val pillH = timeSize * 1.72f
                val pillRect = RectF(
                    cx - pillW / 2f,
                    timeY - pillH / 2f,
                    cx + pillW / 2f,
                    timeY + pillH / 2f
                )
                val pillR = pillH / 2f
                canvas.drawRoundRect(
                    pillRect,
                    pillR,
                    pillR,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = withAlpha(tint, 0.15f)
                        style = Paint.Style.FILL
                    }
                )
                canvas.drawRoundRect(
                    pillRect,
                    pillR,
                    pillR,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = withAlpha(tint, 0.32f)
                        style = Paint.Style.STROKE
                        strokeWidth = (1.0f * surface.effectiveDensity).coerceAtLeast(1.6f)
                    }
                )
            }

            drawCenteredText(canvas, timeStr, cx, timeY, timePaint)
        }
    }

    private fun fitTextWidth(paint: Paint, text: String, maxWidthPx: Float) {
        val measured = paint.measureText(text)
        if (measured > maxWidthPx && measured > 0f) {
            paint.textSize = (paint.textSize * (maxWidthPx / measured)).coerceAtLeast(14f)
        }
    }

    private fun drawCenteredText(canvas: Canvas, text: String, cx: Float, cy: Float, paint: Paint) {
        val fm = paint.fontMetrics
        val baseline = cy - (fm.descent + fm.ascent) / 2f
        canvas.drawText(text, cx, baseline, paint)
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255f).roundToInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
