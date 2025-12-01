package com.rustore.ui.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rustore.data.api.NetworkErrorHandler
import com.rustore.data.model.Category
import com.rustore.data.repository.AppRepository
import com.rustore.data.repository.RepositoryResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryItem(
    val category: Category,
    val appCount: Int
)

class CategoriesViewModel : ViewModel() {
    private val repository = AppRepository()
    
    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    init {
        loadCategories()
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            when (val result = repository.getCategoriesWithCount()) {
                is RepositoryResult.Success -> {
                    _categories.value = result.data.map { (category, count) ->
                        CategoryItem(category, count)
                    }
                    _errorMessage.value = null
                }
                is RepositoryResult.Error -> {
                    _categories.value = emptyList()
                    _errorMessage.value = NetworkErrorHandler.getErrorMessage(result.networkError)
                }
            }
        }
    }
}

