package com.atolye.host

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.atolye.design.AtolyeTheme
import com.atolye.design.AtolyeThemeType
import com.atolye.design.AtolyeThemeStore
import com.atolye.host.plugins.BuiltInPlugins
import com.atolye.host.ui.AboutAtolyeScreen
import com.atolye.host.ui.AppSettingsScreen
import com.atolye.host.ui.MainScreen
import com.atolye.host.ui.MainViewModel
import com.atolye.host.ui.PermissionSummaryScreen
import com.atolye.host.ui.PluginManagementScreen
import com.atolye.host.ui.PluginStoreScreen
import com.atolye.host.ui.PluginUiItem
import com.toolbox.plugin.autoscroll.AutoScrollKeys
import com.toolbox.plugin.autoscroll.AutoScrollOverlayService
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AtolyeApplication
        if (app.pluginStore.isInstalled(AutoScrollKeys.PLUGIN_ID)) AutoScrollOverlayService.ensureRunning(this)
        setContent {
            val themeType by app.theme.collectAsState()
            AtolyeTheme(themeType = themeType) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AtolyeApp(themeType = themeType, onThemeChange = app::setTheme)
                }
            }
        }
    }
}

private enum class AppDestination { HOME, SETTINGS, PLUGIN_MANAGEMENT, PERMISSIONS, ABOUT, STORE }

@Composable
private fun AtolyeApp(themeType: AtolyeThemeType, onThemeChange: (AtolyeThemeType) -> Unit) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val items by viewModel.items.collectAsState()
    val storeItems by viewModel.storeItems.collectAsState()
    val storeLoading by viewModel.storeLoading.collectAsState()
    val storeError by viewModel.storeError.collectAsState()
    val app = context.applicationContext as AtolyeApplication
    val discovery = app.pluginDiscovery
    var destination by remember { mutableStateOf(AppDestination.HOME) }
    val launchFailed = stringResource(R.string.launch_failed)
    val settingsUnavailable = stringResource(R.string.settings_unavailable)

    val createBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching { writePreferencesBackup(context, app, uri) }
                .onSuccess { Toast.makeText(context, "Yedek dışa aktarıldı", Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, "Yedek oluşturulamadı: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }
    BackHandler(enabled = destination != AppDestination.HOME) {
        destination = when (destination) {
            AppDestination.HOME -> AppDestination.HOME
            AppDestination.STORE -> AppDestination.HOME
            AppDestination.SETTINGS -> AppDestination.HOME
            else -> AppDestination.SETTINGS
        }
    }

    when (destination) {
        AppDestination.HOME -> MainScreen(
            themeType = themeType,
            onThemeChange = onThemeChange,
            onPluginClick = { item ->
                if (!discovery.launchPlugin(item.plugin, from = context)) Toast.makeText(context, launchFailed, Toast.LENGTH_SHORT).show()
            },
            onPluginSettingsClick = { item ->
                if (!viewModel.openPluginSettings(item)) Toast.makeText(context, settingsUnavailable, Toast.LENGTH_SHORT).show()
            },
            onSettingsClick = { destination = AppDestination.SETTINGS },
            onStoreClick = { destination = AppDestination.STORE },
            viewModel = viewModel
        )
        AppDestination.STORE -> PluginStoreScreen(
            items = storeItems,
            isLoading = storeLoading,
            error = storeError,
            onBack = { destination = AppDestination.HOME },
            onRefresh = { viewModel.refreshStore() },
            onInstall = { viewModel.installPlugin(it.pluginId) },
            onUninstall = { viewModel.uninstallPlugin(it.pluginId) },
            onManageInstalled = { destination = AppDestination.PLUGIN_MANAGEMENT }
        )
        AppDestination.SETTINGS -> AppSettingsScreen(
            installedCount = items.size,
            themeType = themeType,
            onThemeChange = onThemeChange,
            onBack = { destination = AppDestination.HOME },
            onManagePlugins = { destination = AppDestination.PLUGIN_MANAGEMENT },
            onPermissions = { destination = AppDestination.PERMISSIONS },
            onBackup = { createBackup.launch("atolye-yedek.json") },
            onAbout = { destination = AppDestination.ABOUT }
        )
        AppDestination.PLUGIN_MANAGEMENT -> PluginManagementScreen(
            items = items,
            onBack = { destination = AppDestination.SETTINGS },
            onRemove = { ids -> ids.forEach(viewModel::uninstallPlugin) }
        )
        AppDestination.PERMISSIONS -> PermissionSummaryScreen(onBack = { destination = AppDestination.SETTINGS })
        AppDestination.ABOUT -> AboutAtolyeScreen(onBack = { destination = AppDestination.SETTINGS })
    }
}

private fun writePreferencesBackup(context: Context, app: AtolyeApplication, uri: Uri) {
    val preferenceNames = buildList {
        add(AtolyeThemeStore.PREFERENCES_NAME)
        add("atolye_store")
        BuiltInPlugins.all.forEach { add("atolye_plugin_${it.pluginId}") }
    }.distinct()
    val prefsObject = JSONObject()
    preferenceNames.forEach { name ->
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val values = JSONObject()
        prefs.all.forEach { (key, value) ->
            when (value) {
                is Set<*> -> values.put(key, JSONArray(value.filterIsInstance<String>()))
                is String, is Boolean, is Int, is Long, is Float, is Double -> values.put(key, value)
            }
        }
        prefsObject.put(name, values)
    }
    val backup = JSONObject().put("schema", 1).put("createdAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date())).put("preferences", prefsObject)
    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(backup.toString(2)) }
        ?: error("Dosya açılamadı")
}
