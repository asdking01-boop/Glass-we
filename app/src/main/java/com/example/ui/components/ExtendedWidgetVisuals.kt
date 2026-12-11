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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatterySnapshot
import com.example.data.StorageSnapshot
import com.example.data.WidgetCatalog
import com.example.data.WidgetSettings
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.WarmGoldBadge
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun PrayerTimesVisual(
    nowTime: LocalTime,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val prayers = WidgetCatalog.defaultPrayerSchedule
    val nextIndex = prayers.indexOfFirst { it.time.isAfter(nowTime) }.let { if (it == -1) 0 else it }
    val nextPrayer = prayers[nextIndex]
    val remaining = if (nextPrayer.time.isAfter(nowTime)) {
        Duration.between(nowTime, nextPrayer.time)
    } else {
        Duration.between(nowTime, LocalTime.MAX).plus(Duration.between(LocalTime.MIN, nextPrayer.time))
    }
    val remText = WidgetCatalog.formatDigits(
        String.format(Locale.US, "in %dh %02dm", remaining.toHours(), remaining.toMinutes() % 60),
        settings.arabicDigits
    )
    val timeFmt = DateTimeFormatter.ofPattern(if (settings.use24HourFormat) "HH:mm" else "h:mm", Locale.US)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NEXT: ${nextPrayer.nameEn.uppercase(Locale.US)}  $remText",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = tint
                ),
                maxLines = 1
            )
            Text(
                text = nextPrayer.nameAr,
                style = TextStyle(
                    fontFamily = AmiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = WarmGoldBadge
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            prayers.forEachIndexed { idx, slot ->
                val active = idx == nextIndex
                val pillShape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(pillShape)
                        .background(if (active) ElectricBlue.copy(alpha = 0.28f) else tint.copy(alpha = 0.08f))
                        .then(
                            if (active) Modifier.border(1.dp, ElectricBlue, pillShape)
                            else Modifier
                        )
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = slot.nameAr,
                        style = TextStyle(
                            fontFamily = AmiriFamily,
                            fontSize = 12.sp,
                            color = if (active) Color.White else subTint
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = slot.nameEn,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 9.sp,
                            color = if (active) Color.White.copy(alpha = 0.85f) else subTint
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = WidgetCatalog.formatDigits(slot.time.format(timeFmt), settings.arabicDigits),
                        style = TextStyle(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (active) Color.White else tint
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun HijriDateVisual(
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = monthAr,
            style = TextStyle(
                fontFamily = AmiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = WarmGoldBadge
            ),
            maxLines = 1
        )
        Text(
            text = dayStr,
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                color = tint
            )
        )
        Text(
            text = yearStr,
            style = TextStyle(
                fontFamily = AmiriFamily,
                fontSize = 14.sp,
                color = tint
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = gregStr,
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontSize = 11.sp,
                color = subTint
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun DailyAdhkarVisual(
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val entry = WidgetCatalog.dailyAdhkar[settings.activeAdhkarIndex % WidgetCatalog.dailyAdhkar.size]

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.category,
                    style = TextStyle(
                        fontFamily = AmiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WarmGoldBadge
                    )
                )
                Text(
                    text = entry.source,
                    style = TextStyle(
                        fontFamily = AmiriFamily,
                        fontSize = 12.sp,
                        color = subTint
                    )
                )
            }

            Text(
                text = entry.arabicText,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    fontFamily = AmiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    color = tint
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = entry.translation,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 11.sp,
                    color = subTint
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun YearProgressVisual(
    nowTime: LocalTime,
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val dayFrac = (nowTime.toSecondOfDay() / 86400f).coerceIn(0f, 1f)
    val monthFrac = (nowDate.dayOfMonth.toFloat() / nowDate.lengthOfMonth().toFloat()).coerceIn(0f, 1f)
    val yearFrac = (nowDate.dayOfYear.toFloat() / nowDate.lengthOfYear().toFloat()).coerceIn(0f, 1f)

    val rows = listOf(
        Triple("Day", dayFrac, ElectricBlue),
        Triple("Month", monthFrac, WarmGoldBadge),
        Triple("Year ${nowDate.year}", yearFrac, MintEmerald)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        rows.forEach { (label, frac, accent) ->
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = tint
                        )
                    )
                    Text(
                        text = WidgetCatalog.formatDigits("${(frac * 100f).roundToInt()}%", settings.arabicDigits),
                        style = TextStyle(
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = subTint
                        )
                    )
                }
                GlassProgressBarTrack(
                    fraction = frac,
                    trackColor = tint.copy(alpha = 0.14f),
                    fillColor = accent
                )
            }
        }
    }
}

@Composable
internal fun CustomCountdownVisual(
    nowDate: LocalDate,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val targetDate = LocalDate.ofEpochDay(settings.countdownTargetEpochDay)
    val daysLeft = ChronoUnit.DAYS.between(nowDate, targetDate).coerceAtLeast(0L)
    val title = settings.countdownTitle.ifBlank { "Event" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title.uppercase(Locale.getDefault()),
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = subTint
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = WidgetCatalog.formatDigits(daysLeft.toString(), settings.arabicDigits),
            style = TextStyle(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                color = tint
            )
        )
        Text(
            text = if (daysLeft == 1L) "DAY LEFT" else "DAYS LEFT",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
                color = ElectricBlue
            )
        )
    }
}

@Composable
internal fun StorageSystemVisual(
    battery: BatterySnapshot,
    storage: StorageSnapshot,
    settings: WidgetSettings,
    tint: Color,
    subTint: Color
) {
    val storageStr = WidgetCatalog.formatDigits(
        String.format(Locale.US, "%.1f / %.0f GB", storage.usedGb, storage.totalGb),
        settings.arabicDigits
    )
    val freeStr = WidgetCatalog.formatDigits(
        String.format(Locale.US, "%.1f GB Free", storage.freeGb),
        settings.arabicDigits
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "DEVICE SYSTEM",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                color = subTint
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Storage  $storageStr",
                    style = TextStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = tint
                    )
                )
                Text(
                    text = freeStr,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = subTint
                    )
                )
            }
            GlassProgressBarTrack(
                fraction = storage.usedPercent / 100f,
                trackColor = tint.copy(alpha = 0.14f),
                fillColor = ElectricBlue
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = WidgetCatalog.formatDigits("Battery  ${battery.levelPercent}%", settings.arabicDigits),
                    style = TextStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = tint
                    )
                )
                Text(
                    text = if (battery.isCharging) "⚡ Charging" else "On Battery",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = if (battery.isCharging) MintEmerald else subTint
                    )
                )
            }
            GlassProgressBarTrack(
                fraction = battery.levelPercent / 100f,
                trackColor = tint.copy(alpha = 0.14f),
                fillColor = if (battery.isCharging) MintEmerald else tint
            )
        }
    }
}

@Composable
private fun GlassProgressBarTrack(
    fraction: Float,
    trackColor: Color,
    fillColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(fillColor.copy(alpha = 0.78f), fillColor)
                    )
                )
        )
    }
}
