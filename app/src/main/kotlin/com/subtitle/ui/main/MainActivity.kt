package com.subtitle.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.subtitle.ui.home.HomeScreen
import com.subtitle.ui.theme.SubtitleXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SubtitleXTheme {
                HomeScreen()
            }
        }
    }
}
