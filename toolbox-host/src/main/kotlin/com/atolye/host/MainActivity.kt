package com.atolye.host

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import com.atolye.host.ui.MainScreen
import com.atolye.host.ui.MainViewModel
import com.atolye.host.ui.PluginSettingsScreen
import com.atolye.host.ui.PluginStoreScreen
import com.atolye.host.ui.PluginUiItem
import com.toolbox.plugin.autoscroll.AutoScrollKeys
import com.toolbox.plugin.autoscroll.AutoScrollOverlayService

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as AtolyeApplication

        // Yüzen tuş yalnızca kaydırma hâlâ çalışıyorsa geri yüklenir.
        if (app.pluginStore.isInstalled(AutoScrollKeys.PLUGIN_ID)) {
            AutoScrollOverlayService.ensureRunning(this)
        }
        // Uyanık eklentisi (KeepAwake) artık uygulama açılışında otomatik başlamıyor;
        // kullanıcı karttan başlattığında başlar (diğer eklentilerle tutarlı).

        setContent {
            val themeType by app.theme.collectAsState()

            AtolyeTheme(themeType = themeType) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AtolyeApp(
                        themeType = themeType,
                        onThemeChange = app::setTheme
                    )
                }
            }
        }
    }
}

@Composable
private fun AtolyeApp(
    themeType: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit
) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val items by viewModel.items.collectAsState()
    val storeItems by viewModel.storeItems.collectAsState()
    val storeLoading by viewModel.storeLoading.collectAsState()
    val storeError by viewModel.storeError.collectAsState()
    val app = context.applicationContext as AtolyeApplication
    val discovery = app.pluginDiscovery

    // Kart tıklaması doğrudan eklentiyi açar. Ayarlar düğmesi tüm eklentilerin
    // ayarlarını, "Eklenti ekle" ise GitHub kataloğundan beslenen mağazayı açar.
    var settingsOpen by remember { mutableStateOf(false) }
    var storeOpen by remember { mutableStateOf(false) }

    val launchFailed = stringResource(R.string.launch_failed)

    fun launch(item: PluginUiItem) {
        if (!discovery.launchPlugin(item.plugin, from = context)) {
            Toast.makeText(context, launchFailed, Toast.LENGTH_SHORT).show()
        }
    }

    when {
        storeOpen -> {
            BackHandler { storeOpen = false }
            PluginStoreScreen(
                items = storeItems,
                isLoading = storeLoading,
                error = storeError,
                onBack = { storeOpen = false },
                onRefresh = { viewModel.refreshStore() },
                onInstall = { item -> viewModel.installPlugin(item.pluginId) },
                onUninstall = { item -> viewModel.uninstallPlugin(item.pluginId) }
            )
        }

        settingsOpen -> {
            BackHandler { settingsOpen = false }
            PluginSettingsScreen(
                items = items,
                onBack = { settingsOpen = false },
                onPowerToggle = { item ->
                    if (item.runtime.running) viewModel.sendStop(item) else viewModel.sendStart(item)
                },
                onQuickSettingChange = { item, key, value ->
                    viewModel.setQuickSetting(item, key, value)
                }
            )
        }

        else -> {
            MainScreen(
                themeType = themeType,
                onThemeChange = onThemeChange,
                onPluginClick = { item -> launch(item) },
                onSettingsClick = { settingsOpen = true },
                onStoreClick = { storeOpen = true },
                viewModel = viewModel
            )
        }
    }
}