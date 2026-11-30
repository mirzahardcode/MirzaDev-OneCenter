package com.mirzadev.onecenter.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mirzadev.onecenter.ui.design.GlassMode
import com.mirzadev.onecenter.ui.design.GlassTokens
import com.mirzadev.onecenter.ui.design.LocalGlassMode
import com.mirzadev.onecenter.ui.design.glassBorderColor
import com.mirzadev.onecenter.ui.design.glassSurfaceColor
import com.mirzadev.onecenter.ui.design.isGlassActive
import com.mirzadev.onecenter.ui.theme.AppSpacing
import com.mirzadev.onecenter.ui.theme.MirzaDevCenterTheme

enum class AppCardVariant {
    Filled,
    Outlined
}

/**
 * Mode-aware card. Glass modes retain the existing translucent card; OFF uses
 * a Material 3 surface with a filled or outlined treatment.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(AppSpacing.l),
    variant: AppCardVariant = AppCardVariant.Filled,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isGlassActive()) {
        val shape = RoundedCornerShape(GlassTokens.RadiusCard)
        val surface = glassSurfaceColor()
        val border = BorderStroke(1.dp, glassBorderColor())

        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                color = surface,
                border = border,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        } else {
            Surface(
                modifier = modifier,
                shape = shape,
                color = surface,
                border = border,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }
    } else {
        val colorScheme = MaterialTheme.colorScheme
        val shape = MaterialTheme.shapes.large
        val border = if (variant == AppCardVariant.Outlined) {
            BorderStroke(1.dp, colorScheme.outlineVariant)
        } else {
            null
        }

        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = modifier,
                shape = shape,
                color = colorScheme.surfaceContainerHigh,
                border = border,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        } else {
            Surface(
                modifier = modifier,
                shape = shape,
                color = colorScheme.surfaceContainerHigh,
                border = border,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }
    }
}

/**
 * Compatibility wrapper for existing callers. Prefer [AppCard] for new code.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(GlassTokens.SpaceL),
    content: @Composable ColumnScope.() -> Unit
) {
    AppCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Section header with an optional trailing action.
 *
 * The minimum height is deliberate: headers keep the same height with or
 * without an action, so section titles across screens share a baseline.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        action?.invoke()
    }
}

/**
 * Refresh control with a fixed 40dp footprint.
 *
 * The old button swapped its label between "Refresh" and "Refreshing...",
 * which changed its width mid-request and shoved the section title sideways.
 * Same box, different glyph — nothing moves.
 */
@Composable
fun RefreshAction(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier.size(40.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Muat Ulang",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Inline status line. Animated in and out so appearing text eases the content
 * down rather than snapping it.
 */
@Composable
fun InlineMessage(
    message: String?,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Text(
            text = message.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Dot + label, used for status lines ("System online", "Authorized"). */
@Composable
fun StatusDot(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color = dotColor, shape = CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            maxLines = 1
        )
    }
}

/**
 * Icon in a soft tinted container.
 *
 * Replaces the bare 28–40dp icons that were floating in cards. The container
 * gives the icon a defined footprint, which keeps card rows aligned.
 */
@Composable
fun IconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tint: Color? = null,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val glassActive = isGlassActive()
    val colorScheme = MaterialTheme.colorScheme
    val iconTint = if (glassActive) {
        tint ?: colorScheme.primary
    } else {
        contentColor ?: tint ?: colorScheme.onPrimaryContainer
    }
    val badgeColor = if (glassActive) {
        iconTint.copy(alpha = 0.12f)
    } else {
        containerColor ?: colorScheme.primaryContainer
    }
    val shape = if (glassActive) {
        RoundedCornerShape(GlassTokens.RadiusSmall)
    } else {
        MaterialTheme.shapes.small
    }

    Box(
        modifier = modifier
            .size(size)
            .background(
                color = badgeColor,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Shared empty state so APKs and Private read as the same app. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val glassActive = isGlassActive()
    val colorScheme = MaterialTheme.colorScheme

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(GlassTokens.SpaceXl)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconBadge(
                icon = icon,
                tint = colorScheme.onSurfaceVariant,
                containerColor = if (glassActive) {
                    null
                } else {
                    colorScheme.surfaceContainerHighest
                },
                contentColor = if (glassActive) {
                    null
                } else {
                    colorScheme.onSurfaceVariant
                }
            )
            Spacer(Modifier.height(GlassTokens.SpaceM))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(GlassTokens.SpaceXs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Centred progress block used while a list is empty and loading. */
@Composable
fun LoadingBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(name = "Light - M3", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun SharedComponentsLightM3Preview() {
    SharedComponentsPreview(darkTheme = false, glassMode = GlassMode.OFF)
}

@Preview(name = "Dark - M3", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SharedComponentsDarkM3Preview() {
    SharedComponentsPreview(darkTheme = true, glassMode = GlassMode.OFF)
}

@Preview(name = "Light - Glass", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun SharedComponentsLightGlassPreview() {
    SharedComponentsPreview(darkTheme = false, glassMode = GlassMode.FROSTED)
}

@Preview(name = "Dark - Glass", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SharedComponentsDarkGlassPreview() {
    SharedComponentsPreview(darkTheme = true, glassMode = GlassMode.FROSTED)
}

@Composable
private fun SharedComponentsPreview(darkTheme: Boolean, glassMode: GlassMode) {
    MirzaDevCenterTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalGlassMode provides glassMode) {
            Column(
                modifier = Modifier.padding(AppSpacing.l),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                AppCard(onClick = {}) {
                    Text("Filled card")
                }
                AppCard(variant = AppCardVariant.Outlined) {
                    Text("Outlined card")
                }
                IconBadge(icon = Icons.Default.Refresh)
                EmptyState(
                    icon = Icons.Default.Refresh,
                    title = "Belum ada data",
                    subtitle = "Data akan muncul di sini."
                )
            }
        }
    }
}
