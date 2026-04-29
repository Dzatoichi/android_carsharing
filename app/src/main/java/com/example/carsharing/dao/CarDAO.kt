package com.example.carsharing.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carsharing.model.CarEntity

@Dao
interface CarDAO {
    @Query("SELECT * FROM cars")
    suspend fun getAllCars(): List<CarEntity>

    @Query("SELECT * FROM cars WHERE isAvailable = 1")
    suspend fun getAvailableCars(): List<CarEntity>

    @Query("SELECT * FROM cars WHERE latitude BETWEEN :lat - 0.01 AND :lat + 0.01 AND longitude BETWEEN :lng - 0.01 AND :lng + 0.01")
    suspend fun getCarsNearby(lat: Double, lng: Double): List<CarEntity>

    @Insert
    suspend fun insertCar(car: CarEntity)

    @Query("UPDATE cars SET isAvailable = :isAvailable WHERE id = :carId")
    suspend fun setCarAvailability(carId: Long, isAvailable: Boolean)

    @Query("SELECT DISTINCT brand FROM cars WHERE brand IS NOT NULL ORDER BY brand")
    suspend fun getAllBrands(): List<String>

    @Update
    suspend fun updateCar(car: CarEntity)

    @Delete
    suspend fun deleteCar(car: CarEntity)

    @Query("UPDATE cars SET isAvailable = 0 WHERE id = :carId")
    suspend fun reserveCar(carId: Long)

    @Query("DELETE FROM cars")
    suspend fun deleteAllCars()

    @Query("SELECT * FROM cars WHERE " +
            "(:maxPrice IS NULL OR pricePerHour <= :maxPrice) AND " +
            "(:maxMileage IS NULL OR mileage <= :maxMileage) AND " +
            "(:brand IS NULL OR brand = :brand) AND " +
            "(:onlyAvailable IS NULL OR isAvailable = :onlyAvailable)")
    suspend fun getCarsByFilters(
        maxPrice: Double?,
        maxMileage: Int?,
        brand: String?,
        onlyAvailable: Boolean? = null
    ): List<CarEntity>
}