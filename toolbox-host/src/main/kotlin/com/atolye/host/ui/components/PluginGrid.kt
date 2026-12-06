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
import com.atolye.design.AtolyeThemeType
import com.atolye.design.LocalAtolyeThemeType
import com.atolye.design.AtolyeCard
import com.atolye.design.AtolyeCardVariant
import com.atolye.design.AtolyeTextStyles

@Composable
fun PluginGrid(
    items: List<PluginUiItem>,
    onPluginClick: (PluginUiItem) -> Unit,
    onPowerClick: (PluginUiItem) -> Unit,
    onHideToggle: (PluginUiItem) -> Unit,
    onEditCard: (PluginUiItem) -> Unit,
    onQuickSettingChange: (PluginUiItem, String, String) -> Unit,
    onReorder: ((Int, Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onAddPlugin: (() -> Unit)? = null
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val themeType = LocalAtolyeThemeType.current
        // Mockup 2/4/5: hız aracı tam genişlikte öne çıkar; 3: konsol listesi.
        val columns = when (themeType) {
            AtolyeThemeType.CYBER -> if (maxWidth >= 1200.dp) 2 else 1
            AtolyeThemeType.EDITORIAL, AtolyeThemeType.RETRO_BRASS, AtolyeThemeType.BRUTALIST -> when {
                maxWidth >= 1200.dp -> 3
                else -> 2
            }
            else -> when {
                maxWidth >= 1200.dp -> 3
                maxWidth >= 640.dp -> 2
                else -> 1
            }
        }
        val itemGap = if (themeType == AtolyeThemeType.BRUTALIST) 10.dp else 14.dp
        val featuredMinHeight = when (themeType) {
            AtolyeThemeType.RETRO_BRASS -> 300.dp
            AtolyeThemeType.CYBER -> 250.dp
            AtolyeThemeType.BRUTALIST -> 232.dp
            else -> 240.dp
        }
        val compactMinHeight = when (themeType) {
            AtolyeThemeType.BRUTALIST -> 196.dp
            AtolyeThemeType.RETRO_BRASS -> 260.dp
            else -> 230.dp
        }
        val designedLayout = themeType in setOf(
            AtolyeThemeType.EDITORIAL, AtolyeThemeType.CYBER,
            AtolyeThemeType.RETRO_BRASS, AtolyeThemeType.BRUTALIST
        )
        val displayItems = if (designedLayout) {
            items.sortedBy { if (it.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter") 0 else 1 }
        } else items
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                // FAB'ın son satırı örtmemesi için alt boşluk.
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(itemGap),
            horizontalArrangement = Arrangement.spacedBy(itemGap)
        ) {
            items(
                displayItems,
                key = { it.plugin.metadata.pluginId },
                span = { item ->
                    if (designedLayout && item.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter") GridItemSpan(maxLineSpan)
                    else GridItemSpan(1)
                }
            ) { item ->
                val index = items.indexOf(item)
                val isFeatured = designedLayout && item.plugin.metadata.pluginId == "com.toolbox.plugin.speedmeter"
                PluginCard(
                    item = item,
                    onCardClick = { onPluginClick(item) },
                    onPowerClick = { onPowerClick(item) },
                    onHideToggle = { onHideToggle(item) },
                    onEditCard = { onEditCard(item) },
                    onQuickSettingChange = { k, v -> onQuickSettingChange(item, k, v) },
                    onDragStart = onReorder?.let { reorder ->
                        { reorder(index, index) } // placeholder - actual drag logic in PluginCard
                    },
                    // Tüm kartlar aynı yükseklikte. İçerik azsa boş alan korunur.
                    modifier = Modifier.heightIn(min = if (isFeatured) featuredMinHeight else compactMinHeight),
                    featured = isFeatured
                )
            }
            if (themeType == AtolyeThemeType.BRUTALIST && onAddPlugin != null) {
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
        }
    }
}

@Composable
fun EmptyPluginsState(modifier: Modifier = Modifier) {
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
        }
    }
}

@Composable
fun LoadingGrid(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
