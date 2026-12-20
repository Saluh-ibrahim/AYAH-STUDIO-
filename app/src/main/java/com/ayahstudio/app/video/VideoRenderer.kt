package com.ayahstudio.app.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.VideoTemplate
import com.ayahstudio.app.data.WatermarkPosition

/**

* محرك رسم إطارات الفيديو القرآني
  */
  object VideoRenderer {
  
  /**
  
  * إنشاء إطار صورة كامل من إعدادات التصميم والآية.
  
  * 
  
  * يمكن استخدام الصورة لاحقاً ضمن محرك تصدير الفيديو.
    */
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
    
    // رسم الخلفية
    drawBackground(
    canvas,
    videoWidth,
    videoHeight,
    settings,
    template
    )
    
    val density = context.resources.displayMetrics.density
    
    // الهوامش
    val horizontalPadding = videoWidth * 0.09f
    val availableWidth = (
    videoWidth - horizontalPadding * 2
    ).toInt().coerceAtLeast(1)
    
    // رسم اسم السورة ورقم الآية
    if (settings.showSurahName || settings.showVerseNumber) {
    
     val metadata = buildString {

     if (settings.showSurahName && surahName.isNotBlank()) {
         append(surahName)
     }

     if (settings.showVerseNumber && verseNumber > 0) {

         if (isNotEmpty()) {
             append("  •  ")
         }

         append("الآية ")
         append(verseNumber)
     }
 }

 if (metadata.isNotBlank()) {

     drawTextBlock(
         canvas = canvas,
         text = metadata,
         width = availableWidth,
         x = horizontalPadding,
         y = videoHeight * 0.18f,
         textSize = 18f * density,
         color = parseColor(template.accentColor),
         alignment = Layout.Alignment.ALIGN_CENTER,
         bold = false
     )
 }
    
    }
    
    // رسم البسملة
    if (settings.showBismillah) {
    
     drawTextBlock(
     canvas = canvas,
     text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
     width = availableWidth,
     x = horizontalPadding,
     y = videoHeight * 0.27f,
     textSize = 23f * density,
     color = parseColor(template.accentColor),
     alignment = Layout.Alignment.ALIGN_CENTER,
     bold = false
 )
    
    }
    
    // تحديد محاذاة الآية
    val verseAlignment = when (settings.verseAlignment) {
    
     com.ayahstudio.app.data.TemplateAlignment.CENTER ->
     Layout.Alignment.ALIGN_CENTER

 com.ayahstudio.app.data.TemplateAlignment.RIGHT ->
     Layout.Alignment.ALIGN_OPPOSITE

 com.ayahstudio.app.data.TemplateAlignment.LEFT ->
     Layout.Alignment.ALIGN_NORMAL
    
    }
    
    // تحديد مكان الآية
    val verseY = (
    videoHeight * settings.versePositionY.coerceIn(0f, 1f)
    ).toInt()
    
    // رسم الآية القرآنية
    if (verseText.isNotBlank()) {
    
     drawTextBlock(
     canvas = canvas,
     text = verseText,
     width = availableWidth,
     x = horizontalPadding,
     y = verseY,
     textSize = settings.verseFontSize.coerceIn(10f, 100f) * density,
     color = parseColor(settings.verseTextColor),
     alignment = verseAlignment,
     bold = settings.verseBold,
     centerVertically = true
 )
    
    }
    
    // رسم الترجمة الإنجليزية
    if (settings.translationEnabled && translationText.isNotBlank()) {
    
     drawTextBlock(
     canvas = canvas,
     text = translationText,
     width = availableWidth,
     x = horizontalPadding,
     y = videoHeight * 0.70f,
     textSize = settings.translationFontSize.coerceIn(8f, 60f) * density,
     color = parseColor(settings.translationTextColor),
     alignment = Layout.Alignment.ALIGN_CENTER,
     bold = false,
     rtl = false
 )
    
    }
    
    // رسم العلامة المائية
    if (settings.watermarkEnabled && settings.watermarkText.isNotBlank()) {
    
     drawWatermark(
     canvas = canvas,
     text = settings.watermarkText,
     width = videoWidth,
     height = videoHeight,
     settings = settings,
     density = density
 )
    
    }
    
    return bitmap
    }
  
  /**
  
  * رسم خلفية الإطار
    */
    private fun drawBackground(
    canvas: Canvas,
    width: Int,
    height: Int,
    settings: EditorSettings,
    template: VideoTemplate
    ) {
    
    val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = parseColor(settings.backgroundColor.ifBlank {
    template.backgroundColor
    })
    }
    
    canvas.drawRect(
    0f,
    0f,
    width.toFloat(),
    height.toFloat(),
    backgroundPaint
    )
    
    val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = parseColor(settings.backgroundOverlayColor)
    }
    
    if (Color.alpha(overlayPaint.color) > 0) {
    
     canvas.drawRect(
     0f,
     0f,
     width.toFloat(),
     height.toFloat(),
     overlayPaint
 )
    
    }
    }
  
  /**
  
  * رسم نص متعدد الأسطر مع دعم اتجاه الكتابة.
    */
    private fun drawTextBlock(
    canvas: Canvas,
    text: String,
    width: Int,
    x: Float,
    y: Float,
    textSize: Float,
    color: Int,
    alignment: Layout.Alignment,
    bold: Boolean,
    rtl: Boolean = true,
    centerVertically: Boolean = false
    ) {
    
    if (text.isBlank() || width <= 0) return
    
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
    
     this.textSize = textSize
 this.color = color

 typeface = if (bold) {
     android.graphics.Typeface.create(
         android.graphics.Typeface.DEFAULT,
         android.graphics.Typeface.BOLD
     )
 } else {
     android.graphics.Typeface.create(
         android.graphics.Typeface.DEFAULT,
         android.graphics.Typeface.NORMAL
     )
 }

 textAlign = Paint.Align.LEFT
    
    }
    
    val layout = StaticLayout.Builder.obtain(
    text,
    0,
    text.length,
    paint,
    width
    )
    .setAlignment(alignment)
    .setTextDirection(
    if (rtl) {
    TextDirectionHeuristics.RTL
    } else {
    TextDirectionHeuristics.LTR
    }
    )
    .setIncludePad(true)
    .setLineSpacing(8f, 1.15f)
    .build()
    
    val top = if (centerVertically) {
    y - layout.height / 2f
    } else {
    y
    }
    
    canvas.save()
    
    canvas.translate(x, top.coerceAtLeast(0f))
    layout.draw(canvas)
    
    canvas.restore()
    }
  
  /**
  
  * رسم العلامة المائية
    */
    private fun drawWatermark(
    canvas: Canvas,
    text: String,
    width: Int,
    height: Int,
    settings: EditorSettings,
    density: Float
    ) {
    
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    
     color = parseColor(settings.watermarkColor)
 textSize = settings.watermarkFontSize.coerceIn(8f, 40f) * density
 typeface = android.graphics.Typeface.DEFAULT
 textAlign = Paint.Align.LEFT
 alpha = 210
    
    }
    
    val padding = 28f * density
    
    val textWidth = paint.measureText(text)
    val textHeight = paint.fontMetrics.bottom -
    paint.fontMetrics.top
    
    val position = settings.watermarkPosition
    
    val x = when (position) {
    
     WatermarkPosition.TOP_LEFT,
 WatermarkPosition.BOTTOM_LEFT ->
     padding

 WatermarkPosition.TOP_RIGHT,
 WatermarkPosition.BOTTOM_RIGHT ->
     width - textWidth - padding

 WatermarkPosition.CENTER ->
     (width - textWidth) / 2f
    
    }
    
    val baselineY = when (position) {
    
     WatermarkPosition.TOP_LEFT,
 WatermarkPosition.TOP_RIGHT ->
     padding + textHeight

 WatermarkPosition.BOTTOM_LEFT,
 WatermarkPosition.BOTTOM_RIGHT ->
     height - padding

 WatermarkPosition.CENTER ->
     height / 2f
    
    }
    
    // ظل خفيف لتحسين وضوح العلامة المائية
    paint.setShadowLayer(
    3f * density,
    1f * density,
    1f * density,
    Color.BLACK
    )
    
    canvas.drawText(
    text,
    x.coerceAtLeast(padding),
    baselineY.coerceIn(textHeight, height - padding),
    paint
    )
    
    paint.clearShadowLayer()
    }
  
  /**
  
  * تحويل HEX إلى لون مع قيمة احتياطية.
    */
    private fun parseColor(value: String): Int {
    
    return try {
    Color.parseColor(value)
    } catch (_: IllegalArgumentException) {
    Color.BLACK
    }
    }
    }
