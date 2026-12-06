package com.atolye.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atolye.design.AtolyeThemeType
import kotlin.math.cos
import kotlin.math.sin

/**
 * Atölye 2.0 — Birleşik Scaffold Şablonu
 * Tüm ekranlar (ana, ayarlar, eklenti) bu şablonu kullanır.
 */

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
    Scaffold(
        containerColor = containerColor,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { AtolyeTopAppBar(
            title = title,
            subtitle = subtitle,
            showBackButton = showBackButton,
            onBack = onBack,
            actions = actions,
            containerColor = containerColor
        ) }
    ) { paddingValues ->
        content(paddingValues)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtolyeTopAppBar(
    title: String,
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color
) {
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
            @Composable {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        } else {
            @Composable { }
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

/** Ana ekran özel Scaffold (tema, yenile, ayar butonları ile) */
@OptIn(ExperimentalFoundationApi::class)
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
    title: String,
    subtitle: String,
    refreshContentDescription: String,
    settingsContentDescription: String,
    themeContentDescription: String,
    toggleHiddenText: (Boolean) -> String,
    sectionTitle: String,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    containerColor: Color = MaterialTheme.colorScheme.background,
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    var showThemePicker by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = containerColor,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(containerColor)
        ) {
            // Yeni konseptlerde düz zemin, klasik temalarda hex atölye deseni.
            if (themeType !in setOf(AtolyeThemeType.EDITORIAL, AtolyeThemeType.CYBER, AtolyeThemeType.RETRO_BRASS, AtolyeThemeType.BRUTALIST)) {
                AtolyeHexBackground(
                    modifier = Modifier.matchParentSize(),
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                )
            }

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
                    onThemeClick = { showThemePicker = true },
                    onRefreshClick = onRefresh,
                    onSettingsClick = onSettings,
                    title = title,
                    subtitle = subtitle,
                    refreshContentDescription = refreshContentDescription,
                    settingsContentDescription = settingsContentDescription,
                    themeContentDescription = themeContentDescription,
                    toggleHiddenText = toggleHiddenText
                )

                // Bölüm başlığı
                AtolyeSectionHeader(
                    title = when (themeType) {
                        AtolyeThemeType.EDITORIAL -> "KULLANIMA HAZIR"
                        AtolyeThemeType.CYBER -> "SİSTEM MODÜLLERİ"
                        AtolyeThemeType.RETRO_BRASS -> "Tezgâhım"
                        AtolyeThemeType.BRUTALIST -> "TEZGÂH"
                        else -> sectionTitle
                    },
                    count = if (themeType == AtolyeThemeType.BRUTALIST) null else pluginCount
                )

                // İçerik alanı
                content(paddingValues)
            }
        }
    }
    if (showThemePicker) {
        AtolyeThemeSelectorDialog(
            currentTheme = themeType,
            onThemeChange = onThemeChange,
            onDismiss = { showThemePicker = false },
            themes = listOf(
                AtolyeThemeType.EDITORIAL to "02 · Editoryal İsviçre",
                AtolyeThemeType.CYBER to "03 · Neon Siber",
                AtolyeThemeType.RETRO_BRASS to "04 · Retro Pirinç",
                AtolyeThemeType.BRUTALIST to "05 · Brutalist Turuncu",
                AtolyeThemeType.KAGIT to "Kâğıt Atölyesi",
                AtolyeThemeType.GECE_ATOLYESI to "Gece Atölyesi",
                AtolyeThemeType.BAKIR to "Bakır Tezgâh",
                AtolyeThemeType.DEVRE_KARTI to "Devre Kartı",
                AtolyeThemeType.DYNAMIC to "Dinamik (Sistem)"
            ),
            selectThemeTitle = "Tasarım seç",
            closeText = "Kapat"
        )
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
    onSettingsClick: () -> Unit,
    title: String,
    subtitle: String,
    refreshContentDescription: String,
    settingsContentDescription: String,
    themeContentDescription: String,
    toggleHiddenText: (Boolean) -> String
) {
    val themeType = LocalAtolyeThemeType.current
    if (themeType == AtolyeThemeType.BRUTALIST) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AtolyeSpacing.ScreenHorizontalPadding,
                    end = AtolyeSpacing.ScreenHorizontalPadding,
                    top = AtolyeSpacing.HeaderPadding,
                    bottom = AtolyeSpacing.HeaderVerticalGap
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ATÖLYE",
                        fontSize = 54.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.5).sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    Row(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .width(210.dp)
                            .height(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.35f)
                                .height(5.dp)
                                .background(MaterialTheme.colorScheme.onBackground)
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.65f)
                                .height(5.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "01 / ARAÇLAR",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hiddenCount > 0) {
                            TextButton(onClick = onToggleHidden) {
                                Text(toggleHiddenText(showHidden), fontSize = 11.sp)
                            }
                        }
                        AtolyeIconButton(
                            onClick = onThemeClick,
                            contentDescription = themeContentDescription
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        AtolyeIconButton(
                            onClick = onRefreshClick,
                            contentDescription = refreshContentDescription
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        return
    }
    val titleSize = when (themeType) {
        AtolyeThemeType.EDITORIAL -> 34.sp
        AtolyeThemeType.CYBER -> 36.sp
        AtolyeThemeType.RETRO_BRASS -> 40.sp
        AtolyeThemeType.BRUTALIST -> 40.sp
        else -> 44.sp
    }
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
                    text = title,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = when (themeType) {
                        AtolyeThemeType.RETRO_BRASS -> androidx.compose.ui.text.font.FontFamily.Serif
                        AtolyeThemeType.CYBER -> androidx.compose.ui.text.font.FontFamily.Monospace
                        else -> androidx.compose.ui.text.font.FontFamily.SansSerif
                    },
                    letterSpacing = if (themeType == AtolyeThemeType.BRUTALIST) 1.2.sp else 0.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = (titleSize.value + 2f).sp
                )
                Text(
                    text = subtitle,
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
                        toggleHiddenText(showHidden),
                        fontSize = 12.sp
                    )
                }
            }
            AtolyeIconButton(
                onClick = onThemeClick,
                contentDescription = themeContentDescription
            ) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            AtolyeIconButton(
                onClick = onRefreshClick,
                contentDescription = refreshContentDescription
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            AtolyeIconButton(
                onClick = onSettingsClick,
                contentDescription = settingsContentDescription
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** Uygulama logosu */
@Composable
fun AtolyeAppLogo(size: androidx.compose.ui.unit.Dp = 54.dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Custom logo - can be replaced with ImageVector
        Text(
            text = "🛠",
            fontSize = (size.value * 0.6).sp
        )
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
                fontSize = when (LocalAtolyeThemeType.current) {
                    AtolyeThemeType.EDITORIAL -> 22.sp
                    AtolyeThemeType.CYBER -> 22.sp
                    AtolyeThemeType.RETRO_BRASS -> 28.sp
                    AtolyeThemeType.BRUTALIST -> 26.sp
                    else -> 30.sp
                },
                fontWeight = FontWeight.Bold,
                fontFamily = if (LocalAtolyeThemeType.current == AtolyeThemeType.RETRO_BRASS)
                    androidx.compose.ui.text.font.FontFamily.Serif else androidx.compose.ui.text.font.FontFamily.SansSerif,
                letterSpacing = if (LocalAtolyeThemeType.current == AtolyeThemeType.BRUTALIST) 0.8.sp else 0.sp,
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
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = AtolyeSpacing.DividerInset),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(6.dp))
    }
}

