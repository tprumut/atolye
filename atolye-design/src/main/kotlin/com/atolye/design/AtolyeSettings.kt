package com.atolye.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Atölye 2.0 — Birleşik Ayar Bileşenleri
 * Tüm plugin ayar ekranları bu bileşenleri kullanır.
 */

// ============================================================================
// QUICK SETTING TYPE ENUM (Must be top-level)
// ============================================================================

enum class QuickSettingType { TOGGLE, CHOICE }

// ============================================================================
// AYAR SATIRI (Setting Row)
// ============================================================================

@Composable
fun AtolyeSettingRow(
    title: String,
    description: String? = null,
    trailing: @Composable () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = AtolyeTextStyles.BodyMedium())
            description?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = it, style = AtolyeTextStyles.Caption())
            }
        }
        Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
        trailing()
    }
}

// ============================================================================
// SWITCH SATIRI
// ============================================================================

@Composable
fun AtolyeSwitchRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    AtolyeSettingRow(
        title = title,
        description = description,
        enabled = enabled,
        modifier = modifier,
        trailing = {
            AtolyeToggleButton(
                checked = checked,
                onCheckedChange = onCheckedChange,
                accent = accent,
                enabled = enabled
            )
        }
    )
}

// ============================================================================
// SEÇENEK SATIRI (Radio / Single Choice)
// ============================================================================

@Composable
fun AtolyeOptionRow(
    title: String,
    description: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    warning: String? = null,
    icon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = AtolyeSpacing.InsetXs),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.let {
                Box(
                    modifier = Modifier.size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    it()
                }
                Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = AtolyeTextStyles.BodyMedium())
                description?.let {
                    Text(text = it, style = AtolyeTextStyles.Caption())
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        warning?.let {
            Text(
                text = it,
                style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning),
                modifier = Modifier.padding(start = 32.dp)
            )
        }
    }
}

// ============================================================================
// CHIP GRUBU (FilterChip - Multiple Choice)
// ============================================================================

@Composable
fun AtolyeChoiceChips(
    options: List<Pair<String, String>>, // (value, label)
    selected: String = "",
    onSelect: (String) -> Unit,
    accent: Color = MaterialTheme.colorScheme.primary,
    maxSelection: Int = 1,
    modifier: Modifier = Modifier,
    // Deprecated alias for compatibility
    selectedValue: String? = null
) {
    val effectiveSelected = selectedValue ?: selected
    val selectedList = remember { mutableStateListOf<String>().apply { add(effectiveSelected) } }

    // Simple wrapping layout: chunk options into rows of ~3 items each
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.ChipGap)) {
        val itemsPerRow = 3
        options.chunked(itemsPerRow).forEach { chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.ChipGap)
            ) {
                chunk.forEach { (value, label) ->
                    val isSelected = selectedList.contains(value)
                    AtolyeFilterChip(
                        selected = isSelected,
                        onClick = {
                            if (maxSelection == 1) {
                                selectedList.clear()
                                selectedList.add(value)
                                onSelect(value)
                            } else {
                                if (isSelected) {
                                    selectedList.remove(value)
                                } else if (selectedList.size < maxSelection) {
                                    selectedList.add(value)
                                }
                                onSelect(selectedList.joinToString(","))
                            }
                        },
                        label = label,
                        accent = accent,
                        modifier = Modifier.padding(bottom = 0.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// FİLTER CHIP (Unified)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtolyeFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(150)
    )
    val labelColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else MaterialTheme.colorScheme.outline,
        animationSpec = tween(150)
    )

    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = leadingIcon,
        label = {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        shape = RoundedCornerShape(20.dp),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = borderColor,
            selectedBorderColor = accent,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
            selectedContainerColor = accent,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

// ============================================================================
// AYAR BÖLÜMÜ (Settings Section)
// ============================================================================

@Composable
fun AtolyeSettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    AtolyeSettingsCard(
        modifier = modifier,
        title = title
    ) {
        content()
    }
}

// ============================================================================
// İZİN SATIRI (Permission Row) - String parametreleri alacak şekilde
// ============================================================================

@Composable
fun AtolyePermissionRow(
    permissionTitle: String,
    permissionDescription: String = "",
    isRequired: Boolean,
    modifier: Modifier = Modifier,
    requiredText: String = "Zorunlu",
    optionalText: String = "İsteğe bağlı"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isRequired) Icons.Default.CheckCircle else Icons.Default.Close,
            contentDescription = null,
            tint = if (isRequired) AtolyeColorTokens.StatusRunning else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp).size(18.dp)
        )
        Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = permissionTitle,
                    style = AtolyeTextStyles.BodyMedium().copy(fontWeight = FontWeight.Medium)
                )
                Text(
                    text = if (isRequired) requiredText else optionalText,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = AtolyeSpacing.IconTextGap)
                )
            }
            if (permissionDescription.isNotBlank()) {
                Text(
                    text = permissionDescription,
                    style = AtolyeTextStyles.Caption()
                )
            }
        }
    }
}

