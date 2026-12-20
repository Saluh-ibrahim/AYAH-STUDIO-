package com.ayahstudio.app.video

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * إطار فيديو مع مدة عرضه.
 */
data class VideoFrame(
    val bitmap: Bitmap,
    val durationMs: Long
)

/**
 * محرك تصدير فيديوهات AYAH STUDIO.
 *
 * يحول مجموعة الإطارات والصوت إلى ملف MP4.
 */
@UnstableApi
class VideoExporter(
    context: Context
) {

    interface Callback {

        fun onCompleted(outputFile: File)

        fun onError(message: String)
    }

    private val appContext =
        context.applicationContext

    private val exportDirectory =
        File(
            appContext.getExternalFilesDir(
                Environment.DIRECTORY_MOVIES
            ) ?: File(appContext.filesDir, "exports"),
            "AYAH_STUDIO"
        )

    private var transformer: Transformer? = null

    private var temporaryDirectory: File? = null

    private var activeCallback: Callback? = null

    private var isExporting = false

    /**
     * بدء عملية التصدير.
     *
     * frames:
     * الإطارات التي تم تجهيزها بواسطة VideoRenderer.
     *
     * audioFiles:
     * ملفات تلاوة الآيات بالترتيب نفسه.
     *
     * يمكن تمرير قائمة صوت فارغة لإنشاء فيديو صامت.
     */
    fun export(
        frames: List<VideoFrame>,
        audioFiles: List<File> = emptyList(),
        callback: Callback
    ) {

        checkMainThread()

        if (isExporting) {
            callback.onError(
                "هناك عملية تصدير قيد التنفيذ"
            )
            return
        }

        if (frames.isEmpty()) {
            callback.onError(
                "لا توجد إطارات لإنشاء الفيديو"
            )
            return
        }

        if (frames.any { it.durationMs <= 0L }) {
            callback.onError(
                "مدة أحد الإطارات غير صحيحة"
            )
            return
        }

        if (audioFiles.isNotEmpty()) {

            if (audioFiles.size != frames.size) {
                callback.onError(
                    "عدد ملفات الصوت لا يطابق عدد الإطارات"
                )
                return
            }

            val invalidAudio = audioFiles.any {
                !it.exists() ||
                !it.isFile ||
                it.length() <= 0L
            }

            if (invalidAudio) {
                callback.onError(
                    "يوجد ملف صوتي غير صالح"
                )
                return
            }
        }

        activeCallback = callback
        isExporting = true

        try {

            if (!exportDirectory.exists() &&
                !exportDirectory.mkdirs()
            ) {
                throw IOException(
                    "تعذر إنشاء مجلد الفيديوهات"
                )
            }

            val workDirectory = File(
                appContext.cacheDir,
                "ayah_export_${System.currentTimeMillis()}"
            )

            if (!workDirectory.mkdirs()) {
                throw IOException(
                    "تعذر تجهيز ملفات التصدير"
                )
            }

            temporaryDirectory = workDirectory

            val imageFiles = saveFrames(
                frames,
                workDirectory
            )

            val videoItems = buildVideoItems(
                frames,
                imageFiles
            )

            val videoSequence =
                EditedMediaItemSequence(videoItems)

            val sequences =
                mutableListOf(videoSequence)

            if (audioFiles.isNotEmpty()) {

                val audioItems =
                    buildAudioItems(audioFiles)

                val audioSequence =
                    EditedMediaItemSequence(audioItems)

                sequences.add(audioSequence)
            }

            val composition =
                Composition.Builder(sequences).build()

            val outputFile = File(
                exportDirectory,
                "AYAH_${System.currentTimeMillis()}.mp4"
            )

            val listener =
                object : Transformer.Listener {

                    override fun onCompleted(
                        composition: Composition,
                        result: ExportResult
                    ) {

                        isExporting = false

                        cleanupTemporaryFiles()

                        transformer = null

                        if (
                            outputFile.exists() &&
                            outputFile.length() > 0L
                        ) {

                            activeCallback?.onCompleted(
                                outputFile
                            )

                        } else {

                            activeCallback?.onError(
                                "انتهى التصدير لكن ملف الفيديو غير صالح"
                            )
                        }

                        activeCallback = null
                    }

                    override fun onError(
                        composition: Composition,
                        result: ExportResult,
                        exception: ExportException
                    ) {

                        isExporting = false

                        cleanupTemporaryFiles()

                        transformer = null

                        activeCallback?.onError(
                            exception.message
                                ?: "حدث خطأ أثناء تصدير الفيديو"
                        )

                        activeCallback = null
                    }
                }

            transformer = Transformer.Builder(appContext)
                .addListener(listener)
                .build()

            transformer?.start(
                composition,
                outputFile.absolutePath
            )

        } catch (e: Exception) {

            isExporting = false

            cleanupTemporaryFiles()

            transformer = null

            activeCallback?.onError(
                e.message ?: "تعذر بدء عملية التصدير"
            )

            activeCallback = null
        }
    }

    /**
     * حفظ الإطارات كصور مؤقتة.
     */
    private fun saveFrames(
        frames: List<VideoFrame>,
        directory: File
    ): List<File> {

        val files = mutableListOf<File>()

        for ((index, frame) in frames.withIndex()) {

            val imageFile = File(
                directory,
                "frame_$index.png"
            )

            FileOutputStream(imageFile).use { output ->

                val saved = frame.bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output
                )

                if (!saved) {
                    throw IOException(
                        "تعذر حفظ الإطار رقم ${index + 1}"
                    )
                }

                output.flush()
            }

            files.add(imageFile)
        }

        return files
    }

    /**
     * تجهيز تسلسل الصور.
     */
    private fun buildVideoItems(
        frames: List<VideoFrame>,
        imageFiles: List<File>
    ): List<EditedMediaItem> {

        return frames.indices.map { index ->

            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(imageFiles[index]))
                .setImageDurationMs(
                    frames[index].durationMs
                )
                .build()

            EditedMediaItem.Builder(mediaItem)
                .setFrameRate(30)
                .build()
        }
    }

    /**
     * تجهيز تسلسل التلاوات الصوتية.
     */
    private fun buildAudioItems(
        audioFiles: List<File>
    ): List<EditedMediaItem> {

        return audioFiles.map { file ->

            val mediaItem = MediaItem.fromUri(
                Uri.fromFile(file)
            )

            EditedMediaItem.Builder(mediaItem)
                .build()
        }
    }

    /**
     * إيقاف عملية التصدير.
     */
    fun cancel() {

        checkMainThread()

        if (!isExporting) return

        try {
            transformer?.cancel()
        } catch (_: Exception) {
        }

        isExporting = false

        cleanupTemporaryFiles()

        transformer = null

        activeCallback?.onError(
            "تم إلغاء عملية التصدير"
        )

        activeCallback = null
    }

    /**
     * حذف الملفات المؤقتة بعد انتهاء العملية.
     */
    private fun cleanupTemporaryFiles() {

        temporaryDirectory?.let { directory ->

            if (directory.exists()) {
                directory.deleteRecursively()
            }
        }

        temporaryDirectory = null
    }

    /**
     * التأكد من تنفيذ عمليات Transformer
     * على خيط الواجهة الرئيسي.
     */
    private fun checkMainThread() {

        if (
            android.os.Looper.myLooper() !=
            android.os.Looper.getMainLooper()
        ) {
            throw IllegalStateException(
                "يجب تشغيل محرك التصدير من الخيط الرئيسي"
            )
        }
    }
}
