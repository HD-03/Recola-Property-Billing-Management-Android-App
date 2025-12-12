package com.example.recola.landlord.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LandlordDAO {
    @Insert
    suspend fun insert(landlord: LandlordEntity)

    @Update
    suspend fun update(landlord: LandlordEntity)

    @Query("SELECT * FROM " + LandlordEntity.TABLE_NAME + " LIMIT 1")
    fun get(): Flow<LandlordEntity?>

    @Query("SELECT * FROM " + LandlordEntity.TABLE_NAME + " LIMIT 1")
    suspend fun getOnce(): LandlordEntity?
}