package com.universal.aiclipmaker.feature.voice

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.universal.aiclipmaker.core.voice.TextToSpeechManager
import com.universal.aiclipmaker.core.voice.VoiceEffectsManager
import com.universal.aiclipmaker.core.voice.VoicePreset
import com.universal.aiclipmaker.core.voice.VoiceRecorder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VoiceStudioViewModel @Inject constructor(
    val ttsManager: TextToSpeechManager,
    val voiceRecorder: VoiceRecorder,
    val effectsManager: VoiceEffectsManager
) : ViewModel() {
    var statusMessage by mutableStateOf("")
    var isRecording by mutableStateOf(false)

    init {
        ttsManager.initialize()
    }

    fun previewTts(text: String, preset: VoicePreset) {
        if (text.isBlank()) return
        ttsManager.speak(text, preset.pitch, preset.speed)
    }

    fun exportTtsAudio(text: String, preset: VoicePreset) {
        if (text.isBlank()) return
        val file = ttsManager.synthesizeToFile(text, preset.pitch, preset.speed)
        statusMessage = "Saved AI Voice: ${file.name}"
    }

    fun toggleRecording() {
        if (isRecording) {
            val file = voiceRecorder.stopRecording()
            isRecording = false
            statusMessage = if (file != null) "Recorded: ${file.name}" else "Recording stopped"
        } else {
            val file = voiceRecorder.startRecording()
            if (file != null) {
                isRecording = true
                statusMessage = "Recording microphone..."
            } else {
                statusMessage = "Microphone permission required"
            }
        }
    }

    override fun onCleared() {
        ttsManager.shutdown()
        super.onCleared()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStudioScreen(
    onBack: () -> Unit,
    viewModel: VoiceStudioViewModel = hiltViewModel()
) {
    var scriptText by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(VoicePreset.NATURAL) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Voice & Mic Studio") },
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
                value = scriptText,
                onValueChange = { scriptText = it },
                label = { Text("Enter Hindi or English voiceover script...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Voice Effect Preset", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.effectsManager.getPresets().forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { viewModel.previewTts(scriptText, selectedPreset) },
                    modifier = Modifier.weight(1f)
                ) { Text("Listen Preview") }

                Button(
                    onClick = { viewModel.exportTtsAudio(scriptText, selectedPreset) },
                    modifier = Modifier.weight(1f)
                ) { Text("Save Voiceover") }
            }

            HorizontalDivider()

            OutlinedButton(
                onClick = { viewModel.toggleRecording() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isRecording) "Stop Mic Recording" else "Record Live Voiceover")
            }

            if (viewModel.statusMessage.isNotEmpty()) {
                Text(viewModel.statusMessage, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
