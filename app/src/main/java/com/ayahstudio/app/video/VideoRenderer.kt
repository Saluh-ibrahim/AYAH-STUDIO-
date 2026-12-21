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
import android.text.TextPaint
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.TemplateAlignment
import com.ayahstudio.app.data.VideoTemplate
import com.ayahstudio.app.data.WatermarkPosition
import kotlin.math.max

/**
 * محرك رسم إطارات الفيديو القرآني.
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

        val videoWidth = if (width > 0) width
        else settings.aspectRatio.width

        val videoHeight = if (height > 0) height
        else settings.aspectRatio.height

        require(videoWidth > 0 && videoHeight > 0) {
            "Video dimensions must be positive"
        }

        val bitmap = Bitmap.createBitmap(
            videoWidth,
            videoHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        val density = context.resources.displayMetrics.density

        drawBackground(
            context,
            canvas,
            videoWidth,
            videoHeight,
            settings,
            template
        )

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

        val padding = videoWidth * 0.09f
        val availableWidth =
            (videoWidth - padding * 2).toInt().coerceAtLeast(1)

        // معلومات السورة ورقم الآية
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
                    if (isNotEmpty()) append("  •  ")
                    append("الآية ")
                    append(verseNumber)
                }
            }

            if (metadata.isNotBlank()) {
                drawText(
                    canvas,
                    metadata,
                    availableWidth,
                    videoWidth / 2f,
                    videoHeight * 0.20f,
                    videoWidth * 0.027f,
                    parseColor(template.accentColor),
                    false,
                    TemplateAlignment.CENTER,
                    false
                )
            }
        }

        // البسملة
        if (settings.showBismillah &&
            verseText.isNotBlank()
        ) {
            drawText(
                canvas,
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                availableWidth,
                videoWidth / 2f,
                videoHeight * 0.32f,
                videoWidth * 0.032f,
                parseColor(template.accentColor),
                true,
                TemplateAlignment.CENTER,
                true
            )
        }

        // الآية القرآنية
        val verseColor = parseColor(
            settings.verseTextColor,
            parseColor(template.textColor)
        )

        val verseSize = max(
            12f,
            settings.verseFontSize * density
        )

        val verseAlignment = settings.verseAlignment

        val verseY = videoHeight *
            settings.versePositionY.coerceIn(0.1f, 0.9f)

        drawText(
            canvas,
            verseText,
            availableWidth,
            videoWidth * settings.versePositionX.coerceIn(0f, 1f),
            verseY,
            verseSize,
            verseColor,
            settings.verseBold,
            verseAlignment,
            true
        )

        // الترجمة الإنجليزية
        if (settings.translationEnabled &&
            translationText.isNotBlank()
        ) {

            val translationColor = parseColor(
                settings.translationTextColor,
                parseColor(template.translationColor)
            )

            drawText(
                canvas,
                translationText,
                availableWidth,
                videoWidth / 2f,
                videoHeight * 0.79f,
                max(10f, settings.translationFontSize * density),
                translationColor,
                false,
                TemplateAlignment.CENTER,
                false
            )
        }

        // العلامة المائية
        if (settings.watermarkEnabled &&
            settings.watermarkText.isNotBlank()
        ) {
            drawWatermark(
                canvas,
                settings,
                videoWidth,
                videoHeight,
                density
            )
        }

        return bitmap
    }

    /**
     * رسم الخلفية.
     */
    private fun drawBackground(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        settings: EditorSettings,
        template: VideoTemplate
    ) {

        val backgroundColor = parseColor(
            settings.backgroundColor,
            parseColor(template.backgroundColor)
        )

        canvas.drawColor(backgroundColor)

        val backgroundUri = settings.backgroundUri

        if (!backgroundUri.isNullOrBlank()) {

            var backgroundBitmap: Bitmap? = null

            try {
                val uri = Uri.parse(backgroundUri)

                backgroundBitmap = try {
                    context.contentResolver.openInputStream(uri)
                        ?.use { BitmapFactory.decodeStream(it) }
                } catch (_: Exception) {
                    null
                }

                // استخراج إطار من الفيديو إذا لم تكن الخلفية صورة.
                if (backgroundBitmap == null) {

                    val retriever = MediaMetadataRetriever()

                    try {
                        retriever.setDataSource(context, uri)

                        backgroundBitmap =
                            retriever.getFrameAtTime(
                                0,
                                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                            )

                    } catch (_: Exception) {
                        backgroundBitmap = null
                    } finally {
                        try {
                            retriever.release()
                        } catch (_: Exception) {
                        }
                    }
                }

                backgroundBitmap?.let {
                    drawCenterCrop(canvas, it, width, height)
                }

            } catch (_: Exception) {
                // الاحتفاظ بالخلفية الملونة عند تعذر تحميل الملف.
            }
        }

        // طبقة التعتيم
        val overlayColor = parseColor(
            settings.backgroundOverlayColor,
            parseColor(template.overlayColor, Color.TRANSPARENT)
        )

        val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = overlayColor
            style = Paint.Style.FILL
        }

        canvas.drawRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            overlayPaint
        )
    }

    /**
     * ملاءمة صورة الخلفية مع أبعاد الفيديو.
     */
    private fun drawCenterCrop(
        canvas: Canvas,
        bitmap: Bitmap,
        width: Int,
        height: Int
    ) {

        val scale = max(
            width.toFloat() / bitmap.width,
            height.toFloat() / bitmap.height
        )

        val scaledWidth = bitmap.width * scale
        val scaledHeight = bitmap.height * scale

        val left = (width - scaledWidth) / 2f
        val top = (height - scaledHeight) / 2f

        val destination = RectF(
            left,
            top,
            left + scaledWidth,
            top + scaledHeight
        )

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
        )

        canvas.drawBitmap(
            bitmap,
            null,
            destination,
            paint
        )
    }

    /**
     * رسم الزخارف.
     */
    private fun drawDecoration(
        canvas: Canvas,
        width: Int,
        height: Int,
        template: VideoTemplate,
        density: Float
    ) {

        val accent = parseColor(template.accentColor)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = 2f * density
            alpha = 150
        }

        val margin = width * 0.055f

        // إطار خارجي
        canvas.drawRoundRect(
            RectF(
                margin,
                margin,
                width - margin,
                height - margin
            ),
            18f * density,
            18f * density,
            paint
        )

        // زخارف الزوايا
        val cornerSize = width * 0.055f

        val corners = listOf(
            Pair(margin, margin),
            Pair(width - margin, margin),
            Pair(margin, height - margin),
            Pair(width - margin, height - margin)
        )

        for ((x, y) in corners) {

            val directionX =
                if (x < width / 2f) 1f else -1f

            val directionY =
                if (y < height / 2f) 1f else -1f

            canvas.drawLine(
                x,
                y,
                x + directionX * cornerSize,
                y,
                paint
            )

            canvas.drawLine(
                x,
                y,
                x,
                y + directionY * cornerSize,
                paint
            )
        }

        // زخرفة دائرية في الأعلى
        paint.style = Paint.Style.FILL
        paint.alpha = 170

        canvas.drawCircle(
            width / 2f,
            height * 0.095f,
            4f * density,
            paint
        )
    }

    /**
     * رسم النص مع دعم العربية.
     */
    private fun drawText(
        canvas: Canvas,
        text: String,
        maxWidth: Int,
        centerX: Float,
        topY: Float,
        textSize: Float,
        color: Int,
        bold: Boolean,
        alignment: TemplateAlignment,
        rtl: Boolean
    ) {

        if (text.isBlank()) return

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize
            this.color = color

            typeface = if (bold) {
                Typeface.create(
                    Typeface.DEFAULT,
                    Typeface.BOLD
                )
            } else {
                Typeface.create(
                    Typeface.DEFAULT,
                    Typeface.NORMAL
                )
            }

            setShadowLayer(
                textSize * 0.12f,
                0f,
                textSize * 0.04f,
                Color.BLACK
            )
        }

        val layoutAlignment = when (alignment) {
            TemplateAlignment.CENTER ->
                Layout.Alignment.ALIGN_CENTER

            TemplateAlignment.RIGHT ->
                Layout.Alignment.ALIGN_OPPOSITE

            TemplateAlignment.LEFT ->
                Layout.Alignment.ALIGN_NORMAL
        }

        // استخدام المُنشئ المتوافق مع إصدارات Android.
        // اتجاه النص يُحدد تلقائياً حسب أول حرف قوي.
        val layout = StaticLayout(
            text,
            paint,
            maxWidth.coerceAtLeast(1),
            layoutAlignment,
            1.25f,
            0.2f,
            true
        )

        val saveCount = canvas.save()

        val left = when (alignment) {
            TemplateAlignment.CENTER ->
                centerX - maxWidth / 2f

            TemplateAlignment.RIGHT ->
                centerX - maxWidth.toFloat()

            TemplateAlignment.LEFT ->
                centerX
        }

        canvas.translate(left, topY)

        layout.draw(canvas)

        canvas.restoreToCount(saveCount)
    }

    /**
     * رسم العلامة المائية.
     */
    private fun drawWatermark(
        canvas: Canvas,
        settings: EditorSettings,
        width: Int,
        height: Int,
        density: Float
    ) {

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parseColor(settings.watermarkColor)

            textSize =
                settings.watermarkFontSize.coerceIn(8f, 40f) * density

            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.NORMAL
            )

            setShadowLayer(
                3f * density,
                1f,
                1f,
                Color.BLACK
            )
        }

        val text = settings.watermarkText
        val textWidth = paint.measureText(text)
        val margin = 28f * density

        val fontMetrics = paint.fontMetrics
        val textHeight =
            fontMetrics.descent - fontMetrics.ascent

        val x = when (settings.watermarkPosition) {

            WatermarkPosition.TOP_RIGHT,
            WatermarkPosition.BOTTOM_RIGHT ->
                width - textWidth - margin

            WatermarkPosition.TOP_LEFT,
            WatermarkPosition.BOTTOM_LEFT ->
                margin

            WatermarkPosition.CENTER ->
                (width - textWidth) / 2f
        }

        val y = when (settings.watermarkPosition) {

            WatermarkPosition.TOP_RIGHT,
            WatermarkPosition.TOP_LEFT ->
                margin + textHeight

            WatermarkPosition.BOTTOM_RIGHT,
            WatermarkPosition.BOTTOM_LEFT ->
                height - margin

            WatermarkPosition.CENTER ->
                height / 2f
        }

        canvas.drawText(text, x, y, paint)
    }

    /**
     * قراءة اللون بأمان.
     */
    private fun parseColor(
        value: String,
        fallback: Int = Color.WHITE
    ): Int {

        return try {
            Color.parseColor(value)
        } catch (_: Exception) {
            fallback
        }
    }
}
