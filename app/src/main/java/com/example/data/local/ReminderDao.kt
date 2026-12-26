package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Transaction
    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, dueAtMillis ASC")
    fun getAllRemindersWithVoiceNote(): Flow<List<ReminderWithVoiceNote>>

    @Transaction
    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderWithVoiceNoteById(id: Long): ReminderWithVoiceNote?

    @Query("SELECT * FROM reminders WHERE isCompleted = 0")
    suspend fun getPendingReminders(): List<ReminderEntity>

    @Query("SELECT COUNT(*) FROM reminders WHERE voiceNoteId = :voiceNoteId")
    suspend fun countRemindersForVoiceNote(voiceNoteId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Query("UPDATE reminders SET dueAtMillis = :newDueAtMillis, isCompleted = 0 WHERE id = :id")
    suspend fun updateDueTime(id: Long, newDueAtMillis: Long)

    @Query("UPDATE reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)
}
