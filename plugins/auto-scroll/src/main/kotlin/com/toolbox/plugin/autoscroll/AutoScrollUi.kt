package com.toolbox.plugin.autoscroll

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.atolye.design.AtolyeButton
import com.atolye.design.AtolyeButtonVariant
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeChoiceChips
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeInfoCard
import com.atolye.design.AtolyeOnResume
import com.atolye.design.AtolyeScaffold
import com.atolye.design.AtolyeSettingsSection
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeStatusLine
import com.atolye.design.AtolyeSwitchRow
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeTheme
import com.atolye.design.AtolyeThemeStore
import com.toolbox.plugin.PluginSettingsManager

@Composable
fun AutoScrollTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val themeType = remember(context) { AtolyeThemeStore.read(context) }
    AtolyeTheme(themeType = themeType) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoScrollScreen(settings: PluginSettingsManager, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val pluginId = AutoScrollKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentAutoScroll
    val running by settings.observeBoolean(pluginId, AutoScrollKeys.RUNNING, false).collectAsState()
    val overlayVisible by settings.observeBoolean(pluginId, AutoScrollKeys.OVERLAY_VISIBLE, AutoScrollKeys.DEFAULT_OVERLAY_VISIBLE).collectAsState()
    val mode by settings.observeString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.DEFAULT_MODE).collectAsState()
    val direction by settings.observeString(pluginId, AutoScrollKeys.DIRECTION, AutoScrollKeys.DEFAULT_DIRECTION).collectAsState()
    val target by settings.observeString(pluginId, AutoScrollKeys.TARGET, AutoScrollKeys.DEFAULT_TARGET).collectAsState()
    val interval by settings.observeInt(pluginId, AutoScrollKeys.INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_INTERVAL_SECONDS).collectAsState()
    val continuousInterval by settings.observeInt(pluginId, AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS).collectAsState()
    val lastApp by settings.observeString(pluginId, AutoScrollKeys.LAST_APP, "").collectAsState()
    val lastResult by settings.observeString(pluginId, AutoScrollKeys.LAST_RESULT, "").collectAsState()

    var accessibilityOn by remember { mutableStateOf(AutoScrollPermissions.isAccessibilityEnabled(context)) }
    var notificationGranted by remember { mutableStateOf(AutoScrollPermissions.hasNotificationPermission(context)) }
    var overlayPermission by remember { mutableStateOf(AutoScrollPermissions.canDrawOverlays(context)) }

    fun refreshStatus() {
        accessibilityOn = AutoScrollPermissions.isAccessibilityEnabled(context)
        notificationGranted = AutoScrollPermissions.hasNotificationPermission(context)
        overlayPermission = AutoScrollPermissions.canDrawOverlays(context)
        AutoScrollService.publishState(context)
    }
    AtolyeOnResume { refreshStatus() }
    RequestNotificationPermissionIfNeeded { notificationGranted = it }

    fun applySetting(change: () -> Unit) {
        change()
        AutoScrollService.publishState(context)
        if (running) AutoScrollService.refresh(context)
    }
    val intervalOptions = if (mode == AutoScrollKeys.MODE_CONTINUOUS) AutoScrollKeys.CONTINUOUS_INTERVAL_OPTIONS else AutoScrollKeys.INTERVAL_OPTIONS
    val selectedInterval = if (mode == AutoScrollKeys.MODE_CONTINUOUS) continuousInterval.coerceIn(5, 30) else interval

    AtolyeScaffold(
        title = stringResource(R.string.plugin_autoscroll_name),
        subtitle = stringResource(R.string.plugin_autoscroll_short),
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.auto_settings))
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap),
        ) {
            item {
                AutoScrollControlCard(
                    running = running,
                    accessibilityOn = accessibilityOn,
                    notificationGranted = notificationGranted,
                    lastApp = lastApp,
                    lastResult = lastResult,
                    onToggle = {
                        when {
                            !accessibilityOn -> AutoScrollPermissions.openAccessibilitySettings(context)
                            running -> AutoScrollService.stop(context)
                            else -> AutoScrollService.start(context)
                        }
                        refreshStatus()
                    },
                )
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_mode_title)) {
                    AtolyeChoiceChips(
                        options = listOf(
                            AutoScrollKeys.MODE_TIMED to stringResource(R.string.auto_mode_timed),
                            AutoScrollKeys.MODE_CONTINUOUS to stringResource(R.string.auto_mode_continuous),
                        ),
                        selected = mode,
                        onSelect = { selected -> applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, selected) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(
                    title = stringResource(if (mode == AutoScrollKeys.MODE_CONTINUOUS) R.string.auto_continuous_interval_title else R.string.auto_interval_title),
                ) {
                    AtolyeChoiceChips(
                        options = intervalOptions.map { it.toString() to stringResource(R.string.auto_seconds, it) },
                        selected = selectedInterval.toString(),
                        onSelect = { value ->
                            val seconds = value.toIntOrNull() ?: if (mode == AutoScrollKeys.MODE_CONTINUOUS) AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS else AutoScrollKeys.DEFAULT_INTERVAL_SECONDS
                            applySetting {
                                if (mode == AutoScrollKeys.MODE_CONTINUOUS) settings.putInt(pluginId, AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS, seconds)
                                else settings.putInt(pluginId, AutoScrollKeys.INTERVAL_SECONDS, seconds)
                            }
                        },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_direction_title)) {
                    AtolyeChoiceChips(
                        options = listOf(
                            AutoScrollKeys.DIRECTION_UP to stringResource(R.string.auto_direction_up),
                            AutoScrollKeys.DIRECTION_DOWN to stringResource(R.string.auto_direction_down),
                        ),
                        selected = direction,
                        onSelect = { value -> applySetting { settings.putString(pluginId, AutoScrollKeys.DIRECTION, value) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_target_title)) {
                    AtolyeChoiceChips(
                        options = listOf(
                            AutoScrollKeys.TARGET_ACTIVE to stringResource(R.string.auto_target_active),
                            AutoScrollKeys.TARGET_PRIMARY to stringResource(R.string.auto_target_primary),
                            AutoScrollKeys.TARGET_SECONDARY to stringResource(R.string.auto_target_secondary),
                        ),
                        selected = target,
                        onSelect = { value -> applySetting { settings.putString(pluginId, AutoScrollKeys.TARGET, value) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_overlay_title)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.auto_overlay_title),
                        description = stringResource(if (overlayVisible && !overlayPermission) R.string.auto_overlay_permission_needed else R.string.auto_overlay_desc),
                        checked = overlayVisible,
                        onCheckedChange = { wanted ->
                            if (wanted) AutoScrollOverlayService.enable(context) else AutoScrollOverlayService.disable(context)
                            refreshStatus()
                        },
                        accent = accent,
                    )
                }
            }
            item { AutoScrollInfoCard() }
        }
    }
}

