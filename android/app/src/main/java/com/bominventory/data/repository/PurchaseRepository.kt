package com.bominventory.data.repository

import com.bominventory.domain.model.Purchase
import com.bominventory.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

interface PurchaseRepository {
    fun getAllPurchases(): Flow<List<Purchase>>
    fun getPurchasesByComponent(componentId: Long): Flow<List<Purchase>>
    fun getPurchasesByProject(projectId: Long): Flow<List<Purchase>>
    fun getPurchasesBySupplier(supplier: Supplier): Flow<List<Purchase>>
    fun getPurchasesByDateRange(startDate: Long, endDate: Long): Flow<List<Purchase>>
    suspend fun insertPurchase(purchase: Purchase): Long
    suspend fun insertPurchases(purchases: List<Purchase>): List<Long>
    suspend fun updatePurchase(purchase: Purchase)
    suspend fun deletePurchase(purchase: Purchase)
    fun getTotalSpent(): Flow<Double?>
    fun getTotalSpentBySupplier(supplier: Supplier): Flow<Double?>
}
