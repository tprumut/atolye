package com.toolbox.plugin.sessecici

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.atolye.design.AtolyeButton
import com.atolye.design.AtolyeButtonVariant
import com.atolye.design.AtolyeInfoCard
import com.atolye.design.AtolyeReliableWorkCard
import com.atolye.design.AtolyeOnResume

@Composable
fun SesSeciciTheme(content: @Composable () -> Unit) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesSeciciScreen(settings: PluginSettingsManager, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val pluginId = SesSeciciKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentSesSecici

    val notifEnabled by settings.observeBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, true).collectAsState()
    val autoApply by settings.observeBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, true).collectAsState()
    val experimental by settings.observeBoolean(pluginId, SesSeciciKeys.EXPERIMENTAL_APP_AUDIO, false).collectAsState()

    var devices by remember { mutableStateOf<List<OutputDeviceUi>>(emptyList()) }
    var currentVolume by remember { mutableIntStateOf(SesSeciciAudio.currentMusicVolume(context)) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    val unsupportedMsg = stringResource(R.string.switch_unsupported)

    fun refresh() {
        devices = SesSeciciAudio.listOutputDevices(context, settings)
        currentVolume = SesSeciciAudio.currentMusicVolume(context)
    }

    LaunchedEffect(refreshTick) { refresh() }
    AtolyeOnResume { refresh(); SesSeciciDeviceService.start(context) }
    LaunchedEffect(Unit) {
        while (true) { delay(2000); refresh() }
    }
    RequestNotifPermissionIfNeeded()

    AtolyeScaffold(
        title = stringResource(R.string.plugin_sessecici_name),
        subtitle = stringResource(R.string.plugin_sessecici_short),
        actions = {
            IconButton(onClick = { refreshTick++ }) { Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh)) }
            IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings)) }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
        ) {
            item {
                Text(
                    text = stringResource(R.string.section_outputs),
                    style = AtolyeTextStyles.SectionHeader()
                )
                Text(
                    text = stringResource(R.string.section_outputs_desc),
                    style = AtolyeTextStyles.Caption()
                )
            }

            if (devices.isEmpty()) {
                item { AtolyeInfoCard(text = stringResource(R.string.no_devices), title = "Bilgi") }
            } else {
                items(devices, key = { it.key }) { d ->
                    SesSeciciDeviceCard(
                        device = d,
                        currentVolume = currentVolume,
                        onVolumeChange = { v ->
                            currentVolume = v
                            SesSeciciAudio.setMusicVolume(context, v)
                            if (d.remember) SesSeciciAudio.saveDeviceVolume(settings, d.key, v, true)
                        },
                        onRememberChange = { rem ->
                            SesSeciciAudio.saveDeviceVolume(settings, d.key, currentVolume, rem)
                            refresh()
                        },
                        onSelect = {
                            val (ok, _) = SesSeciciAudio.trySwitchOutput(context, d.info)
                            message = if (ok) null else unsupportedMsg
                            refresh()
                        }
                    )
                }
            }

            item { message?.let { Text(it, style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.error)) } }
            item { AtolyeInfoCard(text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) stringResource(R.string.switch_hint_api31) else stringResource(R.string.switch_hint_legacy), title = "İpucu") }

            item {
                Text(
                    text = stringResource(R.string.section_app_audio),
                    style = AtolyeTextStyles.SectionHeader()
                )
                Text(
                    text = stringResource(R.string.section_app_audio_desc),
                    style = AtolyeTextStyles.Caption()
                )
            }

            item {
                com.atolye.design.AtolyeCard(
                    modifier = Modifier.fillMaxWidth(),
                    variant = com.atolye.design.AtolyeCardVariant.Secondary
                ) {
                    Column(
                        modifier = Modifier.padding(AtolyeSpacing.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                            Text(stringResource(R.string.app_audio_experimental), style = AtolyeTextStyles.CardTitle())
                        }
                        if (!experimental) {
                            Text(stringResource(R.string.app_audio_unsupported), style = AtolyeTextStyles.BodySmall().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(stringResource(R.string.app_audio_limited), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            AtolyeButton(
                                onClick = { settings.putBoolean(pluginId, SesSeciciKeys.EXPERIMENTAL_APP_AUDIO, true) },
                                variant = AtolyeButtonVariant.Outlined
                            ) {
                                Text("Denemeyi Göster")
                            }
                        } else {
                            val count = try { SesSeciciAudio.audioManager(context).activePlaybackConfigurations.size } catch (_: Throwable) { 0 }
                            Text(stringResource(R.string.app_audio_limited), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(
                                if (count > 0) "Algılanan aktif oynatma oturumu: $count (uygulama bazlı ayrı ses seviyesi bu cihazda sistemce desteklenmiyor; çökme önlemek için kontrol devre dışı)." else stringResource(R.string.app_audio_no_apps),
                                style = AtolyeTextStyles.BodySmall()
                            )
                            Text(stringResource(R.string.app_audio_unsupported), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.error))
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.section_settings),
                    style = AtolyeTextStyles.SectionHeader()
                )
                Text(
                    text = stringResource(R.string.section_settings_desc),
                    style = AtolyeTextStyles.Caption()
                )
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.section_settings)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.auto_apply_on_connect),
                        description = stringResource(R.string.auto_apply_on_connect_desc),
                        checked = autoApply,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, it)
                            SesSeciciDeviceService.start(context)
                        },
                        accent = accent
                    )
                    HorizontalDivider()
                    AtolyeSwitchRow(
                        title = stringResource(R.string.notification_enabled),
                        description = stringResource(R.string.notification_enabled_desc),
                        checked = notifEnabled,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, it)
                            if (it) SesSeciciDeviceService.start(context) else SesSeciciDeviceService.refresh(context)
                            SesSeciciDeviceService.start(context)
                        },
                        accent = accent
                    )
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

