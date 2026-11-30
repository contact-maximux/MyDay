package com.contactmaximux.myday

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyDayApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDayApp() {
    MyDayTheme {
        var screen by remember { mutableStateOf(Screen.PRODUCTIVITY) }
        Scaffold(topBar = {
            TopAppBar(title = {
                Text(if (screen == Screen.PRODUCTIVITY) "MyDay" else "Appearance")
            })
        }) { padding ->
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.ui.Modifier.padding(padding)
            ) {
                when (screen) {
                    Screen.PRODUCTIVITY -> ProductivitySettings(onAppearance = { screen = Screen.APPEARANCE })
                    Screen.APPEARANCE -> AppearanceSettings(onBack = { screen = Screen.PRODUCTIVITY })
                }
            }
        }
    }
}

private enum class Screen { PRODUCTIVITY, APPEARANCE }
