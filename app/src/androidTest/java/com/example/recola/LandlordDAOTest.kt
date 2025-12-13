package com.example.recola

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recola.data.ReColaDatabase
import com.example.recola.landlord.data.LandlordDAO
import com.example.recola.landlord.data.LandlordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class LandlordDAOTest {

    private lateinit var database: ReColaDatabase
    private lateinit var landlordDAO: LandlordDAO

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ReColaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        landlordDAO = database.LandlordDAO()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertLandlordAndRetrieve() = runBlocking {
        val landlord = LandlordEntity(
            0, "some", "one", "some@one.com",
            "07345678900", "website.com", "12345678", "001122"
        )

        landlordDAO.insert(landlord)

        val retrieved = landlordDAO.get().first()

        assertNotNull(retrieved)
        assertEquals("some", retrieved?.forename)
        assertEquals("one", retrieved?.surname)
        assertEquals("some@one.com", retrieved?.emailAddress)
    }

    @Test
    fun updateLandlordDetails() = runBlocking {
        val landlord = LandlordEntity(
            0, "some", "name", "old@email.com",
            "07345678900", "old.com", "12345678", "001122"
        )

        landlordDAO.insert(landlord)

        val inserted = landlordDAO.get().first()
        val updated = inserted?.copy(
            forename = "another",
            surname = "updated",
            emailAddress = "new@email.com"
        )

        if (updated != null) {
            landlordDAO.update(updated)
        }

        val result = landlordDAO.get().first()

        assertEquals("another", result?.forename)
        assertEquals("updated", result?.surname)
        assertEquals("new@email.com", result?.emailAddress)
        assertEquals("07345678900", result?.phoneNumber)
    }

    @Test
    fun getOnceReturnsLandlord() = runBlocking {
        val landlord = LandlordEntity(
            0, "some", "one", "some@one.com",
            "07345678900", "website.com", "12345678", "001122"
        )

        landlordDAO.insert(landlord)

        val retrieved = landlordDAO.getOnce()

        assertNotNull(retrieved)
        assertEquals("some", retrieved?.forename)
    }

    @Test
    fun getReturnsNullWhenNoLandlord() = runBlocking {
        val retrieved = landlordDAO.get().first()

        assertNull(retrieved)
    }

    @Test
    fun getOnceReturnsNullWhenNoLandlord() = runBlocking {
        val retrieved = landlordDAO.getOnce()

        assertNull(retrieved)
    }

    @Test
    fun onlyOneLandlordExists() = runBlocking {
        val landlord1 = LandlordEntity(
            0, "some", "landlord", "first@landlord.com",
            "07345678900", "first.com", "12345678", "001122"
        )

        val landlord2 = LandlordEntity(
            0, "another", "landlord", "second@landlord.com",
            "07345678901", "second.com", "87654321", "221100"
        )

        landlordDAO.insert(landlord1)
        landlordDAO.insert(landlord2)

        val retrieved = landlordDAO.get().first()

        assertNotNull(retrieved)
        assertEquals("some", retrieved?.forename)
    }

    @Test
    fun updateAllFields() = runBlocking {
        val landlord = LandlordEntity(
            0, "some", "one", "some@one.com",
            "07345678900", "old.com", "12345678", "001122"
        )

        landlordDAO.insert(landlord)

        val inserted = landlordDAO.get().first()
        val updated = inserted?.copy(
            forename = "another",
            surname = "ones",
            emailAddress = "another@one.com",
            phoneNumber = "07345678901",
            website = "new.com",
            bankAccountNumber = "87654321",
            bankSortCode = "221100"
        )

        if (updated != null) {
            landlordDAO.update(updated)
        }

        val result = landlordDAO.get().first()

        assertEquals("another", result?.forename)
        assertEquals("ones", result?.surname)
        assertEquals("another@one.com", result?.emailAddress)
        assertEquals("07345678901", result?.phoneNumber)
        assertEquals("new.com", result?.website)
        assertEquals("87654321", result?.bankAccountNumber)
        assertEquals("221100", result?.bankSortCode)
    }
}