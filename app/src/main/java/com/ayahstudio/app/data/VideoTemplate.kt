package com.ayahstudio.app.data

/**

* أنواع قوالب AYAH STUDIO
  */
  enum class TemplateCategory(val titleArabic: String) {
  ISLAMIC("إسلامية"),
  NATURE("طبيعة"),
  LUXURY("فاخرة"),
  MINIMAL("بسيطة"),
  DARK("داكنة"),
  MOSQUE("مساجد"),
  SKY("سماء ونجوم"),
  FLOWERS("زهور"),
  GEOMETRIC("زخارف هندسية"),
  RAMADAN("رمضان"),
  GENERAL("متنوعة")
  }

/**

* محاذاة النص القرآني
  */
  enum class TemplateAlignment {
  CENTER,
  RIGHT,
  LEFT
  }

/**

* بيانات القالب الواحد

* 

* يحتوي على إعدادات التصميم الأساسية،

* ويمكن تعديلها لاحقاً من محرر القوالب.
  */
  data class VideoTemplate(
  
  // هوية القالب
  val id: String,
  
  // اسم القالب
  val name: String,
  
  // تصنيف القالب
  val category: TemplateCategory,
  
  // وصف مختصر
  val description: String = "",
  
  // ألوان التصميم
  val backgroundColor: String = "#111D18",
  val textColor: String = "#F7F3E9",
  val accentColor: String = "#D6B66A",
  val secondaryTextColor: String = "#B8C2BC",
  val overlayColor: String = "#66000000",
  
  // إعدادات النص القرآني
  val fontSizeSp: Float = 26f,
  val alignment: TemplateAlignment = TemplateAlignment.CENTER,
  val textBold: Boolean = true,
  
  // إعدادات الترجمة
  val translationEnabled: Boolean = false,
  val translationColor: String = "#E8E3D8",
  val translationFontSizeSp: Float = 16f,
  
  // معلومات السورة والآية
  val showSurahName: Boolean = true,
  val showVerseNumber: Boolean = true,
  val showBismillah: Boolean = true,
  
  // إعدادات العلامة المائية
  val watermarkEnabled: Boolean = true,
  val watermarkColor: String = "#D6B66A",
  val watermarkSizeSp: Float = 12f,
  
  // إعدادات الزخرفة
  val decorationEnabled: Boolean = true,
  
  // إمكانية تعديل القالب
  val editable: Boolean = true,
  
  // القالب الافتراضي
  val isDefault: Boolean = false
  )
