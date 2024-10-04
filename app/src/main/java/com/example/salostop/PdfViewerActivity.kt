package com.example.salostop

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var pdfView: PDFView
    private lateinit var imageView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_viewer)

        pdfView = findViewById(R.id.pdfView)
        imageView = findViewById(R.id.imageView) // Ensure you have an ImageView in your layout

        // Get the PDF URL and type from the Intent
        val fileUrl = intent.getStringExtra("FILE_URL") ?: return
        val fileType = intent.getStringExtra("FILE_TYPE") ?: return

        when (fileType) {
            "PDF" -> {
                loadPdfFromUrl(fileUrl)
            }
            "IMAGE" -> {
                loadImageFromUrl(fileUrl)
            }
            else -> {
                Utils.showToast(this, "Unsupported file type")
            }
        }
    }

    private fun loadPdfFromUrl(pdfUrl: String) {
        val client = OkHttpClient()
        val request = Request.Builder().url(pdfUrl).build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.e("PDF Load Error", "Failed to load PDF: ${e.message}")
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    val responseBody = response.peekBody(Long.MAX_VALUE)
                    val inputStream = responseBody.byteStream()
                    runOnUiThread {
                        pdfView.fromStream(inputStream).load()
                        pdfView.visibility = View.VISIBLE // Show PDF view
                        imageView.visibility = View.GONE // Hide ImageView
                    }
                } else {
                    Log.e("PDF Load Error", "Unexpected code")
                }
            }
        })
    }

    private fun loadImageFromUrl(imageUrl: String) {
        val client = OkHttpClient()
        val request = Request.Builder().url(imageUrl).build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.e("Image Load Error", "Failed to load image: ${e.message}")
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    val responseBody = response.peekBody(Long.MAX_VALUE)
                    val inputStream = responseBody.byteStream()
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    runOnUiThread {
                        imageView.setImageBitmap(bitmap)
                        imageView.visibility = View.VISIBLE // Show ImageView
                        pdfView.visibility = View.GONE // Hide PDF view
                    }
                } else {
                    Log.e("Image Load Error", "Unexpected code")
                }
            }
        })
    }
}
