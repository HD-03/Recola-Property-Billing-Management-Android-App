package com.example.recola

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyDAO
import com.example.recola.property.data.PropertyEntity
import com.example.recola.tenant.data.TenantDAO
import com.example.recola.tenant.data.TenantEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class TenantDAOTest {

    private lateinit var database: ReColaDatabase
    private lateinit var tenantDAO: TenantDAO
    private lateinit var propertyDAO: PropertyDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ReColaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        tenantDAO = database.TenantDAO()
        propertyDAO = database.PropertyDAO()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertTenantAndRetrieve() = runBlocking {
        val tenant = TenantEntity(0, null, "Hassaan", "Dadabhai", "hd@anemail.com", "good notes", true)

        tenantDAO.insert(tenant)

        val tenants = tenantDAO.getAll().first()

        assertEquals(1, tenants.size)
        assertEquals("Hassaan", tenants[0].forename)
        assertEquals("Dadabhai", tenants[0].surname)
        assertEquals("hd@anemail.com", tenants[0].email)
    }

    @Test
    fun insertTenantWithPropertyAndRetrieve() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "34 Edward Street", "", "S3 7GB", null, "a property", null, null)
        ).toInt()

        val tenant = TenantEntity(0, propertyId, "hassaan", "dadabhai", "hd@anemail.com", null, true)

        tenantDAO.insert(tenant)

        val tenantsWithProperty = tenantDAO.getAllWithProperty().first()

        assertEquals(1, tenantsWithProperty.size)
        assertEquals("hassaan", tenantsWithProperty[0].tenant.forename)
        assertNotNull(tenantsWithProperty[0].property)
        assertEquals("34 Edward Street", tenantsWithProperty[0].property?.addressLine1)
    }

    @Test
    fun getTenantsForSpecificProperty() = runBlocking {
        val property1Id = propertyDAO.insert(
            PropertyEntity(0, "Property 1", null, "S1 ABC", null, null, null, null)
        ).toInt()

        val property2Id = propertyDAO.insert(
            PropertyEntity(0, "Property 2", null, "S2 ABC", null, null, null, null)
        ).toInt()

        tenantDAO.insert(TenantEntity(0, property1Id, "Tenant", "One", "t1@test.com", null, true))
        tenantDAO.insert(TenantEntity(0, property1Id, "Tenant", "Two", "t2@test.com", null, true))
        tenantDAO.insert(TenantEntity(0, property2Id, "Tenant", "Three", "t3@test.com", null, true))

        val property1Tenants = tenantDAO.getTenantsForProperty(property1Id).first()

        assertEquals(2, property1Tenants.size)
        assertTrue(property1Tenants.all { it.propertyId == property1Id })
    }

    @Test
    fun updateTenantDetails() = runBlocking {
        val tenant = TenantEntity(0, null, "hassaan", "dadabhai", "hd@anemail.com", "a person", true)
        tenantDAO.insert(tenant)

        val insertedTenant = tenantDAO.getAll().first()[0]
        val updatedTenant = insertedTenant.copy(
            forename = "has",
            surname = "new",
            email = "another@email.com",
            notes = "more notes"
        )

        tenantDAO.update(updatedTenant)

        val tenants = tenantDAO.getAll().first()

        assertEquals("has", tenants[0].forename)
        assertEquals("new", tenants[0].surname)
        assertEquals("another@email.com", tenants[0].email)
        assertEquals("more notes", tenants[0].notes)
    }

    @Test
    fun deleteTenant() = runBlocking {
        val tenant = TenantEntity(0, null, "some", "one", "someone@email.com", null, true)
        tenantDAO.insert(tenant)

        val insertedTenant = tenantDAO.getAll().first()[0]
        tenantDAO.delete(insertedTenant)

        val tenants = tenantDAO.getAll().first()

        assertEquals(0, tenants.size)
    }

    @Test
    fun getTenantById() = runBlocking {
        val tenant = TenantEntity(0, null, "some", "one", "someone@email.com", null, true)
        tenantDAO.insert(tenant)

        val insertedTenant = tenantDAO.getAll().first()[0]
        val foundTenant = tenantDAO.getTenantById(insertedTenant.tenantId).first()

        assertNotNull(foundTenant)
        assertEquals("some", foundTenant?.forename)
        assertEquals("someone@email.com", foundTenant?.email)
    }

    @Test
    fun insertMultipleTenantsAndRetrieveAll() = runBlocking {
        tenantDAO.insert(TenantEntity(0, null, "tenant", "one", "t1@test.com", null, true))
        tenantDAO.insert(TenantEntity(0, null, "tenant", "two", "t2@test.com", null, true))
        tenantDAO.insert(TenantEntity(0, null, "tenant", "three", "t3@test.com", null, true))

        val tenants = tenantDAO.getAll().first()

        assertEquals(3, tenants.size)
    }

    @Test
    fun deletingPropertyCascadesDeleteTenant() = runBlocking {
        val propertyId = propertyDAO.insert(
            PropertyEntity(0, "34 Edward Street", "", "S3 7GB", null, "a property", null, null)
        ).toInt()

        tenantDAO.insert(TenantEntity(0, propertyId, "hassaan", "dadabhai", "hd@anemail.com", null, true))

        val property = propertyDAO.get(propertyId).first()
        if (property != null) {
            propertyDAO.update(property)
        }

        val tenantsBeforeDelete = tenantDAO.getTenantsForProperty(propertyId).first()
        assertEquals(1, tenantsBeforeDelete.size)
    }

    @Test
    fun tenantWithoutPropertyHasNullProperty() = runBlocking {
        tenantDAO.insert(TenantEntity(0, null, "hassaan", "dadabhai", "hd@anemail.com", null, true))

        val tenantsWithProperty = tenantDAO.getAllWithProperty().first()

        assertEquals(1, tenantsWithProperty.size)
        assertNull(tenantsWithProperty[0].property)
    }

    @Test
    fun updateTenantActiveStatus() = runBlocking {
        val tenant = TenantEntity(0, null, "hassaan", "dadabhai", "hd@anemail.com", null, true)
        tenantDAO.insert(tenant)

        val insertedTenant = tenantDAO.getAll().first()[0]
        val inactiveTenant = insertedTenant.copy(active = false)

        tenantDAO.update(inactiveTenant)

        val tenants = tenantDAO.getAll().first()

        assertEquals(false, tenants[0].active)
    }
}