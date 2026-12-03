package com.atolye.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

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
}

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
    val effectiveAccent = accent ?: colors.primary

    // Varyant bazlı renkler
    val (containerColor, borderColor, showAccentStripe, shadowElevation) = when (variant) {
        AtolyeCardVariant.Primary -> (
            colors.surfaceContainer,
            colors.outlineVariant,
            true,
            0.dp
        )
        AtolyeCardVariant.Secondary -> (
            colors.surfaceContainerLow,
            colors.outlineVariant,
            false,
            0.dp
        )
        AtolyeCardVariant.Highlight -> (
            colors.primaryContainer,
            colors.primary.copy(alpha = 0.3f),
            true,
            0.dp
        )
        AtolyeCardVariant.Elevated -> (
            colors.surface,
            colors.outlineVariant,
            false,
            elevation.coerceAtLeast(4.dp)
        )
        AtolyeCardVariant.Outlined -> (
            colors.surface,
            colors.outline,
            false,
            0.dp
        )
        AtolyeCardVariant.Content -> (
            colors.surfaceContainer,
            colors.outlineVariant,
            false,
            0.dp
        )
    }

    // Accent şeridi animasyonu
    val accentColor by animateColorAsState(
        targetValue = if (showAccentStripe) effectiveAccent else containerColor,
        animationSpec = tween(180)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick ?: {},
                onLongClick = onLongClick ?: {}
            ),
        shape = AtolyeShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            containerColor = containerColor
        ),
        elevation = if (shadowElevation > 0.dp) {
            CardDefaults.cardElevation(defaultElevation = shadowElevation)
        } else {
            CardDefaults.cardElevation(defaultElevation = 0.dp)
        },
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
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
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(accentColor, RoundedCornerShape(
                                topStart = AtolyeShapes.CornerRadiusLarge,
                                bottomStart = AtolyeShapes.CornerRadiusLarge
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
        else -> colors.surface
    }
    val borderColor = when (variant) {
        AtolyeCardVariant.Outlined -> colors.outline
        else -> colors.outlineVariant
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor, shape = AtolyeShapes.CardShape)
            .border(1.dp, borderColor, shape = AtolyeShapes.CardShape),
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
        androidx.compose.material3.HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = -AtolyeSpacing.CardPadding, top = AtolyeSpacing.InsetXs),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        content()
    }
}

/** Bilgi kartı (ikon + başlık + metin) */
@Composable
fun AtolyeInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    icon: @Composable () -> Unit = {
        androidx.compose.material.icons.Icons.Default.Info
    },
    iconTint: Color = MaterialTheme.colorScheme.primary,
    variant: AtolyeCardVariant = AtolyeCardVariant.Secondary
) {
    AtolyeCard(
        modifier = modifier,
        variant = variant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon(),
                contentDescription = null,
                tint = iconTint,
                modifier = androidx.compose.foundation.layout.size(18.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(AtolyeSpacing.IconTextGap))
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

/** Güvenilir çalışma kartı (Batary optimizasyonu) */
@Composable
fun AtolyeReliableWorkCard(
    modifier: Modifier = Modifier,
    isIgnoring: Boolean,
    onOpenBatterySettings: () -> Unit,
    onOpenAppLaunch: () -> Unit,
    batteryStatusText: String? = null,
    appLaunchText: String? = null
) {
    AtolyeSettingsCard(
        modifier = modifier,
        title = stringResource(com.atolye.host.R.string.reliable_section)
    ) {
        val statusText = batteryStatusText ?: "${stringResource(com.atolye.host.R.string.battery_opt_status)}: " +
            if (isIgnoring) stringResource(com.atolye.host.R.string.battery_opt_granted)
            else stringResource(com.atolye.host.R.string.battery_opt_not_granted)

        Text(
            text = statusText,
            style = AtolyeTextStyles.BodySmall().copy(
                color = if (isIgnoring) AtolyeColorTokens.StatusRunning else AtolyeColorTokens.StatusStopped
            )
        )
        androidx.compose.material3.OutlinedButton(
            onClick = onOpenBatterySettings,
            modifier = Modifier.fillMaxWidth(),
            shape = AtolyeShapes.ButtonShape
        ) {
            Text(appLaunchText ?: stringResource(com.atolye.host.R.string.open_battery_settings))
        }
        androidx.compose.material3.OutlinedButton(
            onClick = onOpenAppLaunch,
            modifier = Modifier.fillMaxWidth(),
            shape = AtolyeShapes.ButtonShape
        ) {
            Text(appLaunchText ?: stringResource(com.atolye.host.R.string.open_app_launch))
        }
    }
}