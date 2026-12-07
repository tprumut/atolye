@file:OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.atolye.host.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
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
import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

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
    val themeType = LocalAtolyeThemeType.current
    val isBrutalist = themeType == AtolyeThemeType.BRUTALIST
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
        variant = if (isBrutalist && featured && isSpeedMeter) AtolyeCardVariant.Content else AtolyeCardVariant.Primary,
        accent = accent,
        onClick = onCardClick,
        onLongClick = { menuExpanded = true }
    ) {
        when {
            isBrutalist && featured && isSpeedMeter -> {
                val ink = MaterialTheme.colorScheme.onSurface
                Text(
                    text = "CANLI AĞ  /  HIZ GÖSTERGESİ",
                    style = AtolyeTextStyles.CardTitle().copy(
                        color = Color(0xFFFF7900),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                ) {
                    AtolyePluginIcon(
                        pluginId = metadata.pluginId,
                        size = 42.dp,
                        speedColor = AtolyeColorTokens.PluginAccentSpeedMeter,
                        fallbackColor = accent
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metadata.name.uppercase(),
                            style = AtolyeTextStyles.CardTitle().copy(
                                color = ink,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (running) "●  CANLI ÖLÇÜM" else "●  DURDURULDU",
                            style = AtolyeTextStyles.CaptionBold().copy(
                                color = if (running) Color(0xFF21C879) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                        onCardClick = onCardClick,
                        showPowerButton = false
                    )
                }
                AnimatedSpeedometerGauge(
                    downloadBytesPerSecond = if (running) liveSpeeds.first else 0L,
                    uploadBytesPerSecond = if (running) liveSpeeds.second else 0L,
                    scaleMaxMiBPerSecond = speedGaugeCeiling(
                        maxOf(liveSpeeds.first, liveSpeeds.second).coerceAtLeast(0L).toDouble() / BYTES_PER_MIB
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                ) {
                    SpeedMetric(
                        label = "↓  İNDİRME",
                        value = if (running) formatLiveSpeed(liveSpeeds.first) else "— MB/sn",
                        color = Color(0xFFFF7900),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(Color(0xFF34383D))
                    )
                    SpeedMetric(
                        label = "↑  YÜKLEME",
                        value = if (running) formatLiveSpeed(liveSpeeds.second) else "— MB/sn",
                        color = Color(0xFF00C8D0),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFF565B60), RoundedCornerShape(6.dp))
                        .clickable(onClick = onPowerClick)
                        .semantics {
                            role = Role.Button
                            contentDescription = if (running) "Ölçümü durdur" else "Ölçümü başlat"
                            stateDescription = if (running) "Çalışıyor" else "Durduruldu"
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (running) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ink)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (running) "ÖLÇÜMÜ DURDUR" else "ÖLÇÜMÜ BAŞLAT",
                        style = AtolyeTextStyles.CardTitle().copy(
                            color = ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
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
                        onCardClick = onCardClick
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
                        onCardClick = onCardClick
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

@Composable
private fun AnimatedSpeedometerGauge(
    downloadBytesPerSecond: Long,
    uploadBytesPerSecond: Long,
    scaleMaxMiBPerSecond: Double,
    modifier: Modifier = Modifier
) {
    val downloadAngle by animateFloatAsState(
        targetValue = speedNeedleAngle(downloadBytesPerSecond, scaleMaxMiBPerSecond),
        animationSpec = tween(durationMillis = 360),
        label = "download speed needle"
    )
    val uploadAngle by animateFloatAsState(
        targetValue = speedNeedleAngle(uploadBytesPerSecond, scaleMaxMiBPerSecond),
        animationSpec = tween(durationMillis = 360),
        label = "upload speed needle"
    )
    val ink = MaterialTheme.colorScheme.onSurface
    val downloadColor = Color(0xFFFF7900)
    val uploadColor = Color(0xFF00C8D0)
    val accessibilityText = "İndirme ${formatLiveSpeed(downloadBytesPerSecond)}, yükleme ${formatLiveSpeed(uploadBytesPerSecond)}"

    // Kısa ekranlarda (ör. 1024x640 dp tablet) gauge küçülür, uzun ekranlarda nefes payı artar.
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val gaugeHeight = when {
        screenHeightDp < 700 -> 112.dp
        screenHeightDp < 850 -> 140.dp
        else -> 165.dp
    }

    Canvas(
        modifier = modifier
            .height(gaugeHeight)
            .semantics { contentDescription = accessibilityText }
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height * 0.67f
        val radius = minOf(this.size.width * 0.50f, this.size.height * 0.62f)
        val arcRect = Rect(cx - radius, cy - radius, cx + radius, cy + radius)
        val arcStroke = 3.dp.toPx()
        drawArc(
            color = Color(0xFF34383D),
            startAngle = GAUGE_START_ANGLE,
            sweepAngle = GAUGE_SWEEP_ANGLE,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = Stroke(arcStroke, cap = StrokeCap.Round)
        )

        val majorTicks = setOf(0, 2, 4, 10, 20, 30, 40)
        for (tick in 0..40) {
            val fraction = tick / 40.0
            val angleDegrees = GAUGE_START_ANGLE + GAUGE_SWEEP_ANGLE * fraction
            val angle = Math.toRadians(angleDegrees.toDouble())
            val isMajor = tick in majorTicks
            val outerRadius = radius * 0.98f
            val innerRadius = radius * if (isMajor) 0.84f else 0.93f
            drawLine(
                color = if (isMajor) ink.copy(alpha = 0.9f) else ink.copy(alpha = 0.35f),
                start = Offset(
                    cx + (innerRadius * cos(angle)).toFloat(),
                    cy + (innerRadius * sin(angle)).toFloat()
                ),
                end = Offset(
                    cx + (outerRadius * cos(angle)).toFloat(),
                    cy + (outerRadius * sin(angle)).toFloat()
                ),
                strokeWidth = if (isMajor) 2.4.dp.toPx() else 1.25.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor) {
                val labelRadius = radius * 0.72f
                val labelX = cx + (labelRadius * cos(angle)).toFloat()
                val labelY = cy + (labelRadius * sin(angle)).toFloat()
                val labelValue = scaleMaxMiBPerSecond * fraction
                val labelPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = ink.copy(alpha = 0.82f).toArgb()
                    textAlign = AndroidPaint.Align.CENTER
                    textSize = radius * 0.095f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                }
                drawContext.canvas.nativeCanvas.drawText(
                    formatGaugeLabel(labelValue),
                    labelX,
                    labelY + labelPaint.textSize * 0.34f,
                    labelPaint
                )
            }
        }

        val pivot = Offset(cx, cy + radius * 0.045f)
        drawNeedleAccent(downloadAngle, downloadColor, arcRect, arcStroke)
        drawNeedleAccent(uploadAngle, uploadColor, arcRect, arcStroke)
        val needles = listOf(downloadAngle to (downloadColor to 0.75f), uploadAngle to (uploadColor to 0.60f))
        needles.forEach { (angle, details) ->
            val (color, lengthFactor) = details
            val radians = Math.toRadians(angle.toDouble())
            val endpoint = Offset(
                pivot.x + (radius * lengthFactor * cos(radians)).toFloat(),
                pivot.y + (radius * lengthFactor * sin(radians)).toFloat()
            )
            val trailRadians = Math.toRadians((angle - 4f).toDouble())
            val trailEndpoint = Offset(
                pivot.x + (radius * lengthFactor * 0.88f * cos(trailRadians)).toFloat(),
                pivot.y + (radius * lengthFactor * 0.88f * sin(trailRadians)).toFloat()
            )
            drawLine(color.copy(alpha = 0.18f), pivot, trailEndpoint, 7.dp.toPx(), StrokeCap.Round)
            drawLine(color, pivot, endpoint, if (color == downloadColor) 8.dp.toPx() else 6.dp.toPx(), StrokeCap.Round)
        }

        drawCircle(Color(0xFF17191B), radius = radius * 0.13f, center = pivot)
        drawCircle(Color(0xFF4A4E52), radius = radius * 0.13f, center = pivot, style = Stroke(3.dp.toPx()))
        drawCircle(ink.copy(alpha = 0.55f), radius = radius * 0.085f, center = pivot)

        val unitPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = ink.copy(alpha = 0.48f).toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = radius * 0.10f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        drawContext.canvas.nativeCanvas.drawText("MB/sn", cx, this.size.height * 0.95f, unitPaint)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNeedleAccent(
    angle: Float,
    color: Color,
    arcRect: Rect,
    strokeWidth: Float
) {
    drawArc(
        color = color.copy(alpha = 0.88f),
        startAngle = angle - 5f,
        sweepAngle = 10f,
        useCenter = false,
        topLeft = arcRect.topLeft,
        size = arcRect.size,
        style = Stroke(strokeWidth, cap = StrokeCap.Round)
    )
}

private fun speedGaugeCeiling(speedMibPerSecond: Double): Double {
    return GAUGE_SCALE_STEPS.firstOrNull { speedMibPerSecond <= it } ?: GAUGE_SCALE_STEPS.last()
}

private fun speedNeedleAngle(bytesPerSecond: Long, scaleMaxMiBPerSecond: Double): Float {
    val speedMibPerSecond = bytesPerSecond.coerceAtLeast(0L).toDouble() / BYTES_PER_MIB
    val fraction = (speedMibPerSecond / scaleMaxMiBPerSecond).coerceIn(0.0, 1.0)
    return GAUGE_START_ANGLE + (GAUGE_SWEEP_ANGLE * fraction).toFloat()
}

private fun formatGaugeLabel(value: Double): String {
    val rounded = value.toInt()
    return if (kotlin.math.abs(value - rounded) < 0.01) rounded.toString()
    else String.format(java.util.Locale.getDefault(), "%.1f", value)
}

private const val GAUGE_START_ANGLE = 150f
private const val GAUGE_SWEEP_ANGLE = 240f
private const val BYTES_PER_MIB = 1_048_576.0
private val GAUGE_SCALE_STEPS = listOf(20.0, 50.0, 100.0, 250.0, 500.0, 750.0, 1000.0)

@Composable
private fun rememberSpeedTelemetry(enabled: Boolean): Pair<Long, Long> {
    val context = LocalContext.current
    var download by remember(enabled) { mutableStateOf(0L) }
    var upload by remember(enabled) { mutableStateOf(0L) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            onDispose {}
        } else {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    if (intent.action != SpeedMeterService.ACTION_SPEED_UPDATE) return
                    download = intent.getLongExtra(SpeedMeterService.EXTRA_DOWNLOAD_SPEED, 0L)
                    upload = intent.getLongExtra(SpeedMeterService.EXTRA_UPLOAD_SPEED, 0L)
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
    return download to upload
}

@Composable
private fun SpeedMetric(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = label,
            style = AtolyeTextStyles.CaptionBold().copy(
                color = color,
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            val number = value.substringBefore(' ')
            val unit = value.substringAfter(' ', "MB/sn")
            Text(
                text = number,
                style = AtolyeTextStyles.MetricMedium().copy(
                    color = color,
                    fontSize = if (number.length > 5) 26.sp else 32.sp,
                    fontWeight = FontWeight.Black
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
            Text(
                text = unit,
                style = AtolyeTextStyles.CaptionBold().copy(color = color, fontSize = 11.sp),
                modifier = Modifier.padding(bottom = 4.dp),
                maxLines = 1
            )
        }
    }
}

private fun formatLiveSpeed(bytesPerSecond: Long): String {
    if (bytesPerSecond <= 0L) return "0 MB/sn"
    return SpeedMeterFormat.speed(bytesPerSecond, 2).replace("MB/s", "MB/sn")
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
    onCardClick: () -> Unit,
    showPowerButton: Boolean = true
) {
    Box(modifier = Modifier.width(44.dp)) {
        if (showPowerButton) {
            AtolyePowerButton(
                running = running,
                accent = accent,
                contentDescription = powerDesc,
                onClick = onPowerClick
            )
        } else {
            IconButton(onClick = onCardClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "${item.plugin.metadata.name} ayrıntıları",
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
                onClick = { onMenuExpandedChange(false); onCardClick() }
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
