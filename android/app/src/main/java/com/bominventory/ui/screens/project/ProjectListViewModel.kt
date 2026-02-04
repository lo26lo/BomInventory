package com.bominventory.ui.screens.project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bominventory.data.repository.ProjectRepository
import com.bominventory.domain.model.Project
import com.bominventory.domain.model.ProjectStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ProjectListUiState(
    val isLoading: Boolean = true,
    val projects: List<Project> = emptyList(),
    val selectedStatus: ProjectStatus? = null,
    val error: String? = null
)

class ProjectListViewModel(
    private val projectRepository: ProjectRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProjectListUiState())
    val uiState: StateFlow<ProjectListUiState> = _uiState.asStateFlow()
    
    init {
        loadProjects()
    }
    
    private fun loadProjects() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            projectRepository.getAllProjects().collectLatest { projects ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    projects = projects
                )
            }
        }
    }
    
    fun onStatusSelected(status: ProjectStatus?) {
        _uiState.value = _uiState.value.copy(selectedStatus = status)
        
        viewModelScope.launch {
            if (status != null) {
                projectRepository.getProjectsByStatus(status).collectLatest { projects ->
                    _uiState.value = _uiState.value.copy(projects = projects)
                }
            } else {
                loadProjects()
            }
        }
    }
    
    fun createProject(name: String, description: String?) {
        viewModelScope.launch {
            try {
                val project = Project(
                    name = name,
                    description = description
                )
                projectRepository.insertProject(project)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            try {
                projectRepository.deleteProject(projectId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
