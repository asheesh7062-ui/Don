package com.universal.aiclipmaker.feature.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.universal.aiclipmaker.navigation.Screen

data class ToolItem(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            onNavigate(Screen.VideoEditor.createRoute(Uri.encode(it.toString())))
        }
    }

    val tools = listOf(
        ToolItem("Auto Cut AI", "Viral Shorts & Reels", Icons.Default.AutoAwesome, Screen.AutoEditor.createRoute()),
        ToolItem("Manual Cut", "Frame-accurate Trim", Icons.Default.ContentCut, Screen.ManualEditor.createRoute()),
        ToolItem("AI Text to Video", "Prompt to Clip", Icons.Default.MovieCreation, Screen.AiTextToVideo.route),
        ToolItem("Face Swap", "AI Face Replacement", Icons.Default.Face, Screen.FaceSwap.route),
        ToolItem("Gaming Editor", "60FPS Highlight Cuts", Icons.Default.SportsEsports, Screen.GamingEditor.route),
        ToolItem("Subtitles & Chapters", "Auto Captions", Icons.Default.Subtitles, Screen.Subtitles.createRoute()),
        ToolItem("Voice Studio", "AI TTS & Mic FX", Icons.Default.RecordVoiceOver, Screen.VoiceStudio.route),
        ToolItem("Social Publish", "YouTube & Facebook", Icons.Default.Share, Screen.Publish.createRoute())
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Universal AI Clip Maker") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Button(
                onClick = {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("New Video Project")
            }

            Spacer(Modifier.height(16.dp))
            Text("AI & Editing Studio", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tools) { tool ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(tool.route) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Icon(tool.icon, contentDescription = tool.title, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(tool.title, style = MaterialTheme.typography.titleMedium)
                            Text(tool.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
