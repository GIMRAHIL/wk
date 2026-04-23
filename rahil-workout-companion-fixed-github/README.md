# Rahil Workout Companion (Android)

This Android Studio project turns your uploaded workout plan into a gym-friendly session app.

## What is already built in
- Your full 5-day program plus the warm-up block from the spreadsheet.
- Your saved 1RM values:
  - Back squat: 88 kg
  - Lat pulldown: 77 kg
  - Bench press: 77 kg
  - RDL: 88 kg
- Auto-calculated working loads for the lifts in your plan that have both:
  - a %1RM prescription, and
  - a matching saved 1RM

That means the app will automatically calculate loads for:
- Barbell Bench Press
- Lat Pulldown (Overhand)
- Back Squat

The app keeps the screen awake during training, shows the current block prominently, shows the next exercise clearly, and runs the programmed rest timers automatically.

## How the workout flow works
- Warm-up is inserted before every session.
- Rep-based sets are advanced with a tap on `Mark set done`.
- Timed warm-up and circuit blocks can run a countdown timer.
- Rest blocks auto-start and auto-advance when the countdown finishes.
- Day 3 is built as a 3-round circuit with 4-minute round breaks.

## Open and run
1. Open this folder in Android Studio.
2. Let Gradle sync.
3. If Android Studio asks to use its embedded Gradle or generate wrapper files, allow it.
4. Run the `app` configuration on your Android phone.

## Notes
- Some exercises in the spreadsheet use RPE, `Light`, `Machine`, or `%1RM` without a matching 1RM you supplied. Those remain displayed exactly as written, without an auto-calculated load.
- The RDL 1RM is saved in the settings screen for future use, even though your current sheet does not include a direct `%1RM` RDL exercise.


## GitHub build
Upload the entire folder contents, including the .github folder, to a GitHub repository and run the Build Android APK workflow from the Actions tab.
