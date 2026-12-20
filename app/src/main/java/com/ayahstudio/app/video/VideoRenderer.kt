package com.ayahstudio.app.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.TemplateAlignment
import com.ayahstudio.app.data.VideoTemplate
import com.ayahstudio.app.data.WatermarkPosition
import kotlin.math.max
import kotlin.math.min

/**
 * محرك رسم إطارات الفيديو القرآني.
 *
 * يدعم:
 * - الخلفيات الملونة.
 * - خلفيات الصور.
 * - استخراج إطار من خلفيات الفيديو.
 * - عرض الآيات ومعلومات السورة.
 * - الترجمة الإنجليزية.
 * - التحكم بموضع النص.
 * - العلامة المائية.
 * - الزخارف البسيطة.
 */
object VideoRenderer {

    fun renderFrame(
        context: Context,
        settings: EditorSettings,
        template: VideoTemplate,
        verseText: String,
        surahName: String = "",
        verseNumber: Int = 0,
        translationText: String = "",
        width: Int = 0,
        height: Int = 0
    ): Bitmap {

        val videoWidth = if (width > 0) {
            width
        } else {
            settings.aspectRatio.width
        }

        val videoHeight = if (height > 0) {
            height
        } else {
            settings.aspectRatio.height
        }

        require(videoWidth > 0 && videoHeight > 0) {
            "Video dimensions must be positive"
        }

        val bitmap = Bitmap.createBitmap(
            videoWidth,
            videoHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)

        val density =
            context.resources.displayMetrics.density

        // الخلفية
        drawBackground(
            context = context,
            canvas = canvas,
            width = videoWidth,
            height = videoHeight,
            settings = settings,
            template = template
        )

        // الزخارف
        if (settings.decorationEnabled &&
            template.decorationEnabled
        ) {
            drawDecoration(
                canvas,
                videoWidth,
                videoHeight,
                template,
                density
            )
        }

        val horizontalPadding = videoWidth * 0.09f

        val availableWidth = (
            videoWidth - horizontalPadding * 2
        ).toInt().coerceAtLeast(1)

        // معلومات السورة والآية
        if (settings.showSurahName ||
            settings.showVerseNumber
        ) {

            val metadata = buildString {

                if (settings.showSurahName &&
                    surahName.isNotBlank()
                ) {
                    append(surahName)
                }

                if (settings.showVerseNumber &&
                    verseNumber > 0
                ) {

                    if (isNotEmpty()) {
                        append("  •  ")
                    }

                    append
