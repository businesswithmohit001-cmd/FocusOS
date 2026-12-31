package com.focus.studylauncher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.focus.studylauncher.data.AppInfo
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.data.LauncherPreferences
import com.focus.studylauncher.data.LauncherRoute
import com.focus.studylauncher.ui.components.FocusBackground
import com.focus.studylauncher.ui.screens.FrictionScreen
import com.focus.studylauncher.ui.screens.HiddenDrawerScreen
import com.focus.studylauncher.ui.screens.HomeScreen
import com.focus.studylauncher.ui.screens.OnboardingScreen
import com.focus.studylauncher.ui.screens.SettingsScreen
import com.focus.studylauncher.ui.theme.FocusOSTheme
import com.focus.studylauncher.util.SystemIntents
import kotlinx.coroutines.launch

@Composable
fun FocusLauncherApp(
    preferences: LauncherPreferences,
    appRepository: AppRepository,
    homeResetSignal: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val settings by preferences.settings.collectAsState()

    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var currentRoute by remember {
        mutableStateOf<LauncherRoute>(
            if (settings.isOnboardingComplete) LauncherRoute.Home else LauncherRoute.Onboarding
        )
    }

    // Load apps initially and refresh on package install/remove/change broadcasts
    LaunchedEffect(Unit) {
        installedApps = appRepository.loadLaunchableApps()
    }

    DisposableEffect(context, lifecycleOwner) {
        val packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                appRepository.clearIconCache()
                scope.launch {
                    installedApps = appRepository.loadLaunchableApps()
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            packageReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                // Re-lock hidden drawer and friction countdown whenever user leaves the launcher
                if (preferences.settings.value.isOnboardingComplete) {
                    currentRoute = LauncherRoute.Home
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            try {
                context.unregisterReceiver(packageReceiver)
            } catch (_: IllegalArgumentException) {
            }
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Pressing the Home button while already in FocusOS returns calmly to the Home screen
    LaunchedEffect(homeResetSignal) {
        if (homeResetSignal > 0 && settings.isOnboardingComplete) {
            currentRoute = LauncherRoute.Home
        }
    }

    val pinnedApps = remember(installedApps, settings.pinnedPackages) {
        val byPackage = installedApps.associateBy { it.packageName }
        settings.pinnedPackages.mapNotNull { byPackage[it] }
    }

    FocusOSTheme(amoledDarkMode = settings.amoledDarkMode) {
        FocusBackground {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith
                        fadeOut(animationSpec = tween(180))
                },
                label = "launcherRoute"
            ) { route ->
                when (route) {
                    LauncherRoute.Onboarding -> OnboardingScreen(
                        apps = installedApps,
                        appRepository = appRepository,
                        onComplete = { pinned, pin, goal ->
                            preferences.completeOnboarding(
                                pinnedPackages = pinned,
                                rawPin = pin,
                                initialGoal = goal
                            )
                            currentRoute = LauncherRoute.Home
                        }
                    )

                    LauncherRoute.Home -> HomeScreen(
                        settings = settings,
                        pinnedApps = pinnedApps,
                        appRepository = appRepository,
                        onLaunchApp = { app ->
                            SystemIntents.launchApp(context, app)
                        },
                        onOpenDialer = {
                            SystemIntents.launchDialer(context)
                        },
                        onTriggerHiddenAccess = {
                            currentRoute = LauncherRoute.Friction
                        },
                        onUpdateGoal = { goal ->
                            preferences.updateStudyGoal(goal)
                        },
                        onUpdateTimer = { timer ->
                            preferences.updateTimerState(timer)
                        }
                    )

                    LauncherRoute.Friction -> FrictionScreen(
                        frictionMode = settings.frictionMode,
                        delaySeconds = settings.mindfulDelaySeconds,
                        verifyPin = { raw -> preferences.verifyPin(raw) },
                        hasPin = settings.hasPin,
                        onUnlocked = {
                            currentRoute = LauncherRoute.HiddenDrawer
                        },
                        onCancel = {
                            currentRoute = LauncherRoute.Home
                        }
                    )

                    LauncherRoute.HiddenDrawer -> HiddenDrawerScreen(
                        apps = installedApps,
                        onLaunchApp = { app ->
                            if (SystemIntents.launchApp(context, app)) {
                                currentRoute = LauncherRoute.Home
                            }
                        },
                        onAppInfo = { app ->
                            SystemIntents.openAppInfo(context, app.packageName)
                        },
                        onOpenSettings = {
                            currentRoute = LauncherRoute.Settings
                        },
                        onClose = {
                            currentRoute = LauncherRoute.Home
                        }
                    )

                    LauncherRoute.Settings -> SettingsScreen(
                        settings = settings,
                        apps = installedApps,
                        appRepository = appRepository,
                        onUpdatePinnedApps = { pinned ->
                            preferences.updatePinnedPackages(pinned)
                        },
                        onUpdateGoal = { goal ->
                            preferences.updateStudyGoal(goal)
                        },
                        onUpdateFrictionMode = { mode ->
                            preferences.updateFrictionMode(mode)
                        },
                        onUpdatePin = { rawPin ->
                            preferences.updatePin(rawPin)
                        },
                        onToggleTimer = { enabled ->
                            preferences.setShowStudyTimer(enabled)
                        },
                        onToggleDialer = { enabled ->
                            preferences.setShowEmergencyDialer(enabled)
                        },
                        onToggleAmoled = { enabled ->
                            preferences.setAmoledDarkMode(enabled)
                        },
                        onSwitchDefaultLauncher = {
                            SystemIntents.openDefaultLauncherSettings(context)
                        },
                        onBack = {
                            currentRoute = LauncherRoute.HiddenDrawer
                        }
                    )
                }
            }
        }
    }
}
