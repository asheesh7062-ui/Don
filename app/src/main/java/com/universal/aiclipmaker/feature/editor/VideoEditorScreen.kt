package com.universal.aiclipmaker.feature.editor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
class VideoEditorViewModel @Inject constructor(
    private val projectRepository: ProjectRepository
) : ViewModel() {
    fun saveDraft(uri: String, title: String) {
        if (uri.isBlank()) return
        viewModelScope.launch {
            projectRepository.saveProject(
                ProjectEntity(
                    title = title.ifBlank { "Untitled Edit" },
                    sourceUri = uri,
                    category = "Edited Video"
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(
    initialUri: String,
    onNavigateToExport: (String) -> Unit,
    onNavigateToAutoCut: (String) -> Unit,
    onNavigateToManualCut: (String) -> Unit,
    onNavigateToSubtitles: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: VideoEditorViewModel = hiltViewModel()
) {
    var activeUri by remember { mutableStateOf(initialUri) }
    var projectTitle by remember { mutableStateOf("My Viral Clip") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let { activeUri = it.toString() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Studio") },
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
            VideoPlayer(videoUri = activeUri)

            OutlinedTextField(
                value = projectTitle,
                onValueChange = { projectTitle = it },
                label = { Text("Project Name") },
                modifier = Modifier.fillMaxWidth()
            )

            if (activeUri.isBlank()) {
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pick Video from Gallery") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onNavigateToAutoCut(activeUri) },
                    modifier = Modifier.weight(1f),
                    enabled = activeUri.isNotBlank()
                ) { Text("AI Auto Cut") }

                OutlinedButton(
                    onClick = { onNavigateToManualCut(activeUri) },
                    modifier = Modifier.weight(1f),
                    enabled = activeUri.isNotBlank()
                ) { Text("Manual Trim") }
            }

            OutlinedButton(
                onClick = { onNavigateToSubtitles(activeUri) },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeUri.isNotBlank()
            ) { Text("Add Subtitles & Chapters") }

            Button(
                onClick = {
                    viewModel.saveDraft(activeUri, projectTitle)
                    onNavigateToExport(activeUri)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = activeUri.isNotBlank()
            ) { Text("Save & Export Video") }
        }
    }
}
