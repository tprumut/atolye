package com.toolbox.plugin.keepawake

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.atolye.design.AtolyeShapes
import com.atolye.design.AtolyeTheme
import com.atolye.design.AtolyeThemeStore
import com.toolbox.plugin.PluginSettingsManager
import com.atolye.design.AtolyeScaffold
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeSettingsSection
import com.atolye.design.AtolyeSwitchRow
import com.atolye.design.AtolyeOptionRow
import com.atolye.design.AtolyeButton
import com.atolye.design.AtolyeButtonVariant
import com.atolye.design.AtolyeFilterChip
import com.atolye.design.AtolyeInfoCard
import com.atolye.design.AtolyeReliableWorkCard
import com.atolye.design.AtolyeOnResume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Keep Awake ayar anahtarları ve mod sabitleri. */
object KeepAwakeKeys {
    const val PLUGIN_ID = "com.toolbox.plugin.keepawake"

    const val MODE = "mode"
    const val TIMER_DURATION = "timer_duration"
    const val SHOW_NOTIFICATION = "show_notification"
    const val QUICK_SETTINGS = "quick_settings"
    const val SELECTED_APPS = "selected_apps"
    const val SERVICE_RUNNING = "service_running"

    const val MODE_MANUAL = 0
    const val MODE_TIMER = 1
    const val MODE_INFINITE = 2
    const val MODE_APP_BASED = 3
}

