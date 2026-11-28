package com.universal.aiclipmaker.feature.ai

import android.net.Uri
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
import com.universal.aiclipmaker.core.ai.AiConfig
import com.universal.aiclipmaker.core.ai.AiVideoRepository
import com.universal.aiclipmaker.data.local.ProjectEntity
import com.universal.aiclipmaker.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiTextToVideoViewModel @Inject constructor(
    private val aiRepository: AiVideoRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {
    var isGenerating by mutableStateOf(false)
    var generatedUri by mutableStateOf("")
    var errorMsg by mutableStateOf("")

    fun generate(prompt: String, style: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            isGenerating = true
            errorMsg = ""
            val result = aiRepository.createAiVideo(prompt, style)
            result.onSuccess { file ->
                val uriStr = Uri.fromFile(file).toString()
                generatedUri = uriStr
                projectRepository.saveProject(
                    ProjectEntity(
                        title = prompt.take(25),
                        sourceUri = uriStr,
                        exportedPath = file.absolutePath,
                        category = "AI Text-to-Video"
                    )
                )
            }.onFailure {
                errorMsg = it.message ?: "Generation failed"
            }
            isGenerating = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTextToVideoScreen(
    onVideoGenerated: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: AiTextToVideoViewModel = hiltViewModel()
) {
    var prompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(AiConfig.SUPPORTED_STYLES.first()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Text to Video") },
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
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Describe your video scene...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Visual Style", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AiConfig.SUPPORTED_STYLES.take(3).forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style) }
                    )
                }
            }

            Button(
                onClick = { viewModel.generate(prompt, selectedStyle) },
                enabled = !viewModel.isGenerating && prompt.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isGenerating) "Generating MP4 Clip..." else "Generate AI Video")
            }

            if (viewModel.errorMsg.isNotEmpty()) {
                Text(viewModel.errorMsg, color = MaterialTheme.colorScheme.error)
            }

            if (viewModel.generatedUri.isNotEmpty()) {
                Button(
                    onClick = { onVideoGenerated(viewModel.generatedUri) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Generated Clip in Editor")
                }
            }
        }
    }
}
