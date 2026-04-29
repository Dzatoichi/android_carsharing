package com.example.carsharing.screens

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.carsharing.R
import com.google.android.material.textfield.TextInputEditText

class FiveAc : AppCompatActivity() {

    private var carId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.five_ac)

        // Получаем ID автомобиля из предыдущего экрана
        carId = intent.getLongExtra("CAR_ID", -1)
        val carModel = intent.getStringExtra("CAR_MODEL") ?: "автомобиля"

        if (carId == -1L) {
            Toast.makeText(this, "Ошибка: автомобиль не выбран", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Обработчик кнопки назад
        findViewById<android.view.View>(R.id.back_button).setOnClickListener {
            finishWithTransition()
        }

        // Обработчик ввода адреса
        val addressEditText = findViewById<TextInputEditText>(R.id.address_edit_text)

        addressEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                processAddressInput()
                true
            } else {
                false
            }
        }

        // Альтернативный вариант - по нажатию Enter на клавиатуре
        addressEditText.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                processAddressInput()
                true
            } else {
                false
            }
        }
    }

    private fun processAddressInput() {
        val addressEditText = findViewById<TextInputEditText>(R.id.address_edit_text)
        val address = addressEditText.text.toString().trim()

        if (address.isNotEmpty()) {
            // Переход на следующую активность с передачей ВСЕХ данных автомобиля
            val intent = Intent(this, SixAc::class.java).apply {
                putExtra("address", address)
                putExtra("CAR_ID", carId)
                putExtra("CAR_MODEL", intent.getStringExtra("CAR_MODEL") ?: "")
                putExtra("CAR_LICENSE_PLATE", intent.getStringExtra("CAR_LICENSE_PLATE") ?: "")
                putExtra("CAR_PRICE", intent.getDoubleExtra("CAR_PRICE", 0.0))
                putExtra("CAR_IMAGE_NAME", intent.getStringExtra("CAR_IMAGE_NAME") ?: "")
            }
            startActivity(intent)
        } else {
            Toast.makeText(this, "Введите адрес", Toast.LENGTH_SHORT).show()
        }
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