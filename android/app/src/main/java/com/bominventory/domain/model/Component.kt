package com.bominventory.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Component(
    val id: Long = 0,
    val name: String,
    val mpn: String? = null,  // Manufacturer Part Number
    val sku: String? = null,  // Supplier SKU
    val description: String? = null,
    val category: ComponentCategory = ComponentCategory.OTHER,
    val value: String? = null,  // e.g., "10kΩ", "100µF"
    val packageType: String? = null,  // e.g., "0603", "SOIC-8"
    val quantity: Int = 0,
    val minQuantity: Int = 0,
    val location: String? = null,  // Storage location
    val datasheetUrl: String? = null,
    val imageUrl: String? = null,
    val notes: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean
        get() = quantity <= minQuantity
        
    val displayValue: String
        get() = buildString {
            value?.let { append(it) }
            packageType?.let { 
                if (isNotEmpty()) append(" - ")
                append(it)
            }
        }
}
