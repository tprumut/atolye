package com.atolye.host.store

import android.content.Context
import com.toolbox.contract.PluginCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub deposundaki eklenti kataloğu.
 *
 * Katalog, Atölye'nin "mağaza" kaynağıdır: uygulama açılışta bu dosyayı
 * `store/catalog.json` yolundan indirir ve hangi eklentilerin sunulduğunu
 * buradan öğrenir. Böylece yeni bir eklenti eklendiğinde uygulamanın yeni
 * sürümünü beklemek yerine katalog güncellenebilir.
 */
@Serializable
data class StoreCatalog(
    val schema: Int = 1,
    val plugins: List<StoreCatalogPlugin> = emptyList(),
)

@Serializable
data class StoreCatalogPlugin(
    val pluginId: String,
    val version: Int = 1,
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val downloadUrl: String? = null,
)

/**
 * Mağaza ekranında gösterilen birleşik eklenti bilgisi.
 *
 * Ad/açıklama/kategori gibi yerelleştirilmiş alanlar mümkünse uygulama
 * içindeki gerçek eklenti tanımından, yoksa GitHub kataloğundan gelir.
 */
data class StoreUiItem(
    val pluginId: String,
    val name: String,
    val description: String,
    val category: PluginCategory,
    val version: Int,
    val installed: Boolean,
    val availableLocally: Boolean,
    val downloadUrl: String? = null,
)

/**
 * Eklenti kurulum durumunu ve GitHub kataloğunu yönetir.
 *
 * Eklentiler şu an Atölye APK'sının içinde derlendiği için "kurulum"
 * eklentiyi etkinleştirip ana ekrana eklemek, "kaldırma" ise devre dışı
 * bırakıp ana ekrandan çıkarmak anlamına gelir. Kaldırılan eklenti mağaza
 * listesinde kalır ve tekrar eklenebilir.
 */
class PluginStoreManager(
    context: Context,
    private val builtInPluginIds: List<String>,
) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    init {
        // İlk açılışta (ve 0.1.6'dan yükseltmede) tüm yerleşik eklentiler
        // kurulu kabul edilir; böylece mevcut kullanıcı deneyimi bozulmaz.
        if (!prefs.contains(KEY_INSTALLED)) {
            prefs.edit()
                .putStringSet(KEY_INSTALLED, builtInPluginIds.toSet())
                .apply()
        }
    }

    fun installedIds(): Set<String> =
        prefs.getStringSet(KEY_INSTALLED, emptySet())?.toSet() ?: emptySet()

    fun isInstalled(pluginId: String): Boolean = pluginId in installedIds()

    fun install(pluginId: String) {
        val ids = installedIds().toMutableSet().apply { add(pluginId) }
        prefs.edit().putStringSet(KEY_INSTALLED, ids).apply()
    }

    fun uninstall(pluginId: String) {
        val ids = installedIds().toMutableSet().apply { remove(pluginId) }
        prefs.edit().putStringSet(KEY_INSTALLED, ids).apply()
    }

    /** Son başarılı indirilen katalog (çevrimdışı kullanım için). */
    fun cachedCatalog(): StoreCatalog? {
        val raw = prefs.getString(KEY_CATALOG, null) ?: return null
        return runCatching { json.decodeFromString<StoreCatalog>(raw) }.getOrNull()
    }

    /**
     * GitHub'daki güncel kataloğu indirir. Başarılıysa önbelleğe yazar.
     * Ağ/ayrıştırma hatasında `null` döner; çağıran taraf önbelleğe düşer.
     */
    suspend fun fetchCatalog(): StoreCatalog? = withContext(Dispatchers.IO) {
        val raw = download(CATALOG_URL) ?: return@withContext null
        val parsed = runCatching { json.decodeFromString<StoreCatalog>(raw) }.getOrNull()
            ?: return@withContext null
        prefs.edit().putString(KEY_CATALOG, raw).apply()
        parsed
    }

    private fun download(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Atolye-Android")
            }
            if (connection.responseCode !in 200..299) return null
            connection.inputStream.bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        /**
         * Mağaza kataloğunun genel adresi. Depoya yeni eklenti eklendiğinde
         * yalnızca `store/catalog.json` güncellenir; uygulama yeniden
         * derlenmeden yeni eklentiyi mağazada listeler.
         */
        const val CATALOG_URL =
            "https://raw.githubusercontent.com/tprumut/atolye/master/store/catalog.json"

        private const val PREFS = "atolye_store"
        private const val KEY_INSTALLED = "installed_plugin_ids"
        private const val KEY_CATALOG = "cached_catalog"
    }
}
