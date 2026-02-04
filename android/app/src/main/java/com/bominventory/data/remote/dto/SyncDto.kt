package com.bominventory.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncRequest(
    @SerialName("last_sync")
    val lastSync: Long,
    val components: List<ComponentDto> = emptyList(),
    val projects: List<ProjectDto> = emptyList(),
    val purchases: List<PurchaseDto> = emptyList()
)

@Serializable
data class SyncResponse(
    val success: Boolean,
    @SerialName("sync_timestamp")
    val syncTimestamp: Long,
    val components: List<ComponentDto> = emptyList(),
    val projects: List<ProjectDto> = emptyList(),
    val purchases: List<PurchaseDto> = emptyList(),
    val conflicts: List<SyncConflict> = emptyList()
)

@Serializable
data class SyncConflict(
    val type: String,  // "component", "project", "purchase"
    val id: Long,
    @SerialName("local_data")
    val localData: String,
    @SerialName("remote_data")
    val remoteData: String
)
