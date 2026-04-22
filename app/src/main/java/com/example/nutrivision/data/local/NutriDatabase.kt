package com.example.nutrivision.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nutrivision.data.local.dao.NutriDao
import com.example.nutrivision.data.local.entities.MealLog
import com.example.nutrivision.data.local.entities.UserProfile

@Database(entities = [UserProfile::class, MealLog::class], version = 1, exportSchema = false)
abstract class NutriDatabase : RoomDatabase() {
    abstract fun nutriDao(): NutriDao

    companion object {
        @Volatile
        private var INSTANCE: NutriDatabase? = null

        fun getDatabase(context: Context): NutriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriDatabase::class.java,
                    "nutri_vision_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
