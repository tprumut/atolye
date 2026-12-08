package com.atolye.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Atölye 2.0 — Renk Paleti (Paper / Minimal Workshop)
 * Merkezi tasarım tokenları; Kağıt referans temadır.
 */

// ============================================================================
// KAĞIT TEMA (Varsayılan - Light, referans)
// ============================================================================
object KagitColors {
    val Background = Color(0xFFF7F0E5)
    val Surface = Color(0xFFFFFAF2)
    val SurfaceContainer = Color(0xFFFDF6EC)
    val SurfaceVariant = Color(0xFFF3EBDD)
    val Outline = Color(0xFFE8D7C3)
    val OutlineVariant = Color(0xFFE8D7C3)

    val OnBackground = Color(0xFF20364D)
    val OnSurface = Color(0xFF20364D)
    val OnSurfaceVariant = Color(0xFF77736B)
    val InverseOnSurface = Color(0xFFFFFAF2)

    val Primary = Color(0xFF203B56)
    val PrimaryContainer = Color(0xFFDCE6F2)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFF20364D)

    val Secondary = Color(0xFF294D70)
    val SecondaryContainer = Color(0xFFE3EBF5)
    val OnSecondary = Color(0xFFFFFFFF)
    val OnSecondaryContainer = Color(0xFF20364D)

    val Tertiary = Color(0xFFF39220)
    val TertiaryContainer = Color(0xFFFFE8CC)
    val OnTertiary = Color(0xFFFFFFFF)
    val OnTertiaryContainer = Color(0xFF5A3200)

    val Error = Color(0xFFB33A3A)
    val ErrorContainer = Color(0xFFFBE9E9)
    val OnError = Color(0xFFFFFFFF)
    val OnErrorContainer = Color(0xFF6B1A1A)

    val Success = Color(0xFF159764)
    val SuccessContainer = Color(0xFFE3F6EE)
    val OnSuccess = Color(0xFFFFFFFF)

    val Shadow = Color(0x1A20364D)
    val Scrim = Color(0x7F000000)

    val PluginSpeedMeter = Color(0xFF007B8A)
    val PluginSpeedMeterContainer = Color(0xFFE0F2F4)
    val PluginKeepAwake = Color(0xFFF39220)
    val PluginKeepAwakeContainer = Color(0xFFFFE8CC)
    val PluginSesSecici = Color(0xFF5B5FAE)
    val PluginSesSeciciContainer = Color(0xFFE8E9F7)
    val PluginUykucu = Color(0xFF294D70)
    val PluginUykucuContainer = Color(0xFFE3EBF5)
}

// ============================================================================
// GECE ATÖLYESİ TEMA (Dark)
// ============================================================================
object GeceAtolyesiColors {
    val Background = Color(0xFF171A1D)
    val Surface = Color(0xFF20252A)
    val SurfaceContainer = Color(0xFF262C32)
    val SurfaceVariant = Color(0xFF2E353C)
    val Outline = Color(0xFF4A525C)
    val OutlineVariant = Color(0xFF3C444D)

    val OnBackground = Color(0xFFECE7DE)
    val OnSurface = Color(0xFFECE7DE)
    val OnSurfaceVariant = Color(0xFFB3ADA2)
    val InverseOnSurface = Color(0xFF171A1D)

    val Primary = Color(0xFFB7D0F3)
    val PrimaryContainer = Color(0xFF203B56)
    val OnPrimary = Color(0xFF0E1C2D)
    val OnPrimaryContainer = Color(0xFFDCE6F2)

    val Secondary = Color(0xFF9FB8D8)
    val SecondaryContainer = Color(0xFF294D70)
    val OnSecondary = Color(0xFF0E1C2D)
    val OnSecondaryContainer = Color(0xFFE3EBF5)

    val Tertiary = Color(0xFFFFB45E)
    val TertiaryContainer = Color(0xFF5A3200)
    val OnTertiary = Color(0xFF2E1800)
    val OnTertiaryContainer = Color(0xFFFFE8CC)

