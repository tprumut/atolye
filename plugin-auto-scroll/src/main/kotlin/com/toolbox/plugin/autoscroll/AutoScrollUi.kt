@file:OptIn(ExperimentalLayoutApi::class)

package com.toolbox.plugin.autoscroll

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.atolye.design.AtolyeOnResume
import com.atolye.design.AtolyeChoiceChips
import com.atolye.design.AtolyeStatusLine

@Composable
fun AutoScrollTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val themeType = remember(context) { AtolyeThemeStore.read(context) }
    AtolyeTheme(themeType = themeType) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoScrollScreen(
    settings: PluginSettingsManager,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val pluginId = AutoScrollKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentAutoScroll

    val running by settings.observeBoolean(pluginId, AutoScrollKeys.RUNNING, false).collectAsState()
    val overlayVisible by settings.observeBoolean(
        pluginId,
        AutoScrollKeys.OVERLAY_VISIBLE,
        AutoScrollKeys.DEFAULT_OVERLAY_VISIBLE,
    ).collectAsState()
    val mode by settings.observeString(
        pluginId, AutoScrollKeys.MODE, AutoScrollKeys.DEFAULT_MODE
    ).collectAsState()
    val direction by settings.observeString(
        pluginId, AutoScrollKeys.DIRECTION, AutoScrollKeys.DEFAULT_DIRECTION
    ).collectAsState()
    val target by settings.observeString(
        pluginId, AutoScrollKeys.TARGET, AutoScrollKeys.DEFAULT_TARGET
    ).collectAsState()
    val interval by settings.observeInt(
        pluginId, AutoScrollKeys.INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_INTERVAL_SECONDS
    ).collectAsState()
    val continuousInterval by settings.observeInt(
        pluginId,
        AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS,
        AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS,
    ).collectAsState()
    val lastApp by settings.observeString(pluginId, AutoScrollKeys.LAST_APP, "").collectAsState()
    val lastResult by settings.observeString(pluginId, AutoScrollKeys.LAST_RESULT, "").collectAsState()

    var accessibilityOn by remember {
        mutableStateOf(AutoScrollPermissions.isAccessibilityEnabled(context))
    }
    var notificationGranted by remember {
        mutableStateOf(AutoScrollPermissions.hasNotificationPermission(context))
    }
    var overlayPermission by remember {
        mutableStateOf(AutoScrollPermissions.canDrawOverlays(context))
    }

    fun refreshStatus() {
        accessibilityOn = AutoScrollPermissions.isAccessibilityEnabled(context)
        notificationGranted = AutoScrollPermissions.hasNotificationPermission(context)
        overlayPermission = AutoScrollPermissions.canDrawOverlays(context)
        AutoScrollService.publishState(context)
    }

    AtolyeOnResume { refreshStatus() }
    RequestNotificationPermissionIfNeeded { granted -> notificationGranted = granted }

    fun applySetting(change: () -> Unit) {
        change()
        AutoScrollService.publishState(context)
        if (running) AutoScrollService.refresh(context)
    }

    AtolyeScaffold(
        title = stringResource(R.string.plugin_autoscroll_name),
        subtitle = stringResource(R.string.plugin_autoscroll_short),
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.auto_settings)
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
                AutoScrollStatusCard(
                    running = running,
                    accessibilityOn = accessibilityOn,
                    notificationGranted = notificationGranted,
                    lastApp = lastApp,
                    lastResult = lastResult,
                )
            }

            item {
                AtolyeButton(
                    onClick = {
                        when {
                            !accessibilityOn -> AutoScrollPermissions.openAccessibilitySettings(context)
                            running -> AutoScrollService.stop(context)
                            else -> AutoScrollService.start(context)
                        }
                        refreshStatus()
                    },
                    variant = if (running) AtolyeButtonVariant.Destructive else AtolyeButtonVariant.Primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = when {
                                !accessibilityOn -> Icons.AutoMirrored.Filled.Accessible
                                running -> Icons.Default.Stop
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                !accessibilityOn -> stringResource(R.string.auto_open_accessibility)
                                running -> stringResource(R.string.auto_stop)
                                else -> stringResource(R.string.auto_start)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                }
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_overlay_title)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.auto_overlay_title),
                        description = stringResource(
                            if (overlayVisible && !overlayPermission)
                                R.string.auto_overlay_permission_needed
                            else R.string.auto_overlay_desc
                        ),
                        checked = overlayVisible,
                        onCheckedChange = { wanted ->
                            if (wanted) AutoScrollOverlayService.enable(context)
                            else AutoScrollOverlayService.disable(context)
                            refreshStatus()
                        },
                        accent = accent
                    )
                }
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_mode_title)) {
                    AtolyeOptionRow(
                        title = stringResource(R.string.auto_mode_timed),
                        description = stringResource(R.string.auto_mode_desc),
                        selected = mode == AutoScrollKeys.MODE_TIMED,
                        onClick = { applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.MODE_TIMED) } }
                    )
                    HorizontalDivider()
                    AtolyeOptionRow(
                        title = stringResource(R.string.auto_mode_continuous),
                        description = stringResource(R.string.auto_mode_desc),
                        selected = mode == AutoScrollKeys.MODE_CONTINUOUS,
                        onClick = { applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.MODE_CONTINUOUS) } }
                    )
                }
            }

            item {
                AtolyeSettingsSection(
                    title = stringResource(
                        if (mode == AutoScrollKeys.MODE_CONTINUOUS)
                            R.string.auto_continuous_interval_title
                        else
                            R.string.auto_interval_title
                    )
                ) {
                    val options = if (mode == AutoScrollKeys.MODE_CONTINUOUS) {
                        AutoScrollKeys.CONTINUOUS_INTERVAL_OPTIONS.map { seconds ->
                            seconds.toString() to stringResource(R.string.auto_seconds, seconds)
                        }
                    } else {
                        AutoScrollKeys.INTERVAL_OPTIONS.map { seconds ->
                            seconds.toString() to stringResource(R.string.auto_seconds, seconds)
                        }
                    }
                    AtolyeChoiceChips(
                        options = options,
                        selected = if (mode == AutoScrollKeys.MODE_CONTINUOUS) continuousInterval.toString() else interval.toString(),
                        onSelect = { selected ->
                            applySetting {
                                if (mode == AutoScrollKeys.MODE_CONTINUOUS) {
                                    settings.putInt(
                                        pluginId,
                                        AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS,
                                        selected.toIntOrNull()
                                            ?: AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS,
                                    )
                                } else {
                                    settings.putInt(
                                        pluginId,
                                        AutoScrollKeys.INTERVAL_SECONDS,
                                        selected.toIntOrNull()
                                            ?: AutoScrollKeys.DEFAULT_INTERVAL_SECONDS,
                                    )
                                }
                            }
                        },
                        accent = accent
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
                        onSelect = { selected ->
                            applySetting { settings.putString(pluginId, AutoScrollKeys.DIRECTION, selected) }
                        },
                        accent = accent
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
                        onSelect = { selected ->
                            applySetting { settings.putString(pluginId, AutoScrollKeys.TARGET, selected) }
                        },
                        accent = accent
                    )
                }
            }

            item { AutoScrollInfoCard() }
        }
    }
}

