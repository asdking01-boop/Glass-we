package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatterySnapshot
import com.example.data.StorageSnapshot
import com.example.data.WidgetCatalog
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.CrimsonSecondHand
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.WarmGoldBadge
import com.example.ui.theme.toFontFamily
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders any Glassify widget using the user's current customization settings.
 * Mirrors the exact visual designs from the Glassify reference screenshots.
 */
@Composable
fun GlassWidgetPreview(
    kind: WidgetKind,
    settings: WidgetSettings,
    nowTime: LocalTime,
    nowDate: LocalDate,
    battery: BatterySnapshot,
    storage: StorageSnapshot = StorageSnapshot(),
    isOnWallpaper: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = Color(settings.tintColorArgb)
    val subTint = tint.copy(alpha = 0.66f)

    GlassCardContainer(
        modifier = modifier,
        glassStyle = settings.glassStyle,
        opacity = settings.opacity,
        cornerRadius = settings.cornerRadiusDp.dp,
        borderGlowIntensity = settings.borderGlowIntensity,
        isOnWallpaper = isOnWallpaper
    ) {
        when (kind) {
            WidgetKind.CLOCK_BOLD -> AnalogClockVisual(
                nowTime = nowTime,
                tint = tint,
                style = AnalogDialStyle.BOLD
            )
            WidgetKind.CLOCK_CLASSIC -> AnalogClockVisual(
                nowTime = nowTime,
                tint = tint,
                style = AnalogDialStyle.CLASSIC
            )
            WidgetKind.CLOCK_DOTS -> AnalogClockVisual(
                nowTime = nowTime,
                tint = tint,
                style = AnalogDialStyle.DOTS
            )
            WidgetKind.CLOCK_FLAT -> ScallopedClockFlatVisual(
                nowTime = nowTime,
                tint = tint
            )
            WidgetKind.CLOCK_WIDE -> ClockWideVisual(
                nowTime = nowTime,
                tint = tint
            )
            WidgetKind.DIGITAL_TALL -> DigitalTallVisual(
                nowTime = nowTime,
                use24h = settings.use24HourFormat,
                tint = tint
            )
            WidgetKind.DIGITAL_STACKED -> DigitalStackedVisual(
                nowTime = nowTime,
                use24h = settings.use24HourFormat,
                tint = tint
            )
            WidgetKind.DIGITAL_SERIF -> DigitalSerifVisual(
                nowTime = nowTime,
                use24h = settings.use24HourFormat,
                tint = tint
            )
            WidgetKind.DIGITAL_INLINE -> DigitalInlineVisual(
                nowTime = nowTime,
                use24h = settings.use24HourFormat,
                tint = tint
            )
            WidgetKind.DIGITAL_WORLD -> DigitalWorldVisual(
                tint = tint,
                subTint = subTint
            )
            WidgetKind.DATE_CLASSIC -> DateClassicVisual(
                nowDate = nowDate,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.DATE_BANNER -> DateBannerVisual(
                nowDate = nowDate,
                tint = tint
            )
            WidgetKind.CALENDAR_MONTH -> CalendarMonthVisual(
                nowDate = nowDate,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.BATTERY_STATUS -> BatteryWideVisual(
                battery = battery,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.BATTERY_COMPACT -> BatteryRingVisual(
                battery = battery,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.WEATHER_GLASS -> WeatherGlassVisual(
                city = settings.weatherCity,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.DAILY_QUOTE -> DailyQuoteVisual(
                quote = settings.quoteText,
                author = settings.quoteAuthor,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.MUSIC_COVER -> MusicCoverVisual(
                tint = tint,
                subTint = subTint
            )
            WidgetKind.PRAYER_TIMES -> PrayerTimesVisual(
                nowTime = nowTime,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.HIJRI_DATE -> HijriDateVisual(
                nowDate = nowDate,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.DAILY_ADHKAR -> DailyAdhkarVisual(
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.YEAR_PROGRESS -> YearProgressVisual(
                nowTime = nowTime,
                nowDate = nowDate,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.CUSTOM_COUNTDOWN -> CustomCountdownVisual(
                nowDate = nowDate,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.STORAGE_SYSTEM -> StorageSystemVisual(
                battery = battery,
                storage = storage,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
            WidgetKind.DATE_DAYS -> DateDaysVisual(
                nowDate = nowDate,
                settings = settings,
                tint = tint
            )
            WidgetKind.DATE_MONTHS -> DateMonthsVisual(
                nowDate = nowDate,
                settings = settings,
                tint = tint
            )
            WidgetKind.DATE_BANNER_DUAL -> DateBannerDualVisual(
                nowDate = nowDate,
                settings = settings,
                tint = tint
            )
            WidgetKind.PRAYER_PAIR -> PrayerPairVisual(
                nowTime = nowTime,
                settings = settings,
                tint = tint
            )
            WidgetKind.PRAYER_PILL -> PrayerPillVisual(
                nowTime = nowTime,
                settings = settings,
                tint = tint,
                subTint = subTint
            )
        }
    }
}

private enum class AnalogDialStyle { BOLD, CLASSIC, DOTS }

@Composable
private fun AnalogClockVisual(
    nowTime: LocalTime,
    tint: Color,
    style: AnalogDialStyle
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = min(size.width, size.height) * 0.48f

        // Subtle circular dial plate
        drawCircle(
            color = tint.copy(alpha = if (style == AnalogDialStyle.BOLD) 0.07f else 0.04f),
            radius = radius,
            center = Offset(cx, cy)
        )

        if (style == AnalogDialStyle.DOTS) {
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val cardinal = i % 3 == 0
                val dist = radius * 0.88f
                drawCircle(
                    color = tint.copy(alpha = if (cardinal) 0.95f else 0.35f),
                    radius = if (cardinal) radius * 0.045f else radius * 0.022f,
                    center = Offset(
                        cx + (dist * cos(angle)).toFloat(),
                        cy + (dist * sin(angle)).toFloat()
                    )
                )
            }
        } else {
            for (i in 0 until 60) {
                val angle = Math.toRadians((i * 6 - 90).toDouble())
                val isHour = i % 5 == 0
                val outer = radius * 0.96f
                val inner = if (isHour) radius * 0.85f else radius * 0.91f
                drawLine(
                    color = tint.copy(alpha = if (isHour) 0.88f else 0.28f),
                    start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                    end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                    strokeWidth = if (isHour) radius * 0.026f else radius * 0.012f,
                    cap = StrokeCap.Round
                )
            }

            // Crisp numbers 1..12 matching Clock Bold & Clock Classic screenshots
            val numPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.argb(
                    (tint.alpha * 255).toInt(),
                    (tint.red * 255).toInt(),
                    (tint.green * 255).toInt(),
                    (tint.blue * 255).toInt()
                )
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = radius * if (style == AnalogDialStyle.BOLD) 0.175f else 0.135f
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.SANS_SERIF,
                    if (style == AnalogDialStyle.BOLD) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL
                )
            }
            val fm = numPaint.fontMetrics
            val textOffset = (fm.descent + fm.ascent) / 2f
            val numDist = radius * if (style == AnalogDialStyle.BOLD) 0.68f else 0.76f
            for (n in 1..12) {
                val angle = Math.toRadians((n * 30 - 90).toDouble())
                val nx = cx + (numDist * cos(angle)).toFloat()
                val ny = cy + (numDist * sin(angle)).toFloat() - textOffset
                drawContext.canvas.nativeCanvas.drawText(n.toString(), nx, ny, numPaint)
            }
        }

        drawGlassClockHands(cx, cy, radius, nowTime, tint)
    }
}

private fun DrawScope.drawGlassClockHands(
    cx: Float,
    cy: Float,
    radius: Float,
    nowTime: LocalTime,
    tint: Color
) {
    val hourAngle = Math.toRadians((((nowTime.hour % 12) + nowTime.minute / 60.0) * 30.0) - 90.0)
    val minuteAngle = Math.toRadians((nowTime.minute * 6.0) - 90.0)
    val secondAngle = Math.toRadians((nowTime.second * 6.0) - 90.0)

    // Hour hand (pill shape)
    drawLine(
        color = tint,
        start = Offset(cx, cy),
        end = Offset(
            cx + (radius * 0.46f * cos(hourAngle)).toFloat(),
            cy + (radius * 0.46f * sin(hourAngle)).toFloat()
        ),
        strokeWidth = radius * 0.075f,
        cap = StrokeCap.Round
    )
    // Minute hand
    drawLine(
        color = tint,
        start = Offset(cx, cy),
        end = Offset(
            cx + (radius * 0.72f * cos(minuteAngle)).toFloat(),
            cy + (radius * 0.72f * sin(minuteAngle)).toFloat()
        ),
        strokeWidth = radius * 0.052f,
        cap = StrokeCap.Round
    )
    // Signature crimson red second hand
    drawLine(
        color = CrimsonSecondHand,
        start = Offset(
            cx - (radius * 0.14f * cos(secondAngle)).toFloat(),
            cy - (radius * 0.14f * sin(secondAngle)).toFloat()
        ),
        end = Offset(
            cx + (radius * 0.80f * cos(secondAngle)).toFloat(),
            cy + (radius * 0.80f * sin(secondAngle)).toFloat()
        ),
        strokeWidth = radius * 0.024f,
        cap = StrokeCap.Round
    )
    drawCircle(color = CrimsonSecondHand, radius = radius * 0.052f, center = Offset(cx, cy))
}

@Composable
private fun ScallopedClockFlatVisual(
    nowTime: LocalTime,
    tint: Color
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = min(size.width, size.height) * 0.43f

        // 12-scallop organic cookie dial matching Clock Flat screenshot
        val path = Path()
        val steps = 180
        for (i in 0..steps) {
            val theta = (i.toDouble() / steps) * 2.0 * PI
            val r = baseRadius * (1.0 + 0.075 * cos(12.0 * theta))
            val x = cx + (r * cos(theta)).toFloat()
            val y = cy + (r * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = tint.copy(alpha = 0.12f))

        val hourAngle = Math.toRadians((((nowTime.hour % 12) + nowTime.minute / 60.0) * 30.0) - 90.0)
        val minuteAngle = Math.toRadians((nowTime.minute * 6.0) - 90.0)
        val secondAngle = Math.toRadians((nowTime.second * 6.0) - 90.0)

        // Thick pill minute hand (translucent)
        drawLine(
            color = tint.copy(alpha = 0.42f),
            start = Offset(cx, cy),
            end = Offset(
                cx + (baseRadius * 0.62f * cos(minuteAngle)).toFloat(),
                cy + (baseRadius * 0.62f * sin(minuteAngle)).toFloat()
            ),
            strokeWidth = baseRadius * 0.24f,
            cap = StrokeCap.Round
        )
        // Thick pill hour hand (crisp bright)
        drawLine(
            color = tint,
            start = Offset(cx, cy),
            end = Offset(
                cx + (baseRadius * 0.44f * cos(hourAngle)).toFloat(),
                cy + (baseRadius * 0.44f * sin(hourAngle)).toFloat()
            ),
            strokeWidth = baseRadius * 0.24f,
            cap = StrokeCap.Round
        )
        // Red floating second dot
        drawCircle(
            color = CrimsonSecondHand,
            radius = baseRadius * 0.075f,
            center = Offset(
                cx + (baseRadius * 0.78f * cos(secondAngle)).toFloat(),
                cy + (baseRadius * 0.78f * sin(secondAngle)).toFloat()
            )
        )
    }
}

@Composable
private fun ClockWideVisual(
    nowTime: LocalTime,
    tint: Color
) {
    val hourStr = String.format(Locale.US, "%02d", if (nowTime.hour % 12 == 0) 12 else nowTime.hour % 12)
    val minStr = String.format(Locale.US, "%02d", nowTime.minute)

    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // 4-side radial perimeter tick ring + central hands matching Clock Wide screenshot
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val halfW = w / 2f - 4f
            val halfH = h / 2f - 4f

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
                    isCardinal -> 18f
                    isFiveMin -> 14f
                    else -> 9f
                }
                val outerX = cx + dx * distToEdge
                val outerY = cy + dy * distToEdge
                val innerX = cx + dx * (distToEdge - tickLen)
                val innerY = cy + dy * (distToEdge - tickLen)

                drawLine(
                    color = tint.copy(alpha = when {
                        isCardinal -> 0.90f
                        isFiveMin -> 0.58f
                        else -> 0.28f
                    }),
                    start = Offset(innerX, innerY),
                    end = Offset(outerX, outerY),
                    strokeWidth = if (isCardinal) 3.6f else if (isFiveMin) 2.6f else 1.8f,
                    cap = StrokeCap.Round
                )
            }

            drawGlassClockHands(cx, cy, min(w, h) * 0.42f, nowTime, tint)
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 34.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = hourStr,
                style = TextStyle(
                    fontFamily = BebasNeueFamily,
                    fontSize = 54.sp,
                    color = tint.copy(alpha = 0.34f)
                )
            )
            Text(
                text = minStr,
                style = TextStyle(
                    fontFamily = BebasNeueFamily,
                    fontSize = 54.sp,
                    color = tint.copy(alpha = 0.34f)
                )
            )
        }
    }
}

@Composable
private fun DigitalTallVisual(
    nowTime: LocalTime,
    use24h: Boolean,
    tint: Color
) {
    val pattern = if (use24h) "HH:mm" else "hh:mm"
    val timeText = nowTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glassy vertical gradient fill echoing tall condensed Digital Clock screenshot
        Text(
            text = timeText,
            style = TextStyle(
                fontFamily = BebasNeueFamily,
                fontSize = 76.sp,
                letterSpacing = 1.sp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.96f),
                        tint.copy(alpha = 0.46f),
                        tint.copy(alpha = 0.16f)
                    )
                )
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DigitalStackedVisual(
    nowTime: LocalTime,
    use24h: Boolean,
    tint: Color
) {
    val hPattern = if (use24h) "HH" else "hh"
    val hours = nowTime.format(DateTimeFormatter.ofPattern(hPattern, Locale.US))
    val minutes = nowTime.format(DateTimeFormatter.ofPattern("mm", Locale.US))

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = hours,
            modifier = Modifier.offset(y = (-24).dp),
            style = TextStyle(
                fontFamily = BebasNeueFamily,
                fontSize = 68.sp,
                letterSpacing = 2.sp,
                brush = Brush.verticalGradient(
                    colors = listOf(tint.copy(alpha = 0.95f), tint.copy(alpha = 0.35f))
                )
            )
        )
        Text(
            text = minutes,
            modifier = Modifier.offset(y = 24.dp),
            style = TextStyle(
                fontFamily = BebasNeueFamily,
                fontSize = 68.sp,
                letterSpacing = 2.sp,
                brush = Brush.verticalGradient(
                    colors = listOf(tint.copy(alpha = 0.98f), tint.copy(alpha = 0.28f))
                )
            )
        )
    }
}

@Composable
private fun DigitalSerifVisual(
    nowTime: LocalTime,
    use24h: Boolean,
    tint: Color
) {
    val pattern = if (use24h) "HH:mm" else "hh:mm"
    val timeText = nowTime.format(DateTimeFormatter.ofPattern(pattern, Locale.US))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = timeText,
            style = TextStyle(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 64.sp,
                letterSpacing = 2.sp,
                brush = Brush.verticalGradient(
                    colors = listOf(tint.copy(alpha = 0.95f), tint.copy(alpha = 0.34f))
                )
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DigitalInlineVisual(
    nowTime: LocalTime,
    use24h: Boolean,
    tint: Color
) {
    val hPattern = if (use24h) "HH" else "hh"
    val hours = nowTime.format(DateTimeFormatter.ofPattern(hPattern, Locale.US))
    val minutes = nowTime.format(DateTimeFormatter.ofPattern("mm", Locale.US))

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = hours,
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 68.sp,
                letterSpacing = (-4).sp,
                brush = Brush.horizontalGradient(
                    colors = listOf(tint.copy(alpha = 0.45f), tint.copy(alpha = 0.95f))
                )
            )
        )
        Text(
            text = minutes,
            modifier = Modifier.offset(x = (-8).dp),
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 68.sp,
                letterSpacing = (-4).sp,
                brush = Brush.horizontalGradient(
                    colors = listOf(tint.copy(alpha = 0.38f), tint.copy(alpha = 0.96f))
                )
            )
        )
    }
}