    val Error = Color(0xFFFFB4AB)
    val ErrorContainer = Color(0xFF6B1A1A)
    val OnError = Color(0xFF3D0A0A)
    val OnErrorContainer = Color(0xFFFBE9E9)

    val Success = Color(0xFF6FD3A3)
    val SuccessContainer = Color(0xFF0F4D35)
    val OnSuccess = Color(0xFF06281B)

    val Shadow = Color(0x33000000)
    val Scrim = Color(0xBF000000)

    val PluginSpeedMeter = Color(0xFF4A9BA8)
    val PluginSpeedMeterContainer = Color(0xFF1A3A3F)
    val PluginKeepAwake = Color(0xFFFFB45E)
    val PluginKeepAwakeContainer = Color(0xFF5A3200)
    val PluginSesSecici = Color(0xFFB8B9F2)
    val PluginSesSeciciContainer = Color(0xFF34386B)
    val PluginUykucu = Color(0xFF9FB8D8)
    val PluginUykucuContainer = Color(0xFF294D70)
}

// ============================================================================
// BAKIR TEMA (Copper)
// ============================================================================
object BakirColors {
    val Background = Color(0xFF2B1E19)
    val Surface = Color(0xFF382720)
    val SurfaceContainer = Color(0xFF433028)
    val SurfaceVariant = Color(0xFF523B31)
    val Outline = Color(0xFFC98A4A)
    val OutlineVariant = Color(0xFF8F5E33)

    val OnBackground = Color(0xFFF6E8DC)
    val OnSurface = Color(0xFFF6E8DC)
    val OnSurfaceVariant = Color(0xFFD8B894)
    val InverseOnSurface = Color(0xFF2B1E19)

    val Primary = Color(0xFFF39220)
    val PrimaryContainer = Color(0xFF6A3510)
    val OnPrimary = Color(0xFF2D1305)
    val OnPrimaryContainer = Color(0xFFFFE8CC)

    val Secondary = Color(0xFFD9A66A)
    val SecondaryContainer = Color(0xFF5A3820)
    val OnSecondary = Color(0xFF2D180A)
    val OnSecondaryContainer = Color(0xFFF6E0C8)

    val Tertiary = Color(0xFF86B892)
    val TertiaryContainer = Color(0xFF234631)
    val OnTertiary = Color(0xFF0E2416)
    val OnTertiaryContainer = Color(0xFFD7F0DD)

    val Error = Color(0xFFFFB4AB)
    val ErrorContainer = Color(0xFF6B1A1A)
    val OnError = Color(0xFF3D0A0A)
    val OnErrorContainer = Color(0xFFFBE9E9)

    val Success = Color(0xFF86D0A5)
    val SuccessContainer = Color(0xFF1F4D34)
    val OnSuccess = Color(0xFF082317)

    val Shadow = Color(0x33000000)
    val Scrim = Color(0xBF000000)

    val PluginSpeedMeter = Color(0xFF4A9BA8)
    val PluginSpeedMeterContainer = Color(0xFF1A3A3F)
    val PluginKeepAwake = Color(0xFFF39220)
    val PluginKeepAwakeContainer = Color(0xFF6A3510)
    val PluginSesSecici = Color(0xFFC9B3FF)
    val PluginSesSeciciContainer = Color(0xFF3E2E66)
    val PluginUykucu = Color(0xFF9FB8D8)
    val PluginUykucuContainer = Color(0xFF294D70)
}

// ============================================================================
// DEVRE KARTI TEMA (High Contrast)
// ============================================================================
object DevreKartiColors {
    val Background = Color(0xFF071807)
    val Surface = Color(0xFF0D240D)
    val SurfaceContainer = Color(0xFF102E10)
    val SurfaceVariant = Color(0xFF153A15)
    val Outline = Color(0xFF00E676)
    val OutlineVariant = Color(0xFF00B85C)

    val OnBackground = Color(0xFFD6FFD6)
    val OnSurface = Color(0xFFD6FFD6)
    val OnSurfaceVariant = Color(0xFF8FE68F)
    val InverseOnSurface = Color(0xFF071807)

