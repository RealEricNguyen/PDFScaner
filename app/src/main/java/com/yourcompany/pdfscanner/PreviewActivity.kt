package com.yourcompany.pdfscanner

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityPreviewBinding
import android.content.Intent

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding

    private var imageUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityPreviewBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        imageUri =
            intent.getStringExtra(
                "image_uri"
            )

        imageUri?.let {

            binding.imageView.setImageURI(
                Uri.parse(it)
            )
        }

        binding.btnCrop.setOnClickListener {

            val intent =
                Intent(
                    this,
                    CropActivity::class.java
                )

            intent.putExtra(
                "image_uri",
                imageUri
            )

            startActivity(intent)
        }

        binding.btnUseImage.setOnClickListener {

            Toast.makeText(
                this,
                "Image Selected",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}