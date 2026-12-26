package com.example.data

import com.example.data.local.ReminderDao
import com.example.data.local.ReminderEntity
import com.example.data.local.ReminderWithVoiceNote
import com.example.data.local.VoiceNoteDao
import com.example.data.local.VoiceNoteEntity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VoiceReminderRepository(
    private val voiceNoteDao: VoiceNoteDao,
    private val reminderDao: ReminderDao
) {
    val allVoiceNotes: Flow<List<VoiceNoteEntity>> = voiceNoteDao.getAllVoiceNotes()
    val allReminders: Flow<List<ReminderWithVoiceNote>> = reminderDao.getAllRemindersWithVoiceNote()

    suspend fun saveVoiceNote(name: String, filePath: String, durationMs: Long): Long {
        val cleanName = name.trim().ifEmpty { "Sesli Not" }
        return voiceNoteDao.insertVoiceNote(
            VoiceNoteEntity(
                name = cleanName,
                filePath = filePath,
                durationMs = durationMs
            )
        )
    }

    suspend fun renameVoiceNote(id: Long, newName: String) {
        val cleanName = newName.trim()
        if (cleanName.isNotEmpty()) {
            voiceNoteDao.renameVoiceNote(id, cleanName)
        }
    }

    suspend fun countLinkedReminders(voiceNoteId: Long): Int {
        return reminderDao.countRemindersForVoiceNote(voiceNoteId)
    }

    suspend fun deleteVoiceNote(voiceNote: VoiceNoteEntity) {
        voiceNoteDao.deleteVoiceNoteById(voiceNote.id)
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(voiceNote.filePath)
                if (file.exists()) file.delete()
            }
        }
    }

    suspend fun getVoiceNoteById(id: Long): VoiceNoteEntity? {
        return voiceNoteDao.getVoiceNoteById(id)
    }

    suspend fun createReminder(voiceNoteId: Long, dueAtMillis: Long): Long {
        return reminderDao.insertReminder(
            ReminderEntity(
                voiceNoteId = voiceNoteId,
                dueAtMillis = dueAtMillis,
                isCompleted = false
            )
        )
    }

    suspend fun snoozeReminder(id: Long, newDueAtMillis: Long) {
        reminderDao.updateDueTime(id, newDueAtMillis)
    }

    suspend fun setReminderCompleted(id: Long, completed: Boolean) {
        reminderDao.setCompleted(id, completed)
    }

    suspend fun deleteReminder(id: Long) {
        reminderDao.deleteReminderById(id)
    }

    suspend fun getReminderWithVoiceNoteById(id: Long): ReminderWithVoiceNote? {
        return reminderDao.getReminderWithVoiceNoteById(id)
    }

    suspend fun getPendingReminders(): List<ReminderEntity> {
        return reminderDao.getPendingReminders()
    }
}
