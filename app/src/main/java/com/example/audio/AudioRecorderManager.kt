package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class RecorderState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val amplitudes: List<Float> = emptyList(),
    val pendingFilePath: String? = null,
    val recordedDurationMs: Long = 0L,
    val errorMessage: String? = null
)

class AudioRecorderManager(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var recordingStartTimeMs: Long = 0L
    private var meterJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RecorderState())
    val state: StateFlow<RecorderState> = _state.asStateFlow()

    fun startRecording() {
        if (_state.value.isRecording) return

        // Clean up any unsaved previous temp recording
        discardPendingRecording(resetErrorOnly = false)

        val dir = File(context.filesDir, "voice_notes")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val file = File(dir, "note_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.m4a")
        currentOutputFile = file

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordingStartTimeMs = System.currentTimeMillis()
            _state.value = RecorderState(
                isRecording = true,
                elapsedMs = 0L,
                amplitudes = emptyList(),
                pendingFilePath = null,
                recordedDurationMs = 0L,
                errorMessage = null
            )
            startMetering()
        } catch (e: Exception) {
            runCatching { recorder.release() }
            runCatching { if (file.exists()) file.delete() }
            mediaRecorder = null
            currentOutputFile = null
            _state.value = RecorderState(
                errorMessage = "Ses kaydı başlatılamadı: ${e.localizedMessage ?: "Bilinmeyen hata"}"
            )
        }
    }

    private fun startMetering() {
        meterJob?.cancel()
        meterJob = scope.launch {
            while (isActive && _state.value.isRecording) {
                val amp = runCatching { mediaRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val normalized = (amp / 32767f).coerceIn(0.06f, 1f)
                val elapsed = (System.currentTimeMillis() - recordingStartTimeMs).coerceAtLeast(0L)
                _state.update { current ->
                    val updatedBars = (current.amplitudes + normalized).takeLast(36)
                    current.copy(
                        elapsedMs = elapsed,
                        amplitudes = updatedBars
                    )
                }
                delay(65L)
            }
        }
    }

    fun stopRecording() {
        if (!_state.value.isRecording) return
        meterJob?.cancel()
        meterJob = null

        val duration = (System.currentTimeMillis() - recordingStartTimeMs).coerceAtLeast(500L)
        val recorder = mediaRecorder
        mediaRecorder = null

        var stopSucceeded = false
        try {
            recorder?.stop()
            stopSucceeded = true
        } catch (_: Exception) {
            stopSucceeded = false
        } finally {
            runCatching { recorder?.release() }
        }

        val file = currentOutputFile
        if (stopSucceeded && file != null && file.exists() && file.length() > 0L) {
            _state.value = RecorderState(
                isRecording = false,
                elapsedMs = duration,
                amplitudes = _state.value.amplitudes,
                pendingFilePath = file.absolutePath,
                recordedDurationMs = duration,
                errorMessage = null
            )
        } else {
            runCatching { file?.delete() }
            currentOutputFile = null
            _state.value = RecorderState(
                isRecording = false,
                errorMessage = "Kayıt çok kısa veya ses alınamadı. Lütfen tekrar deneyin."
            )
        }
    }

    fun consumeSavedRecording(): Pair<String, Long>? {
        val current = _state.value
        val path = current.pendingFilePath ?: return null
        val duration = current.recordedDurationMs
        currentOutputFile = null
        _state.value = RecorderState()
        return path to duration
    }

    fun discardPendingRecording(resetErrorOnly: Boolean = false) {
        if (_state.value.isRecording) {
            meterJob?.cancel()
            meterJob = null
            runCatching { mediaRecorder?.stop() }
            runCatching { mediaRecorder?.release() }
            mediaRecorder = null
        }
        val path = _state.value.pendingFilePath ?: currentOutputFile?.absolutePath
        if (!resetErrorOnly && path != null) {
            runCatching {
                val f = File(path)
                if (f.exists()) f.delete()
            }
        }
        currentOutputFile = null
        _state.value = RecorderState()
    }

    fun release() {
        discardPendingRecording(resetErrorOnly = false)
    }
}
