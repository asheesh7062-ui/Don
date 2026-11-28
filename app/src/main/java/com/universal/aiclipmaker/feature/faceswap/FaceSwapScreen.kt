package com.universal.aiclipmaker.feature.faceswap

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
import com.universal.aiclipmaker.core.ai.AiVideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FaceSwapViewModel @Inject constructor(
    private val aiRepository: AiVideoRepository
) : ViewModel() {
    var isProcessing by mutableStateOf(false)
    var outputUri by mutableStateOf("")

    fun runFaceSwap(videoUri: Uri, faceUri: Uri) {
        viewModelScope.launch {
            isProcessing = true
            val result = aiRepository.performFaceSwap(videoUri, faceUri)
            result.onSuccess { file ->
                outputUri = Uri.fromFile(file).toString()
            }
            isProcessing = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceSwapScreen(
    onResultReady: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: FaceSwapViewModel = hiltViewModel()
) {
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var faceUri by remember { mutableStateOf<Uri?>(null) }

    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { videoUri = it }
    val pickFace = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { faceUri = it }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Face Swap Studio") },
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
                onClick = { pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (videoUri != null) "Target Video Selected ✓" else "1. Select Target Video")
            }

            OutlinedButton(
                onClick = { pickFace.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (faceUri != null) "Source Face Photo Selected ✓" else "2. Select Face Photo")
            }

            Button(
                onClick = {
                    if (videoUri != null && faceUri != null) {
                        viewModel.runFaceSwap(videoUri!!, faceUri!!)
                    }
                },
                enabled = videoUri != null && faceUri != null && !viewModel.isProcessing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isProcessing) "Processing Face Swap..." else "Start Face Swap")
            }

            if (viewModel.outputUri.isNotEmpty()) {
                Button(
                    onClick = { onResultReady(viewModel.outputUri) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Proceed to Export")
                }
            }
        }
    }
}
