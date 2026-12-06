@file:OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.atolye.host.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.core.content.ContextCompat
import com.toolbox.plugin.speedmeter.SpeedMeterFormat
import com.toolbox.plugin.speedmeter.SpeedMeterService
import kotlin.math.max

@Composable
fun PluginCard(
    item: PluginUiItem,
    onCardClick: () -> Unit,
    onPluginSettingsClick: () -> Unit,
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
    val themeType = LocalAtolyeThemeType.current
    // Dört tema da aynı Brutalist kart yapısını kullanır.
    val isBrutalist = true
    val isSpeedMeter = metadata.pluginId == SPEED_METER_PLUGIN_ID
    val accent = AtolyeColorTokens.pluginAccent(metadata.pluginId, themeType)
    val running = item.runtime.running
    var menuExpanded by remember { mutableStateOf(false) }
    val liveSpeeds = rememberSpeedTelemetry(enabled = isBrutalist && featured && isSpeedMeter)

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
        variant = if (isBrutalist && featured && isSpeedMeter) AtolyeCardVariant.Contrast else AtolyeCardVariant.Primary,
        accent = accent,
        onClick = onCardClick,
        onLongClick = { menuExpanded = true }
    ) {
        when {
            isBrutalist && featured && isSpeedMeter -> {
                val ink = MaterialTheme.colorScheme.onSurface
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LiveStatusLabel(running = running, accent = accent, ink = ink)
                        Text(
                            text = metadata.name.uppercase(),
                            style = AtolyeTextStyles.CardTitle().copy(
                                color = ink,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (running) "Saniyede bir güncelleniyor" else "Başlatınca canlı ölçüm başlar",
                            style = AtolyeTextStyles.Caption().copy(color = ink.copy(alpha = 0.62f))
                        )
                    }
                    PluginCardActions(
                        item = item,
                        running = running,
                        accent = accent,
                        powerDesc = powerDesc,
                        menuExpanded = menuExpanded,
                        onMenuExpandedChange = { menuExpanded = it },
                        onPowerClick = onPowerClick,
                        onHideToggle = onHideToggle,
                        onEditCard = onEditCard,
                        onPluginSettingsClick = onPluginSettingsClick
                    )
                }
                LiveSpeedReadout(
                    downloadBytes = liveSpeeds.download,
                    uploadBytes = liveSpeeds.upload,
                    running = running,
                    accent = accent,
                    ink = ink,
                    pluginId = metadata.pluginId
                )
                LiveSpeedGraph(
                    downloadBytes = liveSpeeds.download,
                    uploadBytes = liveSpeeds.upload,
                    running = running,
                    accent = accent,
                    ink = ink,
                    updatedAt = liveSpeeds.updatedAt
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd)
                ) {
                    SpeedFooterStat(
                        label = "GÜNLÜK",
                        value = SpeedMeterFormat.data(liveSpeeds.dailyUsage, 2),
                        ink = ink,
                        modifier = Modifier.weight(1f)
                    )
                    SpeedFooterStat(
                        label = "AYLIK",
                        value = SpeedMeterFormat.data(liveSpeeds.monthlyUsage, 2),
                        ink = ink,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "1 sn",
                        style = AtolyeTextStyles.CaptionBold().copy(
                            color = accent,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
            }
            isBrutalist -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                ) {
                    AtolyePluginIcon(
                        pluginId = metadata.pluginId,
                        size = 42.dp,
                        keepAwakeColor = AtolyeColorTokens.PluginAccentKeepAwake,
                        audioColor = AtolyeColorTokens.PluginAccentSesSecici,
                        sleepColor = AtolyeColorTokens.PluginAccentUykucu,
                        fallbackColor = accent
                    )
                    Text(
                        text = metadata.name,
                        modifier = Modifier.weight(1f),
                        style = AtolyeTextStyles.CardTitle().copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.2.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    PluginCardActions(
                        item = item,
                        running = running,
                        accent = accent,
                        powerDesc = powerDesc,
                        menuExpanded = menuExpanded,
                        onMenuExpandedChange = { menuExpanded = it },
                        onPowerClick = onPowerClick,
                        onHideToggle = onHideToggle,
                        onEditCard = onEditCard,
                        onPluginSettingsClick = onPluginSettingsClick
                    )
                }
                val runtimeLine = runtimeSummary(item)
                Text(
                    text = runtimeLine ?: metadata.description,
                    style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                visibleQuickSettings(item).take(1).forEach { setting ->
                    CardQuickSettingRow(
                        setting = setting,
                        currentValue = resolveQuickValue(item, setting),
                        accent = accent,
                        onChange = { value -> onQuickSettingChange(setting.key, value) }
                    )
                }
            }
            else -> {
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
                                fontFamily = when (themeType) {
                                    AtolyeThemeType.RETRO_BRASS -> androidx.compose.ui.text.font.FontFamily.Serif
                                    AtolyeThemeType.CYBER -> androidx.compose.ui.text.font.FontFamily.Monospace
                                    else -> androidx.compose.ui.text.font.FontFamily.SansSerif
                                },
                                fontSize = if (featured) 21.sp else 17.sp,
                                letterSpacing = 0.sp
                            )
                        )
                        AtolyeStatusChip(
                            running = running,
                            categoryLabel = categoryLabel(metadata.category)
                        )
                    }
                    PluginCardActions(
                        item = item,
                        running = running,
                        accent = accent,
                        powerDesc = powerDesc,
                        menuExpanded = menuExpanded,
                        onMenuExpandedChange = { menuExpanded = it },
                        onPowerClick = onPowerClick,
                        onHideToggle = onHideToggle,
                        onEditCard = onEditCard,
                        onPluginSettingsClick = onPluginSettingsClick
                    )
                }

                val runtimeLine = runtimeSummary(item)
                if (featured && isSpeedMeter && item.runtime.statusText.isNullOrBlank()) {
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
                                onChange = { value -> onQuickSettingChange(setting.key, value) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SpeedTelemetry(
    val download: Long = 0L,
    val upload: Long = 0L,
    val dailyUsage: Long = 0L,
    val monthlyUsage: Long = 0L,
    val updatedAt: Long = 0L
)

@Composable
private fun rememberSpeedTelemetry(enabled: Boolean): SpeedTelemetry {
    val context = LocalContext.current
    var telemetry by remember(enabled) { mutableStateOf(SpeedTelemetry()) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            onDispose {}
        } else {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    if (intent.action != SpeedMeterService.ACTION_SPEED_UPDATE) return
                    telemetry = SpeedTelemetry(
                        download = intent.getLongExtra(SpeedMeterService.EXTRA_DOWNLOAD_SPEED, 0L),
                        upload = intent.getLongExtra(SpeedMeterService.EXTRA_UPLOAD_SPEED, 0L),
                        dailyUsage = intent.getLongExtra(SpeedMeterService.EXTRA_DAILY_USAGE, 0L),
                        monthlyUsage = intent.getLongExtra(SpeedMeterService.EXTRA_MONTHLY_USAGE, 0L),
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
            val registered = runCatching {
                ContextCompat.registerReceiver(
                    context,
                    receiver,
                    IntentFilter(SpeedMeterService.ACTION_SPEED_UPDATE),
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
            }.isSuccess
            onDispose {
                if (registered) runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }
    return telemetry
}

@Composable
private fun LiveStatusLabel(
    running: Boolean,
    accent: Color,
    ink: Color
) {
    val pulse by rememberInfiniteTransition(label = "speed-live").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speed-live-pulse"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(
                    if (running) accent.copy(alpha = pulse) else ink.copy(alpha = 0.24f),
                    CircleShape
                )
        )
        Text(
            text = if (running) "CANLI AĞ" else "DURDU",
            style = AtolyeTextStyles.CaptionBold().copy(
                color = if (running) accent else ink.copy(alpha = 0.55f),
                letterSpacing = 1.1.sp
            )
        )
        Text(
            text = "/ HIZ GÖSTERGESİ",
            style = AtolyeTextStyles.CaptionBold().copy(
                color = ink.copy(alpha = 0.55f),
                letterSpacing = 0.8.sp
            )
        )
    }
}

@Composable
private fun LiveSpeedReadout(
    downloadBytes: Long,
    uploadBytes: Long,
    running: Boolean,
    accent: Color,
    ink: Color,
    pluginId: String
) {
    val download by animateFloatAsState(
        targetValue = if (running) downloadBytes.toFloat() else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "download-speed"
    )
    val upload by animateFloatAsState(
        targetValue = if (running) uploadBytes.toFloat() else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "upload-speed"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "İNDİRME",
                style = AtolyeTextStyles.CaptionBold().copy(
                    color = accent,
                    fontSize = 9.sp,
                    letterSpacing = 0.9.sp
                )
            )
            SpeedNumber(
                bytesPerSecond = download,
                running = running,
                ink = ink,
                accent = accent
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "YÜKLEME",
                style = AtolyeTextStyles.CaptionBold().copy(
                    color = accent.copy(alpha = 0.72f),
                    fontSize = 9.sp,
                    letterSpacing = 0.9.sp
                )
            )
            SpeedNumber(
                bytesPerSecond = upload,
                running = running,
                ink = ink.copy(alpha = 0.82f),
                accent = accent.copy(alpha = 0.72f)
            )
        }
        AtolyePluginIcon(
            pluginId = pluginId,
            size = 52.dp,
            speedColor = accent,
            fallbackColor = accent
        )
    }
}

