package com.rahil.workoutroutine.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rahil.workoutroutine.data.DayKind
import com.rahil.workoutroutine.data.OneRepMaxes
import com.rahil.workoutroutine.data.WorkoutDay
import com.rahil.workoutroutine.data.extractSetCount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    days: List<WorkoutDay>,
    oneRepMaxes: OneRepMaxes,
    onEditOneRepMaxes: () -> Unit,
    onStartWorkout: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rahil Workout Companion") },
                actions = {
                    TextButton(onClick = onEditOneRepMaxes) {
                        Text("Edit 1RM")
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
                HeroCard()
            }

            item {
                OneRepMaxCard(oneRepMaxes = oneRepMaxes)
            }

            items(days) { day ->
                WorkoutDayCard(
                    day = day,
                    onStart = { onStartWorkout(day.id) },
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Built for use in the gym",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Warm-up is included before every session, the screen stays awake, the next exercise is always shown, and rest timers auto-start whenever a rest block begins.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Your workout plan is loaded",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "5 training days + warm-up, rest timers, and automatic load suggestions for your programmed %1RM lifts.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("Bench auto-load") })
                AssistChip(onClick = {}, label = { Text("Squat auto-load") })
            }
        }
    }
}

@Composable
private fun OneRepMaxCard(oneRepMaxes: OneRepMaxes) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Saved 1RM values",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Back Squat",
                    value = "${oneRepMaxes.backSquatKg.toInt()} kg",
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Bench Press",
                    value = "${oneRepMaxes.benchPressKg.toInt()} kg",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Lat Pulldown",
                    value = "${oneRepMaxes.latPulldownKg.toInt()} kg",
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "RDL",
                    value = "${oneRepMaxes.rdlKg.toInt()} kg",
                )
            }

            Text(
                text = "The current program directly uses bench press, lat pulldown, and back squat for %1RM load calculations.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun WorkoutDayCard(
    day: WorkoutDay,
    onStart: () -> Unit,
) {
    val summary = if (day.kind == DayKind.CIRCUIT) {
        "${day.exercises.size} stations • ${day.rounds} rounds • ${day.roundRestSeconds?.div(60)} min round break"
    } else {
        val workSets = day.exercises.sumOf { extractSetCount(it.prescription) }
        "${day.exercises.size} exercises • $workSets work sets"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = day.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = day.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.labelLarge,
            )
            FilledTonalButton(onClick = onStart) {
                Text("Start session")
            }
        }
    }
}