/** Tema seçici dialog */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtolyeThemeSelectorDialog(
    currentTheme: AtolyeThemeType,
    onThemeChange: (AtolyeThemeType) -> Unit,
    onDismiss: () -> Unit,
    themes: List<Pair<AtolyeThemeType, String>>,
    selectThemeTitle: String,
    closeText: String
) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AtolyeShapes.DialogShape,
        title = {
            Text(text = selectThemeTitle, style = MaterialTheme.typography.titleLarge)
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
                            .clickable(role = Role.RadioButton) {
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
                Text(closeText)
            }
        }
    )
}

/** Hexagonal arka plan deseni */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AtolyeHexBackground(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val r = 34.dp.toPx()
        val w = r * 1.732f
        val hStep = r * 1.5f
        var row = 0
        var y = -r
        val width = this.size.width
        val height = this.size.height
        while (y < height + r) {
            val xOffset = if (row % 2 == 0) 0f else w / 2f
            var x = -w + xOffset
            while (x < width + w) {
                val path = Path()
                for (i in 0..5) {
                    val a = Math.toRadians((i * 60 - 30).toDouble())
                    val px = x + (r * cos(a)).toFloat()
                    val py = y + (r * sin(a)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = tint, style = Stroke(width = 1.dp.toPx()))
                x += w
            }
            y += hStep
            row++
        }
    }
}
