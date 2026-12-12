package com.example.smartdrivesystem.presentation.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartdrivesystem.domain.*

@Composable
fun SystemInspectorScreen(
    state: SystemUiState,
    onRefresh: () -> Unit,
    onRequestPermission: (String) -> Unit
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "SMART DRIVE",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text("System Inspector")
        }

        item {
            Button(
                onClick = onRefresh,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()

            ) {
                Text("Refresh System Information")
            }
        }

        if (state.isLoading) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        state.systemInfo?.let { info ->
            item {
                SectionTitle("Device Information")

                DiagnosticCard(
                    values = listOf(
                        "Android version" to info.androidVersion,
                        "SDK version" to info.sdkVersion.toString(),
                        "Manufacturer" to info.manufacturer,
                        "Model" to info.model,
                        "Device type" to if (info.isAutomotive) {
                            "Android Automotive"
                        } else {
                            "Standard Android"
                        }
                    )
                )
            }

            item {
                SectionTitle("Application Identity")

                DiagnosticCard(

                    values = listOf(
                        "Package" to info.packageName,
                        "Process" to info.processName,
                        "PID" to info.processId.toString(),
                        "UID" to info.applicationUid.toString(),
                        "System application" to info.isSystemApp.toString(),
                        "Updated system app" to info.isUpdatedSystemApp.toString(),
                        "Platform signature match" to info.matchesPlatformSignature.toString(),
                        "APK path" to info.apkPath
                    )
                )
            }
        }

        item {
            SectionTitle("Permission Status")
        }

        items(
            items = state.permissions,
            key = { it.fullName }
        ) { permission ->
            PermissionStatusCard(
                permission = permission,
                onRequestPermission = {
                    onRequestPermission(
                        permission.fullName
                    )
                }
            )
        }

        item {
            SectionTitle("System Managers")
        }

        items(
            items = state.managers,
            key = { it.name }
        ) { manager ->
            SystemManagerCard(manager)
        }

        state.errorMessage?.let { error ->
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(
            top = 12.dp,
            bottom = 8.dp
        )
    )
}

@Composable
fun DiagnosticCard(
    values: List<Pair<String, String>>
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            values.forEach { (label, value) ->
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = value,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionStatusCard(
    permission: PermissionStatus,
    onRequestPermission: () -> Unit
) {
    val granted = permission.grantState == PermissionGrantState.GRANTED
    val statusText = when (
        permission.grantState
    ) {
        PermissionGrantState.GRANTED -> "Granted"
        PermissionGrantState.NOT_GRANTED -> "Not granted"
        PermissionGrantState.NOT_DEFINED -> "Not defined on this device"
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = permission.name,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = permission.protectionLevel,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = statusText,
                color = if (granted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            Text(
                text = "Declared: ${permission.isDeclared}"
            )

            if (permission.canRequestAtRuntime) {
                OutlinedButton(
                    onClick = onRequestPermission
                ) {
                    Text("Request Permission")
                }
            }
        }
    }
}

@Composable
fun SystemManagerCard(
    manager: SystemManagerInfo
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = manager.name,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (manager.isAvailable) {
                        "Available"
                    } else {
                        "Unavailable"
                    },
                    color = if (manager.isAvailable) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            Text(manager.description)
        }
    }
}