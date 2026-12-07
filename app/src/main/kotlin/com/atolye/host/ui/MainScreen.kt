package com.atolye.host.ui

import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings as SettingsIcon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atolye.design.AtolyeAppLogo
import com.atolye.design.AtolyeMainHeader
import com.atolye.design.AtolyeMainScaffold
import com.atolye.design.AtolyePluginIcon
import com.atolye.design.AtolyeShapes
import com.atolye.design.AtolyeShapes.BottomSheetShape
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeTextStyles
import com.atolye.design.AtolyeThemeType
import com.atolye.host.AtolyeApplication
import com.atolye.host.R
import com.atolye.host.store.StoreUiItem
import com.atolye.host.ui.components.EmptyPluginsState
import com.atolye.host.ui.components.LoadingGrid
import com.atolye.host.ui.components.PluginGrid
import com.atolye.host.ui.components.categoryLabel
import com.atolye.host.ui.components.resolveQuickValue
import com.atolye.design.AtolyeColorTokens

@Composable
private fun OnResume(action: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val current by rememberUpdatedState(action)
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) current() }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    themeType: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit,
    onPluginClick: (PluginUiItem) -> Unit,
    onSettingsClick: () -> Unit,
    onInstallPlugin: (String) -> Unit,
    onUninstallPlugin: (String) -> Unit,
    storeItems: List<StoreUiItem>,
    storeLoading: Boolean,
    storeError: String?,
    onRefreshStore: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val items by viewModel.items.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val setupPrefs = remember(context) { context.getSharedPreferences("first_run_permissions", android.content.Context.MODE_PRIVATE) }
    var showPermissionSetup by remember { mutableStateOf(!setupPrefs.getBoolean("completed", false)) }
    var accessibilityReady by remember { mutableStateOf(false) }
    var batteryReady by remember { mutableStateOf(false) }
    fun refreshPermissionStatus() {
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        accessibilityReady = listOf(
            "com.toolbox.plugin.autoscroll.AutoScrollAccessibilityService",
            "com.toolbox.plugin.uykucu.UykucuAccessibilityService"
        ).all { className -> enabled.contains(className) }
        batteryReady = context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true
    }
    var showHidden by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<PluginUiItem?>(null) }
    var pendingStartItem by remember { mutableStateOf<PluginUiItem?>(null) }
    var showAddPluginSheet by remember { mutableStateOf(false) }

    // AtolyeApplication instance for cycleTheme
    val app = context.applicationContext as AtolyeApplication

    OnResume { viewModel.requestStates(); refreshPermissionStatus() }

    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar(it); viewModel.clearError() }
    }

    val visibleItems = if (showHidden) items else items.filter { !it.hidden }
    val hiddenCount = items.count { it.hidden }
    // Full list including hidden items for reorder mapping
    val fullItems = items

    fun tryTogglePower(item: PluginUiItem) {
        if (item.runtime.running) {
            viewModel.sendStop(item)
        } else {
            if (!viewModel.isIgnoringBatteryOptimizations()) {
                pendingStartItem = item
            } else {
                viewModel.sendStart(item)
            }
        }
    }

    // Tema değişikliğinde snackbar gösterme (kullanıcı istedi)
    val currentTheme by app.theme.collectAsState()

    val showHiddenText = stringResource(R.string.show_hidden)
    val hideHiddenText = stringResource(R.string.hide_hidden)

    AtolyeMainScaffold(
        themeType = themeType,
        onThemeChange = onThemeChange,
        onRefresh = { viewModel.loadPlugins() },
        onSettings = onSettingsClick,
        pluginCount = visibleItems.size,
        hiddenCount = hiddenCount,
        showHidden = showHidden,
        onToggleHidden = { showHidden = !showHidden },
        title = stringResource(R.string.app_name),
        subtitle = stringResource(R.string.plugins_subtitle),
        refreshContentDescription = stringResource(R.string.refresh),
        settingsContentDescription = stringResource(R.string.open_settings),
        themeContentDescription = stringResource(R.string.change_theme),
        toggleHiddenText = { hidden -> if (hidden) hideHiddenText else showHiddenText },
        sectionTitle = stringResource(R.string.plugins_title),
        snackbarHostState = snackbarHostState,
        bottomBar = {
            val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.background,
                selectedTextColor = MaterialTheme.colorScheme.background,
                indicatorColor = MaterialTheme.colorScheme.onBackground,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                    label = { Text("Araçlar") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showAddPluginSheet = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Ekle") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Icon(Icons.Default.SettingsIcon, contentDescription = null) },
                    label = { Text("Ayarlar") },
                    colors = navColors
                )
            }
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            when {
                isLoading && items.isEmpty() -> LoadingGrid(modifier = Modifier.weight(1f))
                items.isEmpty() -> EmptyPluginsState(modifier = Modifier.weight(1f))
                else -> PluginGrid(
                    items = visibleItems,
                    onPluginClick = onPluginClick,
                    onPowerClick = { tryTogglePower(it) },
                    onHideToggle = { viewModel.setPluginHidden(it.plugin.metadata.pluginId, !it.hidden) },
                    onEditCard = { editItem = it },
                    onQuickSettingChange = { item, k, v -> viewModel.setQuickSetting(item, k, v) },
                    modifier = Modifier.weight(1f),
                    onAddPlugin = { showAddPluginSheet = true },
                    onReorder = { fromIndex, toIndex ->
                        // Map visible indices back to full items indices for persistence
                        val visibleToFull = visibleItems.map { fullItems.indexOf(it) }
                        val fromFull = visibleToFull[fromIndex]
                        val toFull = visibleToFull[toIndex]
                        viewModel.updatePluginOrder(fromFull, toFull)
                    }
                )
            }
        }
    }

    editItem?.let { item ->
        EditCardDialog(
            item = item,
            onDismiss = { editItem = null },
            onSave = { keys -> viewModel.setVisibleQuickSettings(item.plugin.metadata.pluginId, keys); editItem = null }
        )
    }
    if (showPermissionSetup) {
        AlertDialog(
            onDismissRequest = {
                showPermissionSetup = false
                setupPrefs.edit().putBoolean("completed", true).apply()
            },
            shape = com.atolye.design.AtolyeShapes.DialogShape,
            title = { Text("Hızlı kurulum") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Eklentilerin arka planda güvenilir çalışması için aşağıdaki iki ayarı tamamlayın. Android, bu izinleri sizin yerinize açamaz; her adımda sistem ekranında kendiniz onaylamanız gerekir.")
                    Text("${if (accessibilityReady) "✓" else "1."} Erişilebilirlik servisleri: ${if (accessibilityReady) "Açık" else "Ayarlar’dan etkinleştirin"}")
                    Text("${if (batteryReady) "✓" else "2."} Pil kısıtlaması: ${if (batteryReady) "Kaldırılmış" else "İzin verin"}")
                }
            },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    if (!accessibilityReady) TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                    }) { Text("Erişilebilirliği ayarla") }
                    if (!batteryReady) TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).setData(Uri.parse("package:${context.packageName}"))) }
                            .onFailure { openBatteryOptSettings(context) }
                    }) { Text("Pil iznini ver") }
                    TextButton(onClick = {
                        showPermissionSetup = false
                        setupPrefs.edit().putBoolean("completed", true).apply()
                    }) { Text("Kurulumu bitir") }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPermissionSetup = false
                    setupPrefs.edit().putBoolean("completed", true).apply()
                }) { Text("Şimdi değil") }
            }
        )
    }
    pendingStartItem?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingStartItem = null },
            title = { Text(stringResource(R.string.battery_opt_title)) },
            text = { Text(stringResource(R.string.battery_opt_message)) },
            confirmButton = {
                TextButton(onClick = {
                    val toStart = item
                    pendingStartItem = null
                    runCatching { context.startActivity(viewModel.requestIgnoreBatteryOptimizationsIntent()) }
                    viewModel.sendStart(toStart)
                }) { Text(stringResource(R.string.go_to_settings)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    val toStart = item
                    pendingStartItem = null
                    viewModel.sendStart(toStart)
                }) { Text(stringResource(R.string.not_now)) }
            }
        )
    }

    // Custom Bottom Sheet for Add Plugin - kompakt, sadece ikonlar
    val sheetHeight = remember { mutableStateOf(0f) }
    var sheetVisible by remember { mutableStateOf(false) }
    val sheetOffset = animateFloatAsState(
        targetValue = if (showAddPluginSheet) 0f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )

    LaunchedEffect(showAddPluginSheet) {
        if (showAddPluginSheet) {
            sheetVisible = true
        }
    }

    // Calculate density for graphicsLayer
    val density = LocalDensity.current
    val sheetTranslationY = sheetOffset.value * sheetHeight.value * density.density

    // Bottom sheet overlay
    if (sheetVisible || showAddPluginSheet) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Background overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable { showAddPluginSheet = false }
            )

            // Sheet content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sheetHeight.value.dp)
                    .background(MaterialTheme.colorScheme.surface, BottomSheetShape)
                    .graphicsLayer { translationY = sheetTranslationY }
            ) {
                AddPluginBottomSheet(
                    storeItems = storeItems,
                    storeLoading = storeLoading,
                    storeError = storeError,
                    onRefresh = onRefreshStore,
                    onInstall = { pluginId ->
                        onInstallPlugin(pluginId)
                        showAddPluginSheet = false
                    },
                    onUninstall = { pluginId ->
                        onUninstallPlugin(pluginId)
                        showAddPluginSheet = false
                    },
                    onDismiss = {
                        showAddPluginSheet = false
                    },
                    isOpen = showAddPluginSheet,
                    onHeightMeasured = { h -> sheetHeight.value = h }
                )
            }
        }
    }
}

