package com.subtitle.ui.editor

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.subtitle.repository.SubtitleRepository
import com.subtitle.model.subtitle.SubtitleItem

@Composable
fun SubtitleEditorScreen(
    viewModel: EditorViewModel = viewModel(),
    projectId: String,
    onSaveClicked: ((SubtitleItem) -> Unit)? = null
) {
    val subtitleItems by viewModel.subtitlesInProject.collectAsState(
        selected = projectId
    )

    Scaffold(
        scaffoldState = ScaffoldState(),
        topBar = {
            TopBar(
                title = "Editor - ${viewModel.projectName}",
                onBack = { /* handle back */ },
                onMenu = {}
            )
        }
    ) { padding ->
        
        if (subtitleItems.isEmpty()) {
            Center {
                Column(
                    modifier = Modifier.fillMaxSize().align(Alignment.Center),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Article,
                        contentDescription = "No subtitles yet",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        size = 64.dp
                    )
                    Text(
                        text = "No subtitles loaded",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.6f)
                    )
                    Button(
                        onClick = { /* import action */ }
                    ) {
                        Text("Import Subtitle File")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(subtitleItems) { item ->
                    SubtitleCard(
                        subtitleItem = item,
                        onTranslationToggle = { /* toggle visibility */ },
                        onTextEdit = { newText -> 
                            viewModel.updateSubtitleText(item.id, newText)
                        },
                        onExport = { /* export action */ }
                    )
                }
            }

            BottomAppBar(
                modifier = Modifier.fillMaxSize(),
                content = {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        FloatingActionButton(
                            icon = { Icon(Icons.Default.Save, contentDescription = "Save") },
                            onClick = {
                                subtitleItems.filter { it.translatedText.isNotEmpty() }.forEach { item ->
                                    onSaveClicked?.invoke(item)
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { /* export formats */ }
                        ) {
                            Text("Export")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SubtitleCard(
    subtitleItem: SubtitleItem,
    onTranslationToggle: ((SubtitleItem) -> Unit)? = null,
    onTextEdit: ((SubtitleItem, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember(state = subtitleItem.translatedText.isNotEmpty()) { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        elevation = 1.dp,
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            if (expanded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        )
                ) {
                    Text(
                        text = subtitleItem.indexNum.toString(),
                        style = MaterialTheme.typography.button,
                        color = if (expanded) Color.White else MaterialTheme.colorScheme.onPrimary
                    )
                }
                
                Text(
                    text = subtitleItem.timestampStart,
                    style = MaterialTheme.typography.caption,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.5f),
                    modifier = Modifier.weight(1f)
                )
                
                if (!expanded) {
                    Chip(
                        label = { Text(subtitleItem.originalText.take(40) + if (subtitleItem.originalText.length > 40) "..." else "") },
                        avatar = { Icon(Icons.Default.InsertLink) },
                        style = ChipStyle.Secondary
                    )
                }
            }

            if (expanded) {
                Divider(modifier = Modifier.fillMaxHeight().padding(4.dp))
                
                OutlinedTextField(
                    value = subtitleItem.originalText,
                    onValueChange = { /* handle edit */ },
                    label = { Text("Original") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Multiline),
                    singleLine = false
                )
                
                Divider(modifier = Modifier.fillMaxHeight().padding(4.dp))
                
                OutlinedTextField(
                    value = subtitleItem.translatedText,
                    onValueChange = { newText -> onTextEdit?.invoke(subtitleItem, newText) },
                    label = { Text("Translated") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Multiline),
                    singleLine = false,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
    }
}
