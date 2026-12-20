package com.ayahstudio.app.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class AudioSegment(
val surahNumber: Int,
val verseNumber: Int,
val file: File,
val sourceUrl: String
)

class RecitationAudioSource(context: Context) {

interface Callback {
    fun onProgress(completed: Int, total: Int)

    fun onSuccess(segments: List<AudioSegment>)

    fun onError(message: String)
}

private val appContext = context.applicationContext

private val executor = Executors.newSingleThreadExecutor()

private val mainHandler = Handler(
    Looper.getMainLooper()
)

private val closed = AtomicBoolean(false)

private val cacheDirectory =
    File(appContext.cacheDir, "ayah_recitations").apply {
        if (!exists()) mkdirs()
    }

fun downloadSurahRange(
    surahNumber: Int,
    fromVerse: Int,
    toVerse: Int,
    edition: String,
    callback: Callback
) {

    if (closed.get()) {
        callbackError(callback, "مصدر الصوت مغلق")
        return
    }

    if (surahNumber !in 1..114) {
        callbackError(callback, "رقم السورة غير صحيح")
        return
    }

    if (fromVerse < 1 || toVerse < fromVerse) {
        callbackError(callback, "نطاق الآيات غير صحيح")
        return
    }

    if (!edition.matches(Regex("[a-zA-Z0-9._-]+"))) {
        callbackError(callback, "معرّف القارئ غير صالح")
        return
    }

    executor.execute {

        val downloadedSegments =
            mutableListOf<AudioSegment>()

        try {

            val audioUrls = fetchAudioUrls(
                surahNumber,
                fromVerse,
                toVerse,
                edition
            )

            val total = audioUrls.size

            for ((index, item) in audioUrls.withIndex()) {

                if (closed.get()) {
                    throw IOException(
                        "تم إيقاف عملية تنزيل التلاوة"
                    )
                }

                val outputFile = downloadAudio(
                    surahNumber,
                    item.first,
                    item.second,
                    edition
                )

                downloadedSegments.add(
                    AudioSegment(
                        surahNumber = surahNumber,
                        verseNumber = item.first,
                        file = outputFile,
                        sourceUrl = item.second
                    )
                )

                val completed = index + 1

                mainHandler.post {
                    if (!closed.get()) {
                        callback.onProgress(
                            completed,
                            total
                        )
                    }
                }
            }

            mainHandler.post {
                if (!closed.get()) {
                    callback.onSuccess(
                        downloadedSegments.toList()
                    )
                }
            }

        } catch (e: Exception) {

            downloadedSegments.forEach { segment ->
                if (!segment.file.exists()) return@forEach
            }

            val message = when (e) {

                is java.net.SocketTimeoutException ->
                    "انتهت مهلة تنزيل التلاوة"

                is java.net.UnknownHostException ->
                    "تعذر الاتصال بالإنترنت"

                is IOException ->
                    e.message ?: "تعذر تنزيل التسجيل الصوتي"

                else ->
                    "حدث خطأ أثناء تجهيز ملفات التلاوة"
            }

            callbackError(callback, message)
        }
    }
}

private fun fetchAudioUrls(
    surahNumber: Int,
    fromVerse: Int,
    toVerse: Int,
    edition: String
): List<Pair<Int, String>> {

    val apiUrl =
        "https://api.alquran.cloud/v1/surah/" +
        "$surahNumber/$edition"

    val connection =
        URL(apiUrl).openConnection() as HttpURLConnection

    try {

        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.useCaches = false

        connection.setRequestProperty(
            "Accept",
            "application/json"
        )

        connection.setRequestProperty(
            "User-Agent",
            "AyahStudio-Android"
        )

        val responseCode = connection.responseCode

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw IOException(
                "فشل الحصول على روابط التلاوة: $responseCode"
            )
        }

        val response = connection.inputStream
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val json = JSONObject(response)

        if (json.optInt("code") != 200) {
            throw IOException(
                "مصدر التلاوة لم يُرجع بيانات صحيحة"
            )
        }

        val data = json.getJSONObject("data")

        if (data.optInt("number") != surahNumber) {
            throw IOException(
                "السورة المستلمة غير مطابقة للطلب"
            )
        }

        val ayahs = data.getJSONArray("ayahs")

        val result = mutableListOf<Pair<Int, String>>()

        for (i in 0 until ayahs.length()) {

            val ayah = ayahs.getJSONObject(i)

            val verseNumber =
                ayah.getInt("numberInSurah")

            if (verseNumber in fromVerse..toVerse) {

                val audioUrl =
                    ayah.optString("audio")

                if (
                    audioUrl.isBlank() ||
                    audioUrl == "null"
                ) {
                    throw IOException(
                        "التسجيل الصوتي للآية $verseNumber غير متوفر"
                    )
                }

                result.add(
                    verseNumber to audioUrl
                )
            }
        }

        val expectedCount =
            toVerse - fromVerse + 1

        if (result.size != expectedCount) {
            throw IOException(
                "لم يتم العثور على جميع التسجيلات المطلوبة"
            )
        }

        return result

    } finally {
        connection.disconnect()
    }
}