object KeepAwakeFormat {
    fun duration(millis: Long): String {
        val totalSeconds = (millis / 1000).coerceAtLeast(0)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}

data class KeepAwakePermissionState(
    val hasOverlay: Boolean,
    val hasUsageStats: Boolean
)

/** Ana ekran: tek dokunuşla aç/kapa, mod seçimi ve uygulama listesi özeti. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeepAwakeScreen(
    settings: PluginSettingsManager,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val pluginId = KeepAwakeKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentKeepAwake

    val isRunning by settings
        .observeBoolean(pluginId, KeepAwakeKeys.SERVICE_RUNNING, false)
        .collectAsState()
    val mode by settings.observeInt(pluginId, KeepAwakeKeys.MODE, KeepAwakeKeys.MODE_MANUAL)
        .collectAsState()
    val timerDuration by settings
        .observeInt(pluginId, KeepAwakeKeys.TIMER_DURATION, 15)
        .collectAsState()
    val showNotification by settings
        .observeBoolean(pluginId, KeepAwakeKeys.SHOW_NOTIFICATION, true)
        .collectAsState()
    val quickSettings by settings
        .observeBoolean(pluginId, KeepAwakeKeys.QUICK_SETTINGS, true)
        .collectAsState()
    val selectedApps by settings
        .observeStringSet(pluginId, KeepAwakeKeys.SELECTED_APPS, emptySet())
        .collectAsState()

    val permissions = rememberKeepAwakePermissions()

    RequestNotificationPermission()

    AtolyeScaffold(
        title = stringResource(R.string.plugin_keepawake_name),
        subtitle = stringResource(R.string.plugin_keepawake_short),
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.keepawake_settings_title)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
        ) {
            item {
                KeepAwakeControlCard(
                    isRunning = isRunning,
                    mode = mode,
                    hasOverlayPermission = permissions.hasOverlay,
                    onToggle = {
                        when {
                            !permissions.hasOverlay ->
                                KeepAwakePermissions.openOverlaySettings(context)

                            !isRunning && mode == KeepAwakeKeys.MODE_APP_BASED &&
                                !permissions.hasUsageStats ->
                                KeepAwakePermissions.openUsageStatsSettings(context)

                            !isRunning && mode == KeepAwakeKeys.MODE_APP_BASED &&
                                selectedApps.isEmpty() -> onOpenSettings()

                            isRunning -> KeepAwakeOverlayService.stop(context)

                            else -> KeepAwakeOverlayService.start(
                                context,
                                mode,
                                timerDuration
                            )
                        }
                    }
                )
            }

            item {
                KeepAwakeModeSection(
                    mode = mode,
                    timerDuration = timerDuration,
                    hasUsageStats = permissions.hasUsageStats,
                    onModeChange = {
                        if (it == KeepAwakeKeys.MODE_APP_BASED && !permissions.hasUsageStats) {
                            KeepAwakePermissions.openUsageStatsSettings(context)
                        } else {
                            settings.putInt(pluginId, KeepAwakeKeys.MODE, it)
                        }
                    },
                    onTimerChange = {
                        settings.putInt(pluginId, KeepAwakeKeys.TIMER_DURATION, it)
                    }
                )
            }

            if (mode == KeepAwakeKeys.MODE_APP_BASED) {
                item {
                    AppSelectionSummaryCard(
                        selectedCount = selectedApps.size,
                        hasUsageStats = permissions.hasUsageStats,
                        onOpenSettings = onOpenSettings,
                        onRequestUsage = {
                            KeepAwakePermissions.openUsageStatsSettings(context)
                        }
                    )
                }
            }

            item {
                KeepAwakeSettingsCard(
                    showNotification = showNotification,
                    onShowNotificationChange = {
                        settings.putBoolean(
                            pluginId,
                            KeepAwakeKeys.SHOW_NOTIFICATION,
                            it
                        )
                    },
                    quickSettings = quickSettings,
                    onQuickSettingsChange = {
                        settings.putBoolean(pluginId, KeepAwakeKeys.QUICK_SETTINGS, it)
                    }
                )
            }

            item {
                KeepAwakePermissionsCard(
                    permissions = permissions,
                    onRequestOverlay = {
                        KeepAwakePermissions.openOverlaySettings(context)
                    },
                    onRequestUsage = {
                        KeepAwakePermissions.openUsageStatsSettings(context)
                    }
                )
            }

            item { KeepAwakeInfoCard() }
        }
    }
}

/** Ayarlar ekranı: mod, uygulama listesi, bildirim ve izinler. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeepAwakeSettingsScreen(
    settings: PluginSettingsManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pluginId = KeepAwakeKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentKeepAwake

    val mode by settings.observeInt(pluginId, KeepAwakeKeys.MODE, KeepAwakeKeys.MODE_MANUAL)
        .collectAsState()
    val timerDuration by settings
        .observeInt(pluginId, KeepAwakeKeys.TIMER_DURATION, 15)
        .collectAsState()
    val showNotification by settings
        .observeBoolean(pluginId, KeepAwakeKeys.SHOW_NOTIFICATION, true)
        .collectAsState()
    val quickSettings by settings
        .observeBoolean(pluginId, KeepAwakeKeys.QUICK_SETTINGS, true)
        .collectAsState()
    val selectedApps by settings
        .observeStringSet(pluginId, KeepAwakeKeys.SELECTED_APPS, emptySet())
        .collectAsState()

    val permissions = rememberKeepAwakePermissions()
    val apps = remember {
        runCatching { loadLaunchableApps(context) }.getOrDefault(emptyList())
    }

    AtolyeScaffold(
        title = stringResource(R.string.keepawake_settings_title),
        showBackButton = true,
        onBack = onBack,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
        ) {
            item {
                KeepAwakeModeSection(
                    mode = mode,
                    timerDuration = timerDuration,
                    hasUsageStats = permissions.hasUsageStats,
                    onModeChange = {
                        if (it == KeepAwakeKeys.MODE_APP_BASED && !permissions.hasUsageStats) {
                            KeepAwakePermissions.openUsageStatsSettings(context)
                        } else {
                            settings.putInt(pluginId, KeepAwakeKeys.MODE, it)
                        }
                    },
                    onTimerChange = {
                        settings.putInt(pluginId, KeepAwakeKeys.TIMER_DURATION, it)
                    }
                )
            }

            item {
                KeepAwakeSettingsCard(
                    showNotification = showNotification,
                    onShowNotificationChange = {
                        settings.putBoolean(
                            pluginId,
                            KeepAwakeKeys.SHOW_NOTIFICATION,
                            it
                        )
                    },
                    quickSettings = quickSettings,
                    onQuickSettingsChange = {
                        settings.putBoolean(pluginId, KeepAwakeKeys.QUICK_SETTINGS, it)
                    }
                )
            }

            item {
                KeepAwakePermissionsCard(
                    permissions = permissions,
                    onRequestOverlay = {
                        KeepAwakePermissions.openOverlaySettings(context)
                    },
                    onRequestUsage = {
                        KeepAwakePermissions.openUsageStatsSettings(context)
                    }
                )
            }

            if (mode == KeepAwakeKeys.MODE_APP_BASED) {
                item {
                    com.atolye.design.AtolyeCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = com.atolye.design.AtolyeCardVariant.Secondary
                    ) {
                        Column(
                            modifier = Modifier.padding(AtolyeSpacing.CardPadding),
                            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd)
                        ) {
                            Text(
                                text = stringResource(R.string.keepawake_app_list),
                                style = AtolyeTextStyles.SectionHeader()
                            )
                            Text(
                                text = stringResource(R.string.keepawake_app_list_desc),
                                style = AtolyeTextStyles.Caption()
                            )
                            HorizontalDivider()

                            if (!permissions.hasUsageStats) {
                                Text(
                                    text = stringResource(R.string.usage_stats_permission_needed),
                                    style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning)
                                )
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                items(apps, key = { it.packageName }) { app ->
                                    AppSelectionRow(
                                        app = app,
                                        isSelected = selectedApps.contains(app.packageName),
                                        onClick = {
                                            val updated = selectedApps.toMutableSet()
                                            if (!updated.add(app.packageName)) {
                                                updated.remove(app.packageName)
                                            }
                                            settings.putStringSet(
                                                pluginId,
                                                KeepAwakeKeys.SELECTED_APPS,
                                                updated
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { AtolyeReliableWorkCard(
                modifier = Modifier,
                isIgnoring = isIgnoringBatteryOpt(context),
                onOpenBatterySettings = { openBatteryOptSettings(context) },
                onOpenAppLaunch = { openAppLaunchOrInfo(context) },
                sectionTitle = stringResource(R.string.battery_optimization_title),
                batteryStatusPrefix = stringResource(R.string.battery_opt_status),
                batteryOptGranted = stringResource(R.string.battery_opt_granted),
                batteryOptNotGranted = stringResource(R.string.battery_opt_not_granted),
                openBatterySettingsText = stringResource(R.string.open_battery_settings),
                openAppLaunchText = stringResource(R.string.open_app_launch)
            )}

            item { KeepAwakeInfoCard() }
        }
    }
}

@Composable
fun KeepAwakeControlCard(
    isRunning: Boolean,
    mode: Int,
    hasOverlayPermission: Boolean,
    onToggle: () -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentKeepAwake

    com.atolye.design.AtolyeCard(
        modifier = Modifier.fillMaxWidth(),
        variant = com.atolye.design.AtolyeCardVariant.Highlight
    ) {
        Column(
            modifier = Modifier.padding(AtolyeSpacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetLg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (isRunning) R.drawable.ic_screen_on else R.drawable.ic_screen_off
                    ),
                    contentDescription = null,
                    tint = if (isRunning) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                text = if (isRunning) {
                    stringResource(R.string.screen_kept_awake)
                } else {
                    stringResource(R.string.screen_normal)
                },
                style = AtolyeTextStyles.CardTitle().copy(
                    color = if (isRunning) accent else MaterialTheme.colorScheme.onSurface
                )
            )

            Text(
                text = modeDescription(mode),
                style = AtolyeTextStyles.Caption()
            )

            AtolyeButton(
                onClick = onToggle,
                variant = if (isRunning) AtolyeButtonVariant.Destructive else AtolyeButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRunning) {
                        stringResource(R.string.stop_keeping_awake)
                    } else {
                        stringResource(R.string.keep_awake_now)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                )
            }

            if (!hasOverlayPermission) {
                Text(
                    text = stringResource(R.string.overlay_permission_required),
                    style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning)
                )
            }
        }
    }
}

@Composable
fun KeepAwakeModeSection(
    mode: Int,
    timerDuration: Int,
    hasUsageStats: Boolean,
    onModeChange: (Int) -> Unit,
    onTimerChange: (Int) -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentKeepAwake

    AtolyeSettingsSection(title = stringResource(R.string.keepawake_mode)) {
        ModeOptionRow(
            title = stringResource(R.string.keepawake_mode_manual),
            description = stringResource(R.string.keepawake_mode_manual_desc),
            icon = Icons.Default.PowerSettingsNew,
            selected = mode == KeepAwakeKeys.MODE_MANUAL,
            onClick = { onModeChange(KeepAwakeKeys.MODE_MANUAL) }
        )
        HorizontalDivider()
        ModeOptionRow(
            title = stringResource(R.string.keepawake_mode_timer),
            description = stringResource(R.string.keepawake_mode_timer_desc),
            icon = Icons.Default.Timer,
            selected = mode == KeepAwakeKeys.MODE_TIMER,
            onClick = { onModeChange(KeepAwakeKeys.MODE_TIMER) }
        )
        if (mode == KeepAwakeKeys.MODE_TIMER) {
            KeepAwakeDurationClock(
                durationMinutes = timerDuration,
                accent = accent,
                onDurationChange = onTimerChange
            )
        }
        HorizontalDivider()
        ModeOptionRow(
            title = stringResource(R.string.keepawake_mode_infinite),
            description = stringResource(R.string.keepawake_mode_infinite_desc),
            icon = Icons.Default.TimerOff,
            selected = mode == KeepAwakeKeys.MODE_INFINITE,
            onClick = { onModeChange(KeepAwakeKeys.MODE_INFINITE) }
        )
        HorizontalDivider()
        ModeOptionRow(
            title = stringResource(R.string.keepawake_mode_app_based),
            description = stringResource(R.string.keepawake_mode_app_based_desc),
            icon = Icons.Default.Apps,
            selected = mode == KeepAwakeKeys.MODE_APP_BASED,
            onClick = { onModeChange(KeepAwakeKeys.MODE_APP_BASED) },
            warning = if (!hasUsageStats) {
                stringResource(R.string.usage_stats_permission_needed)
            } else {
                null
            }
        )
    }
}

/** Two-ring duration dial: hours on the outer ring and minutes on the inner ring. */
@Composable
private fun KeepAwakeDurationClock(
    durationMinutes: Int,
    accent: androidx.compose.ui.graphics.Color,
    onDurationChange: (Int) -> Unit
) {
    val safeDuration = durationMinutes.coerceIn(1, 11 * 60 + 55)
    val hour = safeDuration / 60
    val minute = (safeDuration % 60 / 5) * 5
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val foreground = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
    ) {
        Text(
            text = "%02d saat  :  %02d dk".format(hour, minute),
            style = AtolyeTextStyles.CardTitle().copy(color = accent)
        )
        Text(
            text = "Dış halka: saat   •   İç halka: dakika",
            style = AtolyeTextStyles.Caption()
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val diameter = maxWidth.coerceAtMost(320.dp)
            Canvas(
                modifier = Modifier
                    .size(diameter)
                    .aspectRatio(1f)
                    .pointerInput(hour, minute) {
                        detectTapGestures { tap ->
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = tap.x - centerX
                            val dy = tap.y - centerY
                            val distance = hypot(dx, dy)
                            val angle = (Math.toDegrees(atan2(dx, -dy).toDouble()) + 360.0) % 360.0
                            if (distance > minOf(size.width, size.height) * 0.30f) {
                                val selectedHour = (angle / 30.0).roundToInt() % 12
                                onDurationChange((selectedHour * 60 + minute).coerceIn(1, 11 * 60 + 55))
                            } else {
                                val selectedMinute = ((angle / 30.0).roundToInt() % 12) * 5
                                onDurationChange((hour * 60 + selectedMinute).coerceIn(1, 11 * 60 + 55))
                            }
                        }
                    }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val scale = size.minDimension
                val outerRadius = scale * 0.40f
                val innerRadius = scale * 0.23f
                drawCircle(surface, outerRadius, center, style = Stroke(width = scale * 0.004f))
                drawCircle(surface, innerRadius, center, style = Stroke(width = scale * 0.004f))

                val handAngle = Math.toRadians(hour * 30.0 - 90.0)
                val handEnd = Offset(
                    center.x + (outerRadius * 0.74f * cos(handAngle)).toFloat(),
                    center.y + (outerRadius * 0.74f * sin(handAngle)).toFloat()
                )
                drawLine(accent, center, handEnd, strokeWidth = scale * 0.012f, cap = StrokeCap.Round)
                drawCircle(accent, scale * 0.025f, center)
                drawCircle(accent.copy(alpha = 0.18f), scale * 0.07f, handEnd)

                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                }
                for (i in 0 until 12) {
                    val angle = Math.toRadians(i * 30.0 - 90.0)
                    val hourPoint = Offset(
                        center.x + (outerRadius * 0.87f * cos(angle)).toFloat(),
                        center.y + (outerRadius * 0.87f * sin(angle)).toFloat()
                    )
                    paint.color = if (i == hour) accent.toArgb() else foreground.toArgb()
                    paint.textSize = scale * 0.052f
                    drawContext.canvas.nativeCanvas.drawText(i.toString(), hourPoint.x, hourPoint.y + paint.textSize * 0.34f, paint)

                    val minuteValue = i * 5
                    val minutePoint = Offset(
                        center.x + (innerRadius * 0.82f * cos(angle)).toFloat(),
                        center.y + (innerRadius * 0.82f * sin(angle)).toFloat()
                    )
                    paint.color = if (minuteValue == minute) accent.toArgb() else muted.toArgb()
                    paint.textSize = scale * 0.040f
                    drawContext.canvas.nativeCanvas.drawText("%02d".format(minuteValue), minutePoint.x, minutePoint.y + paint.textSize * 0.34f, paint)
                }
            }
        }
    }
}

