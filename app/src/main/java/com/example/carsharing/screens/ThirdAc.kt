package com.example.carsharing.screens

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.carsharing.R
import com.example.carsharing.adapter.CarCompactAdapter
import com.example.carsharing.databinding.ThirdAcBinding
import com.example.carsharing.model.CarEntity
import com.example.carsharing.model.CarSharingViewModel

class ThirdAc : AppCompatActivity() {

    private lateinit var binding: ThirdAcBinding
    private lateinit var viewModel: CarSharingViewModel
    private lateinit var adapter: CarCompactAdapter

    private val editCarResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d("ThirdAc", "CarEditActivity finished")
        // Данные автоматически обновятся через observeCars
    }

    // Добавляем лаунчер для получения результата от FourthAc с фильтрами
    private val filterResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            if (data != null) {
                handleFilterResult(data)
            }
        }
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ThirdAcBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        Log.d("ThirdAc", "Activity created")

        // Инициализация ViewModel
        viewModel = ViewModelProvider(this).get(CarSharingViewModel::class.java)

        // Инициализация RecyclerView
        setupRecyclerView()

        // Настройка кнопок
        setupClickListeners()

        // Наблюдаем за изменениями списка машин
        observeCars()
    }

    private fun setupRecyclerView() {
        adapter = CarCompactAdapter(
            onCarClick = { car ->
                onCarItemClick(car)
            },
            onEditClick = { car ->
                onEditCarClick(car)
            },
            onDeleteClick = { car ->
                onDeleteCarClick(car)
            }
        )

        binding.recyclerViewCars.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewCars.adapter = adapter
    }

    private fun setupClickListeners() {
        // Кнопка назад
        binding.rykv3g2sx71.setOnClickListener {
            finishWithTransition()
        }

        // Кнопка фильтра - теперь используем лаунчер для получения результата
        binding.ruk4hhisynj.setOnClickListener {
            val intent = Intent(this, FourthAc::class.java)
            filterResultLauncher.launch(intent)
        }

        // Кнопка добавления автомобиля
        binding.btnAddCar.setOnClickListener {
            val intent = Intent(this, CarEditAc::class.java)
            editCarResultLauncher.launch(intent)
        }
    }

    private fun handleFilterResult(data: Intent) {
        Log.d("ThirdAc", "=== HANDLING FILTER RESULT ===")

        // Проверяем сброс фильтров
        if (data.getBooleanExtra("RESET_FILTERS", false)) {
            Log.d("ThirdAc", "Resetting filters - showing all cars")
            // Показываем все машины
            viewModel.allCars.observe(this) { cars ->
                adapter.submitList(cars)
            }
            return
        }

        // Получаем параметры фильтрации
        val maxPrice = if (data.hasExtra("MAX_PRICE")) data.getDoubleExtra("MAX_PRICE", 0.0) else null
        val maxMileage = if (data.hasExtra("MAX_MILEAGE")) data.getIntExtra("MAX_MILEAGE", 0) else null
        val onlyAvailable = if (data.hasExtra("ONLY_AVAILABLE")) data.getBooleanExtra("ONLY_AVAILABLE", false) else null
        val brand = data.getStringExtra("BRAND")

        Log.d("ThirdAc", "Applying filters - MaxPrice: $maxPrice, MaxMileage: $maxMileage, OnlyAvailable: $onlyAvailable, Brand: $brand")

        // Применяем фильтры локально к уже загруженным данным
        viewModel.allCars.observe(this) { allCars ->
            val filteredCars = filterCarsLocally(allCars, maxPrice, maxMileage, onlyAvailable, brand)
            Log.d("ThirdAc", "Filtered ${allCars.size} cars to ${filteredCars.size} cars")
            adapter.submitList(filteredCars)
        }
    }

    private fun filterCarsLocally(
        cars: List<CarEntity>,
        maxPrice: Double?,
        maxMileage: Int?,
        onlyAvailable: Boolean?,
        brand: String?
    ): List<CarEntity> {
        return cars.filter { car ->
            var matches = true

            // Фильтр по цене
            if (maxPrice != null && car.pricePerHour > maxPrice) {
                matches = false
            }

            // Фильтр по пробегу
            if (maxMileage != null && car.mileage > maxMileage) {
                matches = false
            }

            // Фильтр по доступности
            if (onlyAvailable == true && !car.isAvailable) {
                matches = false
            }

            // Фильтр по бренду
            if (brand != null && car.brand != brand) {
                matches = false
            }

            matches
        }
    }

    private fun observeCars() {
        // Наблюдаем за всеми машинами
        viewModel.allCars.observe(this) { cars ->
            Log.d("ThirdAc", "Cars updated: ${cars.size} items")
            if (cars.isEmpty()) {
                Log.d("ThirdAc", "Cars list is empty!")
            } else {
                cars.forEach { car ->
                    Log.d("ThirdAc", "Car: ${car.model} - ${car.licensePlate} - Available: ${car.isAvailable} - Brand: ${car.brand}")
                }
                // Показываем все машины при первой загрузке
                adapter.submitList(cars)
            }
        }
    }


    private fun onCarItemClick(car: CarEntity) {
        Log.d("ThirdAc", "Car clicked: ${car.model}")

        if (car.isAvailable) {
            val intent = Intent(this, FiveAc::class.java).apply {
                putExtra("CAR_ID", car.id)
                putExtra("CAR_MODEL", car.model)
                putExtra("CAR_LICENSE_PLATE", car.licensePlate)
                putExtra("CAR_PRICE", car.pricePerHour)
                putExtra("CAR_IMAGE_NAME", car.imageName)
            }
            startActivity(intent)
        } else {
            android.widget.Toast.makeText(
                this,
                "Машина ${car.model} временно недоступна",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun onEditCarClick(car: CarEntity) {
        Log.d("ThirdAc", "=== EDIT CLICKED ===")
        Log.d("ThirdAc", "Car: ${car.model}, ID: ${car.id}, License: ${car.licensePlate}")

        val intent = Intent(this, CarEditAc::class.java).apply {
            putExtra(CarEditAc.EXTRA_CAR_ID, car.id)
        }
        editCarResultLauncher.launch(intent)
    }

    private fun onDeleteCarClick(car: CarEntity) {
        Log.d("ThirdAc", "Delete car: ${car.model}")
        viewModel.deleteCar(car)
        android.widget.Toast.makeText(
            this,
            "Автомобиль ${car.model} удален",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    override fun onResume() {
        super.onResume()
        Log.d("ThirdAc", "onResume called")
        // Обновляем данные
        viewModel.refreshData()
    }

    private fun finishWithTransition() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}