    val Primary = Color(0xFF00E676)
    val PrimaryContainer = Color(0xFF003D1F)
    val OnPrimary = Color(0xFF001A0C)
    val OnPrimaryContainer = Color(0xFFD6FFD6)

    val Secondary = Color(0xFF4DD0FF)
    val SecondaryContainer = Color(0xFF003B4D)
    val OnSecondary = Color(0xFF00141A)
    val OnSecondaryContainer = Color(0xFFD6F6FF)

    val Tertiary = Color(0xFFFFC857)
    val TertiaryContainer = Color(0xFF4D3600)
    val OnTertiary = Color(0xFF1A1200)
    val OnTertiaryContainer = Color(0xFFFFE8B3)

    val Error = Color(0xFFFF6B6B)
    val ErrorContainer = Color(0xFF4D1010)
    val OnError = Color(0xFFFFFFFF)
    val OnErrorContainer = Color(0xFFFFD6D6)

    val Success = Color(0xFF00E676)
    val SuccessContainer = Color(0xFF003D1F)
    val OnSuccess = Color(0xFF001A0C)

    val Shadow = Color(0x3300E676)
    val Scrim = Color(0xBF000000)

    val PluginSpeedMeter = Color(0xFF2DB8A8)
    val PluginSpeedMeterContainer = Color(0xFF0D3A3D)
    val PluginKeepAwake = Color(0xFFFFC857)
    val PluginKeepAwakeContainer = Color(0xFF4D3600)
    val PluginSesSecici = Color(0xFFB388FF)
    val PluginSesSeciciContainer = Color(0xFF2E1A66)
    val PluginUykucu = Color(0xFF4DD0FF)
    val PluginUykucuContainer = Color(0xFF003B4D)
}

enum class AtolyeThemeType {
    EDITORIAL,
    CYBER,
    RETRO_BRASS,
    BRUTALIST;

    /** Tema seçicide gösterilen, başında sayı olmayan yeni ad. */
    val displayName: String
        get() = when (this) {
            EDITORIAL -> "Mavi Tezgâh"
            CYBER -> "Neon Tezgâh"
            RETRO_BRASS -> "Pirinç Tezgâh"
            BRUTALIST -> "Turuncu Tezgâh"
        }

    companion object {
        /** Ana tema: Brutalist Turuncu. */
        val default: AtolyeThemeType = BRUTALIST

        /** Seçicide gösterilecek dört tema; ana tema başta. */
        val selectable: List<AtolyeThemeType> = listOf(BRUTALIST, EDITORIAL, CYBER, RETRO_BRASS)

        /** Eski sürümlerde kayıtlı tema adlarını yeni dört temaya taşır. */
        fun fromStored(value: String?): AtolyeThemeType = when (value) {
            EDITORIAL.name -> EDITORIAL
            CYBER.name -> CYBER
            RETRO_BRASS.name -> RETRO_BRASS
            BRUTALIST.name -> BRUTALIST
            "KAGIT" -> EDITORIAL
            "GECE_ATOLYESI" -> CYBER
            "BAKIR" -> RETRO_BRASS
            "DEVRE_KARTI" -> CYBER
            "DYNAMIC" -> BRUTALIST
            else -> default
        }
    }
}

/** These four themes share the same workbench layout; only their palettes differ. */
val AtolyeThemeType.usesWorkbenchDesign: Boolean
    get() = this in setOf(
        AtolyeThemeType.EDITORIAL,
        AtolyeThemeType.CYBER,
        AtolyeThemeType.RETRO_BRASS,
        AtolyeThemeType.BRUTALIST
    )

@Composable
fun rememberAtolyeColors(themeType: AtolyeThemeType = AtolyeThemeType.default, dynamicColors: android.content.res.Resources.Theme? = null): AtolyeColorScheme {
    return when (themeType) {
        AtolyeThemeType.EDITORIAL -> EditorialColorScheme()
        AtolyeThemeType.CYBER -> CyberColorScheme()
        AtolyeThemeType.RETRO_BRASS -> RetroBrassColorScheme()
        AtolyeThemeType.BRUTALIST -> BrutalistColorScheme()
    }
}

