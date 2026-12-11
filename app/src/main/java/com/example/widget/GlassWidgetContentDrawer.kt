package com.example.widget

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.BatterySnapshot
import com.example.data.StorageSnapshot
import com.example.data.WidgetCatalog
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full-fidelity Android Canvas renderer for all 24 Glassify widget kinds so Home Screen
 * Glance widgets match the in-app Compose previews with centered typography, crisp shadows,
 * proper padding, and full Arabic RTL layout support.
 */
internal object GlassWidgetContentDrawer {

    private const val COLOR_CRIMSON = 0xFFFF3B30.toInt()
    private const val COLOR_MINT = 0xFF30D158.toInt()
    private const val COLOR_GOLD = 0xFFFFB84D.toInt()
    private const val COLOR_BLUE = 0xFF0A84FF.toInt()

    fun drawContent(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        kind: WidgetKind,
        settings: WidgetSettings,
        fonts: WidgetTypefaceSet,
        nowTime: LocalTime,
        nowDate: LocalDate,
        battery: BatterySnapshot,
        storage: StorageSnapshot
    ) {
        val tint = settings.tintColorArgb.toInt()
        val subTint = withAlpha(tint, 0.70f)

        when (kind) {
            WidgetKind.CLOCK_BOLD -> drawAnalogClock(canvas, surface, nowTime, tint, AnalogMode.BOLD)
            WidgetKind.CLOCK_CLASSIC -> drawAnalogClock(canvas, surface, nowTime, tint, AnalogMode.CLASSIC)
            WidgetKind.CLOCK_DOTS -> drawAnalogClock(canvas, surface, nowTime, tint, AnalogMode.DOTS)
            WidgetKind.CLOCK_FLAT -> drawScallopedClockFlat(canvas, surface, nowTime, tint)
            WidgetKind.CLOCK_WIDE -> drawClockWide(canvas, surface, nowTime, tint, fonts)
            WidgetKind.DIGITAL_TALL -> drawDigitalTall(canvas, surface, nowTime, settings, tint, fonts)
            WidgetKind.DIGITAL_STACKED -> drawDigitalStacked(canvas, surface, nowTime, settings, tint, fonts)
            WidgetKind.DIGITAL_SERIF -> drawDigitalSerif(canvas, surface, nowTime, settings, tint, fonts)
            WidgetKind.DIGITAL_INLINE -> drawDigitalInline(canvas, surface, nowTime, settings, tint, fonts)
            WidgetKind.DIGITAL_WORLD -> drawDigitalWorld(canvas, surface, settings, tint, subTint, fonts)
            WidgetKind.DATE_CLASSIC -> drawDateClassic(canvas, surface, nowDate, settings, tint, subTint, fonts)
            WidgetKind.DATE_BANNER -> drawDateBanner(canvas, surface, nowDate, settings, tint, fonts)
            WidgetKind.CALENDAR_MONTH -> drawCalendarMonth(canvas, surface, nowDate, settings, tint, subTint, fonts)
            WidgetKind.BATTERY_STATUS -> drawBatteryWide(canvas, surface, battery, settings, tint, subTint, fonts)
            WidgetKind.BATTERY_COMPACT -> drawBatteryRing(canvas, surface, battery, settings, tint, subTint, fonts)
            WidgetKind.WEATHER_GLASS -> drawWeatherGlass(canvas, surface, settings, tint, subTint, fonts)
            WidgetKind.DAILY_QUOTE -> drawDailyQuote(canvas, surface, settings, tint, subTint, fonts)
            WidgetKind.MUSIC_COVER -> drawMusicCover(canvas, surface, tint, subTint, fonts)
            WidgetKind.PRAYER_TIMES -> drawPrayerTimes(canvas, surface, nowTime, settings, tint, subTint, fonts)
            WidgetKind.HIJRI_DATE -> drawHijriDate(canvas, surface, nowDate, settings, tint, subTint, fonts)
            WidgetKind.DAILY_ADHKAR -> drawDailyAdhkar(canvas, surface, settings, tint, subTint, fonts)
            WidgetKind.YEAR_PROGRESS -> drawYearProgress(canvas, surface, nowTime, nowDate, settings, tint, subTint, fonts)
            WidgetKind.CUSTOM_COUNTDOWN -> drawCustomCountdown(canvas, surface, nowDate, settings, tint, subTint, fonts)
            WidgetKind.STORAGE_SYSTEM -> drawStorageSystem(canvas, surface, battery, storage, settings, tint, subTint, fonts)
            WidgetKind.DATE_DAYS -> CalligraphyAndPrayerBitmapDrawer.drawDateDays(canvas, surface, nowDate, settings, tint, fonts)
            WidgetKind.DATE_MONTHS -> CalligraphyAndPrayerBitmapDrawer.drawDateMonths(canvas, surface, nowDate, settings, tint, fonts)
            WidgetKind.DATE_BANNER_DUAL -> CalligraphyAndPrayerBitmapDrawer.drawDateBannerDual(canvas, surface, nowDate, settings, tint, fonts)
            WidgetKind.PRAYER_PAIR -> CalligraphyAndPrayerBitmapDrawer.drawPrayerPair(canvas, surface, nowTime, settings, tint, fonts)
            WidgetKind.PRAYER_PILL -> CalligraphyAndPrayerBitmapDrawer.drawPrayerPill(canvas, surface, nowTime, settings, tint, subTint, fonts)
        }
    }

