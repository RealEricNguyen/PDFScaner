package com.yourcompany.pdfscanner

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityDocumentBinding
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfDocument
import android.provider.MediaStore
import android.content.ContentValues
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.RectF
import android.net.Uri
import android.content.Intent

class DocumentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDocumentBinding
    private var lastPdfUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityDocumentBinding.inflate(
                layoutInflater
            )
        binding.edtPdfName.setText(
            "Document_" +
                    System.currentTimeMillis()
        )
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Create PDF"
        binding.btnSharePdf.setOnClickListener {

            sharePdf()
        }

        binding.btnCreatePdf.setOnClickListener {

            createPdf()
        }
        binding.txtPages.text =
            "Pages: ${ScanSession.pages.size}"

        val items =
            mutableListOf<String>()

        for (i in ScanSession.pages.indices) {

            items.add(
                "Page ${i + 1}"
            )
        }

        binding.listPages.adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                items
            )
        binding.listPages.setOnItemLongClickListener {
                _,
                _,
                position,
                _
            ->

            confirmDeletePage(position)

            true
        }
    }
    private fun createPdf() {

        if (ScanSession.pages.isEmpty()) {

            Toast.makeText(
                this,
                "No pages",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val pdfDocument =
            PdfDocument()

        ScanSession.pages.forEachIndexed { index, page ->

            val bitmap =
                contentResolver.openInputStream(
                    android.net.Uri.parse(page.uri)
                )?.use {

                    BitmapFactory.decodeStream(it)
                }

            if (bitmap != null) {

                val pageInfo =
                    PdfDocument.PageInfo.Builder(
                        595,
                        842,
                        index + 1
                    ).create()

                val pdfPage =
                    pdfDocument.startPage(pageInfo)

                val canvas =
                    pdfPage.canvas

                val pageWidth = 595f
                val pageHeight = 842f

                val ratio =
                    minOf(
                        pageWidth / bitmap.width,
                        pageHeight / bitmap.height
                    )

                val drawWidth =
                    bitmap.width * ratio

                val drawHeight =
                    bitmap.height * ratio

                val left =
                    (pageWidth - drawWidth) / 2f

                val top =
                    (pageHeight - drawHeight) / 2f

                val destRect =
                    android.graphics.RectF(
                        left,
                        top,
                        left + drawWidth,
                        top + drawHeight
                    )

                canvas.drawBitmap(
                    bitmap,
                    null,
                    destRect,
                    null
                )

                pdfDocument.finishPage(
                    pdfPage
                )
            }
        }

        savePdf(pdfDocument)
    }
    private fun savePdf(
        pdfDocument: PdfDocument
    ) {

        var pdfName =
            binding.edtPdfName.text
                .toString()
                .trim()

        if (pdfName.isBlank()) {
            pdfName = "Document"
        }

        if (!pdfName.endsWith(".pdf")) {
            pdfName += ".pdf"
        }

        val values =
            ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    pdfName
                )

                put(
                    MediaStore.MediaColumns.MIME_TYPE,
                    "application/pdf"
                )

                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    "Documents/PDFScanner"
                )
            }

        val uri =
            contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                values
            )

        if (uri == null) {
            return
        }

        lastPdfUri = uri

        if (uri == null) {

            Toast.makeText(
                this,
                "Save failed",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        contentResolver
            .openOutputStream(uri)
            ?.use {

                pdfDocument.writeTo(it)
            }

        pdfDocument.close()

        Toast.makeText(
            this,
            "PDF Created",
            Toast.LENGTH_LONG
        ).show()

        val intent =
            Intent(
                this,
                PdfListActivity::class.java
            )

        startActivity(intent)
    }
    private fun sharePdf() {

        val uri =
            lastPdfUri ?: return

        val intent =
            Intent(
                Intent.ACTION_SEND
            )

        intent.type =
            "application/pdf"

        intent.putExtra(
            Intent.EXTRA_STREAM,
            uri
        )

        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        startActivity(
            Intent.createChooser(
                intent,
                "Share PDF"
            )
        )
    }
    override fun onSupportNavigateUp(): Boolean {

        finish()

        return true
    }
    private fun confirmDeletePage(
        position: Int
    ) {

        android.app.AlertDialog.Builder(this)

            .setTitle("Delete Page")

            .setMessage(
                "Delete Page ${position + 1} ?"
            )

            .setPositiveButton("Delete") {
                    _,
                    _
                ->

                ScanSession.pages.removeAt(
                    position
                )

                recreate()
            }

            .setNegativeButton(
                "Cancel",
                null
            )

            .show()
    }
}