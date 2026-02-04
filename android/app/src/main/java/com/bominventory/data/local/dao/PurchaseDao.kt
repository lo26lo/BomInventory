package com.bominventory.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bominventory.data.local.entity.PurchaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {
    
    @Query("SELECT * FROM purchases ORDER BY purchaseDate DESC")
    fun getAllPurchases(): Flow<List<PurchaseEntity>>
    
    @Query("SELECT * FROM purchases WHERE id = :id")
    suspend fun getPurchaseById(id: Long): PurchaseEntity?
    
    @Query("SELECT * FROM purchases WHERE componentId = :componentId ORDER BY purchaseDate DESC")
    fun getPurchasesByComponent(componentId: Long): Flow<List<PurchaseEntity>>
    
    @Query("SELECT * FROM purchases WHERE projectId = :projectId ORDER BY purchaseDate DESC")
    fun getPurchasesByProject(projectId: Long): Flow<List<PurchaseEntity>>
    
    @Query("SELECT * FROM purchases WHERE supplier = :supplier ORDER BY purchaseDate DESC")
    fun getPurchasesBySupplier(supplier: String): Flow<List<PurchaseEntity>>
    
    @Query("""
        SELECT * FROM purchases 
        WHERE purchaseDate BETWEEN :startDate AND :endDate
        ORDER BY purchaseDate DESC
    """)
    fun getPurchasesByDateRange(startDate: Long, endDate: Long): Flow<List<PurchaseEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchases(purchases: List<PurchaseEntity>): List<Long>
    
    @Update
    suspend fun updatePurchase(purchase: PurchaseEntity)
    
    @Delete
    suspend fun deletePurchase(purchase: PurchaseEntity)
    
    @Query("SELECT SUM(quantity * unitPrice + shippingCost) FROM purchases")
    fun getTotalSpent(): Flow<Double?>
    
    @Query("""
        SELECT SUM(quantity * unitPrice + shippingCost) 
        FROM purchases 
        WHERE supplier = :supplier
    """)
    fun getTotalSpentBySupplier(supplier: String): Flow<Double?>
}
