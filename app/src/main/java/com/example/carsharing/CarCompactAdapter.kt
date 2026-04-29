package com.example.carsharing.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Button
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.carsharing.R
import com.example.carsharing.model.CarEntity

class CarCompactAdapter(
    private val onCarClick: (CarEntity) -> Unit,
    private val onEditClick: (CarEntity) -> Unit,
    private val onDeleteClick: (CarEntity) -> Unit
) : ListAdapter<CarEntity, CarCompactAdapter.CarCompactViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarCompactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_car_compact, parent, false)
        return CarCompactViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarCompactViewHolder, position: Int) {
        val car = getItem(position)
        holder.bind(car)

        holder.itemView.setOnClickListener {
            onCarClick(car)
        }

        // Обработчики для кнопок редактирования и удаления
        holder.btnEdit.setOnClickListener {
            onEditClick(car)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(car)
        }
    }

    inner class CarCompactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val carImage: ImageView = itemView.findViewById(R.id.ivCarImage)
        private val modelTextView: TextView = itemView.findViewById(R.id.tvCarModel)
        private val licensePlateTextView: TextView = itemView.findViewById(R.id.tvLicensePlate)
        private val statusTextView: TextView = itemView.findViewById(R.id.tvStatus)
        private val priceTextView: TextView = itemView.findViewById(R.id.tvPrice)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

        fun bind(car: CarEntity) {
            modelTextView.text = car.model
            licensePlateTextView.text = car.licensePlate
            priceTextView.text = "$${car.pricePerHour}/час"

            // Загружаем изображение по имени
            loadCarImage(car.imageName)

            // Настройка статуса
            if (car.isAvailable) {
                statusTextView.text = "Доступна"
                statusTextView.setBackgroundResource(R.drawable.status_available_bg)
            } else {
                statusTextView.text = "Занята"
                statusTextView.setBackgroundResource(R.drawable.status_unavailable_bg)
            }
        }

        private fun loadCarImage(imageName: String) {
            val context = itemView.context
            val resourceId = context.resources.getIdentifier(
                imageName,
                "drawable",
                context.packageName
            )

            if (resourceId != 0) {
                carImage.setImageResource(resourceId)
            } else {
                // Если изображение не найдено, используем placeholder
                carImage.setImageResource(R.drawable.car_placeholder)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CarEntity>() {
            override fun areItemsTheSame(oldItem: CarEntity, newItem: CarEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: CarEntity, newItem: CarEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}