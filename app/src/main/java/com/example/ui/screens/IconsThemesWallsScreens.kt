package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GlassIconPack
import com.example.data.GlassStyle
import com.example.data.GlassThemePreset
import com.example.data.IconPackCategory
import com.example.data.WallCategory
import com.example.data.WidgetCatalog
import com.example.data.WidgetSettings
import com.example.ui.components.GlassCardContainer
import com.example.ui.components.GlassCategoryPillRow
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.VioletFrost
import com.example.ui.theme.WarmGoldBadge

/**
 * Icons Tab replicating Glassify's 5x2 frosted squircle icon pack cards.
 */
@Composable
fun IconsGalleryScreen(
    selectedCategory: IconPackCategory,
    isDarkAppTheme: Boolean,
    onSelectCategory: (IconPackCategory) -> Unit,
    onApplyPackStyle: (GlassIconPack) -> Unit,
    modifier: Modifier = Modifier
) {
    val packs = remember(selectedCategory) {
        WidgetCatalog.iconPacks.filter { selectedCategory in it.categories }
    }

    Column(modifier = modifier.fillMaxSize()) {
        GlassCategoryPillRow(
            items = IconPackCategory.entries,
            selectedItem = selectedCategory,
            labelFor = { it.label },
            isDarkAppTheme = isDarkAppTheme,
            onSelect = onSelectCategory
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = 118.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            items(packs, key = { it.id }) { pack ->
                IconPackShowcaseCard(
                    pack = pack,
                    onClick = { onApplyPackStyle(pack) }
                )
            }
        }
    }
}

@Composable
private fun IconPackShowcaseCard(
    pack: GlassIconPack,
    onClick: () -> Unit
) {
    val sampleIcons: List<Pair<ImageVector, Color>> = listOf(
        Icons.Rounded.Call to MintEmerald,
        Icons.Rounded.ChatBubble to ElectricBlue,
        Icons.Rounded.LocalFlorist to RoseQuartz,
        Icons.Rounded.CameraAlt to Color(0xFFE5E5EA),
        Icons.Rounded.Schedule to VioletFrost,
        Icons.Rounded.LocationOn to ElectricBlue,
        Icons.Rounded.Settings to Color(0xFFD0D4DC),
        Icons.Rounded.Calculate to MintEmerald,
        Icons.Rounded.Description to WarmGoldBadge,
        Icons.Rounded.MusicNote to RoseQuartz
    )

    val cardShape = RoundedCornerShape(28.dp)
    val backdropColors = pack.backdropGradient.map { Color(it) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("icon_pack_${pack.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        colors = backdropColors,
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.06f))
                    ),
                    cardShape
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 22.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NorthEast,
                contentDescription = "Apply ${pack.name} style",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                sampleIcons.chunked(5).forEach { rowIcons ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowIcons.forEach { (vector, accentColor) ->
                            val iconTileShape = RoundedCornerShape(16.dp)
                            val tileBg = if (pack.glassStyle == GlassStyle.LIGHT) {
                                Color.White.copy(alpha = 0.20f)
                            } else {
                                Color(0xFF14151A).copy(alpha = 0.72f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(iconTileShape)
                                    .background(tileBg)
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.45f),
                                                Color.White.copy(alpha = 0.08f)
                                            )
                                        ),
                                        iconTileShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = null,
                                    tint = if (pack.colorfulIcons) accentColor else Color(pack.iconTintArgb),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = pack.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Themes Tab pairing Glassmorphism widget recipes with curated wallpapers.
 */
@Composable
fun ThemesGalleryScreen(
    currentSettings: WidgetSettings,
    onApplyTheme: (GlassThemePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 10.dp,
            bottom = 118.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(WidgetCatalog.themePresets, key = { it.id }) { preset ->
            val wallpaper = WidgetCatalog.findWallpaper(preset.wallpaperId)
            val isApplied = currentSettings.selectedWallpaperId == preset.wallpaperId &&
                currentSettings.glassStyle == preset.glassStyle &&
                currentSettings.tintColorArgb == preset.tintColorArgb

            val cardShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(cardShape)
                    .border(
                        width = if (isApplied) 2.dp else 1.dp,
                        color = if (isApplied) ElectricBlue else Color.White.copy(alpha = 0.22f),
                        shape = cardShape
                    )
                    .testTag("theme_preset_${preset.id}")
            ) {
                WallpaperBackdrop(
                    wallpaper = wallpaper,
                    contentDescription = preset.name,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark scrim for crisp readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.58f),
                                    Color.Black.copy(alpha = 0.20f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onApplyTheme(preset) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isApplied) MintEmerald else ElectricBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            if (isApplied) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (isApplied) "Active Theme" else "Apply Theme",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Live miniature frosted widget sample on the right
                    GlassCardContainer(
                        glassStyle = preset.glassStyle,
                        opacity = preset.opacity,
                        cornerRadius = preset.cornerRadiusDp.dp,
                        isOnWallpaper = true,
                        modifier = Modifier.size(104.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "04:28",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(preset.tintColorArgb)
                            )
                            Text(
                                text = preset.glassStyle.label.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(preset.tintColorArgb).copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Walls Tab replicating Glassify's 3-column vertical wallpaper gallery with "+ Your photo".
 */
@Composable
fun WallsGalleryScreen(
    selectedCategory: WallCategory,
    selectedWallpaperId: String,
    customWallpaperUri: String?,
    isDarkAppTheme: Boolean,
    onSelectCategory: (WallCategory) -> Unit,
    onSelectWallpaper: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSelectWallpaper("custom_photo", uri.toString())
        }
    }

    val wallpapers = remember(selectedCategory) {
        WidgetCatalog.wallpapers.filter { selectedCategory in it.categories }
    }

    Column(modifier = modifier.fillMaxSize()) {
        GlassCategoryPillRow(
            items = WallCategory.entries,
            selectedItem = selectedCategory,
            labelFor = { it.label },
            isDarkAppTheme = isDarkAppTheme,
            onSelect = onSelectCategory
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = 118.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // "+ Your photo" zero-permission Android Photo Picker tile (matches Screenshot 15!)
            item(key = "pick_your_photo") {
                val tileShape = RoundedCornerShape(18.dp)
                val hasCustom = !customWallpaperUri.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.58f)
                        .clip(tileShape)
                        .background(if (isDarkAppTheme) Color(0xFF1A1B20) else Color.White)
                        .border(
                            width = if (hasCustom) 2.dp else 1.dp,
                            color = if (hasCustom) ElectricBlue else Color.White.copy(alpha = 0.22f),
                            shape = tileShape
                        )
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("walls_your_photo_tile"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Your photo",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your photo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(wallpapers, key = { it.id }) { wall ->
                val isSelected = customWallpaperUri == null && selectedWallpaperId == wall.id
                val tileShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.58f)
                        .clip(tileShape)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) ElectricBlue else Color.White.copy(alpha = 0.14f),
                            shape = tileShape
                        )
                        .clickable { onSelectWallpaper(wall.id, null) }
                        .testTag("wall_tile_${wall.id}")
                ) {
                    WallpaperBackdrop(
                        wallpaper = wall,
                        contentDescription = wall.name,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected wallpaper",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
