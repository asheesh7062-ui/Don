package com.universal.aiclipmaker.core.social

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocialAuthManager @Inject constructor() {
    private val _isYouTubeConnected = MutableStateFlow(false)
    val isYouTubeConnected: StateFlow<Boolean> = _isYouTubeConnected

    private val _isFacebookConnected = MutableStateFlow(false)
    val isFacebookConnected: StateFlow<Boolean> = _isFacebookConnected

    fun toggleYouTubeConnection() {
        _isYouTubeConnected.value = !_isYouTubeConnected.value
    }

    fun toggleFacebookConnection() {
        _isFacebookConnected.value = !_isFacebookConnected.value
    }
}
