package com.ayahstudio.app.data

/**

* أبعاد الفيديو المتاحة
  */
  enum class VideoAspectRatio(
  val titleArabic: String,
  val width: Int,
  val height: Int
  ) {
  VERTICAL("عمودي 9:16", 1080, 1920),
  SQUARE("مربع 1:1", 1080, 1080),
  HORIZONTAL("أفقي 16:9", 1920, 1080)
  }

/**

* مواضع العلامة المائية
  */
  enum class WatermarkPosition {
  TOP_RIGHT,
  TOP_LEFT,
  BOTTOM_RIGHT,
  BOTTOM_LEFT,
  CENTER
  }

/**

* إعدادات محرر الفيديو
  */
  data class EditorSettings(
  
  // القالب المختار
  val selectedTemplateId: String = "islamic_001",
  
  // أبعاد الفيديو
  val aspectRatio: VideoAspectRatio =
  VideoAspectRatio.VERTICAL,
  
  // إعدادات الآية القرآنية
  val verseFontSize: Float = 30f,
  val verseTextColor: String = "#F7F3E9",
  val verseFontName: String = "default",
  val verseBold: Boolean = true,
  val verseAlignment: TemplateAlignment =
  TemplateAlignment.CENTER,
  
  // موضع النص
  val versePositionX: Float = 0.5f,
  val versePositionY: Float = 0.5f,
  
  // إعدادات الترجمة
  val translationEnabled: Boolean = false,
  val translationFontSize: Float = 17f,
  val translationTextColor: String = "#E8E3D8",
  
  // معلومات السورة والآية
  val showSurahName: Boolean = true,
  val showVerseNumber: Boolean = true,
  val showBismillah: Boolean = true,
  
  // إعدادات العلامة المائية
  val watermarkEnabled: Boolean = true,
  val watermarkText: String = "",
  val watermarkFontSize: Float = 13f,
  val watermarkColor: String = "#D6B66A",
  val watermarkPosition: WatermarkPosition =
  WatermarkPosition.BOTTOM_RIGHT,
  
  // الخلفية
  val backgroundUri: String? = null,
  val backgroundColor: String = "#111D18",
  val backgroundOverlayColor: String = "#66000000",
  
  // الزخارف
  val decorationEnabled: Boolean = true,
  
  // جودة الفيديو
  val videoBitrate: Int = 8_000_000,
  val videoFrameRate: Int = 30,
  
  // مدة ظهور كل آية بالثواني
  val verseDurationSeconds: Int = 5
  )
