package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.WidgetKind
import com.example.ui.components.GlassFloatingBottomBar
import com.example.ui.components.GlassifyTopBar
import com.example.ui.components.UpdateDialog
import com.example.ui.screens.IconsGalleryScreen
import com.example.ui.screens.MainViewModel
import com.example.ui.screens.ThemesGalleryScreen
import com.example.ui.screens.WallsGalleryScreen
import com.example.ui.screens.WidgetEditorScreen
import com.example.ui.screens.WidgetsGalleryScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassifyTheme
import com.example.update.AppUpdater
import com.example.update.UpdateDownloadState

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
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var canInstallPackages by remember { mutableStateOf(AppUpdater.canInstallPackages(context)) }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val granted = AppUpdater.canInstallPackages(context)
        canInstallPackages = granted
        val currentDownload = uiState.updateDownloadState
        if (granted && currentDownload is UpdateDownloadState.ReadyToInstall) {
            val launched = AppUpdater.launchApkInstaller(context, currentDownload.apkFile)
            if (!launched) {
                viewModel.showStatusMessage("Unable to open Android package installer.")
            }
        }
    }

    LaunchedEffect(uiState.showUpdateDialog) {
        if (uiState.showUpdateDialog) {
            canInstallPackages = AppUpdater.canInstallPackages(context)
        }
    }

    // Automatically open the installer once download completes if permission is already granted
    LaunchedEffect(uiState.updateDownloadState) {
        val state = uiState.updateDownloadState
        if (state is UpdateDownloadState.ReadyToInstall) {
            canInstallPackages = AppUpdater.canInstallPackages(context)
            if (canInstallPackages) {
                val launched = AppUpdater.launchApkInstaller(context, state.apkFile)
                if (!launched) {
                    viewModel.showStatusMessage("Unable to open Android package installer.")
                }
            }
        }
    }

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

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                CheckUpdatesMenuRow(
                    isChecking = uiState.isCheckingForUpdate,
                    availableVersion = uiState.availableUpdate?.versionName,
                    onClick = { viewModel.checkForUpdates(silent = false) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    val availableRelease = uiState.availableUpdate
    if (uiState.showUpdateDialog && availableRelease != null) {
        UpdateDialog(
            release = availableRelease,
            downloadState = uiState.updateDownloadState,
            canInstallPackages = canInstallPackages,
            onStartDownload = viewModel::startUpdateDownload,
            onInstallApk = { apkFile ->
                val launched = AppUpdater.launchApkInstaller(context, apkFile)
                if (!launched) {
                    viewModel.showStatusMessage("Unable to open Android package installer.")
                }
            },
            onRequestInstallPermission = {
                runCatching {
                    unknownSourcesLauncher.launch(AppUpdater.createUnknownSourcesSettingsIntent(context))
                }.onFailure {
                    viewModel.showStatusMessage("Open Android Settings → Install unknown apps for Glassify.")
                }
            },
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}

@Composable
private fun CheckUpdatesMenuRow(
    isChecking: Boolean,
    availableVersion: String?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_menu_check_updates_row")
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(enabled = !isChecking, onClick = onClick)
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
            if (isChecking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.2.dp,
                    color = ElectricBlue
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = stringResource(R.string.update_check_title),
                    tint = ElectricBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.update_check_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            val subtitle = when {
                isChecking -> "Checking GitHub Releases…"
                availableVersion != null -> "v$availableVersion available • Current v${BuildConfig.VERSION_NAME}"
                else -> "Current version v${BuildConfig.VERSION_NAME}"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (availableVersion != null) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = stringResource(R.string.update_check_title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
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
