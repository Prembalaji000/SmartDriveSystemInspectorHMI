package com.example.smartdrivesystem.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartdrivesystem.data.SystemInspectorRepository
import com.example.smartdrivesystem.domain.PermissionStatus
import com.example.smartdrivesystem.domain.SystemInfo
import com.example.smartdrivesystem.domain.SystemManagerInfo
import com.example.smartdrivesystem.domain.SystemUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SystemInspectorViewModel(
    private val repository: SystemInspectorRepository
) : ViewModel() {

    private val viewModelState = MutableStateFlow(
        MyViewModelState(
            isLoading = false
        )
    )

    val uiState = viewModelState
        .map { it.uiState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, viewModelState.value.uiState())


    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            viewModelState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            try {
                val data = repository.inspectSystem()
                viewModelState.update {
                    it.copy(
                        isLoading = data.isLoading,
                        systemInfo = data.systemInfo,
                        permissions = data.permissions,
                        managers = data.managers,
                        errorMessage = data.errorMessage
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                viewModelState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "System inspection failed"
                    )
                }
            }
        }
    }
}

data class MyViewModelState(
    val isLoading: Boolean = true,
    val systemInfo: SystemInfo? = null,
    val permissions: List<PermissionStatus> = emptyList(),
    val managers: List<SystemManagerInfo> = emptyList(),
    val errorMessage: String? = null
) {
    fun uiState() = SystemUiState(
        isLoading = isLoading,
        systemInfo = systemInfo,
        permissions = permissions,
        managers = managers,
        errorMessage = errorMessage
    )
}