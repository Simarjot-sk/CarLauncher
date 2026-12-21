package com.simarjot.carlauncher.ui.drawer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.simarjot.carlauncher.data.model.AppInfo
import com.simarjot.carlauncher.data.repository.InstalledAppsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the app drawer grid.
 */
sealed interface AppDrawerUiState {
    data object Loading : AppDrawerUiState
    data class Content(val apps: List<AppInfo>) : AppDrawerUiState
}

/**
 * Loads launchable applications and exposes them as [AppDrawerUiState].
 */
class AppDrawerViewModel(
    private val appsRepository: InstalledAppsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppDrawerUiState>(AppDrawerUiState.Loading)
    val uiState: StateFlow<AppDrawerUiState> = _uiState.asStateFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _uiState.value = AppDrawerUiState.Loading
            val apps = appsRepository.getLaunchableApps()
            _uiState.value = AppDrawerUiState.Content(apps)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                AppDrawerViewModel(InstalledAppsRepository(app))
            }
        }
    }
}
