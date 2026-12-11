package com.example.data

import com.example.R
import java.time.DayOfWeek
import java.time.LocalTime

object WidgetCatalog {

    val curatedQuotes: List<Pair<String, String>> = listOf(
        "Simplicity is the ultimate sophistication." to "Leonardo da Vinci",
        "Design is not just what it looks like. Design is how it works." to "Steve Jobs",
        "Clarity precedes mastery." to "Robin Sharma",
        "Stay hungry, stay focused, build daily." to "Daily Mantra",
        "Less noise. More intention." to "Minimalist Note"
    )

    val dailyAdhkar: List<AdhkarEntry> = listOf(
        AdhkarEntry(
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translation = "Verily, in the remembrance of Allah do hearts find rest.",
            source = "سورة الرعد • ٢٨",
            category = "قرآن كريم"
        ),
        AdhkarEntry(
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            translation = "For indeed, with hardship comes ease.",
            source = "سورة الشرح • ٥-٦",
            category = "قرآن كريم"
        ),
        AdhkarEntry(
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            translation = "Our Lord, grant us good in this world and good in the Hereafter.",
            source = "سورة البقرة • ٢٠١",
            category = "دعاء قرآني"
        ),
        AdhkarEntry(
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            translation = "Two phrases light on the tongue, heavy on the scale: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.",
            source = "متفق عليه",
            category = "حديث شريف"
        ),
        AdhkarEntry(
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ",
            translation = "O Allah, by You we enter the morning and evening, by You we live and die.",
            source = "أذكار الصباح",
            category = "أذكار الصباح"
        ),
        AdhkarEntry(
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            translation = "We have reached the evening and unto Allah belongs all sovereignty.",
            source = "أذكار المساء",
            category = "أذكار المساء"
        ),
        AdhkarEntry(
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            translation = "Allah is sufficient for me; there is no deity except Him. On Him I rely.",
            source = "سورة التوبة • ١٢٩",
            category = "أذكار يومية"
        ),
        AdhkarEntry(
            arabicText = "خَيْرُ النَّاسِ أَنْفَعُهُمْ لِلنَّاسِ",
            translation = "The best of people are those most beneficial to others.",
            source = "حديث حسن",
            category = "حديث شريف"
        )
    )

    val defaultPrayerSchedule: List<PrayerSlot> = listOf(
        PrayerSlot(nameEn = "Fajr", nameAr = "الفجر", time = LocalTime.of(5, 12)),
        PrayerSlot(nameEn = "Sunrise", nameAr = "الشروق", time = LocalTime.of(6, 36)),
        PrayerSlot(nameEn = "Dhuhr", nameAr = "الظهر", time = LocalTime.of(12, 24)),
        PrayerSlot(nameEn = "Asr", nameAr = "العصر", time = LocalTime.of(15, 42)),
        PrayerSlot(nameEn = "Maghrib", nameAr = "المغرب", time = LocalTime.of(18, 14)),
        PrayerSlot(nameEn = "Isha", nameAr = "العشاء", time = LocalTime.of(19, 44))
    )

    val hijriMonthsAr: List<String> = listOf(
        "مُحَرَّم",
        "صَفَر",
        "رَبِيع الأَوَّل",
        "رَبِيع الثَّانِي",
        "جُمَادَى الأُولَى",
        "جُمَادَى الآخِرَة",
        "رَجَب",
        "شَعْبَان",
        "رَمَضَان",
        "شَوَّال",
        "ذُو القَعْدَة",
        "ذُو الحِجَّة"
    )

    val obligatoryPrayers: List<PrayerSlot> = listOf(
        PrayerSlot(nameEn = "Fajr", nameAr = "الفَجْر", time = LocalTime.of(5, 35)),
        PrayerSlot(nameEn = "Dhuhr", nameAr = "الظُّهْر", time = LocalTime.of(12, 17)),
        PrayerSlot(nameEn = "Asr", nameAr = "العَصْر", time = LocalTime.of(15, 32)),
        PrayerSlot(nameEn = "Maghrib", nameAr = "المَغْرِب", time = LocalTime.of(18, 42)),
        PrayerSlot(nameEn = "Isha", nameAr = "العِشَاء", time = LocalTime.of(20, 19))
    )

    val arabicDaysOfWeek: Map<DayOfWeek, String> = mapOf(
        DayOfWeek.SUNDAY to "الأَحَد",
        DayOfWeek.MONDAY to "الإِثْنَيْن",
        DayOfWeek.TUESDAY to "الثُّلَاثَاء",
        DayOfWeek.WEDNESDAY to "الأَرْبِعَاء",
        DayOfWeek.THURSDAY to "الخَمِيس",
        DayOfWeek.FRIDAY to "الجُمُعَة",
        DayOfWeek.SATURDAY to "السَّبْت"
    )