@Composable
private fun ModeOptionRow(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    warning: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = AtolyeSpacing.InsetXs),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = AtolyeTextStyles.BodyMedium())
                Text(text = description, style = AtolyeTextStyles.Caption())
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

@Composable
private fun AppSelectionSummaryCard(
    selectedCount: Int,
    hasUsageStats: Boolean,
    onOpenSettings: () -> Unit,
    onRequestUsage: () -> Unit
) {
    com.atolye.design.AtolyeCard(
        modifier = Modifier.fillMaxWidth(),
        variant = com.atolye.design.AtolyeCardVariant.Secondary
    ) {
        Column(
            modifier = Modifier.padding(AtolyeSpacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            Text(
                text = stringResource(R.string.keepawake_app_list),
                style = AtolyeTextStyles.SectionHeader()
            )
            Text(
                text = stringResource(R.string.keepawake_selected_apps_count, selectedCount),
                style = AtolyeTextStyles.Caption()
            )
            if (!hasUsageStats) {
                Text(
                    text = stringResource(R.string.usage_stats_permission_needed),
                    style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning)
                )
            }
            TextButton(
                onClick = if (hasUsageStats) onOpenSettings else onRequestUsage
            ) {
                Text(
                    text = if (hasUsageStats) {
                        stringResource(R.string.keepawake_select_apps)
                    } else {
                        stringResource(R.string.open_usage_stats_settings)
                    }
                )
            }
        }
    }
}

