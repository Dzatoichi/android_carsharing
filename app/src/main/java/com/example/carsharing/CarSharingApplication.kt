package com.example.carsharing

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class CarSharingApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Устанавливаем API ключ ДО инициализации
        MapKitFactory.setApiKey("e861faef-6bf7-4748-b7f0-2ff9357fb5f3") // Замените на ваш ключ
        MapKitFactory.initialize(this)
    }
}