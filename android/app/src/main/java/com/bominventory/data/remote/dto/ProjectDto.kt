package com.bominventory.data.remote.dto

import com.bominventory.domain.model.Project
import com.bominventory.domain.model.ProjectStatus
import com.bominventory.domain.model.SyncStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProjectDto(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val status: String = "IN_PROGRESS",
    @SerialName("estimated_budget")
    val estimatedBudget: Double? = null,
    @SerialName("actual_cost")
    val actualCost: Double = 0.0,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @SerialName("updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Project = Project(
        id = id,
        name = name,
        description = description,
        status = try { ProjectStatus.valueOf(status) } catch (e: Exception) { ProjectStatus.IN_PROGRESS },
        estimatedBudget = estimatedBudget,
        actualCost = actualCost,
        syncStatus = SyncStatus.SYNCED,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
    
    companion object {
        fun fromDomain(project: Project): ProjectDto = ProjectDto(
            id = project.id,
            name = project.name,
            description = project.description,
            status = project.status.name,
            estimatedBudget = project.estimatedBudget,
            actualCost = project.actualCost,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt
        )
    }
}