/** Kart düzenleme dialog - hızlı ayar seçimi */
@Composable
fun EditCardDialog(item: PluginUiItem, onDismiss: () -> Unit, onSave: (List<String>) -> Unit) {
    val all = item.plugin.metadata.quickSettings
    val initial = if (item.visibleQuickSettingKeys.isEmpty()) all.take(3).map { it.key } else item.visibleQuickSettingKeys
    val selected = remember { mutableStateListOf<String>().apply { addAll(initial.take(3)) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.card_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.card_edit_desc), style = AtolyeTextStyles.Caption())
                all.forEach { qs ->
                    val checked = selected.contains(qs.key)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { c ->
                                if (c) {
                                    if (selected.size < 3 && !selected.contains(qs.key)) selected.add(qs.key)
                                } else selected.remove(qs.key)
                            },
                            enabled = checked || selected.size < 3
                        )
                        Spacer(Modifier.width(AtolyeSpacing.IconTextGap))
                        Text(qs.title.ifBlank { qs.key }, style = AtolyeTextStyles.BodyMedium())
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected.toList()) }, enabled = selected.isNotEmpty()) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

/**
 * Ana ekran sağ üstündeki ayarlar düğmesinden açılan ORTAK ayar ekranı.
 *
 * Her eklenti kendi bloğunda gösterilir; blok içinde eklentinin tüm hızlı
 * ayarları doğrudan düzenlenebilir. "Eklentiyi aç / Başlat / Eklenti ayarları"
 * düğmeleri yerine ayarların kendisi listelenir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginSettingsScreen(
    items: List<PluginUiItem>,
    onBack: () -> Unit,
    onPowerToggle: (PluginUiItem) -> Unit,
    onQuickSettingChange: (PluginUiItem, String, String) -> Unit,
) {
    com.atolye.design.AtolyeScaffold(
        title = stringResource(R.string.settings_screen_title),
        showBackButton = true,
        onBack = onBack,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(AtolyeSpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
        ) {
            if (items.isEmpty()) {
                Text(
                    stringResource(R.string.no_plugins_installed),
                    style = AtolyeTextStyles.BodyMedium().copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            } else {
                Text(
                    text = stringResource(R.string.settings_select_plugin),
                    style = AtolyeTextStyles.CaptionBold()
                )
                items.forEach { item ->
                    PluginSettingsGroup(
                        item = item,
                        onPowerToggle = { onPowerToggle(item) },
                        onQuickSettingChange = { key, value ->
                            onQuickSettingChange(item, key, value)
                        }
                    )
                }
            }
        }
    }
}

/** Tek bir eklentinin tüm ayarlarını gösteren blok (Scaffold olmadan). */
@Composable
private fun PluginSettingsGroup(
    item: PluginUiItem,
    onPowerToggle: () -> Unit,
    onQuickSettingChange: (String, String) -> Unit,
) {
    val metadata = item.plugin.metadata
    val accent = com.atolye.design.AtolyeColorTokens.pluginAccent(metadata.pluginId, com.atolye.design.LocalAtolyeThemeType.current)
    val running = item.runtime.running
    val powerDesc = if (running) {
        stringResource(R.string.power_on_state, metadata.name)
    } else {
        stringResource(R.string.power_off_state, metadata.name)
    }

    com.atolye.design.AtolyeCard(
        variant = com.atolye.design.AtolyeCardVariant.Primary,
        accent = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            com.atolye.design.AtolyePluginIcon(
                pluginId = metadata.pluginId,
                size = 40.dp,
                fallbackColor = accent
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(metadata.name, style = AtolyeTextStyles.CardTitle())
                com.atolye.design.AtolyeStatusChip(
                    running = running,
                    categoryLabel = categoryLabel(metadata.category)
                )
            }
            com.atolye.design.AtolyePowerButton(
                running = running,
                accent = accent,
                contentDescription = powerDesc,
                onClick = onPowerToggle
            )
        }

        if (metadata.quickSettings.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_no_quick_settings),
                style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        } else {
            metadata.quickSettings.forEach { setting ->
                com.atolye.design.AtolyeQuickSettingRow(
                    title = setting.title.ifBlank { setting.key },
                    currentValue = resolveQuickValue(item, setting),
                    accent = accent,
                    onChange = { value -> onQuickSettingChange(setting.key, value) },
                    type = when (setting.type) {
                        com.toolbox.contract.QuickSettingType.TOGGLE ->
                            com.atolye.design.QuickSettingType.TOGGLE
                        com.toolbox.contract.QuickSettingType.CHOICE ->
                            com.atolye.design.QuickSettingType.CHOICE
                    },
                    options = setting.options.map { it.value to it.label }
                )
            }
        }
    }
}

