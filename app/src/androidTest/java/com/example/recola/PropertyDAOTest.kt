package com.example.recola

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.BillPaymentEntity
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyDAO
import com.example.recola.bill.data.BillDao
import com.example.recola.bill.data.BillPaymentDao
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertySupplierCrossRef
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class PropertyDAOTest {

    private lateinit var database: ReColaDatabase
    private lateinit var propertyDAO: PropertyDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ReColaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        propertyDAO = database.PropertyDAO()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertPropertyAndRetrieve() = runBlocking {
        val property = PropertyEntity(
            0, "some street", "flat 1", "S3 7GB",
            null, "some notes", null, null
        )

        val propertyId = propertyDAO.insert(property)

        val properties = propertyDAO.getAll().first()

        assertEquals(1, properties.size)
        assertEquals("some street", properties[0].addressLine1)
        assertEquals("S3 7GB", properties[0].postcode)
    }

    @Test
    fun getPropertyById() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val property = propertyDAO.get(propertyId).first()

        assertNotNull(property)
        assertEquals("some street", property?.addressLine1)
    }

    @Test
    fun updatePropertyDetails() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, "old notes", null, null)
        ).toInt()

        val property = propertyDAO.get(propertyId).first()
        val updatedProperty = property?.copy(notes = "new notes")

        if (updatedProperty != null) {
            propertyDAO.update(updatedProperty)
        }

        val result = propertyDAO.get(propertyId).first()

        assertEquals("new notes", result?.notes)
        assertEquals("some street", result?.addressLine1)
    }

    @Test
    fun updatePropertyCoordinates() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        )

        propertyDAO.updateCoordinates(propertyId, 53.3811, -1.4701)

        val property = propertyDAO.get(propertyId.toInt()).first()

        assertEquals(53.3811, property?.latitude ?: 0.0, 0.0001)
        assertEquals(-1.4701, property?.longitude ?: 0.0, 0.0001)
    }

    @Test
    fun getPropertyWithTenants() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val tenantDAO = database.TenantDAO()
        tenantDAO.insert(TenantEntity(0, propertyId, "some", "one", "some@one.com", null, true))
        tenantDAO.insert(TenantEntity(0, propertyId, "another", "one", "another@one.com", null, true))

        val propertyWithTenants = propertyDAO.getPropertyWithTenants(propertyId).first()

        assertNotNull(propertyWithTenants)
        assertEquals(2, propertyWithTenants?.tenants?.size)
    }

    @Test
    fun getPropertyWithSuppliers() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val supplierDAO = database.SupplierDAO()
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "some supplier", "some notes", "some@supplier.com")
        ).toInt()

        supplierDAO.insertUtilityLink(
            UtilitySupplierEntity(0, Utility.Gas, supplierId)
        )

        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()
        val actualUtilitySupplierId = utilities[0].utilitySupplierId

        propertyDAO.insertPropertySupplier(
            PropertySupplierCrossRef(actualUtilitySupplierId, propertyId)
        )

        val propertyWithSuppliers = propertyDAO.getPropertyWithSuppliers(propertyId).first()

        assertNotNull(propertyWithSuppliers)
        assertEquals(1, propertyWithSuppliers?.suppliers?.size)
        assertEquals(Utility.Gas, propertyWithSuppliers?.suppliers?.get(0)?.utility)
    }

    @Test
    fun getPropertyWithSuppliersAndTenants() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val tenantDAO = database.TenantDAO()
        tenantDAO.insert(TenantEntity(0, propertyId, "some", "one", "some@one.com", null, true))

        val supplierDAO = database.SupplierDAO()
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "some supplier", "some notes", "some@supplier.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Electric, supplierId))
        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()
        val utilitySupplierId = utilities[0].utilitySupplierId

        propertyDAO.insertPropertySupplier(
            PropertySupplierCrossRef(utilitySupplierId, propertyId)
        )

        val result = propertyDAO.getPropertyWithSuppliersAndTenants(propertyId).first()

        assertNotNull(result)
        assertEquals(1, result?.tenants?.size)
        assertEquals(1, result?.suppliers?.size)
    }

    @Test
    fun deletePropertySuppliers() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val supplierDAO = database.SupplierDAO()
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "some supplier", "some notes", "some@supplier.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Water, supplierId))
        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()
        val utilitySupplierId = utilities[0].utilitySupplierId

        propertyDAO.insertPropertySupplier(
            PropertySupplierCrossRef(utilitySupplierId, propertyId)
        )

        propertyDAO.deletePropertySuppliers(propertyId)

        val propertyWithSuppliers = propertyDAO.getPropertyWithSuppliers(propertyId).first()

        assertEquals(0, propertyWithSuppliers?.suppliers?.size)
    }

    @Test
    fun insertMultiplePropertiesAndRetrieveAll() = runBlocking {
        propertyDAO.insert(PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null))
        propertyDAO.insert(PropertyEntity(0, "another street", null, "S1 1AA", null, null, null, null))
        propertyDAO.insert(PropertyEntity(0, "third street", null, "S2 2BB", null, null, null, null))

        val properties = propertyDAO.getAll().first()

        assertEquals(3, properties.size)
    }

    @Test
    fun getPropertiesWithComputedBillsNoSearch() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val properties = propertyDAO.getPropertiesWithComputedBills(null).first()

        assertEquals(1, properties.size)
        assertEquals("some street", properties[0].addressLine1)
    }

    @Test
    fun getPropertiesWithComputedBillsWithSearch() = runBlocking {
        propertyDAO.insert(PropertyEntity(0, "searchable street", null, "S3 7GB", null, null, null, null))
        propertyDAO.insert(PropertyEntity(0, "another street", null, "S1 1AA", null, null, null, null))

        val properties = propertyDAO.getPropertiesWithComputedBills("searchable").first()

        assertEquals(1, properties.size)
        assertEquals("searchable street", properties[0].addressLine1)
    }

    @Test
    fun propertyWithOutstandingBillsShowsTrue() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val supplierDAO = database.SupplierDAO()
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "some supplier", "some notes", "some@supplier.com")
        ).toInt()

        val billDAO = database.BillDao()
        billDAO.insert(
            BillEntity(1, propertyId, supplierId, Utility.Gas, 100.0, "Dec 1 2025", null, null)
        )

        val tenantDAO = database.TenantDAO()
        tenantDAO.insert(TenantEntity(0, propertyId, "some", "one", "some@one.com", null, true))
        val tenant = tenantDAO.getTenantsForProperty(propertyId).first()[0]

        val billPaymentDAO = database.BillPaymentDao()
        billPaymentDAO.insert(
            BillPaymentEntity(1, tenant.tenantId, false, "Dec 1 2025", "")
        )

        val properties = propertyDAO.getPropertiesWithComputedBills(null).first()
        val property = properties.find { it.propertyId == propertyId }

        assertTrue(property?.hasOutstandingBills ?: false)
    }

    @Test
    fun propertyWithPaidBillsShowsFalse() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "some street", null, "S3 7GB", null, null, null, null)
        ).toInt()

        val supplierDAO = database.SupplierDAO()
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "some supplier", "some notes", "some@supplier.com")
        ).toInt()

        val billDAO = database.BillDao()
        billDAO.insert(
            BillEntity(1, propertyId, supplierId, Utility.Electric, 50.0, "Dec 1 2025", null, null)
        )

        val tenantDAO = database.TenantDAO()
        tenantDAO.insert(TenantEntity(0, propertyId, "some", "one", "some@one.com", null, true))
        val tenant = tenantDAO.getTenantsForProperty(propertyId).first()[0]

        val billPaymentDAO = database.BillPaymentDao()
        billPaymentDAO.insert(
            BillPaymentEntity(1, tenant.tenantId, true, "Dec 1 2025", "")
        )

        val properties = propertyDAO.getPropertiesWithComputedBills(null).first()
        val property = properties.find { it.propertyId == propertyId }

        assertFalse(property?.hasOutstandingBills ?: true)
    }
}