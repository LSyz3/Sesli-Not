package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.ReminderNotificationHelper
import com.example.ui.DashboardScreen
import com.example.ui.MainViewModel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianNavBg
import com.example.ui.theme.SesliNotTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBg.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianNavBg.toArgb())
        )

        handleReminderIntent(intent)

        setContent {
            SesliNotTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val recorderState by viewModel.recorderState.collectAsStateWithLifecycle()
                val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

                var hasNotificationPermission by remember {
                    mutableStateOf(checkNotificationPermission())
                }

                val audioPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        viewModel.startRecording()
                    } else {
                        Toast.makeText(
                            this,
                            getString(R.string.mic_permission_required),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotificationPermission = granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                }

                fun requestMicAndStartRecording() {
                    val hasMicPermission = ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasMicPermission) {
                        viewModel.startRecording()
                    } else {
                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                fun requestNotificationPermissionIfNeeded() {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = checkNotificationPermission()
                        hasNotificationPermission = granted
                        if (!granted) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                DashboardScreen(
                    uiState = uiState,
                    recorderState = recorderState,
                    playbackState = playbackState,
                    hasNotificationPermission = hasNotificationPermission,
                    onSelectTab = viewModel::setSelectedTab,
                    onOpenRecordSheet = { viewModel.openRecordSheet() },
                    onOpenReminderSheet = { preselectedId ->
                        requestNotificationPermissionIfNeeded()
                        viewModel.openReminderSheet(preselectedId)
                    },
                    onSelectFilter = viewModel::setFilter,
                    onTogglePlayVoiceNote = viewModel::togglePlayVoiceNote,
                    onOpenRenameDialog = viewModel::openRenameDialog,
                    onRequestDeleteVoiceNote = viewModel::requestDeleteVoiceNote,
                    onTestRingReminder = viewModel::testRingReminder,
                    onSnoozeReminder = viewModel::snoozeReminderTenMinutes,
                    onToggleReminderCompleted = viewModel::markReminderCompleted,
                    onDeleteReminder = viewModel::deleteReminder,
                    onStartRecording = { requestMicAndStartRecording() },
                    onStopRecording = viewModel::stopRecording,
                    onTogglePreview = viewModel::togglePreviewPlayback,
                    onSaveStandaloneRecording = viewModel::saveStandaloneRecording,
                    onCloseRecordSheet = viewModel::closeRecordSheet,
                    onSaveInlineRecordingForReminder = viewModel::saveInlineRecordingForReminder,
                    onDiscardInlineRecording = { viewModel.recorderManager.discardPendingRecording() },
                    onCreateReminder = viewModel::createReminder,
                    onCloseReminderSheet = viewModel::closeReminderSheet,
                    onConfirmRename = viewModel::confirmRename,
                    onDismissRename = viewModel::dismissRenameDialog,
                    onConfirmDelete = viewModel::confirmDeleteVoiceNote,
                    onDismissDelete = viewModel::dismissDeleteDialog,
                    onDismissAlertModal = viewModel::dismissActiveAlertModal,
                    onSetAutoPlayOnAlert = viewModel::setAutoPlayOnAlert,
                    onSetVibrateOnAlert = viewModel::setVibrateOnAlert,
                    onRequestNotificationPermission = { requestNotificationPermissionIfNeeded() },
                    onConsumeSnackbar = viewModel::consumeSnackbar
                )
            }
        }
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReminderIntent(intent)
    }

    private fun handleReminderIntent(intent: Intent?) {
        val reminderId = intent?.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L) ?: -1L
        if (reminderId > 0L) {
            viewModel.openReminderFromNotification(reminderId)
        }
    }
}
