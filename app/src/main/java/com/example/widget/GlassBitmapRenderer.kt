package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.GlassStyle
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object GlassBitmapRenderer {

    /**
     * Renders a crisp frosted-glass container bitmap with user opacity, corner radius,
     * and a 1dp top-left-to-bottom-right light-reflection border for Jetpack Glance widgets.
     */
    fun renderGlassBackdrop(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        settings: WidgetSettings
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val strokePx = (1.1f * density).coerceAtLeast(2f)
        val inset = strokePx / 2f
        val rect = RectF(inset, inset, widthPx - inset, heightPx - inset)
        val radiusPx = (settings.cornerRadiusDp * density)
            .coerceAtMost(min(widthPx, heightPx) / 2f)

        val alpha = (settings.opacity.coerceIn(0.10f, 0.60f) * 255).toInt()
        val baseFillColor = when (settings.glassStyle) {
            GlassStyle.LIGHT -> Color.argb(alpha, 255, 255, 255)
            GlassStyle.DARK -> Color.argb(alpha, 12, 13, 18)
        }

        // Subtle inner frosted sheen gradient
        val topSheen = when (settings.glassStyle) {
            GlassStyle.LIGHT -> Color.argb((alpha * 1.25f).toInt().coerceAtMost(200), 255, 255, 255)
            GlassStyle.DARK -> Color.argb((alpha * 0.85f).toInt().coerceAtLeast(20), 28, 30, 38)
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                intArrayOf(topSheen, baseFillColor),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, fillPaint)

        // Specular 1dp light-reflection border (bright top-left -> transparent bottom-right)
        val borderColors = when (settings.glassStyle) {
            GlassStyle.LIGHT -> intArrayOf(
                Color.argb(170, 255, 255, 255),
                Color.argb(45, 255, 255, 255),
                Color.argb(15, 255, 255, 255)
            )
            GlassStyle.DARK -> intArrayOf(
                Color.argb(120, 255, 255, 255),
                Color.argb(30, 255, 255, 255),
                Color.argb(10, 255, 255, 255)
            )
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            shader = LinearGradient(
                0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                borderColors,
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radiusPx, radiusPx, borderPaint)

        return bitmap
    }

    /**
     * Renders a sleek frosted glass progress bar bitmap for the Battery Status widget.
     */
    fun renderBatteryBar(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        percent: Int,
        isCharging: Boolean,
        tintColorArgb: Long
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = heightPx / 2f

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(48, 255, 255, 255)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()), radius, radius, trackPaint)

        val clamped = percent.coerceIn(4, 100) / 100f
        val fillWidth = (widthPx * clamped).coerceAtLeast(heightPx.toFloat())
        val baseAccent = if (isCharging) 0xFF30D158.toInt() else tintColorArgb.toInt()
        val endAccent = if (isCharging) 0xFF64E887.toInt() else Color.argb(
            235,
            Color.red(baseAccent),
            Color.green(baseAccent),
            Color.blue(baseAccent)
        )

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                0f, 0f, fillWidth, 0f,
                baseAccent,
                endAccent,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(0f, 0f, fillWidth, heightPx.toFloat()), radius, radius, fillPaint)
        return bitmap
    }

    /**
     * Renders an analog Glassify clock dial bitmap (Clock Bold / Classic / Dots) for Glance.
     */
    fun renderAnalogClockDial(
        sizePx: Int,
        settings: WidgetSettings,
        time: LocalTime
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx * 0.44f
        val tint = settings.tintColorArgb.toInt()

        // Inner circular frosted bezel
        val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (settings.glassStyle == GlassStyle.DARK) {
                Color.argb(72, 255, 255, 255)
            } else {
                Color.argb(40, 0, 0, 0)
            }
            style = Paint.Style.STROKE
            strokeWidth = sizePx * 0.008f
        }
        canvas.drawCircle(cx, cy, radius, dialPaint)

        val showNumbers = settings.activeClockKind == WidgetKind.CLOCK_BOLD ||
            settings.activeClockKind == WidgetKind.CLOCK_CLASSIC

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, Color.red(tint), Color.green(tint), Color.blue(tint))
            strokeCap = Paint.Cap.ROUND
        }

        if (settings.activeClockKind == WidgetKind.CLOCK_DOTS) {
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val isCardinal = i % 3 == 0
                val dotRadius = if (isCardinal) sizePx * 0.018f else sizePx * 0.009f
                val dist = radius * 0.86f
                tickPaint.alpha = if (isCardinal) 240 else 110
                canvas.drawCircle(
                    cx + (dist * cos(angle)).toFloat(),
                    cy + (dist * sin(angle)).toFloat(),
                    dotRadius,
                    tickPaint
                )
            }
        } else {
            for (i in 0 until 60) {
                val angle = Math.toRadians((i * 6 - 90).toDouble())
                val isHour = i % 5 == 0
                val outer = radius * 0.94f
                val inner = if (isHour) radius * 0.84f else radius * 0.89f
                tickPaint.strokeWidth = if (isHour) sizePx * 0.011f else sizePx * 0.005f
                tickPaint.alpha = if (isHour) 225 else 95
                canvas.drawLine(
                    cx + (inner * cos(angle)).toFloat(),
                    cy + (inner * sin(angle)).toFloat(),
                    cx + (outer * cos(angle)).toFloat(),
                    cy + (outer * sin(angle)).toFloat(),
                    tickPaint
                )
            }
        }

        if (showNumbers) {
            val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = tint
                textAlign = Paint.Align.CENTER
                textSize = sizePx * 0.072f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val fm = numberPaint.fontMetrics
            val textOffset = (fm.descent + fm.ascent) / 2f
            val numRadius = radius * 0.70f
            for (n in 1..12) {
                val angle = Math.toRadians((n * 30 - 90).toDouble())
                val nx = cx + (numRadius * cos(angle)).toFloat()
                val ny = cy + (numRadius * sin(angle)).toFloat() - textOffset
                canvas.drawText(n.toString(), nx, ny, numberPaint)
            }
        }

        val hourAngle = Math.toRadians((((time.hour % 12) + time.minute / 60.0) * 30.0) - 90.0)
        val minuteAngle = Math.toRadians((time.minute * 6.0) - 90.0)
        val secondAngle = Math.toRadians((time.second * 6.0) - 90.0)

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }

        // Hour hand
        handPaint.strokeWidth = sizePx * 0.032f
        canvas.drawLine(
            cx,
            cy,
            cx + (radius * 0.48f * cos(hourAngle)).toFloat(),
            cy + (radius * 0.48f * sin(hourAngle)).toFloat(),
            handPaint
        )

        // Minute hand
        handPaint.strokeWidth = sizePx * 0.022f
        canvas.drawLine(
            cx,
            cy,
            cx + (radius * 0.74f * cos(minuteAngle)).toFloat(),
            cy + (radius * 0.74f * sin(minuteAngle)).toFloat(),
            handPaint
        )

        // Signature crimson red second hand
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFF3B30.toInt()
            strokeWidth = sizePx * 0.011f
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
        canvas.drawCircle(cx, cy, sizePx * 0.024f, secPaint)

        return bitmap
    }
}
