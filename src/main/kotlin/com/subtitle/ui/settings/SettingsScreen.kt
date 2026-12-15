package com.subtitle.ui.settings

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.subtitle.client.QwenClient
import com.subtitle.theme.SubtitleXTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onBack: (() -> Unit)? = null
) {
    var baseUrl by remember { mutableStateOf(viewModel.config.baseUrl) }
    var apiKey by remember { mutableStateOf(viewModel.config.apiKey) }
    var modelName by remember { mutableStateOf(viewModel.config.modelName) }
    var defaultTargetLang by remember { mutableStateOf(viewModel.config.defaultTargetLang) }

    var textSizeSp by remember { mutableStateOf(viewModel.textSizeSp) }
    var primaryColor by remember { mutableStateOf(viewModel.primaryColor) }
    var secondaryColor by remember { mutableStateOf(viewModel.secondaryColor) }
    var showShadow by remember { mutableStateOf(viewModel.showShadow) }
    var outlineWidth by remember { mutableStateOf(viewModel.outlineWidth.dp) }
    var fontFamily by remember { mutableStateOf(viewModel.fontFamily) }

    Scaffold(
        scaffoldState = ScaffoldState(),
        topBar = {
            TopBar(
                title = "Settings",
                onBack = { onBack?.invoke() },
                onMenu = {}
            )
        }
    ) { padding ->
        
        ScrollableSettingsContent(
            baseUrl = baseUrl,
            apiKey = apiKey,
            modelName = modelName,
            defaultTargetLang = defaultTargetLang,
            textSizeSp = textSizeSp,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            showShadow = showShadow,
            outlineWidth = outlineWidth,
            fontFamily = fontFamily,
            onSave = {
                QwenClient.setConfig(QwenClient.Config(
                    baseUrl = baseUrl,
                    apiKey = apiKey,
                    modelName = modelName
                ))
                
                // Save appearance preferences
                // viewModel.saveAppearanceSettings(...) - would be implemented

                onBack?.invoke()
            },
            onCancel = { onBack?.invoke() }
        )
    }
}

@Composable
fun ScrollableSettingsContent(
    baseUrl: String,
    apiKey: String,
    modelName: String,
    defaultTargetLang: String,
    textSizeSp: Float,
    primaryColor: Color,
    secondaryColor: Color,
    showShadow: Boolean,
    outlineWidth: Dp,
    fontFamily: FontFamily,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.SpacedBy(16.dp)
    ) {
        // AI & Translation Engine Section
        Text(
            text = "AI & Translation Engine",
            style = MaterialTheme.typography.h6,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Base URL") }
        )

        OutlinedTextField(
            value = "•••••••••••••••",
            onValueChange = { /* handle */ },
            label = { Text("API Key") },
            visualTransformation = PasswordVisualTransformation()
        )

        OutlinedTextField(
            value = modelName,
            onValueChange = { modelName = it },
            label = { Text("Model Name") }
        )

        OutlinedTextField(
            value = "Default TL: $defaultTargetLang",
            onValueChange = { defaultTargetLang = it },
            label = { Text("Default Target Language") }
        )

        Divider(modifier = Modifier.height(1.dp).offset(8.dp))

        // Subtitle Display & Appearance Section
        Text(
            text = "Subtitle Display & Appearance",
            style = MaterialTheme.typography.h6,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = "Text Size: ${textSizeSp.toInt()} sp",
            onValueChange = { textSizeSp = it.toFloat() },
            label = { Text("Text Size (sp)") }
        )

        OutlinedTextField(
            value = "Primary: #${primaryColor.color.toString().substring(2, 8)}",
            onValueChange = { /* handle color picker */ },
            label = { Text("Primary Text Color") }
        )

        OutlinedTextField(
            value = "Secondary: #${secondaryColor.color.toString().substring(2, 8)}",
            onValueChange = { /* handle */ },
            label = { Text("Secondary Text Color") }
        )

        OutlinedTextField(
            value = "Show Shadow: ${showShadow}",
            onValueChange = { showShadow = it.toBoolean() },
            label = { Text("Text Shadow") }
        )

        OutlinedTextField(
            value = "Outline Width: ${outlineWidth.roundToInt()} px",
            onValueChange = { outlineWidth = it.dp },
            label = { Text("Outline Width") }
        )

        OutlinedTextField(
            value = "Font: ${fontFamily.name}",
            onValueChange = { fontFamily = FontFamily(it) },
            label = { Text("Font Family") }
        )

        // Live Preview Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = MaterialTheme.shapes.small
                )
                .padding(8.dp)
        ) {
            Text(
                text = "Live Preview: Sample subtitle text with current styling",
                fontSize = textSizeSp,
                color = primaryColor,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onCancel,
                style = MaterialTheme.buttonStyle(
                    filledButton = false,
                    contained = false
                )
            ) {
                Text("Cancel")
            }

            Button(
                onClick = onSave,
                style = MaterialTheme.buttonStyle(
                    filledButton = true,
                    contained = true
                )
            ) {
                Text("Save")
            }
        }
    }
}
