@file:OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.atolye.host.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeFilterChip
import com.atolye.design.AtolyePluginIcon
import com.atolye.design.AtolyePowerButton
import com.atolye.design.AtolyeShapes
import com.atolye.design.AtolyeStatusChip
import com.atolye.host.R
import com.atolye.host.ui.PluginUiItem
import com.toolbox.contract.PluginCategory
import com.toolbox.contract.PluginMetadata
import com.toolbox.contract.PluginQuickSetting
import com.toolbox.contract.QuickSettingType
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeThemeType
import com.atolye.design.LocalAtolyeThemeType

@Composable
fun PluginCard(
    item: PluginUiItem,
    onCardClick: () -> Unit,
    onPowerClick: () -> Unit,
    onHideToggle: () -> Unit,
    onEditCard: () -> Unit,
    onQuickSettingChange: (key: String, value: String) -> Unit,
    onDragStart: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    featured: Boolean = false
) {
    val plugin = item.plugin
    val metadata = plugin.metadata
    val accent = AtolyeColorTokens.pluginAccent(metadata.pluginId, LocalAtolyeThemeType.current)
    val running = item.runtime.running
    var menuExpanded by remember { mutableStateOf(false) }

    val powerDesc = if (running) stringResource(R.string.power_on_state, metadata.name)
    else stringResource(R.string.power_off_state, metadata.name)

    val dragState = remember { mutableStateOf(false) }
    val dragStart = onDragStart

    AtolyeCard(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onCardClick,
                onLongClick = { menuExpanded = true }
            )
            .pointerInput(Unit) {
                // Manual drag detection for reorder
                var dragStarted = false
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val changes = event.changes
                        for (change in changes) {
                            when (change.type) {
                                androidx.compose.ui.input.pointer.PointerType.Mouse -> {}
                                else -> {
                                    if (change.pressed && !dragStarted) {
                                        dragStarted = true
                                        dragState.value = true
                                        dragStart?.invoke()
                                    } else if (!change.pressed && dragStarted) {
                                        dragStarted = false
                                        dragState.value = false
                                    }
                                }
                            }
                        }
                        if (event.changes.any { it.type == androidx.compose.ui.input.pointer.PointerType.Mouse }) {}
                    }
                }
            },
        variant = AtolyeCardVariant.Primary,
        accent = accent,
        onClick = onCardClick,
        onLongClick = { menuExpanded = true }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            AtolyePluginIcon(
                pluginId = metadata.pluginId,
                size = if (featured) 58.dp else 44.dp,
                speedColor = AtolyeColorTokens.PluginAccentSpeedMeter,
                keepAwakeColor = AtolyeColorTokens.PluginAccentKeepAwake,
                audioColor = AtolyeColorTokens.PluginAccentSesSecici,
                sleepColor = AtolyeColorTokens.PluginAccentUykucu,
                fallbackColor = accent
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = metadata.name,
                    style = AtolyeTextStyles.CardTitle().copy(
                        fontFamily = when (LocalAtolyeThemeType.current) {
                            AtolyeThemeType.RETRO_BRASS -> androidx.compose.ui.text.font.FontFamily.Serif
                            AtolyeThemeType.CYBER -> androidx.compose.ui.text.font.FontFamily.Monospace
                            else -> androidx.compose.ui.text.font.FontFamily.SansSerif
                        },
                        fontSize = if (featured) 21.sp else 17.sp,
                        letterSpacing = if (LocalAtolyeThemeType.current == AtolyeThemeType.BRUTALIST) 0.5.sp else 0.sp
                    )
                )
                AtolyeStatusChip(
                    running = running,
                    categoryLabel = categoryLabel(metadata.category)
                )
            }
            Box(
                modifier = Modifier
                    .width(44.dp) // Sabit genişlik: fillMaxWidth() burada metin kolonunu sıfırlıyor
            ) {
                AtolyePowerButton(
                    running = running,
                    accent = accent,
                    contentDescription = powerDesc,
                    onClick = onPowerClick
                )
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(if (item.hidden) stringResource(R.string.card_show) else stringResource(R.string.card_hide)) },
                        onClick = { menuExpanded = false; onHideToggle() }
                    )
                    if (metadata.quickSettings.isNotEmpty()) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.card_edit)) },
                            onClick = { menuExpanded = false; onEditCard() }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.plugin_settings)) },
                        onClick = { menuExpanded = false; onCardClick() }
                    )
                }
            }
        }

        val runtimeLine = runtimeSummary(item)
        if (featured && metadata.pluginId == "com.toolbox.plugin.speedmeter" && item.runtime.statusText.isNullOrBlank()) {
            Text(
                text = "Ağ hızını canlı izle",
                style = AtolyeTextStyles.MetricMedium().copy(color = accent)
            )
        }
        Text(
            text = runtimeLine ?: metadata.description,
            style = if (runtimeLine != null) AtolyeTextStyles.BodySmall() else AtolyeTextStyles.BodySmall().copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        val qs = visibleQuickSettings(item)
        if (qs.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)) {
                qs.forEach { setting ->
                    CardQuickSettingRow(
                        setting = setting,
                        currentValue = resolveQuickValue(item, setting),
                        accent = accent,
                        onChange = { v -> onQuickSettingChange(setting.key, v) }
                    )
                }
            }
        }
    }
}

