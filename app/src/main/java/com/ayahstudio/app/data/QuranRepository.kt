package com.ayahstudio.app.data

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class QuranVerse(
    val surahNumber: Int,
    val verseNumber: Int,
    val text: String,
    val translation: String = ""
)

class QuranRepository {

    interface Callback {
        fun onSuccess(verses: List<QuranVerse>)
        fun onError(message: String)
    }

    private val executor = Executors.newSingleThreadExecutor()

    private val mainHandler = Handler(
        Looper.getMainLooper()
    )

    private val baseUrl =
        "https://api.alquran.cloud/v1/surah"

    private val translationEdition = "en.sahih"

    fun fetchVerses(
        surahNumber: Int,
        fromVerse: Int,
        toVerse: Int,
        callback: Callback
    ) {

        if (surahNumber !in 1..114) {
            deliverError(callback, "رقم السورة غير صحيح")
            return
        }

        if (fromVerse < 1 || toVerse < fromVerse) {
            deliverError(callback, "نطاق الآيات غير صحيح")
            return
        }

        executor.execute {

            try {

                // تحميل القرآن باللغة العربية
                val arabicData = fetchSurahData(
                    surahNumber,
                    "quran-uthmani"
                )

                // تحميل الترجمة الإنجليزية
                val translationData = fetchSurahData(
                    surahNumber,
                    translationEdition
                )

                val arabicAyahs =
                    arabicData.getJSONArray("ayahs")

                val translatedAyahs =
                    translationData.getJSONArray("ayahs")

                if (
                    arabicAyahs.length() !=
                    translatedAyahs.length()
                ) {
                    throw IOException(
                        "عدد الآيات في الترجمة لا يطابق النص العربي"
                    )
                }

                val totalVerses =
                    arabicData.getInt("numberOfAyahs")

                if (toVerse > totalVerses) {
                    throw IOException(
                        "هذه السورة تحتوي على $totalVerses آيات فقط"
                    )
                }

                val result = mutableListOf<QuranVerse>()

                for (i in 0 until arabicAyahs.length()) {

                    val arabicAyah =
                        arabicAyahs.getJSONObject(i)

                    val translatedAyah =
                        translatedAyahs.getJSONObject(i)

                    val verseNumber =
                        arabicAyah.getInt("numberInSurah")

                    val translatedNumber =
                        translatedAyah.getInt("numberInSurah")

                    if (verseNumber != translatedNumber) {
                        throw IOException(
                            "يوجد اختلاف في ترتيب الآيات والترجمة"
                        )
                    }

                    if (verseNumber in fromVerse..toVerse) {

                        val arabicText =
                            arabicAyah.getString("text")

                        val englishText =
                            translatedAyah.getString("text")

                        if (
                            arabicText.isBlank() ||
                            englishText.isBlank()
                        ) {
                            throw IOException(
                                "تعذر تحميل نص إحدى الآيات أو ترجمتها"
                            )
                        }

                        result.add(
                            QuranVerse(
                                surahNumber = surahNumber,
                                verseNumber = verseNumber,
                                text = arabicText,
                                translation = englishText
                            )
                        )
                    }
                }

                val expectedCount =
                    toVerse - fromVerse + 1

                if (result.size != expectedCount) {
                    throw IOException(
                        "الآيات أو الترجمات المستلمة غير مكتملة"
                    )
                }

                mainHandler.post {
                    callback.onSuccess(result)
                }

            } catch (e: Exception) {

                val message = when (e) {

                    is java.net.SocketTimeoutException ->
                        "انتهت مهلة الاتصال. حاول مرة أخرى"

                    is java.net.UnknownHostException ->
                        "لا يوجد اتصال بالإنترنت"

                    is IOException ->
                        e.message ?: "حدث خطأ أثناء تحميل القرآن والترجمة"

                    else ->
                        "حدث خطأ أثناء تحميل الآيات والترجمة"
                }

                deliverError(callback, message)
            }
        }
    }

    private fun fetchSurahData(
        surahNumber: Int,
        edition: String
    ): JSONObject {

        val url = URL(
            "$baseUrl/$surahNumber/$edition"
        )

        val connection =
            url.openConnection() as HttpURLConnection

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

            if (
                connection.responseCode !=
                HttpURLConnection.HTTP_OK
            ) {
                throw IOException(
                    "تعذر الاتصال بمصدر القرآن أو الترجمة"
                )
            }

            val response = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val json = JSONObject(response)

            if (json.optInt("code") != 200) {
                throw IOException(
                    "مصدر البيانات لم يُرجع استجابة صحيحة"
                )
            }

            val data = json.getJSONObject("data")

            if (data.getInt("number") != surahNumber) {
                throw IOException(
                    "السورة المستلمة لا تطابق السورة المطلوبة"
                )
            }

            return data

        } finally {
            connection.disconnect()
        }
    }

    private fun deliverError(
        callback: Callback,
        message: String
    ) {
        mainHandler.post {
            callback.onError(message)
        }
    }

    fun shutdown() {
        executor.shutdown()
    }
}
