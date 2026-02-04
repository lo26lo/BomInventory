package com.bominventory.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bominventory.data.local.entity.ComponentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComponentDao {
    
    @Query("SELECT * FROM components ORDER BY updatedAt DESC")
    fun getAllComponents(): Flow<List<ComponentEntity>>
    
    @Query("SELECT * FROM components WHERE id = :id")
    suspend fun getComponentById(id: Long): ComponentEntity?
    
    @Query("SELECT * FROM components WHERE id = :id")
    fun getComponentByIdFlow(id: Long): Flow<ComponentEntity?>
    
    @Query("""
        SELECT * FROM components 
        WHERE name LIKE '%' || :query || '%' 
        OR mpn LIKE '%' || :query || '%' 
        OR sku LIKE '%' || :query || '%'
        OR description LIKE '%' || :query || '%'
        ORDER BY name
    """)
    fun searchComponents(query: String): Flow<List<ComponentEntity>>
    
    @Query("SELECT * FROM components WHERE category = :category ORDER BY name")
    fun getComponentsByCategory(category: String): Flow<List<ComponentEntity>>
    
    @Query("SELECT * FROM components WHERE quantity <= minQuantity")
    fun getLowStockComponents(): Flow<List<ComponentEntity>>
    
    @Query("SELECT * FROM components WHERE syncStatus = :status")
    suspend fun getComponentsBySyncStatus(status: String): List<ComponentEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponent(component: ComponentEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponents(components: List<ComponentEntity>): List<Long>
    
    @Update
    suspend fun updateComponent(component: ComponentEntity)
    
    @Query("UPDATE components SET quantity = quantity + :amount, updatedAt = :timestamp WHERE id = :componentId")
    suspend fun updateQuantity(componentId: Long, amount: Int, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE components SET syncStatus = :status WHERE id = :componentId")
    suspend fun updateSyncStatus(componentId: Long, status: String)
    
    @Delete
    suspend fun deleteComponent(component: ComponentEntity)
    
    @Query("DELETE FROM components WHERE id = :id")
    suspend fun deleteComponentById(id: Long)
    
    @Query("SELECT COUNT(*) FROM components")
    fun getComponentCount(): Flow<Int>
    
    @Query("SELECT SUM(quantity) FROM components")
    fun getTotalQuantity(): Flow<Int?>
}
