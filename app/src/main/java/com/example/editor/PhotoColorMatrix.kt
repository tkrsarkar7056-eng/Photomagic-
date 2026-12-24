package com.example.editor

import android.graphics.ColorMatrix as AndroidColorMatrix
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix

/**
 * Builds the combined color matrix matching PhotoMagic web's CSS filter pipeline:
 * brightness(b%) contrast(c%) saturate(s%) <quickFilter>
 *
 * Used identically for both GPU-accelerated Compose preview and full-resolution PNG export.
 */
object PhotoColorMatrix {

    fun buildAndroidMatrix(edits: PhotoEditParams): AndroidColorMatrix {
        val result = AndroidColorMatrix()
        applyBrightness(result, edits.brightness / 100f)
        applyContrast(result, edits.contrast / 100f)
        applySaturation(result, edits.saturation / 100f)
        applyQuickFilter(result, edits.filter)
        return result
    }

    fun buildComposeColorFilter(edits: PhotoEditParams): ColorFilter {
        val androidMatrix = buildAndroidMatrix(edits)
        return ColorFilter.colorMatrix(ComposeColorMatrix(androidMatrix.array))
    }

    fun buildFilterOnlyColorFilter(filter: QuickFilter): ColorFilter {
        val matrix = AndroidColorMatrix()
        applyQuickFilter(matrix, filter)
        return ColorFilter.colorMatrix(ComposeColorMatrix(matrix.array))
    }

    private fun applyBrightness(target: AndroidColorMatrix, factor: Float) {
        if (factor == 1f) return
        val m = AndroidColorMatrix(
            floatArrayOf(
                factor, 0f, 0f, 0f, 0f,
                0f, factor, 0f, 0f, 0f,
                0f, 0f, factor, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        target.postConcat(m)
    }

    private fun applyContrast(target: AndroidColorMatrix, factor: Float) {
        if (factor == 1f) return
        val offset = 127.5f * (1f - factor)
        val m = AndroidColorMatrix(
            floatArrayOf(
                factor, 0f, 0f, 0f, offset,
                0f, factor, 0f, 0f, offset,
                0f, 0f, factor, 0f, offset,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        target.postConcat(m)
    }

    private fun applySaturation(target: AndroidColorMatrix, saturation: Float) {
        if (saturation == 1f) return
        val m = AndroidColorMatrix()
        m.setSaturation(saturation)
        target.postConcat(m)
    }

    private fun applyQuickFilter(target: AndroidColorMatrix, filter: QuickFilter) {
        when (filter) {
            QuickFilter.ORIGINAL, QuickFilter.CLEAR -> Unit
            QuickFilter.BW -> {
                val bw = AndroidColorMatrix()
                bw.setSaturation(0f)
                target.postConcat(bw)
            }
            QuickFilter.VINTAGE -> {
                // Matches CSS sepia(80%)
                val a = 0.8f
                val inv = 1f - a
                val sepia = AndroidColorMatrix(
                    floatArrayOf(
                        inv + a * 0.393f, a * 0.769f, a * 0.189f, 0f, 0f,
                        a * 0.349f, inv + a * 0.686f, a * 0.168f, 0f, 0f,
                        a * 0.272f, a * 0.534f, inv + a * 0.131f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f,
                    )
                )
                target.postConcat(sepia)
            }
            QuickFilter.VIVID -> {
                // Matches CSS saturate(160%)
                applySaturation(target, 1.6f)
            }
            QuickFilter.POP -> {
                // Matches CSS contrast(125%)
                applyContrast(target, 1.25f)
            }
        }
    }
}
