# Atölye Design System Improvements (Tarihsel Not)

> Bu belge eski klasör yapısına göre yazılmıştır. Güncel yapı için kök dizindeki
> `README.md` dosyasına bakın (`core/design`, `app`, `plugins/*`).



## 📊 Current State Analysis

### Identified Inconsistencies

| Area | Issue | Locations |
|------|-------|-----------|
| **Card Styles** | 5+ different card implementations | `AtolyeComponents.kt` (3), `PluginCard.kt` (1), each plugin (various) |
| **Button Styles** | Inconsistent shapes, colors, heights | `AtolyeShapes.ButtonShape` (16dp) vs custom, 48/50/56dp heights |
| **Typography** | 8+ different header sizes | 30sp, 44sp, 22sp, 17sp, 15sp, 14sp, 13sp, 11sp |
| **Color Usage** | Hardcoded plugin colors mixed with theme | `Color(0xFF00A8B5)` vs `MaterialTheme.colorScheme.primary` |
| **Spacing** | 10+ different padding/spacing values | 6, 8, 10, 12, 14, 16, 20, 22, 24dp |
| **Components** | Duplicated across plugins | `SettingsSection`, `SettingRow`, `SwitchCard`, `ChoiceCard`, `InfoCard`, `OnResume`, `ReliableWorkCard` |
| **Scaffold/TopAppBar** | Inconsistent title, actions, colors | Each plugin implements differently |
| **HexBackground** | Duplicated | `AtolyeComponents.kt` + `MainScreen.kt` |
| **Icon Buttons** | 3+ styles | `CircleActionButton`, `AtolyeIconButton`, raw `IconButton` |
| **Data Display** | Numbers don't use `AtolyeTypography.DataStyles` | Speed, timer, usage stats use regular text |

---

## 🎯 Unified Design System Proposal

### 1. Color Tokens (Single Source of Truth)

```kotlin
// atolye-design/src/main/kotlin/com/atolye/design/AtolyeColorTokens.kt
object AtolyeColorTokens {
    // Semantic aliases for plugin accent colors
    val PluginAccentSpeedMeter = Color(0xFF00A8B5)
    val PluginAccentKeepAwake = Color(0xFFF39220)
    val PluginAccentSesSecici = Color(0xFF5B5FAE)
    val PluginAccentUykucu = Color(0xFF294D70)
    val PluginAccentIzinYoneticisi = Color(0xFF203B56)
    val PluginAccentAutoScroll = Color(0xFF159764)
    
    // Semantic status colors
    val StatusRunning = Color(0xFF159764)
    val StatusStopped = Color(0xFFB33A3A)
    val StatusWarning = Color(0xFFF39220)
    val StatusInfo = Color(0xFF2B4C7E)
    
    // Surface variants for cards
    val CardSurfacePrimary = "surfaceContainer"      // Main cards
    val CardSurfaceSecondary = "surfaceContainerLow" // Settings sections
    val CardSurfaceHighlight = "primaryContainer"    // Running state cards
}
```

### 2. Unified Spacing Scale

```kotlin
// atolye-design/src/main/kotlin/com/atolye/design/AtolyeSpacing.kt
object AtolyeSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    
    // Semantic spacing
    val CardPadding = lg        // 16dp
    val CardGap = md            // 12dp
    val SectionGap = xl         // 20dp
    val ScreenPadding = lg      // 16dp
    val HeaderPadding = xxl     // 24dp
    val InsetSm = sm            // 8dp
    val InsetMd = md            // 12dp
}
```

### 3. Unified Typography Scale

```kotlin
// Extend AtolyeTypography.kt with semantic styles
object AtolyeTextStyles {
    // Screen titles
    val ScreenTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
        color = MaterialTheme.colorScheme.onBackground
    )
    
    // Section headers
    val SectionHeader = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = MaterialTheme.colorScheme.primary
    )
    
    // Card titles
    val CardTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = MaterialTheme.colorScheme.onSurface
    )
    
    // Body text
    val BodyLarge = AtolyeTypography.AtolyeTypography.bodyLarge
    val BodyMedium = AtolyeTypography.AtolyeTypography.bodyMedium
    val BodySmall = AtolyeTypography.AtolyeTypography.bodySmall
    
    // Caption/Description
    val Caption = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    
    // Data/Metrics (JetBrains Mono)
    val MetricLarge = AtolyeTypography.DataStyles.DisplayNumber
    val MetricMedium = AtolyeTypography.DataStyles.MetricNumber
    val MetricSmall = AtolyeTypography.DataStyles.DetailNumber
}
```

### 4. Unified Card System

```kotlin
// atolye-design/src/main/kotlin/com/atolye/design/AtolyeCards.kt
@Composable
fun AtolyeCard(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Primary,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) { ... }

enum class CardVariant {
    Primary,      // surfaceContainer, outline border, accent stripe
    Secondary,    // surfaceContainerLow, outline border, no stripe
    Highlight,    // primaryContainer, outline border, accent stripe
    Elevated,     // surface, shadow + outline border
    Outlined      // surface, outline border only
}
```

### 5. Unified Button System