interface AtolyeColorScheme {
    val background: Color
    val surface: Color
    val surfaceContainer: Color
    val surfaceVariant: Color
    val outline: Color
    val outlineVariant: Color
    val onBackground: Color
    val onSurface: Color
    val onSurfaceVariant: Color
    val inverseOnSurface: Color
    val primary: Color
    val primaryContainer: Color
    val onPrimary: Color
    val onPrimaryContainer: Color
    val secondary: Color
    val secondaryContainer: Color
    val onSecondary: Color
    val onSecondaryContainer: Color
    val tertiary: Color
    val tertiaryContainer: Color
    val onTertiary: Color
    val onTertiaryContainer: Color
    val error: Color
    val errorContainer: Color
    val onError: Color
    val onErrorContainer: Color
    val success: Color
    val successContainer: Color
    val onSuccess: Color
    val pluginSpeedMeter: Color
    val pluginSpeedMeterContainer: Color
    val pluginKeepAwake: Color
    val pluginKeepAwakeContainer: Color
    val pluginSesSecici: Color
    val pluginSesSeciciContainer: Color
    val pluginUykucu: Color
    val pluginUykucuContainer: Color
}

class KagitColorScheme : AtolyeColorScheme {
    override val background = KagitColors.Background
    override val surface = KagitColors.Surface
    override val surfaceContainer = KagitColors.SurfaceContainer
    override val surfaceVariant = KagitColors.SurfaceVariant
    override val outline = KagitColors.Outline
    override val outlineVariant = KagitColors.OutlineVariant
    override val onBackground = KagitColors.OnBackground
    override val onSurface = KagitColors.OnSurface
    override val onSurfaceVariant = KagitColors.OnSurfaceVariant
    override val inverseOnSurface = KagitColors.InverseOnSurface
    override val primary = KagitColors.Primary
    override val primaryContainer = KagitColors.PrimaryContainer
    override val onPrimary = KagitColors.OnPrimary
    override val onPrimaryContainer = KagitColors.OnPrimaryContainer
    override val secondary = KagitColors.Secondary
    override val secondaryContainer = KagitColors.SecondaryContainer
    override val onSecondary = KagitColors.OnSecondary
    override val onSecondaryContainer = KagitColors.OnSecondaryContainer
    override val tertiary = KagitColors.Tertiary
    override val tertiaryContainer = KagitColors.TertiaryContainer
    override val onTertiary = KagitColors.OnTertiary
    override val onTertiaryContainer = KagitColors.OnTertiaryContainer
    override val error = KagitColors.Error
    override val errorContainer = KagitColors.ErrorContainer
    override val onError = KagitColors.OnError
    override val onErrorContainer = KagitColors.OnErrorContainer
    override val success = KagitColors.Success
    override val successContainer = KagitColors.SuccessContainer
    override val onSuccess = KagitColors.OnSuccess
    override val pluginSpeedMeter = KagitColors.PluginSpeedMeter
    override val pluginSpeedMeterContainer = KagitColors.PluginSpeedMeterContainer
    override val pluginKeepAwake = KagitColors.PluginKeepAwake
    override val pluginKeepAwakeContainer = KagitColors.PluginKeepAwakeContainer
    override val pluginSesSecici = KagitColors.PluginSesSecici
    override val pluginSesSeciciContainer = KagitColors.PluginSesSeciciContainer
    override val pluginUykucu = KagitColors.PluginUykucu
    override val pluginUykucuContainer = KagitColors.PluginUykucuContainer
}

