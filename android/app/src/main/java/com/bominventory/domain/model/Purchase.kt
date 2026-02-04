package com.bominventory.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Purchase(
    val id: Long = 0,
    val componentId: Long,
    val projectId: Long? = null,
    val supplier: Supplier,
    val orderNumber: String? = null,
    val quantity: Int,
    val unitPrice: Double,
    val shippingCost: Double = 0.0,
    val currency: String = "CHF",
    val purchaseDate: Long = System.currentTimeMillis(),
    val invoiceUrl: String? = null,
    val notes: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalPrice: Double
        get() = (quantity * unitPrice) + shippingCost
}

@Serializable
data class PurchaseWithDetails(
    val purchase: Purchase,
    val component: Component,
    val project: Project? = null
)