/**
 * Kart içinde tek satırlık kompakt hızlı ayar.
 *
 * Ayarlar ekranındaki geniş satırların aksine burada başlık solda, kontrol
 * sağda durur. Böylece üç hızlı ayar bile sabit kart yüksekliğine sığar ve
 * tüm kartlar aynı boyutta kalır. CHOICE ayarları taşma yapmadan açılır
 * menüden seçilir.
 */
@Composable
private fun CardQuickSettingRow(
    setting: PluginQuickSetting,
    currentValue: String,
    accent: Color,
    onChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
    ) {
        Text(
            text = setting.title.ifBlank { setting.key },
            style = AtolyeTextStyles.Caption().copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        when (setting.type) {
            QuickSettingType.TOGGLE -> {
                val checked = currentValue.equals("true", ignoreCase = true) || currentValue == "1"
                Switch(
                    checked = checked,
                    onCheckedChange = { onChange(if (it) "true" else "false") },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accent,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            QuickSettingType.CHOICE -> {
                var expanded by remember { mutableStateOf(false) }
                val selectedOption = setting.options.firstOrNull { it.value == currentValue }
                val selectedLabel = selectedOption?.label
                    ?.ifBlank { selectedOption.value }
                    ?: setting.options.firstOrNull()?.label.orEmpty()
                Box {
                    AtolyeFilterChip(
                        selected = false,
                        onClick = { expanded = true },
                        label = selectedLabel.ifBlank { currentValue },
                        accent = accent
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        setting.options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label.ifBlank { option.value }) },
                                trailingIcon = {
                                    if (option.value == currentValue) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                    }
                                },
                                onClick = {
                                    expanded = false
                                    onChange(option.value)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// QUICK SETTING ROW - Uses unified design system component
// ============================================================================

// AtolyeQuickSettingRow is now in AtolyeSettings.kt

// ============================================================================
// HELPER FUNCTIONS
// ============================================================================

fun visibleQuickSettings(item: PluginUiItem): List<PluginQuickSetting> {
    val all = item.plugin.metadata.quickSettings
    if (all.isEmpty()) return emptyList()
    val keys = item.visibleQuickSettingKeys
    val selected = if (keys.isEmpty()) all.take(3) else keys.mapNotNull { k -> all.find { it.key == k } }.take(3)
    return if (selected.isEmpty()) all.take(3) else selected
}

fun resolveQuickValue(item: PluginUiItem, setting: PluginQuickSetting): String {
    return item.runtime.quickSettingValues[setting.key] ?: setting.defaultValue.ifBlank {
        if (setting.type == QuickSettingType.TOGGLE) "false" else setting.options.firstOrNull()?.value.orEmpty()
    }
}

fun runtimeSummary(item: PluginUiItem): String? {
    val r = item.runtime
    if (!r.running && r.statusText.isNullOrBlank()) return null
    val parts = mutableListOf<String>()
    if (r.running && r.remainingMs > 0) {
        val totalSec = (r.remainingMs / 1000).coerceAtLeast(0)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        val t = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        parts.add("Kalan $t")
    }
    if (!r.statusText.isNullOrBlank()) parts.add(r.statusText!!)
    if (parts.isEmpty() && r.running) parts.add("Çalışıyor")
    return parts.joinToString(" • ").ifBlank { null }
}

@Composable
fun categoryLabel(category: PluginCategory): String = when (category) {
    PluginCategory.TOOLS -> stringResource(com.atolye.host.R.string.category_tools)
    PluginCategory.NETWORK -> stringResource(com.atolye.host.R.string.category_network)
    PluginCategory.DISPLAY -> stringResource(com.atolye.host.R.string.category_display)
    PluginCategory.SYSTEM -> stringResource(com.atolye.host.R.string.category_system)
    PluginCategory.DEVELOPER -> stringResource(com.atolye.host.R.string.category_developer)
    PluginCategory.MEDIA -> stringResource(com.atolye.host.R.string.category_media)
    PluginCategory.PRODUCTIVITY -> stringResource(com.atolye.host.R.string.category_productivity)
}