package com.example.carsharing.screens

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import com.bumptech.glide.Glide
import com.example.carsharing.R

class FirstAc : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.first_ac)

        findViewById<View>(R.id.rk17gn99w8mb).setOnClickListener {
            val intent = Intent(this, SecondAc::class.java)
            startActivity(intent)
        }
    }
}