@Composable
private fun AutoScrollControlCard(
    running: Boolean,
    accessibilityOn: Boolean,
    notificationGranted: Boolean,
    lastApp: String,
    lastResult: String,
    onToggle: () -> Unit,
) {
    val accent = AtolyeColorTokens.PluginAccentAutoScroll
    AtolyeCard(modifier = Modifier.fillMaxWidth(), variant = AtolyeCardVariant.Highlight, accent = accent) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AtolyeSpacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetMd),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (!accessibilityOn) Icons.AutoMirrored.Filled.Accessible else if (running) Icons.Default.CheckCircle else Icons.Default.Stop,
                    contentDescription = null,
                    tint = if (running) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(if (running) R.string.auto_status_running else R.string.auto_status_ready),
                        style = AtolyeTextStyles.CardTitle().copy(color = if (running) accent else MaterialTheme.colorScheme.onSurface),
                    )
                    Text(
                        text = stringResource(R.string.auto_current_app, lastApp.ifBlank { stringResource(R.string.auto_current_app_unknown) }),
                        style = AtolyeTextStyles.Caption(),
                    )
                }
            }
            AtolyeButton(
                onClick = onToggle,
                variant = if (running) AtolyeButtonVariant.Destructive else AtolyeButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = if (!accessibilityOn) Icons.AutoMirrored.Filled.Accessible else if (running) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(if (!accessibilityOn) R.string.auto_open_accessibility else if (running) R.string.auto_stop else R.string.auto_start),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            AtolyeStatusLine(
                label = stringResource(if (accessibilityOn) R.string.auto_accessibility_enabled else R.string.auto_accessibility_disabled),
                ok = accessibilityOn,
            )
            AtolyeStatusLine(
                label = stringResource(R.string.auto_notification_permission, stringResource(if (notificationGranted) R.string.auto_granted else R.string.auto_not_granted)),
                ok = notificationGranted,
            )
            Text(
                text = stringResource(R.string.auto_last_result, lastResult.ifBlank { stringResource(R.string.auto_status_ready) }),
                style = AtolyeTextStyles.Caption(),
            )
        }
    }
}

