package com.risinghq.brisa

import com.risinghq.brisa.illustrations.VocabularyPicture
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*

@Composable
fun PictureChoice(
    art: ImageBitmap,
    id: Int,
    label: String,
    pictureHeight: Dp,
    selected: Boolean,
    checked: Boolean,
    correct: Boolean,
    modifier: Modifier,
    choose: () -> Unit
) {
    PracticeChoice(selected, checked, correct, modifier, choose) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            VocabularyPicture(art, id, pictureHeight)
            Text(label, style = brisaType.bodyMedium)
        }
    }
}
