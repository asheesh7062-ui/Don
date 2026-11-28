package com.universal.aiclipmaker.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Home")
    data object Projects : Screen("projects", "Projects")
    data object ProjectDetail : Screen("project_detail/{projectId}", "Project Detail") {
        fun createRoute(projectId: Long) = "project_detail/$projectId"
    }
    data object Settings : Screen("settings", "Settings")
    data object CloudBackup : Screen("cloud_backup", "Cloud Backup")
    data object AiTextToVideo : Screen("ai_text_to_video", "AI Text to Video")
    data object FaceSwap : Screen("face_swap", "Face Swap")
    data object GamingEditor : Screen("gaming_editor", "Gaming Editor")
    data object VideoEditor : Screen("video_editor?uri={uri}", "Video Editor") {
        fun createRoute(uri: String = "") = "video_editor?uri=$uri"
    }
    data object AutoEditor : Screen("auto_editor?uri={uri}", "Auto Cut Editor") {
        fun createRoute(uri: String = "") = "auto_editor?uri=$uri"
    }
    data object ManualEditor : Screen("manual_editor?uri={uri}", "Manual Cut Editor") {
        fun createRoute(uri: String = "") = "manual_editor?uri=$uri"
    }
    data object Subtitles : Screen("subtitles?uri={uri}", "Subtitles & Chapters") {
        fun createRoute(uri: String = "") = "subtitles?uri=$uri"
    }
    data object VoiceStudio : Screen("voice_studio", "Voice Studio")
    data object Export : Screen("export?uri={uri}", "Export Video") {
        fun createRoute(uri: String = "") = "export?uri=$uri"
    }
    data object Publish : Screen("publish?uri={uri}", "Publish Video") {
        fun createRoute(uri: String = "") = "publish?uri=$uri"
    }
}
