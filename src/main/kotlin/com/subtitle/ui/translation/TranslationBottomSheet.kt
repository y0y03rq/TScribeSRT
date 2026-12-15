package com.subtitle.ui.translation

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.subtitle.repository.SubtitleRepository
import com.subtitle.model.subtitle.SubtitleItem

@Composable
fun TranslationBottomSheet(
    viewModel: TranslationViewModel = viewModel(),
    projectId: String,
    onDismiss: (() -> Unit)? = null,
    onExportSelected: ((String) -> Unit)? = null // ".srt" or ".vtt"
) {
    var langSelection by remember { mutableStateOf("en") }
    var progress by remember { mutableStateOf(0) }
    var isTranslating by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        elevation = 2.dp,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            shadowColor = Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            OutlinedDialog(
                onDismissRequest = { onDismiss?.invoke() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Batch Translation",
                        style = MaterialTheme.typography.h5,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = "Target: $langSelection",
                        onValueChange = { langSelection = it },
                        label = { Text("Target Language") },
                        trailingIcon = {
                            IconButton(onClick = { /* open language picker */ }) {
                                Icon(Icons.Default.ArrowDropDown)
                            }
                        }
                    )

                    if (isTranslating) {
                        CircularProgressIndicator()
                        Text(
                            text = "Progress: ${progress}%",
                            style = MaterialTheme.typography.body1,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = {
                                isTranslating = true
                                viewModel.batchTranslate(projectId, langSelection).collect { translatedTexts ->
                                    progress = 100
                                    isTranslating = false
                                    onExportSelected?.invoke("srt")
                                    onDismiss?.invoke()
                                }
                            }
                        ) {
                            Text("Translate")
                        }

                        Button(
                            onClick = { onDismiss?.invoke() }
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}
