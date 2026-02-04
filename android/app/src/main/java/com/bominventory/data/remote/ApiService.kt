package com.bominventory.data.remote

import com.bominventory.data.remote.dto.ComponentDto
import com.bominventory.data.remote.dto.ProjectDto
import com.bominventory.data.remote.dto.PurchaseDto
import com.bominventory.data.remote.dto.SyncRequest
import com.bominventory.data.remote.dto.SyncResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    
    // Components
    @GET("components")
    suspend fun getComponents(
        @Query("updated_after") updatedAfter: Long? = null
    ): Response<List<ComponentDto>>
    
    @GET("components/{id}")
    suspend fun getComponentById(@Path("id") id: Long): Response<ComponentDto>
    
    @POST("components")
    suspend fun createComponent(@Body component: ComponentDto): Response<ComponentDto>
    
    @PUT("components/{id}")
    suspend fun updateComponent(
        @Path("id") id: Long,
        @Body component: ComponentDto
    ): Response<ComponentDto>
    
    @DELETE("components/{id}")
    suspend fun deleteComponent(@Path("id") id: Long): Response<Unit>
    
    // Projects
    @GET("projects")
    suspend fun getProjects(
        @Query("updated_after") updatedAfter: Long? = null
    ): Response<List<ProjectDto>>
    
    @GET("projects/{id}")
    suspend fun getProjectById(@Path("id") id: Long): Response<ProjectDto>
    
    @POST("projects")
    suspend fun createProject(@Body project: ProjectDto): Response<ProjectDto>
    
    @PUT("projects/{id}")
    suspend fun updateProject(
        @Path("id") id: Long,
        @Body project: ProjectDto
    ): Response<ProjectDto>
    
    @DELETE("projects/{id}")
    suspend fun deleteProject(@Path("id") id: Long): Response<Unit>
    
    // Purchases
    @GET("purchases")
    suspend fun getPurchases(
        @Query("updated_after") updatedAfter: Long? = null
    ): Response<List<PurchaseDto>>
    
    @POST("purchases")
    suspend fun createPurchase(@Body purchase: PurchaseDto): Response<PurchaseDto>
    
    // Sync
    @POST("sync")
    suspend fun sync(@Body request: SyncRequest): Response<SyncResponse>
}
