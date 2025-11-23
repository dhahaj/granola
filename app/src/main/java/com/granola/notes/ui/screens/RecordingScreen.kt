package com.granola.notes.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.granola.notes.util.TimeUtils
import com.granola.notes.viewmodel.RecordingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun RecordingScreen(
    viewModel: RecordingViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isRecording by viewModel.isRecording.collectAsState()
    val isPaused by viewModel.isPaused.collectAsState()
    val duration by viewModel.recordingDuration.collectAsState()
    val meetingTitle by viewModel.meetingTitle.collectAsState()
    val currentNote by viewModel.currentNote.collectAsState()

    val audioPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        null
    }

    LaunchedEffect(Unit) {
        viewModel.bindService(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.unbindService(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Meeting") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (!audioPermission.status.isGranted) {
            PermissionRequestView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                permissionName = "Audio Recording",
                rationale = if (audioPermission.status.shouldShowRationale) {
                    "Audio recording permission is required to record meetings"
                } else null,
                onRequestPermission = { audioPermission.launchPermissionRequest() }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title input
                if (!isRecording) {
                    OutlinedTextField(
                        value = meetingTitle,
                        onValueChange = viewModel::setMeetingTitle,
                        label = { Text("Meeting Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                } else {
                    Text(
                        text = meetingTitle.ifBlank { "Untitled Meeting" },
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Recording visualization and timer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    RecordingIndicator(isRecording = isRecording && !isPaused)

                    Text(
                        text = TimeUtils.formatDuration(duration),
                        style = MaterialTheme.typography.displayLarge
                    )

                    if (isPaused) {
                        Text(
                            text = "PAUSED",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Notes section
                if (isRecording) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Quick Note",
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedTextField(
                            value = currentNote,
                            onValueChange = viewModel::setCurrentNote,
                            placeholder = { Text("Take a note...") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Button(
                            onClick = viewModel::addNote,
                            enabled = currentNote.isNotBlank(),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Note")
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Control buttons
                RecordingControls(
                    isRecording = isRecording,
                    isPaused = isPaused,
                    onStart = {
                        notificationPermission?.launchPermissionRequest()
                        viewModel.startRecording(context)
                    },
                    onPause = { viewModel.pauseRecording(context) },
                    onResume = { viewModel.resumeRecording(context) },
                    onStop = {
                        viewModel.stopRecording(context)
                        onNavigateBack()
                    }
                )
            }
        }
    }
}

@Composable
fun RecordingIndicator(isRecording: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "recording")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(if (isRecording) scale else 1f)
            .background(
                color = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.Mic,
            contentDescription = "Microphone",
            modifier = Modifier.size(60.dp),
            tint = if (isRecording) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RecordingControls(
    isRecording: Boolean,
    isPaused: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isRecording) {
            Button(
                onClick = onStart,
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Default.FiberManualRecord,
                    contentDescription = "Start Recording",
                    modifier = Modifier.size(40.dp)
                )
            }
        } else {
            // Pause/Resume button
            FilledTonalButton(
                onClick = if (isPaused) onResume else onPause,
                modifier = Modifier.size(64.dp),
                shape = CircleShape
            ) {
                Icon(
                    if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause"
                )
            }

            // Stop button
            Button(
                onClick = onStop,
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    Icons.Default.Stop,
                    contentDescription = "Stop Recording",
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun PermissionRequestView(
    modifier: Modifier = Modifier,
    permissionName: String,
    rationale: String?,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Mic,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "$permissionName Permission Required",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = rationale ?: "This permission is required for the app to function properly",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRequestPermission) {
            Text("Grant Permission")
        }
    }
}
