package com.ayahstudio.app

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ayahstudio.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedBackground: Uri? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedBackground = uri
                binding.selectedFile.text = "تم اختيار صورة: ${uri.lastPathSegment ?: "صورة"}"
            }
        }

    private val videoPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedBackground = uri
                binding.selectedFile.text = "تم اختيار فيديو: ${uri.lastPathSegment ?: "فيديو"}"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val surahs = resources.getStringArray(R.array.surah_names)
        binding.surahSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            surahs
        )

        binding.pickImageButton.setOnClickListener { imagePicker.launch("image/*") }
        binding.pickVideoButton.setOnClickListener { videoPicker.launch("video/*") }

        binding.createButton.setOnClickListener {
            val from = binding.verseFrom.text?.toString()?.toIntOrNull()
            val to = binding.verseTo.text?.toString()?.toIntOrNull()

            when {
                selectedBackground == null ->
                    Toast.makeText(this, "اختر صورة أو فيديو للخلفية أولاً", Toast.LENGTH_LONG).show()
                from == null || to == null || from < 1 || to < from ->
                    Toast.makeText(this, "أدخل نطاق آيات صحيحاً", Toast.LENGTH_LONG).show()
                else ->
                    Toast.makeText(
                        this,
                        "تم حفظ اختياراتك. سيتم تفعيل إنشاء الفيديو في المرحلة التالية.",
                        Toast.LENGTH_LONG
                    ).show()
            }
        }
    }
}
