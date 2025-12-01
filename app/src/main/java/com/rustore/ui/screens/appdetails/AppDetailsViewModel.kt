package com.rustore.ui.screens.appdetails

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rustore.data.api.NetworkErrorHandler
import com.rustore.data.model.App
import com.rustore.data.repository.AppRepository
import com.rustore.data.repository.RepositoryResult
import com.rustore.util.AppInstaller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppDetailsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository()
    private val appInstaller = AppInstaller(application)
    
    private val _app = MutableStateFlow<App?>(null)
    val app: StateFlow<App?> = _app.asStateFlow()
    
    private val _installState = MutableStateFlow<InstallState>(InstallState.Idle)
    val installState: StateFlow<InstallState> = _installState.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun loadApp(appId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            when (val result = repository.getAppById(appId)) {
                is RepositoryResult.Success -> {
                    _app.value = result.data
                    _errorMessage.value = null
                }
                is RepositoryResult.Error -> {
                    _app.value = null
                    _errorMessage.value = NetworkErrorHandler.getErrorMessage(result.networkError)
                }
            }
            
            _isLoading.value = false
        }
    }
    
    fun requestInstallPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${getApplication<Application>().packageName}")
            }
            getApplication<Application>().startActivity(intent)
        }
    }
    
    fun installApp(apkUrl: String?) {
        if (apkUrl == null) {
            _installState.value = InstallState.Error("APK URL не указан")
            return
        }
        
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            _installState.value = InstallState.Error("Установка через PackageInstaller требует Android 5.0+")
            return
        }
        
        // Проверяем разрешение на установку
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!getApplication<Application>().packageManager.canRequestPackageInstalls()) {
                _installState.value = InstallState.PermissionRequired
                return
            }
        }
        
        viewModelScope.launch {
            _installState.value = InstallState.Installing
            val result = appInstaller.installApp(apkUrl)
            result.fold(
                onSuccess = {
                    _installState.value = InstallState.Success
                },
                onFailure = { error ->
                    _installState.value = InstallState.Error(error.message ?: "Ошибка установки")
                }
            )
        }
    }
}

sealed class InstallState {
    object Idle : InstallState()
    object Installing : InstallState()
    object Success : InstallState()
    object PermissionRequired : InstallState()
    data class Error(val message: String) : InstallState()
}

