package com.contactmaximux.myday

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProductivitySettings(onAppearance: () -> Unit) {
    var days by remember { mutableStateOf("1") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Productivity", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Days to include") })
        SettingsToggle("Show date")
        SettingsToggle("Show title")
        SettingsToggle("Show task/calendar color")
        SettingsToggle("Show location")
        Button(onClick = onAppearance, modifier = Modifier.padding(top = 16.dp)) {
            Text("Open Appearance Settings")
        }
    }
}