private fun downloadAudio(
    surahNumber: Int,
    verseNumber: Int,
    audioUrl: String,
    edition: String
): File {

    val safeEdition = edition.replace(
        Regex("[^a-zA-Z0-9_-]"),
        "_"
    )

    val outputFile = File(
        cacheDirectory,
        "${safeEdition}_${surahNumber}_${verseNumber}.mp3"
    )

    if (
        outputFile.exists() &&
        outputFile.length() > 0
    ) {
        return outputFile
    }

    val temporaryFile = File(
        cacheDirectory,
        "${outputFile.name}.part"
    )

    val connection =
        URL(audioUrl).openConnection() as HttpURLConnection

    try {

        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        connection.useCaches = false
        connection.instanceFollowRedirects = true

        connection.setRequestProperty(
            "User-Agent",
            "AyahStudio-Android"
        )

        val responseCode = connection.responseCode

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw IOException(
                "فشل تنزيل الآية $verseNumber: $responseCode"
            )
        }

        val contentLength = connection.contentLengthLong

        if (contentLength > 50L * 1024L * 1024L) {
            throw IOException(
                "حجم التسجيل الصوتي أكبر من الحد المسموح"
            )
        }

        connection.inputStream.use { input ->

            FileOutputStream(temporaryFile).use { output ->

                val buffer = ByteArray(16 * 1024)

                var totalBytes = 0L

                while (true) {

                    if (closed.get()) {
                        throw IOException(
                            "تم إيقاف تنزيل التسجيل"
                        )
                    }

                    val count = input.read(buffer)

                    if (count == -1) break

                    totalBytes += count

                    if (
                        totalBytes >
                        50L * 1024L * 1024L
                    ) {
                        throw IOException(
                            "حجم التسجيل الصوتي تجاوز الحد المسموح"
                        )
                    }

                    output.write(buffer, 0, count)
                }

                output.flush()
            }
        }

        if (
            !temporaryFile.exists() ||
            temporaryFile.length() == 0L
        ) {
            throw IOException(
                "التسجيل الصوتي المستلم فارغ"
            )
        }

        if (contentLength > 0 &&
            temporaryFile.length() != contentLength
        ) {
            throw IOException(
                "اكتمل تنزيل التسجيل بشكل غير صحيح"
            )
        }

        if (outputFile.exists()) {
            outputFile.delete()
        }

        if (!temporaryFile.renameTo(outputFile)) {
            throw IOException(
                "تعذر حفظ ملف التلاوة"
            )
        }

        return outputFile

    } catch (e: Exception) {

        temporaryFile.delete()
        throw e

    } finally {

        connection.disconnect()
    }
}

private fun callbackError(
    callback: Callback,
    message: String
) {

    mainHandler.post {
        if (!closed.get()) {
            callback.onError(message)
        }
    }
}

fun close() {

    if (closed.compareAndSet(false, true)) {
        executor.shutdownNow()
    }
}

}
