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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.focus.studylauncher.data.AppInfo
import com.focus.studylauncher.data.AppRepository
import com.focus.studylauncher.data.FrictionMode
import com.focus.studylauncher.data.LauncherPreferences
import com.focus.studylauncher.data.LauncherSettings
import com.focus.studylauncher.ui.components.FocusIcons
import com.focus.studylauncher.ui.components.GlassCard
import com.focus.studylauncher.ui.components.MonochromeAppIcon
import com.focus.studylauncher.ui.components.PinDots
import com.focus.studylauncher.ui.components.PinKeypad
import com.focus.studylauncher.ui.theme.LocalFocusPalette

private enum class SettingsSubView {
    MAIN,
    PICK_PINNED_APPS,
    CHANGE_PIN
}

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    apps: List<AppInfo>,
    appRepository: AppRepository,
    onUpdatePinnedApps: (List<String>) -> Unit,
    onUpdateGoal: (String) -> Unit,
    onUpdateFrictionMode: (FrictionMode) -> Unit,
    onUpdatePin: (String) -> Unit,
    onToggleTimer: (Boolean) -> Unit,
    onToggleDialer: (Boolean) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onSwitchDefaultLauncher: () -> Unit,
    onBack: () -> Unit
) {
    var subView by remember { mutableStateOf(SettingsSubView.MAIN) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var draftGoal by remember(settings.studyGoal) { mutableStateOf(settings.studyGoal) }

    BackHandler(enabled = true) {
        if (subView == SettingsSubView.MAIN) {
            onBack()
        } else {
            subView = SettingsSubView.MAIN
        }
    }

    AnimatedContent(
        targetState = subView,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "settingsSubView"
    ) { current ->
        when (current) {
            SettingsSubView.MAIN -> MainSettingsContent(
                settings = settings,
                pinnedCount = settings.pinnedPackages.size,
                onEditGoal = {
                    draftGoal = settings.studyGoal
                    showGoalDialog = true
                },
                onEditPinnedApps = { subView = SettingsSubView.PICK_PINNED_APPS },
                onUpdateFrictionMode = onUpdateFrictionMode,
                onChangePin = { subView = SettingsSubView.CHANGE_PIN },
                onToggleTimer = onToggleTimer,
                onToggleDialer = onToggleDialer,
                onToggleAmoled = onToggleAmoled,
                onSwitchDefaultLauncher = onSwitchDefaultLauncher,
                onBack = onBack
            )

            SettingsSubView.PICK_PINNED_APPS -> PinnedAppsEditor(
                apps = apps,
                initialSelection = settings.pinnedPackages,
                appRepository = appRepository,
                onSave = { selected ->
                    onUpdatePinnedApps(selected)
                    subView = SettingsSubView.MAIN
                },
                onCancel = { subView = SettingsSubView.MAIN }
            )

            SettingsSubView.CHANGE_PIN -> ChangePinEditor(
                onSave = { newPin ->
                    onUpdatePin(newPin)
                    subView = SettingsSubView.MAIN
                },
                onCancel = { subView = SettingsSubView.MAIN }
            )
        }
    }

    if (showGoalDialog) {
        val palette = LocalFocusPalette.current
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
                        Text(text = "e.g., Read 30 pages", color = palette.textTertiary)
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
private fun MainSettingsContent(
    settings: LauncherSettings,
    pinnedCount: Int,
    onEditGoal: () -> Unit,
    onEditPinnedApps: () -> Unit,
    onUpdateFrictionMode: (FrictionMode) -> Unit,
    onChangePin: () -> Unit,
    onToggleTimer: (Boolean) -> Unit,
    onToggleDialer: (Boolean) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onSwitchDefaultLauncher: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalFocusPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                shape = CircleShape,
                color = palette.pillFill,
                border = BorderStroke(1.dp, palette.pillBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = FocusIcons.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Launcher Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Section 1: Study Focus
            SettingsSectionHeader("STUDY FOCUS")
            GlassCard(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsActionRow(
                        title = "Pinned Study Apps",
                        subtitle = "$pinnedCount selected (1–2 recommended, max ${LauncherPreferences.MAX_PINNED_APPS})",
                        onClick = onEditPinnedApps
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 0.5.dp,
                        color = palette.divider
                    )
                    SettingsActionRow(
                        title = "Daily Study Goal",
                        subtitle = settings.studyGoal.ifBlank { "Not set" },
                        onClick = onEditGoal
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 0.5.dp,
                        color = palette.divider
                    )
                    SettingsToggleRow(
                        title = "Show Study Timer",
                        subtitle = "25m / 50m / Flow stopwatch pill on Home",
                        checked = settings.showStudyTimer,
                        onCheckedChange = onToggleTimer
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 0.5.dp,
                        color = palette.divider
                    )
                    SettingsToggleRow(
                        title = "Emergency Phone Shortcut",
                        subtitle = "Tiny monochrome dialer icon at bottom corner",
                        checked = settings.showEmergencyDialer,
                        onCheckedChange = onToggleDialer
                    )
                }
            }

            // Section 2: Hidden Access & Friction
            SettingsSectionHeader("HIDDEN ACCESS FRICTION")
            GlassCard(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "Barrier Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Shown before opening the hidden apps list.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.accentSoft)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FrictionOptionButton(
                                label = "Mindful Delay (15s)",
                                selected = settings.frictionMode == FrictionMode.MINDFUL_DELAY,
                                onClick = { onUpdateFrictionMode(FrictionMode.MINDFUL_DELAY) },
                                modifier = Modifier.weight(1f)
                            )
                            FrictionOptionButton(
                                label = "PIN Lock",
                                selected = settings.frictionMode == FrictionMode.PIN_LOCK,
                                onClick = { onUpdateFrictionMode(FrictionMode.PIN_LOCK) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 0.5.dp,
                        color = palette.divider
                    )
                    SettingsActionRow(
                        title = if (settings.hasPin) "Change 4-Digit PIN" else "Set 4-Digit PIN",
                        subtitle = "Stored locally using salted SHA-256 hash",
                        onClick = onChangePin
                    )
                }
            }

            // Section 3: Appearance
            SettingsSectionHeader("APPEARANCE")
            GlassCard(shape = RoundedCornerShape(24.dp)) {
                SettingsToggleRow(
                    title = "Pure AMOLED Dark Mode",
                    subtitle = "True black #000000 canvas for night studying",
                    checked = settings.amoledDarkMode,
                    onCheckedChange = onToggleAmoled
                )
            }

            // Section 4: System
            SettingsSectionHeader("SYSTEM")
            GlassCard(shape = RoundedCornerShape(24.dp)) {
                SettingsActionRow(
                    title = "Switch Default Launcher",
                    subtitle = "Return to your stock launcher (e.g., HiOS) anytime",
                    onClick = onSwitchDefaultLauncher
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "FocusOS • 100% Offline • Zero Internet Permission\nHold clock for 3s or triple-tap bottom bar to access all apps.",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val palette = LocalFocusPalette.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = palette.textTertiary,
        modifier = Modifier.padding(start = 8.dp, bottom = 0.dp)
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalFocusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = FocusIcons.ChevronRight,
            contentDescription = null,
            tint = palette.textTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalFocusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.accentSoft,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun FrictionOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFocusPalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.accent else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) palette.onAccent else palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PinnedAppsEditor(
    apps: List<AppInfo>,
    initialSelection: List<String>,
    appRepository: AppRepository,
    onSave: (List<String>) -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalFocusPalette.current
    val selected = remember { mutableStateListOf<String>().apply { addAll(initialSelection) } }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(apps, searchQuery) {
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
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCancel),
                shape = CircleShape,
                color = palette.pillFill,
                border = BorderStroke(1.dp, palette.pillBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = FocusIcons.ArrowBack,
                        contentDescription = "Cancel",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Pinned Study Apps",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${selected.size}/${LauncherPreferences.MAX_PINNED_APPS}",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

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
                            text = "Search apps…",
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
                        contentDescription = "Clear",
                        tint = palette.textTertiary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.uniqueKey }) { app ->
                val isSelected = selected.contains(app.packageName)
                val canAdd = selected.size < LauncherPreferences.MAX_PINNED_APPS

                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    elevated = isSelected,
                    onClick = {
                        if (isSelected) {
                            selected.remove(app.packageName)
                        } else if (canAdd) {
                            selected.add(app.packageName)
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
                                    if (isSelected) palette.accent else Color.Transparent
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onSave(selected.toList()) },
            enabled = selected.isNotEmpty(),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = palette.onAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "Save Study Apps", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ChangePinEditor(
    onSave: (String) -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalFocusPalette.current
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var errorTrigger by remember { mutableIntStateOf(0) }

    val active = if (confirming) confirmPin else firstPin

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.6f))

        Text(
            text = if (confirming) "Confirm new PIN" else "Enter new 4-digit PIN",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Keep it memorable for emergencies.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )

        Spacer(modifier = Modifier.height(34.dp))

        PinDots(length = active.length, errorTrigger = errorTrigger)

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = error ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.danger,
            modifier = Modifier.height(22.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        PinKeypad(
            onDigit = { digit ->
                error = null
                if (!confirming) {
                    if (firstPin.length < 4) {
                        firstPin += digit
                        if (firstPin.length == 4) confirming = true
                    }
                } else {
                    if (confirmPin.length < 4) {
                        confirmPin += digit
                        if (confirmPin.length == 4) {
                            if (confirmPin == firstPin) {
                                onSave(confirmPin)
                            } else {
                                error = "PINs didn't match. Try again."
                                errorTrigger += 1
                                confirmPin = ""
                                firstPin = ""
                                confirming = false
                            }
                        }
                    }
                }
            },
            onBackspace = {
                error = null
                if (confirming) {
                    if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                } else {
                    if (firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onCancel) {
            Text(text = "Cancel", color = palette.textSecondary)
        }

        Spacer(modifier = Modifier.weight(0.6f))
    }
}
