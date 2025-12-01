package com.rustore.ui.screens.showcase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rustore.data.api.NetworkError
import com.rustore.data.api.NetworkErrorHandler
import com.rustore.data.model.App
import com.rustore.data.model.Category
import com.rustore.data.repository.AppRepository
import com.rustore.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShowcaseViewModel : ViewModel() {
    private val repository = AppRepository()
    
    private val _apps = MutableStateFlow<List<App>>(emptyList())
    val apps: StateFlow<List<App>> = _apps.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private var currentCategory: Category? = null
    
    init {
        loadApps()
    }
    
    fun loadApps(category: Category? = null) {
        viewModelScope.launch {
            currentCategory = category
            _isLoading.value = true
            _errorMessage.value = null
            
            val result = if (category != null) {
                repository.getAppsByCategory(category)
            } else {
                repository.getAllApps()
            }
            
            when (result) {
                is RepositoryResult.Success -> {
                    _apps.value = result.data
                    _errorMessage.value = null
                }
                is RepositoryResult.Error -> {
                    _apps.value = emptyList()
                    _errorMessage.value = NetworkErrorHandler.getErrorMessage(result.networkError)
                }
            }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
}
