package com.example.smartdrivesystem.data

import android.app.ActivityManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import com.example.smartdrivesystem.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemInspectorRepository(
    context: Context
) {

    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager

    suspend fun inspectSystem(): SystemUiState =
        withContext(Dispatchers.IO) {
            SystemUiState(
                isLoading = false,
                systemInfo = getSystemInfo(),
                permissions = getPermissionStatuses(),
                managers = getSystemManagers()
            )
        }

    private fun getSystemInfo(): SystemInfo {
        val appInfo = appContext.applicationInfo
        val isSystemApp = appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
        val isUpdatedSystemApp = appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0
        val matchesPlatformSignature =  packageManager.checkSignatures(
            appContext.packageName,
            "android"
        ) == PackageManager.SIGNATURE_MATCH

        return SystemInfo(
            androidVersion = Build.VERSION.RELEASE,
            sdkVersion = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            isAutomotive = packageManager.hasSystemFeature(
                PackageManager.FEATURE_AUTOMOTIVE
            ),
            packageName = appContext.packageName,
            processName = Application.getProcessName(),
            processId = Process.myPid(),
            applicationUid = Process.myUid(),
            isSystemApp = isSystemApp,
            isUpdatedSystemApp = isUpdatedSystemApp,
            matchesPlatformSignature = matchesPlatformSignature,
            apkPath = appInfo.sourceDir
        )
    }

    private fun getPermissionStatuses(): List<PermissionStatus> {
        val permissions = listOf(
            "android.permission.INTERNET",
            "android.permission.CAMERA",
            "android.permission.MANAGE_USERS",
            "android.car.permission.CAR_SPEED",
            "android.car.permission.CAR_POWERTRAIN",
            "android.car.permission.CONTROL_CAR_CLIMATE"
        )
        val declaredPermissions = getDeclaredPermissions()
        return permissions.map { permission ->
            inspectPermission(
                permission = permission,
                isDeclared = permission in declaredPermissions
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getDeclaredPermissions(): Set<String> {
        val packageInfo =    packageManager.getPackageInfo(
            appContext.packageName,
            PackageManager.GET_PERMISSIONS
        )
        return packageInfo.requestedPermissions
            ?.toSet()
            ?: emptySet()
    }

    @Suppress("DEPRECATION")
    private fun inspectPermission(
        permission: String,
        isDeclared: Boolean
    ): PermissionStatus {

        val permissionInfo = try {
            packageManager.getPermissionInfo(
                permission,
                0
            )
        } catch (
            e: PackageManager.NameNotFoundException
        ) {
            null
        }

        if (permissionInfo == null) {
            return PermissionStatus(
                name = permission.substringAfterLast("."),
                fullName = permission,
                protectionLevel = "Not defined",
                isDeclared = isDeclared,
                grantState = PermissionGrantState.NOT_DEFINED,
                canRequestAtRuntime = false
            )
        }
        val granted = appContext.checkSelfPermission(
            permission
        ) == PackageManager.PERMISSION_GRANTED
        val protection = permissionInfo.protection
        val protectionFlags = permissionInfo.protectionFlags
        val isPrivileged = protectionFlags and PermissionInfo.PROTECTION_FLAG_PRIVILEGED != 0
        val protectionName = when (protection) {
            PermissionInfo.PROTECTION_NORMAL -> "Normal"
            PermissionInfo.PROTECTION_DANGEROUS -> "Dangerous"
            PermissionInfo.PROTECTION_SIGNATURE -> "Signature"
            else -> "Other"
        }
        val protectionLabel = if (isPrivileged) {
            "$protectionName | Privileged"
        } else {
            protectionName
        }

        return PermissionStatus(
            name = permission.substringAfterLast("."),
            fullName = permission,
            protectionLevel = protectionLabel,
            isDeclared = isDeclared,
            grantState = if (granted) {
                PermissionGrantState.GRANTED
            } else {
                PermissionGrantState.NOT_GRANTED
            },
            canRequestAtRuntime = isDeclared && !granted && protection == PermissionInfo.PROTECTION_DANGEROUS
        )
    }

    private fun getSystemManagers(): List<SystemManagerInfo> {
        val powerManager = appContext.getSystemService(
            PowerManager::class.java
        )

        val activityManager =  appContext.getSystemService(
            ActivityManager::class.java
        )

        val audioManager = appContext.getSystemService(
            AudioManager::class.java
        )

        val displayManager = appContext.getSystemService(
            DisplayManager::class.java
        )

        val notificationManager = appContext.getSystemService(
            NotificationManager::class.java
        )

        return listOf(
            SystemManagerInfo(
                name = "PowerManager",
                isAvailable = powerManager != null,
                description = "Interactive: " + (powerManager?.isInteractive ?: "Unknown")
            ),

            SystemManagerInfo(
                name = "ActivityManager",
                isAvailable = activityManager != null,
                description = "Memory class: " + (activityManager?.memoryClass ?: "--") + " MB"
            ),

            SystemManagerInfo(
                name = "AudioManager",
                isAvailable = audioManager != null,
                description = "Audio control and routing API"
            ),

            SystemManagerInfo(
                name = "DisplayManager",
                isAvailable = displayManager != null,
                description = "Accessible displays: " + (displayManager?.displays?.size ?: "--")
            ),

            SystemManagerInfo(
                name = "NotificationManager",
                isAvailable = notificationManager != null,
                description = "Application notifications"
            )
        )
    }
}