class GeceAtolyesiColorScheme : AtolyeColorScheme {
    override val background = GeceAtolyesiColors.Background
    override val surface = GeceAtolyesiColors.Surface
    override val surfaceContainer = GeceAtolyesiColors.SurfaceContainer
    override val surfaceVariant = GeceAtolyesiColors.SurfaceVariant
    override val outline = GeceAtolyesiColors.Outline
    override val outlineVariant = GeceAtolyesiColors.OutlineVariant
    override val onBackground = GeceAtolyesiColors.OnBackground
    override val onSurface = GeceAtolyesiColors.OnSurface
    override val onSurfaceVariant = GeceAtolyesiColors.OnSurfaceVariant
    override val inverseOnSurface = GeceAtolyesiColors.InverseOnSurface
    override val primary = GeceAtolyesiColors.Primary
    override val primaryContainer = GeceAtolyesiColors.PrimaryContainer
    override val onPrimary = GeceAtolyesiColors.OnPrimary
    override val onPrimaryContainer = GeceAtolyesiColors.OnPrimaryContainer
    override val secondary = GeceAtolyesiColors.Secondary
    override val secondaryContainer = GeceAtolyesiColors.SecondaryContainer
    override val onSecondary = GeceAtolyesiColors.OnSecondary
    override val onSecondaryContainer = GeceAtolyesiColors.OnSecondaryContainer
    override val tertiary = GeceAtolyesiColors.Tertiary
    override val tertiaryContainer = GeceAtolyesiColors.TertiaryContainer
    override val onTertiary = GeceAtolyesiColors.OnTertiary
    override val onTertiaryContainer = GeceAtolyesiColors.OnTertiaryContainer
    override val error = GeceAtolyesiColors.Error
    override val errorContainer = GeceAtolyesiColors.ErrorContainer
    override val onError = GeceAtolyesiColors.OnError
    override val onErrorContainer = GeceAtolyesiColors.OnErrorContainer
    override val success = GeceAtolyesiColors.Success
    override val successContainer = GeceAtolyesiColors.SuccessContainer
    override val onSuccess = GeceAtolyesiColors.OnSuccess
    override val pluginSpeedMeter = GeceAtolyesiColors.PluginSpeedMeter
    override val pluginSpeedMeterContainer = GeceAtolyesiColors.PluginSpeedMeterContainer
    override val pluginKeepAwake = GeceAtolyesiColors.PluginKeepAwake
    override val pluginKeepAwakeContainer = GeceAtolyesiColors.PluginKeepAwakeContainer
    override val pluginSesSecici = GeceAtolyesiColors.PluginSesSecici
    override val pluginSesSeciciContainer = GeceAtolyesiColors.PluginSesSeciciContainer
    override val pluginUykucu = GeceAtolyesiColors.PluginUykucu
    override val pluginUykucuContainer = GeceAtolyesiColors.PluginUykucuContainer
}

class BakirColorScheme : AtolyeColorScheme {
    override val background = BakirColors.Background
    override val surface = BakirColors.Surface
    override val surfaceContainer = BakirColors.SurfaceContainer
    override val surfaceVariant = BakirColors.SurfaceVariant
    override val outline = BakirColors.Outline
    override val outlineVariant = BakirColors.OutlineVariant
    override val onBackground = BakirColors.OnBackground
    override val onSurface = BakirColors.OnSurface
    override val onSurfaceVariant = BakirColors.OnSurfaceVariant
    override val inverseOnSurface = BakirColors.InverseOnSurface
    override val primary = BakirColors.Primary
    override val primaryContainer = BakirColors.PrimaryContainer
    override val onPrimary = BakirColors.OnPrimary
    override val onPrimaryContainer = BakirColors.OnPrimaryContainer
    override val secondary = BakirColors.Secondary
    override val secondaryContainer = BakirColors.SecondaryContainer
    override val onSecondary = BakirColors.OnSecondary
    override val onSecondaryContainer = BakirColors.OnSecondaryContainer
    override val tertiary = BakirColors.Tertiary
    override val tertiaryContainer = BakirColors.TertiaryContainer
    override val onTertiary = BakirColors.OnTertiary
    override val onTertiaryContainer = BakirColors.OnTertiaryContainer
    override val error = BakirColors.Error
    override val errorContainer = BakirColors.ErrorContainer
    override val onError = BakirColors.OnError
    override val onErrorContainer = BakirColors.OnErrorContainer
    override val success = BakirColors.Success
    override val successContainer = BakirColors.SuccessContainer
    override val onSuccess = BakirColors.OnSuccess
    override val pluginSpeedMeter = BakirColors.PluginSpeedMeter
    override val pluginSpeedMeterContainer = BakirColors.PluginSpeedMeterContainer
    override val pluginKeepAwake = BakirColors.PluginKeepAwake
    override val pluginKeepAwakeContainer = BakirColors.PluginKeepAwakeContainer
    override val pluginSesSecici = BakirColors.PluginSesSecici
    override val pluginSesSeciciContainer = BakirColors.PluginSesSeciciContainer
    override val pluginUykucu = BakirColors.PluginUykucu
    override val pluginUykucuContainer = BakirColors.PluginUykucuContainer
}

