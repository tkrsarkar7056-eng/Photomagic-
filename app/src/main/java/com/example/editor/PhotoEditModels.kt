package com.example.editor

import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.StringRes
import com.example.R

enum class QuickFilter(
    @param:StringRes val labelRes: Int,
    val isClearAction: Boolean = false,
) {
    ORIGINAL(R.string.filter_original),
    BW(R.string.filter_bw),
    VINTAGE(R.string.filter_vintage),
    VIVID(R.string.filter_vivid),
    POP(R.string.filter_pop),
    CLEAR(R.string.filter_clear, isClearAction = true),
}

enum class EditorTab(@param:StringRes val labelRes: Int) {
    ADJUST(R.string.tab_adjust),
    FILTERS(R.string.tab_filters),
    TRANSFORM(R.string.tab_transform),
}

data class PhotoEditParams(
    val brightness: Int = 100, // 0..200%
    val contrast: Int = 100,   // 0..200%
    val saturation: Int = 100, // 0..200%
    val filter: QuickFilter = QuickFilter.ORIGINAL,
    val rotationDegrees: Int = 0, // 0, 90, 180, 270
    val isFlippedHorizontal: Boolean = false,
) {
    val hasEdits: Boolean
        get() = brightness != 100 ||
            contrast != 100 ||
            saturation != 100 ||
            filter != QuickFilter.ORIGINAL ||
            rotationDegrees % 360 != 0 ||
            isFlippedHorizontal

    val displayWidthHeightSwapped: Boolean
        get() = kotlin.math.abs(rotationDegrees) % 180 == 90
}

data class LoadedPhoto(
    val previewBitmap: Bitmap,
    val filterThumbnail: Bitmap,
    val sourceUri: Uri?,
    val isSample: Boolean,
    val originalWidth: Int,
    val originalHeight: Int,
    val displayName: String,
)

data class PhotoEditorUiState(
    val photo: LoadedPhoto? = null,
    val edits: PhotoEditParams = PhotoEditParams(),
    val activeTab: EditorTab = EditorTab.ADJUST,
    val isComparingOriginal: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDarkTheme: Boolean? = null, // null = follow system
    val showGuideSheet: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val statusMessage: String? = null,
    val statusIsError: Boolean = false,
    val lastSavedUri: Uri? = null,
)
