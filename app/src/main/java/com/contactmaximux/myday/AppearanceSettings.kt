package com.contactmaximux.myday

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppearanceSettings(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Appearance", style = MaterialTheme.typography.headlineMedium)
        SettingsToggle("Widget border")
        SettingsSlider("Font size", 12f..20f)
        SettingsSlider("Entry spacing", 0f..24f)
        SettingsSlider("Widget transparency", 0f..100f)
        SettingsSlider("Entry transparency", 0f..100f)
        SettingsSlider("Shadow blur", 0f..20f)
        Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
            Text("Back to Productivity")
        }
    }
}
