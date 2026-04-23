package com.rahil.workoutroutine.data

import android.content.Context

class OneRepMaxStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): OneRepMaxes {
        return OneRepMaxes(
            backSquatKg = prefs.getFloat(KEY_BACK_SQUAT, 88f).toDouble(),
            latPulldownKg = prefs.getFloat(KEY_LAT_PULLDOWN, 77f).toDouble(),
            benchPressKg = prefs.getFloat(KEY_BENCH_PRESS, 77f).toDouble(),
            rdlKg = prefs.getFloat(KEY_RDL, 88f).toDouble(),
        )
    }

    fun save(value: OneRepMaxes) {
        prefs.edit()
            .putFloat(KEY_BACK_SQUAT, value.backSquatKg.toFloat())
            .putFloat(KEY_LAT_PULLDOWN, value.latPulldownKg.toFloat())
            .putFloat(KEY_BENCH_PRESS, value.benchPressKg.toFloat())
            .putFloat(KEY_RDL, value.rdlKg.toFloat())
            .apply()
    }

    private companion object {
        private const val PREFS_NAME = "one_rep_max_store"
        private const val KEY_BACK_SQUAT = "back_squat"
        private const val KEY_LAT_PULLDOWN = "lat_pulldown"
        private const val KEY_BENCH_PRESS = "bench_press"
        private const val KEY_RDL = "rdl"
    }
}
