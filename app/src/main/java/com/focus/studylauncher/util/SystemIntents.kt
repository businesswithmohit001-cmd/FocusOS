package com.focus.studylauncher.util

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.focus.studylauncher.data.AppInfo

object SystemIntents {

    fun launchApp(context: Context, app: AppInfo): Boolean {
        val componentIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.className)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        return try {
            context.startActivity(componentIntent)
            true
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            if (fallback != null) {
                try {
                    context.startActivity(fallback)
                    true
                } catch (_: Exception) {
                    showToast(context, "Unable to open ${app.label}")
                    false
                }
            } else {
                showToast(context, "${app.label} is not installed")
                false
            }
        }
    }

    fun launchDialer(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showToast(context, "No phone app found")
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showToast(context, "Unable to open app info")
        }
    }

    fun openDefaultLauncherSettings(context: Context) {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (candidate in candidates) {
            candidate.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            try {
                context.startActivity(candidate)
                return
            } catch (_: ActivityNotFoundException) {
                // Try next fallback for OEM ROMs (e.g., HiOS, XOS, MIUI)
            }
        }
        showToast(context, "Open Settings > Default Apps > Home app")
    }

    private fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
