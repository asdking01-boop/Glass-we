package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.WidgetKind
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class GlassClockWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WidgetPreferencesRepository(context)
        val settings = repository.getCurrentSettings()
        val nowTime = LocalTime.now()
        val nowDate = LocalDate.now()

        val backdropBitmap = GlassBitmapRenderer.renderGlassBackdrop(
            context = context,
            widthPx = 420,
            heightPx = 420,
            settings = settings
        )

        val isAnalog = settings.activeClockKind in setOf(
            WidgetKind.CLOCK_BOLD,
            WidgetKind.CLOCK_CLASSIC,
            WidgetKind.CLOCK_DOTS,
            WidgetKind.CLOCK_FLAT,
            WidgetKind.CLOCK_WIDE
        )

        val analogBitmap = if (isAnalog) {
            GlassBitmapRenderer.renderAnalogClockDial(
                sizePx = 380,
                settings = settings,
                time = nowTime
            )
        } else {
            null
        }

        provideContent {
            ClockWidgetContent(
                settings = settings,
                nowTime = nowTime,
                nowDate = nowDate,
                backdrop = ImageProvider(backdropBitmap),
                analogDial = analogBitmap?.let { ImageProvider(it) }
            )
        }
    }

    @Composable
    private fun ClockWidgetContent(
        settings: WidgetSettings,
        nowTime: LocalTime,
        nowDate: LocalDate,
        backdrop: ImageProvider,
        analogDial: ImageProvider?
    ) {
        val tintColor = Color(settings.tintColorArgb.toInt())
        val secondaryTint = tintColor.copy(alpha = 0.72f)
        val timePattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        val formattedTime = nowTime.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
        val dayText = nowDate.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()))
        val dateText = nowDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()))

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = backdrop,
                contentDescription = "Frosted glass clock background",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )

            if (analogDial != null) {
                Image(
                    provider = analogDial,
                    contentDescription = "Analog glass clock",
                    contentScale = ContentScale.Fit,
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(10.dp)
                )
            } else {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayText.uppercase(Locale.getDefault()),
                        style = TextStyle(
                            color = ColorProvider(secondaryTint),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = formattedTime,
                        style = TextStyle(
                            color = ColorProvider(tintColor),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = dateText,
                        style = TextStyle(
                            color = ColorProvider(secondaryTint),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                }
            }
        }
    }
}

class GlassClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GlassClockWidget()
}
