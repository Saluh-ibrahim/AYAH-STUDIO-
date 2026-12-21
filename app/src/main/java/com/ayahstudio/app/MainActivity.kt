package com.ayahstudio.app

import android.graphics.Bitmap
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
import com.ayahstudio.app.editor.TemplateAdapter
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
    private var previewRequestId = 0

    private var selectedBackground: Uri? = null

    private var loadedVerses: List<QuranVerse> = emptyList()

    private var loadedSurahNumber: Int? = null
    private var loadedFromVerse: Int? = null
    private var loadedToVerse: Int? = null

    private var selectedTemplate =
        TemplateRepository.getDefault()

    private var displayedPreviewBitmap: Bitmap? = null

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
            uri?.let { setBackground(it) }
        }

    private val videoPicker =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let { setBackground(it) }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        videoExporter = VideoExporter(this)

        setupSurahList()
        setupTemplateList()
        setupReaderList()
        setupVideoSizeList()
        setupPreviewSize()
        setupBackgroundPickers()
        setupFetchVersesButton()
        setupRecitationButtons()
        setupTranslationOption()
        setupCreateButton()

        updatePreview()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    // ==========================================
    // السور القرآنية
    // ==========================================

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

        binding.surahSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updatePreview()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }

    // ==========================================
    // مكتبة القوالب
    // ==========================================

    private fun setupTemplateList() {

        val templates = TemplateRepository.getAll()

        binding.templateCount.text =
            "عدد القوالب: ${templates.size}"

        binding.selectedTemplateName.text =
            selectedTemplate.name

        binding.templateList.adapter = TemplateAdapter(
            this,
            templates
        ) { template ->

            selectedTemplate = template

            binding.selectedTemplateName.text = template.name

            updatePreview()

            binding.previewStatus.text =
                "تم اختيار قالب: ${template.name}"
        }
    }

    // ==========================================
    // مكتبة القراء
    // ==========================================

    private fun setupReaderList() {

        binding.readerStatus.text =
            "جارٍ تحميل مكتبة القراء..."

        binding.readerSpinner.isEnabled = false

        readerRepository.fetchReaders(
            forceRefresh = true,
            callback = object : ReaderRepository.Callback {

                override fun onSuccess(readers: List<ReaderOption>) {

                    availableReaders = readers.filter { reader ->
                        reader.serverUrl.isNotBlank() &&
                            reader.availableSurahs.isNotEmpty()
                    }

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
                        if (availableReaders.isNotEmpty()) {
                            "تم تحميل ${availableReaders.size} تسجيلاً صوتياً"
                        } else {
                            "لا توجد تسجيلات متاحة حالياً"
                        }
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

    /**
     * مصادر الآيات المنفصلة المدعومة حالياً.
     * بقية القراء يستخدمون رابط السورة الكاملة.
     */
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

    // ==========================================
    // أبعاد الفيديو
    // ==========================================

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

    private fun getSelectedAspectRatio(): VideoAspectRatio {

        return when (binding.videoSizeSpinner.selectedItemPosition) {
            0 -> VideoAspectRatio.VERTICAL
            1 -> VideoAspectRatio.SQUARE
            else -> VideoAspectRatio.HORIZONTAL
        }
    }

    private fun getVideoDimensions(): Pair<Int, Int> {

        return when (getSelectedAspectRatio()) {
            VideoAspectRatio.VERTICAL -> Pair(480, 854)
            VideoAspectRatio.SQUARE -> Pair(480, 480)
            VideoAspectRatio.HORIZONTAL -> Pair(854, 480)
        }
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
                    updatePreview()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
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

            val params = binding.previewFrame.layoutParams
            params.height = (frameWidth * ratio).toInt()

            binding.previewFrame.layoutParams = params
            binding.previewFrame.requestLayout()
        }
    }

    // ==========================================
    // إعدادات الترجمة
    // ==========================================

    private fun setupTranslationOption() {
        binding.translationCheckBox.setOnCheckedChangeListener { _, _ ->
            updatePreview()
        }
    }

    // ==========================================
    // الخلفيات
    // ==========================================

    private fun setupBackgroundPickers() {

        binding.pickImageButton.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.pickVideoButton.setOnClickListener {
            videoPicker.launch("video/*")
        }
    }

    private fun setBackground(uri: Uri) {

        selectedBackground = uri

        binding.selectedFile.text =
            "تم اختيار الخلفية بنجاح"

        updatePreview()

        binding.previewStatus.text =
            "جارٍ تحديث المعاينة..."
    }

    // ==========================================
    // إعدادات التصميم
    // ==========================================

    private fun createEditorSettings(
        template: com.ayahstudio.app.data.VideoTemplate,
        ratio: VideoAspectRatio,
        background: Uri?,
        translationEnabled: Boolean
    ): EditorSettings {

        return EditorSettings(
            selectedTemplateId = template.id,
            aspectRatio = ratio,
            verseFontSize = template.fontSizeSp,
            verseTextColor = template.textColor,
            verseBold = template.textBold,
            verseAlignment = template.alignment,
            translationEnabled = translationEnabled,
            translationFontSize = template.translationFontSizeSp,
            translationTextColor = template.translationColor,
            showSurahName = template.showSurahName,
            showVerseNumber = template.showVerseNumber,
            showBismillah = template.showBismillah,
            watermarkEnabled = template.watermarkEnabled,
            watermarkColor = template.watermarkColor,
            watermarkFontSize = template.watermarkSizeSp,
            backgroundUri = background?.toString(),
            backgroundColor = template.backgroundColor,
            backgroundOverlayColor = template.overlayColor,
            decorationEnabled = template.decorationEnabled
        )
    }

    // ==========================================
    // المعاينة
    // ==========================================

    private fun updatePreview() {

        if (!::binding.isInitialized) return

        previewRequestId++
        val currentRequest = previewRequestId

        val template = selectedTemplate
        val background = selectedBackground
        val ratio = getSelectedAspectRatio()
        val dimensions = getVideoDimensions()

        val translationEnabled =
            binding.translationCheckBox.isChecked

        val surahName =
            binding.surahSpinner.selectedItem?.toString() ?: ""

        val verse = loadedVerses.firstOrNull()

        val verseText = verse?.text
            ?: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

        val translationText =
            if (translationEnabled) verse?.translation ?: "" else ""

        val settings = createEditorSettings(
            template,
            ratio,
            background,
            translationEnabled
        )

        binding.previewStatus.text =
            "جارٍ تجهيز المعاينة..."

        worker.execute {

            var bitmap: Bitmap? = null

            try {

                bitmap = VideoRenderer.renderFrame(
                    context = this@MainActivity,
                    settings = settings,
                    template = template,
                    verseText = verseText,
                    surahName = surahName,
                    verseNumber = verse?.verseNumber ?: 0,
                    translationText = translationText,
                    width = dimensions.first,
                    height = dimensions.second
                )

                runOnUiThread {

                    if (
                        currentRequest != previewRequestId ||
                        isFinishing ||
                        isDestroyed
                    ) {
                        bitmap?.recycle()
                        return@runOnUiThread
                    }

                    val oldBitmap = displayedPreviewBitmap
                    displayedPreviewBitmap = bitmap

                    binding.previewBackgroundImage.setImageBitmap(bitmap)

                    binding.previewBackgroundImage.visibility =
                        View.VISIBLE

                    binding.previewText.visibility = View.GONE

                    oldBitmap?.let {
                        if (!it.isRecycled) it.recycle()
                    }

                    binding.previewStatus.text =
                        "المعاينة جاهزة • ${template.name}"
                }

            } catch (e: Exception) {

                bitmap?.let {
                    if (!it.isRecycled) it.recycle()
                }

                runOnUiThread {

                    if (currentRequest == previewRequestId) {
                        binding.previewStatus.text =
                            "تعذر تحديث المعاينة"

                        showMessage(
                            e.message ?: "حدث خطأ أثناء رسم المعاينة"
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // تحميل الآيات والترجمة
    // ==========================================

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
                    showQuranError("أدخل رقم الآية بشكل صحيح")
                }

                from < 1 || to < from -> {
                    showQuranError("نطاق الآيات غير صحيح")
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
                        "جارٍ تحميل الآيات والترجمة..."

                    binding.quranPreview.text = ""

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
                                    "تم تحميل ${verses.size} آيات وترجماتها"

                                showVerseInPreview(0)
                                updatePreview()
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

        val translation =
            if (binding.translationCheckBox.isChecked) {
                "\n\n${verse.translation}"
            } else {
                ""
            }

        binding.quranPreview.text =
            "$information\n\n$verseText$translation"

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
        binding.fetchVersesButton.isEnabled = true

        updatePreview()
    }

    // ==========================================
    // تشغيل التلاوة
    // ==========================================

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
                showMessage("أدخل نطاق الآيات بشكل صحيح أولاً")
                return@setOnClickListener
            }

            val selectedReader = getSelectedReader()

            if (selectedReader == null) {
                showMessage("قائمة القراء غير محمّلة بعد")
                return@setOnClickListener
            }

            if (!selectedReader.hasSurah(surah)) {
                showMessage(
                    "هذا القارئ لا يملك تسجيلاً لهذه السورة"
                )
                return@setOnClickListener
            }

            val edition = getReaderEdition(selectedReader)

            if (edition != null) {

                playRecitation(
                    surah,
                    from,
                    to,
                    edition,
                    selectedReader.readerName
                )

            } else {

                playFullSurah(
                    selectedReader,
                    surah
                )
            }
        }

        binding.stopRecitationButton.setOnClickListener {

            audioRequestId++

            audioPlayer?.stop()
            audioPlayer?.clearMediaItems()

            binding.readerStatus.text =
                "تم إيقاف التلاوة"
        }
    }

    /**
     * تشغيل السورة كاملة للقارئ الذي لا يوفر
     * تسجيلات منفصلة للآيات.
     */
    private fun playFullSurah(
        reader: ReaderOption,
        surahNumber: Int
    ) {

        val audioUrl = reader.getSurahAudioUrl(surahNumber)

        if (audioUrl.isNullOrBlank()) {
            showMessage("تسجيل هذه السورة غير متوفر لهذا القارئ")
            return
        }

        audioRequestId++
        val currentId = audioRequestId

        binding.readerStatus.text =
            "جارٍ تحميل سورة كاملة بصوت ${reader.readerName}..."

        try {

            if (audioPlayer == null) {
                audioPlayer = ExoPlayer.Builder(this).build()

                audioPlayer?.addListener(
                    object : Player.Listener {

                        override fun onPlaybackStateChanged(
                            playbackState: Int
                        ) {

                            if (playbackState == Player.STATE_ENDED) {
                                binding.readerStatus.text =
                                    "انتهت التلاوة"
                            }
                        }
                    }
                )
            }

            audioPlayer?.stop()
            audioPlayer?.clearMediaItems()

            audioPlayer?.setMediaItem(
                MediaItem.fromUri(audioUrl)
            )

            audioPlayer?.prepare()
            audioPlayer?.play()

            binding.readerStatus.text =
                "يتم تشغيل سورة كاملة بصوت ${reader.readerName}"

        } catch (e: Exception) {

            if (currentId == audioRequestId) {
                binding.readerStatus.text =
                    "تعذر تشغيل التلاوة"

                showMessage(
                    e.message ?: "حدث خطأ أثناء تشغيل الصوت"
                )
            }
        }
    }

    /**
     * تشغيل الآيات المنفصلة للقارئ الذي يدعمها.
     */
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

                if (
                    connection.responseCode !=
                    HttpURLConnection.HTTP_OK
                ) {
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

                    val number = ayah.getInt("numberInSurah")

                    if (number in fromVerse..toVerse) {

                        val audioUrl = ayah.optString("audio")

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

    // ==========================================
    // إنشاء الفيديو
    // ==========================================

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

        val edition = getReaderEdition(selectedReader)

        if (edition == null) {

            showMessage(
                "هذا القارئ يشغّل السورة كاملة، ولا تتوفر له حالياً آيات منفصلة لتصدير فيديو متزامن."
            )

            return
        }

        val background = selectedBackground ?: return
        val verses = loadedVerses.toList()

        val surahName =
            binding.surahSpinner.selectedItem.toString()

        val template = selectedTemplate
        val ratio = getSelectedAspectRatio()
        val dimensions = getVideoDimensions()

        val translationEnabled =
            binding.translationCheckBox.isChecked

        val settings = createEditorSettings(
            template,
            ratio,
            background,
            translationEnabled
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
                    throw Exception(
                        "عدد التسجيلات لا يطابق عدد الآيات"
                    )
                }

                for (index in audioUrls.indices) {

                    if (currentExportId != exportRequestId) {
                        throw Exception(
                            "تم إلغاء عملية إنشاء الفيديو"
                        )
                    }

                    val audioFile = downloadAudio(
                        audioUrls[index],
                        currentExportId,
                        index
                    )

                    downloadedAudio.add(audioFile)

                    val duration = getAudioDuration(audioFile)
                    val verse = verses[index]

                    val translationText =
                        if (translationEnabled) {
                            verse.translation
                        } else {
                            ""
                        }

                    val bitmap = VideoRenderer.renderFrame(
                        context = this@MainActivity,
                        settings = settings,
                        template = template,
                        verseText = verse.text,
                        surahName = surahName,
                        verseNumber = verse.verseNumber,
                        translationText = translationText,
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
                                "تجهيز الفيديو: $progress من ${verses.size}"
                        }
                    }
                }

                runOnUiThread {

                    if (currentExportId != exportRequestId) {

                        frames.forEach {
                            if (!it.bitmap.isRecycled) {
                                it.bitmap.recycle()
                            }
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

                    if (currentExportId != exportRequestId) {
                        return@runOnUiThread
                    }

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

    // ==========================================
    // روابط التلاوة المنفصلة
    // ==========================================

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

            if (
                connection.responseCode !=
                HttpURLConnection.HTTP_OK
            ) {
                throw Exception(
                    "تعذر الوصول إلى مصدر التلاوة"
                )
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONObject(response)

            if (json.optInt("code") != 200) {
                throw Exception(
                    "استجابة مصدر التلاوة غير صحيحة"
                )
            }

            val ayahs =
                json.getJSONObject("data").getJSONArray("ayahs")

            val urls = mutableListOf<String>()

            for (i in 0 until ayahs.length()) {

                val ayah = ayahs.getJSONObject(i)
                val number = ayah.getInt("numberInSurah")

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

    // ==========================================
    // تنزيل الملفات الصوتية
    // ==========================================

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

            if (
                connection.responseCode !=
                HttpURLConnection.HTTP_OK
            ) {
                throw Exception("تعذر تنزيل التسجيل الصوتي")
            }

            connection.inputStream.use { input ->

                FileOutputStream(temporary).use { output ->

                    val buffer = ByteArray(8192)
                    var count: Int
                    var total = 0L

                    while (
                        input.read(buffer).also { count = it } != -1
                    ) {

                        total += count

                        if (total > 50L * 1024L * 1024L) {
                            throw Exception(
                                "حجم التسجيل أكبر من الحد المسموح"
                            )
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

    // ==========================================
    // مدة الصوت
    // ==========================================

    private fun getAudioDuration(file: File): Long {

        val retriever = MediaMetadataRetriever()

        try {

            retriever.setDataSource(file.absolutePath)

            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            if (duration <= 0L) {
                throw Exception(
                    "تعذر تحديد مدة أحد التسجيلات"
                )
            }

            return duration

        } finally {
            retriever.release()
        }
    }

    // ==========================================
    // إغلاق الموارد
    // ==========================================

    override fun onDestroy() {

        requestId++
        audioRequestId++
        exportRequestId++
        previewRequestId++

        try {
            videoExporter.cancel()
        } catch (_: Exception) {
        }

        audioPlayer?.release()
        audioPlayer = null

        binding.previewBackgroundImage.setImageDrawable(null)

        displayedPreviewBitmap?.let {
            if (!it.isRecycled) {
                it.recycle()
            }
        }

        displayedPreviewBitmap = null

        worker.shutdownNow()

        quranRepository.shutdown()
        readerRepository.close()

        super.onDestroy()
    }
}
