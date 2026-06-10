package com.yourcompany.pdfscanner

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityCropBinding
import java.text.SimpleDateFormat
import java.util.Locale
import android.content.Intent
import com.yourcompany.pdfscanner.utils.AutoCropper

class CropActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCropBinding

    private var originalBitmap: Bitmap? = null
    private var currentBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCropBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Crop"

        // ==============================
        // LOAD IMAGE FROM INTENT
        // ==============================
        val imageUri = intent.getStringExtra("image_uri")

        imageUri?.let {
            val uri = Uri.parse(it)

            // set for CropImageView
            binding.cropImageView.setImageUriAsync(uri)

            // decode bitmap for auto crop
            contentResolver.openInputStream(uri)?.use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                originalBitmap = bitmap
                currentBitmap = bitmap
            }
        }

        // ==============================
        // BUTTON: MANUAL CROP SAVE
        // ==============================
        binding.btnSaveCrop.setOnClickListener {
            saveCroppedImage()
        }

        // ==============================
        // BUTTON: AUTO CROP
        // ==============================
        binding.btnAutoCrop.setOnClickListener {
            autoCrop()
        }
    }

    // ==============================
    // MANUAL CROP SAVE
    // ==============================
    private fun saveCroppedImage() {

        val bitmap = binding.cropImageView.croppedImage

        if (bitmap == null) {
            Toast.makeText(this, "Crop failed", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = "CROP_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                    .format(System.currentTimeMillis()) +
                ".jpg"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PDFScanner/Cropped")
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        uri?.let {
            contentResolver.openOutputStream(it)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
            }

            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, FilterActivity::class.java)
            intent.putExtra("image_uri", uri.toString())
            startActivity(intent)
        }
    }

    // ==============================
    // AUTO CROP
    // ==============================
    private fun autoCrop() {

        val bitmap = originalBitmap

        if (bitmap == null) {
            Toast.makeText(this, "No image", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        Thread {

            // resize để tăng tốc + ổn định detect
            val resized = Bitmap.createScaledBitmap(
                bitmap,
                1200,
                (bitmap.height * 1200 / bitmap.width),
                true
            )

            val result = AutoCropper.crop(resized)

            runOnUiThread {

                binding.progressBar.visibility = View.GONE

                if (result != null) {

                    currentBitmap = result
                    binding.cropImageView.setImageBitmap(result)

                    Toast.makeText(
                        this,
                        "Auto crop success",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Cannot detect document",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        }.start()
    }

    // ==============================
    // RESIZE BITMAP (QUAN TRỌNG)
    // ==============================
    private fun resizeBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val ratio = width.toFloat() / height.toFloat()

        val newWidth: Int
        val newHeight: Int

        if (ratio > 1) {
            newWidth = maxSize
            newHeight = (maxSize / ratio).toInt()
        } else {
            newHeight = maxSize
            newWidth = (maxSize * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(
            bitmap,
            newWidth,
            newHeight,
            true
        )
    }

    // ==============================
    // BACK BUTTON
    // ==============================
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}