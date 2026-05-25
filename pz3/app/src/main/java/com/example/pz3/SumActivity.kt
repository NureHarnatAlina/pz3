package com.example.pz3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pz3.databinding.ActivitySumBinding

class SumActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySumBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = getString(R.string.menu_sum)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSum.setOnClickListener {
            calculateSum()
        }
    }

    private fun calculateSum() {
        val firstText = binding.editFirst.text.toString().trim()
        val secondText = binding.editSecond.text.toString().trim()

        if (firstText.isEmpty() || secondText.isEmpty()) {
            binding.textResult.text = getString(R.string.error_empty)
            return
        }

        val first = firstText.toDoubleOrNull()
        val second = secondText.toDoubleOrNull()

        if (first == null || second == null) {
            binding.textResult.text = getString(R.string.error_format)
            return
        }

        val sum = first + second
        val sumText = if (sum % 1.0 == 0.0) sum.toLong().toString() else sum.toString()
        binding.textResult.text = "Сума: $sumText"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
