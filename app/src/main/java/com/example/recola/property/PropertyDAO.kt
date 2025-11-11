package com.example.recola.property
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insert(property: PropertyEntity)

    @Update
    suspend fun update(property: PropertyEntity): Int

    @Query("SELECT * FROM " + PropertyEntity.TABLE_NAME)
    fun getAll(): Flow<List<PropertyEntity>>
}