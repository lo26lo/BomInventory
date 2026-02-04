package com.bominventory.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.bominventory.data.local.dao.ComponentDao
import com.bominventory.data.local.dao.ProjectDao
import com.bominventory.data.local.dao.PurchaseDao
import com.bominventory.data.local.dao.SupplierDao
import com.bominventory.data.local.entity.ComponentEntity
import com.bominventory.data.local.entity.ProjectComponentEntity
import com.bominventory.data.local.entity.ProjectEntity
import com.bominventory.data.local.entity.PurchaseEntity
import com.bominventory.data.local.entity.SupplierEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ComponentEntity::class,
        ProjectEntity::class,
        PurchaseEntity::class,
        ProjectComponentEntity::class,
        SupplierEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BomDatabase : RoomDatabase() {
    
    abstract fun componentDao(): ComponentDao
    abstract fun projectDao(): ProjectDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun supplierDao(): SupplierDao
    
    companion object {
        private const val DATABASE_NAME = "bom_inventory.db"
        
        @Volatile
        private var INSTANCE: BomDatabase? = null
        
        fun getInstance(context: Context): BomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        private fun buildDatabase(context: Context): BomDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                BomDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(DatabaseCallback())
                .build()
        }
    }
    
    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            
            // Pre-populate suppliers
            CoroutineScope(Dispatchers.IO).launch {
                INSTANCE?.supplierDao()?.insertSuppliers(
                    listOf(
                        SupplierEntity(
                            id = "DIGIKEY",
                            name = "Digikey",
                            website = "https://www.digikey.com",
                            apiKey = null,
                            isEnabled = true
                        ),
                        SupplierEntity(
                            id = "MOUSER",
                            name = "Mouser",
                            website = "https://www.mouser.com",
                            apiKey = null,
                            isEnabled = true
                        ),
                        SupplierEntity(
                            id = "LCSC",
                            name = "LCSC",
                            website = "https://www.lcsc.com",
                            apiKey = null,
                            isEnabled = true
                        ),
                        SupplierEntity(
                            id = "ALIEXPRESS",
                            name = "AliExpress",
                            website = "https://www.aliexpress.com",
                            apiKey = null,
                            isEnabled = true
                        ),
                        SupplierEntity(
                            id = "OTHER",
                            name = "Autre",
                            website = null,
                            apiKey = null,
                            isEnabled = true
                        )
                    )
                )
            }
        }
    }
}