```kotlin
// atolye-design/src/main/kotlin/com/atolye/design/AtolyeButtons.kt
@Composable
fun AtolyeButton(
    onClick: () -> Unit,
    variant: ButtonVariant = ButtonVariant.Primary,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) { ... }

enum class ButtonVariant {
    Primary,      // Primary background, 50dp height, ButtonShape
    Secondary,    // surfaceVariant background, 48dp height
    Outlined,     // Outline border, 48dp height
    Destructive,  // Error background, 50dp height
    IconOnly      // 44dp circle, surface background
}
```

### 6. Unified Scaffold Template

```kotlin
// atolye-design/src/main/kotlin/com/atolye/design/AtolyeScaffold.kt
@Composable
fun AtolyeScaffold(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) { ... }
```

---

## 🔧 Migration Plan

### Phase 1: Core Design System (atolye-design module)
1. Create `AtolyeColorTokens.kt` - semantic color aliases
2. Create `AtolyeSpacing.kt` - unified spacing scale
3. Create `AtolyeTextStyles.kt` - semantic typography
4. Create `AtolyeCards.kt` - unified card components
5. Create `AtolyeButtons.kt` - unified button components
6. Create `AtolyeScaffold.kt` - unified scaffold template
7. Create `AtolyeChips.kt` - unified FilterChip/Chip wrappers
7. Create `AtolyeSwitch.kt` - ensure single Switch wrapper
8. Move `HexBackground` to single location
9. Remove duplicate `AtolyeCard` from `PluginCard.kt`

### Phase 2: Host App (toolbox-host module)
1. Update `MainScreen.kt` to use `AtolyeScaffold`
2. Update `PluginCard.kt` to use new `AtolyeCard` variant
3. Update `PluginGrid.kt` spacing to use `AtolyeSpacing`
4. Update `PluginSettingsScreen.kt` to use unified components

### Phase 3: Plugins (each plugin module)
For each plugin (speedmeter, keepawake, uykucu, sessecici, izin-yoneticisi, auto-scroll):
1. Replace custom `SettingsSection`, `SettingRow`, `SwitchCard`, `ChoiceCard`, `InfoCard` with unified versions
2. Replace custom `ReliableWorkCard` with unified version
3. Replace custom `OnResume` with design system helper
4. Use `AtolyeScaffold` for main/settings screens
5. Use `AtolyeTextStyles.MetricLarge/Medium/Small` for data display
6. Use `AtolyeColorTokens.PluginAccent*` for accent colors
7. Use `AtolyeSpacing` for all padding/gaps
8. Remove duplicate `HexBackground` implementations

### Phase 4: Cleanup & Verification
1. Remove unused imports
2. Verify all themes work (Kagit, Gece, Bakir, Devre, Dynamic)
3. Test RTL support
4. Verify accessibility (content descriptions, touch targets)
5. Performance check (recomposition counts)

---

## 📋 Component Mapping Table

| Current Component | New Unified Component | Migration Priority |
|-------------------|----------------------|-------------------|
| `AtolyeCard` (3 variants) | `AtolyeCard(variant=...)` | HIGH |
| `PluginCard` accent stripe | `AtolyeCard(variant=Primary)` | HIGH |
| Plugin `Card` (settings) | `AtolyeCard(variant=Secondary)` | HIGH |
| `SpeedControlCard` | `AtolyeCard(variant=Highlight)` | HIGH |
| `SettingsSection` | `AtolyeSettingsSection` | HIGH |
| `SettingRow` | `AtolyeSettingRow` | HIGH |
| `OptionRow` | `AtolyeOptionRow` | HIGH |
| `SwitchCard` | `AtolyeSettingRow` with Switch | HIGH |
| `ChoiceCard` | `AtolyeChoiceCard` | HIGH |
| `InfoCard` | `AtolyeInfoCard` | HIGH |
| `ReliableWorkCard` | `AtolyeReliableWorkCard` | HIGH |
| `OnResume` | `AtolyeOnResume` | MEDIUM |
| `CircleActionButton` | `AtolyeButton(variant=IconOnly)` | MEDIUM |
| `AtolyeIconButton` | `AtolyeButton(variant=IconOnly)` | MEDIUM |
| Custom `TopAppBar` | `AtolyeScaffold` | HIGH |
| `HexBackground` (2x) | Single `AtolyeHexBackground` | MEDIUM |
| Speed/Timer numbers | `AtolyeTextStyles.Metric*` | HIGH |

---

## ✅ Acceptance Criteria

- [ ] Single source of truth for all design tokens
- [ ] Zero hardcoded colors in plugin UIs (use `AtolyeColorTokens`)
- [ ] Zero hardcoded spacing values (use `AtolyeSpacing`)
- [ ] All metric numbers use `AtolyeTextStyles.Metric*`
- [ ] All cards use `AtolyeCard` with variant
- [ ] All buttons use `AtolyeButton` with variant
- [ ] All screens use `AtolyeScaffold`
- [ ] All plugins share same `SettingsSection`, `SettingRow`, etc.
- [ ] `HexBackground` defined once, used everywhere
- [ ] All 5 themes render correctly
- [ ] No duplicate component implementations
- [ ] Build passes without warnings