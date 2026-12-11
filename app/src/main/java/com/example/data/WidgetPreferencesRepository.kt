package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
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
import java.time.LocalDate

private val Context.glassifyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glassify_widget_preferences"
)

class WidgetPreferencesRepository(private val context: Context) {

    private object Keys {
        val GLASS_STYLE = stringPreferencesKey("glass_style")
        val OPACITY = floatPreferencesKey("opacity")
        val CORNER_RADIUS = intPreferencesKey("corner_radius_dp")
        val TINT_COLOR = longPreferencesKey("tint_color_argb")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val BORDER_GLOW = floatPreferencesKey("border_glow_intensity")
        val ARABIC_DIGITS = booleanPreferencesKey("arabic_digits")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset_days")
        val COUNTDOWN_TITLE = stringPreferencesKey("countdown_title")
        val COUNTDOWN_EPOCH_DAY = longPreferencesKey("countdown_target_epoch_day")
        val ACTIVE_ADHKAR_INDEX = intPreferencesKey("active_adhkar_index")
        val ACTIVE_WIDGET_KIND = stringPreferencesKey("active_widget_kind")
        val ACTIVE_CLOCK_KIND = stringPreferencesKey("active_clock_kind")
        val ACTIVE_BATTERY_KIND = stringPreferencesKey("active_battery_kind")
        val ACTIVE_QUOTE_KIND = stringPreferencesKey("active_quote_kind")
        val ACTIVE_ISLAMIC_KIND = stringPreferencesKey("active_islamic_kind")
        val ACTIVE_PROGRESS_KIND = stringPreferencesKey("active_progress_kind")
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
            prefs[Keys.FONT_STYLE] = settings.fontStyle.name
            prefs[Keys.BORDER_GLOW] = settings.borderGlowIntensity.coerceIn(0.0f, 1.0f)
            prefs[Keys.ARABIC_DIGITS] = settings.arabicDigits
            prefs[Keys.HIJRI_OFFSET] = settings.hijriOffsetDays.coerceIn(-2, 2)
            prefs[Keys.COUNTDOWN_TITLE] = settings.countdownTitle
            prefs[Keys.COUNTDOWN_EPOCH_DAY] = settings.countdownTargetEpochDay
            prefs[Keys.ACTIVE_ADHKAR_INDEX] = settings.activeAdhkarIndex.coerceAtLeast(0)
            prefs[Keys.ACTIVE_WIDGET_KIND] = settings.activeWidgetKind.name
            prefs[Keys.ACTIVE_CLOCK_KIND] = settings.activeClockKind.name
            prefs[Keys.ACTIVE_BATTERY_KIND] = settings.activeBatteryKind.name
            prefs[Keys.ACTIVE_QUOTE_KIND] = settings.activeQuoteKind.name
            prefs[Keys.ACTIVE_ISLAMIC_KIND] = settings.activeIslamicKind.name
            prefs[Keys.ACTIVE_PROGRESS_KIND] = settings.activeProgressKind.name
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

    fun readStorageSnapshot(): StorageSnapshot {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.coerceAtLeast(1L)
            val freeBytes = stat.availableBytes.coerceIn(0L, totalBytes)
            val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0L)
            val gbDivisor = 1024.0 * 1024.0 * 1024.0
            val totalGb = (totalBytes / gbDivisor).toFloat()
            val freeGb = (freeBytes / gbDivisor).toFloat()
            val usedGb = (usedBytes / gbDivisor).toFloat()
            val usedPct = ((usedBytes * 100.0) / totalBytes).toInt().coerceIn(0, 100)
            StorageSnapshot(
                usedGb = usedGb,
                totalGb = totalGb,
                freeGb = freeGb,
                usedPercent = usedPct
            )
        }.getOrDefault(StorageSnapshot())
    }

    private fun Preferences.toWidgetSettings(): WidgetSettings {
        val style = runCatching {
            GlassStyle.valueOf(this[Keys.GLASS_STYLE] ?: GlassStyle.DARK.name)
        }.getOrDefault(GlassStyle.DARK)

        val fontStyle = runCatching {
            WidgetFontStyle.valueOf(this[Keys.FONT_STYLE] ?: WidgetFontStyle.GEOMETRIC.name)
        }.getOrDefault(WidgetFontStyle.GEOMETRIC)

        val activeWidgetKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_WIDGET_KIND] ?: WidgetKind.CLOCK_BOLD.name)
        }.getOrDefault(WidgetKind.CLOCK_BOLD)

        val clockKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_CLOCK_KIND] ?: WidgetKind.CLOCK_BOLD.name)
        }.getOrDefault(WidgetKind.CLOCK_BOLD)

        val batteryKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_BATTERY_KIND] ?: WidgetKind.BATTERY_STATUS.name)
        }.getOrDefault(WidgetKind.BATTERY_STATUS)

        val quoteKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_QUOTE_KIND] ?: WidgetKind.DAILY_QUOTE.name)
        }.getOrDefault(WidgetKind.DAILY_QUOTE)

        val islamicKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_ISLAMIC_KIND] ?: WidgetKind.PRAYER_TIMES.name)
        }.getOrDefault(WidgetKind.PRAYER_TIMES)

        val progressKind = runCatching {
            WidgetKind.valueOf(this[Keys.ACTIVE_PROGRESS_KIND] ?: WidgetKind.YEAR_PROGRESS.name)
        }.getOrDefault(WidgetKind.YEAR_PROGRESS)

        return WidgetSettings(
            glassStyle = style,
            opacity = (this[Keys.OPACITY] ?: 0.25f).coerceIn(0.10f, 0.60f),
            cornerRadiusDp = (this[Keys.CORNER_RADIUS] ?: 24).coerceIn(8, 36),
            tintColorArgb = this[Keys.TINT_COLOR] ?: 0xFFFFFFFF,
            fontStyle = fontStyle,
            borderGlowIntensity = (this[Keys.BORDER_GLOW] ?: 0.65f).coerceIn(0.0f, 1.0f),
            arabicDigits = this[Keys.ARABIC_DIGITS] ?: false,
            hijriOffsetDays = (this[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            countdownTitle = this[Keys.COUNTDOWN_TITLE] ?: "Ramadan",
            countdownTargetEpochDay = this[Keys.COUNTDOWN_EPOCH_DAY]
                ?: LocalDate.now().plusDays(45).toEpochDay(),
            activeAdhkarIndex = (this[Keys.ACTIVE_ADHKAR_INDEX] ?: 0).coerceAtLeast(0),
            activeWidgetKind = activeWidgetKind,
            activeClockKind = clockKind,
            activeBatteryKind = batteryKind,
            activeQuoteKind = quoteKind,
            activeIslamicKind = islamicKind,
            activeProgressKind = progressKind,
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