@Composable
private fun KeepAwakeSettingsCard(
    showNotification: Boolean,
    onShowNotificationChange: (Boolean) -> Unit,
    quickSettings: Boolean,
    onQuickSettingsChange: (Boolean) -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentKeepAwake

    AtolyeSettingsSection(title = stringResource(R.string.settings)) {
        AtolyeSwitchRow(
            title = stringResource(R.string.keepawake_show_notification),
            description = stringResource(R.string.keepawake_show_notification_desc),
            checked = showNotification,
            onCheckedChange = onShowNotificationChange,
            accent = accent
        )
        AtolyeSwitchRow(
            title = stringResource(R.string.keepawake_quick_settings),
            description = stringResource(R.string.keepawake_quick_settings_desc),
            checked = quickSettings,
            onCheckedChange = onQuickSettingsChange,
            accent = accent
        )
    }
}

@Composable
private fun KeepAwakePermissionsCard(
    permissions: KeepAwakePermissionState,
    onRequestOverlay: () -> Unit,
    onRequestUsage: () -> Unit
) {
    AtolyeSettingsSection(title = stringResource(R.string.keepawake_permissions_title)) {
        PermissionRow(
            title = stringResource(R.string.overlay_permission_required),
            description = stringResource(R.string.permission_system_alert_window_desc),
            granted = permissions.hasOverlay,
            onRequest = onRequestOverlay
        )
        HorizontalDivider()
        PermissionRow(
            title = stringResource(R.string.permission_usage_stats_title),
            description = stringResource(R.string.permission_usage_stats_desc),
            granted = permissions.hasUsageStats,
            onRequest = onRequestUsage
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (granted) AtolyeColorTokens.StatusRunning else AtolyeColorTokens.StatusWarning,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = AtolyeTextStyles.BodyMedium())
            Text(text = description, style = AtolyeTextStyles.Caption())
        }
        if (!granted) {
            TextButton(onClick = onRequest) {
                Text(stringResource(R.string.open_overlay_settings))
            }
        }
    }
}

