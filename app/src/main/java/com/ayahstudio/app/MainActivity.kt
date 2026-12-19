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
    private var backgroundType: String? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                setBackground(it, "صورة")
            }
        }

    private val videoPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                setBackground(it, "فيديو")
            }
        }

    private fun setBackground(uri: Uri, type: String) {
        selectedBackground = uri
        backgroundType = type

        binding.selectedFile.text =
            "تم اختيار $type بنجاح"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSurahList()
        setupBackgroundPickers()
        setupCreateButton()
    }

    private fun setupSurahList() {
        val surahs = resources.getStringArray(R.array.surah_names)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            surahs
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.surahSpinner.adapter = adapter
    }

    private fun setupBackgroundPickers() {

        binding.pickImageButton.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.pickVideoButton.setOnClickListener {
            videoPicker.launch("video/*")
        }
    }

    private fun setupCreateButton() {

        binding.createButton.setOnClickListener {

            val fromText = binding.verseFrom.text?.toString()?.trim()
            val toText = binding.verseTo.text?.toString()?.trim()

            val from = fromText?.toIntOrNull()
            val to = toText?.toIntOrNull()

            when {

                selectedBackground == null -> {
                    showMessage("اختر صورة أو فيديو للخلفية أولاً")
                }

                from == null || to == null -> {
                    showMessage("أدخل رقم الآية بشكل صحيح")
                }

                from < 1 || to < 1 -> {
                    showMessage("رقم الآية يجب أن يكون أكبر من صفر")
                }

                to < from -> {
                    showMessage("رقم الآية الأخيرة يجب أن يكون أكبر من أو يساوي الأولى")
                }

                else -> {
                    val selectedSurah =
                        binding.surahSpinner.selectedItem.toString()

                    showMessage(
                        "تم حفظ اختياراتك بنجاح\n" +
                        "السورة: $selectedSurah\n" +
                        "الآيات: $from - $to\n" +
                        "الخلفية: $backgroundType\n" +
                        "محرك إنشاء الفيديو سيُفعّل في المرحلة التالية"
                    )
                }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
