package com.example.recola.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.BillPaymentEntity
import com.example.recola.bill.data.BillDao
import com.example.recola.bill.data.BillPaymentDao
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.data.converters.AppTypeConverters
import com.example.recola.landlord.data.LandlordDAO
import com.example.recola.landlord.data.LandlordEntity
import com.example.recola.property.data.PropertyDAO
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertySupplierCrossRef
import com.example.recola.supplier.data.SupplierDAO
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantDAO
import com.example.recola.tenant.data.TenantEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Database(entities = [PropertyEntity::class, TenantEntity::class, SupplierEntity::class, UtilitySupplierEntity::class, BillEntity::class, BillPaymentEntity::class, PropertySupplierCrossRef::class, LandlordEntity::class, InvoiceEntity::class], version = 11, exportSchema = false)
@TypeConverters(AppTypeConverters::class)
abstract class ReColaDatabase : RoomDatabase() {
    abstract fun PropertyDAO(): PropertyDAO
    abstract fun TenantDAO(): TenantDAO
    abstract fun SupplierDAO(): SupplierDAO
    abstract fun BillDao(): BillDao
    abstract fun BillPaymentDao(): BillPaymentDao
    abstract fun LandlordDAO(): LandlordDAO
    companion object {
        private const val DB_NAME = "recola_db"

        private fun buildDatabase(context: Context) = Room.databaseBuilder( context, ReColaDatabase::class.java, DB_NAME).fallbackToDestructiveMigration().addCallback(seedDatabaseCallback(context)).build()

        @Volatile private var thisDB: ReColaDatabase? = null

        private fun seedDatabaseCallback(context: Context) : Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        val supplierDao = getDB(context).SupplierDAO()
                        val suppliers = listOf(
                            SupplierEntity(0, "Electricity Co", "electric", "contact@electric.com"),
                            SupplierEntity(0, "Water Works", "water", "contact@water.com"),
                            SupplierEntity(0, "Gas Corp", "gas", "contact@gas.com"),
                            SupplierEntity(0, "Utility God", "all utilities", "contact@utilityGod.com")

                        )
                        for (supplier in suppliers) {
                            supplierDao.insertSupplier(supplier)
                        }

                        val utilitySuppliers = listOf(
                            UtilitySupplierEntity(0, Utility.Electric, 1),
                            UtilitySupplierEntity(0, Utility.Water, 2),
                            UtilitySupplierEntity(0, Utility.Gas, 3),
                            UtilitySupplierEntity(0, Utility.Gas, 4),
                            UtilitySupplierEntity(0, Utility.Water, 4),
                            UtilitySupplierEntity(0, Utility.Electric, 4),
                            UtilitySupplierEntity(0, Utility.Telephone, 4),
                            UtilitySupplierEntity(0, Utility.Broadband, 4)
                        )

                        for (utilitySupplier in utilitySuppliers) {
                            supplierDao.insertUtilityLink(utilitySupplier)
                        }

                        val propertyDao = getDB(context).PropertyDAO()
                        val properties = listOf(
                            PropertyEntity(0, "10 Downing St", "London", "SW1A 2AA", null, null, null, null),
                            PropertyEntity(0, "34 Edward Street", "", "S3 7GB", null, "Student Accommodation", null, null),
                            PropertyEntity(0, "32 Leavygreave Rd", "Sheffield", "S3 7RD", null, null, null, null),
                            PropertyEntity(0, "29 Rockingham St", "Sheffield", "S1 4WB", null, null, null, null),
                            PropertyEntity(0, "1600 Pennsylvania Ave", "Washington", "20500", null, null, null, null)
                        )
                        for (property in properties) {
                            propertyDao.insert(property)
                        }

                        val tenantDao = getDB(context).TenantDAO()
                        val tenants = listOf(
                            TenantEntity(0, 1, "Bob", "Smith", "joshua07875@gmail.com", "", true ),
                            TenantEntity(0, 1, "Lisa", "Smith", "lisa.smith@email.com", "", true)
                        )
                        for (tenant in tenants) {
                            tenantDao.insert(tenant)
                        }

                        val billDao = getDB(context).BillDao()
                        val bills = listOf(
                            BillEntity(0, 1, 1, Utility.Electric, 50.0, LocalDate.of(2026, 6, 13), false, LocalDate.of(2026, 6, 5), null, null)
                        )

                        for (bill in bills) {
                            billDao.insert(bill)
                        }

                        val billPaymentDao = getDB(context).BillPaymentDao()
                        val billPayments = listOf(
                            BillPaymentEntity(1, 1, false, "", "")
                        )

                        for (billPayment in billPayments) {
                            billPaymentDao.insert(billPayment)
                        }

                        val propertySupplierRefs = listOf(
                            PropertySupplierCrossRef(1, 1),
                            PropertySupplierCrossRef(1, 2),
                            PropertySupplierCrossRef(2, 1),
                            PropertySupplierCrossRef(2, 3)
                        )

                        for (ref in propertySupplierRefs) {
                            propertyDao.insertPropertySupplier(ref)
                        }
                    }
                }
            }
        }

        fun getDB(context: Context): ReColaDatabase = thisDB ?: synchronized(this) {
            thisDB ?: buildDatabase(context).also {thisDB = it}
        }
    }
}