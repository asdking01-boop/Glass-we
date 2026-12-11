package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppTab
import com.example.data.GlassStyle
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassFloatingBarDark
import com.example.ui.theme.GlassFloatingBarLight
import com.example.ui.theme.WarmGoldBadge

/**
 * Core Glassmorphism surface with customizable frosted opacity, style (Light vs Dark),
 * corner radius, and signature 1dp diagonal specular light-reflection border.
 */
@Composable
fun GlassCardContainer(
    modifier: Modifier = Modifier,
    glassStyle: GlassStyle = GlassStyle.DARK,
    opacity: Float = 0.25f,
    cornerRadius: Dp = 24.dp,
    borderGlowIntensity: Float = 0.65f,
    isOnWallpaper: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clampedOpacity = opacity.coerceIn(0.10f, 0.60f)
    val normalizedOpacity = ((clampedOpacity - 0.10f) / 0.50f).coerceIn(0f, 1f)
    val glow = borderGlowIntensity.coerceIn(0.0f, 1.0f)

    val fillBrush = when (glassStyle) {
        GlassStyle.LIGHT -> {
            val effectiveAlpha = 0.30f + (0.40f * normalizedOpacity)
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (effectiveAlpha + 0.08f).coerceAtMost(0.82f)),
                    Color(0xFFE0E8F5).copy(alpha = (effectiveAlpha - 0.05f).coerceAtLeast(0.22f))
                ),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
        GlassStyle.DARK -> {
            if (isOnWallpaper) {
                val effectiveAlpha = 0.65f + (0.23f * normalizedOpacity)
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2A2C36).copy(alpha = (effectiveAlpha + 0.04f).coerceAtMost(0.92f)),
                        Color(0xFF1B1C22).copy(alpha = effectiveAlpha),
                        Color(0xFF121319).copy(alpha = (effectiveAlpha + 0.06f).coerceAtMost(0.94f))
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF242630).copy(alpha = 0.94f),
                        Color(0xFF1B1C22).copy(alpha = 0.96f),
                        Color(0xFF131419).copy(alpha = 0.98f)
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            }
        }
    }

    val specularBorder = Brush.linearGradient(
        colors = when (glassStyle) {
            GlassStyle.LIGHT -> listOf(
                Color.White.copy(alpha = (0.95f * glow).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.28f * glow).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.06f * glow).coerceIn(0f, 1f))
            )
            GlassStyle.DARK -> listOf(
                Color.White.copy(alpha = (0.58f * glow).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.18f * glow).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.05f * glow).coerceIn(0f, 1f))
            )
        },
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val borderStrokeWidth = (0.8f + (0.8f * glow)).dp

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush, shape)
            .then(
                if (glow > 0.01f) Modifier.border(BorderStroke(borderStrokeWidth, specularBorder), shape)
                else Modifier
            ),
        content = content
    )
}

/**
 * Matches the Glassify reference top header: circular frosted menu button on left,
 * wide-tracked GLASSIFY wordmark centered, circular theme/spark action on right.
 */
