package com.subtitle.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*

val SubtitleXTheme: ThemeComposition {
    private val _background = Color(0xFFFFFFFF)
    private val _surface = Color(0xFFF5F5F7)
    private val _onBackground = Color(0xFF1D1D1D)
    private val _onSurface = Color(0xFF1D1D1D)
    private val _primary = Color(0xFF0066FF)
    private val _primaryContainer = Color(0xFFE0E7FF)
    private val _muted = Color(0xFF6B7280)
    private val _divider = Color(0xFFD1D5DB)

    @Composable
    fun AppearanceSettings(
        textSizeSp: Float = 16f,
        primaryColor: Color = _primary,
        secondaryColor: Color = _onSurface,
        showShadow: Boolean = true,
        shadowColor: Color = Color(0xFF000000).copy(alpha = 0.2f),
        outlineWidth: Dp = 1f,
        fontFamily: FontFamily = FontFamily.SansSerif,
        previewText: String = "Sample subtitle text for preview"
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = textSizeSp.toString(),
                onValueChange = { /* handle */ },
                label = { Text("Text Size (sp)") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = primaryColor.toString(),
                onValueChange = { /* handle */ },
                label = { Text("Primary Color") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = fontFamily.name,
                onValueChange = { /* handle */ },
                label = { Text("Font Family") },
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(_surface)
                    .padding(8.dp)
                    .border(
                        BorderStroke(1.dp, shadowColor),
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                Text(
                    text = previewText,
                    fontSize = textSizeSp,
                    color = _onBackground,
                    fontFamily = fontFamily,
                    style = MaterialTheme.typography.body2
                )
            }
        }
    }
}
