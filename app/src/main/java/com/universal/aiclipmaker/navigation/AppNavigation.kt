package com.universal.aiclipmaker.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.universal.aiclipmaker.feature.ai.AiTextToVideoScreen
import com.universal.aiclipmaker.feature.cloud.CloudBackupScreen
import com.universal.aiclipmaker.feature.editor.AutoEditorScreen
import com.universal.aiclipmaker.feature.editor.ManualEditorScreen
import com.universal.aiclipmaker.feature.editor.VideoEditorScreen
import com.universal.aiclipmaker.feature.export.ExportScreen
import com.universal.aiclipmaker.feature.faceswap.FaceSwapScreen
import com.universal.aiclipmaker.feature.gaming.GamingEditorScreen
import com.universal.aiclipmaker.feature.home.HomeScreen
import com.universal.aiclipmaker.feature.projects.ProjectDetailScreen
import com.universal.aiclipmaker.feature.projects.ProjectsScreen
import com.universal.aiclipmaker.feature.publish.PublishScreen
import com.universal.aiclipmaker.feature.settings.SettingsScreen
import com.universal.aiclipmaker.feature.subtitles.SubtitleScreen
import com.universal.aiclipmaker.feature.voice.VoiceStudioScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomRoutes = listOf(
        Screen.Home.route,
        Screen.Projects.route,
        Screen.CloudBackup.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = { navController.navigate(Screen.Home.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Projects.route,
                        onClick = { navController.navigate(Screen.Projects.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Folder, contentDescription = "Projects") },
                        label = { Text("Projects") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.CloudBackup.route,
                        onClick = { navController.navigate(Screen.CloudBackup.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.CloudUpload, contentDescription = "Cloud") },
                        label = { Text("Cloud") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Settings.route,
                        onClick = { navController.navigate(Screen.Settings.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(Screen.Projects.route) {
                ProjectsScreen(
                    onProjectClick = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.ProjectDetail.route,
                arguments = listOf(navArgument("projectId") { type = NavType.LongType })
            ) { backStackEntry ->
                val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
                ProjectDetailScreen(
                    projectId = projectId,
                    onEditVideo = { uri -> navController.navigate(Screen.VideoEditor.createRoute(Uri.encode(uri))) },
                    onExportVideo = { uri -> navController.navigate(Screen.Export.createRoute(Uri.encode(uri))) },
                    onPublishVideo = { uri -> navController.navigate(Screen.Publish.createRoute(Uri.encode(uri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.CloudBackup.route) {
                CloudBackupScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.AiTextToVideo.route) {
                AiTextToVideoScreen(
                    onVideoGenerated = { uri -> navController.navigate(Screen.VideoEditor.createRoute(Uri.encode(uri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.FaceSwap.route) {
                FaceSwapScreen(
                    onResultReady = { uri -> navController.navigate(Screen.Export.createRoute(Uri.encode(uri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.GamingEditor.route) {
                GamingEditorScreen(
                    onExport = { uri -> navController.navigate(Screen.Export.createRoute(Uri.encode(uri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.VideoEditor.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                VideoEditorScreen(
                    initialUri = uri,
                    onNavigateToExport = { outUri -> navController.navigate(Screen.Export.createRoute(Uri.encode(outUri))) },
                    onNavigateToAutoCut = { outUri -> navController.navigate(Screen.AutoEditor.createRoute(Uri.encode(outUri))) },
                    onNavigateToManualCut = { outUri -> navController.navigate(Screen.ManualEditor.createRoute(Uri.encode(outUri))) },
                    onNavigateToSubtitles = { outUri -> navController.navigate(Screen.Subtitles.createRoute(Uri.encode(outUri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.AutoEditor.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                AutoEditorScreen(
                    initialUri = uri,
                    onClipsGenerated = { outUri -> navController.navigate(Screen.Export.createRoute(Uri.encode(outUri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.ManualEditor.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                ManualEditorScreen(
                    initialUri = uri,
                    onTrimCompleted = { outUri -> navController.navigate(Screen.Export.createRoute(Uri.encode(outUri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Subtitles.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                SubtitleScreen(
                    initialUri = uri,
                    onApplySubtitles = { outUri -> navController.navigate(Screen.Export.createRoute(Uri.encode(outUri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.VoiceStudio.route) {
                VoiceStudioScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.Export.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                ExportScreen(
                    videoUri = uri,
                    onPublishClick = { outUri -> navController.navigate(Screen.Publish.createRoute(Uri.encode(outUri))) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Publish.route,
                arguments = listOf(navArgument("uri") { defaultValue = "" })
            ) { backStackEntry ->
                val uri = Uri.decode(backStackEntry.arguments?.getString("uri") ?: "")
                PublishScreen(
                    videoUri = uri,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