@Composable
fun GlassifyTopBar(
    isDarkAppTheme: Boolean,
    onMenuClick: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkAppTheme
    val circleFill = if (isDark) Color(0xFF16161B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f)
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.06f))
        } else {
            listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.04f))
        }
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val menuDesc = stringResource(R.string.cd_open_menu)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .background(circleFill)
                .border(1.dp, borderBrush, CircleShape)
                .clickable(onClick = onMenuClick)
                .testTag("menu_button")
                .semantics { contentDescription = menuDesc },
            contentAlignment = Alignment.Center
        ) {
            // Minimalist 2-line Glassify menu icon
            val strokeColor = MaterialTheme.colorScheme.onBackground
            Canvas(modifier = Modifier.size(18.dp)) {
                drawLine(
                    color = strokeColor,
                    start = Offset(2f, size.height * 0.36f),
                    end = Offset(size.width - 2f, size.height * 0.36f),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = strokeColor,
                    start = Offset(2f, size.height * 0.68f),
                    end = Offset(size.width * 0.66f, size.height * 0.68f),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
            }
        }

        Text(
            text = stringResource(R.string.brand_wordmark),
            style = MaterialTheme.typography.titleLarge.copy(
                letterSpacing = 5.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        val themeDesc = stringResource(R.string.cd_toggle_theme)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .background(circleFill)
                .border(1.dp, borderBrush, CircleShape)
                .clickable(onClick = onToggleTheme)
                .testTag("theme_toggle_button")
                .semantics { contentDescription = themeDesc },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = null,
                tint = WarmGoldBadge,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Horizontal glassmorphic pill filter bar matching the reference screenshots.
 */
@Composable
fun <T> GlassCategoryPillRow(
    items: List<T>,
    selectedItem: T,
    labelFor: (T) -> String,
    isDarkAppTheme: Boolean,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items) { item ->
            val selected = item == selectedItem
            val bgColor by animateColorAsState(
                targetValue = when {
                    selected && isDarkAppTheme -> Color(0xFF282932)
                    selected && !isDarkAppTheme -> Color(0xFF14151B)
                    isDarkAppTheme -> Color(0xFF121216)
                    else -> Color.White.copy(alpha = 0.85f)
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "pillBg"
            )
            val textColor by animateColorAsState(
                targetValue = when {
                    selected -> Color.White
                    isDarkAppTheme -> Color(0xFFD2D2DA)
                    else -> Color(0xFF2C2F38)
                },
                label = "pillText"
            )
            val borderBrush = Brush.linearGradient(
                colors = when {
                    selected -> listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.16f)
                    )
                    isDarkAppTheme -> listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.06f)
                    )
                    else -> listOf(
                        Color.Black.copy(alpha = 0.14f),
                        Color.Black.copy(alpha = 0.04f)
                    )
                }
            )
            val pillShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(pillShape)
                    .background(bgColor, pillShape)
                    .border(1.dp, borderBrush, pillShape)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 20.dp)
                    .testTag("category_pill_${labelFor(item).lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelFor(item),
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Floating frosted-glass pill bottom navigation bar matching Glassify screenshots,
 * with explicit navigationBarsPadding() so it never overlaps the gesture pill.
 */
@Composable
fun GlassFloatingBottomBar(
    selectedTab: AppTab,
    isDarkAppTheme: Boolean,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(36.dp)
    val barFill = if (isDarkAppTheme) GlassFloatingBarDark else GlassFloatingBarLight
    val barBorder = Brush.linearGradient(
        colors = if (isDarkAppTheme) {
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.18f)
            )
        } else {
            listOf(
                Color.Black.copy(alpha = 0.12f),
                Color.Black.copy(alpha = 0.04f),
                Color.Black.copy(alpha = 0.10f)
            )
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = barShape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.45f)
                )
                .clip(barShape)
                .border(1.dp, barBorder, barShape),
            color = barFill,
            shape = barShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val activePillBg = when {
                        isSelected && isDarkAppTheme -> Color.White.copy(alpha = 0.11f)
                        isSelected && !isDarkAppTheme -> ElectricBlue.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    }
                    val contentColor = when {
                        isSelected -> ElectricBlue
                        isDarkAppTheme -> Color(0xFFE5E5EA)
                        else -> Color(0xFF3A3D47)
                    }
                    val icon = when (tab) {
                        AppTab.WIDGETS -> if (isSelected) Icons.Rounded.Widgets else Icons.Outlined.Widgets
                        AppTab.ICONS -> if (isSelected) Icons.Rounded.GridView else Icons.Outlined.GridView
                        AppTab.THEMES -> if (isSelected) Icons.Rounded.Brush else Icons.Outlined.Brush
                        AppTab.WALLS -> if (isSelected) Icons.Rounded.Image else Icons.Outlined.Image
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(activePillBg)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (tab == AppTab.THEMES && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(ElectricBlue)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
