package com.ayahstudio.app

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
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
            uri?.let { setBackground(it, "صورة") }
        }

    private val videoPicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { setBackground(it, "فيديو") }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSurahList()
        setupReaderList()
        setupVideoSizeList()
        setupBackgroundPickers()
        setupFetchVersesButton()
        setupRecitationButtons()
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

    private fun setupReaderList() {
        val readers = listOf(
            "إسلام صبحي",
            "عبد الرحمن مسعد",
            "منصور السالمي",
            "مشاري العفاسي",
            "ماهر المعيقلي",
            "عبد الباسط عبد الصمد",
            "محمود خليل الحصري",
            "سعد الغامدي"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            readers
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.readerSpinner.adapter = adapter
    }

    private fun setupVideoSizeList() {
        val sizes = listOf(
            "عمودي 9:16",
            "مربع 1:1",
            "أفقي 16:9"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sizes
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.videoSizeSpinner.adapter = adapter
    }

    private fun setupBackgroundPickers() {
        binding.pickImageButton.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.pickVideoButton.setOnClickListener {
            videoPicker.launch("video/*")
        }
    }

    private fun setBackground(uri: Uri, type: String) {
        selectedBackground = uri
        backgroundType = type

        binding.selectedFile.text = "تم اختيار $type بنجاح"

        if (type == "صورة") {
            binding.previewBackgroundImage.setImageURI(uri)
            binding.previewStatus.text = "تم عرض الصورة في المعاينة"
        } else {
            binding.previewBackgroundImage.setImageURI(null)
            binding.previewStatus.text =
                "تم اختيار الفيديو. ستتم إضافة معاينة الفيديو لاحقاً"
        }
    }

    private fun setupFetchVersesButton() {
        binding.fetchVersesButton.setOnClickListener {

            val from = binding.verseFrom.text?.toString()?.toIntOrNull()
            val to = binding.verseTo.text?.toString()?.toIntOrNull()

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

                    binding.quranStatus.text = "جارٍ تحميل الآيات..."
                    binding.quranPreview.text = ""
                    binding.fetchVersesButton.isEnabled = false

                    quranRepository.fetchVerses(
                        surahNumber,
                        from,
                        to,
                        object : QuranRepository.Callback {

                            override fun onSuccess(verses: List<QuranVerse>) {
                                binding.fetchVersesButton.isEnabled = true

                                val text = verses.joinToString("\n\n") {
                                    "﴿${it.text}﴾ ۞"
                                }

                                binding.quranStatus.text =
                                    "تم تحميل ${verses.size} آيات بنجاح"

                                binding.quranPreview.text = text
                                binding.previewText.text = text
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

    private fun setupRecitationButtons() {
        binding.playRecitationButton.setOnClickListener {
            val reader = binding.readerSpinner.selectedItem.toString()

            binding.readerStatus.text =
                "تم اختيار $reader. تشغيل التسجيل سيُفعّل في المرحلة القادمة"
        }

        binding.stopRecitationButton.setOnClickListener {
            binding.readerStatus.text = "لا يوجد تسجيل قيد التشغيل"
        }
    }

    private fun setupCreateButton() {
        binding.createButton.setOnClickListener {

            val from = binding.verseFrom.text?.toString()?.toIntOrNull()
            val to = binding.verseTo.text?.toString()?.toIntOrNull()

            when {
                selectedBackground == null ->
                    showMessage("اختر صورة أو فيديو للخلفية أولاً")

                from == null || to == null ->
                    showMessage("أدخل أرقام الآيات بشكل صحيح")

                from < 1 || to < from ->
                    showMessage("نطاق الآيات غير صحيح")

                else -> {
                    val surah = binding.surahSpinner.selectedItem.toString()
                    val reader = binding.readerSpinner.selectedItem.toString()
                    val size = binding.videoSizeSpinner.selectedItem.toString()

                    showMessage(
                        "تم حفظ الإعدادات:\n" +
                        "السورة: $surah\n" +
                        "الآيات: $from - $to\n" +
                        "القارئ: $reader\n" +
                        "الأبعاد: $size\n" +
                        "الخلفية: $backgroundType\n" +
                        "محرك إنشاء الفيديو سيُضاف في المرحلة القادمة"
                    )
                }
            }
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        quranRepository.shutdown()
        super.onDestroy()
    }
}