// ============================================================================
// DURUM CHIP (Status Chip - Running/Stopped + Category)
// ============================================================================

@Composable
fun AtolyeStatusChip(
    running: Boolean,
    categoryLabel: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetXs)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(if (running) AtolyeColorTokens.StatusRunning else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), CircleShape)
        )
        Text(
            text = categoryLabel,
            fontSize = 12.sp,
            color = if (running) AtolyeColorTokens.StatusRunning else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (running) FontWeight.Medium else FontWeight.Normal
        )
    }
}

// ============================================================================
// DURUM SATIRI (Status Line - Check/Warning icon + text)
// ============================================================================

@Composable
fun AtolyeStatusLine(
    label: String,
    ok: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.IconTextGap)
    ) {
        Icon(
            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Close,
            contentDescription = null,
            tint = if (ok) AtolyeColorTokens.StatusRunning else AtolyeColorTokens.StatusStopped,
            modifier = Modifier.size(16.dp)
        )
        Text(text = label, style = AtolyeTextStyles.Caption())
    }
}

// ============================================================================
// BİLGİ KARTI (Info Card)
// ============================================================================

@Composable
fun AtolyeInfoCard(
    modifier: Modifier = Modifier,
    text: String,
    title: String = "Bilgi",
    icon: @Composable () -> Unit = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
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
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = title, style = AtolyeTextStyles.CaptionBold())
                Text(text = text, style = AtolyeTextStyles.Caption())
            }
        }
    }
}

// ============================================================================
// SEÇİM KARTI (Choice Card - Title + Description + Content)
// ============================================================================

@Composable
fun AtolyeChoiceCard(
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AtolyeCard(
        modifier = modifier,
        variant = AtolyeCardVariant.Secondary
    ) {
        Text(text = title, style = AtolyeTextStyles.SectionHeader())
        description?.let {
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = it, style = AtolyeTextStyles.Caption())
        }
        Spacer(modifier = Modifier.height(AtolyeSpacing.InsetSm))
        content()
    }
}

// ============================================================================
// ON RESUME YARDIMCISI (Lifecycle)
// ============================================================================

@Composable
fun AtolyeOnResume(action: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val current by rememberUpdatedState(action)
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) current()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
}

// ============================================================================
// KATEGORİ ETİKETİ - String parametre alacak şekilde
// ============================================================================

@Composable
fun AtolyeCategoryLabel(
    categoryLabel: String,
    modifier: Modifier = Modifier
) {
    Text(text = categoryLabel, style = AtolyeTextStyles.Caption())
}

// ============================================================================
// QUICK SETTING ROW (Hızlı Ayar Satırı - Kart içinde) - String parametreli
// ============================================================================

@Composable
fun AtolyeQuickSettingRow(
    title: String,
    currentValue: String,
    accent: Color,
    onChange: (String) -> Unit,
    type: QuickSettingType = QuickSettingType.TOGGLE,
    options: List<Pair<String, String>> = emptyList(), // (value, label)
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
    ) {
        Text(
            text = title,
            style = AtolyeTextStyles.Caption().copy(fontWeight = FontWeight.Medium)
        )
        if (type == QuickSettingType.TOGGLE) {
            val checked = currentValue.equals("true", ignoreCase = true) || currentValue == "1"
            AtolyeToggleButton(
                checked = checked,
                onCheckedChange = { onChange(if (it) "true" else "false") },
                accent = accent
            )
        } else {
            AtolyeChoiceChips(
                options = options,
                selected = currentValue,
                onSelect = onChange,
                accent = accent
            )
        }
    }
}