package com.atolye.host.ui

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.atolye.design.AtolyeThemeType
import com.atolye.host.BuildConfig
import com.atolye.host.R
import androidx.compose.ui.res.stringResource
import com.atolye.design.AtolyeTextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPageFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
fun AppSettingsScreen(
    installedCount: Int,
    themeType: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit,
    onBack: () -> Unit,
    onManagePlugins: () -> Unit,
    onPermissions: () -> Unit,
    onBackup: () -> Unit,
    onAbout: () -> Unit
) {
    var showThemes by remember { mutableStateOf(false) }
    SettingsPageFrame("Uygulama ayarları", onBack) {
        Text("Atölye’yi ve eklentilerini yönet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SettingsEntry(Icons.Default.Extension, "Eklenti yönetimi", "$installedCount eklenti · görüntüle veya Atölye’den kaldır", onManagePlugins)
        SettingsEntry(Icons.Default.Security, "İzin özeti", "Gerekli Android erişimlerini gözden geçir", onPermissions)
        SettingsEntry(Icons.Default.Palette, "Tema ve görünüm", "${themeType.displayName} · tema seç", { showThemes = true })
        SettingsEntry(Icons.Default.Backup, "Yedekleme", "Uygulama ve eklenti tercihlerini JSON olarak dışa aktar", onBackup)
        SettingsEntry(Icons.Default.Info, "Hakkında", "Sürüm ${BuildConfig.VERSION_NAME} · lisanslar", onAbout)
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
            Text("Eklenti ayarları her aracın kendi ekranında bulunur.", Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (showThemes) {
        AlertDialog(
            onDismissRequest = { showThemes = false },
            title = { Text("Tema ve görünüm") },
            text = {
                Column {
                    AtolyeThemeType.selectable.forEach { type ->
                        Row(
                            Modifier.fillMaxWidth().height(52.dp).clickable { onThemeChange(type); showThemes = false }.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = type == themeType, onClick = { onThemeChange(type); showThemes = false })
                            Text(type.displayName, Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemes = false }) { Text("Kapat") } }
        )
    }
}

@Composable
private fun SettingsEntry(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, summary: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PluginManagementScreen(items: List<PluginUiItem>, onBack: () -> Unit, onRemove: (List<String>) -> Unit) {
    var selected by remember(items) { mutableStateOf(emptySet<String>()) }
    var showRemoveConfirm by remember { mutableStateOf(false) }
    SettingsPageFrame("Eklenti yönetimi", onBack) {
        Text("Buradan birden fazla eklentiyi seçip Atölye ana ekranından kaldırabilirsin. Bu işlem eklentinin ayrı APK dosyasını silmez.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (items.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                Text("Yönetilecek eklenti yok.", Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${items.size} eklenti", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { selected = if (selected.size == items.size) emptySet() else items.map { it.plugin.metadata.pluginId }.toSet() }) {
                    Text(if (selected.size == items.size) "Seçimi temizle" else "Tümünü seç")
                }
            }
            items.forEach { item ->
                val id = item.plugin.metadata.pluginId
                Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().clickable { selected = if (id in selected) selected - id else selected + id }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = id in selected, onCheckedChange = { checked -> selected = if (checked) selected + id else selected - id })
                        Column(Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(item.plugin.metadata.name, style = MaterialTheme.typography.titleMedium)
                            Text(if (item.runtime.running) "Çalışıyor" else "Ana ekranda etkin", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            TextButton(onClick = { showRemoveConfirm = true }, enabled = selected.isNotEmpty()) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Text("  Seçilenleri Atölye’den kaldır (${selected.size})")
            }
        }
    }
    if (showRemoveConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            title = { Text("Eklentileri kaldır") },
            text = { Text("Seçilen ${selected.size} eklenti Atölye ana ekranından çıkarılacak. APK dosyaları silinmez ve eklentiler daha sonra tekrar eklenebilir.") },
            confirmButton = { TextButton(onClick = { val ids = selected.toList(); showRemoveConfirm = false; selected = emptySet(); onRemove(ids) }) { Text("Kaldır") } },
            dismissButton = { TextButton(onClick = { showRemoveConfirm = false }) { Text("Vazgeç") } }
        )
    }
}

private data class PermissionStatus(val title: String, val summary: String, val granted: Boolean, val action: () -> Unit)

@Composable
fun PermissionSummaryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event -> if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refreshKey++ }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val statusItems = remember(context, refreshKey) {
        fun open(action: String) { runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
        val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val accessibility = listOf("com.toolbox.plugin.autoscroll.AutoScrollAccessibilityService", "com.toolbox.plugin.uykucu.UykucuAccessibilityService").any { enabledServices.contains(it) }
        val overlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
        val battery = context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true
        val usage = runCatching {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName) else @Suppress("DEPRECATION") appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
        listOf(
            PermissionStatus("Erişilebilirlik", "Otomatik Kaydırma ve Uykucu için; Android Ayarları’ndan yönetilir.", accessibility) { open(Settings.ACTION_ACCESSIBILITY_SETTINGS) },
            PermissionStatus("Diğer uygulamaların üzerinde göster", "Yalnızca kaplama kullanan araçlarda gereklidir.", overlay) { open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) },
            PermissionStatus("Kullanım erişimi", "Uygulama bazlı ekran açık tutma özelliği için gerekebilir.", usage) { open(Settings.ACTION_USAGE_ACCESS_SETTINGS) },
            PermissionStatus("Pil kısıtlaması", "Arka plan servislerinin daha kararlı çalışmasına yardımcı olur.", battery) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) open(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            }
        )
    }
    SettingsPageFrame("İzin özeti", onBack) {
        Text("İzinleri Android yönetir; Atölye burada durumları topluca gösterir ve ilgili sistem ekranını açar.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        statusItems.forEach { item ->
            Surface(Modifier.fillMaxWidth().clickable { item.action() }, color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (item.granted) Icons.Default.CheckCircle else Icons.Default.Warning, contentDescription = null, tint = if (item.granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (item.granted) "Durum: verildi" else "Durum: gerekli olabilir · Ayarı aç", style = MaterialTheme.typography.labelMedium, color = if (item.granted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun AboutAtolyeScreen(onBack: () -> Unit) {
    SettingsPageFrame("Hakkında", onBack) {
        Text("Atölye", style = MaterialTheme.typography.headlineMedium)
        Text("Sürüm ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.titleMedium)
        Text("Küçük ve odaklı araçları tek yerden yönet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
