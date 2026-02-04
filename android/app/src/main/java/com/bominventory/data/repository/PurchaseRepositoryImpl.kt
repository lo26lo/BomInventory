package com.bominventory.data.repository

import com.bominventory.data.local.dao.PurchaseDao
import com.bominventory.data.local.entity.PurchaseEntity
import com.bominventory.domain.model.Purchase
import com.bominventory.domain.model.Supplier
import com.bominventory.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseRepositoryImpl(
    private val purchaseDao: PurchaseDao
) : PurchaseRepository {
    
    override fun getAllPurchases(): Flow<List<Purchase>> {
        return purchaseDao.getAllPurchases().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getPurchasesByComponent(componentId: Long): Flow<List<Purchase>> {
        return purchaseDao.getPurchasesByComponent(componentId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getPurchasesByProject(projectId: Long): Flow<List<Purchase>> {
        return purchaseDao.getPurchasesByProject(projectId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getPurchasesBySupplier(supplier: Supplier): Flow<List<Purchase>> {
        return purchaseDao.getPurchasesBySupplier(supplier.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getPurchasesByDateRange(startDate: Long, endDate: Long): Flow<List<Purchase>> {
        return purchaseDao.getPurchasesByDateRange(startDate, endDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun insertPurchase(purchase: Purchase): Long {
        val entity = PurchaseEntity.fromDomain(
            purchase.copy(syncStatus = SyncStatus.PENDING)
        )
        return purchaseDao.insertPurchase(entity)
    }
    
    override suspend fun insertPurchases(purchases: List<Purchase>): List<Long> {
        val entities = purchases.map {
            PurchaseEntity.fromDomain(it.copy(syncStatus = SyncStatus.PENDING))
        }
        return purchaseDao.insertPurchases(entities)
    }
    
    override suspend fun updatePurchase(purchase: Purchase) {
        val entity = PurchaseEntity.fromDomain(purchase)
        purchaseDao.updatePurchase(entity)
    }
    
    override suspend fun deletePurchase(purchase: Purchase) {
        val entity = PurchaseEntity.fromDomain(purchase)
        purchaseDao.deletePurchase(entity)
    }
    
    override fun getTotalSpent(): Flow<Double?> {
        return purchaseDao.getTotalSpent()
    }
    
    override fun getTotalSpentBySupplier(supplier: Supplier): Flow<Double?> {
        return purchaseDao.getTotalSpentBySupplier(supplier.name)
    }
}