class DevreKartiColorScheme : AtolyeColorScheme {
    override val background = DevreKartiColors.Background
    override val surface = DevreKartiColors.Surface
    override val surfaceContainer = DevreKartiColors.SurfaceContainer
    override val surfaceVariant = DevreKartiColors.SurfaceVariant
    override val outline = DevreKartiColors.Outline
    override val outlineVariant = DevreKartiColors.OutlineVariant
    override val onBackground = DevreKartiColors.OnBackground
    override val onSurface = DevreKartiColors.OnSurface
    override val onSurfaceVariant = DevreKartiColors.OnSurfaceVariant
    override val inverseOnSurface = DevreKartiColors.InverseOnSurface
    override val primary = DevreKartiColors.Primary
    override val primaryContainer = DevreKartiColors.PrimaryContainer
    override val onPrimary = DevreKartiColors.OnPrimary
    override val onPrimaryContainer = DevreKartiColors.OnPrimaryContainer
    override val secondary = DevreKartiColors.Secondary
    override val secondaryContainer = DevreKartiColors.SecondaryContainer
    override val onSecondary = DevreKartiColors.OnSecondary
    override val onSecondaryContainer = DevreKartiColors.OnSecondaryContainer
    override val tertiary = DevreKartiColors.Tertiary
    override val tertiaryContainer = DevreKartiColors.TertiaryContainer
    override val onTertiary = DevreKartiColors.OnTertiary
    override val onTertiaryContainer = DevreKartiColors.OnTertiaryContainer
    override val error = DevreKartiColors.Error
    override val errorContainer = DevreKartiColors.ErrorContainer
    override val onError = DevreKartiColors.OnError
    override val onErrorContainer = DevreKartiColors.OnErrorContainer
    override val success = DevreKartiColors.Success
    override val successContainer = DevreKartiColors.SuccessContainer
    override val onSuccess = DevreKartiColors.OnSuccess
    override val pluginSpeedMeter = DevreKartiColors.PluginSpeedMeter
    override val pluginSpeedMeterContainer = DevreKartiColors.PluginSpeedMeterContainer
    override val pluginKeepAwake = DevreKartiColors.PluginKeepAwake
    override val pluginKeepAwakeContainer = DevreKartiColors.PluginKeepAwakeContainer
    override val pluginSesSecici = DevreKartiColors.PluginSesSecici
    override val pluginSesSeciciContainer = DevreKartiColors.PluginSesSeciciContainer
    override val pluginUykucu = DevreKartiColors.PluginUykucu
    override val pluginUykucuContainer = DevreKartiColors.PluginUykucuContainer
}

