package com.ayahstudio.app.editor

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import com.ayahstudio.app.data.EditorSettings
import com.ayahstudio.app.data.TemplateAlignment

/**

* محرر تنسيق النص القرآني
  */
  object TextEditor {
  
  /**
  
  * تطبيق إعدادات التنسيق على نص الآية
    */
    fun applyVerseStyle(
    textView: TextView,
    settings: EditorSettings
    ) {
    textView.apply {
    
     // حجم الخط
 textSize = settings.verseFontSize.coerceIn(10f, 100f)

 // لون النص
 setTextColor(parseColorSafely(settings.verseTextColor))

 // نوع الخط
 typeface = if (settings.verseBold) {
     Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
 } else {
     Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
 }

 // محاذاة النص
 gravity = when (settings.verseAlignment) {
     TemplateAlignment.CENTER -> Gravity.CENTER
     TemplateAlignment.RIGHT -> Gravity.RIGHT or Gravity.CENTER_VERTICAL
     TemplateAlignment.LEFT -> Gravity.LEFT or Gravity.CENTER_VERTICAL
 }

 // اتجاه النص
 textDirection = TextView.TEXT_DIRECTION_RTL

 // تحسين عرض النص
 includeFontPadding = true
    
    }
    }
  
  /**
  
  * تحديد موضع الآية داخل مساحة المعاينة
  
  * 
  
  * القيم من 0 إلى 1:
  
  * 0 = بداية المساحة
  
  * 0.5 = المنتصف
  
  * 1 = نهاية المساحة
    */
    fun applyVersePosition(
    textView: TextView,
    parent: ViewGroup,
    settings: EditorSettings
    ) {
    
    parent.post {
    
     if (textView.width <= 0 || textView.height <= 0) {
     return@post
 }

 val positionX = settings.versePositionX.coerceIn(0f, 1f)
 val positionY = settings.versePositionY.coerceIn(0f, 1f)

 val targetX = parent.width * positionX -
         (textView.width / 2f)

 val targetY = parent.height * positionY -
         (textView.height / 2f)

 val maxX = (parent.width - textView.width).coerceAtLeast(0)
 val maxY = (parent.height - textView.height).coerceAtLeast(0)

 textView.x = targetX.coerceIn(0f, maxX.toFloat())
 textView.y = targetY.coerceIn(0f, maxY.toFloat())
    
    }
    }
  
  /**
  
  * تحويل لون HEX إلى لون Android
  * مع استخدام لون افتراضي عند وجود قيمة غير صحيحة.
    */
    private fun parseColorSafely(
    color: String,
    fallback: Int = Color.WHITE
    ): Int {
    return try {
    Color.parseColor(color)
    } catch (_: IllegalArgumentException) {
    fallback
    }
    }
    }
