package com.universal.aiclipmaker.feature.publish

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.universal.aiclipmaker.core.ai.AiTextGenerator
import com.universal.aiclipmaker.core.social.FacebookUploadManager
import com.universal.aiclipmaker.core.social.YouTubeUploadManager
import com.universal.aiclipmaker.core.utils.UriUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject

@HiltViewModel
class PublishViewModel @Inject constructor(
    val aiTextGenerator: AiTextGenerator,
    val youTubeUploadManager: YouTubeUploadManager,
    val facebookUploadManager: FacebookUploadManager
) : ViewModel()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(
    videoUri: String,
    onBack: () -> Unit,
    viewModel: PublishViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var activeUri by remember { mutableStateOf(videoUri) }
    var title by remember { mutableStateOf("Viral AI Clip #Shorts") }
    var description by remember { mutableStateOf("Created with Universal AI Clip Maker #viral #reels") }
    var statusMsg by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { activeUri = it.toString() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Social Media Auto-Publish") },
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
                ) { Text("Select Video to Upload") }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Video Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description & Hashtags") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedButton(
                onClick = {
                    val (aiTitle, tags) = viewModel.aiTextGenerator.generateViralTitleAndTags(title)
                    title = aiTitle
                    description = tags.joinToString(" ")
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generate Viral SEO Title & Tags") }

            Button(
                onClick = {
                    val parsed = Uri.parse(activeUri)
                    val file = if (parsed.scheme == "file") File(parsed.path!!) else UriUtils.copyUriToInternalFile(context, parsed)
                    if (file != null) {
                        val ok = viewModel.youTubeUploadManager.shareToYouTube(file, title, description)
                        statusMsg = if (ok) "Opening YouTube Shorts Upload..." else "YouTube app not installed"
                    }
                },
                enabled = activeUri.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Publish to YouTube Shorts") }

            Button(
                onClick = {
                    val parsed = Uri.parse(activeUri)
                    val file = if (parsed.scheme == "file") File(parsed.path!!) else UriUtils.copyUriToInternalFile(context, parsed)
                    if (file != null) {
                        val ok = viewModel.facebookUploadManager.shareToFacebook(file, "$title\n$description")
                        statusMsg = if (ok) "Opening Facebook Reels Upload..." else "Facebook app not installed"
                    }
                },
                enabled = activeUri.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Publish to Facebook Reels") }

            if (statusMsg.isNotEmpty()) {
                Text(statusMsg, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
