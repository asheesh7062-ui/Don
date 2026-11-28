package com.universal.aiclipmaker.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universal.aiclipmaker.core.utils.FileUtils
import com.universal.aiclipmaker.data.preferences.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    val settingsManager: SettingsManager
) : ViewModel() {
    var cacheClearedMessage by mutableStateOf("")

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setDarkMode(enabled) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { settingsManager.setLanguage(lang) }
    }

    fun setResolution(res: String) {
        viewModelScope.launch { settingsManager.setExportResolution(res) }
    }

    fun clearCache() {
        val bytes = settingsManager.clearAppCache()
        cacheClearedMessage = "Cleared ${FileUtils.formatFileSize(bytes)}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isDark by viewModel.settingsManager.isDarkModeFlow.collectAsState(initial = true)
    val language by viewModel.settingsManager.languageFlow.collectAsState(initial = "hi")
    val resolution by viewModel.settingsManager.exportResolutionFlow.collectAsState(initial = "1080p")

    Scaffold(
        topBar = { TopAppBar(title = { Text("App Settings") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark Theme")
                Switch(checked = isDark, onCheckedChange = { viewModel.toggleDarkMode(it) })
            }

            Text("Language: ${if (language == "hi") "Hindi (हिंदी)" else "English"}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = language == "hi", onClick = { viewModel.setLanguage("hi") }, label = { Text("हिंदी") })
                FilterChip(selected = language == "en", onClick = { viewModel.setLanguage("en") }, label = { Text("English") })
            }

            Text("Default Export Quality: $resolution")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("720p", "1080p", "2K", "4K").forEach { res ->
                    FilterChip(
                        selected = resolution == res,
                        onClick = { viewModel.setResolution(res) },
                        label = { Text(res) }
                    )
                }
            }

            Button(onClick = { viewModel.clearCache() }, modifier = Modifier.fillMaxWidth()) {
                Text("Clear Temp Cache")
            }
            if (viewModel.cacheClearedMessage.isNotEmpty()) {
                Text(viewModel.cacheClearedMessage, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
