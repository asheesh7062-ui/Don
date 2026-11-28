package com.universal.aiclipmaker.feature.editor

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
import androidx.lifecycle.viewModelScope
import com.universal.aiclipmaker.core.media.AutoCutManager
import com.universal.aiclipmaker.core.media.HighlightSegment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AutoEditorViewModel @Inject constructor(
    private val autoCutManager: AutoCutManager
) : ViewModel() {
    var segments by mutableStateOf<List<HighlightSegment>>(emptyList())
    var isProcessing by mutableStateOf(false)

    fun analyzeVideo(uriString: String) {
        if (uriString.isBlank()) return
        segments = autoCutManager.detectHighlights(Uri.parse(uriString))
    }

    fun exportSegment(uriString: String, segment: HighlightSegment, onDone: (String) -> Unit) {
        viewModelScope.launch {
            isProcessing = true
            autoCutManager.generateAutoClip(Uri.parse(uriString), segment).onSuccess { file ->
                onDone(Uri.fromFile(file).toString())
            }
            isProcessing = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoEditorScreen(
    initialUri: String,
    onClipsGenerated: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: AutoEditorViewModel = hiltViewModel()
) {
    var activeUri by remember { mutableStateOf(initialUri) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            activeUri = it.toString()
            viewModel.analyzeVideo(activeUri)
        }
    }

    LaunchedEffect(activeUri) {
        if (activeUri.isNotBlank()) viewModel.analyzeVideo(activeUri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Auto Cut Clips") },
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
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Select Long Video to Auto-Cut") }
            }

            if (viewModel.isProcessing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(viewModel.segments) { seg ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${seg.title} • Viral Score: ${seg.viralScore}%", style = MaterialTheme.typography.titleMedium)
                            Text("Range: ${seg.startMs / 1000}s - ${seg.endMs / 1000}s")
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.exportSegment(activeUri, seg, onClipsGenerated) },
                                enabled = !viewModel.isProcessing
                            ) {
                                Text("Cut & Export Clip")
                            }
                        }
                    }
                }
            }
        }
    }
}
