package com.example.widget

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import com.example.data.WidgetKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders live-clock dial plates (WITHOUT static hands) and vertical 12-o'clock
 * analog hand bitmaps for Android's native <AnalogClock> RemoteViews widget.
 */
internal object LiveClockBitmapDrawer {

    private const val COLOR_CRIMSON = 0xFFFF3B30.toInt()
    private const val STANDARD_DIAL_RADIUS_RATIO = 0.43f
    private const val FLAT_DIAL_RADIUS_RATIO = 0.39f
    private const val WIDE_DIAL_RADIUS_RATIO = 0.38f

    fun drawAnalogDialOnly(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        minSidePx: Float,
        kind: WidgetKind,
        tint: Int
    ) {
        when (kind) {
            WidgetKind.CLOCK_BOLD -> drawCircularDial(canvas, cx, cy, minSidePx * STANDARD_DIAL_RADIUS_RATIO, tint, boldNumerals = true, dotsOnly = false)
            WidgetKind.CLOCK_CLASSIC -> drawCircularDial(canvas, cx, cy, minSidePx * STANDARD_DIAL_RADIUS_RATIO, tint, boldNumerals = false, dotsOnly = false)
            WidgetKind.CLOCK_DOTS -> drawCircularDial(canvas, cx, cy, minSidePx * STANDARD_DIAL_RADIUS_RATIO, tint, boldNumerals = false, dotsOnly = true)
            WidgetKind.CLOCK_FLAT -> drawScallopedDialOnly(canvas, cx, cy, minSidePx * FLAT_DIAL_RADIUS_RATIO, tint)
            WidgetKind.CLOCK_WIDE -> drawWideCenterDialOnly(canvas, cx, cy, minSidePx * WIDE_DIAL_RADIUS_RATIO, tint)
            else -> drawCircularDial(canvas, cx, cy, minSidePx * STANDARD_DIAL_RADIUS_RATIO, tint, boldNumerals = true, dotsOnly = false)
        }
    }

    fun drawClockWidePerimeterTicks(
        canvas: Canvas,
        surface: WidgetRenderSurface,
        tint: Int
    ) {
        val w = surface.widthPx.toFloat()
        val h = surface.heightPx.toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val pad = min(w, h) * 0.065f
        val halfW = w / 2f - pad
        val halfH = h / 2f - pad
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }

        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val dx = cos(angle).toFloat()
            val dy = sin(angle).toFloat()
            val tx = if (kotlin.math.abs(dx) > 1e-4f) halfW / kotlin.math.abs(dx) else Float.MAX_VALUE
            val ty = if (kotlin.math.abs(dy) > 1e-4f) halfH / kotlin.math.abs(dy) else Float.MAX_VALUE
            val distToEdge = min(tx, ty)

