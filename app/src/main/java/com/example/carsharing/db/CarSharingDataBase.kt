package com.example.carsharing.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.carsharing.dao.CarDAO
import com.example.carsharing.model.CarEntity

@Database(
    entities = [CarEntity::class],
    version = 3, // Увеличьте с 1 до 2
    exportSchema = false
)
abstract class CarSharingDatabase : RoomDatabase() {
    abstract fun CarDao(): CarDAO

    companion object {
        @Volatile
        private var INSTANCE: CarSharingDatabase? = null

        fun getInstance(context: Context): CarSharingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarSharingDatabase::class.java,
                    "car_sharing_database"
                )
                    .fallbackToDestructiveMigration() // Это пересоздаст базу при изменении версии
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}