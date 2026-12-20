package com.ayahstudio.app.data

import android.content.Context
import org.json.JSONObject

/**

* حفظ واسترجاع إعدادات محرر AYAH STUDIO
  */
  object EditorSettingsStore {
  
  private const val PREFS_NAME = "ayah_studio_editor"
  private const val SETTINGS_KEY = "editor_settings"
  
  /**
  
  * حفظ الإعدادات
    */
    fun save(context: Context, settings: EditorSettings) {
    
    val json = JSONObject().apply {
    put("selectedTemplateId", settings.selectedTemplateId)
    put("aspectRatio", settings.aspectRatio.name)
    
     put("verseFontSize", settings.verseFontSize.toDouble())
 put("verseTextColor", settings.verseTextColor)
 put("verseFontName", settings.verseFontName)
 put("verseBold", settings.verseBold)
 put("verseAlignment", settings.verseAlignment.name)
 put("versePositionX", settings.versePositionX.toDouble())
 put("versePositionY", settings.versePositionY.toDouble())

 put("translationEnabled", settings.translationEnabled)
 put("translationFontSize", settings.translationFontSize.toDouble())
 put("translationTextColor", settings.translationTextColor)

 put("showSurahName", settings.showSurahName)
 put("showVerseNumber", settings.showVerseNumber)
 put("showBismillah", settings.showBismillah)

 put("watermarkEnabled", settings.watermarkEnabled)
 put("watermarkText", settings.watermarkText)
 put("watermarkFontSize", settings.watermarkFontSize.toDouble())
 put("watermarkColor", settings.watermarkColor)
 put("watermarkPosition", settings.watermarkPosition.name)

 put("backgroundUri", settings.backgroundUri)
 put("backgroundColor", settings.backgroundColor)
 put("backgroundOverlayColor", settings.backgroundOverlayColor)

 put("decorationEnabled", settings.decorationEnabled)

 put("videoBitrate", settings.videoBitrate)
 put("videoFrameRate", settings.videoFrameRate)
 put("verseDurationSeconds", settings.verseDurationSeconds)
    
    }
    
    context.getSharedPreferences(
    PREFS_NAME,
    Context.MODE_PRIVATE
    ).edit()
    .putString(SETTINGS_KEY, json.toString())
    .apply()
    }
  
  /**
  
  * استرجاع الإعدادات المحفوظة
    */
    fun load(context: Context): EditorSettings {
    
    val preferences = context.getSharedPreferences(
    PREFS_NAME,
    Context.MODE_PRIVATE
    )
    
    val saved = preferences.getString(SETTINGS_KEY, null)
    ?: return EditorSettings()
    
    return try {
    
     val json = JSONObject(saved)

 EditorSettings(

     selectedTemplateId = json.optString(
         "selectedTemplateId",
         "islamic_001"
     ),

     aspectRatio = enumValue(
         json.optString("aspectRatio"),
         VideoAspectRatio.VERTICAL
     ),

     verseFontSize = json.optDouble(
         "verseFontSize",
         30.0
     ).toFloat(),

     verseTextColor = json.optString(
         "verseTextColor",
         "#F7F3E9"
     ),

     verseFontName = json.optString(
         "verseFontName",
         "default"
     ),

     verseBold = json.optBoolean("verseBold", true),

     verseAlignment = enumValue(
         json.optString("verseAlignment"),
         TemplateAlignment.CENTER
     ),

     versePositionX = json.optDouble(
         "versePositionX",
         0.5
     ).toFloat(),

     versePositionY = json.optDouble(
         "versePositionY",
         0.5
     ).toFloat(),

     translationEnabled = json.optBoolean(
         "translationEnabled",
         false
     ),

     translationFontSize = json.optDouble(
         "translationFontSize",
         17.0
     ).toFloat(),

     translationTextColor = json.optString(
         "translationTextColor",
         "#E8E3D8"
     ),

     showSurahName = json.optBoolean(
         "showSurahName",
         true
     ),

     showVerseNumber = json.optBoolean(
         "showVerseNumber",
         true
     ),

     showBismillah = json.optBoolean(
         "showBismillah",
         true
     ),

     watermarkEnabled = json.optBoolean(
         "watermarkEnabled",
         true
     ),

     watermarkText = json.optString(
         "watermarkText",
         ""
     ),

     watermarkFontSize = json.optDouble(
         "watermarkFontSize",
         13.0
     ).toFloat(),

     watermarkColor = json.optString(
         "watermarkColor",
         "#D6B66A"
     ),

     watermarkPosition = enumValue(
         json.optString("watermarkPosition"),
         WatermarkPosition.BOTTOM_RIGHT
     ),

     backgroundUri = if (
         json.isNull("backgroundUri")
     ) {
         null
     } else {
         json.optString("backgroundUri", "").ifBlank {
             null
         }
     },

     backgroundColor = json.optString(
         "backgroundColor",
         "#111D18"
     ),

     backgroundOverlayColor = json.optString(
         "backgroundOverlayColor",
         "#66000000"
     ),

     decorationEnabled = json.optBoolean(
         "decorationEnabled",
         true
     ),

     videoBitrate = json.optInt(
         "videoBitrate",
         8_000_000
     ),

     videoFrameRate = json.optInt(
         "videoFrameRate",
         30
     ),

     verseDurationSeconds = json.optInt(
         "verseDurationSeconds",
         5
     )
 )
    
    } catch (_: Exception) {
    EditorSettings()
    }
    }
  
  /**
  
  * تحويل النص إلى قيمة Enum بأمان
    */
    private inline fun <reified T : Enum<T>> enumValue(
    value: String,
    default: T
    ): T {
    return try {
    enumValueOf<T>(value)
    } catch (_: IllegalArgumentException) {
    default
    }
    }
  
  /**
  
  * حذف الإعدادات المحفوظة
    */
    fun clear(context: Context) {
    
    context.getSharedPreferences(
    PREFS_NAME,
    Context.MODE_PRIVATE
    ).edit()
    .remove(SETTINGS_KEY)
    .apply()
    }
    }
