package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatterySnapshot
import com.example.data.StorageSnapshot
import com.example.data.WidgetCategory
import com.example.data.WidgetKind
import com.example.data.WidgetSettings
import com.example.ui.components.GlassCategoryPillRow
import com.example.ui.components.GlassWidgetPreview
import com.example.ui.theme.ElectricBlue
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun WidgetsGalleryScreen(
    selectedCategory: WidgetCategory,
    settings: WidgetSettings,
    nowTime: LocalTime,
    nowDate: LocalDate,
    battery: BatterySnapshot,
    storage: StorageSnapshot,
    onSelectCategory: (WidgetCategory) -> Unit,
    onSelectWidget: (WidgetKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredWidgets = remember(selectedCategory) {
        WidgetKind.entries.filter { selectedCategory in it.categories }
    }

    Column(modifier = modifier.fillMaxSize()) {
        GlassCategoryPillRow(
            items = WidgetCategory.entries,
            selectedItem = selectedCategory,
            labelFor = { it.label },
            isDarkAppTheme = settings.isDarkAppTheme,
            onSelect = onSelectCategory
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = 118.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(
                items = filteredWidgets,
                key = { it.name },
                span = { widget ->
                    GridItemSpan(if (widget.isWide) maxLineSpan else 1)
                }
            ) { widget ->
                WidgetGalleryTile(
                    kind = widget,
                    settings = settings,
                    nowTime = nowTime,
                    nowDate = nowDate,
                    battery = battery,
                    storage = storage,
                    onClick = { onSelectWidget(widget) }
                )
            }
        }
    }
}

@Composable
private fun WidgetGalleryTile(
    kind: WidgetKind,
    settings: WidgetSettings,
    nowTime: LocalTime,
    nowDate: LocalDate,
    battery: BatterySnapshot,
    storage: StorageSnapshot,
    onClick: () -> Unit
) {
    val cardModifier = when {
        kind == WidgetKind.DATE_BANNER -> Modifier
            .fillMaxWidth()
            .height(82.dp)
        kind.isCompactBanner -> Modifier
            .fillMaxWidth()
            .height(104.dp)
        kind.isWide -> Modifier
            .fillMaxWidth()
            .height(172.dp)
        else -> Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_card_${kind.name.lowercase()}")
    ) {
        Box(
            modifier = cardModifier
                .clip(RoundedCornerShape(settings.cornerRadiusDp.dp))
                .clickable(onClick = onClick)
        ) {
            GlassWidgetPreview(
                kind = kind,
                settings = settings,
                nowTime = nowTime,
                nowDate = nowDate,
                battery = battery,
                storage = storage,
                isOnWallpaper = false,
                modifier = Modifier.fillMaxSize()
            )

            if (kind.isNew) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ElectricBlue)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = kind.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
