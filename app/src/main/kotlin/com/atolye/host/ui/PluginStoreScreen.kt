package com.atolye.host.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.atolye.design.AtolyeButton
import com.atolye.design.AtolyeButtonVariant
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeCategoryLabel
import com.atolye.design.AtolyeColorTokens
import com.atolye.design.AtolyeIconButton
import com.atolye.design.AtolyePluginIcon
import com.atolye.design.AtolyeScaffold
import com.atolye.design.AtolyeSpacing
import com.atolye.design.AtolyeTextStyles
import com.atolye.host.R
import com.atolye.host.store.StoreUiItem
import com.atolye.host.ui.components.categoryLabel

/**
 * GitHub kataloğundan beslenen eklenti mağazası.
 *
 * Kurulu eklentiler "Kaldır" ile ana ekrandan çıkarılır; kaldırılanlar
 * "Mağazada" bölümünde kalır ve "Ekle" ile yeniden kurulur. Liste her
 * açılışta GitHub'daki `store/catalog.json` dosyasından yenilenir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginStoreScreen(
    items: List<StoreUiItem>,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onInstall: (StoreUiItem) -> Unit,
    onUninstall: (StoreUiItem) -> Unit,
    onManageInstalled: () -> Unit = {}
) {
    var pendingUninstall by remember { mutableStateOf<StoreUiItem?>(null) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    val categories = listOf("Tümü", "Araçlar", "Ağ", "Ekran", "Sistem", "Medya")

    // Tek bir açılışta tek bir katalog yenilemesi yapılır.
    LaunchedEffect(Unit) { onRefresh() }

    AtolyeScaffold(
        title = stringResource(R.string.store_screen_title),
        subtitle = stringResource(R.string.store_subtitle),
        showBackButton = true,
        onBack = onBack,
        actions = {
            AtolyeIconButton(onClick = onRefresh, contentDescription = stringResource(R.string.store_refresh)) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.colorScheme.background)) {
            if (isLoading && items.isEmpty()) {
                Column(
                    Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text("Eklenti kataloğu yükleniyor…", style = MaterialTheme.typography.bodyLarge)
                    Text("Bu ekran yükleme boyunca boş bırakılmaz.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val filtered = items.filter { item ->
                    val matchesQuery = query.isBlank() || item.name.contains(query, true) || item.description.contains(query, true)
                    val matchesCategory = selectedCategory == "Tümü" || categoryLabel(item.category) == selectedCategory
                    matchesQuery && matchesCategory
                }
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(AtolyeSpacing.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.SectionGap)
                ) {
                    if (!error.isNullOrBlank() && items.isNotEmpty()) {
                        AtolyeCard(variant = AtolyeCardVariant.Secondary) {
                            Text("Katalog yenilenemedi", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                            Text(error, style = AtolyeTextStyles.BodySmall().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            AtolyeButton(onClick = onRefresh, variant = AtolyeButtonVariant.Outlined) { Text("Tekrar dene") }
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Eklenti ara") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { label ->
                            com.atolye.design.AtolyeFilterChip(
                                selected = selectedCategory == label,
                                onClick = { selectedCategory = label },
                                label = label
                            )
                        }
                    }

                    if (items.isEmpty()) {
                        if (error.isNullOrBlank()) {
                            EmptyStoreState(
                                title = "Mağazada eklenti bulunamadı",
                                message = "Daha sonra yeniden kontrol edebilirsin.",
                                onRetry = onRefresh,
                                onManage = onManageInstalled
                            )
                        } else {
                            EmptyStoreState(
                                title = "Mağaza şu an yüklenemedi",
                                message = "${error} Yüklü eklentilerin etkilenmedi.",
                                onRetry = onRefresh,
                                onManage = onManageInstalled
                            )
                        }
                    } else if (filtered.isEmpty()) {
                        Text("Bu arama veya kategori için eklenti bulunamadı.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { query = ""; selectedCategory = "Tümü" }) { Text("Filtreleri temizle") }
                    } else {
                        val installed = filtered.filter { it.installed }
                        val available = filtered.filterNot { it.installed }
                        if (installed.isNotEmpty()) {
                            Text(stringResource(R.string.store_installed_section), style = AtolyeTextStyles.CaptionBold())
                            installed.forEach { item -> StorePluginCard(item) { pendingUninstall = item } }
                        }
                        if (available.isNotEmpty()) {
                            Text(stringResource(R.string.store_available_section), style = AtolyeTextStyles.CaptionBold())
                            available.forEach { item -> StorePluginCard(item) { onInstall(item) } }
                        }
                    }
                    Text(stringResource(R.string.store_source), style = AtolyeTextStyles.Caption().copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }
            if (isLoading && items.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter), color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    pendingUninstall?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingUninstall = null },
            title = { Text(stringResource(R.string.card_delete_title)) },
            text = { Text(stringResource(R.string.store_uninstall_message, item.name)) },
            confirmButton = { TextButton(onClick = { pendingUninstall = null; onUninstall(item) }) { Text(stringResource(R.string.store_uninstall)) } },
            dismissButton = { TextButton(onClick = { pendingUninstall = null }) { Text(stringResource(R.string.cancel)) } },
            shape = RectangleShape
        )
    }
}

@Composable
private fun EmptyStoreState(title: String, message: String, onRetry: () -> Unit, onManage: () -> Unit) {
    AtolyeCard(variant = AtolyeCardVariant.Secondary) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            AtolyeButton(onClick = onRetry, variant = AtolyeButtonVariant.Primary) { Text("Tekrar dene") }
            TextButton(onClick = onManage) { Text("Yüklü eklentileri yönet") }
        }
    }
}

@Composable
private fun StorePluginCard(
    item: StoreUiItem,
    onToggle: () -> Unit,
) {
    val accent = AtolyeColorTokens.pluginAccent(item.pluginId)

    AtolyeCard(
        variant = AtolyeCardVariant.Primary,
        accent = accent
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
            ) {
                AtolyePluginIcon(
                    pluginId = item.pluginId,
                    size = 44.dp,
                    fallbackColor = accent
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(item.name, style = AtolyeTextStyles.CardTitle())
                    AtolyeCategoryLabel(categoryLabel = categoryLabel(item.category))
                }
                if (item.installed) {
                    Text(
                        text = stringResource(R.string.store_installed_badge),
                        style = AtolyeTextStyles.Caption().copy(
                            color = AtolyeColorTokens.StatusRunning,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Text(
                text = item.description.ifBlank { stringResource(R.string.store_no_description) },
                style = AtolyeTextStyles.BodySmall().copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(R.string.store_version, item.version),
                style = AtolyeTextStyles.Caption().copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            if (!item.availableLocally) {
                Text(
                    text = stringResource(R.string.store_unavailable),
                    style = AtolyeTextStyles.Caption().copy(
                        color = MaterialTheme.colorScheme.error
                    )
                )
            } else {
                AtolyeButton(
                    onClick = onToggle,
                    variant = if (item.installed) {
                        AtolyeButtonVariant.Outlined
                    } else {
                        AtolyeButtonVariant.Primary
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (item.installed) {
                            stringResource(R.string.store_uninstall)
                        } else {
                            stringResource(R.string.store_install)
                        }
                    )
                }
            }
        }
    }
}
