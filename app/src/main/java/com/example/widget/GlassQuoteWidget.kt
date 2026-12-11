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
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings

class GlassQuoteWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WidgetPreferencesRepository(context)
        val settings = repository.getCurrentSettings()

        val backdropBitmap = GlassBitmapRenderer.renderGlassBackdrop(
            context = context,
            widthPx = 680,
            heightPx = 300,
            settings = settings
        )

        provideContent {
            QuoteWidgetContent(
                settings = settings,
                backdrop = ImageProvider(backdropBitmap)
            )
        }
    }

    @Composable
    private fun QuoteWidgetContent(
        settings: WidgetSettings,
        backdrop: ImageProvider
    ) {
        val tintColor = Color(settings.tintColorArgb.toInt())
        val secondaryTint = tintColor.copy(alpha = 0.70f)

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Image(
                provider = backdrop,
                contentDescription = "Frosted glass daily quote background",
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "“${settings.quoteText.ifBlank { "Create with clarity and calm." }}”",
                    style = TextStyle(
                        color = ColorProvider(tintColor),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontStyle = FontStyle.Italic
                    ),
                    maxLines = 3
                )
                if (settings.quoteAuthor.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = "— ${settings.quoteAuthor}",
                        style = TextStyle(
                            color = ColorProvider(secondaryTint),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class GlassQuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GlassQuoteWidget()
}
