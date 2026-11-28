package com.universal.aiclipmaker.feature.subtitles

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.universal.aiclipmaker.core.ai.AiVideoRepository
import com.universal.aiclipmaker.core.media.VideoMetadataManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SubtitleViewModel @Inject constructor(
    private val aiRepository: AiVideoRepository,
    private val metadataManager: VideoMetadataManager
) : ViewModel() {
    var captions by mutableStateOf<List<String>>(emptyList())

    fun generateCaptions(uriString: String) {
        if (uriString.isBlank()) return
        val duration = metadataManager.extractMetadata(Uri.parse(uriString)).durationMs
        captions = aiRepository.generateCaptions(duration.coerceAtLeast(12_000L))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleScreen(
    initialUri: String,
    onApplySubtitles: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: SubtitleViewModel = hiltViewModel()
) {
    var activeUri by remember { mutableStateOf(initialUri) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { activeUri = it.toString() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Auto Subtitles & Chapters") },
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
            if (activeUri.isBlank()) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Select Video") }
            }

            Button(
                onClick = { viewModel.generateCaptions(activeUri) },
                enabled = activeUri.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generate AI Captions & Chapters") }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.captions) { line ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(line, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            Button(
                onClick = { onApplySubtitles(activeUri) },
                enabled = activeUri.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply & Go to Export") }
        }
    }
}
