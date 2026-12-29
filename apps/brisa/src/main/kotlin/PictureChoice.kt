package com.risinghq.brisa

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.*

@Composable
fun PictureChoice(
    art: ImageBitmap,
    id: Int,
    size: Dp,
    selected: Boolean,
    checked: Boolean,
    correct: Boolean,
    modifier: Modifier,
    choose: () -> Unit
) {
    val accent = when {
        checked && correct -> Color(0xff00835b)
        checked && selected -> Color(0xffc34420)
        selected -> teal
        else -> lineColor
    }
    val highlighted = selected || (checked && correct)
    val shape = RoundedCornerShape(18.dp)
    val lift = if (selected) 0.dp else 3.dp

    Box(modifier.background(accent, shape).clip(shape)
        .selectable(selected, enabled = !checked, role = Role.RadioButton, onClick = choose)) {
        Column(
            Modifier.fillMaxWidth().padding(top = 3.dp - lift, bottom = lift)
                .background(Color.White, shape)
                .background(accent.copy(alpha = if (highlighted) .10f else 0f), shape)
                .border(2.dp, accent, shape).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VocabularyPicture(art, id, size)
            Text(vocabulary[id].english, style = brisaType.labelLarge,
                color = if (highlighted) accent else ink)
        }
    }
}

// The painted rows in vocabulary_coast.png are unevenly spaced.
private val rowCenters = intArrayOf(178, 486, 783, 1084)

@Composable
private fun VocabularyPicture(art: ImageBitmap, id: Int, size: Dp) {
    Canvas(Modifier.size(size)) {
        val center = (2 * (id % 4) + 1) * art.width / 8
        val origin = IntOffset(center - 152, rowCenters[id / 4] - 152)
        val side = (this.size.minDimension * .82f).toInt()
        drawImage(
            art, origin, IntSize(304, 304),
            IntOffset((this.size.width.toInt() - side) / 2, (this.size.height.toInt() - side) / 2),
            IntSize(side, side), filterQuality = FilterQuality.High
        )
    }
}
