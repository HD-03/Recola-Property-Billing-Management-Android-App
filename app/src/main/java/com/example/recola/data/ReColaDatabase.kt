package com.example.recola.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.BillPaymentEntity
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.PropertyDAO
import com.example.recola.property.data.relations.PropertySupplierCrossRef
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.data.TenantDao


@Database(entities = [PropertyEntity::class, TenantEntity::class, SupplierEntity::class, UtilitySupplierEntity::class, BillEntity::class, BillPaymentEntity::class, PropertySupplierCrossRef::class], version = 3, exportSchema = false)
abstract class ReColaDatabase : RoomDatabase() {
    abstract fun propertyDAO(): PropertyDAO
    abstract fun tenantDao(): TenantDao
    companion object {
        private const val DB_NAME = "recola_db"

        private fun buildDatabase(context: Context) = Room.databaseBuilder( context, ReColaDatabase::class.java, DB_NAME).fallbackToDestructiveMigration().build()

        @Volatile private var thisDB: ReColaDatabase? = null

        fun getDB(context: Context): ReColaDatabase = thisDB ?: synchronized(this) {
            thisDB ?: buildDatabase(context).also {thisDB = it}
        }
    }
}