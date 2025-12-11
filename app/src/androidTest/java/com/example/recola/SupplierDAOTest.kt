package com.example.recola

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recola.data.ReColaDatabase
import com.example.recola.supplier.data.SupplierDAO
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import com.example.recola.supplier.data.UtilitySupplierEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class SupplierDAOTest {

    private lateinit var database: ReColaDatabase
    private lateinit var supplierDAO: SupplierDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ReColaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        supplierDAO = database.SupplierDAO()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertSupplierAndCheck() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "British Gas", "Gas provider", "contact@britishgas.com")
        ).toInt()

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals(1, suppliers.size)
        assertEquals("British Gas", suppliers[0].supplier.name)
        assertEquals("contact@britishgas.com", suppliers[0].supplier.contactEmail)
    }

    @Test
    fun insertSupplierWithAUtilityAndCheck() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Electric Co", "Electric provider", "contact@electric.com")
        ).toInt()

        supplierDAO.insertUtilityLink(
            UtilitySupplierEntity(0, Utility.Electric, supplierId)
        )

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals(1, suppliers.size)
        assertEquals("Electric Co", suppliers[0].supplier.name)
        assertEquals(1, suppliers[0].utilities.size)
        assertEquals(Utility.Electric, suppliers[0].utilities[0].utility)
    }

    @Test
    fun insertSupplierWithMultipleUtilitiesAndCheck() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Utility God ", "Provides all utilities", "god@utility.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, supplierId))
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Electric, supplierId))
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Water, supplierId))

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals(1, suppliers.size)
        assertEquals(3, suppliers[0].utilities.size)
    }

    @Test
    fun filterSuppliersByUtility() = runBlocking {
        val gasId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Gas Corp", "Gas only", "gas@corp.com")
        ).toInt()
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, gasId))

        val electricId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Electric Corp", "Electric only", "electric@corp.com")
        ).toInt()
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Electric, electricId))

        val gasSuppliers = supplierDAO.getSuppliersByUtility(Utility.Gas).first()

        assertEquals(1, gasSuppliers.size)
        assertEquals("Gas Corp", gasSuppliers[0].supplier.name)
    }

    @Test
    fun updateSupplierDetails() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Some name", "some notes", "old@email.com")
        ).toInt()

        supplierDAO.updateSupplierDetails(supplierId, "more notes", "another@email.com")

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals("more notes", suppliers[0].supplier.notes)
        assertEquals("another@email.com", suppliers[0].supplier.contactEmail)
        assertEquals("Some name", suppliers[0].supplier.name)
    }

    @Test
    fun deleteSupplierRemovesSupplier() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "going to be deleted", "going to be deleted", "goingtobe@deleted.com")
        ).toInt()

        supplierDAO.deleteSupplier(supplierId)

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals(0, suppliers.size)
    }

    @Test
    fun deleteSupplierCascadesUtilityLinks() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "going to be deleted", "definitely going to be deleted", "goingtobe@deleted.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, supplierId))
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Electric, supplierId))

        supplierDAO.deleteSupplier(supplierId)

        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()

        assertEquals(0, utilities.size)
    }

    @Test
    fun getUtilitiesForSpecificSupplier() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "Test Supplier", "Testing", "test@test.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Broadband, supplierId))
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Telephone, supplierId))

        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()

        assertEquals(2, utilities.size)
        assertTrue(utilities.any { it.utility == Utility.Broadband })
        assertTrue(utilities.any { it.utility == Utility.Telephone })
    }

    @Test
    fun insertMultipleSuppliersAndRetrieveAll() = runBlocking {
        supplierDAO.insertSupplier(SupplierEntity(0, "Supplier 1", "First", "one@test.com"))
        supplierDAO.insertSupplier(SupplierEntity(0, "Supplier 2", "Second", "two@test.com"))
        supplierDAO.insertSupplier(SupplierEntity(0, "Supplier 3", "Third", "three@test.com"))

        val suppliers = supplierDAO.getAllSuppliers().first()

        assertEquals(3, suppliers.size)
    }

    @Test
    fun filterByUtilityReturnsOnlyMatchingSuppliers() = runBlocking {
        val gasId1 = supplierDAO.insertSupplier(
            SupplierEntity(0, "Gas One", "gas number 1", "gas1@test.com")
        ).toInt()
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, gasId1))

        val gasId2 = supplierDAO.insertSupplier(
            SupplierEntity(0, "Gas Two", "gas number 2", "gas2@test.com")
        ).toInt()
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, gasId2))

        val waterId = supplierDAO.insertSupplier(
            SupplierEntity(0, "water company", "simply water", "water@test.com")
        ).toInt()
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Water, waterId))

        val gasSuppliers = supplierDAO.getSuppliersByUtility(Utility.Gas).first()

        assertEquals(2, gasSuppliers.size)
        assertTrue(gasSuppliers.all { supplier ->
            supplier.utilities.any { it.utility == Utility.Gas }
        })
    }

    @Test
    fun deleteUtilityLinksForSupplier() = runBlocking {
        val supplierId = supplierDAO.insertSupplier(
            SupplierEntity(0, "lots of services", "a few utilities", "few@utilities.com")
        ).toInt()

        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Gas, supplierId))
        supplierDAO.insertUtilityLink(UtilitySupplierEntity(0, Utility.Electric, supplierId))

        supplierDAO.deleteUtilityLinksForSupplier(supplierId)

        val utilities = supplierDAO.getUtilitiesBySupplier(supplierId).first()

        assertEquals(0, utilities.size)
    }
}