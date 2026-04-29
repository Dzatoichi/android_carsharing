package com.example.carsharing.repository

import com.example.carsharing.dao.CarDAO
import com.example.carsharing.model.CarEntity

class CarRepository(private val CarDAO: CarDAO) {

    suspend fun getAllCars(): List<CarEntity> {
        return CarDAO.getAllCars()
    }

    suspend fun updateCar(car: CarEntity) {
        CarDAO.updateCar(car)
    }

    suspend fun deleteCar(car: CarEntity) {
        CarDAO.deleteCar(car)
    }

    suspend fun getAvailableCars(): List<CarEntity> {
        return CarDAO.getAvailableCars()
    }

    suspend fun setCarAvailability(carId: Long, isAvailable: Boolean) {
            CarDAO.setCarAvailability(carId, isAvailable)
    }

    suspend fun getCarsNearby(lat: Double, lng: Double): List<CarEntity> {
        return CarDAO.getCarsNearby(lat, lng)
    }

    suspend fun getCarsByFilters(
        maxPrice: Double? = null,
        maxMileage: Int? = null,
        brand: String? = null,
        onlyAvailable: Boolean? = null
    ): List<CarEntity> {
        return CarDAO.getCarsByFilters(maxPrice, maxMileage, brand, onlyAvailable)
    }

    suspend fun addCar(car: CarEntity) {
        CarDAO.insertCar(car)
    }

    suspend fun reserveCar(carId: Long) {
        CarDAO.reserveCar(carId)
    }
    suspend fun getAllBrands(): List<String> {
        return CarDAO.getAllBrands()
    }

    suspend fun populateInitialData() {
        // Сначала очищаем базу
        CarDAO.deleteAllCars()

        val testCars = listOf(
            CarEntity(
                model = "BMW M5 F90",
                licensePlate = "A123BC",
                isAvailable = true,
                latitude = 56.0153,
                longitude = 92.8932,
                fuelLevel = 85,
                pricePerHour = 15.0,
                imageName = "bmv",
                mileage = 15000,
                brand = "BMW"
            ),
            CarEntity(
                model = "LADA Granta",
                licensePlate = "B456DE",
                isAvailable = true,
                latitude = 56.0105,
                longitude = 92.8521,
                fuelLevel = 70,
                pricePerHour = 5.0,
                imageName = "granta",
                mileage = 45000,
                brand = "LADA"
            ),
            CarEntity(
                model = "Aston Martin DBS",
                licensePlate = "C789FG",
                isAvailable = false,
                latitude = 56.0189,
                longitude = 92.8736,
                fuelLevel = 90,
                pricePerHour = 25.0,
                imageName = "aston",
                mileage = 8000,
                brand = "Aston Martin"
            ),
            CarEntity(
                model = "SSC Tuatara",
                licensePlate = "D012HI",
                isAvailable = true,
                latitude = 56.0057,
                longitude = 92.8708,
                fuelLevel = 95,
                pricePerHour = 30.0,
                imageName = "ssc",
                mileage = 3000,
                brand = "SSC"
            )
        )


        testCars.forEach { car ->
            CarDAO.insertCar(car)
        }
    }
}