@Composable
private fun KeepAwakeInfoCard() {
    AtolyeInfoCard(
        title = stringResource(R.string.about_this_plugin),
        text = stringResource(R.string.keepawake_info_text)
    )
}

private fun isIgnoringBatteryOpt(context: Context): Boolean {
    val pm = context.getSystemService(PowerManager::class.java) ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun openBatteryOptSettings(context: Context) {
    val intents = listOf(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).setData(Uri.parse("package:${context.packageName}")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    )
    for (i in intents) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(i) }.isSuccess) return
    }
}

private fun openAppLaunchOrInfo(context: Context) {
    val pkg = context.packageName
    val intents = listOf(
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity"),
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.parse("package:$pkg"))
    )
    for (i in intents) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(i) }.isSuccess) return
    }
}

@Composable
private fun AppSelectionRow(
    app: LaunchableApp,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = app.label, style = AtolyeTextStyles.BodyMedium())
            Text(
                text = app.packageName,
                style = AtolyeTextStyles.Caption().copy(fontSize = 10.sp)
            )
        }
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onClick() }
        )
    }
}

@Composable
private fun modeDescription(mode: Int): String = when (mode) {
    KeepAwakeKeys.MODE_TIMER -> stringResource(R.string.keepawake_mode_timer_desc)
    KeepAwakeKeys.MODE_INFINITE -> stringResource(R.string.keepawake_mode_infinite_desc)
    KeepAwakeKeys.MODE_APP_BASED -> stringResource(R.string.keepawake_mode_app_based_desc)
    else -> stringResource(R.string.keepawake_mode_manual_desc)
}

@Composable
private fun rememberKeepAwakePermissions(): KeepAwakePermissionState {
    val context = LocalContext.current
    var state by remember {
        mutableStateOf(
            KeepAwakePermissionState(
                hasOverlay = KeepAwakePermissions.canDrawOverlays(context),
                hasUsageStats = KeepAwakePermissions.hasUsageStats(context)
            )
        )
    }

    AtolyeOnResume {
        state = KeepAwakePermissionState(
            hasOverlay = KeepAwakePermissions.canDrawOverlays(context),
            hasUsageStats = KeepAwakePermissions.hasUsageStats(context)
        )
    }

    return state
}

/** Android 13+ için bildirim izni ister. */
@Composable
fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** Eklenti içeriğini Atölye teması ile sarar. */
@Composable
fun KeepAwakeTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val themeType = remember(context) { AtolyeThemeStore.read(context) }
    AtolyeTheme(themeType = themeType) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}

fun openKeepAwakeSettings(context: Context) {
    context.startActivity(Intent(context, KeepAwakeSettingsActivity::class.java))
}