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
import com.universal.aiclipmaker.core.media.ManualCutManager
import com.universal.aiclipmaker.feature.player.VideoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManualEditorViewModel @Inject constructor(
    private val manualCutManager: ManualCutManager
) : ViewModel() {
    var isTrimming by mutableStateOf(false)

    fun trim(uriString: String, startSec: Float, endSec: Float, onDone: (String) -> Unit) {
        viewModelScope.launch {
            isTrimming = true
            manualCutManager.cutCustomRange(Uri.parse(uriString), startSec, endSec).onSuccess { file ->
                onDone(Uri.fromFile(file).toString())
            }
            isTrimming = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEditorScreen(
    initialUri: String,
    onTrimCompleted: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ManualEditorViewModel = hiltViewModel()
) {
    var activeUri by remember { mutableStateOf(initialUri) }
    var startSec by remember { mutableStateOf(0f) }
    var endSec by remember { mutableStateOf(15f) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { activeUri = it.toString() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manual Video Trimmer") },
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

            if (activeUri.isBlank()) {
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Select Video") }
            }

            Text("Start Time: ${startSec.toInt()}s")
            Slider(value = startSec, onValueChange = { startSec = it }, valueRange = 0f..120f)

            Text("End Time: ${endSec.toInt()}s")
            Slider(value = endSec, onValueChange = { endSec = it.coerceAtLeast(startSec + 1f) }, valueRange = 1f..180f)

            Button(
                onClick = { viewModel.trim(activeUri, startSec, endSec, onTrimCompleted) },
                enabled = activeUri.isNotBlank() && !viewModel.isTrimming,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isTrimming) "Trimming Video..." else "Trim & Continue")
            }
        }
    }
}
