package com.bominventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey
    val id: String,  // DIGIKEY, MOUSER, etc.
    val name: String,
    val website: String?,
    val apiKey: String?,
    val isEnabled: Boolean = true
)
