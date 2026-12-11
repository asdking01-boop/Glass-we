package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BatterySnapshot
import com.example.data.GlanceTarget
import com.example.data.GlassIconPack
import com.example.data.GlassStyle
import com.example.data.GlassThemePreset
import com.example.data.IconPackCategory
import com.example.data.StorageSnapshot
import com.example.data.WallCategory
import com.example.data.WidgetCategory
import com.example.data.WidgetFontStyle
import com.example.data.WidgetKind
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings
import com.example.update.AppUpdater
import com.example.update.ReleaseInfo
import com.example.update.UpdateCheckResult
import com.example.update.UpdateDownloadState
import com.example.widget.GlanceWidgetUpdater
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class GlassifyUiState(
    val settings: WidgetSettings = WidgetSettings(),
    val draftSettings: WidgetSettings = WidgetSettings(),
    val selectedTab: AppTab = AppTab.WIDGETS,
    val selectedWidgetCategory: WidgetCategory = WidgetCategory.POPULAR,
    val selectedIconCategory: IconPackCategory = IconPackCategory.ALL,
    val selectedWallCategory: WallCategory = WallCategory.ALL,
    val editingWidget: WidgetKind? = null,
    val nowTime: LocalTime = LocalTime.now(),
    val nowDate: LocalDate = LocalDate.now(),
    val battery: BatterySnapshot = BatterySnapshot(),
    val storage: StorageSnapshot = StorageSnapshot(),
    val showQuickMenuSheet: Boolean = false,
    val isCheckingForUpdate: Boolean = false,
    val availableUpdate: ReleaseInfo? = null,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    val showUpdateDialog: Boolean = false,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WidgetPreferencesRepository(application)
    private var updateDownloadJob: Job? = null

    private val _uiState = MutableStateFlow(
        GlassifyUiState(
            battery = repository.readBatterySnapshot(),
            storage = repository.readStorageSnapshot()
        )
    )
    val uiState: StateFlow<GlassifyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { saved ->
                _uiState.update { current ->
                    current.copy(
                        settings = saved,
                        draftSettings = if (current.editingWidget == null) saved else current.draftSettings
                    )
                }
            }
        }

        // Live second-by-second ticker for analog/digital clock previews & periodic battery/storage refresh
        viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                delay(1000L)
                tickCount++
                val refreshedBattery = if (tickCount % 5 == 0) {
                    repository.readBatterySnapshot()
                } else {
                    _uiState.value.battery
                }
                val refreshedStorage = if (tickCount % 30 == 0) {
                    repository.readStorageSnapshot()
                } else {
                    _uiState.value.storage
                }
                _uiState.update {
                    it.copy(
                        nowTime = LocalTime.now(),
                        nowDate = LocalDate.now(),
                        battery = refreshedBattery,
                        storage = refreshedStorage
                    )
                }
            }
        }

        // Silent background check for newer GitHub Releases shortly after app launch
        viewModelScope.launch {
            delay(1500L)
            checkForUpdates(silent = true)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectWidgetCategory(category: WidgetCategory) {
        _uiState.update { it.copy(selectedWidgetCategory = category) }
    }

    fun selectIconCategory(category: IconPackCategory) {
        _uiState.update { it.copy(selectedIconCategory = category) }
    }

    fun selectWallCategory(category: WallCategory) {
        _uiState.update { it.copy(selectedWallCategory = category) }
    }

    fun openEditor(kind: WidgetKind) {
        _uiState.update { current ->
            val updatedDraft = applyKindToSettings(current.settings, kind)
            current.copy(
                editingWidget = kind,
                draftSettings = updatedDraft,
                battery = repository.readBatterySnapshot(),
                storage = repository.readStorageSnapshot()
            )
        }
    }

    private fun applyKindToSettings(base: WidgetSettings, kind: WidgetKind): WidgetSettings {
        val withActive = base.copy(activeWidgetKind = kind)
        return when (kind.glanceTarget) {
            GlanceTarget.CLOCK -> withActive.copy(activeClockKind = kind)
            GlanceTarget.BATTERY, GlanceTarget.SYSTEM -> withActive.copy(activeBatteryKind = kind)
            GlanceTarget.QUOTE -> withActive.copy(activeQuoteKind = kind)
            GlanceTarget.ISLAMIC -> withActive.copy(activeIslamicKind = kind, activeQuoteKind = kind)
            GlanceTarget.PROGRESS -> withActive.copy(activeProgressKind = kind, activeQuoteKind = kind)
        }
    }

    fun closeEditor() {
        _uiState.update { it.copy(editingWidget = null, draftSettings = it.settings) }
    }

    fun updateDraftGlassStyle(style: GlassStyle) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(glassStyle = style))
        }
    }

    fun updateDraftOpacity(opacity: Float) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(opacity = opacity.coerceIn(0.10f, 0.60f)))
        }
    }

    fun updateDraftCornerRadius(radiusDp: Int) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(cornerRadiusDp = radiusDp.coerceIn(8, 36)))
        }
    }

    fun updateDraftBorderGlow(intensity: Float) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(borderGlowIntensity = intensity.coerceIn(0.0f, 1.0f)))
        }
    }

    fun updateDraftFontStyle(fontStyle: WidgetFontStyle) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(fontStyle = fontStyle))
        }
    }

    fun updateDraftTint(colorArgb: Long) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(tintColorArgb = colorArgb))
        }
    }

    fun updateDraft24Hour(use24h: Boolean) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(use24HourFormat = use24h))
        }
    }

    fun updateDraftArabicDigits(enabled: Boolean) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(arabicDigits = enabled))
        }
    }

    fun updateDraftHijriOffset(offsetDays: Int) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(hijriOffsetDays = offsetDays.coerceIn(-2, 2)))
        }
    }

    fun updateDraftCountdownTitle(title: String) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(countdownTitle = title))
        }
    }

    fun updateDraftCountdownTarget(epochDay: Long) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(countdownTargetEpochDay = epochDay))
        }
    }

    fun updateDraftAdhkarIndex(index: Int) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(activeAdhkarIndex = index.coerceAtLeast(0)))
        }
    }

    fun updateDraftQuote(text: String, author: String? = null) {
        _uiState.update { current ->
            current.copy(
                draftSettings = current.draftSettings.copy(
                    quoteText = text,
                    quoteAuthor = author ?: current.draftSettings.quoteAuthor
                )
            )
        }
    }

    fun updateDraftWeatherCity(city: String) {
        _uiState.update {
            it.copy(draftSettings = it.draftSettings.copy(weatherCity = city))
        }
    }

    fun updateDraftWallpaper(wallpaperId: String, customUri: String? = null) {
        _uiState.update {
            it.copy(
                draftSettings = it.draftSettings.copy(
                    selectedWallpaperId = wallpaperId,
                    customWallpaperUri = customUri
                )
            )
        }
    }

    fun resetDraftToDefaults() {
        val currentTheme = _uiState.value.settings.isDarkAppTheme
        val editing = _uiState.value.editingWidget
        _uiState.update {
            it.copy(
                draftSettings = WidgetSettings(
                    isDarkAppTheme = currentTheme,
                    activeClockKind = if (editing != null && editing.glanceTarget == GlanceTarget.CLOCK) {
                        editing
                    } else {
                        WidgetKind.CLOCK_BOLD
                    },
                    activeIslamicKind = if (editing != null && editing.glanceTarget == GlanceTarget.ISLAMIC) {
                        editing
                    } else {
                        WidgetKind.PRAYER_TIMES
                    },
                    activeProgressKind = if (editing != null && editing.glanceTarget == GlanceTarget.PROGRESS) {
                        editing
                    } else {
                        WidgetKind.YEAR_PROGRESS
                    }
                )
            )
        }
    }

    fun saveAndApplyDraft() {
        val editing = _uiState.value.editingWidget
        val toSave = if (editing != null) {
            applyKindToSettings(_uiState.value.draftSettings, editing)
        } else {
            _uiState.value.draftSettings
        }
        viewModelScope.launch {
            repository.saveSettings(toSave)
            GlanceWidgetUpdater.updateAllWidgets(getApplication())
            _uiState.update {
                it.copy(
                    settings = toSave,
                    draftSettings = toSave,
                    statusMessage = "Saved & synced to Home Screen widgets"
                )
            }
        }
    }

    fun pinWidgetToHome(kind: WidgetKind) {
        val baseSettings = if (_uiState.value.editingWidget != null) {
            _uiState.value.draftSettings
        } else {
            _uiState.value.settings
        }
        val toSave = applyKindToSettings(baseSettings, kind)
        viewModelScope.launch {
            repository.saveSettings(toSave)
            GlanceWidgetUpdater.updateAllWidgets(getApplication())
            val requested = GlanceWidgetUpdater.requestPinWidget(getApplication(), kind.glanceTarget)
            _uiState.update {
                it.copy(
                    settings = toSave,
                    draftSettings = toSave,
                    statusMessage = if (requested) {
                        "Widget placement requested on Home Screen"
                    } else {
                        "Long-press your Home Screen → Widgets → Glassify to add"
                    }
                )
            }
        }
    }

    fun applyThemePreset(preset: GlassThemePreset) {
        val updated = _uiState.value.settings.copy(
            glassStyle = preset.glassStyle,
            opacity = preset.opacity,
            cornerRadiusDp = preset.cornerRadiusDp,
            tintColorArgb = preset.tintColorArgb,
            selectedWallpaperId = preset.wallpaperId,
            customWallpaperUri = null
        )
        viewModelScope.launch {
            repository.saveSettings(updated)
            GlanceWidgetUpdater.updateAllWidgets(getApplication())
            _uiState.update {
                it.copy(
                    settings = updated,
                    draftSettings = updated,
                    statusMessage = "${preset.name} applied to all widgets"
                )
            }
        }
    }

    fun applyIconPackStyle(pack: GlassIconPack) {
        val updated = _uiState.value.settings.copy(
            glassStyle = pack.glassStyle,
            tintColorArgb = pack.iconTintArgb
        )
        viewModelScope.launch {
            repository.saveSettings(updated)
            GlanceWidgetUpdater.updateAllWidgets(getApplication())
            _uiState.update {
                it.copy(
                    settings = updated,
                    draftSettings = updated,
                    statusMessage = "${pack.name} finish applied to widgets"
                )
            }
        }
    }

    fun selectPreviewWallpaper(wallpaperId: String, customUri: String? = null) {
        viewModelScope.launch {
            repository.updateWallpaper(wallpaperId, customUri)
            _uiState.update {
                it.copy(
                    statusMessage = if (customUri != null) {
                        "Custom photo set as preview backdrop"
                    } else {
                        "Preview wallpaper updated"
                    }
                )
            }
        }
    }

    fun toggleDarkAppTheme() {
        val nextDark = !_uiState.value.settings.isDarkAppTheme
        viewModelScope.launch {
            repository.updateDarkAppTheme(nextDark)
        }
    }

    fun setQuickMenuVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuickMenuSheet = visible) }
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (_uiState.value.isCheckingForUpdate) return

        // If an update was already discovered and the user explicitly tapped "Check for Updates", re-open dialog
        val cachedRelease = _uiState.value.availableUpdate
        if (!silent && cachedRelease != null) {
            _uiState.update {
                it.copy(
                    showQuickMenuSheet = false,
                    showUpdateDialog = true
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingForUpdate = true) }
            when (val result = AppUpdater.checkForUpdate()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            isCheckingForUpdate = false,
                            availableUpdate = result.release,
                            updateDownloadState = UpdateDownloadState.Idle,
                            showQuickMenuSheet = if (silent) it.showQuickMenuSheet else false,
                            showUpdateDialog = true
                        )
                    }
                }
                is UpdateCheckResult.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingForUpdate = false,
                            statusMessage = if (silent) it.statusMessage else "Glassify v${result.currentVersion} is up to date"
                        )
                    }
                }
                is UpdateCheckResult.NoReleasesYet -> {
                    _uiState.update {
                        it.copy(
                            isCheckingForUpdate = false,
                            statusMessage = if (silent) it.statusMessage else "Running v${result.currentVersion} — no GitHub releases published yet"
                        )
                    }
                }
                is UpdateCheckResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingForUpdate = false,
                            statusMessage = if (silent) it.statusMessage else result.message
                        )
                    }
                }
            }
        }
    }

    fun startUpdateDownload() {
        val release = _uiState.value.availableUpdate ?: return
        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            AppUpdater.downloadUpdate(getApplication(), release).collect { state ->
                _uiState.update { it.copy(updateDownloadState = state) }
            }
        }
    }

    fun dismissUpdateDialog() {
        val wasDownloading = _uiState.value.updateDownloadState is UpdateDownloadState.Downloading
        if (wasDownloading) {
            updateDownloadJob?.cancel()
            updateDownloadJob = null
        }
        _uiState.update { current ->
            val nextDownloadState = when (current.updateDownloadState) {
                is UpdateDownloadState.Downloading,
                is UpdateDownloadState.Error -> UpdateDownloadState.Idle
                else -> current.updateDownloadState
            }
            current.copy(
                showUpdateDialog = false,
                updateDownloadState = nextDownloadState
            )
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
