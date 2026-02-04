package com.bominventory.data.repository

import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import kotlinx.coroutines.flow.Flow

interface ComponentRepository {
    fun getAllComponents(): Flow<List<Component>>
    fun getComponentById(id: Long): Flow<Component?>
    fun searchComponents(query: String): Flow<List<Component>>
    fun getComponentsByCategory(category: ComponentCategory): Flow<List<Component>>
    fun getLowStockComponents(): Flow<List<Component>>
    suspend fun insertComponent(component: Component): Long
    suspend fun insertComponents(components: List<Component>): List<Long>
    suspend fun updateComponent(component: Component)
    suspend fun updateQuantity(componentId: Long, amount: Int)
    suspend fun deleteComponent(id: Long)
    suspend fun syncWithServer()
}
