package com.bominventory.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.bominventory.data.local.entity.ProjectComponentEntity
import com.bominventory.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>
    
    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?
    
    @Query("SELECT * FROM projects WHERE id = :id")
    fun getProjectByIdFlow(id: Long): Flow<ProjectEntity?>
    
    @Query("SELECT * FROM projects WHERE status = :status ORDER BY name")
    fun getProjectsByStatus(status: String): Flow<List<ProjectEntity>>
    
    @Query("""
        SELECT * FROM projects 
        WHERE name LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%'
        ORDER BY name
    """)
    fun searchProjects(query: String): Flow<List<ProjectEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long
    
    @Update
    suspend fun updateProject(project: ProjectEntity)
    
    @Delete
    suspend fun deleteProject(project: ProjectEntity)
    
    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)
    
    // Project-Component relationships
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjectComponent(projectComponent: ProjectComponentEntity)
    
    @Query("DELETE FROM project_components WHERE projectId = :projectId AND componentId = :componentId")
    suspend fun removeComponentFromProject(projectId: Long, componentId: Long)
    
    @Query("SELECT * FROM project_components WHERE projectId = :projectId")
    suspend fun getProjectComponents(projectId: Long): List<ProjectComponentEntity>
    
    @Query("SELECT COUNT(*) FROM projects")
    fun getProjectCount(): Flow<Int>
}
