package com.example.recola.property.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.recola.property.data.relations.PropertySupplierCrossRef
import com.example.recola.property.data.relations.PropertyWithSuppliers
import com.example.recola.property.data.relations.PropertyWithSuppliersAndTenants
import com.example.recola.property.data.relations.PropertyWithTenants
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insert(property: PropertyEntity): Long

    @Update
    suspend fun update(property: PropertyEntity): Int

    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME)
    fun getAll(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun get(propertyId: Int): Flow<PropertyEntity?>

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithTenants(propertyId: Int): Flow<PropertyWithTenants?>

    @Insert
    suspend fun insertPropertySupplier(propertySupplier: PropertySupplierCrossRef)

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithSuppliers(propertyId: Int): Flow<PropertyWithSuppliers?>

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithSuppliersAndTenants(propertyId: Int): Flow<PropertyWithSuppliersAndTenants?>

    //Geolocation
    @Query("UPDATE ${PropertyEntity.TABLE_NAME} SET latitude = :lat, longitude = :lng WHERE propertyId = :propertyId")
    suspend fun updateCoordinates(propertyId: Long ,lat: Double?, lng: Double?)
}