@Composable
fun AutoScrollSettingsScreen(settings: PluginSettingsManager, onBack: () -> Unit) {
    val context = LocalContext.current
    val pluginId = AutoScrollKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentAutoScroll
    val mode by settings.observeString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.DEFAULT_MODE).collectAsState()
    val direction by settings.observeString(pluginId, AutoScrollKeys.DIRECTION, AutoScrollKeys.DEFAULT_DIRECTION).collectAsState()
    val target by settings.observeString(pluginId, AutoScrollKeys.TARGET, AutoScrollKeys.DEFAULT_TARGET).collectAsState()
    val interval by settings.observeInt(pluginId, AutoScrollKeys.INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_INTERVAL_SECONDS).collectAsState()
    val continuousInterval by settings.observeInt(pluginId, AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS).collectAsState()
    val overlayVisible by settings.observeBoolean(pluginId, AutoScrollKeys.OVERLAY_VISIBLE, AutoScrollKeys.DEFAULT_OVERLAY_VISIBLE).collectAsState()
    val running by settings.observeBoolean(pluginId, AutoScrollKeys.RUNNING, false).collectAsState()
    val overlayPermission = AutoScrollPermissions.canDrawOverlays(context)

    fun applySetting(change: () -> Unit) {
        change()
        AutoScrollService.publishState(context)
        if (running) AutoScrollService.refresh(context)
    }
    AtolyeScaffold(
        title = stringResource(R.string.autoscroll_settings_title),
        showBackButton = true,
        onBack = onBack,
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap),
        ) {
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_mode_title)) {
                    AtolyeChoiceChips(
                        options = listOf(
                            AutoScrollKeys.MODE_TIMED to stringResource(R.string.auto_mode_timed),
                            AutoScrollKeys.MODE_CONTINUOUS to stringResource(R.string.auto_mode_continuous),
                        ),
                        selected = mode,
                        onSelect = { value -> applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, value) } },
                        accent = accent,
                    )
                    Text(stringResource(R.string.auto_mode_desc), style = AtolyeTextStyles.Caption())
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_interval_title)) {
                    Text(stringResource(R.string.auto_interval_desc), style = AtolyeTextStyles.Caption())
                    AtolyeChoiceChips(
                        options = AutoScrollKeys.INTERVAL_OPTIONS.map { it.toString() to stringResource(R.string.auto_seconds, it) },
                        selected = interval.toString(),
                        onSelect = { value -> applySetting { settings.putInt(pluginId, AutoScrollKeys.INTERVAL_SECONDS, value.toIntOrNull() ?: AutoScrollKeys.DEFAULT_INTERVAL_SECONDS) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_continuous_interval_title)) {
                    Text(stringResource(R.string.auto_continuous_interval_desc), style = AtolyeTextStyles.Caption())
                    AtolyeChoiceChips(
                        options = AutoScrollKeys.CONTINUOUS_INTERVAL_OPTIONS.map { it.toString() to stringResource(R.string.auto_seconds, it) },
                        selected = continuousInterval.coerceIn(5, 30).toString(),
                        onSelect = { value -> applySetting { settings.putInt(pluginId, AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS, (value.toIntOrNull() ?: AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS).coerceIn(5, 30)) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_direction_title)) {
                    Text(stringResource(R.string.auto_direction_desc), style = AtolyeTextStyles.Caption())
                    AtolyeChoiceChips(
                        options = listOf(AutoScrollKeys.DIRECTION_UP to stringResource(R.string.auto_direction_up), AutoScrollKeys.DIRECTION_DOWN to stringResource(R.string.auto_direction_down)),
                        selected = direction,
                        onSelect = { value -> applySetting { settings.putString(pluginId, AutoScrollKeys.DIRECTION, value) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_target_title)) {
                    Text(stringResource(R.string.auto_target_desc), style = AtolyeTextStyles.Caption())
                    AtolyeChoiceChips(
                        options = listOf(AutoScrollKeys.TARGET_ACTIVE to stringResource(R.string.auto_target_active), AutoScrollKeys.TARGET_PRIMARY to stringResource(R.string.auto_target_primary), AutoScrollKeys.TARGET_SECONDARY to stringResource(R.string.auto_target_secondary)),
                        selected = target,
                        onSelect = { value -> applySetting { settings.putString(pluginId, AutoScrollKeys.TARGET, value) } },
                        accent = accent,
                    )
                }
            }
            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_overlay_title)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.auto_overlay_title),
                        description = stringResource(if (overlayVisible && !overlayPermission) R.string.auto_overlay_permission_needed else R.string.auto_overlay_desc),
                        checked = overlayVisible,
                        onCheckedChange = { wanted ->
                            if (wanted) AutoScrollOverlayService.enable(context) else AutoScrollOverlayService.disable(context)
                        },
                        accent = accent,
                    )
                }
            }
            item { AutoScrollInfoCard() }
        }
    }
}

@Composable
private fun AutoScrollInfoCard() {
    AtolyeInfoCard(title = stringResource(R.string.auto_info_title), text = stringResource(R.string.auto_info_text))
}

/** Android 13+ için bildirim izni ister. */
@Composable
fun RequestNotificationPermissionIfNeeded(onResult: (Boolean) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onResult)
    LaunchedEffect(Unit) { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
}

/** Ana Activity'den ayarları açmak için. */
fun openAutoScrollSettings(context: Context) {
    context.startActivity(Intent(context, AutoScrollSettingsActivity::class.java))
}
