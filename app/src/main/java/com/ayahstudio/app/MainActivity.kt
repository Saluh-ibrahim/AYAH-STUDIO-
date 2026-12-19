package com.ayahstudio.app

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ayahstudio.app.data.QuranRepository
import com.ayahstudio.app.data.QuranVerse
import com.ayahstudio.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quranRepository = QuranRepository()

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

        binding.selectedFile.text = "تم اختيار $type بنجاح"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSurahList()
        setupBackgroundPickers()
        setupFetchVersesButton()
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

    private fun setupFetchVersesButton() {

        binding.fetchVersesButton.setOnClickListener {

            val fromText = binding.verseFrom.text?.toString()?.trim()
            val toText = binding.verseTo.text?.toString()?.trim()

            val from = fromText?.toIntOrNull()
            val to = toText?.toIntOrNull()

            when {

                from == null || to == null -> {
                    binding.quranStatus.text =
                        "أدخل رقم الآية بشكل صحيح"
                }

                from < 1 || to < from -> {
                    binding.quranStatus.text =
                        "نطاق الآيات غير صحيح"
                }

                else -> {

                    val surahNumber =
                        binding.surahSpinner.selectedItemPosition + 1

                    binding.quranStatus.text =
                        "جارٍ تحميل الآيات..."

                    binding.quranPreview.text = ""

                    binding.fetchVersesButton.isEnabled = false

                    quranRepository.fetchVerses(
                        surahNumber,
                        from,
                        to,
                        object : QuranRepository.Callback {

                            override fun onSuccess(
                                verses: List<QuranVerse>
                            ) {

                                binding.fetchVersesButton.isEnabled = true

                                binding.quranStatus.text =
                                    "تم تحميل ${verses.size} آيات بنجاح"

                                binding.quranPreview.text =
                                    verses.joinToString("\n\n") {
                                        "﴿${it.text}﴾ ۞"
                                    }
                            }

                            override fun onError(message: String) {

                                binding.fetchVersesButton.isEnabled = true

                                binding.quranStatus.text = message
                                binding.quranPreview.text = ""
                            }
                        }
                    )
                }
            }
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

                from < 1 || to < from -> {
                    showMessage("نطاق الآيات غير صحيح")
                }

                else -> {

                    val selectedSurah =
                        binding.surahSpinner.selectedItem.toString()

                    showMessage(
                        "تم حفظ اختياراتك بنجاح\n" +
                        "السورة: $selectedSurah\n" +
                        "الآيات: $from - $to\n" +
                        "الخلفية: $backgroundType\n" +
                        "سيتم تفعيل إنشاء الفيديو في المرحلة التالية"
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

    override fun onDestroy() {
        quranRepository.shutdown()
        super.onDestroy()
    }
}
