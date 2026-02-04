package com.bominventory.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "project_components",
    primaryKeys = ["projectId", "componentId"],
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ComponentEntity::class,
            parentColumns = ["id"],
            childColumns = ["componentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("projectId"),
        Index("componentId")
    ]
)
data class ProjectComponentEntity(
    val projectId: Long,
    val componentId: Long,
    val requiredQuantity: Int,
    val unitPrice: Double = 0.0
)
