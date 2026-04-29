package com.example.carsharing.screens

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.carsharing.databinding.CarEditActivityBinding
import com.example.carsharing.model.CarEntity
import com.example.carsharing.model.CarSharingViewModel

class CarEditAc : AppCompatActivity() {

    private lateinit var binding: CarEditActivityBinding
    private lateinit var viewModel: CarSharingViewModel
    private var editingCar: CarEntity? = null
    private var isEditMode: Boolean = false
    private var carId: Long = -1L

    companion object {
        const val EXTRA_CAR_ID = "car_id"
        private const val TAG = "CarEditActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = CarEditActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(CarSharingViewModel::class.java)

        // Получаем ID автомобиля для редактирования (если есть)
        carId = intent.getLongExtra(EXTRA_CAR_ID, -1L)
        Log.d(TAG, "Received car ID: $carId")

        if (carId != -1L) {
            // Режим редактирования
            isEditMode = true
            setupEditMode()
        } else {
            // Режим добавления
            isEditMode = false
            setupAddMode()
        }

        setupClickListeners()
    }

    private fun setupEditMode() {
        Log.d(TAG, "Setting up EDIT mode for car ID: $carId")
        binding.tvTitle.text = "Редактирование автомобиля"

        // Показываем прогресс или сообщение о загрузке
        binding.etModel.hint = "Загрузка..."
        binding.etLicensePlate.hint = "Загрузка..."

        // Наблюдаем за изменениями в списке автомобилей
        viewModel.allCars.observe(this, Observer { cars ->
            Log.d(TAG, "Cars list updated, count: ${cars.size}")

            if (cars.isNotEmpty()) {
                // Ищем автомобиль после загрузки данных
                editingCar = viewModel.getCarById(carId)
                if (editingCar != null) {
                    Log.d(TAG, "Car found: ${editingCar!!.model}, ID: ${editingCar!!.id}")
                    populateCarData(editingCar!!)
                } else {
                    Log.e(TAG, "Car not found for ID: $carId after data load")
                    showErrorAndFinish("Автомобиль не найден")
                }
            } else {
                Log.d(TAG, "Cars list is empty, waiting for data...")
            }
        })

        // Если данные еще не загружены, загружаем их
        if (viewModel.allCars.value.isNullOrEmpty()) {
            Log.d(TAG, "No cars data available, loading...")
            viewModel.loadAllCars()
        }
    }

    private fun setupAddMode() {
        Log.d(TAG, "Setting up ADD mode")
        binding.tvTitle.text = "Добавление автомобиля"
        setDefaultValues()
    }

    private fun populateCarData(car: CarEntity) {
        Log.d(TAG, "Populating data for car: ${car.model}")

        // Восстанавливаем нормальные подсказки
        binding.etModel.hint = "Модель автомобиля"
        binding.etLicensePlate.hint = "Госномер"

        // Заполняем все поля текущими значениями автомобиля
        binding.etModel.setText(car.model)
        binding.etLicensePlate.setText(car.licensePlate)
        binding.etBrand.setText(car.brand)
        binding.etPrice.setText(car.pricePerHour.toString())
        binding.etMileage.setText(car.mileage.toString())
        binding.etFuelLevel.setText(car.fuelLevel.toString())
        binding.etLatitude.setText(car.latitude.toString())
        binding.etLongitude.setText(car.longitude.toString())
        binding.switchAvailable.isChecked = car.isAvailable

        Log.d(TAG, "All fields populated successfully")
    }

    private fun setDefaultValues() {
        Log.d(TAG, "Setting default values for new car")
        binding.etModel.setText("")
        binding.etLicensePlate.setText("")
        binding.etBrand.setText("")
        binding.etPrice.setText("10.0")
        binding.etMileage.setText("0")
        binding.etFuelLevel.setText("100")
        binding.etLatitude.setText("56.0153")
        binding.etLongitude.setText("92.8932")
        binding.switchAvailable.isChecked = true
    }

    private fun showErrorAndFinish(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveCar()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveCar() {
        Log.d(TAG, "Save button clicked. Edit mode: $isEditMode")

        val model = binding.etModel.text.toString().trim()
        val licensePlate = binding.etLicensePlate.text.toString().trim()
        val brand = binding.etBrand.text.toString().trim()
        val price = binding.etPrice.text.toString().toDoubleOrNull()
        val mileage = binding.etMileage.text.toString().toIntOrNull()
        val fuelLevel = binding.etFuelLevel.text.toString().toIntOrNull()
        val latitude = binding.etLatitude.text.toString().toDoubleOrNull()
        val longitude = binding.etLongitude.text.toString().toDoubleOrNull()
        val isAvailable = binding.switchAvailable.isChecked

        // Валидация обязательных полей
        if (model.isEmpty() || licensePlate.isEmpty() || brand.isEmpty()) {
            Toast.makeText(this, "Заполните модель, госномер и бренд", Toast.LENGTH_SHORT).show()
            return
        }

        if (price == null || price <= 0) {
            Toast.makeText(this, "Введите корректную цену", Toast.LENGTH_SHORT).show()
            return
        }

        if (mileage == null || mileage < 0) {
            Toast.makeText(this, "Введите корректный пробег", Toast.LENGTH_SHORT).show()
            return
        }

        if (fuelLevel == null || fuelLevel !in 0..100) {
            Toast.makeText(this, "Уровень топлива должен быть от 0 до 100", Toast.LENGTH_SHORT).show()
            return
        }

        if (latitude == null || longitude == null) {
            Toast.makeText(this, "Введите корректные координаты", Toast.LENGTH_SHORT).show()
            return
        }

        // Автоматически генерируем название изображения на основе бренда
        val imageName = generateImageName(brand)

        if (isEditMode && editingCar != null) {
            // РЕДАКТИРОВАНИЕ: обновляем существующий автомобиль
            val updatedCar = editingCar!!.copy(
                model = model,
                licensePlate = licensePlate,
                brand = brand,
                pricePerHour = price,
                mileage = mileage,
                fuelLevel = fuelLevel,
                latitude = latitude,
                longitude = longitude,
                imageName = imageName,
                isAvailable = isAvailable
            )

            Log.d(TAG, "UPDATING car - Original ID: ${editingCar!!.id}, New model: $model")
            viewModel.updateCar(updatedCar)
            Toast.makeText(this, "Автомобиль ${model} обновлен", Toast.LENGTH_SHORT).show()
        } else {
            // ДОБАВЛЕНИЕ: создаем новый автомобиль
            val newCar = CarEntity(
                model = model,
                licensePlate = licensePlate,
                brand = brand,
                pricePerHour = price,
                mileage = mileage,
                fuelLevel = fuelLevel,
                latitude = latitude,
                longitude = longitude,
                imageName = imageName,
                isAvailable = isAvailable
            )

            Log.d(TAG, "ADDING new car - Model: $model")
            viewModel.addCar(newCar)
            Toast.makeText(this, "Автомобиль ${model} добавлен", Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    private fun generateImageName(brand: String): String {
        return when (brand.lowercase()) {
            "bmw" -> "bmv"
            "lada" -> "granta"
            "aston martin" -> "aston"
            "ssc" -> "ssc"
            else -> "default_car"
        }
    }
}