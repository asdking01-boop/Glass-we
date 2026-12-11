package com.example.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import com.example.MainActivity
import com.example.data.WidgetPreferencesRepository
import java.time.LocalDate
import java.time.LocalTime

class GlassQuoteWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WidgetPreferencesRepository(context)
        val settings = repository.getCurrentSettings()
        val nowTime = LocalTime.now()
        val nowDate = LocalDate.now()
        val battery = repository.readBatterySnapshot()
        val storage = repository.readStorageSnapshot()

        provideContent {
            val exactSize = LocalSize.current
            val cardBitmap = GlassBitmapRenderer.renderWidgetCard(
                context = context,
                kind = settings.activeQuoteKind,
                dpSize = exactSize,
                settings = settings,
                nowTime = nowTime,
                nowDate = nowDate,
                battery = battery,
                storage = storage
            )

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(cardBitmap),
                    contentDescription = settings.activeQuoteKind.title,
                    contentScale = ContentScale.Fit,
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
        }
    }
}

class GlassQuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GlassQuoteWidget()
}
