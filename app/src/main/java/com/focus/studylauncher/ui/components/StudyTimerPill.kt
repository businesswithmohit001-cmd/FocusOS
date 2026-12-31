package com.focus.studylauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focus.studylauncher.data.StudyTimerState
import com.focus.studylauncher.data.TimerMode
import com.focus.studylauncher.ui.theme.LocalFocusPalette
import kotlinx.coroutines.delay

@Composable
fun StudyTimerPill(
    timerState: StudyTimerState,
    onUpdateTimer: (StudyTimerState) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFocusPalette.current
    val haptics = LocalHapticFeedback.current
    var nowEpochMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(timerState.isRunning, timerState.mode, timerState.segmentStartEpochMs) {
        nowEpochMs = System.currentTimeMillis()
        while (timerState.isRunning) {
            val current = System.currentTimeMillis()
            nowEpochMs = current
            if (timerState.mode != TimerMode.STOPWATCH && timerState.remainingMillis(current) <= 0L) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onUpdateTimer(
                    timerState.copy(
                        isRunning = false,
                        isCompleted = true,
                        segmentStartEpochMs = 0L,
                        accumulatedElapsedMs = timerState.mode.durationMillis
                    )
                )
                break
            }
            delay(250L)
        }
    }

    val displayMillis = if (timerState.mode == TimerMode.STOPWATCH) {
        timerState.elapsedMillis(nowEpochMs)
    } else {
        timerState.remainingMillis(nowEpochMs)
    }
    val progress = timerState.progress(nowEpochMs)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = palette.pillFill,
        border = BorderStroke(1.dp, palette.pillBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode selector strip: 25m / 50m / Flow
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimerMode.entries.forEach { mode ->
                    val selected = timerState.mode == mode
                    val bg by animateColorAsState(
                        targetValue = if (selected) palette.accentSoft else Color.Transparent,
                        animationSpec = tween(160),
                        label = "timerModeBg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) palette.textPrimary else palette.textTertiary,
                        animationSpec = tween(160),
                        label = "timerModeFg"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .clickable {
                                if (mode != timerState.mode) {
                                    onUpdateTimer(StudyTimerState(mode = mode))
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = fg
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Time readout + Start/Pause & Reset controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = formatDuration(displayMillis),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (timerState.isCompleted) palette.textTertiary else palette.textPrimary
                )

                if (timerState.isCompleted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Start / Pause pill button
                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable {
                            val now = System.currentTimeMillis()
                            nowEpochMs = now
                            if (timerState.isRunning) {
                                onUpdateTimer(
                                    timerState.copy(
                                        isRunning = false,
                                        segmentStartEpochMs = 0L,
                                        accumulatedElapsedMs = timerState.elapsedMillis(now)
                                    )
                                )
                            } else {
                                val resetBeforeStart = timerState.isCompleted
                                onUpdateTimer(
                                    timerState.copy(
                                        isRunning = true,
                                        isCompleted = false,
                                        segmentStartEpochMs = now,
                                        accumulatedElapsedMs = if (resetBeforeStart) 0L else timerState.accumulatedElapsedMs
                                    )
                                )
                            }
                        },
                    shape = CircleShape,
                    color = palette.accent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (timerState.isRunning) FocusIcons.Pause else FocusIcons.Play,
                            contentDescription = if (timerState.isRunning) "Pause timer" else "Start timer",
                            tint = palette.onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                val hasProgress = timerState.accumulatedElapsedMs > 0L || timerState.isRunning || timerState.isCompleted
                if (hasProgress) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable {
                                onUpdateTimer(StudyTimerState(mode = timerState.mode))
                            },
                        shape = CircleShape,
                        color = palette.accentSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = FocusIcons.Reset,
                                contentDescription = "Reset timer",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            if (timerState.mode != TimerMode.STOPWATCH && progress > 0f) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(palette.divider)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.72f))
                    )
                }
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
