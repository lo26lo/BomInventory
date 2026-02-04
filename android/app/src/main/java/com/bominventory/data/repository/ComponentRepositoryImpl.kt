package com.bominventory.data.repository

import com.bominventory.data.local.dao.ComponentDao
import com.bominventory.data.local.entity.ComponentEntity
import com.bominventory.data.remote.ApiService
import com.bominventory.data.remote.dto.ComponentDto
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ComponentRepositoryImpl(
    private val componentDao: ComponentDao,
    private val apiService: ApiService
) : ComponentRepository {
    
    override fun getAllComponents(): Flow<List<Component>> {
        return componentDao.getAllComponents().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getComponentById(id: Long): Flow<Component?> {
        return componentDao.getComponentByIdFlow(id).map { it?.toDomain() }
    }
    
    override fun searchComponents(query: String): Flow<List<Component>> {
        return componentDao.searchComponents(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getComponentsByCategory(category: ComponentCategory): Flow<List<Component>> {
        return componentDao.getComponentsByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getLowStockComponents(): Flow<List<Component>> {
        return componentDao.getLowStockComponents().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun insertComponent(component: Component): Long {
        val entity = ComponentEntity.fromDomain(
            component.copy(syncStatus = SyncStatus.PENDING)
        )
        return componentDao.insertComponent(entity)
    }
    
    override suspend fun insertComponents(components: List<Component>): List<Long> {
        val entities = components.map { 
            ComponentEntity.fromDomain(it.copy(syncStatus = SyncStatus.PENDING))
        }
        return componentDao.insertComponents(entities)
    }
    
    override suspend fun updateComponent(component: Component) {
        val entity = ComponentEntity.fromDomain(
            component.copy(
                syncStatus = SyncStatus.PENDING,
                updatedAt = System.currentTimeMillis()
            )
        )
        componentDao.updateComponent(entity)
    }
    
    override suspend fun updateQuantity(componentId: Long, amount: Int) {
        componentDao.updateQuantity(componentId, amount)
        componentDao.updateSyncStatus(componentId, SyncStatus.PENDING.name)
    }
    
    override suspend fun deleteComponent(id: Long) {
        componentDao.deleteComponentById(id)
    }
    
    override suspend fun syncWithServer() {
        try {
            // Get pending components
            val pendingComponents = componentDao.getComponentsBySyncStatus(SyncStatus.PENDING.name)
            
            // Upload pending changes
            for (entity in pendingComponents) {
                val dto = ComponentDto.fromDomain(entity.toDomain())
                val response = if (entity.id == 0L) {
                    apiService.createComponent(dto)
                } else {
                    apiService.updateComponent(entity.id, dto)
                }
                
                if (response.isSuccessful) {
                    componentDao.updateSyncStatus(entity.id, SyncStatus.SYNCED.name)
                }
            }
            
            // Download server changes
            val serverComponents = apiService.getComponents()
            if (serverComponents.isSuccessful) {
                serverComponents.body()?.let { components ->
                    val entities = components.map { dto ->
                        ComponentEntity.fromDomain(dto.toDomain())
                    }
                    componentDao.insertComponents(entities)
                }
            }
        } catch (e: Exception) {
            // Handle sync errors - components remain in PENDING state
            e.printStackTrace()
        }
    }
}