class DynamicColorScheme(
    private val theme: android.content.res.Resources.Theme?
) : AtolyeColorScheme {
    private val fallback = KagitColorScheme()
    override val background = fallback.background
    override val surface = fallback.surface
    override val surfaceContainer = fallback.surfaceContainer
    override val surfaceVariant = fallback.surfaceVariant
    override val outline = fallback.outline
    override val outlineVariant = fallback.outlineVariant
    override val onBackground = fallback.onBackground
    override val onSurface = fallback.onSurface
    override val onSurfaceVariant = fallback.onSurfaceVariant
    override val inverseOnSurface = fallback.inverseOnSurface
    override val primary = fallback.primary
    override val primaryContainer = fallback.primaryContainer
    override val onPrimary = fallback.onPrimary
    override val onPrimaryContainer = fallback.onPrimaryContainer
    override val secondary = fallback.secondary
    override val secondaryContainer = fallback.secondaryContainer
    override val onSecondary = fallback.onSecondary
    override val onSecondaryContainer = fallback.onSecondaryContainer
    override val tertiary = fallback.tertiary
    override val tertiaryContainer = fallback.tertiaryContainer
    override val onTertiary = fallback.onTertiary
    override val onTertiaryContainer = fallback.onTertiaryContainer
    override val error = fallback.error
    override val errorContainer = fallback.errorContainer
    override val onError = fallback.onError
    override val onErrorContainer = fallback.onErrorContainer
    override val success = fallback.success
    override val successContainer = fallback.successContainer
    override val onSuccess = fallback.onSuccess
    override val pluginSpeedMeter = fallback.pluginSpeedMeter
    override val pluginSpeedMeterContainer = fallback.pluginSpeedMeterContainer
    override val pluginKeepAwake = fallback.pluginKeepAwake
    override val pluginKeepAwakeContainer = fallback.pluginKeepAwakeContainer
    override val pluginSesSecici = fallback.pluginSesSecici
    override val pluginSesSeciciContainer = fallback.pluginSesSeciciContainer
    override val pluginUykucu = fallback.pluginUykucu
    override val pluginUykucuContainer = fallback.pluginUykucuContainer
}


/** Yeni tasarım konseptleri: mevcut semantik paletten devralıp kendi kimlik renklerini tanımlar. */
private object ConceptColors {
    val EditorialBackground = Color(0xFFF5F6F8); val EditorialSurface = Color(0xFFFFFFFF); val EditorialContainer = Color(0xFFFFFFFF)
    val EditorialVariant = Color(0xFFEFF2F6); val EditorialOutline = Color(0xFFB9C2CD); val EditorialOutlineVariant = Color(0xFFD8DEE6)
    val EditorialInk = Color(0xFF141C2A); val EditorialMuted = Color(0xFF606B7A); val EditorialPrimary = Color(0xFF174EA6)
    val EditorialPrimaryContainer = Color(0xFFE2ECFF); val EditorialSecondary = Color(0xFF167A91); val EditorialTertiary = Color(0xFFE36F22)

    val CyberBackground = Color(0xFF080B17); val CyberSurface = Color(0xFF11182A); val CyberContainer = Color(0xFF151F34)
    val CyberVariant = Color(0xFF1C2941); val CyberOutline = Color(0xFF334764); val CyberOutlineVariant = Color(0xFF273750)
    val CyberInk = Color(0xFFF0F5FF); val CyberMuted = Color(0xFFAFBDD2); val CyberPrimary = Color(0xFF39E6D0)
    val CyberPrimaryContainer = Color(0xFF073C45); val CyberSecondary = Color(0xFFA789FF); val CyberTertiary = Color(0xFFFFB44F)

    val RetroBackground = Color(0xFFF1E7D2); val RetroSurface = Color(0xFFFFF8E9); val RetroContainer = Color(0xFFF9F0DE)
    val RetroVariant = Color(0xFFE9DCC2); val RetroOutline = Color(0xFFB59A6B); val RetroOutlineVariant = Color(0xFFD7C5A2)
    val RetroInk = Color(0xFF29251E); val RetroMuted = Color(0xFF6C6251); val RetroPrimary = Color(0xFF315A61)
    val RetroPrimaryContainer = Color(0xFFDCE9E5); val RetroSecondary = Color(0xFF8A673B); val RetroTertiary = Color(0xFFB56F2C)

    val BrutalBackground = Color(0xFF090909); val BrutalSurface = Color(0xFF101010); val BrutalContainer = Color(0xFF141414)
    val BrutalVariant = Color(0xFF1B1B1B); val BrutalOutline = Color(0xFF383838); val BrutalOutlineVariant = Color(0xFF292929)
    val BrutalInk = Color(0xFFF6F4EF); val BrutalMuted = Color(0xFFBBB8B1); val BrutalPrimary = Color(0xFFFF7900)
}

