package com.ayahstudio.app.data

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * يمثل قارئاً مع رواية محددة.
 *
 * قد يظهر القارئ أكثر من مرة إذا كان لديه
 * أكثر من رواية أو تسجيل.
 */
data class ReaderOption(
    val readerId: Int,
    val readerName: String,
    val recitationId: Int,
    val recitationName: String,
    val serverUrl: String,
    val availableSurahs: Set<Int>
) {
    fun hasSurah(surahNumber: Int): Boolean {
        return surahNumber in availableSurahs
    }

    fun getSurahAudioUrl(surahNumber: Int): String? {
        if (!hasSurah(surahNumber)) return null

        return serverUrl.trimEnd('/') +
            "/" +
            surahNumber.toString().padStart(3, '0') +
            ".mp3"
    }

    override fun toString(): String {
        return if (recitationName.isBlank()) {
            readerName
        } else {
            "$readerName — $recitationName"
        }
    }
}

class ReaderRepository {

    interface Callback {
        fun onSuccess(readers: List<ReaderOption>)

        fun onError(message: String)
    }

    private val executor = Executors.newSingleThreadExecutor()

    private val mainHandler = Handler(
        Looper.getMainLooper()
    )

    @Volatile
    private var cachedReaders: List<ReaderOption> = emptyList()

    @Volatile
    private var isClosed = false

    private val apiUrl =
        "https://mp3quran.net/api/v3/reciters?language=ar"

    /**
     * تحميل جميع القراء والروايات المتاحة.
     */
    fun fetchReaders(
        forceRefresh: Boolean = false,
        callback: Callback
    ) {

        if (isClosed) {
            deliverError(callback, "مستودع القراء مغلق")
            return
        }

        if (!forceRefresh && cachedReaders.isNotEmpty()) {
            deliverSuccess(
                callback,
                cachedReaders
            )
            return
        }

        executor.execute {

            var connection: HttpURLConnection? = null

            try {

                connection =
                    URL(apiUrl).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.useCaches = false
                connection.instanceFollowRedirects = true

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                connection.setRequestProperty(
                    "User-Agent",
                    "AYAH-STUDIO-Android"
                )

                val responseCode = connection.responseCode

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException(
                        "تعذر تحميل قائمة القراء: $responseCode"
                    )
                }

                val response = connection.inputStream
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                val json = JSONObject(response)

                val recitersArray =
                    json.optJSONArray("reciters")
                        ?: throw IOException(
                            "لم يتم العثور على قائمة القراء"
                        )

                val result = mutableListOf<ReaderOption>()

                for (i in 0 until recitersArray.length()) {

                    val reciter =
                        recitersArray.optJSONObject(i)
                            ?: continue

                    val readerId =
                        reciter.optInt("id", -1)

                    val readerName =
                        reciter.optString("name", "").trim()

                    if (
                        readerId <= 0 ||
                        readerName.isBlank()
                    ) {
                        continue
                    }

                    val moshafArray =
                        reciter.optJSONArray("moshaf")
                            ?: continue

                    for (j in 0 until moshafArray.length()) {

                        val moshaf =
                            moshafArray.optJSONObject(j)
                                ?: continue

                        val recitationId =
                            moshaf.optInt("id", -1)

                        val recitationName =
                            moshaf.optString("name", "").trim()

                        val serverUrl =
                            moshaf.optString("server", "")
                                .trim()
                                .trimEnd('/')

                        val surahList =
                            moshaf.optString("surah_list", "")

                        if (
                            recitationId <= 0 ||
                            serverUrl.isBlank()
                        ) {
                            continue
                        }

                        val availableSurahs =
                            parseSurahList(surahList)

                        if (availableSurahs.isEmpty()) {
                            continue
                        }

                        result.add(
                            ReaderOption(
                                readerId = readerId,
                                readerName = readerName,
                                recitationId = recitationId,
                                recitationName = recitationName,
                                serverUrl = serverUrl,
                                availableSurahs = availableSurahs
                            )
                        )
                    }
                }

                if (result.isEmpty()) {
                    throw IOException(
                        "لم يتم العثور على تسجيلات صوتية صالحة"
                    )
                }

                val sortedResult = result.sortedWith(
                    compareBy(
                        { it.readerName },
                        { it.recitationName }
                    )
                )

                cachedReaders = sortedResult

                deliverSuccess(
                    callback,
                    sortedResult
                )

            } catch (e: Exception) {

                val message = when (e) {

                    is java.net.SocketTimeoutException ->
                        "انتهت مهلة الاتصال أثناء تحميل القراء"

                    is java.net.UnknownHostException ->
                        "تحقق من اتصال الإنترنت"

                    is IOException ->
                        e.message
                            ?: "تعذر تحميل قائمة القراء"

                    else ->
                        "حدث خطأ غير متوقع أثناء تحميل القراء"
                }

                deliverError(
                    callback,
                    message
                )

            } finally {
                connection?.disconnect()
            }
        }
    }

    /**
     * تحويل قائمة السور القادمة من الخادم
     * إلى مجموعة أرقام صحيحة.
     */
    private fun parseSurahList(
        value: String
    ): Set<Int> {

        if (value.isBlank()) {
            return emptySet()
        }

        return value.split(",")
            .mapNotNull { item ->
                item.trim().toIntOrNull()
            }
            .filter { it in 1..114 }
            .toSet()
    }

    /**
     * البحث عن القراء بالاسم.
     */
    fun searchReaders(
        query: String
    ): List<ReaderOption> {

        val searchText = query.trim()

        if (searchText.isBlank()) {
            return cachedReaders
        }

        return cachedReaders.filter { reader ->

            reader.readerName.contains(
                searchText,
                ignoreCase = true
            ) ||
            reader.recitationName.contains(
                searchText,
                ignoreCase = true
            )
        }
    }

    /**
     * إرجاع القائمة المحملة حالياً.
     */
    fun getCachedReaders(): List<ReaderOption> {
        return cachedReaders
    }

    private fun deliverSuccess(
        callback: Callback,
        readers: List<ReaderOption>
    ) {

        mainHandler.post {
            if (!isClosed) {
                callback.onSuccess(readers)
            }
        }
    }

    private fun deliverError(
        callback: Callback,
        message: String
    ) {

        mainHandler.post {
            if (!isClosed) {
                callback.onError(message)
            }
        }
    }

    fun close() {

        isClosed = true

        executor.shutdownNow()

        cachedReaders = emptyList()
    }
}
