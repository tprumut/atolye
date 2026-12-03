package com.atolye.design

/**
 * Atölye Design System — Ana Export Noktası
 *
 * Kullanım:
 * import com.atolye.design.AtolyeDesignSystem.*
 *
 * Bu dosya tasarım sisteminin tüm public API'sini tek bir import ile sunar.
 */

// ============================================================================
// CORE THEME
// ============================================================================

// Theme & Color Scheme
export AtolyeTheme
export AtolyeThemeType
export AtolyeColorScheme
export rememberAtolyeThemeType
export rememberAtolyeColorScheme
export AtolyeThemeSelector
export AtolyeThemeStore
export AtolyeColors

// Typography
export AtolyeTypography
export InterFontFamily
export JetBrainsMonoFontFamily

// Shapes
export AtolyeShapes
export AtolyeShapeTokens

// ============================================================================
// DESIGN TOKENS
// ============================================================================

// Color Tokens
export AtolyeColorTokens

// Spacing Tokens
export AtolyeSpacing

// Text Styles
export AtolyeTextStyles

// Animation Tokens
export AtolyeAnimationTokens

// ============================================================================
// COMPONENTS
// ============================================================================

// Cards
export AtolyeCard
export AtolyeCardVariant
export AtolyeContentCard
export AtolyeSettingsCard
export AtolyeInfoCard
export AtolyeReliableWorkCard

// Buttons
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

// Settings Components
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

// Icons
export AtolyeAppLogo
export SpeedMeterPluginIcon
export KeepAwakePluginIcon
export SleepTimerPluginIcon
export AudioSelectorPluginIcon
export AtolyePluginIcon

// ============================================================================
// PLUGIN HELPERS
// ============================================================================

// Plugin theme wrapper (her plugin kendi Theme fonksiyonunu kullanabilir)
export com.toolbox.plugin.speedmeter.SpeedMeterTheme
export com.toolbox.plugin.keepawake.KeepAwakeTheme
export com.toolbox.plugin.autoscroll.AutoScrollTheme
export com.toolbox.plugin.uykucu.UykucuTheme
export com.toolbox.plugin.sessecici.SesSeciciTheme
export com.toolbox.plugin.izin.IzinTheme

// Plugin settings opener
export com.toolbox.plugin.speedmeter.openSpeedMeterSettings
export com.toolbox.plugin.keepawake.openKeepAwakeSettings
export com.toolbox.plugin.autoscroll.openAutoScrollSettings
export com.toolbox.plugin.uykucu.openUykucuSettings
export com.toolbox.plugin.sessecici.openSesSeciciSettings
export com.toolbox.plugin.izin.openIzinSettings