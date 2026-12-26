package com.example.plancareai.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.view.View
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.plancareai.R
import com.example.plancareai.ml.PlantDiseaseClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private var imageUri: Uri? = null
    private lateinit var imageView: ImageView
    private lateinit var imageHint: TextView
    private lateinit var analyzeBtn: Button
    private lateinit var classifier: PlantDiseaseClassifier

    private val getImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageUri = it
                imageView.setImageURI(it)
                imageHint.visibility = View.GONE
                analyzeBtn.isEnabled = true
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        classifier = PlantDiseaseClassifier(this)
        imageView = findViewById(R.id.imageView)
        imageHint = findViewById(R.id.imageHint)
        val selectBtn = findViewById<Button>(R.id.selectBtn)
        analyzeBtn = findViewById(R.id.analyzeBtn)
        val plantSpinner = findViewById<Spinner>(R.id.plantSpinner)

        val plants = listOf(
            "Mısır",
            "Pirinç",
            "Domates",
            "Buğday",
            "Ayçiçeği",
            "Arpa"
        )

        plantSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            plants
        )

        analyzeBtn.isEnabled = false

        selectBtn.setOnClickListener {
            getImage.launch("image/*")
        }

        analyzeBtn.setOnClickListener {
            val uri = imageUri
            val selectedPlant = plantSpinner.selectedItem.toString()

            if (uri != null) {
                analyzeOffline(uri, selectedPlant)
            } else {
                Toast.makeText(this, "Önce resim seç", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun analyzeOffline(uri: Uri, selectedPlant: String) {
        analyzeBtn.isEnabled = false
        Toast.makeText(this, "Analiz ediliyor...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) {
                try {
                    classifier.classify(uri, selectedPlant)
                } catch (e: Exception) {
                    e.printStackTrace()
                    PlantDiseaseClassifier.DetectionResult("Analiz " +
                            "hatası: ${e.message}", 0f)
                }
            }

            analyzeBtn.isEnabled = true

            val confidenceText = if (result.confidence > 0f) {
                " (%${(result.confidence * 100).roundToInt()})"
            } else {
                ""
            }

            Toast.makeText(
                this@MainActivity,
                result.label + confidenceText,
                Toast.LENGTH_LONG
            ).show()

            val intent = Intent(this@MainActivity, ResultActivity::class.java)
            intent.putExtra("result", result.label)
            intent.putExtra("confidence", result.confidence)
            intent.putExtra("plant", selectedPlant)
            startActivity(intent)
        }
    }
}
