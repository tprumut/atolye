package com.atolye.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeShapes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Atölye 2.0 — Birleşik Kart Sistemi
 * Tüm kart varyantları tek bileşenden yönetilir.
 */

enum class AtolyeCardVariant {
    /** Ana eklenti kartları: surfaceContainer, 1dp outline, sol accent şerit (5dp) */
    Primary,
    /** Ayar/ayar bölüm kartları: surfaceContainerLow, 1dp outline, şeritsiz */
    Secondary,
    /** Vurgu/Çalışma durumu kartları: primaryContainer, 1dp outline, sol accent şerit */
    Highlight,
    /** Yükseltilmiş kartlar: surface, gölge + 1dp outline */
    Elevated,
    /** Sadece çerçeveli: surface, 1dp outline, gölgesiz */
    Outlined,
    /** İçerik kartları: surfaceContainer, 1dp outline, tam dolgu */
    Content,
    /** Brutalist konseptte açık yüzeyli, ters kontrastlı vurgu kartı */
    Contrast,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AtolyeCard(
    modifier: Modifier = Modifier,
    variant: AtolyeCardVariant = AtolyeCardVariant.Primary,
    accent: Color? = null,
    elevation: androidx.compose.ui.unit.Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val themeType = LocalAtolyeThemeType.current
    val cardShape = when (themeType) {
        AtolyeThemeType.EDITORIAL, AtolyeThemeType.BRUTALIST -> RoundedCornerShape(6.dp)
        AtolyeThemeType.CYBER -> RoundedCornerShape(14.dp)
        AtolyeThemeType.RETRO_BRASS -> RoundedCornerShape(20.dp)
        else -> AtolyeShapes.CardShape
    }
    val effectiveAccent = accent ?: colors.primary

    // Varyant bazlı renkler
    val cardColors = when (variant) {
        AtolyeCardVariant.Primary ->
            Triple(colors.surfaceContainer, colors.outlineVariant, true) to if (themeType == AtolyeThemeType.RETRO_BRASS) 3.dp else 0.dp
        AtolyeCardVariant.Secondary ->
            Triple(colors.surfaceContainerLow, colors.outlineVariant, false) to 0.dp
        AtolyeCardVariant.Highlight ->
            Triple(colors.primaryContainer, colors.primary.copy(alpha = 0.3f), true) to 0.dp
        AtolyeCardVariant.Elevated ->
            Triple(colors.surface, colors.outlineVariant, false) to elevation.coerceAtLeast(4.dp)
        AtolyeCardVariant.Outlined ->
            Triple(colors.surface, colors.outline, false) to 0.dp
        AtolyeCardVariant.Content ->
            Triple(colors.surfaceContainer, colors.outlineVariant, false) to 0.dp
        AtolyeCardVariant.Contrast -> if (themeType == AtolyeThemeType.BRUTALIST) {
            Triple(colors.onBackground, colors.background, true) to 0.dp
        } else {
            Triple(colors.surfaceContainer, colors.outlineVariant, true) to 0.dp
        }
    }
    val (containerColor, borderColor, showAccentStripe) = cardColors.first
    val shadowElevation = cardColors.second

    // Accent şeridi animasyonu
    val accentColor by animateColorAsState(
        targetValue = if (showAccentStripe) effectiveAccent else containerColor,
        animationSpec = tween(180)
    )

    val clickableModifier = modifier
        .fillMaxWidth()
        .let { mod ->
            if (onClick != null) mod.clickable(onClick = onClick) else mod
        }
        .let { mod ->
            if (onLongClick != null) mod.combinedClickable(
                onClick = { onClick?.invoke() },
                onLongClick = { onLongClick?.invoke() }
            ) else mod
        }

    Card(
        modifier = clickableModifier,
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = if (variant == AtolyeCardVariant.Contrast && themeType == AtolyeThemeType.BRUTALIST) {
                colors.background
            } else {
                colors.onSurface
            }
        ),
        elevation = if (shadowElevation > 0.dp) {
            CardDefaults.cardElevation(defaultElevation = shadowElevation)
        } else {
            CardDefaults.cardElevation(defaultElevation = 0.dp)
        },
        border = androidx.compose.foundation.BorderStroke(
            width = if (themeType == AtolyeThemeType.BRUTALIST) 2.dp else 1.dp,
            color = if (themeType == AtolyeThemeType.CYBER && showAccentStripe) effectiveAccent.copy(alpha = 0.78f) else borderColor
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (showAccentStripe) {
                // Accent şeridi + içerik yan yana
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Sol dikey accent şeriti
                    Box(
                        modifier = Modifier
                            .width(if (themeType == AtolyeThemeType.BRUTALIST) 8.dp else 5.dp)
                            .fillMaxHeight()
                            .background(accentColor, RoundedCornerShape(
                                topStart = if (themeType == AtolyeThemeType.BRUTALIST || themeType == AtolyeThemeType.EDITORIAL) 0.dp else AtolyeShapes.CornerRadiusLarge,
                                bottomStart = if (themeType == AtolyeThemeType.BRUTALIST || themeType == AtolyeThemeType.EDITORIAL) 0.dp else AtolyeShapes.CornerRadiusLarge
                            ))
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(AtolyeSpacing.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                    ) {
                        content()
                    }
                }
            } else {
                // Şeritsiz - tam genişlik içerik
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AtolyeSpacing.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                ) {
                    content()
                }
            }
        }
    }
}

