package com.example.manualocr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var tvResult: TextView
    private lateinit var btnCamera: Button
    private lateinit var btnGallery: Button

    // Offline Text Recognizer
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    // Camera Launcher (Thumbnail only for simplicity in this demo)
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap)
            runOCR(bitmap)
        }
    }

    // Gallery Launcher
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imageView.setImageURI(uri)
            try {
                val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
                runOCR(bitmap)
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        tvResult = findViewById(R.id.tvResult)
        btnCamera = findViewById(R.id.btnCamera)
        btnGallery = findViewById(R.id.btnGallery)

        btnCamera.setOnClickListener {
            cameraLauncher.launch(null)
        }

        btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }
    }

    private fun runOCR(bitmap: Bitmap) {
        tvResult.text = "Processing..."
        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val resultText = visionText.text
                if (resultText.isEmpty()) {
                    tvResult.text = "No text found."
                } else {
                    tvResult.text = resultText
                }
            }
            .addOnFailureListener { e ->
                tvResult.text = "Error: ${e.localizedMessage}"
                e.printStackTrace()
            }
    }
}
