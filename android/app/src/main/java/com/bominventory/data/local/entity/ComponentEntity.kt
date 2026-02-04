package com.bominventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.domain.model.SyncStatus

@Entity(tableName = "components")
data class ComponentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val mpn: String?,
    val sku: String?,
    val description: String?,
    val category: String,
    val value: String?,
    val packageType: String?,
    val quantity: Int,
    val minQuantity: Int,
    val location: String?,
    val datasheetUrl: String?,
    val imageUrl: String?,
    val notes: String?,
    val syncStatus: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): Component = Component(
        id = id,
        name = name,
        mpn = mpn,
        sku = sku,
        description = description,
        category = ComponentCategory.valueOf(category),
        value = value,
        packageType = packageType,
        quantity = quantity,
        minQuantity = minQuantity,
        location = location,
        datasheetUrl = datasheetUrl,
        imageUrl = imageUrl,
        notes = notes,
        syncStatus = SyncStatus.valueOf(syncStatus),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
    
    companion object {
        fun fromDomain(component: Component): ComponentEntity = ComponentEntity(
            id = component.id,
            name = component.name,
            mpn = component.mpn,
            sku = component.sku,
            description = component.description,
            category = component.category.name,
            value = component.value,
            packageType = component.packageType,
            quantity = component.quantity,
            minQuantity = component.minQuantity,
            location = component.location,
            datasheetUrl = component.datasheetUrl,
            imageUrl = component.imageUrl,
            notes = component.notes,
            syncStatus = component.syncStatus.name,
            createdAt = component.createdAt,
            updatedAt = component.updatedAt
        )
    }
}
