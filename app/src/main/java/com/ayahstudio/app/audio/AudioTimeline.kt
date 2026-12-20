package com.ayahstudio.app.audio

import android.media.MediaMetadataRetriever
import java.io.File
import java.io.IOException

data class AudioTimelineSegment(
val verseNumber: Int,
val audioFile: File,
val startTimeMs: Long,
val durationMs: Long
) {
val endTimeMs: Long
get() = startTimeMs + durationMs
}

data class AudioTimelineResult(
val segments: List<AudioTimelineSegment>,
val totalDurationMs: Long
)

object AudioTimeline {

fun build(
    audioSegments: List<AudioSegment>,
    pauseBetweenVersesMs: Long = 300L
): AudioTimelineResult {

    require(audioSegments.isNotEmpty()) {
        "لا توجد تسجيلات صوتية"
    }

    require(pauseBetweenVersesMs >= 0) {
        "مدة الفاصل لا يمكن أن تكون سالبة"
    }

    val sortedSegments =
        audioSegments.sortedBy { it.verseNumber }

    val result =
        mutableListOf<AudioTimelineSegment>()

    var currentTimeMs = 0L
    var previousVerse = -1

    for (segment in sortedSegments) {

        if (!segment.file.exists() ||
            !segment.file.isFile ||
            segment.file.length() == 0L
        ) {
            throw IOException(
                "ملف صوت الآية ${segment.verseNumber} غير صالح"
            )
        }

        if (segment.verseNumber <= previousVerse) {
            throw IOException(
                "ترتيب أرقام الآيات غير صحيح"
            )
        }

        val duration = getAudioDuration(
            segment.file
        )

        if (duration <= 0L) {
            throw IOException(
                "تعذر تحديد مدة صوت الآية ${segment.verseNumber}"
            )
        }

        result.add(
            AudioTimelineSegment(
                verseNumber = segment.verseNumber,
                audioFile = segment.file,
                startTimeMs = currentTimeMs,
                durationMs = duration
            )
        )

        currentTimeMs += duration
        currentTimeMs += pauseBetweenVersesMs

        previousVerse = segment.verseNumber
    }

    return AudioTimelineResult(
        segments = result,
        totalDurationMs = currentTimeMs
    )
}

private fun getAudioDuration(file: File): Long {

    val retriever = MediaMetadataRetriever()

    try {

        retriever.setDataSource(file.absolutePath)

        val duration = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull()

        return duration ?: 0L

    } catch (e: Exception) {

        throw IOException(
            "تعذر قراءة مدة الملف الصوتي: ${file.name}",
            e
        )

    } finally {

        retriever.release()
    }
}

}
