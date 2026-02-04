package com.bominventory.ui.screens.component

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bominventory.data.repository.ComponentRepository
import com.bominventory.data.repository.ProjectRepository
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.domain.model.Project
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ComponentDetailUiState(
    val isLoading: Boolean = true,
    val isNew: Boolean = true,
    val component: Component = Component(name = ""),
    val projects: List<Project> = emptyList(),
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

class ComponentDetailViewModel(
    private val componentId: Long,
    private val componentRepository: ComponentRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ComponentDetailUiState())
    val uiState: StateFlow<ComponentDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            // Load projects for dropdown
            projectRepository.getAllProjects().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(projects = projects)
            }
        }
        
        if (componentId > 0) {
            viewModelScope.launch {
                componentRepository.getComponentById(componentId).collectLatest { component ->
                    component?.let {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isNew = false,
                            component = it
                        )
                    } ?: run {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Composant non trouvé"
                        )
                    }
                }
            }
        } else {
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(name = name)
        )
    }
    
    fun updateMpn(mpn: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(mpn = mpn.ifBlank { null })
        )
    }
    
    fun updateSku(sku: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(sku = sku.ifBlank { null })
        )
    }
    
    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(description = description.ifBlank { null })
        )
    }
    
    fun updateCategory(category: ComponentCategory) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(category = category)
        )
    }
    
    fun updateValue(value: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(value = value.ifBlank { null })
        )
    }
    
    fun updatePackageType(packageType: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(packageType = packageType.ifBlank { null })
        )
    }
    
    fun updateQuantity(quantity: Int) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(quantity = quantity.coerceAtLeast(0))
        )
    }
    
    fun updateMinQuantity(minQuantity: Int) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(minQuantity = minQuantity.coerceAtLeast(0))
        )
    }
    
    fun updateLocation(location: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(location = location.ifBlank { null })
        )
    }
    
    fun updateDatasheetUrl(url: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(datasheetUrl = url.ifBlank { null })
        )
    }
    
    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(
            component = _uiState.value.component.copy(notes = notes.ifBlank { null })
        )
    }
    
    fun save() {
        val component = _uiState.value.component
        
        if (component.name.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Le nom est obligatoire")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            
            try {
                if (_uiState.value.isNew) {
                    componentRepository.insertComponent(component)
                } else {
                    componentRepository.updateComponent(component)
                }
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = e.message ?: "Erreur lors de la sauvegarde"
                )
            }
        }
    }
    
    fun delete() {
        if (!_uiState.value.isNew) {
            viewModelScope.launch {
                try {
                    componentRepository.deleteComponent(componentId)
                    _uiState.value = _uiState.value.copy(saveSuccess = true)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
