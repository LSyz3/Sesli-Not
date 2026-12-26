package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHighlight
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordVoiceSheet(
    recorderState: RecorderState,
    playbackState: PlaybackState,
    suggestedIndex: Int,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePreview: () -> Unit,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recordingName by rememberSaveable { mutableStateOf("Sesli Not #$suggestedIndex") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = SlateTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.btn_record_voice),
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateTextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_record_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        tint = SlateTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            RecorderControlBlock(
                recorderState = recorderState,
                playbackState = playbackState,
                onStartRecording = onStartRecording,
                onStopRecording = onStopRecording,
                onTogglePreview = onTogglePreview
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = recordingName,
                onValueChange = { recordingName = it },
                label = { Text(stringResource(R.string.recording_name_label)) },
                placeholder = { Text(stringResource(R.string.recording_name_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recording_name_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CoralRecord,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedLabelColor = CoralRecord,
                    unfocusedLabelColor = SlateTextSecondary,
                    focusedTextColor = SlateTextPrimary,
                    unfocusedTextColor = SlateTextPrimary,
                    cursorColor = CoralRecord
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("cancel_record_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = SlateTextSecondary
                    )
                }

                val canSave = !recorderState.isRecording && recorderState.pendingFilePath != null
                Button(
                    onClick = { onSave(recordingName) },
                    enabled = canSave,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(54.dp)
                        .testTag("save_record_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralRecord,
                        contentColor = Color.White,
                        disabledContainerColor = ObsidianSurfaceHighlight,
                        disabledContentColor = SlateTextSecondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun RecorderControlBlock(
    recorderState: RecorderState,
    playbackState: PlaybackState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePreview: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "record_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianSurfaceElevated)
            .border(1.dp, ObsidianOutline, RoundedCornerShape(22.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = TimeFormatters.formatDuration(
                if (recorderState.isRecording) recorderState.elapsedMs else recorderState.recordedDurationMs
            ),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = if (recorderState.isRecording) CoralRecord else SlateTextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = when {
                recorderState.isRecording -> stringResource(R.string.recording_in_progress)
                recorderState.pendingFilePath != null -> stringResource(R.string.recording_done_hint)
                else -> stringResource(R.string.recording_ready_hint)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = SlateTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Real-time amplitude waveform bars
        WaveformMeter(
            amplitudes = recorderState.amplitudes,
            isActive = recorderState.isRecording
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(contentAlignment = Alignment.Center) {
            if (recorderState.isRecording) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(CoralRecord.copy(alpha = 0.22f))
                )
            }
            Surface(
                onClick = {
                    if (recorderState.isRecording) onStopRecording() else onStartRecording()
                },
                shape = CircleShape,
                color = if (recorderState.isRecording) CoralRecord else CoralRecordContainer,
                border = BorderStroke(2.dp, CoralRecord),
                modifier = Modifier
                    .size(82.dp)
                    .testTag("record_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (recorderState.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (recorderState.isRecording) {
                            stringResource(R.string.recording_stop)
                        } else {
                            stringResource(R.string.recording_start)
                        },
                        tint = if (recorderState.isRecording) Color.White else CoralRecord,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (recorderState.isRecording) {
                stringResource(R.string.recording_stop)
            } else {
                stringResource(R.string.recording_start)
            },
            style = MaterialTheme.typography.titleSmall,
            color = CoralRecord
        )

        AnimatedVisibility(visible = recorderState.pendingFilePath != null && !recorderState.isRecording) {
            val isPreviewPlaying = playbackState.isPlaying &&
                playbackState.activeFilePath == recorderState.pendingFilePath
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onTogglePreview,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("preview_recording_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyanReminder)
                ) {
                    Icon(
                        imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = CyanReminder,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPreviewPlaying) "Önizlemeyi Durdur" else "Kaydı Önizle",
                        color = CyanReminder,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        recorderState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = RoseDanger,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WaveformMeter(
    amplitudes: List<Float>,
    isActive: Boolean
) {
    val displayBars = remember(amplitudes) {
        if (amplitudes.isEmpty()) List(28) { 0.14f }
        else (List((28 - amplitudes.size).coerceAtLeast(0)) { 0.12f } + amplitudes).takeLast(28)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        displayBars.forEach { level ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((level.coerceIn(0.1f, 1f) * 34f).dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isActive) CoralRecord else ObsidianOutline)
            )
        }
    }
}

private enum class ReminderTimePreset {
    IN_15_MIN,
    IN_1_HOUR,
    EVENING_20,
    TOMORROW_08,
    CUSTOM
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateReminderSheet(
    voiceNotes: List<VoiceNoteEntity>,
    preselectedVoiceNoteId: Long?,
    recorderState: RecorderState,
    playbackState: PlaybackState,
    onPlayVoiceNote: (VoiceNoteEntity) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePreview: () -> Unit,
    onSaveInlineRecording: (String, (Long) -> Unit) -> Unit,
    onDiscardInlineRecording: () -> Unit,
    onCreateReminder: (voiceNoteId: Long, dueAtMillis: Long) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedVoiceNoteId by rememberSaveable(preselectedVoiceNoteId, voiceNotes.size) {
        mutableStateOf(preselectedVoiceNoteId ?: voiceNotes.firstOrNull()?.id)
    }
    LaunchedEffect(preselectedVoiceNoteId) {
        if (preselectedVoiceNoteId != null) {
            selectedVoiceNoteId = preselectedVoiceNoteId
        }
    }

    var isRecordingInline by rememberSaveable { mutableStateOf(voiceNotes.isEmpty()) }
    var inlineName by rememberSaveable { mutableStateOf("Sesli Not #${voiceNotes.size + 1}") }

    var selectedPreset by rememberSaveable { mutableStateOf(ReminderTimePreset.IN_15_MIN) }
    var customDueMillis by rememberSaveable {
        mutableLongStateOf(TimeFormatters.computeInMinutes(30))
    }
    var showCustomTimePicker by remember { mutableStateOf(false) }

    val computedDueMillis = remember(selectedPreset, customDueMillis) {
        when (selectedPreset) {
            ReminderTimePreset.IN_15_MIN -> TimeFormatters.computeInMinutes(15)
            ReminderTimePreset.IN_1_HOUR -> TimeFormatters.computeInMinutes(60)
            ReminderTimePreset.EVENING_20 -> TimeFormatters.computeTodayOrTomorrowAt(20, 0)
            ReminderTimePreset.TOMORROW_08 -> TimeFormatters.computeTomorrowAt(8, 0)
            ReminderTimePreset.CUSTOM -> customDueMillis
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = SlateTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.btn_create_reminder),
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateTextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_reminder_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        tint = SlateTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.reminder_select_voice),
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanReminder
                )
                TextButton(
                    onClick = {
                        if (isRecordingInline) {
                            onDiscardInlineRecording()
                            isRecordingInline = false
                        } else {
                            isRecordingInline = true
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_inline_record_button")
                ) {
                    Icon(
                        imageVector = if (isRecordingInline) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = CoralRecord,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecordingInline && voiceNotes.isNotEmpty()) {
                            "Kayıtlardan Seç"
                        } else {
                            stringResource(R.string.reminder_record_new)
                        },
                        color = CoralRecord
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isRecordingInline) {
                RecorderControlBlock(
                    recorderState = recorderState,
                    playbackState = playbackState,
                    onStartRecording = onStartRecording,
                    onStopRecording = onStopRecording,
                    onTogglePreview = onTogglePreview
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = inlineName,
                    onValueChange = { inlineName = it },
                    label = { Text(stringResource(R.string.recording_name_label)) },
                    placeholder = { Text(stringResource(R.string.recording_name_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inline_recording_name_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CoralRecord,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedLabelColor = CoralRecord,
                        unfocusedLabelColor = SlateTextSecondary,
                        focusedTextColor = SlateTextPrimary,
                        unfocusedTextColor = SlateTextPrimary
                    )
                )
                AnimatedVisibility(visible = !recorderState.isRecording && recorderState.pendingFilePath != null) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSaveInlineRecording(inlineName) { newId ->
                                    selectedVoiceNoteId = newId
                                    isRecordingInline = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_inline_recording_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoralRecord,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bu Ses Kaydını Kullan")
                        }
                    }
                }
            } else if (voiceNotes.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_recordings_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    voiceNotes.forEach { note ->
                        val isSelected = note.id == selectedVoiceNoteId
                        val isPlayingThis = playbackState.isPlaying && playbackState.activeVoiceNoteId == note.id
                        Surface(
                            onClick = { selectedVoiceNoteId = note.id },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) CyanReminderContainer else ObsidianSurfaceElevated,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CyanReminder else ObsidianOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_voice_note_${note.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (isSelected) CyanReminder else SlateTextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SlateTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${TimeFormatters.formatDuration(note.durationMs)} · ${TimeFormatters.formatDateTimeShort(note.createdAtMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onPlayVoiceNote(note) },
                                    modifier = Modifier.testTag("sheet_play_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.action_listen),
                                        tint = CyanReminder
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = ObsidianOutline)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.reminder_select_time),
                style = MaterialTheme.typography.titleMedium,
                color = CyanReminder
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip(
                    label = stringResource(R.string.preset_15_min),
                    selected = selectedPreset == ReminderTimePreset.IN_15_MIN,
                    tag = "preset_15m",
                    onClick = { selectedPreset = ReminderTimePreset.IN_15_MIN }
                )
                PresetChip(
                    label = stringResource(R.string.preset_1_hour),
                    selected = selectedPreset == ReminderTimePreset.IN_1_HOUR,
                    tag = "preset_1h",
                    onClick = { selectedPreset = ReminderTimePreset.IN_1_HOUR }
                )
                PresetChip(
                    label = stringResource(R.string.preset_evening_20),
                    selected = selectedPreset == ReminderTimePreset.EVENING_20,
                    tag = "preset_20h",
                    onClick = { selectedPreset = ReminderTimePreset.EVENING_20 }
                )
                PresetChip(
                    label = stringResource(R.string.preset_tomorrow_08),
                    selected = selectedPreset == ReminderTimePreset.TOMORROW_08,
                    tag = "preset_08h",
                    onClick = { selectedPreset = ReminderTimePreset.TOMORROW_08 }
                )
                PresetChip(
                    label = stringResource(R.string.preset_custom_time),
                    selected = selectedPreset == ReminderTimePreset.CUSTOM,
                    tag = "preset_custom",
                    onClick = { showCustomTimePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = CyanReminder,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${TimeFormatters.formatReminderDueLabel(computedDueMillis)} · ${TimeFormatters.formatCountdown(computedDueMillis)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = SlateTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val readyVoiceId = selectedVoiceNoteId
            val canSaveInlineDirectly = isRecordingInline &&
                !recorderState.isRecording &&
                recorderState.pendingFilePath != null

            Button(
                onClick = {
                    if (canSaveInlineDirectly) {
                        onSaveInlineRecording(inlineName) { newId ->
                            onCreateReminder(newId, computedDueMillis)
                        }
                    } else if (readyVoiceId != null && !isRecordingInline) {
                        onCreateReminder(readyVoiceId, computedDueMillis)
                    }
                },
                enabled = canSaveInlineDirectly || (readyVoiceId != null && !isRecordingInline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_reminder_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanReminder,
                    contentColor = ObsidianBg,
                    disabledContainerColor = ObsidianSurfaceHighlight,
                    disabledContentColor = SlateTextSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hatırlatıcıyı Kaydet",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showCustomTimePicker) {
        CustomTimePickerDialog(
            onConfirm = { millis ->
                customDueMillis = millis
                selectedPreset = ReminderTimePreset.CUSTOM
                showCustomTimePicker = false
            },
            onDismiss = { showCustomTimePicker = false }
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = ObsidianSurfaceElevated,
            labelColor = SlateTextPrimary,
            selectedContainerColor = CyanReminderContainer,
            selectedLabelColor = CyanReminder
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ObsidianOutline,
            selectedBorderColor = CyanReminder
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTimePickerDialog(
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val now = remember { Calendar.getInstance() }
    val timePickerState = rememberTimePickerState(
        initialHour = now.get(Calendar.HOUR_OF_DAY),
        initialMinute = (now.get(Calendar.MINUTE) + 5) % 60,
        is24Hour = true
    )
    var isTomorrow by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = SlateTextPrimary,
        textContentColor = SlateTextPrimary,
        title = {
            Text(
                text = stringResource(R.string.preset_custom_time),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isTomorrow,
                        onClick = { isTomorrow = false },
                        label = { Text("Bugün") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = isTomorrow,
                        onClick = { isTomorrow = true },
                        label = { Text("Yarın") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = ObsidianSurfaceElevated,
                        selectorColor = CyanReminder,
                        containerColor = ObsidianSurface,
                        timeSelectorSelectedContainerColor = CyanReminderContainer,
                        timeSelectorUnselectedContainerColor = ObsidianSurfaceElevated,
                        timeSelectorSelectedContentColor = CyanReminder,
                        timeSelectorUnselectedContentColor = SlateTextPrimary,
                        clockDialSelectedContentColor = ObsidianBg,
                        clockDialUnselectedContentColor = SlateTextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val millis = TimeFormatters.computeCustomTime(
                        hour = timePickerState.hour,
                        minute = timePickerState.minute,
                        isTomorrow = isTomorrow
                    )
                    onConfirm(millis)
                },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanReminder,
                    contentColor = ObsidianBg
                )
            ) {
                Text("Seç")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_cancel), color = SlateTextSecondary)
            }
        }
    )
}

@Composable
fun RenameRecordingDialog(
    voiceNote: VoiceNoteEntity,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameText by remember(voiceNote.id) { mutableStateOf(voiceNote.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = SlateTextPrimary,
        title = { Text(stringResource(R.string.action_rename)) },
        text = {
            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                label = { Text(stringResource(R.string.recording_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanReminder,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedLabelColor = CyanReminder,
                    focusedTextColor = SlateTextPrimary,
                    unfocusedTextColor = SlateTextPrimary
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameText) },
                enabled = nameText.trim().isNotEmpty(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_rename_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanReminder,
                    contentColor = ObsidianBg
                )
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_cancel), color = SlateTextSecondary)
            }
        }
    )
}

@Composable
fun DeleteRecordingDialog(
    target: DeleteConfirmTarget,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = SlateTextPrimary,
        title = { Text("Ses Kaydını Sil") },
        text = {
            val warning = if (target.linkedReminderCount > 0) {
                "\"${target.voiceNote.name}\" kaydı ve buna bağlı ${target.linkedReminderCount} hatırlatıcı kalıcı olarak silinecek."
            } else {
                "\"${target.voiceNote.name}\" ses kaydı cihazdan kalıcı olarak silinecek."
            }
            Text(text = warning, color = SlateTextSecondary)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseDanger,
                    contentColor = ObsidianBg
                )
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_cancel), color = SlateTextSecondary)
            }
        }
    )
}

@Composable
fun ReminderAlertDialog(
    item: ReminderWithVoiceNote,
    playbackState: PlaybackState,
    onTogglePlay: (VoiceNoteEntity) -> Unit,
    onSnooze10Min: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val voiceNote = item.voiceNote
    val isPlayingThis = voiceNote != null &&
        playbackState.isPlaying &&
        playbackState.activeVoiceNoteId == voiceNote.id
    val progress = if (isPlayingThis && playbackState.totalDurationMs > 0L) {
        (playbackState.currentPositionMs.toFloat() / playbackState.totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val pulseTransition = rememberInfiniteTransition(label = "alert_pulse")
    val iconScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alert_icon_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("reminder_alert_modal"),
            shape = RoundedCornerShape(28.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.5.dp, AmberSnooze.copy(alpha = 0.7f)),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AmberSnoozeContainer.copy(alpha = 0.45f),
                                ObsidianSurface
                            )
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberSnoozeContainer,
                        border = BorderStroke(1.dp, AmberSnooze.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = AmberSnooze,
                                modifier = Modifier
                                    .size(18.dp)
                                    .scale(iconScale)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.reminder_alert_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberSnooze
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_alert_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = SlateTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = voiceNote?.name ?: "Sesli Hatırlatıcı",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SlateTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("alert_modal_recording_name")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = SlateTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = TimeFormatters.formatReminderDueLabel(item.reminder.dueAtMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateTextSecondary
                    )
                    if (voiceNote != null) {
                        Text(
                            text = " · ${TimeFormatters.formatDuration(voiceNote.durationMs)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = SlateTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (voiceNote != null) {
                    Surface(
                        onClick = { onTogglePlay(voiceNote) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isPlayingThis) CoralRecordContainer else CyanReminderContainer,
                        border = BorderStroke(
                            1.5.dp,
                            if (isPlayingThis) CoralRecord else CyanReminder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_modal_play_button")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isPlayingThis) CoralRecord else CyanReminder,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isPlayingThis) {
                                        stringResource(R.string.reminder_playing_now)
                                    } else {
                                        stringResource(R.string.reminder_tap_to_play)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isPlayingThis) CoralRecord else CyanReminder
                                )
                            }
                            if (isPlayingThis) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = CoralRecord,
                                    trackColor = ObsidianBg
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onSnooze10Min,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("alert_modal_snooze_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, AmberSnooze),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AmberSnooze
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_snooze_10),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onMarkCompleted,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("alert_modal_done_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldDone,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_mark_done),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
