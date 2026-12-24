package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.editor.EditorTab
import com.example.editor.LoadedPhoto
import com.example.editor.PhotoColorMatrix
import com.example.editor.PhotoEditParams
import com.example.editor.QuickFilter
import com.example.ui.theme.PhotoMagicThemeTokens

@Composable
fun EditorTabRow(
    activeTab: EditorTab,
    onSelectTab: (EditorTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            EditorTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val icon = when (tab) {
                    EditorTab.ADJUST -> Icons.Outlined.Tune
                    EditorTab.FILTERS -> Icons.Outlined.AutoFixHigh
                    EditorTab.TRANSFORM -> Icons.Outlined.RotateRight
                }
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shadowElevation = if (selected) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("editor_tab_${tab.name.lowercase()}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdjustSlidersPanel(
    edits: PhotoEditParams,
    enabled: Boolean,
    onBrightnessChange: (Int) -> Unit,
    onContrastChange: (Int) -> Unit,
    onSaturationChange: (Int) -> Unit,
    onChangeFinished: () -> Unit,
    onResetSingle: (brightness: Boolean, contrast: Boolean, saturation: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AdjustmentSliderRow(
            label = stringResource(R.string.label_brightness),
            icon = Icons.Outlined.Brightness6,
            value = edits.brightness,
            enabled = enabled,
            sliderTag = "slider_brightness",
            onValueChange = onBrightnessChange,
            onValueChangeFinished = onChangeFinished,
            onResetClick = { onResetSingle(true, false, false) },
        )
        AdjustmentSliderRow(
            label = stringResource(R.string.label_contrast),
            icon = Icons.Outlined.Contrast,
            value = edits.contrast,
            enabled = enabled,
            sliderTag = "slider_contrast",
            onValueChange = onContrastChange,
            onValueChangeFinished = onChangeFinished,
            onResetClick = { onResetSingle(false, true, false) },
        )
        AdjustmentSliderRow(
            label = stringResource(R.string.label_saturation),
            icon = Icons.Outlined.Palette,
            value = edits.saturation,
            enabled = enabled,
            sliderTag = "slider_saturation",
            onValueChange = onSaturationChange,
            onValueChangeFinished = onChangeFinished,
            onResetClick = { onResetSingle(false, false, true) },
        )
    }
}

@Composable
private fun AdjustmentSliderRow(
    label: String,
    icon: ImageVector,
    value: Int,
    enabled: Boolean,
    sliderTag: String,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: () -> Unit,
    onResetClick: () -> Unit,
) {
    val isModified = value != 100
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isModified && enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.45f),
                )
            }

            Surface(
                onClick = onResetClick,
                enabled = enabled && isModified,
                shape = RoundedCornerShape(999.dp),
                color = if (isModified && enabled) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    Color.Transparent
                },
                contentColor = if (isModified && enabled) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.45f)
                },
                modifier = Modifier.testTag("${sliderTag}_value"),
            ) {
                Text(
                    text = "$value%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isModified) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..200f,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .testTag(sliderTag),
        )
    }
}

@Composable
fun QuickFiltersStrip(
    photo: LoadedPhoto?,
    activeFilter: QuickFilter,
    enabled: Boolean,
    onSelectFilter: (QuickFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbBitmap = remember(photo?.filterThumbnail) { photo?.filterThumbnail?.asImageBitmap() }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
    ) {
        items(QuickFilter.entries, key = { it.name }) { filter ->
            val isSelected = !filter.isClearAction && filter == activeFilter
            FilterPreviewTile(
                filter = filter,
                thumbnail = thumbBitmap,
                selected = isSelected,
                enabled = enabled,
                onClick = { onSelectFilter(filter) },
            )
        }
    }
}

