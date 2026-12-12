package com.example.smartdrivesystem.domain

data class SystemUiState(

    val isLoading: Boolean = true,

    val systemInfo: SystemInfo? = null,

    val permissions: List<PermissionStatus> =
        emptyList(),

    val managers: List<SystemManagerInfo> =
        emptyList(),

    val errorMessage: String? = null
)