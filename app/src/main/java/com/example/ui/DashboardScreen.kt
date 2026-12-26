package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AlarmAdd
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.PlaybackState
import com.example.audio.RecorderState
import com.example.data.local.ReminderWithVoiceNote
import com.example.data.local.VoiceNoteEntity
import com.example.ui.theme.AmberSnooze
import com.example.ui.theme.AmberSnoozeContainer
import com.example.ui.theme.CoralRecord
import com.example.ui.theme.CoralRecordContainer
import com.example.ui.theme.CyanReminder
import com.example.ui.theme.CyanReminderContainer
import com.example.ui.theme.EmeraldDone
import com.example.ui.theme.EmeraldDoneContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianNavBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHighlight
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    recorderState: RecorderState,
    playbackState: PlaybackState,
    hasNotificationPermission: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onOpenRecordSheet: () -> Unit,
    onOpenReminderSheet: (Long?) -> Unit,
    onSelectFilter: (DashboardFilter) -> Unit,
    onTogglePlayVoiceNote: (VoiceNoteEntity) -> Unit,
    onOpenRenameDialog: (VoiceNoteEntity) -> Unit,
    onRequestDeleteVoiceNote: (VoiceNoteEntity) -> Unit,
    onTestRingReminder: (ReminderWithVoiceNote) -> Unit,
    onSnoozeReminder: (Long) -> Unit,
    onToggleReminderCompleted: (Long, Boolean) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePreview: () -> Unit,
    onSaveStandaloneRecording: (String) -> Unit,
    onCloseRecordSheet: () -> Unit,
    onSaveInlineRecordingForReminder: (String, (Long) -> Unit) -> Unit,
    onDiscardInlineRecording: () -> Unit,
    onCreateReminder: (Long, Long) -> Unit,
    onCloseReminderSheet: () -> Unit,
    onConfirmRename: (Long, String) -> Unit,
    onDismissRename: () -> Unit,
    onConfirmDelete: (VoiceNoteEntity) -> Unit,
    onDismissDelete: () -> Unit,
    onDismissAlertModal: () -> Unit,
    onSetAutoPlayOnAlert: (Boolean) -> Unit,
    onSetVibrateOnAlert: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onConsumeSnackbar: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    if (uiState.selectedTab != AppTab.PANO &&
        !uiState.showRecordSheet &&
        !uiState.showReminderSheet &&
        uiState.activeAlertReminder == null
    ) {
        BackHandler {
            onSelectTab(AppTab.PANO)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onConsumeSnackbar()
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        val err = playbackState.errorMessage
        if (err != null) {
            snackbarHostState.showSnackbar(err)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWideScreen = maxWidth >= 840.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    BottomNavBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = onSelectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    SideNavigationRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = onSelectTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1040.dp)
                    ) {
                        val activeRemindersCount = uiState.reminders.count { !it.reminder.isCompleted }

                        when (uiState.selectedTab) {
                            AppTab.PANO -> {
                                TopHeader(
                                    title = stringResource(R.string.dashboard_title),
                                    subtitle = "${uiState.voiceNotes.size} kayıt · $activeRemindersCount aktif hatırlatıcı",
                                    onSettingsClick = { onSelectTab(AppTab.AYARLAR) }
                                )

                                PrimaryActionButtonsRow(
                                    onOpenRecordSheet = onOpenRecordSheet,
                                    onOpenReminderSheet = { onOpenReminderSheet(null) }
                                )

                                SegmentedFilterBar(
                                    selectedFilter = uiState.filter,
                                    remindersCount = uiState.reminders.size,
                                    recordingsCount = uiState.voiceNotes.size,
                                    onSelectFilter = onSelectFilter
                                )

                                if (isWideScreen && uiState.filter == DashboardFilter.ALL) {
                                    TwoColumnBoard(
                                        uiState = uiState,
                                        playbackState = playbackState,
                                        onTogglePlayVoiceNote = onTogglePlayVoiceNote,
                                        onOpenReminderSheet = onOpenReminderSheet,
                                        onOpenRenameDialog = onOpenRenameDialog,
                                        onRequestDeleteVoiceNote = onRequestDeleteVoiceNote,
                                        onTestRingReminder = onTestRingReminder,
                                        onSnoozeReminder = onSnoozeReminder,
                                        onToggleReminderCompleted = onToggleReminderCompleted,
                                        onDeleteReminder = onDeleteReminder
                                    )
                                } else {
                                    SingleColumnBoard(
                                        uiState = uiState,
                                        playbackState = playbackState,
                                        showReminders = uiState.filter == DashboardFilter.ALL ||
                                            uiState.filter == DashboardFilter.REMINDERS,
                                        showRecordings = uiState.filter == DashboardFilter.ALL ||
                                            uiState.filter == DashboardFilter.RECORDINGS,
                                        onTogglePlayVoiceNote = onTogglePlayVoiceNote,
                                        onOpenReminderSheet = onOpenReminderSheet,
                                        onOpenRenameDialog = onOpenRenameDialog,
                                        onRequestDeleteVoiceNote = onRequestDeleteVoiceNote,
                                        onTestRingReminder = onTestRingReminder,
                                        onSnoozeReminder = onSnoozeReminder,
                                        onToggleReminderCompleted = onToggleReminderCompleted,
                                        onDeleteReminder = onDeleteReminder
                                    )
                                }
                            }

                            AppTab.KAYITLAR -> {
                                TopHeader(
                                    title = stringResource(R.string.section_recordings),
                                    subtitle = "${uiState.voiceNotes.size} ses kaydı cihazda saklı",
                                    onSettingsClick = { onSelectTab(AppTab.AYARLAR) }
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    SolidCoralActionButton(
                                        label = stringResource(R.string.btn_record_voice),
                                        onClick = onOpenRecordSheet,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("tab_record_voice_button")
                                    )
                                }

                                SingleColumnBoard(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    showReminders = false,
                                    showRecordings = true,
                                    onTogglePlayVoiceNote = onTogglePlayVoiceNote,
                                    onOpenReminderSheet = onOpenReminderSheet,
                                    onOpenRenameDialog = onOpenRenameDialog,
                                    onRequestDeleteVoiceNote = onRequestDeleteVoiceNote,
                                    onTestRingReminder = onTestRingReminder,
                                    onSnoozeReminder = onSnoozeReminder,
                                    onToggleReminderCompleted = onToggleReminderCompleted,
                                    onDeleteReminder = onDeleteReminder
                                )
                            }

                            AppTab.HATIRLATICILAR -> {
                                TopHeader(
                                    title = stringResource(R.string.section_reminders),
                                    subtitle = "$activeRemindersCount aktif · ${uiState.reminders.size} toplam hatırlatıcı",
                                    onSettingsClick = { onSelectTab(AppTab.AYARLAR) }
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    SolidCyanActionButton(
                                        label = stringResource(R.string.btn_create_reminder),
                                        onClick = { onOpenReminderSheet(null) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("tab_create_reminder_button")
                                    )
                                }

                                SingleColumnBoard(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    showReminders = true,
                                    showRecordings = false,
                                    onTogglePlayVoiceNote = onTogglePlayVoiceNote,
                                    onOpenReminderSheet = onOpenReminderSheet,
                                    onOpenRenameDialog = onOpenRenameDialog,
                                    onRequestDeleteVoiceNote = onRequestDeleteVoiceNote,
                                    onTestRingReminder = onTestRingReminder,
                                    onSnoozeReminder = onSnoozeReminder,
                                    onToggleReminderCompleted = onToggleReminderCompleted,
                                    onDeleteReminder = onDeleteReminder
                                )
                            }

                            AppTab.AYARLAR -> {
                                TopHeader(
                                    title = stringResource(R.string.nav_settings),
                                    subtitle = "Çevrimdışı uygulama ve uyarı tercihleri",
                                    onSettingsClick = null
                                )
                                SettingsTabContent(
                                    uiState = uiState,
                                    hasNotificationPermission = hasNotificationPermission,
                                    onSetAutoPlayOnAlert = onSetAutoPlayOnAlert,
                                    onSetVibrateOnAlert = onSetVibrateOnAlert,
                                    onRequestNotificationPermission = onRequestNotificationPermission
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showRecordSheet) {
        RecordVoiceSheet(
            recorderState = recorderState,
            playbackState = playbackState,
            suggestedIndex = uiState.voiceNotes.size + 1,
            onStartRecording = onStartRecording,
            onStopRecording = onStopRecording,
            onTogglePreview = onTogglePreview,
            onSave = onSaveStandaloneRecording,
            onDismiss = onCloseRecordSheet
        )
    }

    if (uiState.showReminderSheet) {
        CreateReminderSheet(
            voiceNotes = uiState.voiceNotes,
            preselectedVoiceNoteId = uiState.preselectedVoiceNoteIdForReminder,
            recorderState = recorderState,
            playbackState = playbackState,
            onPlayVoiceNote = onTogglePlayVoiceNote,
            onStartRecording = onStartRecording,
            onStopRecording = onStopRecording,
            onTogglePreview = onTogglePreview,
            onSaveInlineRecording = onSaveInlineRecordingForReminder,
            onDiscardInlineRecording = onDiscardInlineRecording,
            onCreateReminder = onCreateReminder,
            onDismiss = onCloseReminderSheet
        )
    }

    uiState.renameTarget?.let { target ->
        RenameRecordingDialog(
            voiceNote = target,
            onConfirm = { newName -> onConfirmRename(target.id, newName) },
            onDismiss = onDismissRename
        )
    }

    uiState.deleteTarget?.let { target ->
        DeleteRecordingDialog(
            target = target,
            onConfirm = { onConfirmDelete(target.voiceNote) },
            onDismiss = onDismissDelete
        )
    }

    uiState.activeAlertReminder?.let { activeItem ->
        ReminderAlertDialog(
            item = activeItem,
            playbackState = playbackState,
            onTogglePlay = onTogglePlayVoiceNote,
            onSnooze10Min = { onSnoozeReminder(activeItem.reminder.id) },
            onMarkCompleted = { onToggleReminderCompleted(activeItem.reminder.id, true) },
            onDismiss = onDismissAlertModal
        )
    }
}

@Composable
private fun TopHeader(
    title: String,
    subtitle: String,
    onSettingsClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = SlateTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onSettingsClick != null) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("header_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                    tint = SlateTextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun PrimaryActionButtonsRow(
    onOpenRecordSheet: () -> Unit,
    onOpenReminderSheet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SolidCoralActionButton(
            label = stringResource(R.string.btn_record_voice),
            onClick = onOpenRecordSheet,
            modifier = Modifier
                .weight(1f)
                .testTag("main_record_voice_button")
        )
        SolidCyanActionButton(
            label = stringResource(R.string.btn_create_reminder),
            onClick = onOpenReminderSheet,
            modifier = Modifier
                .weight(1f)
                .testTag("main_create_reminder_button")
        )
    }
}

@Composable
private fun SolidCoralActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CoralRecord,
        modifier = modifier.heightIn(min = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = ObsidianBg,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = ObsidianBg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SolidCyanActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CyanReminder,
        modifier = modifier.heightIn(min = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AlarmAdd,
                contentDescription = null,
                tint = ObsidianBg,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = ObsidianBg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SegmentedFilterBar(
    selectedFilter: DashboardFilter,
    remindersCount: Int,
    recordingsCount: Int,
    onSelectFilter: (DashboardFilter) -> Unit
) {
    val totalCount = remindersCount + recordingsCount
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SegmentedPillItem(
                label = "${stringResource(R.string.filter_all)} ($totalCount)",
                selected = selectedFilter == DashboardFilter.ALL,
                tag = "filter_all",
                onClick = { onSelectFilter(DashboardFilter.ALL) },
                modifier = Modifier.weight(0.95f)
            )
            SegmentedPillItem(
                label = "${stringResource(R.string.filter_reminders)} ($remindersCount)",
                selected = selectedFilter == DashboardFilter.REMINDERS,
                tag = "filter_reminders",
                onClick = { onSelectFilter(DashboardFilter.REMINDERS) },
                modifier = Modifier.weight(1.15f)
            )
            SegmentedPillItem(
                label = "${stringResource(R.string.filter_recordings)} ($recordingsCount)",
                selected = selectedFilter == DashboardFilter.RECORDINGS,
                tag = "filter_recordings",
                onClick = { onSelectFilter(DashboardFilter.RECORDINGS) },
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
private fun SegmentedPillItem(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) ObsidianSurfaceHighlight else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) SlateTextPrimary else SlateTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SingleColumnBoard(
    uiState: DashboardUiState,
    playbackState: PlaybackState,
    showReminders: Boolean,
    showRecordings: Boolean,
    onTogglePlayVoiceNote: (VoiceNoteEntity) -> Unit,
    onOpenReminderSheet: (Long?) -> Unit,
    onOpenRenameDialog: (VoiceNoteEntity) -> Unit,
    onRequestDeleteVoiceNote: (VoiceNoteEntity) -> Unit,
    onTestRingReminder: (ReminderWithVoiceNote) -> Unit,
    onSnoozeReminder: (Long) -> Unit,
    onToggleReminderCompleted: (Long, Boolean) -> Unit,
    onDeleteReminder: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showReminders) {
            item(key = "header_reminders") {
                SectionTitle(
                    title = stringResource(R.string.section_reminders),
                    count = uiState.reminders.size,
                    accent = CyanReminder
                )
            }
            if (uiState.reminders.isEmpty()) {
                item(key = "empty_reminders") {
                    EmptyStateCard(
                        icon = Icons.Rounded.NotificationsNone,
                        title = stringResource(R.string.empty_reminders_title),
                        description = stringResource(R.string.empty_reminders_desc),
                        accent = CyanReminder
                    )
                }
            } else {
                items(uiState.reminders, key = { "rem_${it.reminder.id}" }) { item ->
                    ReminderCard(
                        item = item,
                        nowMillis = uiState.currentTimeMillis,
                        playbackState = playbackState,
                        onPlayVoiceNote = onTogglePlayVoiceNote,
                        onTestRing = { onTestRingReminder(item) },
                        onSnooze10Min = { onSnoozeReminder(item.reminder.id) },
                        onToggleCompleted = {
                            onToggleReminderCompleted(item.reminder.id, !item.reminder.isCompleted)
                        },
                        onDelete = { onDeleteReminder(item.reminder.id) }
                    )
                }
            }
        }

        if (showReminders && showRecordings) {
            item(key = "spacer_between_sections") {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        if (showRecordings) {
            item(key = "header_recordings") {
                SectionTitle(
                    title = stringResource(R.string.section_recordings),
                    count = uiState.voiceNotes.size,
                    accent = CoralRecord
                )
            }
            if (uiState.voiceNotes.isEmpty()) {
                item(key = "empty_recordings") {
                    EmptyStateCard(
                        icon = Icons.Rounded.Mic,
                        title = stringResource(R.string.empty_recordings_title),
                        description = stringResource(R.string.empty_recordings_desc),
                        accent = CoralRecord
                    )
                }
            } else {
                itemsIndexed(uiState.voiceNotes, key = { _, note -> "note_${note.id}" }) { index, note ->
                    VoiceNoteCard(
                        voiceNote = note,
                        isPrimaryAccent = index == 0,
                        playbackState = playbackState,
                        onTogglePlay = { onTogglePlayVoiceNote(note) },
                        onScheduleReminder = { onOpenReminderSheet(note.id) },
                        onRename = { onOpenRenameDialog(note) },
                        onDelete = { onRequestDeleteVoiceNote(note) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TwoColumnBoard(
    uiState: DashboardUiState,
    playbackState: PlaybackState,
    onTogglePlayVoiceNote: (VoiceNoteEntity) -> Unit,
    onOpenReminderSheet: (Long?) -> Unit,
    onOpenRenameDialog: (VoiceNoteEntity) -> Unit,
    onRequestDeleteVoiceNote: (VoiceNoteEntity) -> Unit,
    onTestRingReminder: (ReminderWithVoiceNote) -> Unit,
    onSnoozeReminder: (Long) -> Unit,
    onToggleReminderCompleted: (Long, Boolean) -> Unit,
    onDeleteReminder: (Long) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionTitle(
                    title = stringResource(R.string.section_reminders),
                    count = uiState.reminders.size,
                    accent = CyanReminder
                )
            }
            if (uiState.reminders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.NotificationsNone,
                        title = stringResource(R.string.empty_reminders_title),
                        description = stringResource(R.string.empty_reminders_desc),
                        accent = CyanReminder
                    )
                }
            } else {
                items(uiState.reminders, key = { "rem_${it.reminder.id}" }) { item ->
                    ReminderCard(
                        item = item,
                        nowMillis = uiState.currentTimeMillis,
                        playbackState = playbackState,
                        onPlayVoiceNote = onTogglePlayVoiceNote,
                        onTestRing = { onTestRingReminder(item) },
                        onSnooze10Min = { onSnoozeReminder(item.reminder.id) },
                        onToggleCompleted = {
                            onToggleReminderCompleted(item.reminder.id, !item.reminder.isCompleted)
                        },
                        onDelete = { onDeleteReminder(item.reminder.id) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionTitle(
                    title = stringResource(R.string.section_recordings),
                    count = uiState.voiceNotes.size,
                    accent = CoralRecord
                )
            }
            if (uiState.voiceNotes.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Mic,
                        title = stringResource(R.string.empty_recordings_title),
                        description = stringResource(R.string.empty_recordings_desc),
                        accent = CoralRecord
                    )
                }
            } else {
                itemsIndexed(uiState.voiceNotes, key = { _, note -> "note_${note.id}" }) { index, note ->
                    VoiceNoteCard(
                        voiceNote = note,
                        isPrimaryAccent = index == 0,
                        playbackState = playbackState,
                        onTogglePlay = { onTogglePlayVoiceNote(note) },
                        onScheduleReminder = { onOpenReminderSheet(note.id) },
                        onRename = { onOpenRenameDialog(note) },
                        onDelete = { onRequestDeleteVoiceNote(note) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    count: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SlateTextPrimary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "($count)",
            style = MaterialTheme.typography.titleSmall,
            color = SlateTextSecondary
        )
    }
}

@Composable
private fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SlateTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextSecondary
            )
        }
    }
}

@Composable
private fun ReminderCard(
    item: ReminderWithVoiceNote,
    nowMillis: Long,
    playbackState: PlaybackState,
    onPlayVoiceNote: (VoiceNoteEntity) -> Unit,
    onTestRing: () -> Unit,
    onSnooze10Min: () -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    val reminder = item.reminder
    val voiceNote = item.voiceNote
    val isDue = !reminder.isCompleted && reminder.dueAtMillis <= nowMillis
    val isPlayingThis = voiceNote != null &&
        playbackState.isPlaying &&
        playbackState.activeVoiceNoteId == voiceNote.id

    val statusLabel = when {
        reminder.isCompleted -> stringResource(R.string.action_mark_done)
        else -> TimeFormatters.formatCountdown(reminder.dueAtMillis, nowMillis)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = if (isDue) 1.5.dp else 1.dp,
            color = if (isDue) AmberSnooze else ObsidianOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_card_${reminder.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier.testTag("reminder_done_toggle_${reminder.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    reminder.isCompleted -> EmeraldDoneContainer
                                    isDue -> AmberSnoozeContainer
                                    else -> CyanReminderContainer
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                reminder.isCompleted -> Icons.Rounded.CheckCircle
                                isDue -> Icons.Rounded.NotificationsActive
                                else -> Icons.Rounded.AlarmAdd
                            },
                            contentDescription = stringResource(R.string.action_mark_done),
                            tint = when {
                                reminder.isCompleted -> EmeraldDone
                                isDue -> AmberSnooze
                                else -> CyanReminder
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = voiceNote?.name ?: "Silinmiş Ses Kaydı",
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("reminder_voice_name_${reminder.id}")
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${TimeFormatters.formatReminderDueLabel(reminder.dueAtMillis, nowMillis)} · $statusLabel",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (isDue) AmberSnooze else SlateTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = isPlayingThis && playbackState.totalDurationMs > 0L) {
                val progress = (playbackState.currentPositionMs.toFloat() / playbackState.totalDurationMs.toFloat())
                    .coerceIn(0f, 1f)
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = CyanReminder,
                        trackColor = ObsidianSurfaceElevated
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (voiceNote != null) {
                    FilledTonalButton(
                        onClick = { onPlayVoiceNote(voiceNote) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .widthIn(min = 128.dp)
                            .testTag("reminder_listen_${reminder.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isPlayingThis) CyanReminder else CyanReminderContainer,
                            contentColor = if (isPlayingThis) ObsidianBg else CyanReminder
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPlayingThis) stringResource(R.string.action_stop) else stringResource(R.string.action_listen),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (!reminder.isCompleted) {
                    Surface(
                        onClick = onSnooze10Min,
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reminder_snooze_${reminder.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Snooze,
                                contentDescription = stringResource(R.string.action_snooze_10),
                                tint = AmberSnooze,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+10 dk",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberSnooze
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                IconButton(
                    onClick = onTestRing,
                    modifier = Modifier.testTag("reminder_test_${reminder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = stringResource(R.string.action_test_ring),
                        tint = SlateTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("reminder_delete_${reminder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = RoseDanger,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceNoteCard(
    voiceNote: VoiceNoteEntity,
    isPrimaryAccent: Boolean,
    playbackState: PlaybackState,
    onTogglePlay: () -> Unit,
    onScheduleReminder: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val isPlayingThis = playbackState.isPlaying && playbackState.activeVoiceNoteId == voiceNote.id
    val showCoralAvatar = isPlayingThis || isPrimaryAccent

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            width = if (isPlayingThis) 1.5.dp else 1.dp,
            color = if (isPlayingThis) CoralRecord else ObsidianOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_note_card_${voiceNote.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isPlayingThis -> CoralRecord
                                showCoralAvatar -> CoralRecordContainer
                                else -> ObsidianSurfaceElevated
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = when {
                            isPlayingThis -> ObsidianBg
                            showCoralAvatar -> CoralRecord
                            else -> SlateTextSecondary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = voiceNote.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("voice_note_name_${voiceNote.id}")
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${TimeFormatters.formatDuration(voiceNote.durationMs)} · ${TimeFormatters.formatDateTimeShort(voiceNote.createdAtMillis)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        fontFamily = JetBrainsMonoFontFamily,
                        color = SlateTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = isPlayingThis && playbackState.totalDurationMs > 0L) {
                val progress = (playbackState.currentPositionMs.toFloat() / playbackState.totalDurationMs.toFloat())
                    .coerceIn(0f, 1f)
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = CoralRecord,
                        trackColor = ObsidianSurfaceElevated
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 128.dp)
                        .testTag("voice_note_play_${voiceNote.id}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isPlayingThis) CoralRecord else CoralRecordContainer,
                        contentColor = if (isPlayingThis) ObsidianBg else CoralRecord
                    )
                ) {
                    Icon(
                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingThis) stringResource(R.string.action_stop) else stringResource(R.string.action_listen),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onScheduleReminder,
                    modifier = Modifier.testTag("voice_note_remind_${voiceNote.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AlarmAdd,
                        contentDescription = stringResource(R.string.btn_create_reminder),
                        tint = CyanReminder,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onRename,
                    modifier = Modifier.testTag("voice_note_rename_${voiceNote.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.action_rename),
                        tint = SlateTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("voice_note_delete_${voiceNote.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = RoseDanger,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Column {
        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.7f), thickness = 1.dp)
        NavigationBar(
            containerColor = ObsidianNavBg,
            tonalElevation = 0.dp
        ) {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = CoralRecord,
                selectedTextColor = CoralRecord,
                indicatorColor = Color.Transparent,
                unselectedIconColor = SlateTextSecondary,
                unselectedTextColor = SlateTextSecondary
            )

            NavigationBarItem(
                selected = selectedTab == AppTab.PANO,
                onClick = { onSelectTab(AppTab.PANO) },
                icon = { Icon(Icons.Rounded.Assignment, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_board), maxLines = 1) },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_pano")
            )
            NavigationBarItem(
                selected = selectedTab == AppTab.KAYITLAR,
                onClick = { onSelectTab(AppTab.KAYITLAR) },
                icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_recordings), maxLines = 1) },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_kayitlar")
            )
            NavigationBarItem(
                selected = selectedTab == AppTab.HATIRLATICILAR,
                onClick = { onSelectTab(AppTab.HATIRLATICILAR) },
                icon = { Icon(Icons.Rounded.AlarmAdd, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_reminders), maxLines = 1) },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_hatirlaticilar")
            )
            NavigationBarItem(
                selected = selectedTab == AppTab.AYARLAR,
                onClick = { onSelectTab(AppTab.AYARLAR) },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_settings), maxLines = 1) },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_ayarlar")
            )
        }
    }
}

@Composable
private fun SideNavigationRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = ObsidianNavBg
    ) {
        val railColors = NavigationRailItemDefaults.colors(
            selectedIconColor = CoralRecord,
            selectedTextColor = CoralRecord,
            indicatorColor = CoralRecordContainer,
            unselectedIconColor = SlateTextSecondary,
            unselectedTextColor = SlateTextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))
        NavigationRailItem(
            selected = selectedTab == AppTab.PANO,
            onClick = { onSelectTab(AppTab.PANO) },
            icon = { Icon(Icons.Rounded.Assignment, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_board)) },
            colors = railColors
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.KAYITLAR,
            onClick = { onSelectTab(AppTab.KAYITLAR) },
            icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_recordings)) },
            colors = railColors
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.HATIRLATICILAR,
            onClick = { onSelectTab(AppTab.HATIRLATICILAR) },
            icon = { Icon(Icons.Rounded.AlarmAdd, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_reminders)) },
            colors = railColors
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.AYARLAR,
            onClick = { onSelectTab(AppTab.AYARLAR) },
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = railColors
        )
    }
}

@Composable
private fun SettingsTabContent(
    uiState: DashboardUiState,
    hasNotificationPermission: Boolean,
    onSetAutoPlayOnAlert: (Boolean) -> Unit,
    onSetVibrateOnAlert: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(EmeraldDoneContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = EmeraldDone,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.offline_badge),
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldDone
                            )
                            Text(
                                text = "İnternet gerektirmez · Reklamsız · Sesler cihazda saklanır",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Uyarı Davranışı",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanReminder
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = SlateTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hatırlatma vaktinde otomatik çal",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "Uyarı kartı açıldığında ses kaydını hemen başlatır",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                        Switch(
                            checked = uiState.autoPlayOnAlert,
                            onCheckedChange = onSetAutoPlayOnAlert,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = CyanReminder
                            ),
                            modifier = Modifier.testTag("settings_autoplay_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = ObsidianOutline)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = SlateTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Uyarı titreşimi",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "Hatırlatıcı tetiklendiğinde kısa titreşim verir",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                        Switch(
                            checked = uiState.vibrateOnAlert,
                            onCheckedChange = onSetVibrateOnAlert,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = CyanReminder
                            ),
                            modifier = Modifier.testTag("settings_vibrate_switch")
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = CoralRecord,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Yerel Depolama",
                            style = MaterialTheme.typography.titleSmall,
                            color = SlateTextPrimary
                        )
                        Text(
                            text = "${uiState.voiceNotes.size} ses kaydı · ${formatBytes(uiState.totalAudioBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = SlateTextSecondary
                        )
                    }
                }
            }
        }

        if (!hasNotificationPermission) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, AmberSnooze.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Arka Plan Bildirim İzni",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberSnooze
                            )
                            Text(
                                text = "Uygulama kapalıyken bildirim görmek için izin verin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.heightIn(min = 48.dp),
                            border = BorderStroke(1.dp, AmberSnooze)
                        ) {
                            Text("İzin Ver", color = AmberSnooze)
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb < 1024.0) {
        String.format(Locale("tr", "TR"), "%.1f KB", kb)
    } else {
        String.format(Locale("tr", "TR"), "%.2f MB", kb / 1024.0)
    }
}
