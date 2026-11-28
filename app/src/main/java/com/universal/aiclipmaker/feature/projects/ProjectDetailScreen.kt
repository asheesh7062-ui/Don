package com.universal.aiclipmaker.feature.projects

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universal.aiclipmaker.data.local.ProjectEntity
import com.universal.aiclipmaker.data.repository.ProjectRepository
import com.universal.aiclipmaker.feature.player.VideoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectDetailViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {
    var project by mutableStateOf<ProjectEntity?>(null)
        private set

    fun loadProject(id: Long) {
        viewModelScope.launch {
            project = repository.getProject(id)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectId: Long,
    onEditVideo: (String) -> Unit,
    onExportVideo: (String) -> Unit,
    onPublishVideo: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ProjectDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(projectId) { viewModel.loadProject(projectId) }
    val project = viewModel.project

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project?.title ?: "Project Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val activeUri = project?.exportedPath ?: project?.sourceUri.orEmpty()
            VideoPlayer(videoUri = activeUri)

            Text("Category: ${project?.category ?: "-"}")
            Text("Cloud Synced: ${if (project?.isCloudSynced == true) "Yes" else "Pending"}")

            Button(
                onClick = { onEditVideo(activeUri) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open in Editor") }

            OutlinedButton(
                onClick = { onExportVideo(activeUri) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Export Video") }

            OutlinedButton(
                onClick = { onPublishVideo(activeUri) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Publish to YouTube / Facebook") }
        }
    }
}
