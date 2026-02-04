package com.bominventory.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bominventory.domain.model.Purchase
import com.bominventory.domain.model.Supplier
import com.bominventory.domain.model.SyncStatus

@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = ComponentEntity::class,
            parentColumns = ["id"],
            childColumns = ["componentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("componentId"),
        Index("projectId")
    ]
)
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val componentId: Long,
    val projectId: Long?,
    val supplier: String,
    val orderNumber: String?,
    val quantity: Int,
    val unitPrice: Double,
    val shippingCost: Double,
    val currency: String,
    val purchaseDate: Long,
    val invoiceUrl: String?,
    val notes: String?,
    val syncStatus: String,
    val createdAt: Long
) {
    fun toDomain(): Purchase = Purchase(
        id = id,
        componentId = componentId,
        projectId = projectId,
        supplier = Supplier.valueOf(supplier),
        orderNumber = orderNumber,
        quantity = quantity,
        unitPrice = unitPrice,
        shippingCost = shippingCost,
        currency = currency,
        purchaseDate = purchaseDate,
        invoiceUrl = invoiceUrl,
        notes = notes,
        syncStatus = SyncStatus.valueOf(syncStatus),
        createdAt = createdAt
    )
    
    companion object {
        fun fromDomain(purchase: Purchase): PurchaseEntity = PurchaseEntity(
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
            syncStatus = purchase.syncStatus.name,
            createdAt = purchase.createdAt
        )
    }
}
