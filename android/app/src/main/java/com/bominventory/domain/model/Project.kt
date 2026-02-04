package com.bominventory.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Project(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val status: ProjectStatus = ProjectStatus.IN_PROGRESS,
    val estimatedBudget: Double? = null,
    val actualCost: Double = 0.0,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class ProjectWithComponents(
    val project: Project,
    val components: List<ComponentWithQuantity> = emptyList()
) {
    val totalCost: Double
        get() = components.sumOf { it.totalPrice }
}

@Serializable
data class ComponentWithQuantity(
    val component: Component,
    val requiredQuantity: Int,
    val unitPrice: Double = 0.0
) {
    val totalPrice: Double
        get() = requiredQuantity * unitPrice
        
    val hasEnoughStock: Boolean
        get() = component.quantity >= requiredQuantity
}
