package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = VoiceNoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["voiceNoteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["voiceNoteId"])]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val voiceNoteId: Long,
    val dueAtMillis: Long,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ReminderWithVoiceNote(
    @Embedded val reminder: ReminderEntity,
    @Relation(
        parentColumn = "voiceNoteId",
        entityColumn = "id"
    )
    val voiceNote: VoiceNoteEntity?
)
