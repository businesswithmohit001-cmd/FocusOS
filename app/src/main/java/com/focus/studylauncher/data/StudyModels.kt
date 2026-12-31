package com.focus.studylauncher.data

import androidx.compose.runtime.Immutable

enum class FrictionMode {
    MINDFUL_DELAY,
    PIN_LOCK
}

enum class TimerMode(val label: String, val durationMillis: Long) {
    FOCUS_25("25m", 25L * 60L * 1000L),
    FOCUS_50("50m", 50L * 60L * 1000L),
    STOPWATCH("Flow", 0L)
}

@Immutable
data class StudyTimerState(
    val mode: TimerMode = TimerMode.FOCUS_25,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    /** Epoch ms when the running segment started (used while isRunning == true). */
    val segmentStartEpochMs: Long = 0L,
    /** Accumulated elapsed ms before the current running segment. */
    val accumulatedElapsedMs: Long = 0L
) {
    fun elapsedMillis(nowEpochMs: Long): Long {
        val raw = if (isRunning && segmentStartEpochMs > 0L) {
            accumulatedElapsedMs + (nowEpochMs - segmentStartEpochMs).coerceAtLeast(0L)
        } else {
            accumulatedElapsedMs
        }
        return if (mode == TimerMode.STOPWATCH) {
            raw.coerceAtLeast(0L)
        } else {
            raw.coerceIn(0L, mode.durationMillis)
        }
    }

    fun remainingMillis(nowEpochMs: Long): Long {
        return (mode.durationMillis - elapsedMillis(nowEpochMs)).coerceAtLeast(0L)
    }

    fun progress(nowEpochMs: Long): Float {
        if (mode == TimerMode.STOPWATCH || mode.durationMillis <= 0L) return 0f
        return (elapsedMillis(nowEpochMs).toFloat() / mode.durationMillis.toFloat()).coerceIn(0f, 1f)
    }
}

@Immutable
data class LauncherSettings(
    val isOnboardingComplete: Boolean = false,
    val studyGoal: String = "Deep work, one chapter at a time",
    val pinnedPackages: List<String> = emptyList(),
    val frictionMode: FrictionMode = FrictionMode.MINDFUL_DELAY,
    val mindfulDelaySeconds: Int = 15,
    val pinHash: String = "",
    val pinSalt: String = "",
    val showStudyTimer: Boolean = true,
    val showEmergencyDialer: Boolean = false,
    val amoledDarkMode: Boolean = false,
    val timerState: StudyTimerState = StudyTimerState()
) {
    val hasPin: Boolean get() = pinHash.isNotBlank() && pinSalt.isNotBlank()
}

sealed interface LauncherRoute {
    data object Onboarding : LauncherRoute
    data object Home : LauncherRoute
    data object Friction : LauncherRoute
    data object HiddenDrawer : LauncherRoute
    data object Settings : LauncherRoute
}
