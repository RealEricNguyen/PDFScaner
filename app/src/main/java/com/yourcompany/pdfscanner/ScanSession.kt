package com.yourcompany.pdfscanner

import com.yourcompany.pdfscanner.model.ScanPage

object ScanSession {

    val pages =
        mutableListOf<ScanPage>()

    fun clear() {
        pages.clear()
    }
}