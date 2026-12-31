package com.focus.studylauncher.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focus.studylauncher.data.FrictionMode
import com.focus.studylauncher.ui.components.FocusIcons
import com.focus.studylauncher.ui.components.PinDots
import com.focus.studylauncher.ui.components.PinKeypad
import com.focus.studylauncher.ui.theme.LocalFocusPalette
import kotlinx.coroutines.delay
import kotlin.math.ceil

@Composable
fun FrictionScreen(
    frictionMode: FrictionMode,
    delaySeconds: Int,
    verifyPin: (String) -> Boolean,
    hasPin: Boolean,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(enabled = true) { onCancel() }

    val effectiveMode = if (frictionMode == FrictionMode.PIN_LOCK && hasPin) {
        FrictionMode.PIN_LOCK
    } else {
        FrictionMode.MINDFUL_DELAY
    }

    when (effectiveMode) {
        FrictionMode.MINDFUL_DELAY -> MindfulDelayContent(
            delaySeconds = delaySeconds,
            onUnlocked = onUnlocked,
            onCancel = onCancel
        )
        FrictionMode.PIN_LOCK -> PinLockContent(
            verifyPin = verifyPin,
            onUnlocked = onUnlocked,
            onCancel = onCancel
        )
    }
}

@Composable
private fun MindfulDelayContent(
    delaySeconds: Int,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalFocusPalette.current
    val totalMs = (delaySeconds.coerceAtLeast(1) * 1000L)
    var remainingMs by remember(totalMs) { mutableStateOf(totalMs) }
    var progress by remember(totalMs) { mutableFloatStateOf(1f) }

    LaunchedEffect(totalMs) {
        val start = SystemClock.elapsedRealtime()
        while (true) {
            val elapsed = SystemClock.elapsedRealtime() - start
            val left = (totalMs - elapsed).coerceAtLeast(0L)
            remainingMs = left
            progress = left.toFloat() / totalMs.toFloat()
            if (left <= 0L) {
                onUnlocked()
                break
            }
            delay(32L)
        }
    }

    val displaySeconds = ceil(remainingMs / 1000.0).toInt().coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = palette.divider,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = palette.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = displaySeconds.toString(),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Light,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        Text(
            text = "Stay focused — do you really need to open another app?",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Normal,
                lineHeight = 28.sp
            ),
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Take a slow breath. Hidden apps unlock when the timer ends.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onCancel,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = palette.onAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun PinLockContent(
    verifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalFocusPalette.current
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.6f))

        Icon(
            imageVector = FocusIcons.Lock,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Enter PIN",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Confirm you want to leave your focus screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(34.dp))

        PinDots(
            length = pin.length,
            errorTrigger = errorTrigger
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = errorMessage ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.danger,
            modifier = Modifier.height(22.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        PinKeypad(
            onDigit = { digit ->
                errorMessage = null
                if (pin.length < 4) {
                    pin += digit
                    if (pin.length == 4) {
                        if (verifyPin(pin)) {
                            onUnlocked()
                        } else {
                            errorMessage = "Incorrect PIN"
                            errorTrigger += 1
                            pin = ""
                        }
                    }
                }
            },
            onBackspace = {
                errorMessage = null
                if (pin.isNotEmpty()) pin = pin.dropLast(1)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(onClick = onCancel) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.weight(0.6f))
    }
}
