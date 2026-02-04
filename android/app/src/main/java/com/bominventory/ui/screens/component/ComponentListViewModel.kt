package com.bominventory.ui.screens.component

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bominventory.data.repository.ComponentRepository
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ComponentListUiState(
    val isLoading: Boolean = true,
    val components: List<Component> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ComponentCategory? = null,
    val showLowStockOnly: Boolean = false,
    val error: String? = null
)

class ComponentListViewModel(
    private val componentRepository: ComponentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ComponentListUiState())
    val uiState: StateFlow<ComponentListUiState> = _uiState.asStateFlow()
    
    init {
        loadComponents()
    }
    
    private fun loadComponents() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            componentRepository.getAllComponents().collectLatest { components ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    components = filterComponents(components)
                )
            }
        }
    }
    
    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        
        if (query.isBlank()) {
            loadComponents()
        } else {
            viewModelScope.launch {
                componentRepository.searchComponents(query).collectLatest { components ->
                    _uiState.value = _uiState.value.copy(
                        components = filterComponents(components)
                    )
                }
            }
        }
    }
    
    fun onCategorySelected(category: ComponentCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        reloadWithFilters()
    }
    
    fun onShowLowStockToggle(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLowStockOnly = show)
        reloadWithFilters()
    }
    
    private fun reloadWithFilters() {
        viewModelScope.launch {
            val state = _uiState.value
            
            when {
                state.showLowStockOnly -> {
                    componentRepository.getLowStockComponents().collectLatest { components ->
                        _uiState.value = _uiState.value.copy(
                            components = filterComponents(components)
                        )
                    }
                }
                state.selectedCategory != null -> {
                    componentRepository.getComponentsByCategory(state.selectedCategory).collectLatest { components ->
                        _uiState.value = _uiState.value.copy(
                            components = filterComponents(components)
                        )
                    }
                }
                else -> loadComponents()
            }
        }
    }
    
    private fun filterComponents(components: List<Component>): List<Component> {
        val state = _uiState.value
        return components.filter { component ->
            val matchesCategory = state.selectedCategory == null || 
                component.category == state.selectedCategory
            val matchesLowStock = !state.showLowStockOnly || component.isLowStock
            matchesCategory && matchesLowStock
        }
    }
    
    fun deleteComponent(componentId: Long) {
        viewModelScope.launch {
            try {
                componentRepository.deleteComponent(componentId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun syncWithServer() {
        viewModelScope.launch {
            try {
                componentRepository.syncWithServer()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
