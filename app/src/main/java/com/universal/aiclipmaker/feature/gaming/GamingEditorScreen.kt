package com.universal.aiclipmaker.feature.gaming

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
import com.universal.aiclipmaker.core.media.AutoCutManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GamingEditorViewModel @Inject constructor(
    private val autoCutManager: AutoCutManager
) : ViewModel() {
    var isExtracting by mutableStateOf(false)
    var highlightUri by mutableStateOf("")

    fun extractGamingHighlight(uri: Uri) {
        viewModelScope.launch {
            isExtracting = true
            val segments = autoCutManager.detectHighlights(uri, 25_000L)
            val first = segments.firstOrNull()
            if (first != null) {
                autoCutManager.generateAutoClip(uri, first).onSuccess { file ->
                    highlightUri = Uri.fromFile(file).toString()
                }
            }
            isExtracting = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamingEditorScreen(
    onExport: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: GamingEditorViewModel = hiltViewModel()
) {
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { selectedUri = it }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gaming Highlight Editor") },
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
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedUri != null) "Gameplay Video Loaded ✓" else "Select BGMI / Gameplay Recording")
            }

            Button(
                onClick = { selectedUri?.let { viewModel.extractGamingHighlight(it) } },
                enabled = selectedUri != null && !viewModel.isExtracting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isExtracting) "Detecting Clutch Moments..." else "Auto-Extract Gaming Montage")
            }

            if (viewModel.highlightUri.isNotEmpty()) {
                Button(
                    onClick = { onExport(viewModel.highlightUri) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export 60FPS Gaming Clip")
                }
            }
        }
    }
}
