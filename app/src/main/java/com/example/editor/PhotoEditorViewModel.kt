package com.example.editor

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.OutputStream

class PhotoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PhotoEditorUiState())
    val uiState: StateFlow<PhotoEditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<PhotoEditParams>()
    private val redoStack = ArrayDeque<PhotoEditParams>()
    private var pendingSliderSnapshot: PhotoEditParams? = null
    private val maxHistory = 30

    private fun appContext() = getApplication<Application>()

    fun loadPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, statusIsError = false) }
            try {
                val loaded = PhotoBitmapEngine.loadFromUri(appContext(), uri)
                clearHistory()
                _uiState.update {
                    it.copy(
                        photo = loaded,
                        edits = PhotoEditParams(),
                        isComparingOriginal = false,
                        isLoading = false,
                        canUndo = false,
                        canRedo = false,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = appContext().getString(R.string.status_load_failed),
                        statusIsError = true,
                    )
                }
            }
        }
    }

    fun loadSamplePhoto() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null, statusIsError = false) }
            try {
                val loaded = PhotoBitmapEngine.loadSamplePhoto(appContext())
                clearHistory()
                _uiState.update {
                    it.copy(
                        photo = loaded,
                        edits = PhotoEditParams(),
                        isComparingOriginal = false,
                        isLoading = false,
                        canUndo = false,
                        canRedo = false,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statusMessage = appContext().getString(R.string.status_load_failed),
                        statusIsError = true,
                    )
                }
            }
        }
    }

    fun selectTab(tab: EditorTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onSliderValueChange(
        brightness: Int? = null,
        contrast: Int? = null,
        saturation: Int? = null,
    ) {
        val current = _uiState.value.edits
        if (pendingSliderSnapshot == null) {
            pendingSliderSnapshot = current
        }
        val next = current.copy(
            brightness = (brightness ?: current.brightness).coerceIn(0, 200),
            contrast = (contrast ?: current.contrast).coerceIn(0, 200),
            saturation = (saturation ?: current.saturation).coerceIn(0, 200),
        )
        _uiState.update { it.copy(edits = next, isComparingOriginal = false) }
    }

    fun onSliderChangeFinished() {
        val snapshot = pendingSliderSnapshot ?: return
        pendingSliderSnapshot = null
        if (snapshot != _uiState.value.edits) {
            pushUndo(snapshot)
            updateHistoryFlags()
        }
    }

    fun resetSingleAdjustment(
        resetBrightness: Boolean = false,
        resetContrast: Boolean = false,
        resetSaturation: Boolean = false,
    ) {
        applyEdit { current ->
            current.copy(
                brightness = if (resetBrightness) 100 else current.brightness,
                contrast = if (resetContrast) 100 else current.contrast,
                saturation = if (resetSaturation) 100 else current.saturation,
            )
        }
    }

    fun selectFilter(filter: QuickFilter) {
        val targetFilter = if (filter.isClearAction) QuickFilter.ORIGINAL else filter
        applyEdit { current ->
            current.copy(filter = targetFilter)
        }
    }

    fun rotateClockwise() {
        applyEdit { current ->
            current.copy(rotationDegrees = (current.rotationDegrees + 90) % 360)
        }
    }

    fun toggleFlipHorizontal() {
        applyEdit { current ->
            current.copy(isFlippedHorizontal = !current.isFlippedHorizontal)
        }
    }

    fun resetAllEdits() {
        val current = _uiState.value.edits
        if (!current.hasEdits) return
        pushUndo(current)
        _uiState.update {
            it.copy(
                edits = PhotoEditParams(),
                isComparingOriginal = false,
                statusMessage = appContext().getString(R.string.status_edits_reset),
                statusIsError = false,
            )
        }
        updateHistoryFlags()
    }

    fun setComparingOriginal(comparing: Boolean) {
        _uiState.update { it.copy(isComparingOriginal = comparing) }
    }

    fun toggleCompareOriginal() {
        _uiState.update { it.copy(isComparingOriginal = !it.isComparingOriginal) }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _uiState.value.edits
        val previous = undoStack.removeLast()
        redoStack.addLast(current)
        _uiState.update {
            it.copy(
                edits = previous,
                isComparingOriginal = false,
            )
        }
        updateHistoryFlags()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _uiState.value.edits
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        _uiState.update {
            it.copy(
                edits = next,
                isComparingOriginal = false,
            )
        }
        updateHistoryFlags()
    }

    fun toggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = !currentlyDark) }
    }

    fun setGuideSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showGuideSheet = visible) }
    }

    fun saveToGallery() {
        val photo = _uiState.value.photo ?: return
        val edits = _uiState.value.edits
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusMessage = null, statusIsError = false) }
            try {
                val uri = PhotoBitmapEngine.saveEditedToGallery(appContext(), photo, edits)
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        lastSavedUri = uri,
                        statusMessage = appContext().getString(R.string.status_saved_gallery),
                        statusIsError = false,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = appContext().getString(R.string.status_save_failed),
                        statusIsError = true,
                    )
                }
            }
        }
    }

    fun saveToDocumentStream(outputStream: OutputStream) {
        val photo = _uiState.value.photo ?: return
        val edits = _uiState.value.edits
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusMessage = null, statusIsError = false) }
            try {
                outputStream.use { stream ->
                    PhotoBitmapEngine.saveEditedToStream(appContext(), photo, edits, stream)
                }
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = appContext().getString(R.string.status_saved_file),
                        statusIsError = false,
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = appContext().getString(R.string.status_save_failed),
                        statusIsError = true,
                    )
                }
            }
        }
    }

    fun prepareShareEditedPhoto(onReady: (Uri) -> Unit) {
        val photo = _uiState.value.photo ?: return
        val edits = _uiState.value.edits
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, statusMessage = null, statusIsError = false) }
            try {
                val shareUri = PhotoBitmapEngine.createShareUri(appContext(), photo, edits)
                _uiState.update { it.copy(isSaving = false) }
                onReady(shareUri)
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = appContext().getString(R.string.status_share_failed),
                        statusIsError = true,
                    )
                }
            }
        }
    }

    fun showMessage(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(statusMessage = message, statusIsError = isError) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, statusIsError = false) }
    }

    private fun applyEdit(transform: (PhotoEditParams) -> PhotoEditParams) {
        val current = _uiState.value.edits
        val next = transform(current)
        if (next == current) return
        pushUndo(current)
        _uiState.update {
            it.copy(
                edits = next,
                isComparingOriginal = false,
            )
        }
        updateHistoryFlags()
    }

    private fun pushUndo(snapshot: PhotoEditParams) {
        if (undoStack.size >= maxHistory) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
        redoStack.clear()
    }

    private fun clearHistory() {
        undoStack.clear()
        redoStack.clear()
        pendingSliderSnapshot = null
    }

    private fun updateHistoryFlags() {
        _uiState.update {
            it.copy(
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
            )
        }
    }
}
