package com.atolye.design

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable

/**
 * Atölye 2.0 — Merkezi Tasarım Tokenları
 * Tüm renk, boşluk, tipografi ve şekil değerleri tek kaynaktan gelir.
 * Plugin'ler bu tokenları kullanır, hardcoded değer yazmaz.
 */

// ============================================================================
// RENK TOKENLARI (Semantik Alias'lar)
// ============================================================================

object AtolyeColorTokens {
    // --- Plugin Vurgu Renkleri (Her eklentinin kimlik rengi) ---
    val PluginAccentSpeedMeter = Color(0xFF00A8B5)   // Camgöbeği
    val PluginAccentKeepAwake = Color(0xFFF39220)    // Kehribar/Turuncu
    val PluginAccentSesSecici = Color(0xFF5B5FAE)    // Mor/Purple
    val PluginAccentUykucu = Color(0xFF294D70)       // Lacivert/Indigo
    val PluginAccentIzinYoneticisi = Color(0xFF203B56) // Koyu Lacivert
    val PluginAccentAutoScroll = Color(0xFF159764)   // Yeşil/Success

    // Plugin ID -> Accent Color mapping
    fun pluginAccent(pluginId: String): Color = when (pluginId) {
        "com.toolbox.plugin.speedmeter" -> PluginAccentSpeedMeter
        "com.toolbox.plugin.keepawake" -> PluginAccentKeepAwake
        "com.toolbox.plugin.sessecici" -> PluginAccentSesSecici
        "com.toolbox.plugin.uykucu" -> PluginAccentUykucu
        "com.toolbox.plugin.izin" -> PluginAccentIzinYoneticisi
        "com.toolbox.plugin.autoscroll" -> PluginAccentAutoScroll
        else -> PluginAccentIzinYoneticisi
    }

    fun pluginAccent(pluginId: String, themeType: AtolyeThemeType): Color = when (themeType) {
        AtolyeThemeType.EDITORIAL -> when (pluginId) {
            "com.toolbox.plugin.speedmeter" -> Color(0xFF174EA6)
            "com.toolbox.plugin.keepawake" -> Color(0xFFE36F22)
            "com.toolbox.plugin.sessecici" -> Color(0xFF167A91)
            else -> Color(0xFF174EA6)
        }
        AtolyeThemeType.CYBER -> when (pluginId) {
            "com.toolbox.plugin.speedmeter" -> Color(0xFF39E6D0)
            "com.toolbox.plugin.keepawake" -> Color(0xFFFFB44F)
            "com.toolbox.plugin.sessecici" -> Color(0xFFA789FF)
            else -> Color(0xFF66A8FF)
        }
        AtolyeThemeType.RETRO_BRASS -> when (pluginId) {
            "com.toolbox.plugin.speedmeter" -> Color(0xFF315A61)
            "com.toolbox.plugin.keepawake" -> Color(0xFFB56F2C)
            "com.toolbox.plugin.sessecici" -> Color(0xFF8A673B)
            else -> Color(0xFF526C63)
        }
        AtolyeThemeType.BRUTALIST -> when (pluginId) {
            "com.toolbox.plugin.keepawake" -> Color(0xFFFF7900)
            else -> Color(0xFFF1F0EC)
        }
        else -> pluginAccent(pluginId)
    }

    // --- Durum Renkleri (Semantik) ---
    val StatusRunning = Color(0xFF159764)   // Yeşil - çalışıyor
    val StatusStopped = Color(0xFFB33A3A)   // Kırmızı - durdu
    val StatusWarning = Color(0xFFF39220)   // Turuncu - uyarı
    val StatusInfo = Color(0xFF2B4C7E)      // Mavi - bilgi
    val StatusPending = Color(0xFF6B6657)   // Gri - bekliyor

    // --- Kart Yüzey Varyantları (Semantik) ---
    // Not: Gerçek renkler AtolyeColorScheme'den gelir, bunlar sadece isimlerdir
    const val CardSurfacePrimary = "surfaceContainer"       // Ana kartlar
    const val CardSurfaceSecondary = "surfaceContainerLow"  // Ayar bölümleri
    const val CardSurfaceHighlight = "primaryContainer"     // Vurgu/Çalışma kartları
    const val CardSurfaceNeutral = "surface"                // Nötr kartlar
}

// ============================================================================
// BOŞLUK (SPACING) TOKENLARI
// ============================================================================

object AtolyeSpacing {
    // Temel ölçek (4dp bazlı)
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp

