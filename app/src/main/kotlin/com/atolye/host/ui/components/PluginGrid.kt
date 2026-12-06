package com.atolye.host.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.host.R
import com.atolye.host.ui.PluginUiItem
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeTextStyles

@Composable
fun PluginGrid(
    items: List<PluginUiItem>,
    onPluginClick: (PluginUiItem) -> Unit,
    onPluginSettingsClick: (PluginUiItem) -> Unit,
    onPowerClick: (PluginUiItem) -> Unit,
    onHideToggle: (PluginUiItem) -> Unit,
    onEditCard: (PluginUiItem) -> Unit,
    onQuickSettingChange: (PluginUiItem, String, String) -> Unit,
    onReorder: ((Int, Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onAddPlugin: (() -> Unit)? = null
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // Dört tema da aynı Brutalist ızgarayı kullanır; yalnızca renkler değişir.
        // Sabit iki sütun yerine kart için okunabilir bir minimum genişlik kullan.
        val columns = GridCells.Adaptive(minSize = 148.dp)
        val itemGap = 12.dp
        val featuredMinHeight = 232.dp
        val compactMinHeight = 196.dp
        val displayItems = items.sortedBy { if (it.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter") 0 else 1 }
        val movableItems = displayItems.filterNot { it.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter" }
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = columns,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                // Merkezi Ekle FAB'ı ve alt menünün son satırı örtmemesi için.
                bottom = 140.dp
            ),
            verticalArrangement = Arrangement.spacedBy(itemGap),
            horizontalArrangement = Arrangement.spacedBy(itemGap)
        ) {
            items(
                displayItems,
                key = { it.plugin.metadata.pluginId },
                span = { item ->
                    if (item.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter") GridItemSpan(maxLineSpan)
                    else GridItemSpan(1)
                }
            ) { item ->
                val index = items.indexOf(item)
                val isFeatured = item.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter"
                val movableIndex = movableItems.indexOf(item)
                PluginCard(
                    item = item,
                    onCardClick = { onPluginClick(item) },
                    onPluginSettingsClick = { onPluginSettingsClick(item) },
                    onPowerClick = { onPowerClick(item) },
                    onHideToggle = { onHideToggle(item) },
                    onEditCard = { onEditCard(item) },
                    onQuickSettingChange = { k, v -> onQuickSettingChange(item, k, v) },
                    onMoveUp = onReorder?.takeIf { !isFeatured && movableIndex > 0 }?.let { reorder ->
                        { reorder(index, items.indexOf(movableItems[movableIndex - 1])) }
                    },
                    onMoveDown = onReorder?.takeIf { !isFeatured && movableIndex < movableItems.lastIndex }?.let { reorder ->
                        { reorder(index, items.indexOf(movableItems[movableIndex + 1])) }
                    },
                    // Tüm kartlar aynı yükseklikte. İçerik azsa boş alan korunur.
                    modifier = Modifier.heightIn(min = if (isFeatured) featuredMinHeight else compactMinHeight),
                    featured = isFeatured
                )
            }
            if (onAddPlugin != null) {
                item(key = "brutalist-add-plugin", span = { GridItemSpan(1) }) {
                    AddPluginTile(
                        modifier = Modifier.heightIn(min = compactMinHeight),
                        onClick = onAddPlugin
                    )
                }
            }
        }
    }
}

@Composable
private fun AddPluginTile(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    AtolyeCard(
        modifier = modifier,
        variant = AtolyeCardVariant.Outlined,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "EKLENTİ EKLE",
                style = AtolyeTextStyles.CaptionBold().copy(letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Mağazadan seç",
                style = AtolyeTextStyles.Caption().copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyPluginsState(modifier: Modifier = Modifier, onAddPlugin: () -> Unit = {}) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(88.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
            }
            Text(stringResource(R.string.welcome_title), fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(stringResource(R.string.welcome_description), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            androidx.compose.material3.Button(onClick = onAddPlugin) { Text("Mağazayı aç") }
        }
    }
}

@Composable
fun EmptyRunningState(modifier: Modifier = Modifier, runningCount: Int, onShowAll: () -> Unit) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(if (runningCount == 0) "Şu anda çalışan araç yok" else "Çalışan araç bulunamadı", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("Tüm eklentileri görmek için filtreyi değiştir.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            androidx.compose.material3.TextButton(onClick = onShowAll) { Text("Tümünü göster") }
        }
    }
}

@Composable
fun LoadingGrid(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
