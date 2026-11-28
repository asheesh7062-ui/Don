package com.universal.aiclipmaker.core.voice

import javax.inject.Inject
import javax.inject.Singleton

enum class VoicePreset(val label: String, val pitch: Float, val speed: Float) {
    NATURAL("Natural", 1.0f, 1.0f),
    DEEP_BASS("Deep Bass", 0.72f, 0.95f),
    CHIPMUNK("High Pitch", 1.45f, 1.15f),
    ROBOT("Fast AI", 0.85f, 1.25f)
}

@Singleton
class VoiceEffectsManager @Inject constructor() {
    fun getPresets(): List<VoicePreset> = VoicePreset.entries
}
