package com.example.pz3

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pz3.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGoSum.setOnClickListener {
            startActivity(Intent(this, SumActivity::class.java))
        }

        binding.btnGoCalendar.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
    }
}
