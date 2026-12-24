package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.editor.LoadedPhoto
import com.example.editor.PhotoColorMatrix
import com.example.editor.PhotoEditParams
import com.example.ui.theme.PhotoMagicThemeTokens
import kotlin.math.ceil

@Composable
fun PhotoMagicTopBar(
    hasPhoto: Boolean,
    isDarkTheme: Boolean,
    onChoosePhoto: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = PhotoMagicThemeTokens.extras
    Surface(
        color = extras.headerContainer,
        contentColor = extras.headerContent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_brand_logo),
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = extras.headerContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasPhoto) {
                    Surface(
                        onClick = onChoosePhoto,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        contentColor = extras.headerContent,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .testTag("topbar_open_photo_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_new_photo),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button"),
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = extras.headerMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }

                IconButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.testTag("help_guide_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HelpOutline,
                        contentDescription = stringResource(R.string.cd_help_guide),
                        tint = extras.headerMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun PhotoStageCanvas(
    photo: LoadedPhoto?,
    edits: PhotoEditParams,
    isComparingOriginal: Boolean,
    isLoading: Boolean,
    isSaving: Boolean,
    onChoosePhoto: () -> Unit,
    onTrySample: () -> Unit,
    onToggleCompare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = PhotoMagicThemeTokens.extras
    val checkerA = extras.stageCheckerA
    val checkerB = extras.stageCheckerB
    val dashedColor = extras.stageDashedBorder

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(14.dp)),
        ) {
            // Subtle checkerboard backdrop matching PhotoMagic's web canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = 14.dp.toPx()
                val cols = ceil(size.width / cell).toInt()
                val rows = ceil(size.height / cell).toInt()
                drawRect(color = checkerB)
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if ((r + c) % 2 == 0) {
                            drawRect(
                                color = checkerA,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell, cell),
                            )
                        }
                    }
                }
                if (photo == null) {
                    val strokeWidth = 2.dp.toPx()
                    val dash = 8.dp.toPx()
                    drawRoundRect(
                        color = dashedColor,
                        topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                        ),
                    )
                }
            }

            if (photo == null) {
                EmptyPhotoStage(
                    onChoosePhoto = onChoosePhoto,
                    onTrySample = onTrySample,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val imageBitmap = remember(photo.previewBitmap) { photo.previewBitmap.asImageBitmap() }
                val activeColorFilter = remember(edits, isComparingOriginal) {
                    if (isComparingOriginal) null else PhotoColorMatrix.buildComposeColorFilter(edits)
                }
                val animatedRotation by animateFloatAsState(
                    targetValue = if (isComparingOriginal) 0f else edits.rotationDegrees.toFloat(),
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "photo_rotation",
                )
                val animatedFlipX by animateFloatAsState(
                    targetValue = if (!isComparingOriginal && edits.isFlippedHorizontal) -1f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "photo_flip",
                )

                val naturalAspect = remember(photo.previewBitmap) {
                    photo.previewBitmap.width.toFloat() / photo.previewBitmap.height.coerceAtLeast(1).toFloat()
                }
                val effectiveAspect = if (!isComparingOriginal && edits.displayWidthHeightSwapped) {
                    1f / naturalAspect
                } else {
                    naturalAspect
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = stringResource(R.string.cd_edited_preview),
                        colorFilter = activeColorFilter,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .aspectRatio(effectiveAspect.coerceIn(0.4f, 2.5f), matchHeightConstraintsFirst = false)
                            .graphicsLayer {
                                rotationZ = animatedRotation
                                scaleX = animatedFlipX
                            }
                            .clip(RoundedCornerShape(8.dp)),
                    )
                }

                // Top-left dimensions + state pill
                val displayW = if (edits.displayWidthHeightSwapped) photo.originalHeight else photo.originalWidth
                val displayH = if (edits.displayWidthHeightSwapped) photo.originalWidth else photo.originalHeight
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = extras.headerContainer.copy(alpha = 0.78f),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        if (photo.isSample) {
                            Text(
                                text = stringResource(R.string.action_sample_badge) + " • ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD0C6FF),
                            )
                        }
                        Text(
                            text = "${displayW}×${displayH}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }

                // Top-right compare toggle pill when edits exist
                AnimatedVisibility(
                    visible = edits.hasEdits,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    Surface(
                        onClick = onToggleCompare,
                        shape = RoundedCornerShape(999.dp),
                        color = if (isComparingOriginal) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            extras.headerContainer.copy(alpha = 0.78f)
                        },
                        contentColor = Color.White,
                        modifier = Modifier
                            .testTag("compare_overlay_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = if (isComparingOriginal) Icons.Rounded.Compare else Icons.Outlined.Compare,
                                contentDescription = stringResource(R.string.cd_compare_original),
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(
                                    if (isComparingOriginal) R.string.action_original_badge else R.string.action_edited_badge
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Loading / Exporting overlay
            if (isLoading || isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(
                                    if (isSaving) R.string.dialog_saving else R.string.dialog_loading
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPhotoStage(
    onChoosePhoto: () -> Unit,
    onTrySample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sample_mountain_1798124025699)
    } else {
        null
    }

    Column(
        modifier = modifier.padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Branded visual card previewing the sample alpine mountain photo
        Box(
            modifier = Modifier
                .width(176.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onTrySample)
                .testTag("empty_sample_preview_card"),
        ) {
            AsyncImage(
                model = R.drawable.img_sample_mountain_1798124025699,
                contentDescription = stringResource(R.string.cd_sample_thumbnail),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle bottom gradient scrim + sparkle badge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.52f)),
                            startY = 90f,
                        )
                    ),
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = stringResource(R.string.action_sample_badge),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = onChoosePhoto,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("empty_choose_photo_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_choose_photo),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }

            FilledTonalButton(
                onClick = onTrySample,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("empty_try_sample_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_try_sample),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun FilterActiveCheck(
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = modifier.size(18.dp),
    )
}
