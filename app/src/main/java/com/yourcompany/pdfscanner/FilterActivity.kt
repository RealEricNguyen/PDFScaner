package com.yourcompany.pdfscanner

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityFilterBinding
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.View
import android.content.ContentValues
import android.provider.MediaStore
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Locale
import com.yourcompany.pdfscanner.ScanSession
import com.yourcompany.pdfscanner.model.ScanPage
import android.content.Intent

class FilterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFilterBinding
    private var originalBitmap: Bitmap? = null
    private var currentBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityFilterBinding.inflate(
                layoutInflater
            )
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Filters"
        binding.btnSave.setOnClickListener {

            saveFilteredImage()
        }
        binding.btnGray.setOnClickListener {

            originalBitmap?.let {

                val grayBitmap =
                    createGrayScale(it)
                currentBitmap =
                    grayBitmap
                binding.imageView.setImageBitmap(
                    grayBitmap
                )
            }
        }
        binding.btnOriginal.setOnClickListener {

            originalBitmap?.let {
                currentBitmap =
                    it
                binding.imageView.setImageBitmap(
                    it
                )
            }
        }
        binding.btnBW.setOnClickListener {

            originalBitmap?.let { bitmap ->

                binding.progressBar.visibility =
                    View.VISIBLE

                Thread {

                    val bwBitmap =
                        createBlackWhite(bitmap)

                    runOnUiThread {

                        binding.progressBar.visibility =
                            View.GONE
                        currentBitmap =
                            bwBitmap
                        binding.imageView.setImageBitmap(
                            bwBitmap
                        )
                    }

                }.start()
            }
        }
        binding.btnEnhance.setOnClickListener {

            originalBitmap?.let {

                binding.progressBar.visibility =
                    View.VISIBLE

                Thread {

                    val enhanced =
                        createEnhance(it)

                    runOnUiThread {

                        currentBitmap =
                            enhanced

                        binding.imageView.setImageBitmap(
                            enhanced
                        )

                        binding.progressBar.visibility =
                            View.GONE
                    }

                }.start()
            }
        }


        val imageUri =
            intent.getStringExtra(
                "image_uri"
            )

        imageUri?.let {

            val inputStream =
                contentResolver.openInputStream(
                    Uri.parse(it)
                )

            val bitmap =
                BitmapFactory.decodeStream(
                    inputStream
                )

            originalBitmap =
                resizeBitmap(bitmap)
            currentBitmap =
                originalBitmap
            binding.imageView.setImageBitmap(
                originalBitmap
            )
        }
    }
    private fun createGrayScale(
        source: Bitmap
    ): Bitmap {

        val bitmap =
            Bitmap.createBitmap(
                source.width,
                source.height,
                Bitmap.Config.ARGB_8888
            )

        val canvas =
            Canvas(bitmap)

        val paint = Paint()

        val matrix = ColorMatrix()

        matrix.setSaturation(0f)

        paint.colorFilter =
            ColorMatrixColorFilter(matrix)

        canvas.drawBitmap(
            source,
            0f,
            0f,
            paint
        )

        return bitmap
    }
    private fun createBlackWhite(
        source: Bitmap
    ): Bitmap {

        val width = source.width
        val height = source.height

        val result =
            Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.ARGB_8888
            )

        for (x in 0 until width) {

            for (y in 0 until height) {

                val pixel =
                    source.getPixel(x, y)

                val r =
                    android.graphics.Color.red(pixel)

                val g =
                    android.graphics.Color.green(pixel)

                val b =
                    android.graphics.Color.blue(pixel)

                val gray =
                    (r + g + b) / 3

                val bw =
                    if (gray > 160)
                        255
                    else
                        0

                result.setPixel(
                    x,
                    y,
                    android.graphics.Color.rgb(
                        bw,
                        bw,
                        bw
                    )
                )
            }
        }

        return result
    }
    private fun createEnhance(
        source: Bitmap
    ): Bitmap {

        val result =
            Bitmap.createBitmap(
                source.width,
                source.height,
                source.config!!
            )

        val canvas =
            Canvas(result)

        val paint = Paint()

        val matrix = ColorMatrix(
            floatArrayOf(
                1.3f,0f,0f,0f,20f,
                0f,1.3f,0f,0f,20f,
                0f,0f,1.3f,0f,20f,
                0f,0f,0f,1f,0f
            )
        )

        paint.colorFilter =
            ColorMatrixColorFilter(matrix)

        canvas.drawBitmap(
            source,
            0f,
            0f,
            paint
        )

        return result
    }
    private fun resizeBitmap(
        bitmap: Bitmap,
        maxSize: Int = 1200
    ): Bitmap {

        val width = bitmap.width
        val height = bitmap.height

        val ratio =
            width.toFloat() / height.toFloat()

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
    private fun saveFilteredImage() {

        val bitmap =
            currentBitmap ?: return

        val fileName =
            "FILTER_" +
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
                "Pictures/PDFScanner/Filtered"
            )
        }

        val uri =
            contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            )

        if (uri == null) {

            Toast.makeText(
                this,
                "Save failed",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        contentResolver.openOutputStream(uri)
            ?.use { stream ->

                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    stream
                )
            }
        ScanSession.pages.add(
            ScanPage(
                uri.toString()
            )
        )
        android.util.Log.d(
            "PDFScanner",
            "Pages = ${ScanSession.pages.size}"
        )
        Toast.makeText(
            this,
            "Saved to Filtered",
            Toast.LENGTH_SHORT
        ).show()
        val intent =
            Intent(
                this,
                DocumentActivity::class.java
            )

        startActivity(intent)
    }
    override fun onSupportNavigateUp(): Boolean {

        finish()

        return true
    }
}