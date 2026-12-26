package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val activeVoiceNoteId: Long? = null,
    val activeFilePath: String? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val errorMessage: String? = null
)

class AudioPlayerManager {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun togglePlay(filePath: String, voiceNoteId: Long? = null) {
        val current = _state.value
        if (current.isPlaying && current.activeFilePath == filePath) {
            stop()
            return
        }
        play(filePath = filePath, voiceNoteId = voiceNoteId)
    }

    fun play(filePath: String, voiceNoteId: Long? = null) {
        stop()
        val file = File(filePath)
        if (!file.exists()) {
            _state.value = PlaybackState(errorMessage = "Ses dosyası cihazda bulunamadı.")
            return
        }

        val player = MediaPlayer()
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setDataSource(filePath)
            player.prepare()
            val totalDuration = player.duration.toLong().coerceAtLeast(1L)
            player.setOnCompletionListener {
                stop()
            }
            player.start()
            mediaPlayer = player
            _state.value = PlaybackState(
                activeVoiceNoteId = voiceNoteId,
                activeFilePath = filePath,
                isPlaying = true,
                currentPositionMs = 0L,
                totalDurationMs = totalDuration,
                errorMessage = null
            )
            startProgressTracking()
        } catch (e: Exception) {
            runCatching { player.release() }
            mediaPlayer = null
            _state.value = PlaybackState(
                errorMessage = "Ses çalınamadı: ${e.localizedMessage ?: "Hata"}"
            )
        }
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                val player = mediaPlayer ?: break
                val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                _state.value = _state.value.copy(currentPositionMs = pos)
                delay(50L)
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
            }
            runCatching { player.release() }
        }
        mediaPlayer = null
        _state.value = PlaybackState()
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }
}
