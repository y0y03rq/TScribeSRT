package com.subtitle.ui.home

import androidx.compose.foundation.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.*
import com.subtitle.repository.SubtitleRepository
import com.subtitle.model.project.Project

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onImportClicked: (() -> Unit)? = null,
    onProjectSelected: ((Project) -> Unit)? = null
) {
    Scaffold(
        scaffoldState = ScaffoldState(),
        topBar = {
            TopBar(
                title = "Subtitle Manager",
                onImport = { onImportClicked?.invoke() },
                onMenu = {}
            )
        }
    ) { padding ->
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(weight = 1f)
                .padding(vertical = padding.top + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            // Import FAB action at top
            if (onImportClicked != null) {
                TextButton(
                    onClick = onImportClicked,
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Text("Import Subtitle", style = Typography.h6)
                }
            }
            
            // Projects list
            itemsIndexed(
                viewModel.filteredProjects.size,
                startIndex = 0
            ) { index, _ ->
                ProjectCard(
                    project = viewModel.filteredProjects[index],
                    onSelect = { onProjectSelected?.invoke(it) }
                )
            }
            
            if (viewModel.filteredProjects.isEmpty()) {
                Center {
                    Text(
                        text = "No projects yet. Import a subtitle file to get started.",
                        style = MaterialTheme.typography.body1,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: Project,
    onSelect: ((Project) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        elevation = 2.dp,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            shadowColor = Color.Transparent
        )
    ) {
        Modifier.clickable { onSelect?.invoke(project) } {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.h6,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                Text(
                    text = "${project.subtitleItems?.size ?: 0} subtitles",
                    style = MaterialTheme.typography.body2,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.6f)
                )
            }
        }
    }
}

@Composable
fun TopBar(
    title: String,
    onImport: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.h5) },
        actions = {
            IconButton(onClick = onImport) {
                Icon(Icons.Default.CloudDownload, contentDescription = "Import")
            }
            IconButton(onClick = onMenu) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
            }
        }
    )
}
