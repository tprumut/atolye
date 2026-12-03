package com.atolye.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Atölye 2.0 — Birleşik Buton Sistemi
 */

enum class AtolyeButtonVariant {
    /** Ana eylem: Primary renk, 50dp yükseklik */
    Primary,
    /** İkincil eylem: surfaceVariant, 48dp yükseklik */
    Secondary,
    /** Çerçeveli: outline, 48dp yükseklik */
    Outlined,
    /** Yıkıcı eylem: Error renk, 50dp yükseklik */
    Destructive,
    /** Sadece ikon: 44dp daire, surface zemin */
    IconOnly,
    /** Güç butonu: 40dp daire, durum renkli */
    Power,
    /** Küçük buton: 36dp yükseklik, compact */
    Compact,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtolyeButton(
    onClick: () -> Unit,
    variant: AtolyeButtonVariant = AtolyeButtonVariant.Primary,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isIconOnly = variant == AtolyeButtonVariant.IconOnly
    val isPower = variant == AtolyeButtonVariant.Power

    when (variant) {
        AtolyeButtonVariant.Primary -> {
            Button(
                onClick = onClick,
                modifier = modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = enabled,
                shape = AtolyeShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.primary.copy(alpha = 0.38f),
                    disabledContentColor = colors.onPrimary.copy(alpha = 0.38f)
                )
            ) {
                content()
            }
        }
        AtolyeButtonVariant.Secondary -> {
            Button(
                onClick = onClick,
                modifier = modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = enabled,
                shape = AtolyeShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surfaceVariant,
                    contentColor = colors.onSurfaceVariant,
                    disabledContainerColor = colors.surfaceVariant.copy(alpha = 0.38f),
                    disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                content()
            }
        }
        AtolyeButtonVariant.Outlined -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = enabled,
                shape = AtolyeShapes.ButtonShape,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (enabled) colors.outline else colors.outline.copy(alpha = 0.38f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (enabled) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                content()
            }
        }
        AtolyeButtonVariant.Destructive -> {
            Button(
                onClick = onClick,
                modifier = modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = enabled,
                shape = AtolyeShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError,
                    disabledContainerColor = colors.error.copy(alpha = 0.38f),
                    disabledContentColor = colors.onError.copy(alpha = 0.38f)
                )
            ) {
                content()
            }
        }
        AtolyeButtonVariant.Compact -> {
            Button(
                onClick = onClick,
                modifier = modifier
                    .height(36.dp)
                    .padding(horizontal = AtolyeSpacing.InsetMd),
                enabled = enabled,
                shape = AtolyeShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                content()
            }
        }
        AtolyeButtonVariant.IconOnly -> {
            // IconButton yerine custom daire buton (tema uyumlu)
            val bgColor by remember { mutableStateOf(colors.surface) }
            val borderColor by remember { mutableStateOf(colors.outline) }

            Box(
                modifier = modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(1.dp, borderColor, CircleShape)
                    .clickable(enabled = enabled, onClick = onClick, onClickLabel = ""),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
        AtolyeButtonVariant.Power -> {
            // Power butonu özel - AtolyePowerButton kullanılır
            // Bu varyant sadece tamamlayıcı için var
            AtolyeButton(onClick, AtolyeButtonVariant.IconOnly, modifier, enabled, content)
        }
    }
}

/** İkonlu buton yardımcıları */
@Composable
fun AtolyeButtonPrimary(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    AtolyeButton(
        onClick = onClick,
        variant = AtolyeButtonVariant.Primary,
        modifier = modifier,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.let {
                it()
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(AtolyeSpacing.IconTextGap))
            }
            Text(
                text = text,
                style = AtolyeTextStyles.LabelLarge().copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
fun AtolyeButtonOutlined(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    AtolyeButton(
        onClick = onClick,
        variant = AtolyeButtonVariant.Outlined,
        modifier = modifier,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.let {
                it()
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(AtolyeSpacing.IconTextGap))
            }
            Text(
                text = text,
                style = AtolyeTextStyles.LabelLarge().copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
fun AtolyeButtonDestructive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true
) {
    AtolyeButton(
        onClick = onClick,
        variant = AtolyeButtonVariant.Destructive,
        modifier = modifier,
        enabled = enabled
    ) {
        Text(
            text = text,
            style = AtolyeTextStyles.LabelLarge().copy(fontWeight = FontWeight.Medium)
        )
    }
}

/** 44dp yuvarlak ikon butonu (Header aksiyonları için) */
@Composable
fun AtolyeIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick, onClickLabel = contentDescription)
            .semantics {
                this.role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Güç butonu (Kart sağ üstü) */
@Composable
fun AtolyePowerButton(
    running: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val successColor = AtolyeColorTokens.StatusRunning
    val bg by animateColorAsState(if (running) successColor else MaterialTheme.colorScheme.surface, tween(180))
    val borderColor by animateColorAsState(if (running) successColor else MaterialTheme.colorScheme.outline, tween(180))
    val tint by animateColorAsState(if (running) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, tween(180))

    Box(
        modifier = modifier
            .size(40.dp)
            .semantics {
                this.role = Role.Button
                this.contentDescription = contentDescription
            }
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.PowerSettingsNew,
            contentDescription = null,
            tint = tint,
            modifier = androidx.compose.foundation.layout.size(18.dp)
        )
    }
}

/** Toggle butonu (Switch wrapper) */
@Composable
fun AtolyeToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true
) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = if (enabled) onCheckedChange else null,
        modifier = modifier,
        enabled = enabled,
        colors = androidx.compose.material3.SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = accent,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
            disabledCheckedTrackColor = accent.copy(alpha = 0.38f),
            disabledUncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
        )
    )
}