@Composable
fun AutoScrollSettingsScreen(
    settings: PluginSettingsManager,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val pluginId = AutoScrollKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentAutoScroll

    val mode by settings.observeString(
        pluginId, AutoScrollKeys.MODE, AutoScrollKeys.DEFAULT_MODE
    ).collectAsState()
    val direction by settings.observeString(
        pluginId, AutoScrollKeys.DIRECTION, AutoScrollKeys.DEFAULT_DIRECTION
    ).collectAsState()
    val target by settings.observeString(
        pluginId, AutoScrollKeys.TARGET, AutoScrollKeys.DEFAULT_TARGET
    ).collectAsState()
    val interval by settings.observeInt(
        pluginId, AutoScrollKeys.INTERVAL_SECONDS, AutoScrollKeys.DEFAULT_INTERVAL_SECONDS
    ).collectAsState()
    val continuousInterval by settings.observeInt(
        pluginId,
        AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS,
        AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS,
    ).collectAsState()
    val running by settings.observeBoolean(pluginId, AutoScrollKeys.RUNNING, false).collectAsState()

    fun applySetting(change: () -> Unit) {
        change()
        AutoScrollService.publishState(context)
        if (running) AutoScrollService.refresh(context)
    }

    AtolyeScaffold(
        title = stringResource(R.string.autoscroll_settings_title),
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
                AtolyeSettingsSection(title = stringResource(R.string.auto_mode_title)) {
                    AtolyeOptionRow(
                        title = stringResource(R.string.auto_mode_timed),
                        selected = mode == AutoScrollKeys.MODE_TIMED,
                        onClick = { applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.MODE_TIMED) } }
                    )
                    HorizontalDivider()
                    AtolyeOptionRow(
                        title = stringResource(R.string.auto_mode_continuous),
                        selected = mode == AutoScrollKeys.MODE_CONTINUOUS,
                        onClick = { applySetting { settings.putString(pluginId, AutoScrollKeys.MODE, AutoScrollKeys.MODE_CONTINUOUS) } }
                    )
                }
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_interval_title)) {
                    AtolyeChoiceChips(
                        options = AutoScrollKeys.INTERVAL_OPTIONS.map { seconds ->
                            seconds.toString() to stringResource(R.string.auto_seconds, seconds)
                        },
                        selected = interval.toString(),
                        onSelect = { selected ->
                            applySetting {
                                settings.putInt(
                                    pluginId,
                                    AutoScrollKeys.INTERVAL_SECONDS,
                                    selected.toIntOrNull()
                                        ?: AutoScrollKeys.DEFAULT_INTERVAL_SECONDS,
                                )
                            }
                        },
                        accent = accent
                    )
                }
            }

            item {
                AtolyeSettingsSection(title = stringResource(R.string.auto_continuous_interval_title)) {
                    AtolyeChoiceChips(
                        options = AutoScrollKeys.CONTINUOUS_INTERVAL_OPTIONS.map { seconds ->
                            seconds.toString() to stringResource(R.string.auto_seconds, seconds)
                        },
                        selected = continuousInterval.toString(),
                        onSelect = { selected ->
                            applySetting {
                                settings.putInt(
                                    pluginId,
                                    AutoScrollKeys.CONTINUOUS_INTERVAL_SECONDS,
                                    selected.toIntOrNull()
                                        ?: AutoScrollKeys.DEFAULT_CONTINUOUS_INTERVAL_SECONDS,
                                )
                            }
                        },
                        accent = accent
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
                        onSelect = { selected ->
                            applySetting { settings.putString(pluginId, AutoScrollKeys.DIRECTION, selected) }
                        },
                        accent = accent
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
                        onSelect = { selected ->
                            applySetting { settings.putString(pluginId, AutoScrollKeys.TARGET, selected) }
                        },
                        accent = accent
                    )
                }
            }

            item { AutoScrollInfoCard() }
        }
    }
}

