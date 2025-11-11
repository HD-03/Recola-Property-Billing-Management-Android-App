package com.example.recola.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.recola.property.PropertyEntity
import com.example.recola.property.PropertyDAO
import com.example.recola.tenant.TenantEntity

@Database(entities = [PropertyEntity::class, TenantEntity::class], version = 2, exportSchema = false)
abstract class ReColaDatabase : RoomDatabase() {
    abstract fun PropertyDAO(): PropertyDAO
    companion object {
        private const val DB_NAME = "recola_db"

        private fun buildDatabase(context: Context) = Room.databaseBuilder( context, ReColaDatabase::class.java, DB_NAME).fallbackToDestructiveMigration().build()

        @Volatile private var thisDB: ReColaDatabase? = null

        fun getDB(context: Context): ReColaDatabase = thisDB ?: synchronized(this) {
            thisDB ?: buildDatabase(context).also {thisDB = it}
        }
    }
}