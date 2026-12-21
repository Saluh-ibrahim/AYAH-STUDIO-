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
                showMessage("هناك عملية إنشاء قيد التنفيذ")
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
                    showMessage("اختر خلفية أولاً")
                }

                from == null || to == null -> {
                    showMessage("أدخل أرقام الآيات بشكل صحيح")
                }

                from < 1 ||
                to < from ||
                to > surahVerseCounts[surah - 1] -> {
                    showMessage("نطاق الآيات غير صحيح")
                }

                loadedVerses.isEmpty() ||
                loadedSurahNumber != surah ||
                loadedFromVerse != from ||
                loadedToVerse != to -> {
                    showMessage("حمّل الآيات أولاً")
                }

                getSelectedReader() == null -> {
                    showMessage("انتظر تحميل قائمة القراء واختر قارئاً")
                }

                else -> {
                    startVideoCreation(surah, from, to)
                }
            }
        }
    }

    private fun startVideoCreation(
        surahNumber: Int,
        fromVerse: Int,
        toVerse: Int
    ) {

        val selectedReader = getSelectedReader()

        if (selectedReader == null) {
            showMessage("قائمة القراء غير محمّلة")
            return
        }

        val reader = selectedReader.readerName
        val edition = getReaderEdition(selectedReader)

        if (edition == null) {

            showMessage(
                "اختر قارئاً مربوطاً بمصدر صوت متاح"
            )

            return
        }

        val background = selectedBackground ?: return

        val verses = loadedVerses.toList()

        val surahName =
            binding.surahSpinner.selectedItem.toString()

        val ratio = when (
            binding.videoSizeSpinner.selectedItemPosition
        ) {
            0 -> VideoAspectRatio.VERTICAL
            1 -> VideoAspectRatio.SQUARE
            else -> VideoAspectRatio.HORIZONTAL
        }

        val dimensions = when (ratio) {
            VideoAspectRatio.VERTICAL -> Pair(480, 854)
            VideoAspectRatio.SQUARE -> Pair(480, 480)
            VideoAspectRatio.HORIZONTAL -> Pair(854, 480)
        }

        val template = TemplateRepository.getDefault()

        val settings = EditorSettings(
            aspectRatio = ratio,
            backgroundUri = background.toString(),
            backgroundColor = template.backgroundColor,
            verseTextColor = template.textColor,
            verseFontSize = template.fontSizeSp,
            verseBold = template.textBold,
            verseAlignment = template.alignment,
            showSurahName = template.showSurahName,
            showVerseNumber = template.showVerseNumber,
            showBismillah = template.showBismillah,
            watermarkEnabled = false,
            decorationEnabled = template.decorationEnabled,
            translationEnabled = false
        )

        isPreparingVideo = true
        binding.createButton.isEnabled = false

        binding.previewStatus.text =
            "جارٍ تجهيز ملفات الفيديو والصوت..."

        exportRequestId++

        val currentExportId = exportRequestId

        worker.execute {

            val downloadedAudio = mutableListOf<File>()
            val frames = mutableListOf<VideoFrame>()

            try {

                val audioUrls = fetchAudioUrls(
                    surahNumber,
                    fromVerse,
                    toVerse,
                    edition
                )

                if (audioUrls.size != verses.size) {
                    throw Exception("عدد التسجيلات لا يطابق عدد الآيات")
                }

                for (index in audioUrls.indices) {

                    val audioFile = downloadAudio(
                        audioUrls[index],
                        currentExportId,
                        index
                    )

                    downloadedAudio.add(audioFile)

                    val duration = getAudioDuration(audioFile)

                    val verse = verses[index]

                    val bitmap = VideoRenderer.renderFrame(
                        context = this@MainActivity,
                        settings = settings,
                        template = template,
                        verseText = verse.text,
                        surahName = surahName,
                        verseNumber = verse.verseNumber,
                        translationText = "",
                        width = dimensions.first,
                        height = dimensions.second
                    )

                    frames.add(
                        VideoFrame(
                            bitmap = bitmap,
                            durationMs = duration
                        )
                    )

                    val progress = index + 1

                    runOnUiThread {

                        if (currentExportId == exportRequestId) {
                            binding.previewStatus.text =
                                "تجهيز الإطارات: $progress من ${verses.size}"
                        }
                    }
                }

                runOnUiThread {

                    if (currentExportId != exportRequestId) {
                        frames.forEach {
                            if (!it.bitmap.isRecycled) it.bitmap.recycle()
                        }
                        return@runOnUiThread
                    }

                    binding.previewStatus.text =
                        "جارٍ إنشاء ملف الفيديو..."

                    videoExporter.export(
                        frames = frames,
                        audioFiles = downloadedAudio,

                        callback = object : VideoExporter.Callback {

                            override fun onCompleted(outputFile: File) {

                                isPreparingVideo = false
                                binding.createButton.isEnabled = true

                                binding.previewStatus.text =
                                    "تم إنشاء الفيديو بنجاح"

                                showMessage(
                                    "اكتمل الفيديو بنجاح!\n${outputFile.absolutePath}"
                                )
                            }

                            override fun onError(message: String) {

                                isPreparingVideo = false
                                binding.createButton.isEnabled = true

                                binding.previewStatus.text =
                                    "تعذر إنشاء الفيديو"

                                showMessage(message)
                            }
                        }
                    )

                    // محرك التصدير يحفظ الصور المؤقتة
                    // قبل عودة الدالة.
                    frames.forEach {
                        if (!it.bitmap.isRecycled) {
                            it.bitmap.recycle()
                        }
                    }
                }

            } catch (e: Exception) {

                frames.forEach {
                    if (!it.bitmap.isRecycled) {
                        it.bitmap.recycle()
                    }
                }

                runOnUiThread {

                    if (currentExportId != exportRequestId) return@runOnUiThread

                    isPreparingVideo = false
                    binding.createButton.isEnabled = true

                    binding.previewStatus.text =
                        "حدث خطأ أثناء تجهيز الفيديو"

                    showMessage(
                        e.message ?: "تعذر تجهيز الفيديو"
                    )
                }
            }
        }
    }

    private fun fetchAudioUrls(
        surahNumber: Int,
        fromVerse: Int,
        toVerse: Int,
        edition: String
    ): List<String> {

        val url = URL(
            "https://api.alquran.cloud/v1/surah/$surahNumber/$edition"
        )

        val connection =
            url.openConnection() as HttpURLConnection

        try {

            connection.connectTimeout = 15000
            connection.readTimeout = 20000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("تعذر الوصول إلى مصدر التلاوة")
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONObject(response)

            if (json.optInt("code") != 200) {
                throw Exception("استجابة مصدر التلاوة غير صحيحة")
            }

            val ayahs =
                json.getJSONObject("data").getJSONArray("ayahs")

            val urls = mutableListOf<String>()

            for (i in 0 until ayahs.length()) {

                val ayah = ayahs.getJSONObject(i)

                val number =
                    ayah.getInt("numberInSurah")

                if (number in fromVerse..toVerse) {

                    val audio = ayah.optString("audio")

                    if (audio.isNotBlank()) {
                        urls.add(audio)
                    }
                }
            }

            return urls

        } finally {
            connection.disconnect()
        }
    }

    private fun downloadAudio(
        audioUrl: String,
        exportId: Int,
        index: Int
    ): File {

        val directory = File(
            cacheDir,
            "ayah_audio_$exportId"
        )

        if (!directory.exists() && !directory.mkdirs()) {
            throw Exception("تعذر إنشاء مجلد الصوت")
        }

        val destination = File(
            directory,
            "verse_$index.mp3"
        )

        val temporary = File(
            directory,
            "verse_$index.part"
        )

        val connection =
            URL(audioUrl).openConnection() as HttpURLConnection

        try {

            connection.connectTimeout = 20000
            connection.readTimeout = 30000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("تعذر تنزيل التسجيل الصوتي")
            }

            connection.inputStream.use { input ->

                FileOutputStream(temporary).use { output ->

                    val buffer = ByteArray(8192)

                    var count: Int
                    var total = 0L

                    while (input.read(buffer).also { count = it } != -1) {

                        total += count

                        if (total > 50L * 1024L * 1024L) {
                            throw Exception("حجم التسجيل أكبر من الحد المسموح")
                        }

                        output.write(buffer, 0, count)
                    }

                    output.flush()
                }
            }

            if (!temporary.exists() || temporary.length() == 0L) {
                throw Exception("ملف التسجيل فارغ")
            }

            if (destination.exists()) {
                destination.delete()
            }

            if (!temporary.renameTo(destination)) {
                throw Exception("تعذر حفظ التسجيل الصوتي")
            }

            return destination

        } finally {

            connection.disconnect()

            if (temporary.exists()) {
                temporary.delete()
            }
        }
    }

    private fun getAudioDuration(file: File): Long {

        val retriever = MediaMetadataRetriever()

        try {

            retriever.setDataSource(file.absolutePath)

            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            if (duration <= 0L) {
                throw Exception("تعذر تحديد مدة أحد التسجيلات")
            }

            return duration

        } finally {
            retriever.release()
        }
    }

    override fun onDestroy() {

        requestId++
        audioRequestId++
        exportRequestId++

        try {
            videoExporter.cancel()
        } catch (_: Exception) {
        }

        audioPlayer?.release()
        audioPlayer = null

        worker.shutdownNow()

        quranRepository.shutdown()
        readerRepository.close()

        super.onDestroy()
    }
}