    private enum class AnalogMode { BOLD, CLASSIC, DOTS }

    private fun drawAnalogClock(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        tint: Int,
        mode: AnalogMode
    ) {
        val cx = surface.widthPx / 2f
        val cy = surface.heightPx / 2f
        val radius = min(surface.widthPx, surface.heightPx) * 0.43f

        val platePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, if (mode == AnalogMode.BOLD) 0.08f else 0.04f)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, platePaint)

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }

        if (mode == AnalogMode.DOTS) {
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val cardinal = i % 3 == 0
                val dist = radius * 0.87f
                tickPaint.color = withAlpha(tint, if (cardinal) 0.95f else 0.38f)
                canvas.drawCircle(
                    cx + (dist * cos(angle)).toFloat(),
                    cy + (dist * sin(angle)).toFloat(),
                    if (cardinal) radius * 0.045f else radius * 0.022f,
                    tickPaint
                )
            }
        } else {
            for (i in 0 until 60) {
                val angle = Math.toRadians((i * 6 - 90).toDouble())
                val isHour = i % 5 == 0
                val outer = radius * 0.96f
                val inner = if (isHour) radius * 0.84f else radius * 0.90f
                tickPaint.color = withAlpha(tint, if (isHour) 0.88f else 0.30f)
                tickPaint.strokeWidth = if (isHour) radius * 0.026f else radius * 0.012f
                canvas.drawLine(
                    cx + (inner * cos(angle)).toFloat(),
                    cy + (inner * sin(angle)).toFloat(),
                    cx + (outer * cos(angle)).toFloat(),
                    cy + (outer * sin(angle)).toFloat(),
                    tickPaint
                )
            }

            val numPaint = textPaint(
                color = tint,
                sizePx = radius * if (mode == AnalogMode.BOLD) 0.18f else 0.14f,
                typeface = Typeface.create(
                    Typeface.SANS_SERIF,
                    if (mode == AnalogMode.BOLD) Typeface.BOLD else Typeface.NORMAL
                ),
                align = Paint.Align.CENTER
            )
            val fm = numPaint.fontMetrics
            val yOffset = (fm.descent + fm.ascent) / 2f
            val numDist = radius * if (mode == AnalogMode.BOLD) 0.67f else 0.75f
            for (n in 1..12) {
                val angle = Math.toRadians((n * 30 - 90).toDouble())
                canvas.drawText(
                    n.toString(),
                    cx + (numDist * cos(angle)).toFloat(),
                    cy + (numDist * sin(angle)).toFloat() - yOffset,
                    numPaint
                )
            }
        }

        drawClockHands(canvas, cx, cy, radius, nowTime, tint)
    }

    private fun drawClockHands(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        nowTime: LocalTime,
        tint: Int
    ) {
        val hourAngle = Math.toRadians((((nowTime.hour % 12) + nowTime.minute / 60.0) * 30.0) - 90.0)
        val minuteAngle = Math.toRadians((nowTime.minute * 6.0) - 90.0)
        val secondAngle = Math.toRadians((nowTime.second * 6.0) - 90.0)

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
            setShadowLayer(radius * 0.04f, 0f, radius * 0.02f, Color.argb(95, 0, 0, 0))
        }

        handPaint.strokeWidth = radius * 0.075f
        canvas.drawLine(
            cx, cy,
            cx + (radius * 0.46f * cos(hourAngle)).toFloat(),
            cy + (radius * 0.46f * sin(hourAngle)).toFloat(),
            handPaint
        )

        handPaint.strokeWidth = radius * 0.052f
        canvas.drawLine(
            cx, cy,
            cx + (radius * 0.72f * cos(minuteAngle)).toFloat(),
            cy + (radius * 0.72f * sin(minuteAngle)).toFloat(),
            handPaint
        )

        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CRIMSON
            strokeWidth = radius * 0.025f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(
            cx - (radius * 0.14f * cos(secondAngle)).toFloat(),
            cy - (radius * 0.14f * sin(secondAngle)).toFloat(),
            cx + (radius * 0.80f * cos(secondAngle)).toFloat(),
            cy + (radius * 0.80f * sin(secondAngle)).toFloat(),
            secPaint
        )
        secPaint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, radius * 0.052f, secPaint)
    }

    private fun drawScallopedClockFlat(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        tint: Int
    ) {
        val cx = surface.widthPx / 2f
        val cy = surface.heightPx / 2f
        val baseRadius = min(surface.widthPx, surface.heightPx) * 0.39f

        val path = Path()
        val steps = 160
        for (i in 0..steps) {
            val theta = (i.toDouble() / steps) * 2.0 * PI
            val r = baseRadius * (1.0 + 0.075 * cos(12.0 * theta))
            val x = cx + (r * cos(theta)).toFloat()
            val y = cy + (r * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(tint, 0.13f) })

        val hourAngle = Math.toRadians((((nowTime.hour % 12) + nowTime.minute / 60.0) * 30.0) - 90.0)
        val minuteAngle = Math.toRadians((nowTime.minute * 6.0) - 90.0)
        val secondAngle = Math.toRadians((nowTime.second * 6.0) - 90.0)

        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeWidth = baseRadius * 0.24f
        }
        pillPaint.color = withAlpha(tint, 0.44f)
        canvas.drawLine(
            cx, cy,
            cx + (baseRadius * 0.62f * cos(minuteAngle)).toFloat(),
            cy + (baseRadius * 0.62f * sin(minuteAngle)).toFloat(),
            pillPaint
        )
        pillPaint.color = tint
        canvas.drawLine(
            cx, cy,
            cx + (baseRadius * 0.44f * cos(hourAngle)).toFloat(),
            cy + (baseRadius * 0.44f * sin(hourAngle)).toFloat(),
            pillPaint
        )
        canvas.drawCircle(
            cx + (baseRadius * 0.78f * cos(secondAngle)).toFloat(),
            cy + (baseRadius * 0.78f * sin(secondAngle)).toFloat(),
            baseRadius * 0.075f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CRIMSON }
        )
    }

    private fun drawClockWide(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val pad = min(w, h) * 0.10f
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

        val cols = 14
        for (i in 1 until cols) {
            val x = pad + (w - 2 * pad) * (i.toFloat() / cols)
            val major = i == cols / 2
            val len = if (major) pad * 0.85f else pad * 0.45f
            tickPaint.color = withAlpha(tint, if (major) 0.85f else 0.30f)
            tickPaint.strokeWidth = if (major) 4f else 2f
            canvas.drawLine(x, pad * 0.65f, x, pad * 0.65f + len, tickPaint)
            canvas.drawLine(x, h - pad * 0.65f, x, h - pad * 0.65f - len, tickPaint)
        }

        val hr = String.format(Locale.US, "%02d", if (nowTime.hour % 12 == 0) 12 else nowTime.hour % 12)
        val mn = String.format(Locale.US, "%02d", nowTime.minute)
        val digitPaint = textPaint(
            color = withAlpha(tint, 0.42f),
            sizePx = min(h * 0.50f, w * 0.22f),
            typeface = fonts.bebas,
            align = Paint.Align.CENTER
        )
        val baseline = h / 2f - (digitPaint.fontMetrics.descent + digitPaint.fontMetrics.ascent) / 2f
        canvas.drawText(hr, w * 0.22f, baseline, digitPaint)
        canvas.drawText(mn, w * 0.78f, baseline, digitPaint)

        drawClockHands(canvas, w / 2f, h / 2f, min(w, h) * 0.38f, nowTime, tint)
    }

    private fun drawDigitalTall(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val pattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        val raw = nowTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US))
        val text = WidgetCatalog.formatDigits(raw, settings.arabicDigits)

        val paint = textPaint(
            color = tint,
            sizePx = min(h * 0.64f, w * 0.42f),
            typeface = fonts.bebas,
            align = Paint.Align.CENTER
        ).apply {
            shader = LinearGradient(
                0f, h * 0.16f, 0f, h * 0.86f,
                intArrayOf(withAlpha(tint, 0.98f), withAlpha(tint, 0.52f), withAlpha(tint, 0.22f)),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        drawCenteredText(canvas, text, w / 2f, h / 2f, paint)
    }

    private fun drawDigitalStacked(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val hPattern = if (settings.use24HourFormat) "HH" else "hh"
        val hrs = WidgetCatalog.formatDigits(
            nowTime.format(DateTimeFormatter.ofPattern(hPattern, Locale.US)),
            settings.arabicDigits
        )
        val mins = WidgetCatalog.formatDigits(
            nowTime.format(DateTimeFormatter.ofPattern("mm", Locale.US)),
            settings.arabicDigits
        )

        val sizePx = min(h * 0.46f, w * 0.44f)
        val topPaint = textPaint(tint, sizePx, fonts.bebas, Paint.Align.CENTER).apply {
            shader = LinearGradient(0f, h * 0.12f, 0f, h * 0.55f, withAlpha(tint, 0.96f), withAlpha(tint, 0.36f), Shader.TileMode.CLAMP)
        }
        val botPaint = textPaint(tint, sizePx, fonts.bebas, Paint.Align.CENTER).apply {
            shader = LinearGradient(0f, h * 0.46f, 0f, h * 0.90f, withAlpha(tint, 0.98f), withAlpha(tint, 0.32f), Shader.TileMode.CLAMP)
        }
        drawCenteredText(canvas, hrs, w / 2f, h * 0.34f, topPaint)
        drawCenteredText(canvas, mins, w / 2f, h * 0.68f, botPaint)
    }

    private fun drawDigitalSerif(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val pattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        val text = WidgetCatalog.formatDigits(
            nowTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US)),
            settings.arabicDigits
        )
        val paint = textPaint(
            color = tint,
            sizePx = min(h * 0.50f, w * 0.25f),
            typeface = Typeface.create(fonts.playfair, Typeface.BOLD),
            align = Paint.Align.CENTER
        ).apply {
            shader = LinearGradient(0f, h * 0.2f, 0f, h * 0.82f, withAlpha(tint, 0.96f), withAlpha(tint, 0.40f), Shader.TileMode.CLAMP)
        }
        drawCenteredText(canvas, text, w / 2f, h / 2f, paint)
    }

    private fun drawDigitalInline(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val pattern = if (settings.use24HourFormat) "HHmm" else "hhmm"
        val text = WidgetCatalog.formatDigits(
            nowTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US)),
            settings.arabicDigits
        )
        val paint = textPaint(
            color = tint,
            sizePx = min(h * 0.56f, w * 0.27f),
            typeface = Typeface.create(fonts.grotesk, Typeface.BOLD),
            align = Paint.Align.CENTER
        ).apply {
            letterSpacing = -0.06f
            shader = LinearGradient(w * 0.15f, 0f, w * 0.85f, 0f, withAlpha(tint, 0.52f), withAlpha(tint, 0.98f), Shader.TileMode.CLAMP)
        }
        drawCenteredText(canvas, text, w / 2f, h / 2f, paint)
    }

    private fun drawDigitalWorld(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.11f
        val dubai = ZonedDateTime.now(ZoneId.of("Asia/Dubai"))
        val brussels = ZonedDateTime.now(ZoneId.of("Europe/Brussels"))
        val fmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "hh:mm a", Locale.US)

        val cityPaint = textPaint(subTint, min(w, h) * 0.088f, fonts.jakarta, Paint.Align.LEFT)
        val timePaint = textPaint(tint, min(w, h) * 0.165f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.LEFT)

        canvas.drawText("Dubai", padX, h * 0.24f, cityPaint)
        canvas.drawText(WidgetCatalog.formatDigits(dubai.format(fmt), settings.arabicDigits), padX, h * 0.43f, timePaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.16f)
            strokeWidth = 2f
        }
        canvas.drawLine(padX, h * 0.51f, w - padX, h * 0.51f, linePaint)

        canvas.drawText("Brussels", padX, h * 0.67f, cityPaint)
        canvas.drawText(WidgetCatalog.formatDigits(brussels.format(fmt), settings.arabicDigits), padX, h * 0.86f, timePaint)
    }

    private fun drawDateClassic(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val base = min(w, h)
        val activeFont = fonts.forStyle(settings.fontStyle)

        val monthYear = WidgetCatalog.formatDigits(
            nowDate.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())).uppercase(Locale.getDefault()),
            settings.arabicDigits
        )
        val dayName = nowDate.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
        val dayNum = WidgetCatalog.formatDigits(nowDate.dayOfMonth.toString(), settings.arabicDigits)

        drawCenteredText(canvas, monthYear, w / 2f, h * 0.24f, textPaint(tint, base * 0.085f, Typeface.create(activeFont, Typeface.BOLD), Paint.Align.CENTER))
        drawCenteredText(canvas, dayName, w / 2f, h * 0.41f, textPaint(subTint, base * 0.095f, activeFont, Paint.Align.CENTER))
        drawCenteredText(canvas, dayNum, w / 2f, h * 0.70f, textPaint(tint, base * 0.32f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.CENTER))
    }

    private fun drawDateBanner(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val text = WidgetCatalog.formatDigits(
            nowDate.format(DateTimeFormatter.ofPattern("EEE, MMMM d, yyyy", Locale.getDefault())),
            settings.arabicDigits
        )
        val paint = textPaint(
            color = tint,
            sizePx = min(h * 0.34f, w * 0.068f),
            typeface = fonts.forStyle(settings.fontStyle),
            align = Paint.Align.CENTER
        )
        drawCenteredText(canvas, text, w / 2f, h / 2f, paint)
    }

    private fun drawCalendarMonth(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.09f
        val padY = h * 0.10f
        val yearMonth = YearMonth.from(nowDate)
        val firstOffset = yearMonth.atDay(1).dayOfWeek.value - 1
        val daysInMonth = yearMonth.lengthOfMonth()

        val header = WidgetCatalog.formatDigits(
            nowDate.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())).uppercase(Locale.getDefault()),
            settings.arabicDigits
        )
        val headerPaint = textPaint(tint, min(w, h) * 0.075f, Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.CENTER)
        drawCenteredText(canvas, header, w / 2f, padY + min(w, h) * 0.04f, headerPaint)

        val cellW = (w - 2 * padX) / 7f
        val weekY = padY + (h - 2 * padY) * 0.21f
        val weekLetters = listOf("M", "T", "W", "T", "F", "S", "S")
        val weekPaint = textPaint(subTint, min(w, h) * 0.056f, fonts.jakarta, Paint.Align.CENTER)
        weekLetters.forEachIndexed { idx, letter ->
            drawCenteredText(canvas, letter, padX + cellW * (idx + 0.5f), weekY, weekPaint)
        }

        val gridTop = padY + (h - 2 * padY) * 0.31f
        val rowH = ((h - padY) - gridTop) / 5f
        val dayPaint = textPaint(tint, min(w, h) * 0.058f, fonts.grotesk, Paint.Align.CENTER)
        val dotPaint = textPaint(withAlpha(subTint, 0.35f), min(w, h) * 0.058f, fonts.grotesk, Paint.Align.CENTER)

        for (r in 0 until 5) {
            for (c in 0 until 7) {
                val idx = r * 7 + c
                val day = idx - firstOffset + 1
                val cx = padX + cellW * (c + 0.5f)
                val cy = gridTop + rowH * (r + 0.5f)
                if (day in 1..daysInMonth) {
                    if (day == nowDate.dayOfMonth) {
                        val badge = RectF(cx - cellW * 0.42f, cy - rowH * 0.42f, cx + cellW * 0.42f, cy + rowH * 0.42f)
                        canvas.drawRoundRect(badge, rowH * 0.24f, rowH * 0.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = withAlpha(tint, 0.24f)
                        })
                    }
                    drawCenteredText(
                        canvas,
                        WidgetCatalog.formatDigits(day.toString(), settings.arabicDigits),
                        cx,
                        cy,
                        dayPaint
                    )
                } else {
                    drawCenteredText(canvas, "·", cx, cy, dotPaint)
                }
            }
        }
    }

    private fun drawBatteryWide(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        battery: BatterySnapshot,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.085f
        val padY = h * 0.14f
        val barColor = if (battery.isCharging) COLOR_MINT else tint

        val labelPaint = textPaint(subTint, min(h * 0.105f, w * 0.042f), Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.LEFT)
        canvas.drawText("BATTERY STATUS", padX, padY + labelPaint.textSize, labelPaint)

        val statusText = if (battery.isCharging) "⚡ Charging" else "On Battery"
        val statusPaint = textPaint(if (battery.isCharging) COLOR_MINT else tint, labelPaint.textSize, fonts.jakarta, Paint.Align.RIGHT)
        canvas.drawText(statusText, w - padX, padY + labelPaint.textSize, statusPaint)

        val pctStr = WidgetCatalog.formatDigits("${battery.levelPercent}%", settings.arabicDigits)
        val pctPaint = textPaint(tint, min(h * 0.34f, w * 0.16f), Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.LEFT)
        canvas.drawText(pctStr, padX, h * 0.62f, pctPaint)

        val healthLabel = if (battery.levelPercent >= 80) "Optimal" else if (battery.levelPercent >= 30) "Healthy" else "Low Power"
        val healthPaint = textPaint(subTint, min(h * 0.11f, w * 0.045f), fonts.jakarta, Paint.Align.RIGHT)
        canvas.drawText(healthLabel, w - padX, h * 0.60f, healthPaint)

        drawGlassProgressBar(
            canvas = canvas,
            left = padX,
            top = h - padY - h * 0.10f,
            right = w - padX,
            bottom = h - padY,
            fraction = battery.levelPercent / 100f,
            trackColor = withAlpha(tint, 0.16f),
            fillColor = barColor
        )
    }

    private fun drawBatteryRing(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        battery: BatterySnapshot,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val cx = surface.widthPx / 2f
        val cy = surface.heightPx / 2f
        val radius = min(surface.widthPx, surface.heightPx) * 0.36f
        val strokeW = radius * 0.14f
        val arcRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, 0.16f)
            style = Paint.Style.STROKE
            strokeWidth = strokeW
        }
        canvas.drawArc(arcRect, -90f, 360f, false, trackPaint)

        val sweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (battery.isCharging) COLOR_MINT else tint
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(arcRect, -90f, 360f * (battery.levelPercent.coerceIn(0, 100) / 100f), false, sweepPaint)

        val pct = WidgetCatalog.formatDigits("${battery.levelPercent}%", settings.arabicDigits)
        drawCenteredText(canvas, pct, cx, cy - radius * 0.05f, textPaint(tint, radius * 0.44f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.CENTER))
        drawCenteredText(
            canvas,
            if (battery.isCharging) "Charging" else "Battery",
            cx,
            cy + radius * 0.34f,
            textPaint(subTint, radius * 0.19f, fonts.jakarta, Paint.Align.CENTER)
        )
    }

    private fun drawWeatherGlass(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.11f
        val padY = h * 0.13f
        val base = min(w, h)

        val cityPaint = textPaint(subTint, base * 0.092f, fonts.jakarta, Paint.Align.LEFT)
        canvas.drawText(settings.weatherCity.ifBlank { "San Francisco" }, padX, padY + cityPaint.textSize, cityPaint)

        // Glowing golden sun emblem top-right
        val sunCx = w - padX - base * 0.08f
        val sunCy = padY + base * 0.07f
        canvas.drawCircle(sunCx, sunCy, base * 0.075f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GOLD
            setShadowLayer(base * 0.06f, 0f, 0f, COLOR_GOLD)
        })

        val tempText = WidgetCatalog.formatDigits("22°", settings.arabicDigits)
        val tempPaint = textPaint(tint, base * 0.31f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.LEFT)
        canvas.drawText(tempText, padX, h * 0.60f, tempPaint)

        val condPaint = textPaint(tint, base * 0.095f, fonts.jakarta, Paint.Align.LEFT)
        val hlPaint = textPaint(subTint, base * 0.082f, fonts.grotesk, Paint.Align.LEFT)
        canvas.drawText("Clear Glass Sky", padX, h - padY - hlPaint.textSize * 1.45f, condPaint)
        canvas.drawText(
            WidgetCatalog.formatDigits("H:26°  L:17°", settings.arabicDigits),
            padX,
            h - padY,
            hlPaint
        )
    }

    private fun drawDailyQuote(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.09f
        val padY = h * 0.14f
        val quote = settings.quoteText.ifBlank { "Simplicity is the ultimate sophistication." }
        val author = settings.quoteAuthor.ifBlank { "Daily Note" }

        val markPaint = textPaint(withAlpha(tint, 0.45f), min(h * 0.24f, 64f), Typeface.create(fonts.playfair, Typeface.BOLD), Paint.Align.LEFT)
        canvas.drawText("“", padX, padY + markPaint.textSize * 0.72f, markPaint)

        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = min(h * 0.145f, w * 0.056f).coerceIn(22f, 44f)
            typeface = Typeface.create(fonts.forStyle(settings.fontStyle), Typeface.ITALIC)
            setShadowLayer(4f, 0f, 2f, Color.argb(90, 0, 0, 0))
        }
        val contentWidth = (w - 2 * padX).roundToInt().coerceAtLeast(80)
        val layout = StaticLayout.Builder.obtain(quote, 0, quote.length, quotePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(3)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        val textTop = (h - layout.height) / 2f - h * 0.03f
        canvas.save()
        canvas.translate(padX, textTop.coerceAtLeast(padY + markPaint.textSize * 0.4f))
        layout.draw(canvas)
        canvas.restore()

        val authorPaint = textPaint(subTint, min(h * 0.095f, w * 0.038f).coerceIn(16f, 28f), fonts.jakarta, Paint.Align.CENTER)
        drawCenteredText(canvas, "— $author", w / 2f, h - padY * 0.85f, authorPaint)
    }

    private fun drawMusicCover(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val pad = min(w, h) * 0.11f

        val titlePaint = textPaint(tint, min(w, h) * 0.11f, Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.LEFT)
        val subPaint = textPaint(subTint, min(w, h) * 0.088f, fonts.jakarta, Paint.Align.LEFT)
        canvas.drawText("Midnight Drive", pad, h - pad - subPaint.textSize * 1.45f, titlePaint)
        canvas.drawText("Glassify", pad, h - pad, subPaint)

        // Frosted pause button bottom-right
        val btnR = min(w, h) * 0.115f
        val btnCx = w - pad - btnR
        val btnCy = h - pad - btnR
        canvas.drawCircle(btnCx, btnCy, btnR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(54, 255, 255, 255) })
        canvas.drawCircle(btnCx, btnCy, btnR, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        })
        val barW = btnR * 0.22f
        val barH = btnR * 0.72f
        val pausePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tint }
        canvas.drawRoundRect(RectF(btnCx - barW * 1.4f, btnCy - barH / 2f, btnCx - barW * 0.4f, btnCy + barH / 2f), 4f, 4f, pausePaint)
        canvas.drawRoundRect(RectF(btnCx + barW * 0.4f, btnCy - barH / 2f, btnCx + barW * 1.4f, btnCy + barH / 2f), 4f, 4f, pausePaint)
    }

    private fun drawPrayerTimes(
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
        val padX = w * 0.065f
        val padY = h * 0.12f

        val prayers = WidgetCatalog.defaultPrayerSchedule
        val nextIndex = prayers.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
        val nextPrayer = prayers[nextIndex]
        val remaining = if (nextPrayer.time.isAfter(nowTime)) {
            Duration.between(nowTime, nextPrayer.time)
        } else {
            Duration.between(nowTime, LocalTime.MAX).plus(Duration.between(LocalTime.MIN, nextPrayer.time))
        }
        val remH = remaining.toHours()
        val remM = remaining.toMinutes() % 60
        val countdownStr = WidgetCatalog.formatDigits(
            String.format(Locale.US, "in %dh %02dm", remH, remM),
            settings.arabicDigits
        )

        val headerPaint = textPaint(tint, min(h * 0.12f, w * 0.044f), Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.LEFT)
        val arHeader = textPaint(COLOR_GOLD, min(h * 0.13f, w * 0.046f), fonts.amiri, Paint.Align.RIGHT)
        canvas.drawText("NEXT: ${nextPrayer.nameEn.uppercase(Locale.US)}  $countdownStr", padX, padY + headerPaint.textSize, headerPaint)
        canvas.drawText(nextPrayer.nameAr, w - padX, padY + headerPaint.textSize, arHeader)

        val timeFmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "h:mm", Locale.US)
        val slotW = (w - 2 * padX) / prayers.size
        val cardTop = h * 0.36f
        val cardBot = h - padY

        prayers.forEachIndexed { idx, slot ->
            val left = padX + idx * slotW + 4f
            val right = left + slotW - 8f
            val cx = (left + right) / 2f
            val active = idx == nextIndex

            val pillRect = RectF(left, cardTop, right, cardBot)
            canvas.drawRoundRect(pillRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (active) Color.argb(66, 10, 132, 255) else withAlpha(tint, 0.08f)
            })
            if (active) {
                canvas.drawRoundRect(pillRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_BLUE
                    style = Paint.Style.STROKE
                    strokeWidth = 2.2f
                })
            }

            val nameColor = if (active) Color.WHITE else subTint
            val timeColor = if (active) Color.WHITE else tint
            drawCenteredText(canvas, slot.nameAr, cx, cardTop + (cardBot - cardTop) * 0.25f, textPaint(nameColor, min(slotW * 0.22f, h * 0.105f), fonts.amiri, Paint.Align.CENTER))
            drawCenteredText(canvas, slot.nameEn, cx, cardTop + (cardBot - cardTop) * 0.52f, textPaint(nameColor, min(slotW * 0.17f, h * 0.08f), fonts.jakarta, Paint.Align.CENTER))
            drawCenteredText(
                canvas,
                WidgetCatalog.formatDigits(slot.time.format(timeFmt), settings.arabicDigits),
                cx,
                cardTop + (cardBot - cardTop) * 0.78f,
                textPaint(timeColor, min(slotW * 0.22f, h * 0.10f), Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.CENTER)
            )
        }
    }

    private fun drawHijriDate(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val base = min(w, h)
        val adjusted = nowDate.plusDays(settings.hijriOffsetDays.toLong())
        val hijri = HijrahDate.from(adjusted)
        val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hMonthIdx = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val hYear = hijri.get(ChronoField.YEAR_OF_ERA)

        val monthAr = WidgetCatalog.hijriMonthsAr[hMonthIdx]
        val dayStr = WidgetCatalog.formatDigits(hDay.toString(), settings.arabicDigits)
        val yearStr = WidgetCatalog.formatDigits("$hYear هـ", settings.arabicDigits)
        val gregStr = WidgetCatalog.formatDigits(
            nowDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())),
            settings.arabicDigits
        )

        drawCenteredText(canvas, monthAr, w / 2f, h * 0.22f, textPaint(COLOR_GOLD, base * 0.135f, Typeface.create(fonts.amiri, Typeface.BOLD), Paint.Align.CENTER))
        drawCenteredText(canvas, dayStr, w / 2f, h * 0.52f, textPaint(tint, base * 0.30f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.CENTER))
        drawCenteredText(canvas, yearStr, w / 2f, h * 0.72f, textPaint(tint, base * 0.095f, fonts.amiri, Paint.Align.CENTER))
        drawCenteredText(canvas, gregStr, w / 2f, h * 0.87f, textPaint(subTint, base * 0.075f, fonts.jakarta, Paint.Align.CENTER))
    }

    private fun drawDailyAdhkar(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.085f
        val padY = h * 0.12f
        val entry = WidgetCatalog.dailyAdhkar[settings.activeAdhkarIndex % WidgetCatalog.dailyAdhkar.size]

        // Category badge top-right (RTL friendly)
        val badgePaint = textPaint(COLOR_GOLD, min(h * 0.105f, w * 0.040f), Typeface.create(fonts.amiri, Typeface.BOLD), Paint.Align.RIGHT)
        canvas.drawText(entry.category, w - padX, padY + badgePaint.textSize, badgePaint)

        val srcPaint = textPaint(subTint, min(h * 0.095f, w * 0.036f), fonts.amiri, Paint.Align.LEFT)
        canvas.drawText(entry.source, padX, padY + badgePaint.textSize, srcPaint)

        // Arabic Quran / Hadith / Adhkar body centered with StaticLayout (native Arabic RTL shaping!)
        val arPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = min(h * 0.17f, w * 0.062f).coerceIn(24f, 48f)
            typeface = Typeface.create(fonts.amiri, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, Color.argb(90, 0, 0, 0))
        }
        val contentW = (w - 2 * padX).roundToInt().coerceAtLeast(80)
        val layout = StaticLayout.Builder.obtain(entry.arabicText, 0, entry.arabicText.length, arPaint, contentW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        val textY = (h - layout.height) / 2f - h * 0.02f
        canvas.save()
        canvas.translate(padX, textY.coerceAtLeast(padY + badgePaint.textSize * 1.4f))
        layout.draw(canvas)
        canvas.restore()

        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTint
            textSize = min(h * 0.088f, w * 0.034f).coerceIn(15f, 26f)
            typeface = fonts.jakarta
        }
        val transLayout = StaticLayout.Builder.obtain(entry.translation, 0, entry.translation.length, transPaint, contentW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(1)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(padX, h - padY - transLayout.height)
        transLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawYearProgress(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowTime: LocalTime,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.08f
        val padY = h * 0.13f

        val dayFrac = (nowTime.toSecondOfDay() / 86400f).coerceIn(0f, 1f)
        val monthFrac = (nowDate.dayOfMonth.toFloat() / nowDate.lengthOfMonth().toFloat()).coerceIn(0f, 1f)
        val yearFrac = (nowDate.dayOfYear.toFloat() / nowDate.lengthOfYear().toFloat()).coerceIn(0f, 1f)

        val rows = listOf(
            Triple("Day", dayFrac, COLOR_BLUE),
            Triple("Month", monthFrac, COLOR_GOLD),
            Triple("Year ${nowDate.year}", yearFrac, COLOR_MINT)
        )

        val rowSpace = (h - 2 * padY) / rows.size
        val labelSize = min(rowSpace * 0.34f, w * 0.042f)
        val labelPaint = textPaint(tint, labelSize, Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.LEFT)
        val pctPaint = textPaint(subTint, labelSize, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.RIGHT)

        rows.forEachIndexed { i, (label, frac, accent) ->
            val top = padY + i * rowSpace
            canvas.drawText(label, padX, top + labelSize, labelPaint)
            val pctStr = WidgetCatalog.formatDigits("${(frac * 100f).roundToInt()}%", settings.arabicDigits)
            canvas.drawText(pctStr, w - padX, top + labelSize, pctPaint)

            drawGlassProgressBar(
                canvas = canvas,
                left = padX,
                top = top + labelSize + rowSpace * 0.18f,
                right = w - padX,
                bottom = top + labelSize + rowSpace * 0.44f,
                fraction = frac,
                trackColor = withAlpha(tint, 0.16f),
                fillColor = accent
            )
        }
    }

    private fun drawCustomCountdown(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        nowDate: LocalDate,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val base = min(w, h)
        val targetDate = LocalDate.ofEpochDay(settings.countdownTargetEpochDay)
        val daysLeft = ChronoUnit.DAYS.between(nowDate, targetDate).coerceAtLeast(0L)
        val title = settings.countdownTitle.ifBlank { "Event" }

        drawCenteredText(
            canvas,
            title.uppercase(Locale.getDefault()),
            w / 2f,
            h * 0.22f,
            textPaint(subTint, base * 0.092f, Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.CENTER)
        )
        drawCenteredText(
            canvas,
            WidgetCatalog.formatDigits(daysLeft.toString(), settings.arabicDigits),
            w / 2f,
            h * 0.54f,
            textPaint(tint, base * 0.34f, Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.CENTER)
        )
        val unitLabel = if (daysLeft == 1L) "DAY REMAINING" else "DAYS REMAINING"
        drawCenteredText(
            canvas,
            unitLabel,
            w / 2f,
            h * 0.78f,
            textPaint(COLOR_BLUE, base * 0.08f, Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.CENTER)
        )
    }

    private fun drawStorageSystem(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        battery: BatterySnapshot,
        storage: StorageSnapshot,
        settings: WidgetSettings,
        tint: Int,
        subTint: Int,
        fonts: WidgetTypefaceSet
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val padX = w * 0.075f
        val padY = h * 0.14f

        val headerPaint = textPaint(subTint, min(h * 0.105f, w * 0.038f), Typeface.create(fonts.jakarta, Typeface.BOLD), Paint.Align.LEFT)
        canvas.drawText("DEVICE SYSTEM", padX, padY + headerPaint.textSize, headerPaint)

        val storageStr = WidgetCatalog.formatDigits(
            String.format(Locale.US, "%.1f / %.0f GB", storage.usedGb, storage.totalGb),
            settings.arabicDigits
        )
        val freeStr = WidgetCatalog.formatDigits(
            String.format(Locale.US, "%.1f GB Free", storage.freeGb),
            settings.arabicDigits
        )
        val valPaint = textPaint(tint, min(h * 0.165f, w * 0.056f), Typeface.create(fonts.grotesk, Typeface.BOLD), Paint.Align.LEFT)
        val rightValPaint = textPaint(subTint, min(h * 0.115f, w * 0.042f), fonts.jakarta, Paint.Align.RIGHT)

        // Storage row
        canvas.drawText("Storage  $storageStr", padX, h * 0.44f, valPaint)
        canvas.drawText(freeStr, w - padX, h * 0.44f, rightValPaint)
        drawGlassProgressBar(
            canvas,
            padX, h * 0.50f, w - padX, h * 0.58f,
            storage.usedPercent / 100f,
            withAlpha(tint, 0.16f),
            COLOR_BLUE
        )

        // Battery row
        val batText = WidgetCatalog.formatDigits("Battery  ${battery.levelPercent}%", settings.arabicDigits)
        canvas.drawText(batText, padX, h * 0.77f, valPaint)
        canvas.drawText(if (battery.isCharging) "⚡ Charging" else "On Battery", w - padX, h * 0.77f, rightValPaint)
        drawGlassProgressBar(
            canvas,
            padX, h * 0.83f, w - padX, h * 0.91f,
            battery.levelPercent / 100f,
            withAlpha(tint, 0.16f),
            if (battery.isCharging) COLOR_MINT else tint
        )
    }

    private fun drawGlassProgressBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        fraction: Float,
        trackColor: Int,
        fillColor: Int
    ) {
        val barH = (bottom - top).coerceAtLeast(6f)
        val radius = barH / 2f
        canvas.drawRoundRect(
            RectF(left, top, right, bottom),
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
        )
        val clamped = fraction.coerceIn(0.04f, 1f)
        val fillRight = (left + (right - left) * clamped).coerceAtLeast(left + barH)
        canvas.drawRoundRect(
            RectF(left, top, fillRight, bottom),
            radius,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    left, top, fillRight, top,
                    withAlpha(fillColor, 0.80f),
                    fillColor,
                    Shader.TileMode.CLAMP
                )
            }
        )
    }

    private fun drawCenteredText(canvas: Canvas, text: String, cx: Float, cy: Float, paint: Paint) {
        val fm = paint.fontMetrics
        val baseline = cy - (fm.descent + fm.ascent) / 2f
        canvas.drawText(text, cx, baseline, paint)
    }

    private fun textPaint(
        color: Int,
        sizePx: Float,
        typeface: Typeface,
        align: Paint.Align
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.textSize = sizePx.coerceAtLeast(12f)
        this.typeface = typeface
        this.textAlign = align
        setShadowLayer(sizePx * 0.08f, 0f, sizePx * 0.04f, Color.argb(95, 0, 0, 0))
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255f).roundToInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