@Composable
private fun DigitalWorldVisual(
    tint: Color,
    subTint: Color
) {
    val dubai = ZonedDateTime.now(ZoneId.of("Asia/Dubai"))
    val brussels = ZonedDateTime.now(ZoneId.of("Europe/Brussels"))
    val timeFmt = DateTimeFormatter.ofPattern("hh:mm", Locale.US)
    val amPmFmt = DateTimeFormatter.ofPattern("a", Locale.US)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.NearMe,
                    contentDescription = null,
                    tint = subTint,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Dubai",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 12.sp,
                        color = subTint
                    )
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = dubai.format(timeFmt),
                    style = TextStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = tint
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dubai.format(amPmFmt),
                    modifier = Modifier.padding(bottom = 3.dp),
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = subTint
                    )
                )
            }
        }

        HorizontalDivider(color = tint.copy(alpha = 0.14f), thickness = 1.dp)

        Column {
            Text(
                text = "Brussels",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 12.sp,
                    color = subTint
                )
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = brussels.format(timeFmt),
                    style = TextStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = tint
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = brussels.format(amPmFmt),
                    modifier = Modifier.padding(bottom = 3.dp),
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = subTint
                    )
                )
            }
        }
    }
}

@Composable
private fun DateClassicVisual(
    nowDate: LocalDate,
    tint: Color,
    subTint: Color
) {
    val dayOfWeek = nowDate.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
    val dayNum = nowDate.dayOfMonth.toString()
    val monthYear = nowDate.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())).uppercase(Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = monthYear,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = tint
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dayOfWeek,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontSize = 13.sp,
                color = subTint
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dayNum,
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                color = tint
            )
        )
    }
}

