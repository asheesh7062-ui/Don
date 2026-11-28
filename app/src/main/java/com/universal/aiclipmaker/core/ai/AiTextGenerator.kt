package com.universal.aiclipmaker.core.ai

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiTextGenerator @Inject constructor() {
    fun generateViralTitleAndTags(topic: String): Pair<String, List<String>> {
        val cleanTopic = topic.ifBlank { "Trending Viral Moment" }
        val title = "$cleanTopic | Must Watch #Shorts"
        val tags = listOf("#shorts", "#viral", "#trending", "#reels", "#aiclipmaker")
        return Pair(title, tags)
    }

    fun generateAutoCaptions(durationMs: Long): List<String> {
        val count = ((durationMs / 4000L).toInt()).coerceIn(2, 10)
        return (1..count).map { idx ->
            "00:${String.format("%02d", (idx - 1) * 4)} - Auto AI Subtitle Line #$idx"
        }
    }
}
