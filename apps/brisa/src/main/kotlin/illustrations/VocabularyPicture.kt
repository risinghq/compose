package com.risinghq.brisa.illustrations

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*

// The painted rows in vocabulary_coast.png are unevenly spaced.
private val rowCenters = intArrayOf(178, 486, 783, 1084)

@Composable
internal fun VocabularyPicture(art: ImageBitmap, id: Int, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val center = (2 * (id % 4) + 1) * art.width / 8
        val origin = IntOffset(center - 152, rowCenters[id / 4] - 152)
        // Thin silhouettes need more space to carry the same weight as solid objects.
        val scale = when (id) {
            6, 13 -> 1f // cable, battery
            else -> .90f
        }
        val side = (size.minDimension * scale).toInt()
        drawImage(
            art, origin, IntSize(304, 304),
            IntOffset((size.width.toInt() - side) / 2, (size.height.toInt() - side) / 2),
            IntSize(side, side), filterQuality = FilterQuality.High
        )
    }
}