// ============================================================================
// YARDIMCI FONKSIYONLAR (Host-specific)
// ============================================================================

@Composable
private fun isIgnoringBatteryOpt(context: android.content.Context): Boolean {
    val pm = context.getSystemService(PowerManager::class.java) ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun openBatteryOptSettings(context: android.content.Context) {
    val intents = listOf(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).setData(Uri.parse("package:${context.packageName}")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    )
    for (i in intents) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(i) }.isSuccess) return
    }
}

private fun openAppLaunchOrInfo(context: android.content.Context, packageName: String) {
    val intents = listOf(
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity"),
        Intent().setClassName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.parse("package:$packageName"))
    )
    for (i in intents) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(i) }.isSuccess) return
    }
}

/** Eklenti Ekle Bottom Sheet - Sadece ikonlar, kompakt ızgara */
@Composable
private fun AddPluginBottomSheet(
    storeItems: List<StoreUiItem>,
    storeLoading: Boolean,
    storeError: String?,
    onRefresh: () -> Unit,
    onInstall: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onDismiss: () -> Unit,
    isOpen: Boolean,
    onHeightMeasured: (Float) -> Unit = {}
) {
    val availableItems = storeItems.filterNot { it.installed }
    val installedItems = storeItems.filter { it.installed }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Eklenti Ekle", style = AtolyeTextStyles.CardTitle())
            androidx.compose.material3.IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Kapat")
            }
        }

        // Refresh / Error
        if (storeLoading && storeItems.isEmpty()) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .wrapContentSize(Alignment.Center),
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            if (storeError != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(storeError, style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.error))
                    androidx.compose.material3.TextButton(onClick = onRefresh) { Text("Yenile") }
                }
            }

            // Mevcut eklentiler (kaldırılabilir) - sadece ikon + isim
            if (installedItems.isNotEmpty()) {
                Text("Kaldırılabilir", style = AtolyeTextStyles.CaptionBold().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                CompactPluginGrid(
                    items = installedItems,
                    onAction = { item -> onUninstall(item.pluginId) },
                    actionIcon = Icons.Default.Remove,
                    actionColor = MaterialTheme.colorScheme.error
                )
            }

            // Yeni eklentiler (eklenebilir) - sadece ikon + isim
            if (availableItems.isNotEmpty()) {
                Text("Mağazadan Ekle", style = AtolyeTextStyles.CaptionBold().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                CompactPluginGrid(
                    items = availableItems,
                    onAction = { item -> onInstall(item.pluginId); onDismiss() },
                    actionIcon = Icons.Default.Add,
                    actionColor = MaterialTheme.colorScheme.primary
                )
            }

            if (installedItems.isEmpty() && availableItems.isEmpty() && !storeLoading) {
                Text("Eklenti bulunamadı", style = AtolyeTextStyles.BodyMedium().copy(color = MaterialTheme.colorScheme.onSurfaceVariant), modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
                    .wrapContentSize(Alignment.Center))
            }
        }
    }
}

/** Kompakt eklenti ızgarası - sadece ikon + isim + aksiyon butonu */
@Composable
private fun CompactPluginGrid(
    items: List<StoreUiItem>,
    onAction: (StoreUiItem) -> Unit,
    actionIcon: ImageVector,
    actionColor: androidx.compose.ui.graphics.Color
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.pluginId }) { item ->
            val accent = com.atolye.design.AtolyeColorTokens.pluginAccent(item.pluginId)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp)
                    .background(MaterialTheme.colorScheme.surface, com.atolye.design.AtolyeShapes.CardShape)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    com.atolye.design.AtolyePluginIcon(
                        pluginId = item.pluginId,
                        size = 36.dp,
                        fallbackColor = accent
                    )
                    Text(
                        text = item.name,
                        style = AtolyeTextStyles.Caption().copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp).fillMaxWidth()
                    )
                    androidx.compose.material3.IconButton(
                        onClick = { onAction(item) },
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(actionIcon, contentDescription = null, tint = actionColor, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
