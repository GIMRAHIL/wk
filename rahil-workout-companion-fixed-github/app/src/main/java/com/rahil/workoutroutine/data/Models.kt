package com.rahil.workoutroutine.data

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class LiftKey {
    BACK_SQUAT,
    BENCH_PRESS,
    LAT_PULLDOWN,
    RDL,
}

data class OneRepMaxes(
    val backSquatKg: Double = 88.0,
    val latPulldownKg: Double = 77.0,
    val benchPressKg: Double = 77.0,
    val rdlKg: Double = 88.0,
) {
    fun get(liftKey: LiftKey): Double = when (liftKey) {
        LiftKey.BACK_SQUAT -> backSquatKg
        LiftKey.BENCH_PRESS -> benchPressKg
        LiftKey.LAT_PULLDOWN -> latPulldownKg
        LiftKey.RDL -> rdlKg
    }
}

data class WarmUpStep(
    val id: String,
    val section: String,
    val name: String,
    val prescription: String,
    val workSeconds: Int? = null,
    val note: String? = null,
)

data class Exercise(
    val code: String,
    val name: String,
    val prescription: String,
    val intensity: String,
    val restSeconds: Int?,
    val workSeconds: Int? = null,
    val liftKey: LiftKey? = null,
    val percentRange: ClosedFloatingPointRange<Double>? = null,
    val note: String? = null,
)

enum class DayKind {
    STANDARD,
    CIRCUIT,
}

data class WorkoutDay(
    val id: String,
    val title: String,
    val subtitle: String,
    val kind: DayKind = DayKind.STANDARD,
    val exercises: List<Exercise>,
    val rounds: Int = 1,
    val roundRestSeconds: Int? = null,
    val notes: String? = null,
)

sealed interface SessionItem {
    val id: String
    val timerSeconds: Int?
}

data class WorkoutSetItem(
    override val id: String,
    val category: String,
    val exerciseName: String,
    val prescription: String,
    val intensity: String?,
    val restText: String?,
    val loadHint: String?,
    val setNumber: Int,
    val totalSets: Int,
    val roundNumber: Int? = null,
    val totalRounds: Int? = null,
    val note: String? = null,
    val isWarmUp: Boolean = false,
    override val timerSeconds: Int? = null,
) : SessionItem

data class RestItem(
    override val id: String,
    val title: String,
    val subtitle: String?,
    override val timerSeconds: Int,
) : SessionItem

fun extractSetCount(prescription: String): Int {
    val match = Regex("""^(\d+)\s*[x×]""").find(prescription.trim())
    return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
}

fun formatRest(restSeconds: Int?): String? = when {
    restSeconds == null -> null
    restSeconds <= 0 -> "No rest"
    restSeconds >= 60 && restSeconds % 60 == 0 -> "${restSeconds / 60} min rest"
    else -> "$restSeconds sec rest"
}

private fun roundToNearestIncrement(value: Double, increment: Double = 2.5): Double {
    return (value / increment).roundToInt() * increment
}

private fun formatRoundedLoad(value: Double): String {
    val rounded = roundToNearestIncrement(value)
    return if (rounded % 1.0 == 0.0) {
        "${rounded.toInt()} kg"
    } else {
        String.format(Locale.US, "%.1f kg", rounded)
    }
}

fun calculateLoadHint(exercise: Exercise, maxes: OneRepMaxes): String? {
    val liftKey = exercise.liftKey ?: return null
    val percentRange = exercise.percentRange ?: return null
    val oneRepMax = maxes.get(liftKey)
    val low = oneRepMax * (percentRange.start / 100.0)
    val high = oneRepMax * (percentRange.endInclusive / 100.0)

    return if (abs(percentRange.start - percentRange.endInclusive) < 0.01) {
        "Suggested load: ${formatRoundedLoad(low)}"
    } else {
        "Suggested load: ${formatRoundedLoad(low)} - ${formatRoundedLoad(high)}"
    }
}

object SessionPlanner {
    fun buildSession(
        day: WorkoutDay,
        maxes: OneRepMaxes,
        includeWarmUp: Boolean = true,
    ): List<SessionItem> {
        val items = mutableListOf<SessionItem>()

        if (includeWarmUp) {
            WorkoutRepository.warmUp.forEach { step ->
                items += WorkoutSetItem(
                    id = "warm-${step.id}",
                    category = step.section,
                    exerciseName = step.name,
                    prescription = step.prescription,
                    intensity = null,
                    restText = null,
                    loadHint = null,
                    setNumber = 1,
                    totalSets = 1,
                    note = step.note,
                    isWarmUp = true,
                    timerSeconds = step.workSeconds,
                )
            }
        }

        when (day.kind) {
            DayKind.STANDARD -> {
                day.exercises.forEachIndexed { exerciseIndex, exercise ->
                    val totalSets = extractSetCount(exercise.prescription)
                    for (setNumber in 1..totalSets) {
                        items += WorkoutSetItem(
                            id = "${day.id}-${exercise.code.lowercase()}-set-$setNumber",
                            category = day.title,
                            exerciseName = exercise.name,
                            prescription = exercise.prescription,
                            intensity = exercise.intensity,
                            restText = formatRest(exercise.restSeconds),
                            loadHint = calculateLoadHint(exercise, maxes),
                            setNumber = setNumber,
                            totalSets = totalSets,
                            note = exercise.note,
                            timerSeconds = exercise.workSeconds,
                        )

                        val isLastOverall =
                            exerciseIndex == day.exercises.lastIndex && setNumber == totalSets

                        if (!isLastOverall) {
                            val rest = exercise.restSeconds ?: 0
                            if (rest > 0) {
                                val nextLabel = if (setNumber < totalSets) {
                                    "${exercise.name} - set ${setNumber + 1} of $totalSets"
                                } else {
                                    val nextExercise = day.exercises.getOrNull(exerciseIndex + 1)
                                    nextExercise?.let {
                                        "${it.name} - set 1 of ${extractSetCount(it.prescription)}"
                                    } ?: "Next exercise"
                                }

                                items += RestItem(
                                    id = "${day.id}-${exercise.code.lowercase()}-rest-$setNumber",
                                    title = "Rest",
                                    subtitle = "Up next: $nextLabel",
                                    timerSeconds = rest,
                                )
                            }
                        }
                    }
                }
            }

            DayKind.CIRCUIT -> {
                val rounds = day.rounds.coerceAtLeast(1)
                for (round in 1..rounds) {
                    day.exercises.forEach { exercise ->
                        items += WorkoutSetItem(
                            id = "${day.id}-round-$round-${exercise.code.lowercase()}",
                            category = day.title,
                            exerciseName = exercise.name,
                            prescription = exercise.prescription,
                            intensity = exercise.intensity,
                            restText = "No rest between stations",
                            loadHint = calculateLoadHint(exercise, maxes),
                            setNumber = 1,
                            totalSets = 1,
                            roundNumber = round,
                            totalRounds = rounds,
                            note = exercise.note,
                            timerSeconds = exercise.workSeconds,
                        )
                    }

                    val roundBreak = day.roundRestSeconds ?: 0
                    if (round < rounds && roundBreak > 0) {
                        items += RestItem(
                            id = "${day.id}-round-$round-break",
                            title = "Round break",
                            subtitle = "Recover before round ${round + 1} of $rounds",
                            timerSeconds = roundBreak,
                        )
                    }
                }
            }
        }

        return items
    }
}