    // Anlamsal boşluklar (bunları kullanın)
    val CardPadding = lg           // 16dp - Kart içi padding
    val CardGap = md               // 12dp - Kartlar arası dikey boşluk
    val CardHorizontalGap = md     // 12dp - Kartlar arası yatay boşluk
    val SectionGap = xl            // 20dp - Bölümler arası boşluk
    val SectionHeaderGap = md      // 12dp - Bölüm başlığı altı boşluk
    val ScreenPadding = lg         // 16dp - Ekran kenar boşluğu
    val ScreenHorizontalPadding = lg // 16dp - Ekran yatay padding
    val HeaderPadding = xxl        // 24dp - Üst başlık alanı padding
    val HeaderVerticalGap = sm     // 8dp - Başlık altındaki boşluk
    val InsetXs = xs               // 4dp - İç içe bileşenler
    val InsetSm = sm               // 8dp - Küçünk iç boşluk
    val InsetMd = md               // 12dp - Orta iç boşluk
    val InsetLg = lg               // 16dp - Büyük iç boşluk
    val DividerInset = xxl         // 24dp - Ayırıcı kenar boşluğu
    val ChipGap = sm               // 8dp - Chip'ler arası
    val IconTextGap = sm           // 8dp - İkon-metin arası
    val RowItemGap = sm            // 8dp - Row içi öğeler arası
}

// ============================================================================
// TİPOGRAFİ TOKENLARI (Anlamsal Stilller)
// ============================================================================

object AtolyeTextStyles {
    // Font aileleri (AtolyeTypography'den)
    val InterFontFamily: FontFamily
        @Composable get() = MaterialTheme.typography.bodyLarge.fontFamily!!
    val JetBrainsMonoFontFamily: FontFamily
        @Composable get() = AtolyeTypography.JetBrainsMonoFontFamily

    // --- Ekran Başlıkları ---
    @Composable
    fun ScreenTitle(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    @Composable
    fun ScreenSubtitle(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    // --- Bölüm Başlıkları ---
    @Composable
    fun SectionHeader(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = MaterialTheme.colorScheme.primary
    )

    @Composable
    fun SectionHeaderLarge(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    // --- Kart Başlıkları ---
    @Composable
    fun CardTitle(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = MaterialTheme.colorScheme.onSurface
    )

    @Composable
    fun CardSubtitle(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    // --- Gövde Metinleri ---
    @Composable
    fun BodyLarge(): TextStyle = MaterialTheme.typography.bodyLarge

    @Composable
    fun BodyMedium(): TextStyle = MaterialTheme.typography.bodyMedium

    @Composable
    fun BodySmall(): TextStyle = MaterialTheme.typography.bodySmall

    // --- Açıklama / Caption ---
    @Composable
    fun Caption(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    @Composable
    fun CaptionBold(): TextStyle = Caption().copy(fontWeight = FontWeight.Medium)

    @Composable
    fun Overline(): TextStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    // --- Etiket / Buton Metinleri ---
    @Composable
    fun LabelLarge(): TextStyle = MaterialTheme.typography.labelLarge

    @Composable
    fun LabelMedium(): TextStyle = MaterialTheme.typography.labelMedium

    @Composable
    fun LabelSmall(): TextStyle = MaterialTheme.typography.labelSmall

    // --- Veri / Metrik Sayıları (JetBrains Mono - Tabular) ---
    @Composable
    fun MetricDisplay(): TextStyle = AtolyeTypography.DataStyles.DisplayNumber.copy(
        color = MaterialTheme.colorScheme.onSurface
    )

    @Composable
    fun MetricLarge(): TextStyle = AtolyeTypography.DataStyles.MetricNumber.copy(
        color = MaterialTheme.colorScheme.onSurface
    )

    @Composable
    fun MetricMedium(): TextStyle = AtolyeTypography.DataStyles.MetricNumber.copy(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = MaterialTheme.colorScheme.onSurface
    )

    @Composable
    fun MetricSmall(): TextStyle = AtolyeTypography.DataStyles.DetailNumber.copy(
        color = MaterialTheme.colorScheme.onSurface
    )

    @Composable
    fun MetricTiny(): TextStyle = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum=1, cv02=1",
        color = MaterialTheme.colorScheme.onSurface
    )

    // --- Monospace Gövde (Kod, Log) ---
    @Composable
    fun MonoBody(): TextStyle = AtolyeTypography.DataStyles.MonoBody.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ============================================================================
// ŞEKİL TOKENLARI (Zaten AtolyeShapes'de var, referans için)
// ============================================================================

object AtolyeShapeTokens {
    // AtolyeShapes içinden erişilebilir:
    // CardShape = 22dp
    // ButtonShape = 16dp
    // ChipShape = 1000dp (full)
    // DialogShape = 24dp
}

// ============================================================================
// ANİMASYON TOKENLARI
// ============================================================================

object AtolyeAnimationTokens {
    val Fast = tween<Int>(120)
    val Normal = tween<Int>(180)
    val Slow = tween<Int>(280)
    val Spring = tween<Int>(280) // Using tween instead of spring due to type inference issues

    // Anlamsal animasyonlar
    val ColorChange = Normal
    val SizeChange = Normal
    val VisibilityChange = Fast
    val ReorderDrag = Fast
    val StateToggle = Normal
}