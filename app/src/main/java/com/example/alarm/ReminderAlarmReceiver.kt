package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context.applicationContext)
                val item = db.reminderDao().getReminderWithVoiceNoteById(reminderId)
                if (item != null && !item.reminder.isCompleted) {
                    val voiceName = item.voiceNote?.name ?: "Sesli Hatırlatıcı"
                    ReminderNotificationHelper.showReminderNotification(
                        context = context.applicationContext,
                        reminderId = reminderId,
                        voiceNoteName = voiceName
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
