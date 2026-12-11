package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WidgetCatalog
import com.example.data.WidgetSettings
import com.example.ui.theme.ArefRuqaaFamily
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

@Composable
internal fun DateDaysVisual(
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color
) {
    val arabicDay = WidgetCatalog.arabicDaysOfWeek[nowDate.dayOfWeek] ?: "الجُمُعَة"
    val shortDate = WidgetCatalog.formatDigits(
        nowDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.US)).uppercase(Locale.US),
        settings.arabicDigits
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = arabicDay,
            style = TextStyle(
                fontFamily = ArefRuqaaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 46.sp,
                color = tint,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.28f),
                    offset = Offset(0f, 3f),
                    blurRadius = 8f
                )
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = shortDate,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 2.4.sp,
                color = tint.copy(alpha = 0.80f)
            ),
            maxLines = 1
        )
    }
}

@Composable
internal fun DateMonthsVisual(
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color
) {
    val dayNum = WidgetCatalog.formatDigits(nowDate.dayOfMonth.toString(), settings.arabicDigits)
    val monthAr = WidgetCatalog.gregorianMonthsAr[(nowDate.monthValue - 1).coerceIn(0, 11)]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Oversized translucent day-of-month watermark behind the calligraphy
        Text(
            text = dayNum,
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 108.sp,
                letterSpacing = (-4).sp,
                color = tint.copy(alpha = 0.14f)
            ),
            maxLines = 1,
            softWrap = false
        )

        // Centered ornate Arabic month calligraphy
        Text(
            text = monthAr,
            style = TextStyle(
                fontFamily = ArefRuqaaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 46.sp,
                color = tint,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.34f),
                    offset = Offset(0f, 3f),
                    blurRadius = 10f
                )
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
internal fun DateBannerDualVisual(
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color
) {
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

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left half: Hijri Day + Arabic Hijri Month
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = hDay,
                style = TextStyle(
                    fontFamily = BebasNeueFamily,
                    fontSize = 36.sp,
                    color = tint.copy(alpha = 0.56f)
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = hMonthAr,
                style = TextStyle(
                    fontFamily = ArefRuqaaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = tint
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Subtle center vertical hairline divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight(0.48f)
                .background(tint.copy(alpha = 0.16f))
        )

        // Right half: Arabic Gregorian Month + Gregorian Day
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = gMonthAr,
                style = TextStyle(
                    fontFamily = ArefRuqaaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    color = tint
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = gDay,
                style = TextStyle(
                    fontFamily = BebasNeueFamily,
                    fontSize = 36.sp,
                    color = tint.copy(alpha = 0.56f)
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun PrayerPairVisual(
    nowTime: LocalTime,
    settings: WidgetSettings,
    tint: Color
) {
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

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = countdownStr,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = tint
                ),
                maxLines = 1
            )
            Text(
                text = prayerTimeStr,
                style = TextStyle(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    color = tint.copy(alpha = 0.68f)
                ),
                maxLines = 1
            )
        }

        Text(
            text = nextPrayer.nameAr,
            style = TextStyle(
                fontFamily = ArefRuqaaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 42.sp,
                color = tint
            ),
            maxLines = 1
        )
    }
}

@Composable
internal fun PrayerPillVisual(
    nowTime: LocalTime,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val prayers = WidgetCatalog.obligatoryPrayers
    val nextIndex = prayers.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
    val timeFmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "h:mm", Locale.US)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        prayers.forEachIndexed { idx, slot ->
            val active = idx == nextIndex
            val pillShape = RoundedCornerShape(50)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = slot.nameEn,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 11.sp,
                        color = if (active) tint.copy(alpha = 0.90f) else subTint
                    ),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .then(
                            if (active) {
                                Modifier
                                    .clip(pillShape)
                                    .background(tint.copy(alpha = 0.14f))
                                    .border(1.dp, tint.copy(alpha = 0.30f), pillShape)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            } else {
                                Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = WidgetCatalog.formatDigits(slot.time.format(timeFmt), settings.arabicDigits),
                        style = TextStyle(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = tint
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
