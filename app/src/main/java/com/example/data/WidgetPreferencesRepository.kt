package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.glassifyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glassify_widget_preferences"
)

class WidgetPreferencesRepository(private val context: Context) {

    private object Keys {
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val OPACITY = floatPreferencesKey("opacity")
        val CORNER_RADIUS = intPreferencesKey("corner_radius_dp")
        val TINT_COLOR = longPreferencesKey("tint_color_argb")
        val ACTIVE_CLOCK_KIND = stringPreferencesKey("active_clock_kind")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val QUOTE_TEXT = stringPreferencesKey("quote_text")
        val QUOTE_AUTHOR = stringPreferencesKey("quote_author")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WALLPAPER_ID = stringPreferencesKey("selected_wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val DARK_APP_THEME = booleanPreferencesKey("dark_app_theme")
    }

    val settingsFlow: Flow<WidgetSettings> = context.glassifyDataStore.data.map { prefs ->
        prefs.toWidgetSettings()
    }

    suspend fun getCurrentSettings(): WidgetSettings {
        return context.glassifyDataStore.data.first().toWidgetSettings()
    }

    suspend fun saveSettings(settings: WidgetSettings) {
        context.glassifyDataStore.edit { prefs ->
            prefs[Keys.GLASS_STYLE] = settings.glassStyle.name
            prefs[Keys.OPACITY] = settings.opacity.coerceIn(0.10f, 0.60f)
            prefs[Keys.CORNER_RADIUS] = settings.cornerRadiusDp.coerceIn(8, 36)
            prefs[Keys.TINT_COLOR] = settings.tintColorArgb
            prefs[Keys.ACTIVE_CLOCK_KIND] = settings.activeClockKind.name
            prefs[Keys.USE_24_HOUR] = settings.use24HourFormat
            prefs[Keys.QUOTE_TEXT] = settings.quoteText
            prefs[Keys.QUOTE_AUTHOR] = settings.quoteAuthor
            prefs[Keys.WEATHER_CITY] = settings.weatherCity
            prefs[Keys.WALLPAPER_ID] = settings.selectedWallpaperId
            if (settings.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = settings.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.DARK_APP_THEME] = settings.isDarkAppTheme
        }
    }

    suspend fun updateDarkAppTheme(isDark: Boolean) {
        context.glassifyDataStore.edit { prefs ->
            prefs[Keys.DARK_APP_THEME] = isDark
        }
    }

    suspend fun updateWallpaper(wallpaperId: String, customUri: String? = null) {
        context.glassifyDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_ID] = wallpaperId
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
        }
    }

    fun readBatterySnapshot(): BatterySnapshot {
        val intent: Intent? = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            84
        }
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatterySnapshot(levelPercent = percent, isCharging = charging)
    }

    private fun Preferences.toWidgetSettings(): WidgetSettings {
        val style = runCatching {
            GlassStyle.valueOf(this[Keys.GLASS_STYLE] ?: GlassStyle.DARK.name)
        }.getOrDefault(GlassStyle.DARK)

        val clockKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_CLOCK_KIND] ?: WidgetKind.CLOCK_BOLD.name)
        }.getOrDefault(WidgetKind.CLOCK_BOLD)

        return WidgetSettings(
            glassStyle = style,
            opacity = (this[Keys.OPACITY] ?: 0.25f).coerceIn(0.10f, 0.60f),
            cornerRadiusDp = (this[Keys.CORNER_RADIUS] ?: 24).coerceIn(8, 36),
            tintColorArgb = this[Keys.TINT_COLOR] ?: 0xFFFFFFFF,
            activeClockKind = clockKind,
            use24HourFormat = this[Keys.USE_24_HOUR] ?: false,
            quoteText = this[Keys.QUOTE_TEXT] ?: "Simplicity is the ultimate sophistication.",
            quoteAuthor = this[Keys.QUOTE_AUTHOR] ?: "Leonardo da Vinci",
            weatherCity = this[Keys.WEATHER_CITY] ?: "San Francisco",
            selectedWallpaperId = this[Keys.WALLPAPER_ID] ?: "wall_aurora",
            customWallpaperUri = this[Keys.CUSTOM_WALLPAPER_URI],
            isDarkAppTheme = this[Keys.DARK_APP_THEME] ?: true
        )
    }
}
