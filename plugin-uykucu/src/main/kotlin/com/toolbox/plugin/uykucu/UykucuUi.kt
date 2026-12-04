package com.toolbox.plugin.uykucu

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.delay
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

@Composable
fun UykucuTheme(content: @Composable () -> Unit) {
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

data class UykucuPerms(
    val accessibility: Boolean,
    val exactAlarm: Boolean,
    val notifications: Boolean
)

@Composable
private fun rememberPerms(): UykucuPerms {
    val context = LocalContext.current
    var perms by remember {
        mutableStateOf(
            UykucuPerms(
                accessibility = UykucuPermissions.isAccessibilityEnabled(context),
                exactAlarm = UykucuPermissions.canScheduleExactAlarms(context),
                notifications = UykucuPermissions.hasNotificationPermission(context)
            )
        )
    }
    AtolyeOnResume {
        perms = UykucuPerms(
            accessibility = UykucuPermissions.isAccessibilityEnabled(context),
            exactAlarm = UykucuPermissions.canScheduleExactAlarms(context),
            notifications = UykucuPermissions.hasNotificationPermission(context)
        )
    }
    return perms
}

@Composable
fun RequestNotificationPermissionIfNeeded() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )
    LaunchedEffect(Unit) {
        if (!UykucuPermissions.hasNotificationPermission(context)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UykucuScreen(
    settings: PluginSettingsManager,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val pluginId = UykucuKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentUykucu
    val perms = rememberPerms()

    val running by settings.observeBoolean(pluginId, UykucuKeys.TIMER_RUNNING, false).collectAsState()
    val endTime by settings.observeLongFlow(pluginId, UykucuKeys.TIMER_END_TIME, 0L).collectAsState()
    val rememberLast by settings.observeBoolean(pluginId, UykucuKeys.REMEMBER_LAST_DURATION, true).collectAsState()
    val lastDuration by settings.observeInt(pluginId, UykucuKeys.LAST_DURATION_MINUTES, UykucuKeys.DEFAULT_DURATION_MINUTES).collectAsState()

    var selectedMinutes by remember(lastDuration, rememberLast) {
        mutableStateOf(if (rememberLast) lastDuration.coerceAtLeast(1) else UykucuKeys.DEFAULT_DURATION_MINUTES)
    }
    var customText by remember { mutableStateOf("") }
    var showAccessibilityDialog by remember { mutableStateOf(false) }
    var showExactAlarmDialog by remember { mutableStateOf(false) }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(running, endTime) {
        while (running) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val remaining = (endTime - now).coerceAtLeast(0L)
    val actuallyRunning = running && endTime > now

    RequestNotificationPermissionIfNeeded()

    if (showAccessibilityDialog) {
        InfoDialog(
            title = stringResource(R.string.accessibility_permission_explanation_title),
            text = stringResource(R.string.accessibility_permission_explanation_text),
            confirm = stringResource(R.string.open_settings),
            onConfirm = {
                showAccessibilityDialog = false
                UykucuPermissions.openAccessibilitySettings(context)
            },
            onDismiss = { showAccessibilityDialog = false }
        )
    }
    if (showExactAlarmDialog) {
        InfoDialog(
            title = stringResource(R.string.exact_alarm_permission_explanation_title),
            text = stringResource(R.string.exact_alarm_permission_explanation_text),
            confirm = stringResource(R.string.open_settings),
            onConfirm = {
                showExactAlarmDialog = false
                UykucuPermissions.openExactAlarmSettings(context)
            },
            onDismiss = { showExactAlarmDialog = false }
        )
    }

    AtolyeScaffold(
        title = stringResource(R.string.plugin_uykucu_name),
        subtitle = stringResource(R.string.plugin_uykucu_short),
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.uykucu_settings_title))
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
            if (actuallyRunning) {
                item {
                    UykucuRunningCard(
                        remainingMs = remaining,
                        onCancel = { UykucuTimerService.cancel(context) },
                        onExtend = { UykucuTimerService.extend(context) }
                    )
                }
            } else {
                item {
                    UykucuDurationPickerCard(
                        selectedMinutes = selectedMinutes,
                        customText = customText,
                        onSelectPreset = { m ->
                            selectedMinutes = m
                            customText = ""
                        },
                        onCustomChange = { v ->
                            customText = v.filter { it.isDigit() }.take(3)
                            customText.toIntOrNull()?.let { if (it > 0) selectedMinutes = it }
                        },
                        onStart = {
                            val minutes = customText.toIntOrNull()?.takeIf { it > 0 } ?: selectedMinutes
                            if (!perms.accessibility) showAccessibilityDialog = true
                            if (!perms.exactAlarm) showExactAlarmDialog = true
                            UykucuTimerService.start(context, minutes)
                        }
                    )
                }
            }

            item {
                UykucuPermissionStatusCard(
                    perms = perms,
                    onOpenAccessibility = { showAccessibilityDialog = true },
                    onOpenExactAlarm = { showExactAlarmDialog = true }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UykucuDurationPickerCard(
    selectedMinutes: Int,
    customText: String,
    onSelectPreset: (Int) -> Unit,
    onCustomChange: (String) -> Unit,
    onStart: () -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentUykucu

    com.atolye.design.AtolyeCard(
        modifier = Modifier.fillMaxWidth(),
        variant = com.atolye.design.AtolyeCardVariant.Highlight,
        accent = accent
    ) {
        Column(modifier = Modifier.padding(AtolyeSpacing.CardPadding), verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd)) {
            Text(
                text = stringResource(R.string.uykucu_select_duration),
                style = AtolyeTextStyles.SectionHeader()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.ChipGap), verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.ChipGap)) {
                UykucuKeys.PRESET_MINUTES.forEach { m ->
                    AtolyeFilterChip(
                        selected = selectedMinutes == m && customText.isBlank(),
                        onClick = { onSelectPreset(m) },
                        label = stringResource(R.string.uykucu_minutes_short, m),
                        accent = accent
                    )
                }
            }
            OutlinedTextField(
                value = customText,
                onValueChange = onCustomChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.uykucu_custom_duration)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            AtolyeButton(
                onClick = onStart,
                variant = AtolyeButtonVariant.Primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(stringResource(R.string.uykucu_start), style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun UykucuRunningCard(
    remainingMs: Long,
    onCancel: () -> Unit,
    onExtend: () -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentUykucu

    com.atolye.design.AtolyeCard(
        modifier = Modifier.fillMaxWidth(),
        variant = com.atolye.design.AtolyeCardVariant.Highlight,
        accent = accent
    ) {
        Column(
            modifier = Modifier.padding(AtolyeSpacing.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd)
        ) {
            Text(
                text = stringResource(R.string.uykucu_remaining),
                style = AtolyeTextStyles.BodyLarge()
            )
            Text(
                text = UykucuFormat.remaining(remainingMs),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.Center
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd)) {
                AtolyeButton(
                    onClick = onExtend,
                    variant = AtolyeButtonVariant.Outlined,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.uykucu_extend_5)) }
                AtolyeButton(
                    onClick = onCancel,
                    variant = AtolyeButtonVariant.Destructive,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.uykucu_cancel)) }
            }
        }
    }
}

@Composable
private fun UykucuPermissionStatusCard(
    perms: UykucuPerms,
    onOpenAccessibility: () -> Unit,
    onOpenExactAlarm: () -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentUykucu

    AtolyeSettingsSection(title = stringResource(R.string.uykucu_permissions_title)) {
        PermissionRow(
            title = stringResource(R.string.permission_accessibility_title),
            ok = perms.accessibility,
            onClick = onOpenAccessibility
        )
        HorizontalDivider()
        PermissionRow(
            title = stringResource(R.string.permission_exact_alarm_title),
            ok = perms.exactAlarm,
            onClick = onOpenExactAlarm
        )
        HorizontalDivider()
        PermissionRow(
            title = stringResource(R.string.permission_post_notifications_title),
            ok = perms.notifications,
            onClick = {}
        )
        if (!perms.accessibility) {
            Text(
                text = stringResource(R.string.uykucu_accessibility_missing),
                style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning)
            )
        }
        if (!perms.exactAlarm) {
            Text(
                text = stringResource(R.string.uykucu_exact_alarm_missing),
                style = AtolyeTextStyles.Caption().copy(color = AtolyeColorTokens.StatusWarning)
            )
        }
    }
}

@Composable
private fun PermissionRow(title: String, ok: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (ok) AtolyeColorTokens.StatusRunning else AtolyeColorTokens.StatusWarning
        )
        Spacer(modifier = Modifier.width(AtolyeSpacing.IconTextGap))
        Text(text = title, modifier = Modifier.weight(1f), style = AtolyeTextStyles.BodyMedium())
        if (!ok) {
            TextButton(onClick = onClick) { Text(stringResource(R.string.open_settings)) }
        }
    }
}

