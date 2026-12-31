package com.focus.studylauncher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.focus.studylauncher.data.AppInfo
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.data.LauncherPreferences
import com.focus.studylauncher.ui.components.FocusIcons
import com.focus.studylauncher.ui.components.GlassCard
import com.focus.studylauncher.ui.components.MonochromeAppIcon
import com.focus.studylauncher.ui.components.PinDots
import com.focus.studylauncher.ui.components.PinKeypad
import com.focus.studylauncher.ui.theme.LocalFocusPalette

private enum class OnboardingStep {
    PICK_APPS,
    SET_PIN
}

@Composable
fun OnboardingScreen(
    apps: List<AppInfo>,
    appRepository: AppRepository,
    onComplete: (pinnedPackages: List<String>, rawPin: String, initialGoal: String) -> Unit
) {
    val palette = LocalFocusPalette.current
    var step by remember { mutableStateOf(OnboardingStep.PICK_APPS) }
    val selectedPackages = remember { mutableStateListOf<String>() }
    var searchQuery by remember { mutableStateOf("") }
    var studyGoal by remember { mutableStateOf(LauncherPreferences.DEFAULT_STUDY_GOAL) }

    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirmingPin by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var errorTrigger by remember { mutableIntStateOf(0) }

    // Never exit launcher via Back during onboarding
    BackHandler(enabled = true) {
        if (step == OnboardingStep.SET_PIN) {
            if (isConfirmingPin) {
                isConfirmingPin = false
                confirmPin = ""
                firstPin = ""
                pinError = null
            } else {
                step = OnboardingStep.PICK_APPS
            }
        }
    }

    AnimatedContent(
        targetState = step,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "onboardingStep"
    ) { currentStep ->
        when (currentStep) {
            OnboardingStep.PICK_APPS -> {
                val filteredApps = remember(apps, searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isEmpty()) apps
                    else apps.filter { it.label.contains(q, ignoreCase = true) }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "FOCUSOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Choose your study apps",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pick 1–2 essentials (max ${LauncherPreferences.MAX_PINNED_APPS}). Everything else stays hidden to protect your focus.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Optional goal input
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.cardFill,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = "DAILY STUDY GOAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textTertiary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            BasicTextField(
                                value = studyGoal,
                                onValueChange = {
                                    studyGoal = it.replace("\n", "")
                                        .take(LauncherPreferences.MAX_GOAL_LENGTH)
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = palette.textPrimary
                                ),
                                cursorBrush = SolidColor(palette.accent),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Minimal search field
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.pillFill,
                        border = BorderStroke(1.dp, palette.pillBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = FocusIcons.Search,
                                contentDescription = null,
                                tint = palette.textTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search installed apps…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textTertiary
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = palette.textPrimary
                                    ),
                                    cursorBrush = SolidColor(palette.accent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = FocusIcons.Close,
                                    contentDescription = "Clear search",
                                    tint = palette.textTertiary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedPackages.size} of ${LauncherPreferences.MAX_PINNED_APPS} selected",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                        if (selectedPackages.size >= LauncherPreferences.MAX_PINNED_APPS) {
                            Text(
                                text = "Maximum reached",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textTertiary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps, key = { it.uniqueKey }) { app ->
                            val isSelected = selectedPackages.contains(app.packageName)
                            val canSelectMore =
                                selectedPackages.size < LauncherPreferences.MAX_PINNED_APPS

                            GlassCard(
                                shape = RoundedCornerShape(20.dp),
                                elevated = isSelected,
                                onClick = {
                                    if (isSelected) {
                                        selectedPackages.remove(app.packageName)
                                    } else if (canSelectMore) {
                                        selectedPackages.add(app.packageName)
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MonochromeAppIcon(
                                        packageName = app.packageName,
                                        fallbackLabel = app.label,
                                        appRepository = appRepository,
                                        size = 38.dp,
                                        cornerRadius = 12.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) palette.accent else palette.bgAmbientGlow.copy(
                                                    alpha = 0f
                                                )
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isSelected) palette.accent
                                                else palette.textTertiary.copy(alpha = 0.45f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = FocusIcons.Check,
                                                contentDescription = "Selected",
                                                tint = palette.onAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredApps.isEmpty()) {
                            item {
                                Text(
                                    text = "No matching apps found.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textTertiary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { step = OnboardingStep.SET_PIN },
                        enabled = selectedPackages.isNotEmpty(),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                            disabledContainerColor = palette.accentSoft,
                            disabledContentColor = palette.textTertiary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (selectedPackages.isEmpty()) "Select at least 1 app"
                            else "Continue to PIN Setup",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            OnboardingStep.SET_PIN -> {
                val activePin = if (isConfirmingPin) confirmPin else firstPin

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                if (isConfirmingPin) {
                                    isConfirmingPin = false
                                    confirmPin = ""
                                    firstPin = ""
                                    pinError = null
                                } else {
                                    step = OnboardingStep.PICK_APPS
                                }
                            }
                        ) {
                            Icon(
                                imageVector = FocusIcons.ArrowBack,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Back",
                                color = palette.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.55f))

                    Text(
                        text = "STEP 2 OF 2",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isConfirmingPin) "Confirm your 4-digit PIN"
                        else "Set a 4-digit PIN",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Used when you switch hidden access to PIN Lock mode.\nHold the clock for 3 seconds or triple-tap the bottom bar to unlock hidden apps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(34.dp))

                    PinDots(
                        length = activePin.length,
                        errorTrigger = errorTrigger
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = pinError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.danger,
                        modifier = Modifier.height(22.dp)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    PinKeypad(
                        onDigit = { digit ->
                            pinError = null
                            if (!isConfirmingPin) {
                                if (firstPin.length < 4) {
                                    firstPin += digit
                                    if (firstPin.length == 4) {
                                        isConfirmingPin = true
                                    }
                                }
                            } else {
                                if (confirmPin.length < 4) {
                                    confirmPin += digit
                                    if (confirmPin.length == 4) {
                                        if (confirmPin == firstPin) {
                                            onComplete(
                                                selectedPackages.toList(),
                                                confirmPin,
                                                studyGoal
                                            )
                                        } else {
                                            pinError = "PINs didn't match. Try again."
                                            errorTrigger += 1
                                            confirmPin = ""
                                            firstPin = ""
                                            isConfirmingPin = false
                                        }
                                    }
                                }
                            }
                        },
                        onBackspace = {
                            pinError = null
                            if (isConfirmingPin) {
                                if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                            } else {
                                if (firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.weight(0.8f))
                }
            }
        }
    }
}
