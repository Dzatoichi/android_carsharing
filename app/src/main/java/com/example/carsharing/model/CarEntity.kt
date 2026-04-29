package com.example.carsharing.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.carsharing.R

@Entity(tableName = "cars")
data class CarEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val model: String,
    val licensePlate: String,
    val isAvailable: Boolean = true,
    val latitude: Double,
    val longitude: Double,
    val fuelLevel: Int = 100,
    val pricePerHour: Double = 5.0,
    val imageName: String = "car_placeholder",
    val mileage: Int = 0, // Пробег в км
    val brand: String = "" // Бренд для фильтрации
)