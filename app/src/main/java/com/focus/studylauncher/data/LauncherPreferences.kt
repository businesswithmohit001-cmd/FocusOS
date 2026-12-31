package com.focus.studylauncher.data

import android.content.Context
import android.content.SharedPreferences
import com.focus.studylauncher.util.PinHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LauncherPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    private fun readSettings(): LauncherSettings {
        val pinnedRaw = prefs.getString(KEY_PINNED_PACKAGES, "").orEmpty()
        val pinned = pinnedRaw
            .split(DELIMITER)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_PINNED_APPS)

        val frictionName = prefs.getString(KEY_FRICTION_MODE, FrictionMode.MINDFUL_DELAY.name)
        val frictionMode = FrictionMode.entries.firstOrNull { it.name == frictionName }
            ?: FrictionMode.MINDFUL_DELAY

        val timerModeName = prefs.getString(KEY_TIMER_MODE, TimerMode.FOCUS_25.name)
        val timerMode = TimerMode.entries.firstOrNull { it.name == timerModeName }
            ?: TimerMode.FOCUS_25

        val timerState = StudyTimerState(
            mode = timerMode,
            isRunning = prefs.getBoolean(KEY_TIMER_RUNNING, false),
            isCompleted = prefs.getBoolean(KEY_TIMER_COMPLETED, false),
            segmentStartEpochMs = prefs.getLong(KEY_TIMER_SEGMENT_START, 0L),
            accumulatedElapsedMs = prefs.getLong(KEY_TIMER_ACCUMULATED, 0L)
        )

        return LauncherSettings(
            isOnboardingComplete = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false),
            studyGoal = prefs.getString(KEY_STUDY_GOAL, DEFAULT_STUDY_GOAL) ?: DEFAULT_STUDY_GOAL,
            pinnedPackages = pinned,
            frictionMode = frictionMode,
            mindfulDelaySeconds = DEFAULT_MINDFUL_DELAY_SECONDS,
            pinHash = prefs.getString(KEY_PIN_HASH, "").orEmpty(),
            pinSalt = prefs.getString(KEY_PIN_SALT, "").orEmpty(),
            showStudyTimer = prefs.getBoolean(KEY_SHOW_TIMER, true),
            showEmergencyDialer = prefs.getBoolean(KEY_SHOW_DIALER, false),
            amoledDarkMode = prefs.getBoolean(KEY_AMOLED_DARK, false),
            timerState = timerState
        )
    }

    fun completeOnboarding(pinnedPackages: List<String>, rawPin: String, initialGoal: String) {
        val cleanPinned = pinnedPackages.distinct().take(MAX_PINNED_APPS)
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin(rawPin, salt)
        val cleanGoal = initialGoal.trim().ifBlank { DEFAULT_STUDY_GOAL }

        prefs.edit()
            .putBoolean(KEY_ONBOARDING_COMPLETE, true)
            .putString(KEY_PINNED_PACKAGES, cleanPinned.joinToString(DELIMITER))
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .putString(KEY_STUDY_GOAL, cleanGoal)
            .apply()

        _settings.value = _settings.value.copy(
            isOnboardingComplete = true,
            pinnedPackages = cleanPinned,
            pinSalt = salt,
            pinHash = hash,
            studyGoal = cleanGoal
        )
    }

    fun updatePinnedPackages(packages: List<String>) {
        val cleanPinned = packages.distinct().take(MAX_PINNED_APPS)
        prefs.edit()
            .putString(KEY_PINNED_PACKAGES, cleanPinned.joinToString(DELIMITER))
            .apply()
        _settings.value = _settings.value.copy(pinnedPackages = cleanPinned)
    }

    fun updateStudyGoal(goal: String) {
        val clean = goal.replace("\n", " ").trim().take(MAX_GOAL_LENGTH)
        prefs.edit()
            .putString(KEY_STUDY_GOAL, clean)
            .apply()
        _settings.value = _settings.value.copy(studyGoal = clean)
    }

    fun updateFrictionMode(mode: FrictionMode) {
        prefs.edit()
            .putString(KEY_FRICTION_MODE, mode.name)
            .apply()
        _settings.value = _settings.value.copy(frictionMode = mode)
    }

    fun updatePin(rawPin: String) {
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin(rawPin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .apply()
        _settings.value = _settings.value.copy(pinSalt = salt, pinHash = hash)
    }

    fun verifyPin(rawPin: String): Boolean {
        val current = _settings.value
        return PinHasher.verifyPin(rawPin, current.pinHash, current.pinSalt)
    }

    fun setShowStudyTimer(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_TIMER, enabled).apply()
        _settings.value = _settings.value.copy(showStudyTimer = enabled)
    }

    fun setShowEmergencyDialer(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_DIALER, enabled).apply()
        _settings.value = _settings.value.copy(showEmergencyDialer = enabled)
    }

    fun setAmoledDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMOLED_DARK, enabled).apply()
        _settings.value = _settings.value.copy(amoledDarkMode = enabled)
    }

    fun updateTimerState(state: StudyTimerState) {
        prefs.edit()
            .putString(KEY_TIMER_MODE, state.mode.name)
            .putBoolean(KEY_TIMER_RUNNING, state.isRunning)
            .putBoolean(KEY_TIMER_COMPLETED, state.isCompleted)
            .putLong(KEY_TIMER_SEGMENT_START, state.segmentStartEpochMs)
            .putLong(KEY_TIMER_ACCUMULATED, state.accumulatedElapsedMs)
            .apply()
        _settings.value = _settings.value.copy(timerState = state)
    }

    companion object {
        const val MAX_PINNED_APPS = 3
        const val MAX_GOAL_LENGTH = 64
        const val DEFAULT_MINDFUL_DELAY_SECONDS = 15
        const val DEFAULT_STUDY_GOAL = "Focus on one task at a time"

        private const val PREFS_NAME = "focusos_launcher_prefs"
        private const val DELIMITER = "|"

        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_STUDY_GOAL = "study_goal"
        private const val KEY_PINNED_PACKAGES = "pinned_packages"
        private const val KEY_FRICTION_MODE = "friction_mode"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_SHOW_TIMER = "show_study_timer"
        private const val KEY_SHOW_DIALER = "show_emergency_dialer"
        private const val KEY_AMOLED_DARK = "amoled_dark_mode"

        private const val KEY_TIMER_MODE = "timer_mode"
        private const val KEY_TIMER_RUNNING = "timer_running"
        private const val KEY_TIMER_COMPLETED = "timer_completed"
        private const val KEY_TIMER_SEGMENT_START = "timer_segment_start"
        private const val KEY_TIMER_ACCUMULATED = "timer_accumulated"
    }
}
