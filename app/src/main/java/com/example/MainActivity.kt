package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.WidgetKind
import com.example.ui.components.GlassFloatingBottomBar
import com.example.ui.components.GlassifyTopBar
import com.example.ui.screens.IconsGalleryScreen
import com.example.ui.screens.MainViewModel
import com.example.ui.screens.ThemesGalleryScreen
import com.example.ui.screens.WallsGalleryScreen
import com.example.ui.screens.WidgetEditorScreen
import com.example.ui.screens.WidgetsGalleryScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassifyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.settings.isDarkAppTheme) {
                if (uiState.settings.isDarkAppTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            }

            GlassifyTheme(darkTheme = uiState.settings.isDarkAppTheme) {
                GlassifyAppHost(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlassifyAppHost(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val editingKind = uiState.editingWidget
        if (editingKind != null) {
            WidgetEditorScreen(
                kind = editingKind,
                draft = uiState.draftSettings,
                nowTime = uiState.nowTime,
                nowDate = uiState.nowDate,
                battery = uiState.battery,
                storage = uiState.storage,
                onBack = viewModel::closeEditor,
                onReset = viewModel::resetDraftToDefaults,
                onGlassStyleChange = viewModel::updateDraftGlassStyle,
                onOpacityChange = viewModel::updateDraftOpacity,
                onCornerRadiusChange = viewModel::updateDraftCornerRadius,
                onBorderGlowChange = viewModel::updateDraftBorderGlow,
                onFontStyleChange = viewModel::updateDraftFontStyle,
                onTintChange = viewModel::updateDraftTint,
                onToggle24Hour = viewModel::updateDraft24Hour,
                onToggleArabicDigits = viewModel::updateDraftArabicDigits,
                onHijriOffsetChange = viewModel::updateDraftHijriOffset,
                onCountdownTitleChange = viewModel::updateDraftCountdownTitle,
                onCountdownTargetChange = viewModel::updateDraftCountdownTarget,
                onAdhkarIndexChange = viewModel::updateDraftAdhkarIndex,
                onQuoteChange = viewModel::updateDraftQuote,
                onWeatherCityChange = viewModel::updateDraftWeatherCity,
                onSelectWallpaper = viewModel::updateDraftWallpaper,
                onSaveAndApply = viewModel::saveAndApplyDraft,
                onPinToHome = { viewModel.pinWidgetToHome(editingKind) }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(24.dp))
                            AppTab.entries.forEach { tab ->
                                val icon = when (tab) {
                                    AppTab.WIDGETS -> Icons.Outlined.Widgets
                                    AppTab.ICONS -> Icons.Outlined.GridView
                                    AppTab.THEMES -> Icons.Outlined.Brush
                                    AppTab.WALLS -> Icons.Outlined.Image
                                }
                                NavigationRailItem(
                                    selected = uiState.selectedTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            GlassifyTopBar(
                                isDarkAppTheme = uiState.settings.isDarkAppTheme,
                                onMenuClick = { viewModel.setQuickMenuVisible(true) },
                                onToggleTheme = viewModel::toggleDarkAppTheme
                            )

                            AnimatedContent(
                                targetState = uiState.selectedTab,
                                transitionSpec = {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                                },
                                label = "mainTabContent",
                                modifier = Modifier.weight(1f)
                            ) { tab ->
                                when (tab) {
                                    AppTab.WIDGETS -> WidgetsGalleryScreen(
                                        selectedCategory = uiState.selectedWidgetCategory,
                                        settings = uiState.settings,
                                        nowTime = uiState.nowTime,
                                        nowDate = uiState.nowDate,
                                        battery = uiState.battery,
                                        storage = uiState.storage,
                                        onSelectCategory = viewModel::selectWidgetCategory,
                                        onSelectWidget = viewModel::openEditor
                                    )
                                    AppTab.ICONS -> IconsGalleryScreen(
                                        selectedCategory = uiState.selectedIconCategory,
                                        isDarkAppTheme = uiState.settings.isDarkAppTheme,
                                        onSelectCategory = viewModel::selectIconCategory,
                                        onApplyPackStyle = viewModel::applyIconPackStyle
                                    )
                                    AppTab.THEMES -> ThemesGalleryScreen(
                                        currentSettings = uiState.settings,
                                        onApplyTheme = viewModel::applyThemePreset
                                    )
                                    AppTab.WALLS -> WallsGalleryScreen(
                                        selectedCategory = uiState.selectedWallCategory,
                                        selectedWallpaperId = uiState.settings.selectedWallpaperId,
                                        customWallpaperUri = uiState.settings.customWallpaperUri,
                                        isDarkAppTheme = uiState.settings.isDarkAppTheme,
                                        onSelectCategory = viewModel::selectWallCategory,
                                        onSelectWallpaper = viewModel::selectPreviewWallpaper
                                    )
                                }
                            }
                        }

                        if (!useNavigationRail) {
                            GlassFloatingBottomBar(
                                selectedTab = uiState.selectedTab,
                                isDarkAppTheme = uiState.settings.isDarkAppTheme,
                                onSelectTab = viewModel::selectTab,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (editingKind == null) 94.dp else 78.dp)
        )
    }

    if (uiState.showQuickMenuSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setQuickMenuVisible(false) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Home Screen Glance Widgets",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pin any frosted glass widget straight to your Android Home Screen, or tap any card in the gallery to customize its opacity, corner radius, and tint.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                QuickPinRow(
                    title = "Clock & Date Glass Widget",
                    subtitle = "Analog & Digital time with live frosted styling",
                    icon = Icons.Rounded.Schedule,
                    onClick = {
                        viewModel.setQuickMenuVisible(false)
                        viewModel.pinWidgetToHome(WidgetKind.CLOCK_BOLD)
                    }
                )
                QuickPinRow(
                    title = "Battery Status Glass Widget",
                    subtitle = "Live battery percentage, charging badge & bar",
                    icon = Icons.Rounded.BatteryChargingFull,
                    onClick = {
                        viewModel.setQuickMenuVisible(false)
                        viewModel.pinWidgetToHome(WidgetKind.BATTERY_STATUS)
                    }
                )
                QuickPinRow(
                    title = "Daily Quote / Note Glass Widget",
                    subtitle = "Customizable editorial quote or personal note",
                    icon = Icons.Rounded.FormatQuote,
                    onClick = {
                        viewModel.setQuickMenuVisible(false)
                        viewModel.pinWidgetToHome(WidgetKind.DAILY_QUOTE)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun QuickPinRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ElectricBlue.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.AddToHomeScreen,
            contentDescription = "Pin $title",
            tint = ElectricBlue,
            modifier = Modifier.size(20.dp)
        )
    }
}
