package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.data.GlanceTarget

object GlanceWidgetUpdater {

    suspend fun updateAllWidgets(context: Context) {
        runCatching { GlassClockWidget().updateAll(context) }
        runCatching { GlassBatteryWidget().updateAll(context) }
        runCatching { GlassQuoteWidget().updateAll(context) }
    }

    fun requestPinWidget(context: Context, target: GlanceTarget): Boolean {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) {
            return false
        }
        val providerClass = when (target) {
            GlanceTarget.CLOCK -> GlassClockWidgetReceiver::class.java
            GlanceTarget.BATTERY, GlanceTarget.SYSTEM -> GlassBatteryWidgetReceiver::class.java
            GlanceTarget.QUOTE, GlanceTarget.ISLAMIC, GlanceTarget.PROGRESS -> GlassQuoteWidgetReceiver::class.java
        }
        val provider = ComponentName(context, providerClass)
        return appWidgetManager.requestPinAppWidget(provider, null, null)
    }
}
