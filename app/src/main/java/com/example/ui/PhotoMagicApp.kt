package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.editor.EditorTab
import com.example.editor.PhotoEditorUiState
import com.example.editor.PhotoEditorViewModel
import com.example.ui.components.AdjustSlidersPanel
import com.example.ui.components.EditorTabRow
import com.example.ui.components.GuideAndShareSheet
import com.example.ui.components.PhotoMagicTopBar
import com.example.ui.components.PhotoStageCanvas
import com.example.ui.components.PrimarySaveButton
import com.example.ui.components.QuickFiltersGrid
import com.example.ui.components.QuickFiltersStrip
import com.example.ui.components.TransformPanel
import com.example.ui.theme.PhotoMagicThemeTokens

@Composable
fun PhotoMagicApp(
    viewModel: PhotoEditorViewModel,
    effectiveDarkTheme: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val webUrl = stringResource(R.string.photomagic_web_url)
    val copiedMessage = stringResource(R.string.status_link_copied)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.loadPhotoFromUri(uri)
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png"),
    ) { destUri: Uri? ->
        if (destUri != null) {
            val stream = context.contentResolver.openOutputStream(destUri)
            if (stream != null) {
                viewModel.saveToDocumentStream(stream)
            } else {
                viewModel.showMessage(context.getString(R.string.status_save_failed), isError = true)
            }
        }
    }

    val onPickPhoto = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val onSavePng = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            viewModel.saveToGallery()
        } else {
            createDocumentLauncher.launch("photomagic-edited-${System.currentTimeMillis()}.png")
        }
    }

    val onShareEditedPhoto = {
        viewModel.prepareShareEditedPhoto { shareUri ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.action_share_photo)))
        }
    }

    val onShareWebLink = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, webUrl)
        }
        context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_app_title)))
    }

    val onCopyWebLink = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("PhotoMagic", webUrl))
        viewModel.showMessage(copiedMessage, isError = false)
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = msg,
            duration = SnackbarDuration.Short,
        )
        viewModel.consumeStatusMessage()
    }

    if (state.showGuideSheet) {
        BackHandler { viewModel.setGuideSheetVisible(false) }
        GuideAndShareSheet(
            onDismiss = { viewModel.setGuideSheetVisible(false) },
            onShareWebLink = onShareWebLink,
            onCopyWebLink = onCopyWebLink,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PhotoMagicTopBar(
                hasPhoto = state.photo != null,
                isDarkTheme = effectiveDarkTheme,
                onChoosePhoto = onPickPhoto,
                onToggleTheme = { viewModel.toggleTheme(effectiveDarkTheme) },
                onOpenGuide = { viewModel.setGuideSheetVisible(true) },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (state.statusIsError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        PhotoMagicThemeTokens.extras.headerContainer
                    },
                    contentColor = if (state.statusIsError) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        PhotoMagicThemeTokens.extras.headerContent
                    },
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                ExpandedEditorLayout(
                    state = state,
                    viewModel = viewModel,
                    onPickPhoto = onPickPhoto,
                    onSavePng = onSavePng,
                    onShareEditedPhoto = onShareEditedPhoto,
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    CompactEditorLayout(
                        state = state,
                        viewModel = viewModel,
                        onPickPhoto = onPickPhoto,
                        onSavePng = onSavePng,
                        onShareEditedPhoto = onShareEditedPhoto,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactEditorLayout(
    state: PhotoEditorUiState,
    viewModel: PhotoEditorViewModel,
    onPickPhoto: () -> Unit,
    onSavePng: () -> Unit,
    onShareEditedPhoto: () -> Unit,
) {
    val hasPhoto = state.photo != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .navigationBarsPadding(),
    ) {
        // Spacious photo stage taking available vertical area
        PhotoStageCanvas(
            photo = state.photo,
            edits = state.edits,
            isComparingOriginal = state.isComparingOriginal,
            isLoading = state.isLoading,
            isSaving = state.isSaving,
            onChoosePhoto = onPickPhoto,
            onTrySample = viewModel::loadSamplePhoto,
            onToggleCompare = viewModel::toggleCompareOriginal,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )

        if (hasPhoto) {
            // Subtle history + reset toolbar strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = state.canUndo,
                        modifier = Modifier.testTag("undo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = stringResource(R.string.cd_undo),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = viewModel::redo,
                        enabled = state.canRedo,
                        modifier = Modifier.testTag("redo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = stringResource(R.string.cd_redo),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Surface(
                    onClick = viewModel::resetAllEdits,
                    enabled = state.edits.hasEdits,
                    shape = RoundedCornerShape(999.dp),
                    color = if (state.edits.hasEdits) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (state.edits.hasEdits) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quick_reset_chip"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.action_reset),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Docked studio editing sheet
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    EditorTabRow(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 152.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = state.activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "editor_tab_content",
                        ) { tab ->
                            when (tab) {
                                EditorTab.ADJUST -> AdjustSlidersPanel(
                                    edits = state.edits,
                                    enabled = true,
                                    onBrightnessChange = { viewModel.onSliderValueChange(brightness = it) },
                                    onContrastChange = { viewModel.onSliderValueChange(contrast = it) },
                                    onSaturationChange = { viewModel.onSliderValueChange(saturation = it) },
                                    onChangeFinished = viewModel::onSliderChangeFinished,
                                    onResetSingle = { b, c, s ->
                                        viewModel.resetSingleAdjustment(b, c, s)
                                    },
                                )

                                EditorTab.FILTERS -> QuickFiltersStrip(
                                    photo = state.photo,
                                    activeFilter = state.edits.filter,
                                    enabled = true,
                                    onSelectFilter = viewModel::selectFilter,
                                )

                                EditorTab.TRANSFORM -> TransformPanel(
                                    edits = state.edits,
                                    enabled = true,
                                    onRotate = viewModel::rotateClockwise,
                                    onFlip = viewModel::toggleFlipHorizontal,
                                    onReset = viewModel::resetAllEdits,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = onShareEditedPhoto,
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_edited_photo_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = stringResource(R.string.action_share_photo),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }

                        PrimarySaveButton(
                            enabled = !state.isSaving,
                            onClick = onSavePng,
                            modifier = Modifier.weight(1.15f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedEditorLayout(
    state: PhotoEditorUiState,
    viewModel: PhotoEditorViewModel,
    onPickPhoto: () -> Unit,
    onSavePng: () -> Unit,
    onShareEditedPhoto: () -> Unit,
) {
    val hasPhoto = state.photo != null
    val extras = PhotoMagicThemeTokens.extras

    Row(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Left Stage Column (mirrors PhotoMagic web app's two-column layout)
        Column(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PhotoStageCanvas(
                photo = state.photo,
                edits = state.edits,
                isComparingOriginal = state.isComparingOriginal,
                isLoading = state.isLoading,
                isSaving = state.isSaving,
                onChoosePhoto = onPickPhoto,
                onTrySample = viewModel::loadSamplePhoto,
                onToggleCompare = viewModel::toggleCompareOriginal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = onPickPhoto,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("expanded_upload_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_choose_photo),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Surface(
                        onClick = viewModel::rotateClockwise,
                        enabled = hasPhoto,
                        shape = RoundedCornerShape(10.dp),
                        color = extras.plainButtonContainer.copy(alpha = if (hasPhoto) 1f else 0.45f),
                        contentColor = extras.plainButtonContent,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Icon(Icons.Outlined.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.action_rotate), style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Surface(
                        onClick = viewModel::toggleFlipHorizontal,
                        enabled = hasPhoto,
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.edits.isFlippedHorizontal) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            extras.plainButtonContainer.copy(alpha = if (hasPhoto) 1f else 0.45f)
                        },
                        contentColor = if (state.edits.isFlippedHorizontal) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            extras.plainButtonContent
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Icon(Icons.Outlined.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(stringResource(R.string.action_flip), style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    IconButton(
                        onClick = viewModel::undo,
                        enabled = state.canUndo,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = stringResource(R.string.cd_undo),
                        )
                    }
                    IconButton(
                        onClick = viewModel::redo,
                        enabled = state.canRedo,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = stringResource(R.string.cd_redo),
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    FilledTonalButton(
                        onClick = onShareEditedPhoto,
                        enabled = hasPhoto && !state.isSaving,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_share_photo), style = MaterialTheme.typography.labelLarge)
                    }

                    PrimarySaveButton(
                        enabled = hasPhoto && !state.isSaving,
                        onClick = onSavePng,
                    )
                }
            }
        }

        // Right Studio Inspector Panel
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 1.dp,
            modifier = Modifier
                .width(304.dp)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.tab_adjust),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (state.edits.hasEdits) {
                        Surface(
                            onClick = viewModel::resetAllEdits,
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.action_reset),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                AdjustSlidersPanel(
                    edits = state.edits,
                    enabled = hasPhoto,
                    onBrightnessChange = { viewModel.onSliderValueChange(brightness = it) },
                    onContrastChange = { viewModel.onSliderValueChange(contrast = it) },
                    onSaturationChange = { viewModel.onSliderValueChange(saturation = it) },
                    onChangeFinished = viewModel::onSliderChangeFinished,
                    onResetSingle = { b, c, s -> viewModel.resetSingleAdjustment(b, c, s) },
                )

                Spacer(Modifier.height(22.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.label_quick_filters),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))

                QuickFiltersGrid(
                    photo = state.photo,
                    activeFilter = state.edits.filter,
                    enabled = hasPhoto,
                    onSelectFilter = viewModel::selectFilter,
                )
            }
        }
    }
}