@Composable
private fun DateBannerVisual(
    nowDate: LocalDate,
    tint: Color
) {
    val formatted = nowDate.format(DateTimeFormatter.ofPattern("EEE, MMMM d, yyyy", Locale.getDefault()))
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formatted,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 19.sp,
                color = tint
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CalendarMonthVisual(
    nowDate: LocalDate,
    tint: Color,
    subTint: Color
) {
    val yearMonth = YearMonth.from(nowDate)
    val firstDayOffset = (yearMonth.atDay(1).dayOfWeek.value - 1) // Monday = 0
    val daysInMonth = yearMonth.lengthOfMonth()
    val header = nowDate.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())).uppercase(Locale.getDefault())
    val weekLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "‹", color = subTint, fontSize = 13.sp)
            Text(
                text = header,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = tint
                )
            )
            Text(text = "›", color = subTint, fontSize = 13.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weekLetters.forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.sp,
                        color = subTint
                    )
                )
            }
        }

        val totalCells = 35
        for (row in 0 until 5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until 7) {
                    val idx = row * 7 + col
                    val day = idx - firstDayOffset + 1
                    val valid = day in 1..daysInMonth && idx < totalCells
                    val isToday = valid && day == nowDate.dayOfMonth
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(17.dp)
                            .then(
                                if (isToday) {
                                    Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(tint.copy(alpha = 0.22f))
                                        .border(0.8.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (valid) day.toString() else "·",
                            style = TextStyle(
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 9.sp,
                                color = if (valid) tint else subTint.copy(alpha = 0.35f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWideVisual(
    battery: BatterySnapshot,
    tint: Color,
    subTint: Color
) {
    val barColor = if (battery.isCharging) MintEmerald else tint
    val fraction = (battery.levelPercent.coerceIn(4, 100) / 100f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BATTERY STATUS",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = subTint
                )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(barColor.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                if (battery.isCharging) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MintEmerald,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = if (battery.isCharging) "Charging" else "On Battery",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = if (battery.isCharging) MintEmerald else tint
                    )
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${battery.levelPercent}%",
                style = TextStyle(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    color = tint
                )
            )
            Text(
                text = if (battery.levelPercent >= 80) "Optimal" else if (battery.levelPercent >= 30) "Healthy" else "Low Power",
                modifier = Modifier.padding(bottom = 7.dp),
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 12.sp,
                    color = subTint
                )
            )
        }

        // Sleek frosted glass battery progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(tint.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor.copy(alpha = 0.78f), barColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun BatteryRingVisual(
    battery: BatterySnapshot,
    tint: Color,
    subTint: Color
) {
    val sweepColor = if (battery.isCharging) MintEmerald else tint
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 16f, cap = StrokeCap.Round)
            drawArc(
                color = tint.copy(alpha = 0.14f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = sweepColor,
                startAngle = -90f,
                sweepAngle = 360f * (battery.levelPercent.coerceIn(0, 100) / 100f),
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (battery.isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MintEmerald,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "${battery.levelPercent}%",
                style = TextStyle(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = tint
                )
            )
            Text(
                text = "Battery",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 11.sp,
                    color = subTint
                )
            )
        }
    }
}

@Composable
private fun WeatherGlassVisual(
    city: String,
    tint: Color,
    subTint: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = city,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = subTint
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = WarmGoldBadge,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "22°",
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                color = tint
            )
        )

        Column {
            Text(
                text = "Clear Glass Sky",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = tint
                )
            )
            Text(
                text = "H:26°  L:17°",
                style = TextStyle(
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 11.sp,
                    color = subTint
                )
            )
        }
    }
}

@Composable
private fun DailyQuoteVisual(
    quote: String,
    author: String,
    tint: Color,
    subTint: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "“",
            style = TextStyle(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 22.sp,
                color = tint.copy(alpha = 0.45f)
            )
        )
        Text(
            text = quote.ifBlank { "Simplicity is the ultimate sophistication." },
            style = TextStyle(
                fontFamily = PlayfairDisplayFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                lineHeight = 23.sp,
                color = tint
            ),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (author.isNotBlank()) "— $author" else "— Daily Note",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = subTint
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun MusicCoverVisual(
    tint: Color,
    subTint: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF4A256E).copy(alpha = 0.55f),
                        Color(0xFF195E83).copy(alpha = 0.45f),
                        Color(0xFF0E121D).copy(alpha = 0.72f)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Midnight Drive",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = tint
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Glassify",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = subTint
                    ),
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
