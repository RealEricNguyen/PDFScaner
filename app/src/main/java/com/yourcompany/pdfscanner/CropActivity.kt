package com.yourcompany.pdfscanner

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityCropBinding
import com.canhub.cropper.CropImageView
import android.content.ContentValues
import android.provider.MediaStore
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Locale

class CropActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCropBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityCropBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        val imageUri =
            intent.getStringExtra(
                "image_uri"
            )

        imageUri?.let {

            binding.cropImageView.setImageUriAsync(
                Uri.parse(it)
            )
        }
        binding.btnSaveCrop.setOnClickListener {

            saveCroppedImage()
        }
    }
    private fun saveCroppedImage() {

        val bitmap =
            binding.cropImageView.getCroppedImage()

        if (bitmap == null) {

            Toast.makeText(
                this,
                "Crop failed",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val fileName =
            "CROP_" +
                    SimpleDateFormat(
                        "yyyyMMdd_HHmmss",
                        Locale.US
                    ).format(System.currentTimeMillis()) +
                    ".jpg"

        val values = ContentValues().apply {

            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                fileName
            )

            put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg"
            )

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/PDFScanner/Cropped"
            )
        }

        val uri =
            contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            )

        uri?.let {

            contentResolver.openOutputStream(it)
                ?.use { stream ->

                    bitmap.compress(
                        android.graphics.Bitmap.CompressFormat.JPEG,
                        95,
                        stream
                    )
                }

            Toast.makeText(
                this,
                "Saved!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}