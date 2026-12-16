package com.subtitle.ui.translation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TranslationBottomSheet(
    initialLanguage: String = "Thai",
    onTranslate: (String) -> Unit = {}
) {
    var targetLanguage by remember { mutableStateOf(initialLanguage) }

    Surface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Translate Subtitles", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = targetLanguage,
                onValueChange = { targetLanguage = it },
                label = { Text("Target Language") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onTranslate(targetLanguage) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Translation")
            }
        }
    }
}
