package com.toolbox.plugin.izin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AppSettingsAlt
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeFilterChip
import com.atolye.design.AtolyeInfoCard
import com.atolye.design.AtolyeOnResume
import com.atolye.design.AtolyeScaffold
import com.atolye.design.AtolyeSettingsSection
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeSwitchRow
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeTheme
import com.atolye.design.AtolyeThemeStore
import com.toolbox.plugin.PluginSettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun IzinTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val themeType = remember(context) { AtolyeThemeStore.read(context) }
    AtolyeTheme(themeType = themeType) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IzinScreen(settings: PluginSettingsManager, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val pluginId = IzinKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi
    val includeSystem by settings.observeBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, false).collectAsState()
    val onlyGranted by settings.observeBoolean(pluginId, IzinKeys.ONLY_GRANTED, true).collectAsState()
    var apps by remember { mutableStateOf(emptyList<IzinApp>()) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var expandedPackages by remember { mutableStateOf(emptySet<String>()) }

    LaunchedEffect(includeSystem, refreshTick) {
        loading = true
        apps = withContext(Dispatchers.IO) { IzinAppData.load(context, includeSystem) }
        loading = false
    }
    AtolyeOnResume { refreshTick++ }

    val search = query.trim()
    val visibleApps = remember(apps, search, onlyGranted) {
        apps.mapNotNull { app ->
            val filtered = app.permissions.filter { permission ->
                val matches = search.isBlank() || permission.label.contains(search, true) ||
                    permission.name.contains(search, true) || permission.group.contains(search, true)
                (!onlyGranted || permission.granted) && matches
            }
            val appMatches = search.isNotBlank() &&
                (app.label.contains(search, true) || app.packageName.contains(search, true))
            val result = if (appMatches) app.permissions.filter { !onlyGranted || it.granted } else filtered
            if (result.isEmpty()) null else app.copy(permissions = result)
        }
    }
    val granted = visibleApps.sumOf { app -> app.permissions.count { it.granted } }
    val permissionCount = visibleApps.sumOf { it.permissions.size }

    AtolyeScaffold(
        title = stringResource(R.string.plugin_izin_name),
        subtitle = stringResource(R.string.plugin_izin_short),
        actions = {
            IconButton(onClick = { refreshTick++ }) {
                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.izin_refresh))
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.izin_settings))
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap),
        ) {
            item {
                AtolyeCard(Modifier.fillMaxWidth(), variant = AtolyeCardVariant.Primary, accent = accent) {
                    Column(Modifier.padding(AtolyeSpacing.CardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.izin_overview_title), style = AtolyeTextStyles.Overline().copy(color = accent))
                        Text(stringResource(R.string.izin_overview_count, visibleApps.size), style = AtolyeTextStyles.CardTitle())
                        Text(stringResource(R.string.izin_granted_summary, granted, permissionCount), style = AtolyeTextStyles.BodySmall())
                        Text(stringResource(R.string.izin_read_only_note), style = AtolyeTextStyles.Caption())
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.ChipGap),
                ) {
                    AtolyeFilterChip(
                        selected = onlyGranted,
                        onClick = { settings.putBoolean(pluginId, IzinKeys.ONLY_GRANTED, !onlyGranted) },
                        label = stringResource(R.string.izin_only_granted),
                        accent = accent,
                    )
                    AtolyeFilterChip(
                        selected = includeSystem,
                        onClick = { settings.putBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, !includeSystem) },
                        label = stringResource(R.string.izin_include_system),
                        accent = accent,
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.izin_search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.izin_app_count, visibleApps.size), style = AtolyeTextStyles.LabelSmall())
                    Text(stringResource(R.string.izin_granted_summary, granted, permissionCount), style = AtolyeTextStyles.Caption())
                }
            }
            if (loading) item { Text(stringResource(R.string.izin_loading), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant)) }
            if (!loading && visibleApps.isEmpty()) item { AtolyeInfoCard(text = stringResource(R.string.izin_no_apps)) }
            items(visibleApps, key = { it.packageName }) { app ->
                IzinAppCard(
                    app = app,
                    expanded = app.packageName in expandedPackages,
                    onToggleExpand = {
                        expandedPackages = if (app.packageName in expandedPackages) expandedPackages - app.packageName else expandedPackages + app.packageName
                    },
                    onOpenAppSettings = { openAppSettings(context, app.packageName) },
                )
            }
            item {
                AtolyeInfoCard(
                    title = stringResource(R.string.izin_note_title),
                    text = stringResource(R.string.izin_note),
                    icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                    iconTint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun IzinAppCard(app: IzinApp, expanded: Boolean, onToggleExpand: () -> Unit, onOpenAppSettings: () -> Unit) {
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi
    AtolyeCard(Modifier.fillMaxWidth(), variant = AtolyeCardVariant.Primary, accent = accent) {
        Column(Modifier.padding(AtolyeSpacing.CardPadding), verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(app.label, style = AtolyeTextStyles.CardTitle())
                    Text(app.packageName, style = AtolyeTextStyles.Caption().copy(fontSize = 11.sp))
                }
                if (app.isSystem) Text(stringResource(R.string.izin_system_app), style = AtolyeTextStyles.Overline().copy(color = accent))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.izin_granted_summary, app.grantedCount, app.permissions.size), style = AtolyeTextStyles.Caption())
                TextButton(onClick = onOpenAppSettings) {
                    Icon(Icons.Default.AppSettingsAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.izin_manage_app))
                }
            }
            val shown = if (expanded) app.permissions else app.permissions.take(5)
            val groups = shown.groupBy { it.group }.toSortedMap()
            groups.forEach { (group, permissions) ->
                Text(group.uppercase(), style = AtolyeTextStyles.Overline().copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp))
                permissions.forEach { PermissionRow(it) }
            }
            if (app.permissions.size > 5) {
                HorizontalDivider()
                TextButton(onClick = onToggleExpand, modifier = Modifier.align(Alignment.End)) {
                    Text(if (expanded) stringResource(R.string.izin_show_less) else stringResource(R.string.izin_show_all))
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(permission: IzinPermission) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (permission.granted) Icons.Default.CheckCircle else Icons.Default.Block,
            contentDescription = null,
            tint = if (permission.granted) AtolyeColorTokens.StatusRunning else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
        Column(Modifier.weight(1f)) {
            Text(permission.label, style = AtolyeTextStyles.BodySmall())
            Text(permission.name, style = AtolyeTextStyles.Overline().copy(fontSize = 10.sp))
        }
        Text(
            stringResource(if (permission.granted) R.string.izin_granted else R.string.izin_denied),
            style = AtolyeTextStyles.Overline().copy(
                color = if (permission.granted) AtolyeColorTokens.StatusRunning else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IzinSettingsScreen(settings: PluginSettingsManager, onBack: () -> Unit) {
    val pluginId = IzinKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi
    val onlyGranted by settings.observeBoolean(pluginId, IzinKeys.ONLY_GRANTED, true).collectAsState()
    val includeSystem by settings.observeBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, false).collectAsState()
    AtolyeScaffold(title = stringResource(R.string.izin_settings_title), showBackButton = true, onBack = onBack, containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap),
        ) {
            item {
                AtolyeSettingsSection(title = stringResource(R.string.izin_section_filters)) {
                    AtolyeSwitchRow(stringResource(R.string.izin_only_granted), stringResource(R.string.izin_only_granted_desc), onlyGranted, { settings.putBoolean(pluginId, IzinKeys.ONLY_GRANTED, it) }, accent = accent)
                    HorizontalDivider()
                    AtolyeSwitchRow(stringResource(R.string.izin_include_system), stringResource(R.string.izin_include_system_desc), includeSystem, { settings.putBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, it) }, accent = accent)
                }
            }
            item {
                AtolyeInfoCard(
                    title = stringResource(R.string.izin_note_title),
                    text = stringResource(R.string.izin_note),
                    icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                    iconTint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private fun openAppSettings(context: Context, packageName: String) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

/** Ana Activity'den ayarları açmak için. */
fun openIzinSettings(context: Context) {
    context.startActivity(Intent(context, IzinSettingsActivity::class.java))
}
