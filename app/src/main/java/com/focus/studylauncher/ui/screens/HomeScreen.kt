package com.focus.studylauncher.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.focus.studylauncher.data.AppInfo
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.data.LauncherPreferences
import com.focus.studylauncher.data.LauncherSettings
import com.focus.studylauncher.data.StudyTimerState
import com.focus.studylauncher.ui.components.FocusIcons
import com.focus.studylauncher.ui.components.GlassCard
import com.focus.studylauncher.ui.components.MonochromeAppIcon
import com.focus.studylauncher.ui.components.StudyTimerPill
import com.focus.studylauncher.ui.theme.LocalFocusPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val CLOCK_HOLD_DURATION_MS = 3000L
private const val TRIPLE_TAP_WINDOW_MS = 900L

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    pinnedApps: List<AppInfo>,
    appRepository: AppRepository,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenDialer: () -> Unit,
    onTriggerHiddenAccess: () -> Unit,
    onUpdateGoal: (String) -> Unit,
    onUpdateTimer: (StudyTimerState) -> Unit
) {
    val palette = LocalFocusPalette.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // Swallow system Back button on the Home screen so the launcher never exits
    BackHandler(enabled = true) { }

    // Live battery-friendly clock updated on minute tick broadcasts & resume
    var currentMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var is24Hour by remember { mutableStateOf(DateFormat.is24HourFormat(context)) }

    DisposableEffect(context, lifecycleOwner) {
        val timeReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                currentMillis = System.currentTimeMillis()
                is24Hour = DateFormat.is24HourFormat(context)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            timeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentMillis = System.currentTimeMillis()
                is24Hour = DateFormat.is24HourFormat(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            try {
                context.unregisterReceiver(timeReceiver)
            } catch (_: IllegalArgumentException) {
            }
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val timePattern = if (is24Hour) "HH:mm" else "h:mm"
    val timeText = remember(currentMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentMillis))
    }
    val dateText = remember(currentMillis) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(currentMillis))
    }

    // 3-second clock hold progress state (invisible at rest)
    val holdProgress = remember { Animatable(0f) }
    var isHoldingClock by remember { mutableStateOf(false) }

    // Inline Study Goal editor state
    var showGoalDialog by remember { mutableStateOf(false) }
    var draftGoal by remember(settings.studyGoal) { mutableStateOf(settings.studyGoal) }

    // Triple-tap detection on subtle bottom pill
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(tapCount) {
        if (tapCount in 1..2) {
            delay(TRIPLE_TAP_WINDOW_MS)
            tapCount = 0
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        val compactCards = pinnedApps.size > 3

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = if (compactCards) 36.dp else 64.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "home_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Section: Crisp digital clock (3-second long-press hidden trigger)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    isHoldingClock = true
                                    val holdJob = scope.launch {
                                        holdProgress.snapTo(0f)
                                        holdProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = CLOCK_HOLD_DURATION_MS.toInt(),
                                                easing = LinearEasing
                                            )
                                        )
                                        if (holdProgress.value >= 0.999f) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isHoldingClock = false
                                            holdProgress.snapTo(0f)
                                            onTriggerHiddenAccess()
                                        }
                                    }
                                    waitForUpOrCancellation()
                                    holdJob.cancel()
                                    isHoldingClock = false
                                    scope.launch {
                                        holdProgress.animateTo(0f, animationSpec = tween(160))
                                    }
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = if (compactCards) 62.sp else 72.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = palette.textPrimary
                        )

                        // Hairline progress indicator only visible while holding the clock
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .width(64.dp)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isHoldingClock) palette.divider else Color.Transparent
                                )
                        ) {
                            if (holdProgress.value > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(holdProgress.value)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent.copy(alpha = 0.72f))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Normal,
                                letterSpacing = 0.2.sp
                            ),
                            color = palette.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Editable single-line Daily Study Goal
                    val displayGoal = settings.studyGoal.ifBlank { "Tap to set today's study goal" }
                    val goalColor = if (settings.studyGoal.isBlank()) {
                        palette.textTertiary
                    } else {
                        palette.textSecondary
                    }
                    Text(
                        text = displayGoal,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.1.sp
                        ),
                        color = goalColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                draftGoal = settings.studyGoal
                                showGoalDialog = true
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )

                    // Minimal optional Study Timer Pill (25m / 50m / Stopwatch)
                    AnimatedVisibility(
                        visible = settings.showStudyTimer,
                        enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(180)) + shrinkVertically(tween(180))
                    ) {
                        StudyTimerPill(
                            timerState = settings.timerState,
                            onUpdateTimer = onUpdateTimer,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(if (compactCards) 24.dp else 44.dp))
                }
            }

            if (pinnedApps.isEmpty()) {
                item(key = "empty_pinned") {
                    GlassCard(
                        shape = RoundedCornerShape(24.dp),
                        onClick = onTriggerHiddenAccess,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No study apps pinned",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap here to pick your study essentials.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(pinnedApps, key = { it.uniqueKey }) { app ->
                    PinnedStudyAppCard(
                        app = app,
                        appRepository = appRepository,
                        compact = compactCards,
                        onClick = { onLaunchApp(app) }
                    )
                }
            }
        }

        // Bottom edge: subtle triple-tap pill + optional tiny monochrome emergency dialer
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
        ) {
            // Subtle triple-tap gesture pill centered at the bottom edge
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(128.dp)
                    .height(44.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val now = System.currentTimeMillis()
                        if (now - lastTapMs <= TRIPLE_TAP_WINDOW_MS) {
                            tapCount += 1
                        } else {
                            tapCount = 1
                        }
                        lastTapMs = now
                        if (tapCount >= 3) {
                            tapCount = 0
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTriggerHiddenAccess()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.handlePill)
                )
            }

            // Optional tiny monochrome Phone shortcut for emergencies
            if (settings.showEmergencyDialer) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenDialer),
                    shape = CircleShape,
                    color = palette.pillFill,
                    border = BorderStroke(1.dp, palette.pillBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = FocusIcons.Phone,
                            contentDescription = "Emergency dialer",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = if (palette.isDark) Color(0xFF111111) else Color(0xFFF7F9FC),
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Daily Study Goal",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = draftGoal,
                    onValueChange = {
                        draftGoal = it.replace("\n", "")
                            .take(LauncherPreferences.MAX_GOAL_LENGTH)
                    },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "e.g., Finish Chapter 4 notes",
                            color = palette.textTertiary
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateGoal(draftGoal)
                        showGoalDialog = false
                    }
                ) {
                    Text(text = "Save", color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text(text = "Cancel", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PinnedStudyAppCard(
    app: AppInfo,
    appRepository: AppRepository,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalFocusPalette.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (compact) 14.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonochromeAppIcon(
                packageName = app.packageName,
                fallbackLabel = app.label,
                appRepository = appRepository,
                size = if (compact) 40.dp else 46.dp,
                cornerRadius = if (compact) 13.dp else 15.dp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = FocusIcons.ArrowUpRight,
                contentDescription = null,
                tint = palette.textTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
