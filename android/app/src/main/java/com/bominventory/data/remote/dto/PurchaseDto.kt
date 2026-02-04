package com.bominventory.data.remote.dto

import com.bominventory.domain.model.Purchase
import com.bominventory.domain.model.Supplier
import com.bominventory.domain.model.SyncStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PurchaseDto(
    val id: Long = 0,
    @SerialName("component_id")
    val componentId: Long,
    @SerialName("project_id")
    val projectId: Long? = null,
    val supplier: String,
    @SerialName("order_number")
    val orderNumber: String? = null,
    val quantity: Int,
    @SerialName("unit_price")
    val unitPrice: Double,
    @SerialName("shipping_cost")
    val shippingCost: Double = 0.0,
    val currency: String = "CHF",
    @SerialName("purchase_date")
    val purchaseDate: Long = System.currentTimeMillis(),
    @SerialName("invoice_url")
    val invoiceUrl: String? = null,
    val notes: String? = null,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Purchase = Purchase(
        id = id,
        componentId = componentId,
        projectId = projectId,
        supplier = try { Supplier.valueOf(supplier) } catch (e: Exception) { Supplier.OTHER },
        orderNumber = orderNumber,
        quantity = quantity,
        unitPrice = unitPrice,
        shippingCost = shippingCost,
        currency = currency,
        purchaseDate = purchaseDate,
        invoiceUrl = invoiceUrl,
        notes = notes,
        syncStatus = SyncStatus.SYNCED,
        createdAt = createdAt
    )
    
    companion object {
        fun fromDomain(purchase: Purchase): PurchaseDto = PurchaseDto(
            id = purchase.id,
            componentId = purchase.componentId,
            projectId = purchase.projectId,
            supplier = purchase.supplier.name,
            orderNumber = purchase.orderNumber,
            quantity = purchase.quantity,
            unitPrice = purchase.unitPrice,
            shippingCost = purchase.shippingCost,
            currency = purchase.currency,
            purchaseDate = purchase.purchaseDate,
            invoiceUrl = purchase.invoiceUrl,
            notes = purchase.notes,
            createdAt = purchase.createdAt
        )
    }
}
