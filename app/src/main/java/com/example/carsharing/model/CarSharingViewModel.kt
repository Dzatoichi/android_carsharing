package com.example.carsharing.model

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.carsharing.db.CarSharingDatabase
import com.example.carsharing.repository.CarRepository
import kotlinx.coroutines.launch

class CarSharingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CarRepository

    // Основные LiveData
    private val _allCars = MutableLiveData<List<CarEntity>>()
    private val _filteredCars = MutableLiveData<List<CarEntity>>()
    private val _brands = MutableLiveData<List<String>>()

    val brands: LiveData<List<String>> = _brands
    val allCars: LiveData<List<CarEntity>> = _allCars
    val filteredCars: LiveData<List<CarEntity>> = _filteredCars

    // Для хранения текущих фильтров
    private var currentMaxPrice: Double? = null
    private var currentMaxMileage: Int? = null
    private var currentBrand: String? = null
    private var currentOnlyAvailable: Boolean? = null

    // Флаг для отслеживания инициализации
    private var isInitialized = false

    init {
        val carDao = CarSharingDatabase.getInstance(application).CarDao()
        repository = CarRepository(carDao)

        // Загружаем данные без очистки базы
        loadAllCars()
        loadAllBrands()
    }

    // Основной метод загрузки всех машин
    fun loadAllCars() {
        viewModelScope.launch {
            try {
                val carsList = repository.getAllCars()

                // Если база пустая, заполняем начальными данными
                if (carsList.isEmpty() && !isInitialized) {
                    Log.d("ViewModel", "Database is empty, populating initial data")
                    populateInitialData()
                    isInitialized = true
                } else {
                    _allCars.value = carsList
                    applyCurrentFilters(carsList)
                    Log.d("ViewModel", "Loaded ${carsList.size} cars from database")
                    isInitialized = true
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "Error loading all cars", e)
                _allCars.value = emptyList()
                _filteredCars.value = emptyList()
            }
        }
    }

    // Заполнение начальными данными ТОЛЬКО если база пустая
    fun populateInitialData() {
        viewModelScope.launch {
            try {
                repository.populateInitialData()
                loadAllCars()
                loadAllBrands()
                Log.d("ViewModel", "Initial data populated")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error populating initial data", e)
            }
        }
    }

    // Остальные методы без изменений...
    fun loadAvailableCars() {
        viewModelScope.launch {
            try {
                val carsList = repository.getAvailableCars()
                _filteredCars.value = carsList
                currentOnlyAvailable = true
            } catch (e: Exception) {
                Log.e("ViewModel", "Error loading available cars", e)
            }
        }
    }

    fun applyFilters(maxPrice: Double?, maxMileage: Int?, brand: String?, onlyAvailable: Boolean? = null) {
        viewModelScope.launch {
            try {
                currentMaxPrice = maxPrice
                currentMaxMileage = maxMileage
                currentBrand = brand
                currentOnlyAvailable = onlyAvailable

                Log.d("ViewModel", "Applying filters: maxPrice=$maxPrice, maxMileage=$maxMileage, brand=$brand, onlyAvailable=$onlyAvailable")

                val carsList = repository.getCarsByFilters(maxPrice, maxMileage, brand, onlyAvailable)
                _filteredCars.value = carsList

                Log.d("ViewModel", "Filtered cars count: ${carsList.size}")

            } catch (e: Exception) {
                Log.e("ViewModel", "Error applying filters", e)
                _filteredCars.value = emptyList()
            }
        }
    }

    private fun applyCurrentFilters(carsList: List<CarEntity>) {
        viewModelScope.launch {
            try {
                val filteredList = if (currentMaxPrice != null || currentMaxMileage != null ||
                    currentBrand != null || currentOnlyAvailable != null) {
                    repository.getCarsByFilters(currentMaxPrice, currentMaxMileage, currentBrand, currentOnlyAvailable)
                } else {
                    carsList
                }
                _filteredCars.value = filteredList
            } catch (e: Exception) {
                Log.e("ViewModel", "Error applying current filters", e)
                _filteredCars.value = carsList
            }
        }
    }

    fun resetFilters() {
        currentMaxPrice = null
        currentMaxMileage = null
        currentBrand = null
        currentOnlyAvailable = null
        _filteredCars.value = _allCars.value ?: emptyList()
    }

    fun loadAllBrands() {
        viewModelScope.launch {
            try {
                val brandsList = repository.getAllBrands()
                _brands.value = brandsList
                Log.d("ViewModel", "Loaded ${brandsList.size} brands from database")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error loading brands", e)
                _brands.value = emptyList()
            }
        }
    }

    fun debugBrandsInDatabase() {
        viewModelScope.launch {
            try {
                val brands = repository.getAllBrands()
                Log.d("ViewModel", "=== BRANDS IN DATABASE ===")
                if (brands.isEmpty()) {
                    Log.d("ViewModel", "No brands found in database!")
                } else {
                    brands.forEach { brand ->
                        Log.d("ViewModel", "Brand: '$brand'")
                    }
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "Error debugging brands", e)
            }
        }
    }

    fun getCarById(carId: Long): CarEntity? {
        val allCarsList = _allCars.value ?: emptyList()
        val filteredCarsList = _filteredCars.value ?: emptyList()

        Log.d("ViewModel", "=== Searching for car ID: $carId ===")
        Log.d("ViewModel", "All cars count: ${allCarsList.size}")
        Log.d("ViewModel", "Filtered cars count: ${filteredCarsList.size}")

        // Ищем в allCars
        val carFromAll = allCarsList.find { it.id == carId }
        if (carFromAll != null) {
            Log.d("ViewModel", "Found in all cars: ${carFromAll.model} (ID: ${carFromAll.id})")
            return carFromAll
        }

        // Ищем в filteredCars
        val carFromFiltered = filteredCarsList.find { it.id == carId }
        if (carFromFiltered != null) {
            Log.d("ViewModel", "Found in filtered cars: ${carFromFiltered.model} (ID: ${carFromFiltered.id})")
            return carFromFiltered
        }

        Log.e("ViewModel", "Car not found with ID: $carId")
        Log.d("ViewModel", "All cars IDs: ${allCarsList.map { it.id }}")
        Log.d("ViewModel", "Filtered cars IDs: ${filteredCarsList.map { it.id }}")

        return null
    }

    fun addCar(car: CarEntity) {
        viewModelScope.launch {
            try {
                repository.addCar(car)
                loadAllCars() // Перезагружаем все данные
                Log.d("ViewModel", "Car added: ${car.model}")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error adding car", e)
            }
        }
    }

    fun updateCar(car: CarEntity) {
        viewModelScope.launch {
            try {
                repository.updateCar(car)
                loadAllCars() // Перезагружаем все данные
                Log.d("ViewModel", "Car updated: ${car.model}")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error updating car", e)
            }
        }
    }

    fun deleteCar(car: CarEntity) {
        viewModelScope.launch {
            try {
                repository.deleteCar(car)
                loadAllCars() // Перезагружаем все данные
                Log.d("ViewModel", "Car deleted: ${car.model}")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error deleting car", e)
            }
        }
    }

    fun setCarAvailability(carId: Long, isAvailable: Boolean) {
        viewModelScope.launch {
            try {
                repository.setCarAvailability(carId, isAvailable)
                // Данные автоматически обновятся через Flow
                Log.d("CarSharingViewModel", "Car $carId availability set to: $isAvailable")
            } catch (e: Exception) {
                Log.e("CarSharingViewModel", "Error updating car availability", e)
            }
        }
    }

    fun reserveCar(carId: Long) {
        viewModelScope.launch {
            try {
                repository.reserveCar(carId)
                loadAllCars() // Перезагружаем все данные
                Log.d("ViewModel", "Car reserved: $carId")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error reserving car", e)
            }
        }
    }

    fun loadCarsNearby(lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                val carsList = repository.getCarsNearby(lat, lng)
                _filteredCars.value = carsList
                Log.d("ViewModel", "Loaded ${carsList.size} nearby cars")
            } catch (e: Exception) {
                Log.e("ViewModel", "Error loading nearby cars", e)
            }
        }
    }

    fun getCurrentFilters(): FilterData {
        return FilterData(currentMaxPrice, currentMaxMileage, currentBrand, currentOnlyAvailable)
    }

    fun refreshData() {
        loadAllCars()
        loadAllBrands()
    }

    data class FilterData(
        val maxPrice: Double? = null,
        val maxMileage: Int? = null,
        val brand: String? = null,
        val onlyAvailable: Boolean? = null
    )
}