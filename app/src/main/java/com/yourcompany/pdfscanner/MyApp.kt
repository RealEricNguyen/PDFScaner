package com.yourcompany.pdfscanner

import android.app.Application
import org.opencv.android.OpenCVLoader

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        if (!OpenCVLoader.initDebug()) {
            throw RuntimeException("OpenCV init failed")
        }
    }
}