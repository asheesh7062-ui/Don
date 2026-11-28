package com.universal.aiclipmaker.feature.export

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
import com.universal.aiclipmaker.core.media.VideoExportManager
import com.universal.aiclipmaker.feature.player.VideoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val exportManager: VideoExportManager
) : ViewModel() {
    var isExporting by mutableStateOf(false)
    var exportedUri by mutableStateOf("")
    var statusText by mutableStateOf("")

    fun startExport(inputUri: String, resolution: String) {
        if (inputUri.isBlank()) return
        viewModelScope.launch {
            isExporting = true
            statusText = "Rendering $resolution MP4..."
            val res = exportManager.exportFinalVideo(Uri.parse(inputUri), resolution)
            res.onSuccess { file ->
                exportManager.saveToPublicGallery(file)
                exportedUri = Uri.fromFile(file).toString()
                statusText = "Exported & Saved to Movies/UniversalAIClipMaker!"
            }.onFailure {
                statusText = "Export error: ${it.message}"
            }
            isExporting = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    videoUri: String,
    onPublishClick: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ExportViewModel = hiltViewModel()
) {
    var selectedResolution by remember { mutableStateOf("1080p") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Studio") },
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
            VideoPlayer(videoUri = viewModel.exportedUri.ifBlank { videoUri })

            Text("Select Resolution", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("720p", "1080p", "2K", "4K").forEach { res ->
                    FilterChip(
                        selected = selectedResolution == res,
                        onClick = { selectedResolution = res },
                        label = { Text(res) }
                    )
                }
            }

            Button(
                onClick = { viewModel.startExport(videoUri, selectedResolution) },
                enabled = !viewModel.isExporting && videoUri.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isExporting) "Rendering Video..." else "Export to Gallery")
            }

            if (viewModel.statusText.isNotEmpty()) {
                Text(viewModel.statusText, color = MaterialTheme.colorScheme.primary)
            }

            val publishTarget = viewModel.exportedUri.ifBlank { videoUri }
            if (publishTarget.isNotBlank()) {
                OutlinedButton(
                    onClick = { onPublishClick(publishTarget) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Auto-Publish to YouTube / Facebook")
                }
            }
        }
    }
}
