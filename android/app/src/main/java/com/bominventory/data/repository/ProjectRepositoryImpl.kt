package com.bominventory.data.repository

import com.bominventory.data.local.dao.ProjectDao
import com.bominventory.data.local.entity.ProjectComponentEntity
import com.bominventory.data.local.entity.ProjectEntity
import com.bominventory.domain.model.Project
import com.bominventory.domain.model.ProjectStatus
import com.bominventory.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProjectRepositoryImpl(
    private val projectDao: ProjectDao
) : ProjectRepository {
    
    override fun getAllProjects(): Flow<List<Project>> {
        return projectDao.getAllProjects().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getProjectById(id: Long): Flow<Project?> {
        return projectDao.getProjectByIdFlow(id).map { it?.toDomain() }
    }
    
    override fun getProjectsByStatus(status: ProjectStatus): Flow<List<Project>> {
        return projectDao.getProjectsByStatus(status.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun searchProjects(query: String): Flow<List<Project>> {
        return projectDao.searchProjects(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun insertProject(project: Project): Long {
        val entity = ProjectEntity.fromDomain(
            project.copy(syncStatus = SyncStatus.PENDING)
        )
        return projectDao.insertProject(entity)
    }
    
    override suspend fun updateProject(project: Project) {
        val entity = ProjectEntity.fromDomain(
            project.copy(
                syncStatus = SyncStatus.PENDING,
                updatedAt = System.currentTimeMillis()
            )
        )
        projectDao.updateProject(entity)
    }
    
    override suspend fun deleteProject(id: Long) {
        projectDao.deleteProjectById(id)
    }
    
    override suspend fun addComponentToProject(
        projectId: Long,
        componentId: Long,
        quantity: Int,
        unitPrice: Double
    ) {
        projectDao.insertProjectComponent(
            ProjectComponentEntity(
                projectId = projectId,
                componentId = componentId,
                requiredQuantity = quantity,
                unitPrice = unitPrice
            )
        )
    }
    
    override suspend fun removeComponentFromProject(projectId: Long, componentId: Long) {
        projectDao.removeComponentFromProject(projectId, componentId)
    }
}
