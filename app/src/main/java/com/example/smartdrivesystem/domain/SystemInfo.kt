package com.example.smartdrivesystem.domain

data class SystemInfo(

    val androidVersion: String,

    val sdkVersion: Int,

    val manufacturer: String,

    val model: String,

    val isAutomotive: Boolean,

    val packageName: String,

    val processName: String,

    val processId: Int,

    val applicationUid: Int,

    val isSystemApp: Boolean,

    val isUpdatedSystemApp: Boolean,

    val matchesPlatformSignature: Boolean,

    val apkPath: String
)