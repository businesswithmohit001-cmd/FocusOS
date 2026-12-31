package com.focus.studylauncher

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.data.LauncherPreferences
import com.focus.studylauncher.ui.FocusLauncherApp

class MainActivity : ComponentActivity() {

    private lateinit var preferences: LauncherPreferences
    private lateinit var appRepository: AppRepository
    private val homeResetSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = LauncherPreferences(applicationContext)
        appRepository = AppRepository(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            val settings by preferences.settings.collectAsState()
            LaunchedEffect(settings.amoledDarkMode) {
                val bgColor = if (settings.amoledDarkMode) {
                    Color.BLACK
                } else {
                    Color.parseColor("#EEF3F8")
                }
                window.setBackgroundDrawable(ColorDrawable(bgColor))
            }
            FocusLauncherApp(
                preferences = preferences,
                appRepository = appRepository,
                homeResetSignal = homeResetSignal.intValue
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME) || intent.action == Intent.ACTION_MAIN) {
            homeResetSignal.intValue += 1
        }
    }
}
