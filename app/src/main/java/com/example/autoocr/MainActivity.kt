package com.example.autoocr

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var tvResult: TextView
    private lateinit var btnCamera: Button
    private lateinit var btnGallery: Button
    private lateinit var rgMode: RadioGroup

    // Local OCR
    private val localRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    
    // Cloud OCR
    private val client = OkHttpClient()
    private val API_URL = "http://10.0.2.2:5000/ocr"

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap)
            processImage(bitmap)
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imageView.setImageURI(uri)
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(this.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
                }
                processImage(bitmap)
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
        rgMode = findViewById(R.id.rgMode)
        btnCamera.setOnClickListener {
            cameraLauncher.launch(null)
        }

        btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }
    }

    private fun processImage(bitmap: Bitmap) {
        tvResult.text = "Processing..."
        if (rgMode.checkedRadioButtonId == R.id.rbLocal) {
            runLocalOCR(bitmap)
        } else {
            runCloudOCR(bitmap)
        }
    }

    private fun runLocalOCR(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        localRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                val result = visionText.text
                tvResult.text = if (result.isEmpty()) "No text found locally." else result
            }
            .addOnFailureListener { e ->
                tvResult.text = "Local Error: ${e.localizedMessage}"
            }
    }

    private fun runCloudOCR(bitmap: Bitmap) {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
        val byteArray = stream.toByteArray()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", "image.jpg", byteArray.toRequestBody("image/jpeg".toMediaType()))
            .addFormDataPart("patient_name", "Bhot Vallerie Pinto")
            .addFormDataPart("age", "048")
            .addFormDataPart("gender", "Male")
            .addFormDataPart("test", "ST-911")
            .build()

        val request = Request.Builder()
            .url(API_URL)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    tvResult.text = "Cloud Error: ${e.localizedMessage}"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                runOnUiThread {
                    if (response.isSuccessful && responseBody != null) {
                        try {
                            val jsonObj = JSONObject(responseBody)
                            val finalConfidence = jsonObj.getDouble("final_confidence")
                            val status = jsonObj.getString("status")
                            val message = jsonObj.getString("message")
                            
                            val resultText = "Status: $status\nConfidence: $finalConfidence%\nMessage: $message"
                            tvResult.text = resultText
                            
                        } catch (e: Exception) {
                            tvResult.text = "Parse Error: $responseBody"
                        }
                    } else {
                        tvResult.text = "API Error ${response.code}: $responseBody"
                    }
                }
            }
        })
    }
}