@Composable
fun QuickFiltersGrid(
    photo: LoadedPhoto?,
    activeFilter: QuickFilter,
    enabled: Boolean,
    onSelectFilter: (QuickFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember { QuickFilter.entries.chunked(2) }
    val thumbBitmap = remember(photo?.filterThumbnail) { photo?.filterThumbnail?.asImageBitmap() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { filter ->
                    val isSelected = !filter.isClearAction && filter == activeFilter
                    FilterPreviewChip(
                        filter = filter,
                        thumbnail = thumbBitmap,
                        selected = isSelected,
                        enabled = enabled,
                        onClick = { onSelectFilter(filter) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPreviewTile(
    filter: QuickFilter,
    thumbnail: androidx.compose.ui.graphics.ImageBitmap?,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colorFilter = remember(filter) {
        if (filter == QuickFilter.ORIGINAL || filter == QuickFilter.CLEAR) {
            null
        } else {
            PhotoColorMatrix.buildFilterOnlyColorFilter(filter)
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("filter_tile_${filter.name.lowercase()}"),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = if (selected) 2.5.dp else 1.dp,
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                },
            ),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (filter.isClearAction) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                            alpha = if (enabled) 1f else 0.4f
                        ),
                        modifier = Modifier.size(26.dp),
                    )
                } else if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail,
                        contentDescription = stringResource(filter.labelRes),
                        colorFilter = colorFilter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }

                if (selected) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(18.dp),
                    ) {
                        FilterActiveCheck()
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = stringResource(filter.labelRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FilterPreviewChip(
    filter: QuickFilter,
    thumbnail: androidx.compose.ui.graphics.ImageBitmap?,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorFilter = remember(filter) {
        if (filter == QuickFilter.ORIGINAL || filter == QuickFilter.CLEAR) {
            null
        } else {
            PhotoColorMatrix.buildFilterOnlyColorFilter(filter)
        }
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("filter_chip_${filter.name.lowercase()}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
            if (!filter.isClearAction && thumbnail != null) {
                Image(
                    bitmap = thumbnail,
                    contentDescription = null,
                    colorFilter = colorFilter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp)),
                )
                Spacer(Modifier.width(7.dp))
            } else if (filter.isClearAction) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = stringResource(filter.labelRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TransformPanel(
    edits: PhotoEditParams,
    enabled: Boolean,
    onRotate: () -> Unit,
    onFlip: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = PhotoMagicThemeTokens.extras
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TransformActionTile(
            label = stringResource(R.string.action_rotate),
            badge = "${edits.rotationDegrees}°",
            icon = Icons.Outlined.RotateRight,
            highlighted = edits.rotationDegrees != 0,
            enabled = enabled,
            tag = "transform_rotate_button",
            onClick = onRotate,
            modifier = Modifier.weight(1f),
        )
        TransformActionTile(
            label = stringResource(R.string.action_flip),
            badge = stringResource(
                if (edits.isFlippedHorizontal) R.string.transform_state_mirrored else R.string.transform_state_normal
            ),
            icon = Icons.Outlined.Flip,
            highlighted = edits.isFlippedHorizontal,
            enabled = enabled,
            tag = "transform_flip_button",
            onClick = onFlip,
            modifier = Modifier.weight(1f),
        )
        TransformActionTile(
            label = stringResource(R.string.action_reset),
            badge = if (edits.hasEdits) "Edited" else "Clean",
            icon = Icons.Outlined.Refresh,
            highlighted = false,
            enabled = enabled && edits.hasEdits,
            containerColorOverride = extras.plainButtonContainer,
            contentColorOverride = extras.plainButtonContent,
            tag = "transform_reset_button",
            onClick = onReset,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TransformActionTile(
    label: String,
    badge: String,
    icon: ImageVector,
    highlighted: Boolean,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColorOverride: Color? = null,
    contentColorOverride: Color? = null,
) {
    val bg = when {
        highlighted -> MaterialTheme.colorScheme.primaryContainer
        containerColorOverride != null -> containerColorOverride
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when {
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        contentColorOverride != null -> contentColorOverride
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = bg.copy(alpha = if (enabled) 1f else 0.45f),
        contentColor = fg.copy(alpha = if (enabled) 1f else 0.45f),
        border = if (highlighted && enabled) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        },
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag(tag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.45f),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PrimarySaveButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.action_export_png),
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("save_png_button"),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
