package com.ayahstudio.app.data

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class QuranVerse(
    val surahNumber: Int,
    val verseNumber: Int,
    val text: String
)

class QuranRepository {

    interface Callback {
        fun onSuccess(verses: List<QuranVerse>)
        fun onError(message: String)
    }

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val baseUrl =
        "https://api.alquran.cloud/v1/surah"

    fun fetchVerses(
        surahNumber: Int,
        fromVerse: Int,
        toVerse: Int,
        callback: Callback
    ) {
        if (surahNumber !in 1..114) {
            callback.onError("رقم السورة غير صحيح")
            return
        }

        if (fromVerse < 1 || toVerse < fromVerse) {
            callback.onError("نطاق الآيات غير صحيح")
            return
        }

        executor.execute {

            var connection: HttpURLConnection? = null

            try {
                val url = URL(
                    "$baseUrl/$surahNumber/quran-uthmani"
                )

                connection =
                    url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                val responseCode = connection.responseCode

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception(
                        "فشل الاتصال بمصدر القرآن: $responseCode"
                    )
                }

                val response = connection.inputStream
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                val json = JSONObject(response)

                if (json.optInt("code") != 200) {
                    throw Exception("تعذر الحصول على الآيات")
                }

                val data = json.getJSONObject("data")
                val ayahs = data.getJSONArray("ayahs")

                val totalVerses = data.getInt("numberOfAyahs")

                if (toVerse > totalVerses) {
                    throw Exception(
                        "هذه السورة تحتوي على $totalVerses آيات فقط"
                    )
                }

                val result = mutableListOf<QuranVerse>()

                for (i in 0 until ayahs.length()) {

                    val ayah = ayahs.getJSONObject(i)

                    val verseNumber =
                        ayah.getInt("numberInSurah")

                    if (verseNumber in fromVerse..toVerse) {

                        result.add(
                            QuranVerse(
                                surahNumber = surahNumber,
                                verseNumber = verseNumber,
                                text = ayah.getString("text")
                            )
                        )
                    }
                }

                if (result.size != toVerse - fromVerse + 1) {
                    throw Exception("البيانات المستلمة غير مكتملة")
                }

                mainHandler.post {
                    callback.onSuccess(result)
                }

            } catch (e: Exception) {

                mainHandler.post {
                    callback.onError(
                        e.message ?: "حدث خطأ أثناء جلب الآيات"
                    )
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    fun shutdown() {
        executor.shutdown()
    }
}
