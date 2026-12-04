package com.toolbox.plugin.izin

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.atolye.design.AtolyeShapes
import com.atolye.design.AtolyeTheme
import com.atolye.design.AtolyeThemeStore
import com.toolbox.plugin.PluginSettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.atolye.design.AtolyeScaffold
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeSettingsSection
import com.atolye.design.AtolyeSwitchRow
import com.atolye.design.AtolyeFilterChip
import com.atolye.design.AtolyeChoiceChips
import com.atolye.design.AtolyeInfoCard
import com.atolye.design.AtolyeOnResume
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

@Composable
fun IzinTheme(content: @Composable () -> Unit) {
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
fun IzinScreen(
    settings: PluginSettingsManager,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val pluginId = IzinKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi

    val includeSystem by settings.observeBoolean(
        pluginId, IzinKeys.INCLUDE_SYSTEM, false
    ).collectAsState()
    val onlyGranted by settings.observeBoolean(
        pluginId, IzinKeys.ONLY_GRANTED, true
    ).collectAsState()

    var apps by remember { mutableStateOf(emptyList<IzinApp>()) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var expandedPackages by remember { mutableStateOf(emptySet<String>()) }

    LaunchedEffect(includeSystem, refreshTick) {
        loading = true
        val loaded = withContext(Dispatchers.IO) {
            IzinAppData.load(context, includeSystem)
        }
        apps = loaded
        loading = false
    }

    val search = query.trim()
    val visibleApps = remember(apps, search, onlyGranted) {
        apps.mapNotNull { app ->
            val permissionMatches = app.permissions.filter { permission ->
                val matchesQuery = search.isBlank() ||
                    permission.label.contains(search, ignoreCase = true) ||
                    permission.name.contains(search, ignoreCase = true) ||
                    permission.group.contains(search, ignoreCase = true)
                (!onlyGranted || permission.granted) && matchesQuery
            }
            val appMatches = search.isNotBlank() &&
                (app.label.contains(search, ignoreCase = true) ||
                    app.packageName.contains(search, ignoreCase = true))

            val finalPermissions = if (appMatches) {
                app.permissions.filter { !onlyGranted || it.granted }
            } else {
                permissionMatches
            }

            if (search.isBlank() && finalPermissions.isEmpty()) return@mapNotNull null
            if (search.isNotBlank() && !appMatches && finalPermissions.isEmpty()) return@mapNotNull null
            app.copy(permissions = finalPermissions)
        }
    }
    val grantedTotal = visibleApps.sumOf { it.grantedCount }

    AtolyeScaffold(
        title = stringResource(R.string.plugin_izin_name),
        subtitle = stringResource(R.string.plugin_izin_short),
        actions = {
            IconButton(onClick = { refreshTick++ }) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.izin_refresh)
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = stringResource(R.string.izin_settings)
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
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.izin_search_hint)) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                )
            }

            item {
                AtolyeChoiceChips(
                    options = listOf(
                        "only_granted" to stringResource(R.string.izin_only_granted),
                        "include_system" to stringResource(R.string.izin_include_system),
                    ),
                    selectedValue = if (onlyGranted) "only_granted" else "include_system",
                    onSelect = { selected ->
                        when (selected) {
                            "only_granted" -> settings.putBoolean(pluginId, IzinKeys.ONLY_GRANTED, true)
                            "include_system" -> settings.putBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, true)
                        }
                    },
                    accent = accent
                )
            }

            item {
                Text(
                    text = stringResource(
                        R.string.izin_app_count, visibleApps.size
                    ) + " • " + stringResource(R.string.izin_granted_summary, grantedTotal, visibleApps.sumOf { it.permissions.size }),
                    style = AtolyeTextStyles.Caption()
                )
            }

            if (loading) {
                item {
                    Text(
                        stringResource(R.string.izin_loading),
                        style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            if (!loading && visibleApps.isEmpty()) {
                item {
                    AtolyeInfoCard(text = stringResource(R.string.izin_no_apps))
                }
            }

            items(visibleApps, key = { it.packageName }) { app ->
                IzinAppCard(
                    app = app,
                    expanded = app.packageName in expandedPackages,
                    onToggleExpand = {
                        expandedPackages = if (app.packageName in expandedPackages) {
                            expandedPackages - app.packageName
                        } else {
                            expandedPackages + app.packageName
                        }
                    },
                )
            }

            item {
                AtolyeInfoCard(
                    title = stringResource(R.string.izin_note_title),
                    text = stringResource(R.string.izin_note),
                    icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                    iconTint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun IzinAppCard(
    app: IzinApp,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.label, style = AtolyeTextStyles.CardTitle())
                    Text(
                        app.packageName,
                        style = AtolyeTextStyles.Caption().copy(fontSize = 11.sp)
                    )
                }
                if (app.isSystem) {
                    Text(
                        stringResource(R.string.izin_system_app),
                        style = AtolyeTextStyles.Overline().copy(color = MaterialTheme.colorScheme.primary)
                    )
                }
            }

            Text(
                stringResource(R.string.izin_granted_summary, app.grantedCount, app.permissions.size),
                style = AtolyeTextStyles.Caption()
            )

            val shown = if (expanded) app.permissions else app.permissions.take(5)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                shown.forEach { permission ->
                    PermissionRow(permission = permission)
                }
            }

            if (app.permissions.size > 5) {
                TextButton(onClick = onToggleExpand) {
                    Text(
                        if (expanded) stringResource(R.string.izin_show_less)
                        else stringResource(R.string.izin_show_all),
                        style = AtolyeTextStyles.LabelSmall()
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(permission: IzinPermission) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (permission.granted) Icons.Default.CheckCircle else Icons.Default.Block,
            contentDescription = null,
            tint = if (permission.granted) {
                AtolyeColorTokens.StatusRunning
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                permission.label,
                style = AtolyeTextStyles.BodySmall().copy(
                    color = if (permission.granted) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            )
            Text(
                permission.group + " • " + permission.name,
                style = AtolyeTextStyles.Overline().copy(fontSize = 10.sp)
            )
        }
        Text(
            stringResource(
                if (permission.granted) R.string.izin_granted else R.string.izin_denied
            ),
            style = AtolyeTextStyles.Overline().copy(
                color = if (permission.granted) {
                    AtolyeColorTokens.StatusRunning
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IzinSettingsScreen(
    settings: PluginSettingsManager,
    onBack: () -> Unit,
) {
    val pluginId = IzinKeys.PLUGIN_ID
    val accent = AtolyeColorTokens.PluginAccentIzinYoneticisi

    val onlyGranted by settings.observeBoolean(
        pluginId, IzinKeys.ONLY_GRANTED, true
    ).collectAsState()
    val includeSystem by settings.observeBoolean(
        pluginId, IzinKeys.INCLUDE_SYSTEM, false
    ).collectAsState()

    AtolyeScaffold(
        title = stringResource(R.string.izin_settings_title),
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
                AtolyeSettingsSection(title = stringResource(R.string.izin_section_filters)) {
                    AtolyeSwitchRow(
                        title = stringResource(R.string.izin_only_granted),
                        description = stringResource(R.string.izin_only_granted_desc),
                        checked = onlyGranted,
                        onCheckedChange = { settings.putBoolean(pluginId, IzinKeys.ONLY_GRANTED, it) },
                        accent = accent
                    )
                    HorizontalDivider()
                    AtolyeSwitchRow(
                        title = stringResource(R.string.izin_include_system),
                        description = stringResource(R.string.izin_include_system_desc),
                        checked = includeSystem,
                        onCheckedChange = { settings.putBoolean(pluginId, IzinKeys.INCLUDE_SYSTEM, it) },
                        accent = accent
                    )
                }
            }

            item {
                AtolyeInfoCard(
                    title = stringResource(R.string.izin_note_title),
                    text = stringResource(R.string.izin_note),
                    icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                    iconTint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/** Ana Activity'den ayarları açmak için. */
fun openIzinSettings(context: Context) {
    context.startActivity(Intent(context, IzinSettingsActivity::class.java))
}