package com.toolbox.plugin.sessecici

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.toolbox.plugin.PluginSettingsManager
import kotlinx.coroutines.delay

private val SoundPanelColors = darkColorScheme(
    primary = Color(0xFF5B9FF5),
    onPrimary = Color(0xFF071B33),
    primaryContainer = Color(0xFF26384F),
    onPrimaryContainer = Color(0xFFD8E8FF),
    background = Color(0xFF151619),
    onBackground = Color(0xFFF2F2F4),
    surface = Color(0xFF1A1B1F),
    onSurface = Color(0xFFF2F2F4),
    surfaceVariant = Color(0xFF25262B),
    onSurfaceVariant = Color(0xFFB5B7BF),
    outline = Color(0xFF41434B),
    outlineVariant = Color(0xFF303137)
)

@Composable
fun SesSeciciTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SoundPanelColors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}

@Composable
private fun ObserveResume(onResume: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResume by rememberUpdatedState(onResume)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) currentOnResume()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesSeciciScreen(settings: PluginSettingsManager, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    var devices by remember { mutableStateOf<List<OutputDeviceUi>>(emptyList()) }
    var sessions by remember { mutableStateOf<List<SesSeciciMediaSession>>(emptyList()) }
    var mediaAccess by remember { mutableStateOf(SesSeciciMediaSessions.hasNotificationAccess(context)) }
    var currentVolume by remember { mutableIntStateOf(SesSeciciAudio.currentMusicVolume(context)) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var routeMessage by remember { mutableStateOf<String?>(null) }
    val maxVolume = SesSeciciAudio.maxMusicVolume(context).coerceAtLeast(1)

    fun refresh() {
        devices = SesSeciciAudio.listOutputDevices(context, settings)
        currentVolume = SesSeciciAudio.currentMusicVolume(context)
        mediaAccess = SesSeciciMediaSessions.hasNotificationAccess(context)
        sessions = SesSeciciMediaSessions.activeSessions(context)
    }

    LaunchedEffect(refreshTick) { refresh() }
    LaunchedEffect(Unit) {
        while (true) {
            refresh()
            delay(1_000)
        }
    }
    ObserveResume {
        refresh()
        SesSeciciDeviceService.start(context)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.sessecici_screen_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { (context as? Activity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    Text(
                        text = stringResource(R.string.media_playing_count, sessions.count { it.isPlaying }),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    IconButton(onClick = { refreshTick++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(scaffoldPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                MasterVolumeControl(
                    currentVolume = currentVolume,
                    maxVolume = maxVolume,
                    onVolumeChange = { value ->
                        currentVolume = value.toInt()
                        SesSeciciAudio.setMusicVolume(context, value.toInt())
                    }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    devices.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { device ->
                                OutputRouteCard(
                                    device = device,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val (ok, _) = SesSeciciAudio.trySwitchOutput(context, device.info)
                                        routeMessage = if (ok) {
                                            context.getString(R.string.route_request_sent)
                                        } else {
                                            context.getString(R.string.route_system_managed)
                                        }
                                        refresh()
                                    }
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    if (devices.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_devices),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    routeMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.media_section_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            item {
                if (!mediaAccess) {
                    MediaAccessCard(onOpenSettings = {
                        SesSeciciMediaSessions.openNotificationAccessSettings(context)
                    })
                } else if (sessions.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(26.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = stringResource(R.string.no_active_media),
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(28.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            sessions.forEachIndexed { index, session ->
                                MediaSessionRow(session = session)
                                if (index < sessions.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 66.dp, end = 58.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                TextButton(
                    onClick = { SesSeciciMediaSessions.openSystemSoundSettings(context) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(stringResource(R.string.open_system_sound_settings), fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun MasterVolumeControl(
    currentVolume: Int,
    maxVolume: Int,
    onVolumeChange: (Float) -> Unit
) {
    val percent = (currentVolume * 100f / maxVolume).toInt().coerceIn(0, 100)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.VolumeUp,
                contentDescription = stringResource(R.string.system_media_volume),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(28.dp)
            )
            Slider(
                value = currentVolume.toFloat().coerceIn(0f, maxVolume.toFloat()),
                onValueChange = onVolumeChange,
                valueRange = 0f..maxVolume.toFloat(),
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OutputRouteCard(
    device: OutputDeviceUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selected = device.isCurrent
    val background = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
    val border = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = modifier.heightIn(min = 62.dp).clickable(onClick = onClick),
        color = background,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = outputDeviceIcon(device.info),
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun outputDeviceIcon(device: AudioDeviceInfo) = when (device.type) {
    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> Icons.Default.Speaker
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
    AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
    AudioDeviceInfo.TYPE_BLE_HEADSET,
    AudioDeviceInfo.TYPE_BLE_SPEAKER,
    AudioDeviceInfo.TYPE_HEARING_AID -> Icons.Default.Bluetooth
    AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
    AudioDeviceInfo.TYPE_WIRED_HEADSET,
    AudioDeviceInfo.TYPE_USB_HEADSET -> Icons.Default.Headphones
    AudioDeviceInfo.TYPE_USB_DEVICE,
    AudioDeviceInfo.TYPE_USB_ACCESSORY -> Icons.Default.Usb
    else -> Icons.Default.Cast
}

@Composable
private fun MediaAccessCard(onOpenSettings: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(26.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.media_access_required),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.media_access_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onOpenSettings) {
                Text(stringResource(R.string.open_media_access_settings))
            }
        }
    }
}

@Composable
private fun MediaSessionRow(session: SesSeciciMediaSession) {
    var isScrubbing by remember(session.key) { mutableStateOf(false) }
    var localPosition by remember(session.key) { mutableFloatStateOf(session.positionMs.toFloat()) }
    LaunchedEffect(session.positionMs, isScrubbing) {
        if (!isScrubbing) localPosition = session.positionMs.toFloat()
    }
    val duration = session.durationMs.coerceAtLeast(1L)
    val sliderValue = localPosition.coerceIn(0f, duration.toFloat())

    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MediaArtwork(session = session)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text = session.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = session.artist.ifBlank { session.appLabel }
            Text(
                text = if (session.artist.isNotBlank() && session.appLabel.isNotBlank()) "$subtitle · ${session.appLabel}" else subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Slider(
                value = sliderValue,
                onValueChange = {
                    isScrubbing = true
                    localPosition = it
                },
                onValueChangeFinished = {
                    if (session.canSeek) runCatching { session.controller.transportControls.seekTo(localPosition.toLong()) }
                    isScrubbing = false
                },
                enabled = session.canSeek,
                valueRange = 0f..duration.toFloat(),
                modifier = Modifier.fillMaxWidth().height(30.dp)
            )
        }
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            IconButton(
                onClick = {
                    runCatching {
                        if (session.isPlaying) session.controller.transportControls.pause()
                        else session.controller.transportControls.play()
                    }
                },
                enabled = if (session.isPlaying) session.canPause else session.canPlay
            ) {
                Icon(
                    imageVector = if (session.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = stringResource(if (session.isPlaying) R.string.pause_media else R.string.play_media),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MediaArtwork(session: SesSeciciMediaSession) {
    val artwork = session.artwork
    if (artwork != null) {
        androidx.compose.foundation.Image(
            bitmap = artwork.asImageBitmap(),
            contentDescription = stringResource(R.string.media_artwork),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = Modifier.size(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SesSeciciSettingsScreen(settings: PluginSettingsManager, onBack: () -> Unit) {
    val context = LocalContext.current
    val pluginId = SesSeciciKeys.PLUGIN_ID
    val notifEnabled by settings.observeBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, true).collectAsState()
    val autoApply by settings.observeBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, true).collectAsState()
    var mediaAccess by remember { mutableStateOf(SesSeciciMediaSessions.hasNotificationAccess(context)) }
    ObserveResume { mediaAccess = SesSeciciMediaSessions.hasNotificationAccess(context) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.sessecici_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                SettingsPanel(title = stringResource(R.string.section_settings)) {
                    SettingSwitchRow(
                        title = stringResource(R.string.auto_apply_on_connect),
                        description = stringResource(R.string.auto_apply_on_connect_desc),
                        checked = autoApply,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.AUTO_APPLY_ON_CONNECT, it)
                            SesSeciciDeviceService.start(context)
                        },
                    )
                    HorizontalDivider()
                    SettingSwitchRow(
                        title = stringResource(R.string.notification_enabled),
                        description = stringResource(R.string.notification_enabled_desc),
                        checked = notifEnabled,
                        onCheckedChange = {
                            settings.putBoolean(pluginId, SesSeciciKeys.NOTIFICATION_ENABLED, it)
                            SesSeciciDeviceService.start(context)
                        },
                    )
                }
            }

            item {
                SettingsPanel(title = stringResource(R.string.media_section_title)) {
                    Text(
                        text = stringResource(if (mediaAccess) R.string.media_access_granted else R.string.media_access_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { SesSeciciMediaSessions.openNotificationAccessSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.open_media_access_settings))
                    }
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.per_app_volume_limit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SettingsPanel(title = stringResource(R.string.battery_optimization_title)) {
                    val ignoring = isIgnoringBatteryOpt(context)
                    Text(
                        text = stringResource(R.string.battery_opt_status) + ": " + stringResource(
                            if (ignoring) R.string.battery_opt_granted else R.string.battery_opt_not_granted
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (ignoring) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = { openBatteryOptSettings(context) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.open_battery_settings))
                    }
                    OutlinedButton(onClick = { openAppLaunchOrInfo(context) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.open_app_launch))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = MaterialTheme.colorScheme.primary
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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
    for (intent in intents) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(intent) }.isSuccess) return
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
    for (intent in intents) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(intent) }.isSuccess) return
    }
}

/** Ana Activity'den ayarları açmak için. */
fun openSesSeciciSettings(context: Context) {
    context.startActivity(Intent(context, SesSeciciSettingsActivity::class.java))
}
