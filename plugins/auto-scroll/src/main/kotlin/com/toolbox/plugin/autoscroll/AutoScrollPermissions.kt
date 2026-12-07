package com.toolbox.plugin.autoscroll

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

object AutoScrollPermissions {

    fun isAccessibilityEnabled(context: Context): Boolean {
        val component = ComponentName(context, AutoScrollAccessibilityService::class.java)
        val managerEnabled = runCatching {
            val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { info ->
                    val serviceInfo = info.resolveInfo?.serviceInfo
                    serviceInfo?.packageName == context.packageName &&
                        serviceInfo.name == AutoScrollAccessibilityService::class.java.name
                }
        }.getOrDefault(false)
        if (managerEnabled) return true

        // Android stores the user's explicit service toggle here. Match the full
        // component name (not a substring) to avoid reporting another service.
        val enabledServices = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            )
        }.getOrNull().orEmpty()
        val expected = component.flattenToString()
        val shortExpected = component.flattenToShortString()
        return enabledServices.split(':').any { entry ->
            entry.equals(expected, ignoreCase = true) ||
                entry.equals(shortExpected, ignoreCase = true)
        }
    }

    fun openAccessibilitySettings(context: Context) {
        val component = ComponentName(context, AutoScrollAccessibilityService::class.java)
        val targeted = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("android.provider.extra.COMPONENT_NAME", component)
        try {
            context.startActivity(targeted)
        } catch (_: Throwable) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Throwable) {
            }
        }
    }

    /** Yüzen kısayol için "diğer uygulamaların üstünde göster" izni. */
    fun canDrawOverlays(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
}
