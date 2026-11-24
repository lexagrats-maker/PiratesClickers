package com.example.piratesclickers.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.piratesclickers.data.local.db.dao.GameDao
import com.example.piratesclickers.data.local.db.dao.UserDao
import com.example.piratesclickers.data.local.db.entities.GameStateEntity
import com.example.piratesclickers.data.local.db.entities.UserEntity

@Database(entities = [UserEntity::class, GameStateEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pirate_clicker_database" // Имя файла БД
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}