class EditorialColorScheme : AtolyeColorScheme by KagitColorScheme() {
    override val background = ConceptColors.EditorialBackground; override val surface = ConceptColors.EditorialSurface
    override val surfaceContainer = ConceptColors.EditorialContainer; override val surfaceVariant = ConceptColors.EditorialVariant
    override val outline = ConceptColors.EditorialOutline; override val outlineVariant = ConceptColors.EditorialOutlineVariant
    override val onBackground = ConceptColors.EditorialInk; override val onSurface = ConceptColors.EditorialInk; override val onSurfaceVariant = ConceptColors.EditorialMuted
    override val primary = ConceptColors.EditorialPrimary; override val primaryContainer = ConceptColors.EditorialPrimaryContainer
    override val onPrimary = Color.White; override val onPrimaryContainer = ConceptColors.EditorialInk
    override val secondary = ConceptColors.EditorialSecondary; override val tertiary = ConceptColors.EditorialTertiary
}

class CyberColorScheme : AtolyeColorScheme by GeceAtolyesiColorScheme() {
    override val background = ConceptColors.CyberBackground; override val surface = ConceptColors.CyberSurface
    override val surfaceContainer = ConceptColors.CyberContainer; override val surfaceVariant = ConceptColors.CyberVariant
    override val outline = ConceptColors.CyberOutline; override val outlineVariant = ConceptColors.CyberOutlineVariant
    override val onBackground = ConceptColors.CyberInk; override val onSurface = ConceptColors.CyberInk; override val onSurfaceVariant = ConceptColors.CyberMuted
    override val primary = ConceptColors.CyberPrimary; override val primaryContainer = ConceptColors.CyberPrimaryContainer
    override val onPrimary = Color(0xFF06151A); override val onPrimaryContainer = ConceptColors.CyberInk
    override val secondary = ConceptColors.CyberSecondary; override val tertiary = ConceptColors.CyberTertiary
    override val pluginSpeedMeter = Color(0xFF2DB8A8)
}

class RetroBrassColorScheme : AtolyeColorScheme by KagitColorScheme() {
    override val background = ConceptColors.RetroBackground; override val surface = ConceptColors.RetroSurface
    override val surfaceContainer = ConceptColors.RetroContainer; override val surfaceVariant = ConceptColors.RetroVariant
    override val outline = ConceptColors.RetroOutline; override val outlineVariant = ConceptColors.RetroOutlineVariant
    override val onBackground = ConceptColors.RetroInk; override val onSurface = ConceptColors.RetroInk; override val onSurfaceVariant = ConceptColors.RetroMuted
    override val primary = ConceptColors.RetroPrimary; override val primaryContainer = ConceptColors.RetroPrimaryContainer
    override val onPrimary = Color.White; override val onPrimaryContainer = ConceptColors.RetroInk
    override val secondary = ConceptColors.RetroSecondary; override val tertiary = ConceptColors.RetroTertiary
}

class BrutalistColorScheme : AtolyeColorScheme by GeceAtolyesiColorScheme() {
    override val background = ConceptColors.BrutalBackground; override val surface = ConceptColors.BrutalSurface
    override val surfaceContainer = ConceptColors.BrutalContainer; override val surfaceVariant = ConceptColors.BrutalVariant
    override val outline = ConceptColors.BrutalOutline; override val outlineVariant = ConceptColors.BrutalOutlineVariant
    override val onBackground = ConceptColors.BrutalInk; override val onSurface = ConceptColors.BrutalInk; override val onSurfaceVariant = ConceptColors.BrutalMuted
    override val primary = ConceptColors.BrutalPrimary; override val primaryContainer = ConceptColors.BrutalPrimary
    override val onPrimary = Color.Black; override val onPrimaryContainer = Color.Black
    override val secondary = Color(0xFF00C8D0); override val tertiary = Color(0xFFFFA24A)
    override val pluginKeepAwake = ConceptColors.BrutalPrimary
}
