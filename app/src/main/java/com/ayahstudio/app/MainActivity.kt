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

    private var loadedVerses: List<QuranVerse> = emptyList()
    private var loadedSurahNumber: Int? = null
    private var loadedFromVerse: Int? = null
    private var loadedToVerse: Int? = null

    private var requestId = 0

    private val surahVerseCounts = intArrayOf(
        7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
        123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
        112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
        34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
        54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
        60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
        14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
        28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
        29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
        15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
        11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
        5, 4, 5, 6
    )

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                setBackground(it, "صورة")
            }
        }

    private val videoPicker =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                setBackground(it, "فيديو")
            }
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
        val surahs = resources.getStringArray(
            R.array.surah_names
        )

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

        binding.selectedFile.text =
            "تم اختيار $type بنجاح"

        if (type == "صورة") {
            binding.previewBackgroundImage.setImageURI(uri)

            binding.previewStatus.text =
                "تم عرض الصورة في المعاينة"

        } else {
            binding.previewBackgroundImage.setImageURI(null)

            binding.previewStatus.text =
                "تم اختيار الفيديو. معاينة الفيديو ستُضاف لاحقاً"
        }
    }

    private fun setupFetchVersesButton() {

        binding.fetchVersesButton.setOnClickListener {

            val from = binding.verseFrom.text
                ?.toString()
                ?.toIntOrNull()

            val to = binding.verseTo.text
                ?.toString()
                ?.toIntOrNull()

            val surahNumber =
                binding.surahSpinner.selectedItemPosition + 1

            val totalVerses =
                surahVerseCounts[surahNumber - 1]

            when {

                from == null || to == null -> {
                    showQuranError(
                        "أدخل رقم الآية بشكل صحيح"
                    )
                }

                from < 1 || to < from -> {
                    showQuranError(
                        "نطاق الآيات غير صحيح"
                    )
                }

                to > totalVerses -> {
                    showQuranError(
                        "هذه السورة تحتوي على $totalVerses آيات فقط"
                    )
                }

                else -> {

                    requestId++
                    val currentRequestId = requestId

                    loadedVerses = emptyList()
                    loadedSurahNumber = null
                    loadedFromVerse = null
                    loadedToVerse = null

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

                                if (currentRequestId != requestId) {
                                    return
                                }

                                binding.fetchVersesButton.isEnabled = true

                                val expectedCount =
                                    to - from + 1

                                if (verses.size != expectedCount) {

                                    showQuranError(
                                        "الآيات المستلمة غير مكتملة"
                                    )

                                    return
                                }

                                loadedVerses = verses
                                loadedSurahNumber = surahNumber
                                loadedFromVerse = from
                                loadedToVerse = to

                                val text = verses.joinToString("\n\n") {
                                    "﴿${it.text}﴾ ۞"
                                }

                                binding.quranStatus.text =
                                    "تم تحميل ${verses.size} آيات بنجاح"

                                binding.quranPreview.text = text
                                binding.previewText.text = text
                            }

                            override fun onError(message: String) {

                                if (currentRequestId != requestId) {
                                    return
                                }

                                binding.fetchVersesButton.isEnabled = true

                                loadedVerses = emptyList()
                                loadedSurahNumber = null
                                loadedFromVerse = null
                                loadedToVerse = null

                                binding.quranStatus.text = message
                                binding.quranPreview.text = ""
                                binding.previewText.text = ""
                            }
                        }
                    )
                }
            }
        }
    }

    private fun showQuranError(message: String) {
        loadedVerses = emptyList()
        loadedSurahNumber = null
        loadedFromVerse = null
        loadedToVerse = null

        binding.quranStatus.text = message
        binding.quranPreview.text = ""
        binding.previewText.text = ""

        binding.fetchVersesButton.isEnabled = true
    }

    private fun setupRecitationButtons() {

        binding.playRecitationButton.setOnClickListener {

            val reader =
                binding.readerSpinner.selectedItem.toString()

            binding.readerStatus.text =
                "تم اختيار $reader. تشغيل التلاوة سيُفعّل في المرحلة القادمة"
        }

        binding.stopRecitationButton.setOnClickListener {

            binding.readerStatus.text =
                "لا يوجد تسجيل قيد التشغيل"
        }
    }

    private fun setupCreateButton() {

        binding.createButton.setOnClickListener {

            val from = binding.verseFrom.text
                ?.toString()
                ?.toIntOrNull()

            val to = binding.verseTo.text
                ?.toString()
                ?.toIntOrNull()

            val surahNumber =
                binding.surahSpinner.selectedItemPosition + 1

            val totalVerses =
                surahVerseCounts[surahNumber - 1]

            when {

                selectedBackground == null -> {
                    showMessage(
                        "اختر صورة أو فيديو للخلفية أولاً"
                    )
                }

                from == null || to == null -> {
                    showMessage(
                        "أدخل أرقام الآيات بشكل صحيح"
                    )
                }

                from < 1 || to < from || to > totalVerses -> {
                    showMessage(
                        "نطاق الآيات غير صحيح"
                    )
                }

                loadedVerses.isEmpty() ||
                loadedSurahNumber != surahNumber ||
                loadedFromVerse != from ||
                loadedToVerse != to -> {

                    showMessage(
                        "حمّل الآيات أولاً وتأكد من اختيار السورة والنطاق الصحيح"
                    )
                }

                else -> {

                    val surah =
                        binding.surahSpinner.selectedItem.toString()

                    val reader =
                        binding.readerSpinner.selectedItem.toString()

                    val size =
                        binding.videoSizeSpinner.selectedItem.toString()

                    showMessage(
                        "تم التحقق من إعدادات الفيديو:\n" +
                        "السورة: $surah\n" +
                        "الآيات: $from - $to\n" +
                        "القارئ: $reader\n" +
                        "الأبعاد: $size\n" +
                        "الخلفية: $backgroundType\n" +
                        "الآيات جاهزة للمرحلة التالية.\n" +
                        "محرك إنشاء الفيديو سيُضاف لاحقاً."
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
        requestId++
        quranRepository.shutdown()
        super.onDestroy()
    }
}
