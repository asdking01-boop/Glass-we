package com.example.widget

import android.content.Context
import android.content.Intent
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
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.BatterySnapshot
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GlassBatteryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WidgetPreferencesRepository(context)
        val settings = repository.getCurrentSettings()
        val battery = repository.readBatterySnapshot()

        val backdropBitmap = GlassBitmapRenderer.renderGlassBackdrop(
            context = context,
            widthPx = 640,
            heightPx = 300,
            settings = settings
        )
        val progressBarBitmap = GlassBitmapRenderer.renderBatteryBar(
            context = context,
            widthPx = 520,
            heightPx = 28,
            percent = battery.levelPercent,
            isCharging = battery.isCharging,
            tintColorArgb = settings.tintColorArgb
        )

        provideContent {
            BatteryWidgetContent(
                settings = settings,
                battery = battery,
                backdrop = ImageProvider(backdropBitmap),
                progressBar = ImageProvider(progressBarBitmap)
            )
        }
    }

    @Composable
    private fun BatteryWidgetContent(
        settings: WidgetSettings,
        battery: BatterySnapshot,
        backdrop: ImageProvider,
        progressBar: ImageProvider
    ) {
        val tintColor = Color(settings.tintColorArgb.toInt())
        val secondaryTint = tintColor.copy(alpha = 0.72f)
        val statusColor = if (battery.isCharging) Color(0xFF30D158) else secondaryTint
        val statusLabel = if (battery.isCharging) "⚡ Charging" else "On Battery"

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = backdrop,
                contentDescription = "Frosted glass battery widget background",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BATTERY",
                        style = TextStyle(
                            color = ColorProvider(secondaryTint),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = statusLabel,
                        style = TextStyle(
                            color = ColorProvider(statusColor),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(6.dp))

                Text(
                    text = "${battery.levelPercent}%",
                    style = TextStyle(
                        color = ColorProvider(tintColor),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = GlanceModifier.height(10.dp))

                Image(
                    provider = progressBar,
                    contentDescription = "Battery level progress bar",
                    contentScale = ContentScale.FillBounds,
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
            }
        }
    }
}

class GlassBatteryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GlassBatteryWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (
            intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                GlassBatteryWidget().updateAll(context)
            }
        }
    }
}
