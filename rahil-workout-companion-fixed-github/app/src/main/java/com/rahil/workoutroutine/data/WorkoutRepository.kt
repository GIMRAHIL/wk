package com.rahil.workoutroutine.data

object WorkoutRepository {
    val warmUp = listOf(
        WarmUpStep(
            id = "raise-1",
            section = "Warm-up • RAISE",
            name = "Treadmill Walk or Light Jog",
            prescription = "2 min",
            workSeconds = 120,
        ),
        WarmUpStep(
            id = "raise-2",
            section = "Warm-up • RAISE",
            name = "High Knees",
            prescription = "30 sec",
            workSeconds = 30,
        ),
        WarmUpStep(
            id = "raise-3",
            section = "Warm-up • RAISE",
            name = "Arm & Hip Circles",
            prescription = "30 sec",
            workSeconds = 30,
        ),
        WarmUpStep(
            id = "activate",
            section = "Warm-up • ACTIVATE",
            name = "Inchworms to Scapula Push-Ups",
            prescription = "1×6",
        ),
        WarmUpStep(
            id = "mobilise",
            section = "Warm-up • MOBILISE",
            name = "Cat Camel + Quadruped Thoracic Rotations",
            prescription = "1×10",
        ),
        WarmUpStep(
            id = "potentiate",
            section = "Warm-up • POTENTIATE",
            name = "Mountain Climbers",
            prescription = "1×20",
        ),
    )

    val days = listOf(
        WorkoutDay(
            id = "day1",
            title = "Day 1 • Push",
            subtitle = "Chest, shoulders, triceps",
            exercises = listOf(
                Exercise("A", "Barbell Bench Press", "4×6-8", "70-75% 1RM", 90, liftKey = LiftKey.BENCH_PRESS, percentRange = 70.0..75.0),
                Exercise("B", "Incline DB Press", "3×10-12", "RPE 7", 75),
                Exercise("C", "Cable Chest Fly (Low-to-High)", "3×12", "RPE 6", 60),
                Exercise("D", "Seated DB Shoulder Press", "4×8-10", "70% 1RM", 90),
                Exercise("E", "DB Lateral Raise", "3×12-15", "Light", 60),
                Exercise("F", "Cable Lateral Raise", "3×15", "Light", 60),
                Exercise("G", "Tricep Rope Pushdown", "3×12", "RPE 6-7", 60),
                Exercise("H", "Overhead DB Tricep Extension", "3×10-12", "RPE 6", 60),
            ),
        ),
        WorkoutDay(
            id = "day2",
            title = "Day 2 • Pull + Abs",
            subtitle = "Back, biceps, core",
            exercises = listOf(
                Exercise("A", "Barbell Bent-Over Row", "4×6-8", "70-75% 1RM", 90),
                Exercise("B", "Lat Pulldown (Overhand)", "4×10", "70% 1RM", 75, liftKey = LiftKey.LAT_PULLDOWN, percentRange = 70.0..70.0),
                Exercise("C", "Seated Cable Row", "3×12", "RPE 7", 75),
                Exercise("D", "Single-Arm DB Row", "3×10 Each", "RPE 7", 60),
                Exercise("E", "Face Pull", "3×15", "Light", 60),
                Exercise("F", "EZ Bar Curl", "4×10-12", "RPE 7", 60),
                Exercise("G", "Hammer Curl", "3×12", "RPE 6", 60),
                Exercise("H", "Hanging Knee Raise", "3×15", "Bodyweight", 60),
                Exercise("I", "Ab Wheel Rollout", "3×10", "Bodyweight", 60),
            ),
        ),
        WorkoutDay(
            id = "day3",
            title = "Day 3 • Legs Circuit",
            subtitle = "3 rounds, 75% lower body / 25% upper body",
            kind = DayKind.CIRCUIT,
            rounds = 3,
            roundRestSeconds = 240,
            notes = "Complete all 8 stations, then take 4 minutes of rest before the next round.",
            exercises = listOf(
                Exercise("A", "Goblet Squat", "20 sec", "DB", null, workSeconds = 20),
                Exercise("B", "Romanian Deadlift (DB)", "20 sec", "DB", null, workSeconds = 20),
                Exercise("C", "Walking Lunge", "20 sec", "BW / DB", null, workSeconds = 20),
                Exercise("D", "Glute Bridge", "20 sec", "Bodyweight", null, workSeconds = 20),
                Exercise("E", "Step-Ups", "20 sec", "BW / DB", null, workSeconds = 20),
                Exercise("F", "Lying Leg Curl", "20 sec", "Machine", null, workSeconds = 20),
                Exercise("G", "Push-Up to Scapula Push-Up", "20 sec", "Bodyweight", null, workSeconds = 20),
                Exercise(
                    "H",
                    "Inverted Row / Band Pull-Apart",
                    "30-45 sec",
                    "BW / Band",
                    null,
                    workSeconds = 30,
                    note = "Extend this station to 45 seconds if needed.",
                ),
            ),
        ),
        WorkoutDay(
            id = "day4",
            title = "Day 4 • Upper Full Body",
            subtitle = "Chest, back, shoulders, arms (2nd hit)",
            exercises = listOf(
                Exercise("A", "Incline Smith Machine / DB Press", "4×8-10", "70% 1RM", 90),
                Exercise("B", "Cable Chest Fly", "3×12-15", "RPE 6", 60),
                Exercise("C", "Pull-Up / Assisted Pull-Up", "4×6-8", "BW / Assisted", 90),
                Exercise("D", "Chest-Supported DB Row", "3×12", "RPE 7", 75),
                Exercise("E", "Arnold Press", "3×10-12", "RPE 7", 75),
                Exercise("F", "Cable Lateral Raise", "3×15", "Light", 60),
                Exercise("G", "Incline DB Curl", "3×12", "RPE 6-7", 60),
                Exercise("H", "Close-Grip Bench Press", "3×10", "RPE 7", 75),
                Exercise("I", "Pallof Press", "3×10 Each", "Light", 60),
            ),
        ),
        WorkoutDay(
            id = "day5",
            title = "Day 5 • Lower + Core",
            subtitle = "Quads, hamstrings, glutes, calves",
            exercises = listOf(
                Exercise("A", "Back Squat", "4×6-8", "70-75% 1RM", 90, liftKey = LiftKey.BACK_SQUAT, percentRange = 70.0..75.0),
                Exercise("B", "Bulgarian Split Squat (DB)", "3×10 Each", "RPE 7", 90),
                Exercise("C", "Leg Press", "3×12-15", "RPE 7", 75),
                Exercise("D", "Stiff-Leg Deadlift (DB)", "4×8-10", "RPE 7-8", 90),
                Exercise("E", "Seated Leg Curl", "3×12", "Machine", 75),
                Exercise("F", "Hip Thrust (Barbell / DB)", "4×10-12", "RPE 7", 75),
                Exercise("G", "Standing Calf Raise", "4×15", "BW / Machine", 60),
                Exercise("H", "Side Plank", "3×30 sec Each", "Bodyweight", 60, workSeconds = 30),
                Exercise("I", "Russian Twist", "3×20 Total", "BW / Light", 60),
            ),
        ),
    )

    fun getDay(id: String): WorkoutDay = days.first { it.id == id }
}
