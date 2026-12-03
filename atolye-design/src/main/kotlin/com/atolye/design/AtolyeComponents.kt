package com.atolye.design

import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Atölye 2.0 — Public API Exports
 * Tüm tasarım sistemi bileşenlerini tek noktadan export eder.
 * Eski bileşenler @Deprecated ile işaretlenmiştir.
 */

// ============================================================================
// RE-EXPORTS: Yeni Birleşik Bileşenler (KULLANIN)
// ============================================================================

// Token'lar
export AtolyeColorTokens
export AtolyeSpacing
export AtolyeTextStyles
export AtolyeShapeTokens
export AtolyeAnimationTokens

// Kartlar
export AtolyeCard
export AtolyeCardVariant
export AtolyeContentCard
export AtolyeSettingsCard
export AtolyeInfoCard
export AtolyeReliableWorkCard

// Butonlar
export AtolyeButton
export AtolyeButtonVariant
export AtolyeButtonPrimary
export AtolyeButtonOutlined
export AtolyeButtonDestructive
export AtolyeIconButton
export AtolyePowerButton
export AtolyeToggleButton

// Scaffold & Layout
export AtolyeScaffold
export AtolyeMainScaffold
export AtolyeSectionHeader
export AtolyeMainHeader
export AtolyeThemeSelectorDialog
export AtolyeHexBackground

// Ayar Bileşenleri
export AtolyeSettingRow
export AtolyeSwitchRow
export AtolyeOptionRow
export AtolyeChoiceChips
export AtolyeFilterChip
export AtolyeSettingsSection
export AtolyePermissionRow
export AtolyeStatusChip
export AtolyeStatusLine
export AtolyeChoiceCard
export AtolyeQuickSettingRow
export AtolyeCategoryLabel
export AtolyeOnResume

// ============================================================================
// DEPRECATED: Eski Bileşenler (YENİ KODDA KULLANMAYIN)
// ============================================================================

/**
 * @Deprecated("Use AtolyeCard with variant parameter instead", ReplaceWith("AtolyeCard(variant = AtolyeCardVariant.Primary, accent = accent, onClick = onClick, onLongClick = onLongClick) { content() }"))
 */
@Deprecated(
    message = "Use AtolyeCard with variant parameter instead",
    replaceWith = ReplaceWith("AtolyeCard(variant = AtolyeCardVariant.Primary, accent = accent, onClick = onClick, onLongClick = onLongClick) { content() }")
)
@Composable
fun AtolyeCard(
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    elevation: androidx.compose.ui.unit.Dp = 2.dp,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    // Implementation moved to AtolyeCards.kt - this is a shim
    AtolyeCard(
        modifier = modifier,
        variant = AtolyeCardVariant.Primary,
        accent = accent,
        onClick = onClick,
        onLongClick = onLongClick,
        content = content
    )
}

/**
 * @Deprecated("Use AtolyeIconButton from AtolyeButtons.kt", ReplaceWith("AtolyeIconButton(onClick, contentDescription, modifier, content)"))
 */
@Deprecated(
    message = "Use AtolyeIconButton from AtolyeButtons.kt",
    replaceWith = ReplaceWith("AtolyeIconButton(onClick, contentDescription, modifier, content)")
)
@Composable
fun AtolyeIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AtolyeIconButton(onClick, contentDescription, modifier, content)
}

/**
 * @Deprecated("Use AtolyeFilterChip from AtolyeSettings.kt", ReplaceWith("AtolyeFilterChip(selected, onClick, label, leadingIcon, modifier, accent)"))
 */
@Deprecated(
    message = "Use AtolyeFilterChip from AtolyeSettings.kt",
    replaceWith = ReplaceWith("AtolyeFilterChip(selected, onClick, label, leadingIcon, modifier, accent)")
)
@Composable
fun AtolyeFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    AtolyeFilterChip(selected, onClick, label, leadingIcon, modifier, accent)
}

/**
 * @Deprecated("Use AtolyeToggleButton from AtolyeButtons.kt", ReplaceWith("AtolyeToggleButton(checked, onCheckedChange, modifier, accent, enabled)"))
 */
@Deprecated(
    message = "Use AtolyeToggleButton from AtolyeButtons.kt",
    replaceWith = ReplaceWith("AtolyeToggleButton(checked, onCheckedChange, modifier, accent, enabled)")
)
@Composable
fun AtolyeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    AtolyeToggleButton(checked, onCheckedChange, modifier, accent)
}

/**
 * @Deprecated("Use AtolyeSectionHeader from AtolyeScaffold.kt", ReplaceWith("AtolyeSectionHeader(title, count, countLabel, modifier)"))
 */
@Deprecated(
    message = "Use AtolyeSectionHeader from AtolyeScaffold.kt",
    replaceWith = ReplaceWith("AtolyeSectionHeader(title, count, countLabel, modifier)")
)
@Composable
fun AtolyeSectionHeader(
    title: String,
    count: Int? = null,
    countLabel: Int? = null,
    modifier: Modifier = Modifier
) {
    AtolyeSectionHeader(title, count, countLabel, modifier)
}

/**
 * @Deprecated("Use AtolyeHexBackground from AtolyeScaffold.kt", ReplaceWith("AtolyeHexBackground(modifier, tint)"))
 */
@Deprecated(
    message = "Use AtolyeHexBackground from AtolyeScaffold.kt",
    replaceWith = ReplaceWith("AtolyeHexBackground(modifier, tint)")
)
@Composable
fun AtolyeHexBackground(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
) {
    AtolyeHexBackground(modifier, tint)
}

/**
 * @Deprecated("Use AtolyePowerButton from AtolyeButtons.kt", ReplaceWith("AtolyePowerButton(running, accent, contentDescription, onClick, modifier)"))
 */
@Deprecated(
    message = "Use AtolyePowerButton from AtolyeButtons.kt",
    replaceWith = ReplaceWith("AtolyePowerButton(running, accent, contentDescription, onClick, modifier)")
)
@Composable
fun AtolyePowerButton(
    running: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AtolyePowerButton(running, accent, contentDescription, onClick, modifier)
}

/**
 * @Deprecated("Use AtolyeStatusChip from AtolyeSettings.kt", ReplaceWith("AtolyeStatusChip(running, categoryLabel, modifier)"))
 */
@Deprecated(
    message = "Use AtolyeStatusChip from AtolyeSettings.kt",
    replaceWith = ReplaceWith("AtolyeStatusChip(running, categoryLabel, modifier)")
)
@Composable
fun AtolyeStatusChip(
    running: Boolean,
    categoryLabel: String,
    modifier: Modifier = Modifier
) {
    AtolyeStatusChip(running, categoryLabel, modifier)
}

// ============================================================================
// ICON RE-EXPORTS
// ============================================================================

// AtolyeIcons.kt'den export
export AtolyeAppLogo
export SpeedMeterPluginIcon
export KeepAwakePluginIcon
export SleepTimerPluginIcon
export AudioSelectorPluginIcon
export AtolyePluginIcon

// ============================================================================
// THEME RE-EXPORTS
// ============================================================================

export AtolyeTheme
export AtolyeThemeType
export AtolyeColorScheme
export rememberAtolyeThemeType
export rememberAtolyeColorScheme
export AtolyeThemeSelector
export AtolyeThemeStore