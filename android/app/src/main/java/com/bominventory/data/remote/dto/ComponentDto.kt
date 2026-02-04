package com.bominventory.data.remote.dto

import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.domain.model.SyncStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ComponentDto(
    val id: Long = 0,
    val name: String,
    val mpn: String? = null,
    val sku: String? = null,
    val description: String? = null,
    val category: String = "OTHER",
    val value: String? = null,
    @SerialName("package_type")
    val packageType: String? = null,
    val quantity: Int = 0,
    @SerialName("min_quantity")
    val minQuantity: Int = 0,
    val location: String? = null,
    @SerialName("datasheet_url")
    val datasheetUrl: String? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
    val notes: String? = null,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @SerialName("updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Component = Component(
        id = id,
        name = name,
        mpn = mpn,
        sku = sku,
        description = description,
        category = try { ComponentCategory.valueOf(category) } catch (e: Exception) { ComponentCategory.OTHER },
        value = value,
        packageType = packageType,
        quantity = quantity,
        minQuantity = minQuantity,
        location = location,
        datasheetUrl = datasheetUrl,
        imageUrl = imageUrl,
        notes = notes,
        syncStatus = SyncStatus.SYNCED,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
    
    companion object {
        fun fromDomain(component: Component): ComponentDto = ComponentDto(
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
            createdAt = component.createdAt,
            updatedAt = component.updatedAt
        )
    }
}
