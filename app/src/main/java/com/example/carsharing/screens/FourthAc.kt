package com.example.carsharing.screens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.carsharing.R
import com.example.carsharing.databinding.FourthAcBinding
import com.example.carsharing.model.CarSharingViewModel

class FourthAc : AppCompatActivity() {

    private lateinit var binding: FourthAcBinding
    private lateinit var viewModel: CarSharingViewModel

    private var selectedMaxPrice: Double = 0.0
    private var selectedMaxMileage: Int = 0
    private var selectedBrand: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = FourthAcBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        // Инициализация ViewModel
        viewModel = ViewModelProvider(this).get(CarSharingViewModel::class.java)
        viewModel.debugBrandsInDatabase()
        setupSeekBars()
        setupClickListeners()
        setupResetButton()
        setupBrandSpinner()
    }
    private fun setupBrandSpinner() {
        // Наблюдаем за списком брендов из ViewModel
        viewModel.brands.observe(this) { brands ->
            if (brands.isNotEmpty()) {
                val brandList = mutableListOf("Все бренды")
                brandList.addAll(brands)

                Log.d("FourthAc", "Setting up spinner with ${brandList.size} brands")

                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, brandList)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerBrand.adapter = adapter

                // Добавляем обработчик выбора ТОЛЬКО после установки адаптера
                binding.spinnerBrand.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        val selectedItem = parent?.getItemAtPosition(position) as? String
                        Log.d("FourthAc", "Spinner item selected - position: $position, item: $selectedItem")

                        selectedBrand = if (position == 0) {
                            null // "Все бренды" - сбрасываем фильтр
                        } else {
                            selectedItem
                        }
                        Log.d("FourthAc", "Selected brand set to: $selectedBrand")
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        Log.d("FourthAc", "Spinner nothing selected")
                        selectedBrand = null
                    }
                }
            } else {
                Log.d("FourthAc", "No brands available from database")
            }
        }

        // Загружаем бренды
        viewModel.loadAllBrands()
        Log.d("FourthAc", "Requested brands loading from database")
    }

    private fun setupSeekBars() {
        // SeekBar для цены
        binding.seekBarPrice.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedMaxPrice = progress.toDouble()
                binding.tvPriceValue.text = "$$progress/час"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // SeekBar для пробега
        binding.seekBarMileage.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedMaxMileage = progress * 1000 // Умножаем на 1000 для реальных значений
                binding.tvMileageValue.text = "${selectedMaxMileage}км"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupClickListeners() {
        // Кнопка назад
        binding.rb29vbotwdf.setOnClickListener {
            finishWithTransition()
        }

        // Кнопка Применить
        binding.applyButtonContainer.setOnClickListener {
            applyFilters()
        }

        // Обработка RadioButton для статуса
        binding.radioGroupStatus.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.radioAll -> {
                    Log.d("FourthAc", "Selected: All cars")
                }
                R.id.radioAvailable -> {
                    Log.d("FourthAc", "Selected: Only available cars")
                }
            }
        }
    }

    private fun applyFilters() {
        // Применяем фильтры
        val maxPrice = if (selectedMaxPrice > 0) selectedMaxPrice else null
        val maxMileage = if (selectedMaxMileage > 0) selectedMaxMileage else null

        // Определяем фильтр по доступности
        val onlyAvailable = when (binding.radioGroupStatus.checkedRadioButtonId) {
            R.id.radioAvailable -> true
            else -> null
        }

        Log.d("FourthAc", "=== FILTERS APPLIED ===")
        Log.d("FourthAc", "Max Price: $maxPrice")
        Log.d("FourthAc", "Max Mileage: $maxMileage")
        Log.d("FourthAc", "Only Available: $onlyAvailable")
        Log.d("FourthAc", "Brand: $selectedBrand")
        Log.d("FourthAc", "Spinner position: ${binding.spinnerBrand.selectedItemPosition}")

        // Передаем фильтры через Intent
        val resultIntent = Intent().apply {
            if (maxPrice != null) {
                putExtra("MAX_PRICE", maxPrice)
            }
            if (maxMileage != null) {
                putExtra("MAX_MILEAGE", maxMileage)
            }
            if (onlyAvailable != null) {
                putExtra("ONLY_AVAILABLE", onlyAvailable)
            }
            if (selectedBrand != null) {
                putExtra("BRAND", selectedBrand)
            }
        }
        setResult(RESULT_OK, resultIntent)

        finishWithTransition()
    }

    private fun setupResetButton() {
        binding.resetButtonContainer.setOnClickListener {
            resetFilters()
        }
    }

    private fun resetFilters() {
        // Сброс SeekBar
        binding.seekBarPrice.progress = 0
        binding.seekBarMileage.progress = 0

        // Сброс RadioButton
        binding.radioGroupStatus.check(R.id.radioAll)

        // Сброс Spinner
        binding.spinnerBrand.setSelection(0)

        // Сброс значений
        selectedMaxPrice = 0.0
        selectedMaxMileage = 0
        selectedBrand = null

        // Обновление текста
        binding.tvPriceValue.text = "$0/час"
        binding.tvMileageValue.text = "0км"

        // Передаем сброс фильтров через Intent
        val resultIntent = Intent().apply {
            putExtra("RESET_FILTERS", true)
        }
        setResult(RESULT_OK, resultIntent)

        finishWithTransition()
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