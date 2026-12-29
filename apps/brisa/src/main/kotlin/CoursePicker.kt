package com.risinghq.brisa

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val courses = listOf(spanish, chinese, german, quechua)

private fun Course.subtitle() = when (tag) {
    "zh-CN" -> "Mandarin · Simplified"
    "quy-PE" -> "Chanka · Ayacucho"
    "de-DE" -> "Deutsch"
    else -> "Español · Peru"
}

@Composable
fun CoursePicker(active: Course, completed: (Course) -> Int, switch: (Course) -> Unit) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }, colors = ButtonDefaults.textButtonColors(containerColor = mist)) {
        Text(active.name + "  ▾", style = brisaType.labelLarge)
    }
    if (!open) return

    AlertDialog(onDismissRequest = { open = false }, containerColor = Color.White,
        title = { Text("Choose a course", style = brisaType.headlineSmall) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("For English speakers", color = quiet)
                courses.forEach { item ->
                    val selected = item == active
                    Surface(onClick = {
                        open = false
                        switch(item)
                    }, color = if (selected) mist else Color.White, shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, if (selected) teal else lineColor)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name + if (selected) "  ✓" else "", color = if (selected) teal else ink,
                                    style = brisaType.titleMedium)
                                Text(item.subtitle(), style = brisaType.bodySmall, color = quiet)
                            }
                            Text("${completed(item) * 10} XP", style = brisaType.labelMedium, color = quiet)
                        }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { open = false }) { Text("Close") } })
}
