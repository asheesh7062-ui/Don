package com.universal.aiclipmaker.feature.cloud

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universal.aiclipmaker.core.cloud.CloudBackupManager
import com.universal.aiclipmaker.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CloudBackupViewModel @Inject constructor(
    repository: ProjectRepository,
    private val backupManager: CloudBackupManager
) : ViewModel() {
    val projects = repository.allProjects.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    var statusText by mutableStateOf("Ready to sync projects to cloud.")

    fun backupAll() {
        val list = projects.value
        if (list.isEmpty()) {
            statusText = "No local projects found to backup."
            return
        }
        list.forEach { project ->
            val path = project.exportedPath ?: project.sourceUri
            backupManager.scheduleBackup(project.id, path)
        }
        statusText = "Scheduled cloud backup for ${list.size} project(s)."
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudBackupScreen(
    onBack: () -> Unit,
    viewModel: CloudBackupViewModel = hiltViewModel()
) {
    val projects by viewModel.projects.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Cloud Backup & Sync") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Local Projects: ${projects.size}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(viewModel.statusText)
                }
            }
            Button(
                onClick = { viewModel.backupAll() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Backup All Projects Now")
            }
        }
    }
}
