package com.bominventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bominventory.data.local.entity.SupplierEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    
    @Query("SELECT * FROM suppliers ORDER BY name")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>
    
    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getSupplierById(id: String): SupplierEntity?
    
    @Query("SELECT * FROM suppliers WHERE isEnabled = 1")
    fun getEnabledSuppliers(): Flow<List<SupplierEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(suppliers: List<SupplierEntity>)
    
    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)
    
    @Query("UPDATE suppliers SET apiKey = :apiKey WHERE id = :id")
    suspend fun updateApiKey(id: String, apiKey: String?)
    
    @Query("UPDATE suppliers SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)
}
