package com.ayahstudio.app

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.QuranRepository
import com.ayahstudio.app.data.QuranVerse
import com.ayahstudio.app.data.ReaderOption
import com.ayahstudio.app.data.ReaderRepository
import com.ayahstudio.app.data.TemplateRepository
import com.ayahstudio.app.data.VideoAspectRatio
import com.ayahstudio.app.databinding.ActivityMainBinding
import com.ayahstudio.app.video.VideoExporter
import com.ayahstudio.app.video.VideoFrame
import com.ayahstudio.app.video.VideoRenderer
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

@UnstableApi
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val quranRepository = QuranRepository()
    private val readerRepository = ReaderRepository()

    private var availableReaders: List<ReaderOption> = emptyList()

    private val worker = Executors.newSingleThreadExecutor()

    private lateinit var videoExporter: VideoExporter

    private var audioPlayer: ExoPlayer? = null

    private var requestId = 0
    private var audioRequestId = 0
    private var exportRequestId = 0

    private var selectedBackground: Uri? = null
    private var backgroundType: String? = null

    private var loadedVerses: List<QuranVerse> = emptyList()

    private var loadedSurahNumber: Int? = null
    private var loadedFromVerse: Int? = null
    private var loadedToVerse: Int? = null

    private var isPreparingVideo = false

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

        videoExporter = VideoExporter(this)

        setupSurahList()
        setupReaderList()
        setupVideoSizeList()
        setupPreviewSize()
        setupBackgroundPickers()
        setupFetchVersesButton()
        setupRecitationButtons()
        setupCreateButton()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun setupSurahList() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.surah_names)
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.surahSpinner.adapter = adapter
    }

    // تحميل القراء والروايات من الإنترنت

    private fun setupReaderList() {

        binding.readerStatus.text =
            "جارٍ تحميل مكتبة القراء من الإنترنت..."

        binding.readerSpinner.isEnabled = false

        readerRepository.fetchReaders(
            forceRefresh = true,

            callback = object : ReaderRepository.Callback {

                override fun onSuccess(readers: List<ReaderOption>) {

                    availableReaders = readers

                    val adapter = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_spinner_item,
                        availableReaders
                    )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.readerSpinner.adapter = adapter

                    binding.readerSpinner.isEnabled =
                        availableReaders.isNotEmpty()

                    binding.readerStatus.text =
                        "تم تحميل " + availableReaders.size +
                                " تسجيلاً لقارئ ورواية. اختر القارئ."
                }

                override fun onError(message: String) {

                    availableReaders = emptyList()

                    binding.readerSpinner.isEnabled = false

                    binding.readerStatus.text =
                        "تعذر تحميل القراء: $message"

                    showMessage(
                        "تعذر تحميل مكتبة القراء. تحقق من الإنترنت."
                    )
                }
            }
        )
    }

    private fun getSelectedReader(): ReaderOption? {

        return availableReaders.getOrNull(
            binding.readerSpinner.selectedItemPosition
        )
    }

    // ربط القراء الذين لديهم مصدر آيات منفصلة

    private fun getReaderEdition(reader: ReaderOption): String? {

        val name = reader.readerName.trim()

        return when {

            name.contains("مشاري العفاسي") ->
                "ar.alafasy"

            name.contains("عبد الباسط") ->
                "ar.abdulbasit"

            name.contains("الحصري") ->
                "ar.husary"

            else -> null
        }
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

    private fun setupPreviewSize() {

        binding.videoSizeSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updatePreviewSize(position)
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        binding.previewFrame.post {
            updatePreviewSize(
                binding.videoSizeSpinner.selectedItemPosition
            )
        }
    }

    private fun updatePreviewSize(position: Int) {

        binding.previewFrame.post {

            val frameWidth = binding.previewFrame.width

            if (frameWidth <= 0) return@post

            val ratio = when (position) {
                0 -> 16f / 9f
                1 -> 1f
                2 -> 9f / 16f
                else -> 16f / 9f
            }

            val newHeight = (frameWidth * ratio).toInt()

            val params = binding.previewFrame.layoutParams

            params.height = newHeight

            binding.previewFrame.layoutParams = params
            binding.previewFrame.requestLayout()
        }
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
                "تم اختيار الفيديو كخلفية"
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
                        "السورة تحتوي على $totalVerses آيات فقط"
                    )
                }

                else -> {

                    requestId++

                    val currentId = requestId

                    loadedVerses = emptyList()
                    loadedSurahNumber = null
                    loadedFromVerse = null
                    loadedToVerse = null

                    binding.fetchVersesButton.isEnabled = false

                    binding.quranStatus.text =
                        "جارٍ تحميل الآيات..."

                    binding.quranPreview.text = ""
                    binding.previewText.text = ""

                    quranRepository.fetchVerses(
                        surahNumber,
                        from,
                        to,

                        object : QuranRepository.Callback {

                            override fun onSuccess(
                                verses: List<QuranVerse>
                            ) {

                                if (currentId != requestId) return

                                binding.fetchVersesButton.isEnabled = true

                                val expected = to - from + 1

                                if (verses.size != expected) {

                                    showQuranError(
                                        "الآيات المستلمة غير مكتملة"
                                    )

                                    return
                                }

                                loadedVerses = verses

                                loadedSurahNumber = surahNumber
                                loadedFromVerse = from
                                loadedToVerse = to

                                binding.quranStatus.text =
                                    "تم تحميل ${verses.size} آيات بنجاح"

                                showVerseInPreview(0)
                            }

                            override fun onError(message: String) {

                                if (currentId != requestId) return

                                binding.fetchVersesButton.isEnabled = true

                                showQuranError(message)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun showVerseInPreview(index: Int) {

        if (index !in loadedVerses.indices) return

        val verse = loadedVerses[index]

        val surahName =
            binding.surahSpinner.selectedItem.toString()

        val verseText = "﴿${verse.text}﴾"

        val information =
            "$surahName • الآية ${verse.verseNumber}"

        binding.quranPreview.text =
            "$information\n\n$verseText"

        binding.previewText.text =
            "$verseText\n\n$information"

        binding.previewStatus.text =
            "الآية ${index + 1} من ${loadedVerses.size}"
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

            val from = binding.verseFrom.text
                ?.toString()
                ?.toIntOrNull()

            val to = binding.verseTo.text
                ?.toString()
                ?.toIntOrNull()

            val surah =
                binding.surahSpinner.selectedItemPosition + 1

            if (
                from == null ||
                to == null ||
                from < 1 ||
                to < from ||
                to > surahVerseCounts[surah - 1]
            ) {

                showMessage(
                    "أدخل نطاق الآيات بشكل صحيح أولاً"
                )

                return@setOnClickListener
            }

            val selectedReader = getSelectedReader()

            if (selectedReader == null) {

                showMessage(
                    "قائمة القراء غير محمّلة بعد"
                )

                return@setOnClickListener
            }

            val reader = selectedReader.readerName

            val edition = getReaderEdition(selectedReader)

            if (edition == null) {

                binding.readerStatus.text =
                    "التسجيل الصوتي لهذا القارئ غير مربوط بعد"

                showMessage(
                    "هذا القارئ غير مربوط بمصدر صوت يدعم الآيات المنفصلة حالياً"
                )

                return@setOnClickListener
            }

            playRecitation(
                surah,
                from,
                to,
                edition,
                reader
            )
        }

        binding.stopRecitationButton.setOnClickListener {

            audioRequestId++

            audioPlayer?.stop()
            audioPlayer?.clearMediaItems()

            binding.readerStatus.text =
                "تم إيقاف التلاوة"
        }
    }

    private fun playRecitation(
        surahNumber: Int,
        fromVerse: Int,
        toVerse: Int,
        edition: String,
        reader: String
    ) {

        audioRequestId++

        val currentId = audioRequestId

        audioPlayer?.stop()
        audioPlayer?.clearMediaItems()

        binding.readerStatus.text =
            "جارٍ تحميل تلاوة $reader..."

        worker.execute {

            var connection: HttpURLConnection? = null

            try {

                val url = URL(
                    "https://api.alquran.cloud/v1/surah/$surahNumber/$edition"
                )

                connection =
                    url.openConnection() as HttpURLConnection

                connection.connectTimeout = 15000
                connection.readTimeout = 20000

                val responseCode = connection.responseCode

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception("تعذر تحميل التلاوة")
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(response)

                if (json.optInt("code") != 200) {
                    throw Exception("بيانات التلاوة غير صحيحة")
                }

                val ayahs =
                    json.getJSONObject("data").getJSONArray("ayahs")

                val mediaItems = mutableListOf<MediaItem>()

                for (i in 0 until ayahs.length()) {

                    val ayah = ayahs.getJSONObject(i)

                    val number =
                        ayah.getInt("numberInSurah")

                    if (number in fromVerse..toVerse) {

                        val audioUrl =
                            ayah.optString("audio")

                        if (audioUrl.isNotBlank()) {

                            mediaItems.add(
                                MediaItem.fromUri(audioUrl)
                            )
                        }
                    }
                }

                if (mediaItems.size != toVerse - fromVerse + 1) {
                    throw Exception("التسجيلات الصوتية غير مكتملة")
                }

                runOnUiThread {

                    if (currentId != audioRequestId) {
                        return@runOnUiThread
                    }

                    if (audioPlayer == null) {

                        audioPlayer =
                            ExoPlayer.Builder(this).build()

                        audioPlayer?.addListener(
                            object : Player.Listener {

                                override fun onPlaybackStateChanged(
                                    playbackState: Int
                                ) {

                                    if (
                                        playbackState == Player.STATE_ENDED
                                    ) {

                                        binding.readerStatus.text =
                                            "انتهت التلاوة"
                                    }
                                }
                            }
                        )
                    }

                    audioPlayer?.setMediaItems(mediaItems)

                    audioPlayer?.prepare()
                    audioPlayer?.play()

                    binding.readerStatus.text =
                        "يتم تشغيل تلاوة $reader"
                }

            } catch (e: Exception) {

                runOnUiThread {

                    if (currentId != audioRequestId) {
                        return@runOnUiThread
                    }

                    binding.readerStatus.text =
                        "تعذر تحميل التلاوة"

                    showMessage(
                        e.message ?: "حدث خطأ أثناء تحميل الصوت"
                    )
                }

            } finally {

                connection?.disconnect()
            }
        }
    }

    private fun setupCreateButton() {

        binding.createButton.setOnClickListener {

            if (isPreparingVideo) {

                showMessage(
                    "هناك عملية إنشاء قيد التنفيذ"
                )

                return@setOnClickListener
            }

            val from = binding.verseFrom.text
                ?.toString()
                ?.toIntOrNull()

            val to = binding.verseTo.text
                ?.toString()
                ?.toIntOrNull()

            val surah =
                binding.surahSpinner.selectedItemPosition + 1

            when {

                selectedBackground == null -> {

                    showMessage(
                        "اختر خلفية أولاً"
                    )
                }

    
