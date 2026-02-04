package com.bominventory.data.repository

import com.bominventory.domain.model.Project
import com.bominventory.domain.model.ProjectStatus
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getAllProjects(): Flow<List<Project>>
    fun getProjectById(id: Long): Flow<Project?>
    fun getProjectsByStatus(status: ProjectStatus): Flow<List<Project>>
    fun searchProjects(query: String): Flow<List<Project>>
    suspend fun insertProject(project: Project): Long
    suspend fun updateProject(project: Project)
    suspend fun deleteProject(id: Long)
    suspend fun addComponentToProject(projectId: Long, componentId: Long, quantity: Int, unitPrice: Double)
    suspend fun removeComponentFromProject(projectId: Long, componentId: Long)
}
