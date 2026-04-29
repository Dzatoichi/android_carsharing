package com.example.carsharing.screens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import com.example.carsharing.R
import com.example.carsharing.model.CarSharingViewModel
import com.google.android.material.navigation.NavigationView
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.mapview.MapView
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL

class SecondAc : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var mapView: MapView
    private lateinit var viewModel: CarSharingViewModel

    // Координаты Красноярска
    private val KRASNOYARSK_LAT = 56.0153
    private val KRASNOYARSK_LON = 92.8932

    // Для управления корутинами
    private val scope = CoroutineScope(Dispatchers.Main)

    // Флаг для отслеживания инициализации карты
    private var isMapReady = false
    private var pendingCars: List<com.example.carsharing.model.CarEntity>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.second_ac)
        supportActionBar?.hide()

        viewModel = ViewModelProvider(this).get(CarSharingViewModel::class.java)

        initViews()
        setupClickListeners()
        setupMap()
        observeCars()

        // Загружаем данные с OpenStreetMap API
        loadOSMData()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)
        mapView = findViewById(R.id.mapview)
    }

    private fun setupMap() {
        val map = mapView.map

        // Ждем полной инициализации карты
        mapView.postDelayed({
            map.move(
                CameraPosition(Point(KRASNOYARSK_LAT, KRASNOYARSK_LON), 12.0f, 0.0f, 0.0f)
            )
            map.isZoomGesturesEnabled = true
            map.isScrollGesturesEnabled = true
            map.isRotateGesturesEnabled = true
            map.isTiltGesturesEnabled = true
            map.isFastTapEnabled = true

            mapView.map.mapObjects.clear()

            // Помечаем карту как готовую
            isMapReady = true
            Log.d("SecondAc", "Map is ready for markers")

            // Если есть ожидающие машины, добавляем их
            pendingCars?.let { cars ->
                Log.d("SecondAc", "Adding ${cars.size} pending cars to map")
                addCarMarkers(cars)
                pendingCars = null
            }
        }, 500) // 500ms задержка для гарантированной инициализации
    }

    private fun observeCars() {
        viewModel.allCars.observe(this) { cars ->
            Log.d("SecondAc", "Cars observed: ${cars.size} items, isMapReady: $isMapReady")

            if (cars.isNotEmpty()) {
                if (isMapReady) {
                    // Карта готова - добавляем маркеры сразу
                    addCarMarkers(cars)
                } else {
                    // Карта еще не готова - сохраняем машины для добавления позже
                    Log.d("SecondAc", "Map not ready yet, storing ${cars.size} cars")
                    pendingCars = cars
                }
            } else {
                Log.d("SecondAc", "No cars available")
            }
        }
    }

    private fun addCarMarkers(cars: List<com.example.carsharing.model.CarEntity>) {
        Log.d("SecondAc", "Adding ${cars.size} car markers to map")

        val mapObjects = mapView.map.mapObjects

        // Очищаем ВСЕ старые маркеры перед добавлением новых
        mapObjects.clear()

        // Добавляем дополнительную задержку для гарантии
        mapView.postDelayed({
            cars.forEachIndexed { index, car ->
                Log.d("SecondAc", "Adding marker $index for: ${car.model} at (${car.latitude}, ${car.longitude})")

                val point = Point(car.latitude, car.longitude)
                val placemark = mapObjects.addPlacemark(point)

                // Сохраняем данные автомобиля в маркер
                placemark.userData = car

                // Устанавливаем цвет маркера в зависимости от доступности
                if (car.isAvailable) {
                    placemark.setIcon(createLargeColoredPin("#4CAF50")) // Зеленый для доступных
                } else {
                    placemark.setIcon(createLargeColoredPin("#F44336")) // Красный для занятых
                }

                val iconStyle = com.yandex.mapkit.map.IconStyle().apply {
                    scale = 1.8f
                }
                placemark.setIconStyle(iconStyle)

                // Добавляем обработчик клика
                placemark.addTapListener { mapObject, point ->
                    Log.d("SecondAc", "Marker tapped: ${car.model}")

                    // Получаем данные автомобиля из маркера
                    val tappedCar = mapObject.userData as? com.example.carsharing.model.CarEntity
                    if (tappedCar != null) {
                        onCarMarkerClick(tappedCar)
                    } else {
                        Log.e("SecondAc", "Failed to get car data from marker")
                    }
                    true
                }
            }

            Log.d("SecondAc", "Finished adding ${cars.size} markers")
        }, 100) // 100ms дополнительная задержка
    }

    // Функция для загрузки АЗС с OpenStreetMap через Overpass API
    private fun loadOSMData() {
        scope.launch {
            try {
                // Загружаем АЗС
                loadFuelStations()

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@SecondAc,
                    "Ошибка загрузки данных OSM",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private suspend fun loadFuelStations() {
        withContext(Dispatchers.IO) {
            try {
                // Overpass API запрос для АЗС в радиусе 5 км от центра Красноярска
                val query = """
                    [out:json];
                    node[amenity=fuel]
                    (around:15000,${KRASNOYARSK_LAT},${KRASNOYARSK_LON});
                    out;
                """.trimIndent()

                val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                val url = "https://overpass-api.de/api/interpreter?data=$encodedQuery"

                val jsonText = URL(url).readText()
                val fuelStations = parseOSMData(jsonText, "АЗС")

                withContext(Dispatchers.Main) {
                    addOSMMarkers(fuelStations, "#FF9800") // Оранжевый для АЗС
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun parseOSMData(jsonText: String, type: String): List<OSMNode> {
        val nodes = mutableListOf<OSMNode>()
        try {
            val jsonObject = JSONObject(jsonText)
            val elements = jsonObject.getJSONArray("elements")

            for (i in 0 until elements.length()) {
                val element = elements.getJSONObject(i)
                val lat = element.getDouble("lat")
                val lon = element.getDouble("lon")
                val tags = element.optJSONObject("tags")
                val name = tags?.optString("name", type) ?: type

                nodes.add(OSMNode(lat, lon, name, type))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return nodes
    }

    private fun addOSMMarkers(nodes: List<OSMNode>, colorHex: String) {
        val mapObjects = mapView.map.mapObjects

        nodes.forEach { node ->
            val point = Point(node.lat, node.lon)
            val placemark = mapObjects.addPlacemark(point)
            placemark.setUserData(node)

            // Создаем маркер меньшего размера для OSM объектов
            placemark.setIcon(createSmallColoredPin(colorHex))

            val iconStyle = com.yandex.mapkit.map.IconStyle().apply {
                scale = 1.2f
            }
            placemark.setIconStyle(iconStyle)

            placemark.addTapListener { mapObject, point ->
                onOSMMarkerClick(node)
                true
            }
        }

        // Показываем уведомление о загрузке
        if (nodes.isNotEmpty()) {
            Toast.makeText(
                this,
                "Загружено ${nodes.size} ${nodes.first().type}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun createLargeColoredPin(colorHex: String): com.yandex.runtime.image.ImageProvider {
        val size = 56
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor(colorHex)
            isAntiAlias = true
        }

        val radius = size / 2f - 6
        canvas.drawCircle(size / 2f, size / 2f, radius, paint)

        paint.color = android.graphics.Color.WHITE
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(size / 2f, size / 2f, radius, paint)

        return com.yandex.runtime.image.ImageProvider.fromBitmap(bitmap)
    }

    // Меньшие маркеры для OSM объектов
    private fun createSmallColoredPin(colorHex: String): com.yandex.runtime.image.ImageProvider {
        val size = 36
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor(colorHex)
            isAntiAlias = true
        }

        val radius = size / 2f - 4
        canvas.drawCircle(size / 2f, size / 2f, radius, paint)

        paint.color = android.graphics.Color.WHITE
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(size / 2f, size / 2f, radius, paint)

        return com.yandex.runtime.image.ImageProvider.fromBitmap(bitmap)
    }

    private fun onCarMarkerClick(car: com.example.carsharing.model.CarEntity) {
        Log.d("SecondAc", "Car marker clicked: ${car.model}, Available: ${car.isAvailable}, ID: ${car.id}")

        // Показываем всплывающее сообщение
        Toast.makeText(
            this,
            "${car.model} - ${if (car.isAvailable) "Доступна" else "Занята"} - $${car.pricePerHour}/час",
            Toast.LENGTH_SHORT
        ).show()

        // Если автомобиль доступен, показываем диалог с деталями
        if (car.isAvailable) {
            showCarDetailsDialog(car)
        }
    }

    private fun onOSMMarkerClick(node: OSMNode) {
        Toast.makeText(
            this,
            "${node.name}\n(${node.type})",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun showCarDetailsDialog(car: com.example.carsharing.model.CarEntity) {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle(car.model)
            .setMessage("Бренд: ${car.brand}\n" +
                    "Госномер: ${car.licensePlate}\n" +
                    "Цена: $${car.pricePerHour}/час\n" +
                    "Пробег: ${car.mileage} км\n" +
                    "Уровень топлива: ${car.fuelLevel}%")
            .setPositiveButton("Выбрать") { dialog, which ->
                val intent = Intent(this, FiveAc::class.java).apply {
                    putExtra("CAR_ID", car.id)
                    putExtra("CAR_MODEL", car.model)
                    putExtra("CAR_LICENSE_PLATE", car.licensePlate)
                    putExtra("CAR_PRICE", car.pricePerHour)
                    putExtra("CAR_IMAGE_NAME", car.imageName)
                }
                startActivity(intent)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun setupClickListeners() {
        val auto_list_button: View = findViewById(R.id.auto_list_button)
        val settingsButton: View = findViewById(R.id.settings_button)

        auto_list_button.setOnClickListener {
            val intent = Intent(this, ThirdAc::class.java)
            startActivity(intent)
        }

        settingsButton.setOnClickListener {
            drawerLayout.openDrawer(navView)
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_profile -> true
                R.id.nav_history -> true
                R.id.nav_payment -> true
                else -> false
            }
        }

        findViewById<View>(R.id.rv3h457axxtn).setOnClickListener {
            if (drawerLayout.isDrawerOpen(navView)) {
                drawerLayout.closeDrawer(navView)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("SecondAc", "onResume - refreshing car data")

        // Принудительно обновляем данные автомобилей
        viewModel.loadAllCars()

        // Сбрасываем флаг готовности карты при возврате
        isMapReady = false
        pendingCars = null

        // Добавляем задержку для гарантированного обновления карты
        mapView.postDelayed({
            isMapReady = true
            viewModel.allCars.value?.let { cars ->
                if (cars.isNotEmpty()) {
                    addCarMarkers(cars)
                }
            }
        }, 300)
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel() // Отменяем все корутины при уничтожении активности
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(navView)) {
            drawerLayout.closeDrawer(navView)
        } else {
            super.onBackPressed()
        }
    }

    // Data class для OSM объектов
    data class OSMNode(
        val lat: Double,
        val lon: Double,
        val name: String,
        val type: String
    )
}