    val gregorianMonthsAr: List<String> = listOf(
        "يَنَايِر",
        "فِبْرَايِر",
        "مَارِس",
        "أَبْرِيل",
        "مَايُو",
        "يُونْيُو",
        "يُولْيُو",
        "أَغُسْطُس",
        "سِبْتَمْبَر",
        "أُكْتُوبَر",
        "نُوفَمْبَر",
        "دِيسَمْبَر"
    )

    val hijriMonthsEn: List<String> = listOf(
        "Muharram",
        "Safar",
        "Rabi' I",
        "Rabi' II",
        "Jumada I",
        "Jumada II",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhu al-Qi'dah",
        "Dhu al-Hijjah"
    )

    fun formatDigits(input: String, useArabicDigits: Boolean): String {
        if (!useArabicDigits) return input
        val arabicIndic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') {
                    append(arabicIndic[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }
    }

    val wallpapers: List<GlassWallpaper> = listOf(
        GlassWallpaper(
            id = "wall_aurora",
            name = "Aurora Silk",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.Drawable(R.drawable.img_wall_aurora_glass_1796952267717)
        ),
        GlassWallpaper(
            id = "wall_lenses",
            name = "Prism Lenses",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.Drawable(R.drawable.img_wall_floating_lenses_1796952268108)
        ),
        GlassWallpaper(
            id = "wall_botanical",
            name = "Azure Peony",
            categories = setOf(WallCategory.ALL, WallCategory.LIGHT, WallCategory.NATURE),
            source = WallpaperSource.Drawable(R.drawable.img_wall_botanical_blue_1796952270017)
        ),
        GlassWallpaper(
            id = "wall_warm_folds",
            name = "Amber Pleats",
            categories = setOf(WallCategory.ALL, WallCategory.LIGHT, WallCategory.COLOR),
            source = WallpaperSource.Drawable(R.drawable.img_wall_warm_folds_1796952268786)
        ),
        GlassWallpaper(
            id = "wall_arch_silver",
            name = "Silver Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF171A21,
                glowHex = 0xFFE8EEF8,
                secondaryHex = 0xFF3E4656
            )
        ),
        GlassWallpaper(
            id = "wall_arch_obsidian",
            name = "Obsidian Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF0A0A0C,
                glowHex = 0xFFB8BDC8,
                secondaryHex = 0xFF23252B
            )
        ),
        GlassWallpaper(
            id = "wall_arch_crimson",
            name = "Crimson Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF180404,
                glowHex = 0xFFFF3B24,
                secondaryHex = 0xFF7D0C08
            )
        ),
        GlassWallpaper(
            id = "wall_arch_amber",
            name = "Amber Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF180E03,
                glowHex = 0xFFFFB224,
                secondaryHex = 0xFF7A4404
            )
        ),
        GlassWallpaper(
            id = "wall_arch_cobalt",
            name = "Cobalt Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF040B1C,
                glowHex = 0xFF1884FF,
                secondaryHex = 0xFF0B3A8C
            )
        ),
        GlassWallpaper(
            id = "wall_arch_violet",
            name = "Violet Loop",
            categories = setOf(WallCategory.ALL, WallCategory.DARK, WallCategory.COLOR),
            source = WallpaperSource.ProceduralArch(
                baseHex = 0xFF110521,
                glowHex = 0xFFAC4CFF,
                secondaryHex = 0xFF4C118A
            )
        ),
        GlassWallpaper(
            id = "wall_pleats_sage",
            name = "Sage Waves",
            categories = setOf(WallCategory.ALL, WallCategory.LIGHT, WallCategory.NATURE),
            source = WallpaperSource.ProceduralPleats(
                colors = listOf(0xFFE7EE9C, 0xFF9AC28B, 0xFF4E7A69, 0xFF1B2B4B)
            )
        ),
        GlassWallpaper(
            id = "wall_pleats_sunset",
            name = "Sunset Waves",
            categories = setOf(WallCategory.ALL, WallCategory.LIGHT, WallCategory.COLOR),
            source = WallpaperSource.ProceduralPleats(
                colors = listOf(0xFFFFD65A, 0xFFF27D57, 0xFFA23B58, 0xFF281938)
            )
        ),
        GlassWallpaper(
            id = "wall_pleats_ice",
            name = "Glacier Waves",
            categories = setOf(WallCategory.ALL, WallCategory.LIGHT, WallCategory.NATURE),
            source = WallpaperSource.ProceduralPleats(
                colors = listOf(0xFFE2EBF8, 0xFF95B3D9, 0xFF496694, 0xFF1A2233)
            )
        )
    )

    val iconPacks: List<GlassIconPack> = listOf(
        GlassIconPack(
            id = "glassify_glass",
            name = "Glassify Glass",
            categories = setOf(IconPackCategory.ALL, IconPackCategory.FREE, IconPackCategory.GLASS),
            glassStyle = GlassStyle.LIGHT,
            iconTintArgb = 0xFFFFFFFF,
            colorfulIcons = false,
            backdropGradient = listOf(0xFF050A24, 0xFF112978, 0xFF1C6AC8, 0xFF060E2E)
        ),
        GlassIconPack(
            id = "glassify_dark",
            name = "Glassify Dark",
            categories = setOf(IconPackCategory.ALL, IconPackCategory.FREE, IconPackCategory.DARK, IconPackCategory.GLASS),
            glassStyle = GlassStyle.DARK,
            iconTintArgb = 0xFFF5F5F7,
            colorfulIcons = false,
            backdropGradient = listOf(0xFF7B8190, 0xFF3E424D, 0xFF13151B, 0xFF0B0C10)
        ),
        GlassIconPack(
            id = "glassify_color",
            name = "Glassify Color",
            categories = setOf(IconPackCategory.ALL, IconPackCategory.COLOR, IconPackCategory.GLASS),
            glassStyle = GlassStyle.DARK,
            iconTintArgb = 0xFF0A84FF,
            colorfulIcons = true,
            backdropGradient = listOf(0xFF1A2334, 0xFF4E5B6E, 0xFF161D29, 0xFF0C1018)
        ),
        GlassIconPack(
            id = "darkify_solid",
            name = "Darkify Solid",
            categories = setOf(IconPackCategory.ALL, IconPackCategory.FREE, IconPackCategory.DARK),
            glassStyle = GlassStyle.DARK,
            iconTintArgb = 0xFFFFFFFF,
            colorfulIcons = false,
            backdropGradient = listOf(0xFF6BA0E8, 0xFF1F65C8, 0xFF0B245C, 0xFF040D28)
        ),
        GlassIconPack(
            id = "darkify_color",
            name = "Darkify Color",
            categories = setOf(IconPackCategory.ALL, IconPackCategory.DARK, IconPackCategory.COLOR),
            glassStyle = GlassStyle.DARK,
            iconTintArgb = 0xFFFFB340,
            colorfulIcons = true,
            backdropGradient = listOf(0xFF282B33, 0xFF181A20, 0xFF101216, 0xFF0A0B0E)
        )
    )

    val themePresets: List<GlassThemePreset> = listOf(
        GlassThemePreset(
            id = "theme_midnight_frost",
            name = "Midnight Frost",
            subtitle = "Dark Frosted • 26% Opacity • 24dp",
            wallpaperId = "wall_aurora",
            glassStyle = GlassStyle.DARK,
            opacity = 0.26f,
            cornerRadiusDp = 24,
            tintColorArgb = 0xFFFFFFFF,
            accentHex = 0xFF0A84FF
        ),
        GlassThemePreset(
            id = "theme_crystal_clear",
            name = "Crystal Ice",
            subtitle = "Light Frosted • 20% Opacity • 28dp",
            wallpaperId = "wall_botanical",
            glassStyle = GlassStyle.LIGHT,
            opacity = 0.20f,
            cornerRadiusDp = 28,
            tintColorArgb = 0xFFFFFFFF,
            accentHex = 0xFF5AC8FA
        ),
        GlassThemePreset(
            id = "theme_prism_obsidian",
            name = "Prism Obsidian",
            subtitle = "Dark Frosted • 38% Opacity • 22dp",
            wallpaperId = "wall_lenses",
            glassStyle = GlassStyle.DARK,
            opacity = 0.38f,
            cornerRadiusDp = 22,
            tintColorArgb = 0xFFD8DCE6,
            accentHex = 0xFFBF5AF2
        ),
        GlassThemePreset(
            id = "theme_amber_silk",
            name = "Amber Glass",
            subtitle = "Light Frosted • 24% Opacity • 26dp",
            wallpaperId = "wall_warm_folds",
            glassStyle = GlassStyle.LIGHT,
            opacity = 0.24f,
            cornerRadiusDp = 26,
            tintColorArgb = 0xFFFFFFFF,
            accentHex = 0xFFFFB340
        ),
        GlassThemePreset(
            id = "theme_cobalt_pulse",
            name = "Cobalt Pulse",
            subtitle = "Dark Frosted • 30% Opacity • 24dp",
            wallpaperId = "wall_arch_cobalt",
            glassStyle = GlassStyle.DARK,
            opacity = 0.30f,
            cornerRadiusDp = 24,
            tintColorArgb = 0xFF0A84FF,
            accentHex = 0xFF0A84FF
        )
    )

    fun findWallpaper(id: String): GlassWallpaper {
        return wallpapers.firstOrNull { it.id == id } ?: wallpapers.first()
    }
}
