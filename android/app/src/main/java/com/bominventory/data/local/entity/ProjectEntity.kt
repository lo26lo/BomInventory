package com.bominventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bominventory.domain.model.Project
import com.bominventory.domain.model.ProjectStatus
import com.bominventory.domain.model.SyncStatus

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String?,
    val status: String,
    val estimatedBudget: Double?,
    val actualCost: Double,
    val syncStatus: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): Project = Project(
        id = id,
        name = name,
        description = description,
        status = ProjectStatus.valueOf(status),
        estimatedBudget = estimatedBudget,
        actualCost = actualCost,
        syncStatus = SyncStatus.valueOf(syncStatus),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
    
    companion object {
        fun fromDomain(project: Project): ProjectEntity = ProjectEntity(
            id = project.id,
            name = project.name,
            description = project.description,
            status = project.status.name,
            estimatedBudget = project.estimatedBudget,
            actualCost = project.actualCost,
            syncStatus = project.syncStatus.name,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt
        )
    }
}