            val isCardinal = i % 15 == 0
            val isFiveMin = i % 5 == 0
            val tickLen = when {
                isCardinal -> min(w, h) * 0.095f
                isFiveMin -> min(w, h) * 0.072f
                else -> min(w, h) * 0.048f
            }
            tickPaint.color = withAlpha(
                tint,
                when {
                    isCardinal -> 0.90f
                    isFiveMin -> 0.58f
                    else -> 0.28f
                }
            )
            tickPaint.strokeWidth = when {
                isCardinal -> (2.4f * surface.effectiveDensity).coerceAtLeast(3.5f)
                isFiveMin -> (1.7f * surface.effectiveDensity).coerceAtLeast(2.4f)
                else -> (1.1f * surface.effectiveDensity).coerceAtLeast(1.6f)
            }
            canvas.drawLine(
                cx + dx * (distToEdge - tickLen),
                cy + dy * (distToEdge - tickLen),
                cx + dx * distToEdge,
                cy + dy * distToEdge,
                tickPaint
            )
        }
    }

    /**
     * Draws an hour hand pointing straight UP (12 o'clock) from center (sizePx/2, sizePx/2).
     * Android's native <AnalogClock> rotates this drawable continuously in real time.
     */
    fun drawVerticalHourHand(
        canvas: Canvas,
        sizePx: Int,
        kind: WidgetKind,
        tint: Int
    ) {
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = dialRadiusFor(sizePx.toFloat(), kind)

        if (kind == WidgetKind.CLOCK_FLAT) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = tint
                strokeCap = Paint.Cap.ROUND
                style = Paint.Style.STROKE
                strokeWidth = radius * 0.24f
            }
            canvas.drawLine(cx, cy, cx, cy - radius * 0.44f, pillPaint)
            return
        }

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.075f
            setShadowLayer(radius * 0.04f, 0f, radius * 0.02f, Color.argb(95, 0, 0, 0))
        }
        canvas.drawLine(cx, cy, cx, cy - radius * 0.46f, handPaint)
    }

    /**
     * Draws a minute hand pointing straight UP (12 o'clock) from center (sizePx/2, sizePx/2).
     */
    fun drawVerticalMinuteHand(
        canvas: Canvas,
        sizePx: Int,
        kind: WidgetKind,
        tint: Int
    ) {
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = dialRadiusFor(sizePx.toFloat(), kind)

        if (kind == WidgetKind.CLOCK_FLAT) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tint, 0.46f)
                strokeCap = Paint.Cap.ROUND
                style = Paint.Style.STROKE
                strokeWidth = radius * 0.24f
            }
            canvas.drawLine(cx, cy, cx, cy - radius * 0.62f, pillPaint)
            return
        }

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.052f
            setShadowLayer(radius * 0.04f, 0f, radius * 0.02f, Color.argb(95, 0, 0, 0))
        }
        canvas.drawLine(cx, cy, cx, cy - radius * 0.72f, handPaint)
    }

    /**
     * Draws the signature crimson red (#FF3B30) second hand pointing straight UP (12 o'clock),
     * with a balanced counterweight tail and solid center pivot dot.
     */
    fun drawVerticalSecondHand(
        canvas: Canvas,
        sizePx: Int,
        kind: WidgetKind
    ) {
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = dialRadiusFor(sizePx.toFloat(), kind)

        if (kind == WidgetKind.CLOCK_FLAT) {
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_CRIMSON
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx, cy - radius * 0.78f, radius * 0.075f, dotPaint)
            return
        }

        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CRIMSON
            strokeWidth = radius * 0.026f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
            setShadowLayer(radius * 0.025f, 0f, radius * 0.015f, Color.argb(80, 0, 0, 0))
        }
        canvas.drawLine(cx, cy + radius * 0.14f, cx, cy - radius * 0.80f, secPaint)

        val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CRIMSON
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius * 0.054f, hubPaint)
    }

    private fun dialRadiusFor(sizePx: Float, kind: WidgetKind): Float = when (kind) {
        WidgetKind.CLOCK_FLAT -> sizePx * FLAT_DIAL_RADIUS_RATIO
        WidgetKind.CLOCK_WIDE -> sizePx * WIDE_DIAL_RADIUS_RATIO
        else -> sizePx * STANDARD_DIAL_RADIUS_RATIO
    }

    private fun drawCircularDial(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        tint: Int,
        boldNumerals: Boolean,
        dotsOnly: Boolean
    ) {
        val platePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(tint, if (boldNumerals) 0.08f else 0.04f)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, platePaint)

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }

        if (dotsOnly) {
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
            return
        }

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

        val numSize = radius * if (boldNumerals) 0.18f else 0.14f
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            textSize = numSize
            typeface = Typeface.create(
                Typeface.SANS_SERIF,
                if (boldNumerals) Typeface.BOLD else Typeface.NORMAL
            )
            textAlign = Paint.Align.CENTER
            setShadowLayer(numSize * 0.08f, 0f, numSize * 0.04f, Color.argb(95, 0, 0, 0))
        }
        val fm = numPaint.fontMetrics
        val yOffset = (fm.descent + fm.ascent) / 2f
        val numDist = radius * if (boldNumerals) 0.67f else 0.75f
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

    private fun drawScallopedDialOnly(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        baseRadius: Float,
        tint: Int
    ) {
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
        canvas.drawPath(
            path,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tint, 0.13f)
                style = Paint.Style.FILL
            }
        )
        canvas.drawPath(
            path,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(tint, 0.24f)
                style = Paint.Style.STROKE
                strokeWidth = baseRadius * 0.018f
            }
        )
    }

    private fun drawWideCenterDialOnly(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        tint: Int
    ) {
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val cardinal = i % 3 == 0
            val outer = radius * 0.96f
            val inner = if (cardinal) radius * 0.80f else radius * 0.87f
            tickPaint.color = withAlpha(tint, if (cardinal) 0.85f else 0.35f)
            tickPaint.strokeWidth = if (cardinal) radius * 0.032f else radius * 0.018f
            canvas.drawLine(
                cx + (inner * cos(angle)).toFloat(),
                cy + (inner * sin(angle)).toFloat(),
                cx + (outer * cos(angle)).toFloat(),
                cy + (outer * sin(angle)).toFloat(),
                tickPaint
            )
        }
    }

    private fun withAlpha(color: Int, alphaFraction: Float): Int {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255f).roundToInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
