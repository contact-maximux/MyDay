package com.contactmaximux.myday

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsToggle(label: String) {
    val checked = remember { mutableStateOf(true) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked.value, onCheckedChange = { checked.value = it })
        Text(label)
    }
}

@Composable
fun SettingsSlider(label: String, range: ClosedFloatingPointRange<Float>) {
    val value = remember { mutableStateOf(range.start) }
    Text(label, modifier = Modifier.padding(top = 8.dp))
    Slider(value = value.value, onValueChange = { value.value = it }, valueRange = range)
}
