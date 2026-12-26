package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.ReminderNotificationHelper
import com.example.alarm.ReminderScheduler
import com.example.audio.AudioPlayerManager
import com.example.audio.AudioRecorderManager
import com.example.audio.PlaybackState
import com.example.audio.RecorderState
import com.example.data.VoiceReminderRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ReminderWithVoiceNote
import com.example.data.local.VoiceNoteEntity
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab {
    PANO,
    KAYITLAR,
    HATIRLATICILAR,
    AYARLAR
}

enum class DashboardFilter {
    ALL,
    REMINDERS,
    RECORDINGS
}

data class DeleteConfirmTarget(
    val voiceNote: VoiceNoteEntity,
    val linkedReminderCount: Int
)

private data class LocalControlsState(
    val selectedTab: AppTab = AppTab.PANO,
    val filter: DashboardFilter = DashboardFilter.ALL,
    val showRecordSheet: Boolean = false,
    val showReminderSheet: Boolean = false,
    val preselectedVoiceNoteIdForReminder: Long? = null,
    val renameTarget: VoiceNoteEntity? = null,
    val deleteTarget: DeleteConfirmTarget? = null,
    val activeAlertReminder: ReminderWithVoiceNote? = null,
    val snackbarMessage: String? = null,
    val autoPlayOnAlert: Boolean = true,
    val vibrateOnAlert: Boolean = true
)

