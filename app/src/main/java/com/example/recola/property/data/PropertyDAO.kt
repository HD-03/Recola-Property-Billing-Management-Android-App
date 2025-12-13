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
import com.example.recola.supplier.data.SupplierEntity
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

    // Delete property by ID
    @Query("DELETE FROM ${PropertyEntity.TABLE_NAME} WHERE propertyId = :id")
    suspend fun deleteProperty(id: Int)
    @Query("""
    SELECT 
        p.propertyId,
        p.addressLine1,
        p.addressLine2,
        p.postcode,
        p.imagePath,
        p.notes,
        p.latitude,
        p.longitude,
        EXISTS(
            SELECT 1
            FROM Bill AS b
            INNER JOIN BillPayment AS bp ON b.billId = bp.billId
            WHERE b.propertyId = p.propertyId AND bp.paid = 0
        ) AS hasOutstandingBills
    FROM Property p
    WHERE (:searchQuery IS NULL 
           OR p.addressLine1 LIKE '%' || :searchQuery || '%'
           OR p.addressLine2 LIKE '%' || :searchQuery || '%')
""")
    fun getPropertiesWithComputedBills(searchQuery: String?): Flow<List<PropertyWithComputedBills>>
    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME)
    fun getPropertiesWithSuppliers(): Flow<List<PropertyWithSuppliers>>

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithTenants(propertyId: Int): Flow<PropertyWithTenants?>

    @Insert
    suspend fun insertPropertySupplier(propertySupplier: PropertySupplierCrossRef)

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithSuppliers(propertyId: Int): Flow<PropertyWithSuppliers?>

    @Query("DELETE FROM PropertySupplier WHERE propertyId = :propertyId")
    suspend fun deletePropertySuppliers(propertyId: Int)

    @Transaction
    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getPropertyWithSuppliersAndTenants(propertyId: Int): Flow<PropertyWithSuppliersAndTenants?>

    //Geolocation
    @Query("UPDATE ${PropertyEntity.TABLE_NAME} SET latitude = :lat, longitude = :lng WHERE propertyId = :propertyId")
    suspend fun updateCoordinates(propertyId: Long ,lat: Double?, lng: Double?)
}