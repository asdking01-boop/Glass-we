package com.example.data

import androidx.annotation.DrawableRes

enum class GlassStyle(val label: String) {
    LIGHT("Light Frosted"),
    DARK("Dark Frosted")
}

enum class AppTab(val label: String) {
    WIDGETS("Widgets"),
    ICONS("Icons"),
    THEMES("Themes"),
    WALLS("Walls")
}

enum class WidgetCategory(val label: String) {
    POPULAR("Popular"),
    ALL("All"),
    NEW("New"),
    CLOCK("Clock"),
    DIGITAL("Digital"),
    DATE("Date"),
    BATTERY("Battery"),
    WEATHER("Weather"),
    QUOTES("Quotes")
}

enum class GlanceTarget {
    CLOCK,
    BATTERY,
    QUOTE
}

enum class WidgetKind(
    val title: String,
    val isWide: Boolean,
    val isNew: Boolean,
    val categories: Set<WidgetCategory>,
    val glanceTarget: GlanceTarget
) {
    CLOCK_BOLD(
        title = "Clock Bold",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    CLOCK_CLASSIC(
        title = "Clock Classic",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DIGITAL_TALL(
        title = "Digital Clock",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.DIGITAL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DIGITAL_STACKED(
        title = "Digital Stacked",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.DIGITAL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DATE_CLASSIC(
        title = "Date Classic",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.DATE),
        glanceTarget = GlanceTarget.CLOCK
    ),
    CALENDAR_MONTH(
        title = "Calendar",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.DATE),
        glanceTarget = GlanceTarget.CLOCK
    ),
    BATTERY_STATUS(
        title = "Battery Glass",
        isWide = true,
        isNew = true,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.NEW, WidgetCategory.BATTERY),
        glanceTarget = GlanceTarget.BATTERY
    ),
    DAILY_QUOTE(
        title = "Daily Quote",
        isWide = true,
        isNew = true,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.NEW, WidgetCategory.QUOTES),
        glanceTarget = GlanceTarget.QUOTE
    ),
    CLOCK_WIDE(
        title = "Clock Wide",
        isWide = true,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DIGITAL_WORLD(
        title = "Digital World",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.DIGITAL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    WEATHER_GLASS(
        title = "Weather Glass",
        isWide = false,
        isNew = true,
        categories = setOf(WidgetCategory.POPULAR, WidgetCategory.ALL, WidgetCategory.NEW, WidgetCategory.WEATHER),
        glanceTarget = GlanceTarget.QUOTE
    ),
    CLOCK_DOTS(
        title = "Clock Dots",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    CLOCK_FLAT(
        title = "Clock Flat",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.CLOCK),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DIGITAL_SERIF(
        title = "Digital Serif",
        isWide = true,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.DIGITAL),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DIGITAL_INLINE(
        title = "Digital Inline",
        isWide = true,
        isNew = true,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.NEW, WidgetCategory.DIGITAL),
        glanceTarget = GlanceTarget.CLOCK
    ),
    DATE_BANNER(
        title = "Date Banner",
        isWide = true,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.DATE),
        glanceTarget = GlanceTarget.CLOCK
    ),
    BATTERY_COMPACT(
        title = "Battery Ring",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.BATTERY),
        glanceTarget = GlanceTarget.BATTERY
    ),
    MUSIC_COVER(
        title = "Music Cover",
        isWide = false,
        isNew = false,
        categories = setOf(WidgetCategory.ALL, WidgetCategory.POPULAR),
        glanceTarget = GlanceTarget.QUOTE
    )
}

data class WidgetSettings(
    val glassStyle: GlassStyle = GlassStyle.DARK,
    val opacity: Float = 0.25f, // 0.10f .. 0.60f
    val cornerRadiusDp: Int = 24, // 8 .. 36
    val tintColorArgb: Long = 0xFFFFFFFF,
    val activeClockKind: WidgetKind = WidgetKind.CLOCK_BOLD,
    val use24HourFormat: Boolean = false,
    val quoteText: String = "Simplicity is the ultimate sophistication.",
    val quoteAuthor: String = "Leonardo da Vinci",
    val weatherCity: String = "San Francisco",
    val selectedWallpaperId: String = "wall_aurora",
    val customWallpaperUri: String? = null,
    val isDarkAppTheme: Boolean = true
)

data class BatterySnapshot(
    val levelPercent: Int = 84,
    val isCharging: Boolean = false
)

enum class IconPackCategory(val label: String) {
    ALL("All"),
    FREE("Free"),
    GLASS("Glass"),
    DARK("Dark"),
    COLOR("Color")
}

data class GlassIconPack(
    val id: String,
    val name: String,
    val categories: Set<IconPackCategory>,
    val glassStyle: GlassStyle,
    val iconTintArgb: Long,
    val colorfulIcons: Boolean,
    val backdropGradient: List<Long>
)

data class GlassThemePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val wallpaperId: String,
    val glassStyle: GlassStyle,
    val opacity: Float,
    val cornerRadiusDp: Int,
    val tintColorArgb: Long,
    val accentHex: Long
)

enum class WallCategory(val label: String) {
    ALL("All"),
    DARK("Dark"),
    LIGHT("Light"),
    COLOR("Color"),
    NATURE("Nature")
}

sealed interface WallpaperSource {
    data class Drawable(@DrawableRes val resId: Int) : WallpaperSource
    data class ProceduralArch(val baseHex: Long, val glowHex: Long, val secondaryHex: Long) : WallpaperSource
    data class ProceduralPleats(val colors: List<Long>) : WallpaperSource
}

data class GlassWallpaper(
    val id: String,
    val name: String,
    val categories: Set<WallCategory>,
    val source: WallpaperSource
)