@Composable
private fun SesSeciciDeviceCard(
    device: OutputDeviceUi,
    currentVolume: Int,
    onVolumeChange: (Int) -> Unit,
    onRememberChange: (Boolean) -> Unit,
    onSelect: () -> Unit
) {
    val accent = AtolyeColorTokens.PluginAccentSesSecici

    com.atolye.design.AtolyeCard(
        modifier = Modifier.fillMaxWidth(),
        variant = com.atolye.design.AtolyeCardVariant.Primary,
        accent = accent
    ) {
        Column(
            modifier = Modifier.padding(AtolyeSpacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.name, style = AtolyeTextStyles.CardTitle())
                    Text(device.typeLabel + if (device.isCurrent) " • ${stringResource(R.string.active_output)}" else "", style = AtolyeTextStyles.Caption())
                }
                AtolyeButton(
                    onClick = onSelect,
                    variant = AtolyeButtonVariant.Outlined
                ) { Text("Seç") }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ses", style = AtolyeTextStyles.Caption())
                Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                Slider(value = currentVolume.toFloat(), onValueChange = { onVolumeChange(it.toInt()) }, valueRange = 0f..device.maxVolume.toFloat(), modifier = Modifier.weight(1f))
                Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                Text("$currentVolume/${device.maxVolume}", style = AtolyeTextStyles.Caption())
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.remember_device), style = AtolyeTextStyles.BodySmall())
                    Text(stringResource(R.string.remember_device_desc), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
                Switch(checked = device.remember, onCheckedChange = onRememberChange)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesSeciciSettingsScreen(settings: PluginSettingsManager, onBack: () -> Unit) {
    val context = LocalContext.current
    val pluginId = SesSeciciKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentSesSecici

    val notifEnabled by settings.observeBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, true).collectAsState()
    val autoApply by settings.observeBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, true).collectAsState()

    AtolyeScaffold(
        title = stringResource(R.string.sessecici_settings_title),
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
                AtolyeSettingsSection(title = stringResource(R.string.section_settings)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.auto_apply_on_connect),
                        description = stringResource(R.string.auto_apply_on_connect_desc),
                        checked = autoApply,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, it); SesSeciciDeviceService.start(context)
                        },
                        accent = accent
                    )
                    HorizontalDivider()
                    AtolyeSwitchRow(
                        title = stringResource(R.string.notification_enabled),
                        description = stringResource(R.string.notification_enabled_desc),
                        checked = notifEnabled,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, it); SesSeciciDeviceService.start(context)
                        },
                        accent = accent
                    )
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

@Composable
private fun RequestNotifPermissionIfNeeded() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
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
fun openSesSeciciSettings(context: Context) {
    context.startActivity(Intent(context, SesSeciciSettingsActivity::class.java))
}