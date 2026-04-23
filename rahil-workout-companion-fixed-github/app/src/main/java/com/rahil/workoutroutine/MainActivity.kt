package com.rahil.workoutroutine

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.rahil.workoutroutine.ui.WorkoutApp
import com.rahil.workoutroutine.ui.theme.WorkoutRoutineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            WorkoutRoutineTheme {
                WorkoutApp()
            }
        }
    }
}