@Composable
private fun InfoDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.uykucu_cancel)) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UykucuSettingsScreen(
    settings: PluginSettingsManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pluginId = UykucuKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentUykucu
    val perms = rememberPerms()

    val closeApps by settings.observeBoolean(pluginId, UykucuKeys.CLOSE_APPS_ENABLED, true).collectAsState()
    val stopMedia by settings.observeBoolean(pluginId, UykucuKeys.STOP_MEDIA_ENABLED, true).collectAsState()
    val rememberLast by settings.observeBoolean(pluginId, UykucuKeys.REMEMBER_LAST_DURATION, true).collectAsState()

    var showAccessibilityDialog by remember { mutableStateOf(false) }
    var showExactAlarmDialog by remember { mutableStateOf(false) }

    if (showAccessibilityDialog) {
        InfoDialog(
            title = stringResource(R.string.accessibility_permission_explanation_title),
            text = stringResource(R.string.accessibility_permission_explanation_text),
            confirm = stringResource(R.string.open_settings),
            onConfirm = { showAccessibilityDialog = false; UykucuPermissions.openAccessibilitySettings(context) },
            onDismiss = { showAccessibilityDialog = false }
        )
    }
    if (showExactAlarmDialog) {
        InfoDialog(
            title = stringResource(R.string.exact_alarm_permission_explanation_title),
            text = stringResource(R.string.exact_alarm_permission_explanation_text),
            confirm = stringResource(R.string.open_settings),
            onConfirm = { showExactAlarmDialog = false; UykucuPermissions.openExactAlarmSettings(context) },
            onDismiss = { showExactAlarmDialog = false }
        )
    }

    AtolyeScaffold(
        title = stringResource(R.string.uykucu_settings_title),
        showBackButton = true,
        onBack = onBack,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
        ) {
            item {
                AtolyeSettingsSection(title = stringResource(R.string.uykucu_settings_title)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.uykucu_stop_media),
                        description = stringResource(R.string.uykucu_stop_media_desc),
                        checked = stopMedia,
                        onCheckedChange = { settings.putBoolean(pluginId, UykucuKeys.STOP_MEDIA_ENABLED, it) },
                        accent = accent
                    )
                    HorizontalDivider()
                    AtolyeSwitchRow(
                        title = stringResource(R.string.uykucu_close_apps),
                        description = stringResource(R.string.uykucu_close_apps_desc),
                        checked = closeApps,
                        onCheckedChange = { settings.putBoolean(pluginId, UykucuKeys.CLOSE_APPS_ENABLED, it) },
                        accent = accent
                    )
                    HorizontalDivider()
                    AtolyeSwitchRow(
                        title = stringResource(R.string.uykucu_remember_last),
                        description = stringResource(R.string.uykucu_remember_last_desc),
                        checked = rememberLast,
                        onCheckedChange = { settings.putBoolean(pluginId, UykucuKeys.REMEMBER_LAST_DURATION, it) },
                        accent = accent
                    )
                }
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.uykucu_permissions_title)) {
                    PermissionRow(stringResource(R.string.permission_accessibility_title), perms.accessibility) { showAccessibilityDialog = true }
                    HorizontalDivider()
                    PermissionRow(stringResource(R.string.permission_exact_alarm_title), perms.exactAlarm) { showExactAlarmDialog = true }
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
        }
    }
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

/** Ana Activity'den ayarları açmak için. */
fun openUykucuSettings(context: Context) {
    context.startActivity(Intent(context, UykucuSettingsActivity::class.java))
}

// Extension to observe Long as StateFlow-like convenience using polling-free approach not available;
// PluginSettingsManager has no observeLong, so implement simple one-shot+OnResume refresh via remember.
@Composable
private fun PluginSettingsManager.observeLongFlow(pluginId: String, key: String, default: Long): kotlinx.coroutines.flow.StateFlow<Long> {
    // Fallback: create a MutableStateFlow updated on resume ticks by reading directly is complex here.
    // Instead, use a simple holder refreshed on resume; but easier: wrap with remember+LaunchedEffect.
    // However to keep API simple we emulate: not used as true flow elsewhere except collectAsState.
    // We'll provide a tiny wrapper.
    return remember(pluginId, key) {
        kotlinx.coroutines.flow.MutableStateFlow(getLong(pluginId, key, default))
    }.also { flow ->
        // Periodically sync from prefs while screen active
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, pluginId, key) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    flow.value = getLong(pluginId, key, default)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        LaunchedEffect(pluginId, key) {
            while (true) {
                flow.value = getLong(pluginId, key, default)
                delay(1000)
            }
        }
    }
}