@Composable
private fun AutoScrollStatusCard(
    running: Boolean,
    accessibilityOn: Boolean,
    notificationGranted: Boolean,
    lastApp: String,
    lastResult: String,
) {
    val accent = AtolyeColorTokens.PluginAccentAutoScroll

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
                Icon(
                    imageVector = if (running) Icons.Default.CheckCircle else Icons.Default.Stop,
                    contentDescription = null,
                    tint = if (running) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                Text(
                    stringResource(
                        if (running) R.string.auto_status_running else R.string.auto_status_ready
                    ),
                    style = AtolyeTextStyles.CardTitle()
                )
            }

            AtolyeStatusLine(
                label = stringResource(
                    if (accessibilityOn) R.string.auto_accessibility_enabled
                    else R.string.auto_accessibility_disabled
                ),
                ok = accessibilityOn
            )
            AtolyeStatusLine(
                label = stringResource(
                    R.string.auto_notification_permission,
                    stringResource(
                        if (notificationGranted) R.string.auto_granted
                        else R.string.auto_not_granted
                    ),
                ),
                ok = notificationGranted
            )
            Text(
                text = stringResource(
                    R.string.auto_current_app,
                    lastApp.ifBlank { stringResource(R.string.auto_current_app_unknown) },
                ),
                style = AtolyeTextStyles.Caption()
            )
            Text(
                text = stringResource(
                    R.string.auto_last_result,
                    lastResult.ifBlank { stringResource(R.string.auto_status_ready) },
                ),
                style = AtolyeTextStyles.Caption()
            )
        }
    }
}

@Composable
private fun AutoScrollInfoCard() {
    AtolyeInfoCard(
        title = stringResource(R.string.auto_info_title),
        text = stringResource(R.string.auto_info_text)
    )
}

/** Android 13+ için bildirim izni ister. */
@Composable
fun RequestNotificationPermissionIfNeeded(onResult: (Boolean) -> Unit) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult,
    )
    LaunchedEffect(Unit) {
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

/** Ana Activity'den ayarları açmak için. */
fun openAutoScrollSettings(context: Context) {
    context.startActivity(Intent(context, AutoScrollSettingsActivity::class.java))
}