package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BatterySnapshot
import com.example.data.GlassIconPack
import com.example.data.GlassStyle
import com.example.data.GlassThemePreset
import com.example.data.IconPackCategory
import com.example.data.WallCategory
import com.example.data.WidgetCategory
import com.example.data.WidgetKind
import com.example.data.WidgetPreferencesRepository
import com.example.data.WidgetSettings
import com.example.widget.GlanceWidgetUpdater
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
    val showQuickMenuSheet: Boolean = false,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WidgetPreferencesRepository(application)

    private val _uiState = MutableStateFlow(
        GlassifyUiState(battery = repository.readBatterySnapshot())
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

        // Live second-by-second ticker for analog/digital clock previews & periodic battery refresh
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
                _uiState.update {
                    it.copy(
                        nowTime = LocalTime.now(),
                        nowDate = LocalDate.now(),
                        battery = refreshedBattery
                    )
                }
            }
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
            val updatedDraft = if (kind.glanceTarget == com.example.data.GlanceTarget.CLOCK) {
                current.settings.copy(activeClockKind = kind)
            } else {
                current.settings
            }
            current.copy(
                editingWidget = kind,
                draftSettings = updatedDraft,
                battery = repository.readBatterySnapshot()
            )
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
                    activeClockKind = if (editing != null && editing.glanceTarget == com.example.data.GlanceTarget.CLOCK) {
                        editing
                    } else {
                        WidgetKind.CLOCK_BOLD
                    }
                )
            )
        }
    }

    fun saveAndApplyDraft() {
        val toSave = _uiState.value.draftSettings
        viewModelScope.launch {
            repository.saveSettings(toSave)
            GlanceWidgetUpdater.updateAllWidgets(getApplication())
            _uiState.update {
                it.copy(
                    settings = toSave,
                    statusMessage = "Saved & synced to Home Screen widgets"
                )
            }
        }
    }

    fun pinWidgetToHome(kind: WidgetKind) {
        val requested = GlanceWidgetUpdater.requestPinWidget(getApplication(), kind.glanceTarget)
        _uiState.update {
            it.copy(
                statusMessage = if (requested) {
                    "Widget placement requested on Home Screen"
                } else {
                    "Long-press your Home Screen → Widgets → Glassify to add"
                }
            )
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

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
