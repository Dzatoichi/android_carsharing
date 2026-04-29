package com.example.carsharing.screens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.carsharing.R
import com.example.carsharing.model.CarSharingViewModel

class SixAc : AppCompatActivity() {

    private lateinit var viewModel: CarSharingViewModel
    private var carId: Long = -1
    private var carModel: String = ""
    private var carLicensePlate: String = ""
    private var carPrice: Double = 0.0
    private var address: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.six_ac)

        // Инициализация ViewModel
        viewModel = ViewModelProvider(this).get(CarSharingViewModel::class.java)

        // Получаем данные из Intent
        address = intent.getStringExtra("address") ?: ""
        carId = intent.getLongExtra("CAR_ID", -1)
        carModel = intent.getStringExtra("CAR_MODEL") ?: "автомобиль"
        carLicensePlate = intent.getStringExtra("CAR_LICENSE_PLATE") ?: ""
        carPrice = intent.getDoubleExtra("CAR_PRICE", 0.0)

        Log.d("SixAc", "Received data - Car ID: $carId, Model: $carModel, Address: $address")

        if (carId == -1L) {
            Toast.makeText(this, "Ошибка: автомобиль не выбран", Toast.LENGTH_SHORT).show()
            finishWithTransition()
            return
        }

        setupUI()
        setupClickListeners()

        // ОБНОВЛЯЕМ СТАТУС АВТОМОБИЛЯ НА НЕДОСТУПНО
        updateCarStatusToUnavailable()
        onBackPressedDispatcher.addCallback(this, backCallback)
    }

    private fun updateCarStatusToUnavailable() {
        viewModel.setCarAvailability(carId, false)
        Log.d("SixAc", "Car status updated to unavailable for car ID: $carId")

        Toast.makeText(this, "Автомобиль $carModel забронирован", Toast.LENGTH_SHORT).show()
    }

    private fun setupUI() {
        try {
            // Обновляем информацию об автомобиле в отдельном TextView
            val carInfoTextView = findViewById<TextView>(R.id.textViewCarInfo)
            carInfoTextView.text = "$carModel\nГосномер: $carLicensePlate\nЦена: $${carPrice}/час"
        } catch (e: Exception) {
            Log.e("SixAc", "Error setting car info: ${e.message}")
        }

        try {
            // Обновляем адрес в отдельном TextView
            val addressTextView = findViewById<TextView>(R.id.textViewAddress)
            addressTextView.text = "Адрес подачи: $address"
        } catch (e: Exception) {
            Log.e("SixAc", "Error setting address: ${e.message}")
        }
    }

    private fun setupClickListeners() {
        // Обработчик клика по кнопке "Ваша машина скоро прибудет"
        findViewById<View>(R.id.rk17gn99w8mb).setOnClickListener {
            showOrderConfirmation()
        }

        // Обработчик кнопки отмены
        try {
            findViewById<View>(R.id.buttonCancel).setOnClickListener {
                showCancelConfirmationDialog()
            }
        } catch (e: Exception) {
            Log.d("SixAc", "Cancel button not found in layout")
        }
    }

    private fun showOrderConfirmation() {
        Toast.makeText(this, "Заказ подтвержден! Автомобиль $carModel ожидает вас по адресу: $address", Toast.LENGTH_LONG).show()

        // Переход на главный экран
        val intent = Intent(this, SecondAc::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            // Вызывается при нажатии кнопки "Назад"
            showCancelConfirmationDialog()
        }
    }

    private fun showCancelConfirmationDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Отмена заказа")
            .setMessage("Вы уверены, что хотите отменить заказ автомобиля $carModel?")
            .setPositiveButton("Да, отменить") { dialog, which ->
                cancelOrder()
                // Завершаем активити
                finishWithTransition()
            }
            .setNegativeButton("Продолжить", null)
            .setCancelable(true)
            .show()
    }

    private fun cancelOrder() {
        // ВОЗВРАЩАЕМ СТАТУС АВТОМОБИЛЯ В ДОСТУПНО ПРИ ОТМЕНЕ
        viewModel.setCarAvailability(carId, true)
        Log.d("SixAc", "Order cancelled, car $carId status set to available")

        Toast.makeText(this, "Заказ отменен", Toast.LENGTH_SHORT).show()

        // Возврат на предыдущий экран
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