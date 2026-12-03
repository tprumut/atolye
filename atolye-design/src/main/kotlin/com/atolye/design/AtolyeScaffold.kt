package com.atolye.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.design.AtolyeThemeType

/**
 * Atölye 2.0 — Birleşik Scaffold Şablonu
 * Tüm ekranlar (ana, ayarlar, eklenti) bu şablonu kullanır.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtolyeScaffold(
    title: String,
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    containerColor: Color = MaterialTheme.colorScheme.background,
    content: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = containerColor,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Text(
                            text = title,
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        subtitle?.let {
                            Text(
                                text = it,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                },
                navigationIcon = if (showBackButton) {
                    {
                        IconButton(
                            onClick = onBack,
                            contentDescription = stringResource(com.atolye.host.R.string.back)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                } else {
                    null
                },
                actions = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = containerColor,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        content(paddingValues)
    }
}

/** Ana ekran özel Scaffold (tema, yenile, ayar butonları ile) */
@Composable
fun AtolyeMainScaffold(
    themeType: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit,
    onRefresh: () -> Unit,
    onSettings: () -> Unit,
    pluginCount: Int,
    hiddenCount: Int,
    showHidden: Boolean,
    onToggleHidden: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    containerColor: Color = MaterialTheme.colorScheme.background,
    content: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current
    val themeName = remember(themeType) {
        when (themeType) {
            AtolyeThemeType.KAGIT -> context.getString(com.atolye.host.R.string.theme_kagit)
            AtolyeThemeType.GECE_ATOLYESI -> context.getString(com.atolye.host.R.string.theme_gece)
            AtolyeThemeType.BAKIR -> context.getString(com.atolye.host.R.string.theme_bakir)
            AtolyeThemeType.DEVRE_KARTI -> context.getString(com.atolye.host.R.string.theme_devre)
            AtolyeThemeType.DYNAMIC -> context.getString(com.atolye.host.R.string.theme_dynamic)
        }
    }

    Scaffold(
        containerColor = containerColor,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(containerColor)
        ) {
            // Hex arka plan
            AtolyeHexBackground(
                modifier = Modifier.matchParentSize(),
                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Header Section
                AtolyeMainHeader(
                    pluginCount = pluginCount,
                    hiddenCount = hiddenCount,
                    showHidden = showHidden,
                    onToggleHidden = onToggleHidden,
                    onThemeClick = { onThemeChange(themeType) },
                    onRefreshClick = onRefresh,
                    onSettingsClick = onSettings
                )

                // Bölüm başlığı
                AtolyeSectionHeader(
                    title = stringResource(com.atolye.host.R.string.plugins_title),
                    count = pluginCount
                )

                // İçerik alanı
                content(paddingValues)
            }
        }
    }
}

/** Ana ekran başlık bölümü */
@Composable
fun AtolyeMainHeader(
    pluginCount: Int,
    hiddenCount: Int,
    showHidden: Boolean,
    onToggleHidden: () -> Unit,
    onThemeClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = AtolyeSpacing.ScreenHorizontalPadding,
                end = AtolyeSpacing.ScreenHorizontalPadding,
                top = AtolyeSpacing.HeaderPadding,
                bottom = AtolyeSpacing.HeaderVerticalGap
            ),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetLg),
            modifier = Modifier.weight(1f)
        ) {
            AtolyeAppLogo(size = 54.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Atölye",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = 46.sp
                )
                Text(
                    text = stringResource(com.atolye.host.R.string.app_tagline),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtolyeSpacing.InsetSm)
        ) {
            if (hiddenCount > 0) {
                TextButton(onClick = onToggleHidden) {
                    Text(
                        if (showHidden) stringResource(com.atolye.host.R.string.hide_hidden)
                        else stringResource(com.atolye.host.R.string.show_hidden),
                        fontSize = 12.sp
                    )
                }
            }
            AtolyeIconButton(
                onClick = onThemeClick,
                contentDescription = stringResource(com.atolye.host.R.string.change_theme)
            ) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            AtolyeIconButton(
                onClick = onRefreshClick,
                contentDescription = stringResource(com.atolye.host.R.string.refresh)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            AtolyeIconButton(
                onClick = onSettingsClick,
                contentDescription = stringResource(com.atolye.host.R.string.open_settings)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** Bölüm başlığı + ayırıcı */
@Composable
fun AtolyeSectionHeader(
    title: String,
    count: Int? = null,
    countLabel: Int? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AtolyeSpacing.DividerInset, vertical = AtolyeSpacing.InsetSm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (count != null) {
                Text(
                    text = countLabel?.let { stringResource(it, count) } ?: count.toString(),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        androidx.compose.material3.HorizontalDivider(
            modifier = Modifier.padding(horizontal = AtolyeSpacing.DividerInset),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(6.dp))
    }
}

/** Tema seçici dialog */
@Composable
fun AtolyeThemeSelectorDialog(
    currentTheme: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit,
    onDismiss: () -> Unit
) {
    val themes = listOf(
        AtolyeThemeType.KAGIT to stringResource(com.atolye.host.R.string.theme_kagit),
        AtolyeThemeType.GECE_ATOLYESI to stringResource(com.atolye.host.R.string.theme_gece),
        AtolyeThemeType.BAKIR to stringResource(com.atolye.host.R.string.theme_bakir),
        AtolyeThemeType.DEVRE_KARTI to stringResource(com.atolye.host.R.string.theme_devre),
        AtolyeThemeType.DYNAMIC to stringResource(com.atolye.host.R.string.theme_dynamic)
    )
    val scrollState = androidx.compose.foundation.rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(com.atolye.host.R.string.select_theme), style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                themes.forEach { (type, name) ->
                    val selected = currentTheme == type
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = androidx.compose.ui.semantics.Role.RadioButton) {
                                onThemeChange(type)
                                onDismiss()
                            }
                            .padding(horizontal = AtolyeSpacing.InsetSm, vertical = AtolyeSpacing.InsetMd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(
                            text = name,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = AtolyeSpacing.InsetLg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            softWrap = true,
                            maxLines = 2
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(com.atolye.host.R.string.close))
            }
        }
    )
}

/** Hexagonal arka plan deseni */
@Composable
fun AtolyeHexBackground(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val r = 34.dp.toPx()
        val w = r * 1.732f
        val hStep = r * 1.5f
        var row = 0
        var y = -r
        val width = size.width
        val height = size.height
        while (y < height + r) {
            val xOffset = if (row % 2 == 0) 0f else w / 2f
            var x = -w + xOffset
            while (x < width + w) {
                val path = androidx.compose.ui.graphics.Path()
                for (i in 0..5) {
                    val a = Math.toRadians((i * 60 - 30).toDouble())
                    val px = x + (r * cos(a)).toFloat()
                    val py = y + (r * sin(a)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = tint, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()))
                x += w
            }
            y += hStep
            row++
        }
    }
}