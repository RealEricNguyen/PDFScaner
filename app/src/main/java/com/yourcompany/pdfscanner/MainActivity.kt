package com.yourcompany.pdfscanner

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityMainBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        binding.btnScan.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ScanActivity::class.java
                )
            )
        }

        binding.btnMyPdf.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    PdfListActivity::class.java
                )
            )
        }
    }
}