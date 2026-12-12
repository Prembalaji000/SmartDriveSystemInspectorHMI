package com.example.smartdrivesystem.domain

enum class PermissionGrantState {

    GRANTED,

    NOT_GRANTED,

    NOT_DEFINED
}

data class PermissionStatus(

    val name: String,

    val fullName: String,

    val protectionLevel: String,

    val isDeclared: Boolean,

    val grantState: PermissionGrantState,

    val canRequestAtRuntime: Boolean
)