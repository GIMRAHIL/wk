package com.rahil.workoutroutine.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.rahil.workoutroutine.data.OneRepMaxes
import com.rahil.workoutroutine.data.RestItem
import com.rahil.workoutroutine.data.SessionItem
import com.rahil.workoutroutine.data.SessionPlanner
import com.rahil.workoutroutine.data.WorkoutDay
import com.rahil.workoutroutine.data.WorkoutSetItem
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    day: WorkoutDay,
    oneRepMaxes: OneRepMaxes,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    val context = LocalContext.current
    val sessionItems = remember(day, oneRepMaxes) {
        SessionPlanner.buildSession(day = day, maxes = oneRepMaxes, includeWarmUp = true)
    }

    if (sessionItems.isEmpty()) {
        onFinish()
        return
    }

    var currentIndex by rememberSaveable(day.id) { mutableStateOf(0) }
    var timerRemainingSeconds by rememberSaveable(day.id) { mutableStateOf(0) }
    var timerRunning by rememberSaveable(day.id) { mutableStateOf(false) }
    var activeTimerItemId by rememberSaveable(day.id) { mutableStateOf<String?>(null) }

    fun moveNext() {
        if (currentIndex < sessionItems.lastIndex) {
            currentIndex += 1
        } else {
            onFinish()
        }
    }

    val currentItem = sessionItems.getOrNull(currentIndex)
    if (currentItem == null) {
        onFinish()
        return
    }
    val nextExercise = sessionItems.drop(currentIndex + 1).firstOrNull { it is WorkoutSetItem } as? WorkoutSetItem

    LaunchedEffect(currentItem.id) {
        activeTimerItemId = null
        timerRunning = false
        timerRemainingSeconds = currentItem.timerSeconds ?: 0

        if (currentItem is RestItem) {
            activeTimerItemId = currentItem.id
            timerRunning = true
        }
    }

    LaunchedEffect(timerRunning, timerRemainingSeconds, activeTimerItemId, currentItem.id) {
        if (timerRunning && timerRemainingSeconds > 0) {
            delay(1000)
            timerRemainingSeconds -= 1
        } else if (timerRunning && timerRemainingSeconds == 0 && activeTimerItemId == currentItem.id) {
            timerRunning = false
            vibrate(context)
            moveNext()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(day.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ProgressCard(
                    currentIndex = currentIndex,
                    totalItems = sessionItems.size,
                    subtitle = day.subtitle,
                )
            }

            item {
                when (currentItem) {
                    is WorkoutSetItem -> WorkoutBlockCard(
                        item = currentItem,
                        timerText = if (currentItem.timerSeconds != null) formatDuration(timerRemainingSeconds) else null,
                    )
                    is RestItem -> RestBlockCard(
                        item = currentItem,
                        timerText = formatDuration(timerRemainingSeconds),
                    )
                }
            }

            if (nextExercise != null) {
                item {
                    NextExerciseCard(item = nextExercise)
                }
            }

            item {
                ControlPanel(
                    currentItem = currentItem,
                    timerRunning = timerRunning,
                    onPrimaryAction = {
                        when (currentItem) {
                            is RestItem -> {
                                timerRunning = !timerRunning
                                activeTimerItemId = currentItem.id
                            }
                            is WorkoutSetItem -> {
                                if (currentItem.timerSeconds != null) {
                                    if (activeTimerItemId != currentItem.id) {
                                        timerRemainingSeconds = currentItem.timerSeconds
                                        activeTimerItemId = currentItem.id
                                    }
                                    timerRunning = !timerRunning
                                } else {
                                    moveNext()
                                }
                            }
                        }
                    },
                    onSecondaryAction = {
                        timerRunning = false
                        moveNext()
                    },
                )
            }

            if (day.notes != null) {
                item {
                    NoteCard(day.notes)
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(
    currentIndex: Int,
    totalItems: Int,
    subtitle: String,
) {
    val progress = ((currentIndex + 1).toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Session progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "Block ${currentIndex + 1} of $totalItems",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun WorkoutBlockCard(
    item: WorkoutSetItem,
    timerText: String?,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (item.isWarmUp) item.category else item.category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = item.exerciseName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = buildDescriptor(item),
                style = MaterialTheme.typography.titleMedium,
            )
            InfoLine(label = "Prescription", value = item.prescription)
            if (item.intensity != null) {
                InfoLine(label = "Intensity", value = item.intensity)
            }
            if (item.loadHint != null) {
                InfoLine(label = "Load", value = item.loadHint)
            }
            if (item.restText != null) {
                InfoLine(label = "Rest", value = item.restText)
            }
            if (item.note != null) {
                InfoLine(label = "Note", value = item.note)
            }
            if (timerText != null) {
                TimerPanel(
                    label = if (item.isWarmUp) "Warm-up timer" else "Work timer",
                    timeText = timerText,
                )
            }
        }
    }
}

@Composable
private fun RestBlockCard(
    item: RestItem,
    timerText: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            if (item.subtitle != null) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            TimerPanel(
                label = "Countdown",
                timeText = timerText,
            )
        }
    }
}

@Composable
private fun NextExerciseCard(item: WorkoutSetItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Next exercise",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = item.exerciseName,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = buildDescriptor(item),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = item.prescription,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ControlPanel(
    currentItem: SessionItem,
    timerRunning: Boolean,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
) {
    val primaryLabel = when (currentItem) {
        is RestItem -> if (timerRunning) "Pause rest" else "Resume rest"
        is WorkoutSetItem -> if (currentItem.timerSeconds != null) {
            if (timerRunning) "Pause timer" else "Start timer"
        } else {
            "Mark set done"
        }
    }

    val secondaryLabel = when (currentItem) {
        is RestItem -> "Skip rest"
        is WorkoutSetItem -> if (currentItem.timerSeconds != null) "Finish now" else "Skip forward"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onSecondaryAction,
            modifier = Modifier.weight(1f),
        ) {
            Text(secondaryLabel)
        }
        Button(
            onClick = onPrimaryAction,
            modifier = Modifier.weight(1f),
        ) {
            Text(primaryLabel)
        }
    }
}

@Composable
private fun NoteCard(note: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Session note",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = note,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun TimerPanel(
    label: String,
    timeText: String,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun buildDescriptor(item: WorkoutSetItem): String {
    return when {
        item.roundNumber != null && item.totalRounds != null -> {
            "Round ${item.roundNumber} of ${item.totalRounds}"
        }
        item.totalSets > 1 -> {
            "Set ${item.setNumber} of ${item.totalSets}"
        }
        else -> "Single block"
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

private fun vibrate(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    vibrator ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(
            VibrationEffect.createOneShot(
                200,
                VibrationEffect.DEFAULT_AMPLITUDE,
            ),
        )
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(200)
    }
}