data class DashboardUiState(
    val voiceNotes: List<VoiceNoteEntity> = emptyList(),
    val reminders: List<ReminderWithVoiceNote> = emptyList(),
    val selectedTab: AppTab = AppTab.PANO,
    val filter: DashboardFilter = DashboardFilter.ALL,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val showRecordSheet: Boolean = false,
    val showReminderSheet: Boolean = false,
    val preselectedVoiceNoteIdForReminder: Long? = null,
    val renameTarget: VoiceNoteEntity? = null,
    val deleteTarget: DeleteConfirmTarget? = null,
    val activeAlertReminder: ReminderWithVoiceNote? = null,
    val snackbarMessage: String? = null,
    val autoPlayOnAlert: Boolean = true,
    val vibrateOnAlert: Boolean = true,
    val totalAudioBytes: Long = 0L
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val prefs = appContext.getSharedPreferences("sesli_not_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getInstance(appContext)
    private val repository = VoiceReminderRepository(
        voiceNoteDao = database.voiceNoteDao(),
        reminderDao = database.reminderDao()
    )

    val recorderManager = AudioRecorderManager(appContext)
    val playerManager = AudioPlayerManager()

    val recorderState: StateFlow<RecorderState> = recorderManager.state
    val playbackState: StateFlow<PlaybackState> = playerManager.state

    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    private val _controls = MutableStateFlow(
        LocalControlsState(
            autoPlayOnAlert = prefs.getBoolean(KEY_AUTO_PLAY, true),
            vibrateOnAlert = prefs.getBoolean(KEY_VIBRATE, true)
        )
    )

    private val silencedReminderUntil = mutableMapOf<Long, Long>()

    private val voiceNotesFlow = repository.allVoiceNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    private val remindersFlow = repository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    val uiState: StateFlow<DashboardUiState> = combine(
        voiceNotesFlow,
        remindersFlow,
        _currentTimeMillis,
        _controls
    ) { notes, reminders, now, controls ->
        val totalBytes = notes.sumOf { note ->
            val file = File(note.filePath)
            if (file.exists()) file.length() else 0L
        }
        DashboardUiState(
            voiceNotes = notes,
            reminders = reminders,
            selectedTab = controls.selectedTab,
            filter = controls.filter,
            currentTimeMillis = now,
            showRecordSheet = controls.showRecordSheet,
            showReminderSheet = controls.showReminderSheet,
            preselectedVoiceNoteIdForReminder = controls.preselectedVoiceNoteIdForReminder,
            renameTarget = controls.renameTarget,
            deleteTarget = controls.deleteTarget,
            activeAlertReminder = controls.activeAlertReminder,
            snackbarMessage = controls.snackbarMessage,
            autoPlayOnAlert = controls.autoPlayOnAlert,
            vibrateOnAlert = controls.vibrateOnAlert,
            totalAudioBytes = totalBytes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DashboardUiState()
    )

    init {
        ReminderNotificationHelper.ensureChannel(appContext)
        rescheduleAllPendingAlarms()
        startDueReminderWatcher()
    }

    private fun rescheduleAllPendingAlarms() {
        viewModelScope.launch {
            val pending = repository.getPendingReminders()
            pending.forEach { reminder ->
                if (reminder.dueAtMillis > System.currentTimeMillis()) {
                    ReminderScheduler.schedule(appContext, reminder.id, reminder.dueAtMillis)
                }
            }
        }
    }

    private fun startDueReminderWatcher() {
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _currentTimeMillis.value = now

                if (_controls.value.activeAlertReminder == null && !recorderState.value.isRecording) {
                    val dueItem = remindersFlow.value.firstOrNull { item ->
                        val r = item.reminder
                        val silencedUntil = silencedReminderUntil[r.id] ?: 0L
                        !r.isCompleted && r.dueAtMillis <= now && now >= silencedUntil
                    }
                    if (dueItem != null) {
                        triggerReminderAlert(dueItem, fromUserTest = false)
                    }
                }
                delay(1_000L)
            }
        }
    }

    fun setSelectedTab(tab: AppTab) {
        _controls.update { it.copy(selectedTab = tab) }
    }

    fun setFilter(filter: DashboardFilter) {
        _controls.update { it.copy(filter = filter) }
    }

    fun setAutoPlayOnAlert(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_PLAY, enabled).apply()
        _controls.update { it.copy(autoPlayOnAlert = enabled) }
    }

    fun setVibrateOnAlert(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATE, enabled).apply()
        _controls.update { it.copy(vibrateOnAlert = enabled) }
    }

    fun openRecordSheet() {
        playerManager.stop()
        _controls.update { it.copy(showRecordSheet = true) }
    }

    fun closeRecordSheet() {
        recorderManager.discardPendingRecording()
        playerManager.stop()
        _controls.update { it.copy(showRecordSheet = false) }
    }

    fun openReminderSheet(preselectedVoiceNoteId: Long? = null) {
        playerManager.stop()
        _controls.update {
            it.copy(
                preselectedVoiceNoteIdForReminder = preselectedVoiceNoteId,
                showReminderSheet = true
            )
        }
    }

    fun closeReminderSheet() {
        recorderManager.discardPendingRecording()
        playerManager.stop()
        _controls.update {
            it.copy(
                showReminderSheet = false,
                preselectedVoiceNoteIdForReminder = null
            )
        }
    }

    fun startRecording() {
        playerManager.stop()
        recorderManager.startRecording()
    }

    fun stopRecording() {
        recorderManager.stopRecording()
    }

    fun togglePreviewPlayback() {
        val path = recorderState.value.pendingFilePath ?: return
        playerManager.togglePlay(filePath = path, voiceNoteId = null)
    }

    fun saveStandaloneRecording(name: String) {
        val recorded = recorderManager.consumeSavedRecording() ?: return
        playerManager.stop()
        viewModelScope.launch {
            val defaultName = name.trim().ifEmpty {
                "Sesli Not #${voiceNotesFlow.value.size + 1}"
            }
            repository.saveVoiceNote(
                name = defaultName,
                filePath = recorded.first,
                durationMs = recorded.second
            )
            _controls.update {
                it.copy(
                    showRecordSheet = false,
                    snackbarMessage = "\"$defaultName\" kaydedildi"
                )
            }
        }
    }

    fun saveInlineRecordingForReminder(name: String, onSaved: (Long) -> Unit) {
        val recorded = recorderManager.consumeSavedRecording() ?: return
        playerManager.stop()
        viewModelScope.launch {
            val defaultName = name.trim().ifEmpty {
                "Sesli Not #${voiceNotesFlow.value.size + 1}"
            }
            val newId = repository.saveVoiceNote(
                name = defaultName,
                filePath = recorded.first,
                durationMs = recorded.second
            )
            _controls.update { it.copy(preselectedVoiceNoteIdForReminder = newId) }
            onSaved(newId)
        }
    }

    fun createReminder(voiceNoteId: Long, dueAtMillis: Long) {
        viewModelScope.launch {
            val note = repository.getVoiceNoteById(voiceNoteId)
            val id = repository.createReminder(voiceNoteId = voiceNoteId, dueAtMillis = dueAtMillis)
            silencedReminderUntil.remove(id)
            ReminderScheduler.schedule(appContext, id, dueAtMillis)
            val noteName = note?.name ?: "Sesli Not"
            _controls.update {
                it.copy(
                    showReminderSheet = false,
                    preselectedVoiceNoteIdForReminder = null,
                    snackbarMessage = "\"$noteName\" için hatırlatıcı kuruldu"
                )
            }
        }
    }

    fun togglePlayVoiceNote(voiceNote: VoiceNoteEntity) {
        playerManager.togglePlay(filePath = voiceNote.filePath, voiceNoteId = voiceNote.id)
    }

    fun openRenameDialog(voiceNote: VoiceNoteEntity) {
        _controls.update { it.copy(renameTarget = voiceNote) }
    }

    fun dismissRenameDialog() {
        _controls.update { it.copy(renameTarget = null) }
    }

    fun confirmRename(voiceNoteId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.renameVoiceNote(voiceNoteId, trimmed)
            _controls.update { current ->
                val updatedAlert = current.activeAlertReminder?.let { active ->
                    if (active.voiceNote?.id == voiceNoteId) {
                        active.copy(voiceNote = active.voiceNote.copy(name = trimmed))
                    } else {
                        active
                    }
                }
                current.copy(
                    renameTarget = null,
                    activeAlertReminder = updatedAlert,
                    snackbarMessage = "Kayıt adı \"$trimmed\" olarak güncellendi"
                )
            }
        }
    }

    fun requestDeleteVoiceNote(voiceNote: VoiceNoteEntity) {
        viewModelScope.launch {
            val count = repository.countLinkedReminders(voiceNote.id)
            _controls.update {
                it.copy(
                    deleteTarget = DeleteConfirmTarget(
                        voiceNote = voiceNote,
                        linkedReminderCount = count
                    )
                )
            }
        }
    }

    fun dismissDeleteDialog() {
        _controls.update { it.copy(deleteTarget = null) }
    }

    fun confirmDeleteVoiceNote(voiceNote: VoiceNoteEntity) {
        viewModelScope.launch {
            if (playbackState.value.activeVoiceNoteId == voiceNote.id) {
                playerManager.stop()
            }
            val linkedReminders = remindersFlow.value.filter { it.reminder.voiceNoteId == voiceNote.id }
            linkedReminders.forEach {
                ReminderScheduler.cancel(appContext, it.reminder.id)
                ReminderNotificationHelper.cancelNotification(appContext, it.reminder.id)
            }
            repository.deleteVoiceNote(voiceNote)
            _controls.update {
                it.copy(
                    deleteTarget = null,
                    snackbarMessage = "\"${voiceNote.name}\" silindi"
                )
            }
        }
    }

    fun testRingReminder(item: ReminderWithVoiceNote) {
        triggerReminderAlert(item, fromUserTest = true)
    }

    fun openReminderFromNotification(reminderId: Long) {
        if (reminderId <= 0L) return
        viewModelScope.launch {
            val item = repository.getReminderWithVoiceNoteById(reminderId) ?: return@launch
            triggerReminderAlert(item, fromUserTest = false)
        }
    }

    private fun triggerReminderAlert(item: ReminderWithVoiceNote, fromUserTest: Boolean) {
        _controls.update { it.copy(activeAlertReminder = item) }
        if (!fromUserTest && _controls.value.vibrateOnAlert) {
            vibrateBriefly()
        }
        if (fromUserTest || _controls.value.autoPlayOnAlert) {
            item.voiceNote?.let { note ->
                playerManager.play(filePath = note.filePath, voiceNoteId = note.id)
            }
        }
    }

    fun snoozeReminderTenMinutes(reminderId: Long) {
        val newDue = System.currentTimeMillis() + 10 * 60_000L
        viewModelScope.launch {
            val wasActive = _controls.value.activeAlertReminder?.reminder?.id == reminderId
            if (wasActive) {
                playerManager.stop()
            }
            silencedReminderUntil.remove(reminderId)
            repository.snoozeReminder(reminderId, newDue)
            ReminderNotificationHelper.cancelNotification(appContext, reminderId)
            ReminderScheduler.schedule(appContext, reminderId, newDue)
            _controls.update {
                it.copy(
                    activeAlertReminder = if (wasActive) null else it.activeAlertReminder,
                    snackbarMessage = "Hatırlatıcı 10 dakika ertelendi"
                )
            }
        }
    }

    fun markReminderCompleted(reminderId: Long, completed: Boolean = true) {
        viewModelScope.launch {
            val wasActive = _controls.value.activeAlertReminder?.reminder?.id == reminderId
            if (wasActive) {
                playerManager.stop()
            }
            silencedReminderUntil.remove(reminderId)
            repository.setReminderCompleted(reminderId, completed)
            ReminderNotificationHelper.cancelNotification(appContext, reminderId)
            if (completed) {
                ReminderScheduler.cancel(appContext, reminderId)
            } else {
                val item = repository.getReminderWithVoiceNoteById(reminderId)
                if (item != null && item.reminder.dueAtMillis > System.currentTimeMillis()) {
                    ReminderScheduler.schedule(appContext, reminderId, item.reminder.dueAtMillis)
                }
            }
            if (wasActive) {
                _controls.update { it.copy(activeAlertReminder = null) }
            }
        }
    }

    fun dismissActiveAlertModal() {
        val active = _controls.value.activeAlertReminder ?: return
        silencedReminderUntil[active.reminder.id] = System.currentTimeMillis() + 60_000L
        playerManager.stop()
        _controls.update { it.copy(activeAlertReminder = null) }
    }

    fun deleteReminder(reminderId: Long) {
        viewModelScope.launch {
            val wasActive = _controls.value.activeAlertReminder?.reminder?.id == reminderId
            if (wasActive) {
                playerManager.stop()
            }
            ReminderScheduler.cancel(appContext, reminderId)
            ReminderNotificationHelper.cancelNotification(appContext, reminderId)
            repository.deleteReminder(reminderId)
            _controls.update {
                it.copy(
                    activeAlertReminder = if (wasActive) null else it.activeAlertReminder,
                    snackbarMessage = "Hatırlatıcı silindi"
                )
            }
        }
    }

    fun consumeSnackbar() {
        _controls.update { it.copy(snackbarMessage = null) }
    }

    private fun vibrateBriefly() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(320L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(320L, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(320L)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        recorderManager.release()
        playerManager.stop()
    }

    companion object {
        private const val KEY_AUTO_PLAY = "pref_auto_play_on_alert"
        private const val KEY_VIBRATE = "pref_vibrate_on_alert"
    }
}
