package com.ayahstudio.app.editor

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.WatermarkPosition

/**

* إدارة العلامة المائية في الفيديو
  */
  object WatermarkManager {
  
  /**
  
  * إنشاء العلامة المائية وإضافتها إلى معاينة الفيديو
    */
    fun createWatermark(
    parent: FrameLayout,
    settings: EditorSettings
    ): TextView {
    
    val watermark = TextView(parent.context)
    
    watermark.tag = "ayah_studio_watermark"
    
    updateWatermark(watermark, settings)
    
    val params = FrameLayout.LayoutParams(
    FrameLayout.LayoutParams.WRAP_CONTENT,
    FrameLayout.LayoutParams.WRAP_CONTENT
    )
    
    params.gravity = getGravity(settings.watermarkPosition)
    
    val margin = (16 * parent.resources.displayMetrics.density).toInt()
    
    params.setMargins(margin, margin, margin, margin)
    
    watermark.layoutParams = params
    
    parent.addView(watermark)
    
    return watermark
    }
  
  /**
  
  * تحديث بيانات العلامة المائية
    */
    fun updateWatermark(
    watermark: TextView,
    settings: EditorSettings
    ) {
    
    watermark.apply {
    
     text = settings.watermarkText

 visibility = if (
     settings.watermarkEnabled &&
     settings.watermarkText.isNotBlank()
 ) {
     View.VISIBLE
 } else {
     View.GONE
 }

 textSize = settings.watermarkFontSize.coerceIn(8f, 40f)

 setTextColor(parseColorSafely(settings.watermarkColor))

 typeface = Typeface.create(
     Typeface.DEFAULT,
     Typeface.NORMAL
 )

 setShadowLayer(
     3f,
     1f,
     1f,
     Color.BLACK
 )

 gravity = Gravity.CENTER

 includeFontPadding = true
    
    }
    
    val params = watermark.layoutParams
    
    if (params is FrameLayout.LayoutParams) {
    
     params.gravity = getGravity(settings.watermarkPosition)

 val margin = (
     16 * watermark.resources.displayMetrics.density
 ).toInt()

 params.setMargins(
     margin,
     margin,
     margin,
     margin
 )

 watermark.layoutParams = params
    
    }
    }
  
  /**
  
  * تحويل موضع العلامة المائية إلى Gravity
    */
    private fun getGravity(position: WatermarkPosition): Int {
    
    return when (position) {
    
     WatermarkPosition.TOP_RIGHT ->
     Gravity.TOP or Gravity.END

 WatermarkPosition.TOP_LEFT ->
     Gravity.TOP or Gravity.START

 WatermarkPosition.BOTTOM_RIGHT ->
     Gravity.BOTTOM or Gravity.END

 WatermarkPosition.BOTTOM_LEFT ->
     Gravity.BOTTOM or Gravity.START

 WatermarkPosition.CENTER ->
     Gravity.CENTER
    
    }
    }
  
  /**
  
  * قراءة اللون بأمان
    */
    private fun parseColorSafely(color: String): Int {
    
    return try {
    Color.parseColor(color)
    } catch (_: IllegalArgumentException) {
    Color.WHITE
    }
    }
  }
