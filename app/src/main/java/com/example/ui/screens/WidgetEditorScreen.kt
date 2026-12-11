package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatterySnapshot
import com.example.data.GlanceTarget
import com.example.data.GlassStyle
import com.example.data.StorageSnapshot
import com.example.data.WidgetCatalog
import com.example.data.WidgetCategory
import com.example.data.WidgetFontStyle
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import com.example.ui.components.GlassWidgetPreview
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.WidgetTintSwatches
import com.example.ui.theme.toFontFamily
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WidgetEditorScreen(
    kind: WidgetKind,
    draft: WidgetSettings,
    nowTime: LocalTime,
    nowDate: LocalDate,
    battery: BatterySnapshot,
    storage: StorageSnapshot,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onGlassStyleChange: (GlassStyle) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    onBorderGlowChange: (Float) -> Unit,
    onFontStyleChange: (WidgetFontStyle) -> Unit,
    onTintChange: (Long) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleArabicDigits: (Boolean) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onCountdownTitleChange: (String) -> Unit,
    onCountdownTargetChange: (Long) -> Unit,
    onAdhkarIndexChange: (Int) -> Unit,
    onQuoteChange: (String, String?) -> Unit,
    onWeatherCityChange: (String) -> Unit,
    onSelectWallpaper: (String, String?) -> Unit,
    onSaveAndApply: () -> Unit,
    onPinToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSelectWallpaper("custom_photo", uri.toString())
        }
    }

    val activeWallpaper = WidgetCatalog.findWallpaper(draft.selectedWallpaperId)
    val isDarkApp = draft.isDarkAppTheme
    val showIslamicOrDateControls = WidgetCategory.ISLAMIC in kind.categories ||
        WidgetCategory.DATE in kind.categories

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editor Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val backDesc = stringResource(R.string.cd_navigate_back)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onBack)
                    .testTag("editor_back_button")
                    .semantics { contentDescription = backDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = kind.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val targetName = when (kind.glanceTarget) {
                    GlanceTarget.CLOCK -> "Syncs with Clock Glance Widget"
                    GlanceTarget.BATTERY -> "Syncs with Battery Glance Widget"
                    GlanceTarget.QUOTE -> "Syncs with Quote Glance Widget"
                    GlanceTarget.ISLAMIC -> "Syncs with Islamic Glance Widget"
                    GlanceTarget.PROGRESS -> "Syncs with Progress Glance Widget"
                    GlanceTarget.SYSTEM -> "Syncs with System Glance Widget"
                }
                Text(
                    text = targetName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onReset)
                    .testTag("editor_reset_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset widget settings",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Scrollable Preview Stage + Customization Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                // Live Wallpaper Preview Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(268.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.35f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            ),
                            RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    WallpaperBackdrop(
                        wallpaper = activeWallpaper,
                        customUri = draft.customWallpaperUri,
                        contentDescription = stringResource(R.string.cd_preview_wallpaper),
                        modifier = Modifier.fillMaxSize()
                    )

                    val previewModifier = when {
                        kind == WidgetKind.DATE_BANNER -> Modifier
                            .fillMaxWidth(0.88f)
                            .height(78.dp)
                        kind.isCompactBanner -> Modifier
                            .fillMaxWidth(0.92f)
                            .height(104.dp)
                        kind.isWide -> Modifier
                            .fillMaxWidth(0.90f)
                            .height(172.dp)
                        else -> Modifier.size(196.dp)
                    }

                    GlassWidgetPreview(
                        kind = kind,
                        settings = draft,
                        nowTime = nowTime,
                        nowDate = nowDate,
                        battery = battery,
                        storage = storage,
                        isOnWallpaper = true,
                        modifier = previewModifier.testTag("live_widget_preview")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Wallpaper Quick-Switcher Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("editor_pick_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = stringResource(R.string.cd_add_custom_photo),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    items(WidgetCatalog.wallpapers.take(8), key = { it.id }) { wall ->
                        val isSelected = draft.customWallpaperUri == null && draft.selectedWallpaperId == wall.id
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ElectricBlue else Color.White.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectWallpaper(wall.id, null) }
                        ) {
                            WallpaperBackdrop(
                                wallpaper = wall,
                                contentDescription = wall.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Glass Style Selector (Light Frosted vs Dark Frosted)
                EditorControlCard(isDarkApp = isDarkApp) {
                    Text(
                        text = stringResource(R.string.editor_glass_style),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassStyle.entries.forEach { style ->
                            val selected = draft.glassStyle == style
                            val pillShape = RoundedCornerShape(16.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(pillShape)
                                    .background(
                                        if (selected) ElectricBlue
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        pillShape
                                    )
                                    .clickable { onGlassStyleChange(style) }
                                    .testTag("glass_style_${style.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Typography Style Selector (includes Arabic Amiri option)
                EditorControlCard(isDarkApp = isDarkApp) {
                    Text(
                        text = "Typography Style",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WidgetFontStyle.entries, key = { it.name }) { fontOption ->
                            val selected = draft.fontStyle == fontOption
                            val chipShape = RoundedCornerShape(14.dp)
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(chipShape)
                                    .background(
                                        if (selected) ElectricBlue
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        chipShape
                                    )
                                    .clickable { onFontStyleChange(fontOption) }
                                    .padding(horizontal = 16.dp)
                                    .testTag("font_style_${fontOption.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fontOption.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = fontOption.toFontFamily(),
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Opacity, Corner Radius & Border Glow Intensity Sliders
                EditorControlCard(isDarkApp = isDarkApp) {
                    val opacityPercent = (draft.opacity * 100f).roundToInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.editor_opacity),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$opacityPercent%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricBlue
                        )
                    }
                    Slider(
                        value = draft.opacity,
                        onValueChange = onOpacityChange,
                        valueRange = 0.10f..0.60f,
                        modifier = Modifier.testTag("opacity_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.editor_corner_radius),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${draft.cornerRadiusDp} dp",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricBlue
                        )
                    }
                    Slider(
                        value = draft.cornerRadiusDp.toFloat(),
                        onValueChange = { onCornerRadiusChange(it.roundToInt()) },
                        valueRange = 8f..36f,
                        modifier = Modifier.testTag("corner_radius_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val glowPercent = (draft.borderGlowIntensity * 100f).roundToInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Border Glow Intensity",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$glowPercent%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricBlue
                        )
                    }
                    Slider(
                        value = draft.borderGlowIntensity,
                        onValueChange = onBorderGlowChange,
                        valueRange = 0.0f..1.0f,
                        modifier = Modifier.testTag("border_glow_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Text / Icon Tint Swatches
                EditorControlCard(isDarkApp = isDarkApp) {
                    Text(
                        text = stringResource(R.string.editor_tint_color),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WidgetTintSwatches.forEachIndexed { idx, argb ->
                            val selected = draft.tintColorArgb == argb
                            val swatchColor = Color(argb)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) ElectricBlue else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable { onTintChange(argb) }
                                    .testTag("tint_swatch_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected tint",
                                        tint = if (argb == 0xFF14151A) Color.White else Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Islamic & Date Controls: Arabic Digits Toggle + Hijri Offset Stepper (-2..+2)
                if (showIslamicOrDateControls) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Arabic Numerals (٠١٢٣)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Display Eastern Arabic-Indic digits on dates & times",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draft.arabicDigits,
                                onCheckedChange = onToggleArabicDigits,
                                modifier = Modifier.testTag("toggle_arabic_digits_switch"),
                                colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                            )
                        }

                        if (kind == WidgetKind.HIJRI_DATE || WidgetCategory.ISLAMIC in kind.categories) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hijri Day Offset",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Manual lunar adjustment (-2 to +2 days)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    StepperCircleButton(
                                        icon = Icons.Rounded.Remove,
                                        contentDescription = "Decrease Hijri offset",
                                        enabled = draft.hijriOffsetDays > -2,
                                        testTag = "hijri_offset_minus",
                                        onClick = { onHijriOffsetChange(draft.hijriOffsetDays - 1) }
                                    )
                                    val offsetLabel = when {
                                        draft.hijriOffsetDays > 0 -> "+${draft.hijriOffsetDays}d"
                                        else -> "${draft.hijriOffsetDays}d"
                                    }
                                    Text(
                                        text = offsetLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = ElectricBlue
                                    )
                                    StepperCircleButton(
                                        icon = Icons.Rounded.Add,
                                        contentDescription = "Increase Hijri offset",
                                        enabled = draft.hijriOffsetDays < 2,
                                        testTag = "hijri_offset_plus",
                                        onClick = { onHijriOffsetChange(draft.hijriOffsetDays + 1) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Daily Adhkar Quick Selector
                if (kind == WidgetKind.DAILY_ADHKAR) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Text(
                            text = "Select Quran Verse / Hadith / Dhikr",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(WidgetCatalog.dailyAdhkar) { index, entry ->
                                val selected = (draft.activeAdhkarIndex % WidgetCatalog.dailyAdhkar.size) == index
                                val chipShape = RoundedCornerShape(14.dp)
                                Box(
                                    modifier = Modifier
                                        .clip(chipShape)
                                        .background(if (selected) ElectricBlue else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onAdhkarIndexChange(index) }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                        .testTag("adhkar_chip_$index")
                                ) {
                                    Text(
                                        text = "${entry.category} • ${entry.source}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Custom Countdown Event Title & Target Date Inputs
                if (kind == WidgetKind.CUSTOM_COUNTDOWN) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Text(
                            text = "Countdown Event",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.countdownTitle,
                            onValueChange = onCountdownTitleChange,
                            label = { Text("Event Title") },
                            placeholder = { Text("e.g. Ramadan, Eid, Launch Day") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("countdown_title_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val targetDate = LocalDate.ofEpochDay(draft.countdownTargetEpochDay)
                        val formattedTarget = targetDate.format(
                            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Target Date",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formattedTarget,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StepperCircleButton(
                                    icon = Icons.Rounded.Remove,
                                    contentDescription = "Subtract 1 day",
                                    enabled = true,
                                    testTag = "countdown_day_minus",
                                    onClick = { onCountdownTargetChange(draft.countdownTargetEpochDay - 1L) }
                                )
                                StepperCircleButton(
                                    icon = Icons.Rounded.Add,
                                    contentDescription = "Add 1 day",
                                    enabled = true,
                                    testTag = "countdown_day_plus",
                                    onClick = { onCountdownTargetChange(draft.countdownTargetEpochDay + 1L) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        val quickTargets = listOf(
                            "+7 Days" to nowDate.plusDays(7).toEpochDay(),
                            "+30 Days" to nowDate.plusDays(30).toEpochDay(),
                            "+90 Days" to nowDate.plusDays(90).toEpochDay(),
                            "Year End" to LocalDate.of(nowDate.year, 12, 31).toEpochDay()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickTargets) { (label, epochDay) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onCountdownTargetChange(epochDay) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Widget-Specific Extra Controls
                if (kind == WidgetKind.DAILY_QUOTE) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Text(
                            text = stringResource(R.string.editor_quote_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.quoteText,
                            onValueChange = { onQuoteChange(it, null) },
                            placeholder = { Text(stringResource(R.string.editor_quote_hint)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quote_text_input"),
                            shape = RoundedCornerShape(16.dp),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.quoteAuthor,
                            onValueChange = { onQuoteChange(draft.quoteText, it) },
                            label = { Text("Attribution / Label") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quote_author_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WidgetCatalog.curatedQuotes) { (q, a) ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onQuoteChange(q, a) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = a,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                } else if (kind == WidgetKind.WEATHER_GLASS) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Text(
                            text = "Location Label",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draft.weatherCity,
                            onValueChange = onWeatherCityChange,
                            label = { Text("City") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weather_city_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                    }
                } else if (kind.glanceTarget == GlanceTarget.CLOCK ||
                    kind == WidgetKind.PRAYER_TIMES ||
                    kind == WidgetKind.PRAYER_PAIR ||
                    kind == WidgetKind.PRAYER_PILL
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "24-Hour Time Format",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Applies to digital times & Home Screen widgets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draft.use24HourFormat,
                                onCheckedChange = onToggle24Hour,
                                modifier = Modifier.testTag("toggle_24h_switch"),
                                colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Sticky Bottom Action Bar: "Add to Home" + "Save & Apply"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPinToHome,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("pin_to_home_button"),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.editor_pin_home),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = onSaveAndApply,
                modifier = Modifier
                    .weight(1.35f)
                    .height(52.dp)
                    .testTag("save_apply_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.editor_save_apply),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
private fun StepperCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(
                if (enabled) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EditorControlCard(
    isDarkApp: Boolean,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val bg = if (isDarkApp) Color(0xFF15161C) else Color.White
    val borderColor = if (isDarkApp) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .padding(16.dp)
    ) {
        content()
    }
}