/** Basit içerik kartı (şeritsiz, sadece padding) */
@Composable
fun AtolyeContentCard(
    modifier: Modifier = Modifier,
    variant: AtolyeCardVariant = AtolyeCardVariant.Content,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val containerColor = when (variant) {
        AtolyeCardVariant.Content -> colors.surfaceContainer
        AtolyeCardVariant.Secondary -> colors.surfaceContainerLow
        AtolyeCardVariant.Primary -> colors.surfaceContainer
        AtolyeCardVariant.Highlight -> colors.primaryContainer
        AtolyeCardVariant.Contrast -> if (LocalAtolyeThemeType.current == AtolyeThemeType.BRUTALIST) colors.onBackground else colors.surfaceContainer
        else -> colors.surface
    }
    val borderColor = when (variant) {
        AtolyeCardVariant.Outlined -> colors.outline
        AtolyeCardVariant.Contrast -> colors.background
        else -> colors.outlineVariant
    }

    val cardShape = when (LocalAtolyeThemeType.current) {
        AtolyeThemeType.EDITORIAL, AtolyeThemeType.BRUTALIST -> RoundedCornerShape(6.dp)
        AtolyeThemeType.CYBER -> RoundedCornerShape(14.dp)
        AtolyeThemeType.RETRO_BRASS -> RoundedCornerShape(20.dp)
        else -> AtolyeShapes.CardShape
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor, shape = cardShape)
            .border(if (LocalAtolyeThemeType.current == AtolyeThemeType.BRUTALIST) 2.dp else 1.dp, borderColor, shape = cardShape),
        contentAlignment = Alignment.TopStart,
        content = content
    )
}

/** Ayar bölümü kartı (başlık + ayırıcı + içerik) */
@Composable
fun AtolyeSettingsCard(
    modifier: Modifier = Modifier,
    title: String,
    titleColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    AtolyeCard(
        modifier = modifier,
        variant = AtolyeCardVariant.Secondary
    ) {
        Text(
            text = title,
            style = AtolyeTextStyles.SectionHeader()
        )
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AtolyeSpacing.InsetXs),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        content()
    }
}

/** Bilgi kartı (ikon + başlık + metin) */
@Composable
internal fun AtolyeInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    variant: AtolyeCardVariant = AtolyeCardVariant.Secondary
) {
    val effectiveIcon = icon ?: Icons.Default.Info
    AtolyeCard(
        modifier = modifier,
        variant = variant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = effectiveIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = AtolyeTextStyles.CaptionBold()
                )
                Text(
                    text = text,
                    style = AtolyeTextStyles.Caption()
                )
            }
        }
    }
}

/** Güvenilir çalışma kartı (Batary optimizasyonu) - string parametreleri alacak şekilde */
@Composable
fun AtolyeReliableWorkCard(
    modifier: Modifier = Modifier,
    isIgnoring: Boolean,
    onOpenBatterySettings: () -> Unit,
    onOpenAppLaunch: () -> Unit,
    sectionTitle: String,
    batteryStatusPrefix: String,
    batteryOptGranted: String,
    batteryOptNotGranted: String,
    openBatterySettingsText: String,
    openAppLaunchText: String,
    batteryStatusText: String? = null,
    appLaunchText: String? = null
) {
    AtolyeSettingsCard(
        modifier = modifier,
        title = sectionTitle
    ) {
        val statusText = batteryStatusText ?: "$batteryStatusPrefix: " +
            if (isIgnoring) batteryOptGranted
            else batteryOptNotGranted

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (isIgnoring) AtolyeColorTokens.StatusRunning else AtolyeColorTokens.StatusStopped
            )
        )
        OutlinedButton(
            onClick = onOpenBatterySettings,
            modifier = Modifier.fillMaxWidth(),
            shape = AtolyeShapes.ButtonShape
        ) {
            Text(appLaunchText ?: openBatterySettingsText)
        }
        OutlinedButton(
            onClick = onOpenAppLaunch,
            modifier = Modifier.fillMaxWidth(),
            shape = AtolyeShapes.ButtonShape
        ) {
            Text(appLaunchText ?: openAppLaunchText)
        }
    }
}
