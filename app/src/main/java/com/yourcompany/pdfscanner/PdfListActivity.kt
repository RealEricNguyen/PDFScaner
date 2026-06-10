package com.yourcompany.pdfscanner

import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.yourcompany.pdfscanner.databinding.ActivityPdfListBinding
import com.yourcompany.pdfscanner.model.PdfFile
import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Toast

class PdfListActivity : AppCompatActivity() {

    private lateinit var binding:
            ActivityPdfListBinding

    private val pdfFiles =
        mutableListOf<PdfFile>()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityPdfListBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "My PDFs"
        loadPdf()
    }

    private fun loadPdf() {
        pdfFiles.clear()
        val items =
            mutableListOf<String>()

        val projection =
            arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME
            )

        val selection =
            "${MediaStore.Files.FileColumns.MIME_TYPE}=?"

        val selectionArgs =
            arrayOf(
                "application/pdf"
            )

        val cursor =
            contentResolver.query(
                MediaStore.Files.getContentUri("external"),
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
            )

        cursor?.use {

            val idIndex =
                it.getColumnIndexOrThrow(
                    MediaStore.Files.FileColumns._ID
                )

            val nameIndex =
                it.getColumnIndexOrThrow(
                    MediaStore.Files.FileColumns.DISPLAY_NAME
                )

            while (it.moveToNext()) {

                val id =
                    it.getLong(idIndex)

                val name =
                    it.getString(nameIndex)

                val uri =
                    ContentUris.withAppendedId(
                        MediaStore.Files.getContentUri("external"),
                        id
                    )

                pdfFiles.add(
                    PdfFile(
                        name,
                        uri
                    )
                )

                items.add(name)
            }
        }

        binding.listPdf.adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                items
            )
        binding.listPdf.setOnItemClickListener {
                _,
                _,
                position,
                _
            ->

            openPdf(
                pdfFiles[position].uri
            )
        }
        binding.listPdf.setOnItemLongClickListener {
                _,
                _,
                position,
                _
            ->

            showPdfMenu(position)

            true
        }
        if (items.isEmpty())
        {
            binding.txtEmpty.visibility =
                View.VISIBLE

            binding.listPdf.visibility =
                View.GONE
        }
        else
        {
            binding.txtEmpty.visibility =
                View.GONE

            binding.listPdf.visibility =
                View.VISIBLE
        }
    }
    private fun openPdf(
        uri: Uri
    ) {

        try {

            val intent =
                Intent(
                    Intent.ACTION_VIEW
                )

            intent.setDataAndType(
                uri,
                "application/pdf"
            )

            intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            startActivity(intent)

        } catch (e: Exception) {

            android.widget.Toast.makeText(
                this,
                "Không tìm thấy ứng dụng đọc PDF",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
    private fun deletePdf(
        uri: Uri
    ) {

        val rows =
            contentResolver.delete(
                uri,
                null,
                null
            )

        if (rows > 0) {

            android.widget.Toast.makeText(
                this,
                "PDF Deleted",
                android.widget.Toast.LENGTH_SHORT
            ).show()

            recreate()

        } else {

            android.widget.Toast.makeText(
                this,
                "Delete Failed",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }
    private fun showPdfMenu(
        position: Int
    ) {

        val options =
            arrayOf(
                "Open",
                "Share",
                "Rename",
                "Delete"
            )

        android.app.AlertDialog.Builder(this)
            .setItems(options) {
                    _,
                    which
                ->

                when(which) {

                    0 ->
                        openPdf(
                            pdfFiles[position].uri
                        )

                    1 ->
                        sharePdf(
                            pdfFiles[position].uri
                        )

                    2 ->
                        renamePdf(position)

                    3 ->
                        confirmDelete(position)
                }
            }
            .show()
    }
    private fun renamePdf(
        position: Int
    ) {

        val editText =
            android.widget.EditText(this)

        editText.setText(
            pdfFiles[position].name
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("Rename PDF")
            .setView(editText)

            .setPositiveButton("OK") {
                    _,
                    _
                ->

                var finalName =
                    editText.text.toString()

                if (!finalName.endsWith(".pdf"))
                {
                    finalName += ".pdf"
                }
                if (finalName.isBlank())
                {
                    Toast.makeText(
                        this,
                        "File name cannot be empty",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setPositiveButton
                }
                renamePdfFile(
                    pdfFiles[position].uri,
                    finalName
                )
            }

            .setNegativeButton(
                "Cancel",
                null
            )

            .show()
    }
    private fun renamePdfFile(
        uri: Uri,
        newName: String
    ) {

        val values =
            android.content.ContentValues()

        values.put(
            MediaStore.MediaColumns.DISPLAY_NAME,
            newName
        )

        contentResolver.update(
            uri,
            values,
            null,
            null
        )

        android.widget.Toast.makeText(
            this,
            "Renamed",
            android.widget.Toast.LENGTH_SHORT
        ).show()

        recreate()
    }
    private fun confirmDelete(
        position: Int
    ) {

        android.app.AlertDialog.Builder(this)

            .setTitle("Delete PDF")

            .setMessage(
                "Delete ${pdfFiles[position].name} ?"
            )

            .setPositiveButton("Delete") {
                    _,
                    _
                ->

                deletePdf(
                    pdfFiles[position].uri
                )
            }

            .setNegativeButton(
                "Cancel",
                null
            )

            .show()
    }
    private fun sharePdf(
        uri: Uri
    ) {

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
}