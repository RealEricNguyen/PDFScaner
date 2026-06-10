package com.yourcompany.pdfscanner

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.yourcompany.pdfscanner.databinding.ActivityScanBinding
import java.text.SimpleDateFormat
import java.util.Locale

class ScanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityScanBinding
    private var imageCapture: ImageCapture? = null

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)

        binding = ActivityScanBinding.inflate(layoutInflater)

        setContentView(binding.root)

        checkPermission()
        binding.btnCapture.setOnClickListener {
            takePhoto()
        }
        binding.btnGallery.setOnClickListener {

            galleryLauncher.launch(
                "image/*"
            )
        }
    }

    private fun checkPermission()
    {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) ==
            PackageManager.PERMISSION_GRANTED
        )
        {
            startCamera()
        }
        else
        {
            requestPermission.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    private val requestPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        )
        {
                granted ->

            if (granted)
            {
                startCamera()
            }
        }

    private fun startCamera()
    {
        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            val preview =
                Preview.Builder().build()

            imageCapture =
                ImageCapture.Builder()
                    .build()

            preview.surfaceProvider =
                binding.previewView.surfaceProvider

            val cameraSelector =
                CameraSelector.DEFAULT_BACK_CAMERA

            cameraProvider.unbindAll()

            cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageCapture
            )

        }, ContextCompat.getMainExecutor(this))
    }
    private fun takePhoto() {

        val imageCapture = imageCapture ?: return

        val fileName =
            SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.US
            ).format(System.currentTimeMillis()) + ".jpg"

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/PDFScanner"
            )
        }

        val outputOptions =
            ImageCapture.OutputFileOptions
                .Builder(
                    contentResolver,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )
                .build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults:
                    ImageCapture.OutputFileResults
                ) {

                    Toast.makeText(
                        this@ScanActivity,
                        "Ảnh đã lưu vào Pictures/PDFScanner",
                        Toast.LENGTH_LONG
                    ).show()
                }

                override fun onError(
                    exception: ImageCaptureException
                ) {

                    Toast.makeText(
                        this@ScanActivity,
                        "Lỗi: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }
    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            uri?.let {

                val intent =
                    Intent(
                        this,
                        PreviewActivity::class.java
                    )

                intent.putExtra(
                    "image_uri",
                    it.toString()
                )

                startActivity(intent)
            }
        }
}