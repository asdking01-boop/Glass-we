package com.example.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import com.example.MainActivity
import com.example.R
import com.example.data.WidgetKind
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.min

class GlassClockWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WidgetPreferencesRepository(context)
        val settings = repository.getCurrentSettings()
        val nowTime = LocalTime.now()
        val nowDate = LocalDate.now()
        val battery = repository.readBatterySnapshot()
        val storage = repository.readStorageSnapshot()
        val kind = settings.activeClockKind

        provideContent {
            val exactSize = LocalSize.current
            when {
                isLiveAnalogKind(kind) -> {
                    val rv = buildLiveAnalogRemoteViews(context, kind, exactSize, settings)
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .clickable(actionStartActivity<MainActivity>()),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidRemoteViews(
                            remoteViews = rv,
                            modifier = GlanceModifier.fillMaxSize()
                        )
                    }
                }
                isLiveDigitalKind(kind) -> {
                    val rv = buildLiveDigitalRemoteViews(context, kind, exactSize, settings)
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .clickable(actionStartActivity<MainActivity>()),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidRemoteViews(
                            remoteViews = rv,
                            modifier = GlanceModifier.fillMaxSize()
                        )
                    }
                }
                else -> {
                    val cardBitmap = GlassBitmapRenderer.renderWidgetCard(
                        context = context,
                        kind = kind,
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
                            contentDescription = kind.title,
                            contentScale = ContentScale.Fit,
                            modifier = GlanceModifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    private fun isLiveAnalogKind(kind: WidgetKind): Boolean = when (kind) {
        WidgetKind.CLOCK_BOLD,
        WidgetKind.CLOCK_CLASSIC,
        WidgetKind.CLOCK_DOTS,
        WidgetKind.CLOCK_FLAT,
        WidgetKind.CLOCK_WIDE -> true
        else -> false
    }

    private fun isLiveDigitalKind(kind: WidgetKind): Boolean = when (kind) {
        WidgetKind.DIGITAL_TALL,
        WidgetKind.DIGITAL_STACKED,
        WidgetKind.DIGITAL_SERIF,
        WidgetKind.DIGITAL_INLINE,
        WidgetKind.DATE_BANNER -> true
        else -> false
    }

    private fun buildLiveAnalogRemoteViews(
        context: Context,
        kind: WidgetKind,
        exactSize: DpSize,
        settings: WidgetSettings
    ): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_analog_clock)
        val useDynamicApi31 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        val backdrop = GlassBitmapRenderer.renderAnalogBackdropWithOptionalDial(
            context = context,
            kind = kind,
            dpSize = exactSize,
            settings = settings,
            includeDialOnBackdrop = !useDynamicApi31
        )
        rv.setImageViewBitmap(R.id.analog_glass_backdrop, backdrop)

        if (useDynamicApi31) {
            val dialBitmap = GlassBitmapRenderer.renderAnalogDialOnlyBitmap(kind, settings)
            val hands = GlassBitmapRenderer.renderAnalogHandBitmaps(kind, settings)
            rv.setIcon(R.id.analog_clock, "setDial", Icon.createWithBitmap(dialBitmap))
            rv.setIcon(R.id.analog_clock, "setHourHand", Icon.createWithBitmap(hands.hour))
            rv.setIcon(R.id.analog_clock, "setMinuteHand", Icon.createWithBitmap(hands.minute))
            rv.setIcon(R.id.analog_clock, "setSecondHand", Icon.createWithBitmap(hands.second))
        }

        rv.setOnClickPendingIntent(R.id.widget_clock_root, createOpenAppPendingIntent(context))
        return rv
    }

    private fun buildLiveDigitalRemoteViews(
        context: Context,
        kind: WidgetKind,
        exactSize: DpSize,
        settings: WidgetSettings
    ): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_digital_clock)
        val fallbackW = if (kind.isWide) 310f else 176f
        val fallbackH = if (kind == WidgetKind.DATE_BANNER) 84f else 166f
        val widthDp = if (exactSize.width != Dp.Unspecified && exactSize.width.value > 20f) exactSize.width.value else fallbackW
        val heightDp = if (exactSize.height != Dp.Unspecified && exactSize.height.value > 20f) exactSize.height.value else fallbackH

        val backdrop = GlassBitmapRenderer.renderGlassBackdropOnly(
            context = context,
            dpSize = exactSize,
            settings = settings,
            fallbackWidthDp = fallbackW,
            fallbackHeightDp = fallbackH
        )
        rv.setImageViewBitmap(R.id.digital_glass_backdrop, backdrop)

        val tint = settings.tintColorArgb.toInt()
        val subTint = Color.argb(185, Color.red(tint), Color.green(tint), Color.blue(tint))

        val timePattern = when (kind) {
            WidgetKind.DIGITAL_STACKED -> if (settings.use24HourFormat) "HH\nmm" else "hh\nmm"
            WidgetKind.DIGITAL_INLINE -> if (settings.use24HourFormat) "HHmm" else "hhmm"
            WidgetKind.DATE_BANNER -> "EEE, MMMM d, yyyy"
            else -> if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        }

        // Apply the same explicit format to both 12h and 24h channels so settings.use24HourFormat always wins
        rv.setCharSequence(R.id.digital_time_clock, "setFormat12Hour", timePattern)
        rv.setCharSequence(R.id.digital_time_clock, "setFormat24Hour", timePattern)
        rv.setTextColor(R.id.digital_time_clock, tint)
        rv.setTextColor(R.id.digital_day_clock, subTint)
        rv.setTextColor(R.id.digital_date_clock, subTint)

        val mainTextSp = when (kind) {
            WidgetKind.DIGITAL_STACKED -> min(heightDp * 0.34f, widthDp * 0.34f).coerceIn(28f, 62f)
            WidgetKind.DIGITAL_SERIF -> min(heightDp * 0.34f, widthDp * 0.19f).coerceIn(26f, 54f)
            WidgetKind.DIGITAL_INLINE -> min(heightDp * 0.38f, widthDp * 0.21f).coerceIn(28f, 58f)
            WidgetKind.DATE_BANNER -> min(heightDp * 0.28f, widthDp * 0.058f).coerceIn(13f, 22f)
            else -> min(heightDp * 0.40f, widthDp * 0.24f).coerceIn(30f, 64f)
        }
        rv.setTextViewTextSize(R.id.digital_time_clock, TypedValue.COMPLEX_UNIT_SP, mainTextSp)

        val showDay = kind == WidgetKind.DIGITAL_SERIF && heightDp >= 120f
        val showDate = (kind == WidgetKind.DIGITAL_TALL || kind == WidgetKind.DIGITAL_SERIF || kind == WidgetKind.DIGITAL_INLINE) && heightDp >= 110f

        rv.setViewVisibility(R.id.digital_day_clock, if (showDay) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.digital_date_clock, if (showDate) View.VISIBLE else View.GONE)

        if (showDate) {
            val datePattern = if (kind == WidgetKind.DIGITAL_SERIF) "MMMM d" else "EEE, MMM d"
            rv.setCharSequence(R.id.digital_date_clock, "setFormat12Hour", datePattern)
            rv.setCharSequence(R.id.digital_date_clock, "setFormat24Hour", datePattern)
            rv.setTextViewTextSize(
                R.id.digital_date_clock,
                TypedValue.COMPLEX_UNIT_SP,
                (heightDp * 0.085f).coerceIn(10f, 14f)
            )
        }

        rv.setOnClickPendingIntent(R.id.widget_clock_root, createOpenAppPendingIntent(context))
        return rv
    }

    private fun createOpenAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class GlassClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GlassClockWidget()
}