@Composable
private fun SpeedNumber(
    bytesPerSecond: Float,
    running: Boolean,
    ink: Color,
    accent: Color
) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = if (running) formatSpeedValue(bytesPerSecond) else "—",
            style = AtolyeTextStyles.MetricLarge().copy(
                color = ink,
                fontSize = 32.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Black
            ),
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = " MB/s",
            modifier = Modifier.padding(bottom = 5.dp),
            style = AtolyeTextStyles.CaptionBold().copy(
                color = accent,
                fontSize = 9.sp,
                letterSpacing = 0.4.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun LiveSpeedGraph(
    downloadBytes: Long,
    uploadBytes: Long,
    running: Boolean,
    accent: Color,
    ink: Color,
    updatedAt: Long
) {
    val downloadHistory = remember { mutableStateListOf<Float>().apply { repeat(40) { add(0f) } } }
    val uploadHistory = remember { mutableStateListOf<Float>().apply { repeat(40) { add(0f) } } }

    LaunchedEffect(updatedAt, running) {
        if (!running) {
            for (index in downloadHistory.indices) downloadHistory[index] = 0f
            for (index in uploadHistory.indices) uploadHistory[index] = 0f
        } else if (updatedAt > 0L) {
            downloadHistory.add(downloadBytes / (1024f * 1024f))
            uploadHistory.add(uploadBytes / (1024f * 1024f))
            while (downloadHistory.size > 40) downloadHistory.removeAt(0)
            while (uploadHistory.size > 40) uploadHistory.removeAt(0)
        }
    }

    val pulse by rememberInfiniteTransition(label = "speed-graph").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "speed-graph-pulse"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
    ) {
        val gridColor = ink.copy(alpha = 0.10f)
        for (line in 1..3) {
            val y = size.height * line / 4f
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val downloads = downloadHistory.toList()
        val uploads = uploadHistory.toList()
        if (downloads.size < 2) return@Canvas

        val maxValue = max(
            max(downloads.maxOrNull() ?: 0f, uploads.maxOrNull() ?: 0f),
            0.5f
        )
        fun pointAt(values: List<Float>, index: Int): Offset {
            val x = size.width * index / (values.size - 1).coerceAtLeast(1)
            val normalized = (values[index] / maxValue).coerceIn(0f, 1f)
            val y = size.height - (normalized * size.height * 0.86f) - size.height * 0.07f
            return Offset(x, y)
        }

        fun pathFor(values: List<Float>): Path = Path().apply {
            values.indices.forEach { index ->
                val point = pointAt(values, index)
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }

        val downloadPath = pathFor(downloads)
        val fillPath = Path().apply {
            addPath(downloadPath)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                startY = 0f,
                endY = size.height
            )
        )
        drawPath(
            path = pathFor(uploads),
            color = ink.copy(alpha = 0.38f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawPath(
            path = downloadPath,
            color = accent,
            style = Stroke(width = 2.4.dp.toPx())
        )

        if (running) {
            val last = pointAt(downloads, downloads.lastIndex)
            drawCircle(
                color = accent.copy(alpha = 0.20f * (1f - pulse)),
                radius = 10.dp.toPx() * (0.6f + pulse),
                center = last
            )
            drawCircle(
                color = accent,
                radius = 2.5.dp.toPx(),
                center = last
            )
        }
    }
}

@Composable
private fun SpeedFooterStat(
    label: String,
    value: String,
    ink: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = AtolyeTextStyles.CaptionBold().copy(
                color = ink.copy(alpha = 0.52f),
                fontSize = 9.sp,
                letterSpacing = 0.8.sp
            )
        )
        Text(
            text = value,
            style = AtolyeTextStyles.MetricSmall().copy(
                color = ink,
                fontSize = 12.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatSpeedValue(bytesPerSecond: Float): String {
    val bytes = bytesPerSecond.coerceAtLeast(0f).toLong()
    return SpeedMeterFormat.speed(bytes, 2).substringBefore(' ')
}

@Composable
private fun PluginCardActions(
    item: PluginUiItem,
    running: Boolean,
    accent: Color,
    powerDesc: String,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onPowerClick: () -> Unit,
    onHideToggle: () -> Unit,
    onEditCard: () -> Unit,
    onPluginSettingsClick: () -> Unit
) {
    Box(modifier = Modifier.width(96.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AtolyePowerButton(
                running = running,
                accent = accent,
                contentDescription = powerDesc,
                onClick = onPowerClick
            )
            IconButton(
                onClick = { onMenuExpandedChange(true) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "${item.plugin.metadata.name} eklenti işlemleri",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { onMenuExpandedChange(false) }
        ) {
            DropdownMenuItem(
                text = { Text(if (item.hidden) stringResource(R.string.card_show) else stringResource(R.string.card_hide)) },
                onClick = { onMenuExpandedChange(false); onHideToggle() }
            )
            if (item.plugin.metadata.quickSettings.isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.card_edit)) },
                    onClick = { onMenuExpandedChange(false); onEditCard() }
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.plugin_settings)) },
                onClick = { onMenuExpandedChange(false); onPluginSettingsClick() }
            )
        }
    }
}

private const val SPEED_METER_PLUGIN_ID = "com.toolbox.plugin.speedmeter"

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
