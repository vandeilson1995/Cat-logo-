package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.LoloDao
import com.example.data.entity.Product
import com.example.data.entity.Sale

@Database(entities = [Product::class, Sale::class], version = 3, exportSchema = false)
abstract class LoloDatabase : RoomDatabase() {

    abstract fun loloDao(): LoloDao

    companion object {
        @Volatile
        private var INSTANCE: LoloDatabase? = null

        fun getDatabase(context: Context): LoloDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LoloDatabase::class.java,
                    "lolo_deposito_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
