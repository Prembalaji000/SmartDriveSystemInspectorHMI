package com.example.smartdrivesystem.presentation.compose

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartdrivesystem.presentation.SystemInspectorViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SystemInspectorScreenRouter(
    viewModel: SystemInspectorViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refresh()
    }

     SystemInspectorScreen(
         state = uiState,
         onRefresh = { viewModel.refresh() },
         onRequestPermission = { permission ->
             val canRequest =
                 uiState.permissions.any {
                     it.fullName == permission &&
                             it.canRequestAtRuntime
                 }

             if (canRequest) {
                 permissionLauncher.launch(
                     permission
                 )
             }
         }
     )
}