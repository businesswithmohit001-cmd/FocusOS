package com.focus.studylauncher.data

import androidx.compose.runtime.Immutable

@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
    val className: String
) {
    val uniqueKey: String get() = "$packageName/$className"
}
