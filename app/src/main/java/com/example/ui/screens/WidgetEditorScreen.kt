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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BatterySnapshot
import com.example.data.GlanceTarget
import com.example.data.GlassStyle
import com.example.data.WidgetCatalog
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import com.example.ui.components.GlassCardContainer
import com.example.ui.components.GlassWidgetPreview
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.WidgetTintSwatches
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

@Composable
fun WidgetEditorScreen(
    kind: WidgetKind,
    draft: WidgetSettings,
    nowTime: LocalTime,
    nowDate: LocalDate,
    battery: BatterySnapshot,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onGlassStyleChange: (GlassStyle) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    onTintChange: (Long) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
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
                        kind.isWide -> Modifier
                            .fillMaxWidth(0.88f)
                            .height(164.dp)
                        else -> Modifier.size(196.dp)
                    }

                    GlassWidgetPreview(
                        kind = kind,
                        settings = draft,
                        nowTime = nowTime,
                        nowDate = nowDate,
                        battery = battery,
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

                // Opacity & Corner Radius Sliders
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
                } else if (kind.glanceTarget == GlanceTarget.CLOCK) {
                    Spacer(modifier = Modifier.height(14.dp))
                    EditorControlCard(isDarkApp = isDarkApp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "24-Hour Digital Clock",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Applies to digital previews & Home Screen widget",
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
