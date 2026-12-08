package com.atolye.host.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.atolye.host.AtolyeApplication
import com.atolye.host.R
import com.atolye.host.store.StoreCatalog
import com.atolye.host.store.StoreCatalogPlugin
import com.atolye.host.store.StoreUiItem
import com.toolbox.contract.InstalledPlugin
import com.toolbox.contract.PluginCategory
import com.toolbox.contract.PluginContract
import com.toolbox.plugin.PluginCommandSender
import com.toolbox.plugin.PluginSettingsKeys
import com.toolbox.plugin.PluginStatusReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val atolye = application as AtolyeApplication
    private val discovery = atolye.pluginDiscovery
    private val hostPrefs = appContext.getSharedPreferences(HostPrefs.HOST_PREFS, Context.MODE_PRIVATE)

    private val _items = MutableStateFlow<List<PluginUiItem>>(emptyList())
    val items: StateFlow<List<PluginUiItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _storeItems = MutableStateFlow<List<StoreUiItem>>(emptyList())
    val storeItems: StateFlow<List<StoreUiItem>> = _storeItems.asStateFlow()

    private val _storeLoading = MutableStateFlow(false)
    val storeLoading: StateFlow<Boolean> = _storeLoading.asStateFlow()

    private val _storeError = MutableStateFlow<String?>(null)
    val storeError: StateFlow<String?> = _storeError.asStateFlow()

    private val runtime = mutableMapOf<String, PluginRuntimeState>()

    // Drag-drop reorder: persist order to SharedPreferences
    private fun savePluginOrder(itemList: List<PluginUiItem>) {
        val order = itemList.map { it.plugin.metadata.pluginId }.joinToString(",")
        hostPrefs.edit().putString(HostPrefs.PLUGIN_ORDER_KEY, order).apply()
    }

    private fun applySavedOrder(discovered: List<PluginUiItem>): List<PluginUiItem> {
        val saved = hostPrefs.getString(HostPrefs.PLUGIN_ORDER_KEY, "")?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        if (saved.isEmpty()) return discovered
        val byId = discovered.associateBy { it.plugin.metadata.pluginId }
        val ordered = saved.mapNotNull { byId[it] }
        // Add any new plugins not in saved order at the end
        val remaining = discovered.filter { it.plugin.metadata.pluginId !in saved }
        return ordered + remaining
    }

    private val statusReceiver = PluginStatusReceiver().apply {
        setListener { status ->
            val prev = runtime[status.pluginId] ?: PluginRuntimeState()
            val mergedQs = prev.quickSettingValues.toMutableMap().apply { putAll(status.quickSettings) }
            runtime[status.pluginId] = prev.copy(
                running = status.running,
                quickSettingValues = mergedQs,
                remainingMs = status.remainingMs,
                statusText = status.statusText
            )
            _items.update { list ->
                list.map { if (it.plugin.metadata.pluginId == status.pluginId) it.copy(runtime = runtime[status.pluginId]!!) else it }
            }
        }
    }

    init {
        statusReceiver.register(appContext)
        loadPlugins()
        refreshStore()
    }

    override fun onCleared() {
        statusReceiver.unregister(appContext)
        super.onCleared()
    }

    fun loadPlugins(requestState: Boolean = true) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val installedIds = atolye.pluginStore.installedIds()
                val discovered = withContext(Dispatchers.IO) { discovery.discoverPlugins() }
                val newItems = discovered
                    .filter { it.metadata.pluginId in installedIds }
                    .map { p ->
                        val id = p.metadata.pluginId
                        val hidden = hostPrefs.getBoolean(HostPrefs.hiddenKey(id), false)
                        val visibleQs = hostPrefs.getString(HostPrefs.qsVisibleKey(id), "")
                            ?.split(',')?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
                        PluginUiItem(
                            plugin = p,
                            runtime = runtime[id] ?: PluginRuntimeState(),
                            hidden = hidden,
                            visibleQuickSettingKeys = visibleQs
                        )
                    }
                // Apply saved drag-drop order
                val orderedItems = applySavedOrder(newItems)
                _items.value = orderedItems
                if (requestState) requestStates(orderedItems)
            } catch (e: Exception) {
                _error.value = e.message ?: "Eklentiler yüklenemedi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun requestStates(items: List<PluginUiItem> = _items.value) {
        items.forEach { item ->
            val meta = item.plugin.metadata
            PluginCommandSender.requestState(appContext, item.plugin.packageName, meta.commandReceiver)
        }
    }

    fun setPluginHidden(pluginId: String, hidden: Boolean) {
        hostPrefs.edit().putBoolean(HostPrefs.hiddenKey(pluginId), hidden).apply()
        _items.update { list -> list.map { if (it.plugin.metadata.pluginId == pluginId) it.copy(hidden = hidden) else it } }
    }

    fun setVisibleQuickSettings(pluginId: String, keys: List<String>) {
        val value = keys.take(3).joinToString(",")
        hostPrefs.edit().putString(HostPrefs.qsVisibleKey(pluginId), value).apply()
        _items.update { list -> list.map { if (it.plugin.metadata.pluginId == pluginId) it.copy(visibleQuickSettingKeys = keys.take(3)) else it } }
    }

    fun sendStart(item: PluginUiItem): Boolean {
        val meta = item.plugin.metadata
        return PluginCommandSender.start(appContext, item.plugin.packageName, meta.commandReceiver)
    }

    fun sendStop(item: PluginUiItem): Boolean {
        val meta = item.plugin.metadata
        return PluginCommandSender.stop(appContext, item.plugin.packageName, meta.commandReceiver)
    }

    fun setQuickSetting(item: PluginUiItem, key: String, value: String): Boolean {
        val meta = item.plugin.metadata
        // optimistic update
        runtime[item.plugin.metadata.pluginId] = (runtime[item.plugin.metadata.pluginId] ?: PluginRuntimeState()).let { r ->
            r.copy(quickSettingValues = r.quickSettingValues.toMutableMap().apply { put(key, value) })
        }
        _items.update { list ->
            list.map { if (it.plugin.metadata.pluginId == item.plugin.metadata.pluginId) it.copy(runtime = runtime[item.plugin.metadata.pluginId]!!) else it }
        }
        return PluginCommandSender.setQuickSetting(appContext, item.plugin.packageName, meta.commandReceiver, key, value)
    }

    fun launchPlugin(item: PluginUiItem): Boolean = discovery.launchPlugin(item.plugin)
    fun openPluginSettings(item: PluginUiItem): Boolean = discovery.openPluginSettings(item.plugin)

    // ------------------------------------------------------------------
    // Mağaza (GitHub kataloğu) - kur / kaldır / yeniden ekle
    // ------------------------------------------------------------------

    fun isPluginInstalled(pluginId: String): Boolean = atolye.pluginStore.isInstalled(pluginId)

    /**
     * GitHub'daki `store/catalog.json` dosyasını indirir ve mağaza listesini
     * yeniden oluşturur. Ağ yoksa son başarılı katalog önbellekten kullanılır.
     */
    fun refreshStore() {
        viewModelScope.launch {
            _storeLoading.value = true
            _storeError.value = null
            try {
                val remote = atolye.pluginStore.fetchCatalog()
                val cached = atolye.pluginStore.cachedCatalog()
                val catalog = remote ?: cached
                _storeError.value = when {
                    remote != null -> null
                    cached != null -> appContext.getString(R.string.store_offline)
                    else -> appContext.getString(R.string.store_error)
                }
                val local = withContext(Dispatchers.IO) { discovery.discoverPlugins() }
                _storeItems.value = buildStoreItems(catalog, local)
            } catch (e: Exception) {
                _storeError.value = e.message ?: appContext.getString(R.string.store_error)
            } finally {
                _storeLoading.value = false
            }
        }
    }

    private fun buildStoreItems(
        catalog: StoreCatalog?,
        localPlugins: List<InstalledPlugin>
    ): List<StoreUiItem> {
        val installed = atolye.pluginStore.installedIds()
        val localById = localPlugins.associateBy { it.metadata.pluginId }
        val entries = catalog?.plugins?.takeIf { it.isNotEmpty() }
            ?: localPlugins.map {
                StoreCatalogPlugin(
                    pluginId = it.metadata.pluginId,
                    version = it.metadata.version
                )
            }

        return entries
            .distinctBy { it.pluginId }
            .map { entry ->
                val local = localById[entry.pluginId]
                StoreUiItem(
                    pluginId = entry.pluginId,
                    name = local?.metadata?.name ?: entry.name.ifBlank { entry.pluginId },
                    description = local?.metadata?.description ?: entry.description,
                    category = local?.metadata?.category ?: parseCategory(entry.category),
                    version = local?.metadata?.version ?: entry.version,
                    installed = entry.pluginId in installed && local != null,
                    availableLocally = local != null,
                    downloadUrl = entry.downloadUrl,
                )
            }
            .sortedWith(
                compareByDescending<StoreUiItem> { it.installed }
                    .thenBy { it.name.lowercase() }
            )
    }

    private fun parseCategory(raw: String): PluginCategory =
        runCatching { PluginCategory.valueOf(raw.uppercase()) }
            .getOrDefault(PluginCategory.TOOLS)

    /** Mağazadan eklenti ekle (etkinleştir + ana ekrana getir). */
    fun installPlugin(pluginId: String) {
        atolye.pluginStore.install(pluginId)
        atolye.pluginSettings.putBoolean(pluginId, PluginSettingsKeys.ENABLED, true)
        _storeItems.update { list ->
            list.map {
                if (it.pluginId == pluginId) it.copy(installed = it.availableLocally) else it
            }
        }
        loadPlugins()
    }

    /** Mağazadan eklenti kaldır (durdur + ana ekrandan çıkar). */
    fun uninstallPlugin(pluginId: String) {
        val item = _items.value.firstOrNull { it.plugin.metadata.pluginId == pluginId }
        if (item != null && item.runtime.running) sendStop(item)
        atolye.pluginStore.uninstall(pluginId)
        atolye.pluginSettings.putBoolean(pluginId, PluginSettingsKeys.ENABLED, false)
        runtime.remove(pluginId)
        _items.update { list ->
            list.filterNot { it.plugin.metadata.pluginId == pluginId }
        }
        _storeItems.update { list ->
            list.map { if (it.pluginId == pluginId) it.copy(installed = false) else it }
        }
    }

    // Update plugin order (for drag-drop reorder) and persist
    fun updatePluginOrder(fromIndex: Int, toIndex: Int) {
        _items.update { list ->
            if (fromIndex < 0 || fromIndex >= list.size || toIndex < 0 || toIndex >= list.size) return@update list
            val mutable = list.toMutableList()
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            savePluginOrder(mutable)
            mutable
        }
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = appContext.getSystemService(PowerManager::class.java) ?: return true
        return pm.isIgnoringBatteryOptimizations(appContext.packageName)
    }

    fun requestIgnoreBatteryOptimizationsIntent(): Intent {
        return Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${appContext.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun clearError() { _error.value = null }
}
