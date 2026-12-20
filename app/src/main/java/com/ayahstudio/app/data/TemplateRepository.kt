package com.ayahstudio.app.data

/**

* مستودع قوالب AYAH STUDIO

* 

* مسؤول عن:

* - تخزين القوالب.

* - تصنيف القوالب.

* - البحث عن قالب بالاسم أو المعرّف.

* - جلب القوالب حسب الفئة.

* - تحديد القالب الافتراضي.
    */
    object TemplateRepository {
  
  /**
  
  * مكتبة القوالب الأساسية
    */
    val allTemplates: List<VideoTemplate> = listOf(
    
    // =========================
    // القوالب الإسلامية
    // =========================
    
    VideoTemplate(
    id = "islamic_001",
    name = "الهيبة الذهبية",
    category = TemplateCategory.ISLAMIC,
    description = "خلفية زيتونية داكنة ولمسات ذهبية فاخرة",
    backgroundColor = "#111D18",
    textColor = "#F7F3E9",
    accentColor = "#D6B66A",
    decorationEnabled = true,
    isDefault = true
    ),
    
    VideoTemplate(
    id = "islamic_002",
    name = "نور الإيمان",
    category = TemplateCategory.ISLAMIC,
    description = "تصميم هادئ بألوان إسلامية",
    backgroundColor = "#173D32",
    textColor = "#FFF8E7",
    accentColor = "#D9B96E"
    ),
    
    VideoTemplate(
    id = "islamic_003",
    name = "المحراب",
    category = TemplateCategory.ISLAMIC,
    description = "تصميم مستوحى من المحاريب الإسلامية",
    backgroundColor = "#18251F",
    textColor = "#F8EBD0",
    accentColor = "#C7A45A"
    ),
    
    VideoTemplate(
    id = "islamic_004",
    name = "الزخرفة الإسلامية",
    category = TemplateCategory.ISLAMIC,
    description = "ألوان داكنة وزخارف إسلامية",
    backgroundColor = "#202820",
    textColor = "#FFF4D8",
    accentColor = "#D6B66A"
    ),
    
    // =========================
    // قوالب الطبيعة
    // =========================
    
    VideoTemplate(
    id = "nature_001",
    name = "هدوء الطبيعة",
    category = TemplateCategory.NATURE,
    description = "ألوان طبيعية مريحة للعين",
    backgroundColor = "#20372B",
    textColor = "#FFFFFF",
    accentColor = "#B8C98B"
    ),
    
    VideoTemplate(
    id = "nature_002",
    name = "ضوء الفجر",
    category = TemplateCategory.NATURE,
    description = "تصميم مستوحى من ضوء الصباح",
    backgroundColor = "#34483D",
    textColor = "#FFF9E9",
    accentColor = "#E5C78A"
    ),
    
    VideoTemplate(
    id = "nature_003",
    name = "بين الأشجار",
    category = TemplateCategory.NATURE,
    description = "درجات خضراء عميقة",
    backgroundColor = "#172E24",
    textColor = "#F5F5E8",
    accentColor = "#A8C18A"
    ),
    
    // =========================
    // القوالب الفاخرة
    // =========================
    
    VideoTemplate(
    id = "luxury_001",
    name = "الذهب الملكي",
    category = TemplateCategory.LUXURY,
    description = "تصميم فاخر بالأسود والذهبي",
    backgroundColor = "#171513",
    textColor = "#FFF1CE",
    accentColor = "#D6B66A",
    fontSizeSp = 29f
    ),
    
    VideoTemplate(
    id = "luxury_002",
    name = "الرخام الأسود",
    category = TemplateCategory.LUXURY,
    description = "تصميم داكن بلمسات ذهبية",
    backgroundColor = "#17191B",
    textColor = "#F7F2E8",
    accentColor = "#C9AA70"
    ),
    
    VideoTemplate(
    id = "luxury_003",
    name = "الفخامة الهادئة",
    category = TemplateCategory.LUXURY,
    description = "ألوان متوازنة وتصميم أنيق",
    backgroundColor = "#29231D",
    textColor = "#F8EEDC",
    accentColor = "#D8BB86"
    ),
    
    // =========================
    // القوالب البسيطة
    // =========================
    
    VideoTemplate(
    id = "minimal_001",
    name = "البساطة",
    category = TemplateCategory.MINIMAL,
    description = "تصميم بسيط يركز على الآية",
    backgroundColor = "#111D18",
    textColor = "#FFFFFF",
    accentColor = "#D6B66A",
    decorationEnabled = false
    ),
    
    VideoTemplate(
    id = "minimal_002",
    name = "الصفاء",
    category = TemplateCategory.MINIMAL,
    description = "ألوان هادئة ومساحة نص واضحة",
    backgroundColor = "#EDE9DF",
    textColor = "#26352D",
    accentColor = "#A78B50",
    overlayColor = "#00000000",
    textBold = false
    ),
    
    // =========================
    // القوالب الداكنة
    // =========================
    
    VideoTemplate(
    id = "dark_001",
    name = "ليل هادئ",
    category = TemplateCategory.DARK,
    description = "خلفية داكنة ونص مضيء",
    backgroundColor = "#080D12",
    textColor = "#F5F1E8",
    accentColor = "#D6B66A"
    ),
    
    VideoTemplate(
    id = "dark_002",
    name = "الليل الملكي",
    category = TemplateCategory.DARK,
    description = "درجات سوداء ولمسات ذهبية",
    backgroundColor = "#100F16",
    textColor = "#F9F0DC",
    accentColor = "#C9A65B"
    ),
    
    // =========================
    // قوالب المساجد
    // =========================
    
    VideoTemplate(
    id = "mosque_001",
    name = "قباب السلام",
    category = TemplateCategory.MOSQUE,
    description = "تصميم مستوحى من المساجد",
    backgroundColor = "#18372F",
    textColor = "#FFF4D8",
    accentColor = "#D6B66A"
    ),
    
    VideoTemplate(
    id = "mosque_002",
    name = "نور المآذن",
    category = TemplateCategory.MOSQUE,
    description = "ألوان ليلية ولمسات ذهبية",
    backgroundColor = "#152334",
    textColor = "#F8F1E5",
    accentColor = "#D9BA79"
    ),
    
    // =========================
    // قوالب السماء والنجوم
    // =========================
    
    VideoTemplate(
    id = "sky_001",
    name = "سماء النجوم",
    category = TemplateCategory.SKY,
    description = "تصميم مستوحى من السماء الليلية",
    backgroundColor = "#101B35",
    textColor = "#FFFFFF",
    accentColor = "#D8C28B"
    ),
    
    VideoTemplate(
    id = "sky_002",
    name = "ضوء القمر",
    category = TemplateCategory.SKY,
    description = "ألوان ليلية هادئة",
    backgroundColor = "#17243B",
    textColor = "#F5F1E8",
    accentColor = "#C7D4E8"
    ),
    
    // =========================
    // قوالب الزهور
    // =========================
    
    VideoTemplate(
    id = "flowers_001",
    name = "زهور الربيع",
    category = TemplateCategory.FLOWERS,
    description = "ألوان ناعمة مستوحاة من الزهور",
    backgroundColor = "#3D3439",
    textColor = "#FFF5EE",
    accentColor = "#E4C1C7"
    ),
    
    VideoTemplate(
    id = "flowers_002",
    name = "الورد الهادئ",
    category = TemplateCategory.FLOWERS,
    description = "درجات وردية هادئة",
    backgroundColor = "#49383E",
    textColor = "#FFF8F0",
    accentColor = "#E5C6A4"
    ),
    
    // =========================
    // الزخارف الهندسية
    // =========================
    
    VideoTemplate(
    id = "geometric_001",
    name = "الهندسة الذهبية",
    category = TemplateCategory.GEOMETRIC,
    description = "تصميم هندسي بألوان ذهبية",
    backgroundColor = "#17231D",
    textColor = "#F7F3E9",
    accentColor = "#D6B66A"
    ),
    
    VideoTemplate(
    id = "geometric_002",
    name = "النقوش الشرقية",
    category = TemplateCategory.GEOMETRIC,
    description = "ألوان شرقية وزخارف هندسية",
    backgroundColor = "#26342C",
    textColor = "#FFF2D6",
    accentColor = "#C9A45B"
    ),
    
    // =========================
    // قوالب رمضان
    // =========================
    
    VideoTemplate(
    id = "ramadan_001",
    name = "ليالي رمضان",
    category = TemplateCategory.RAMADAN,
    description = "تصميم رمضاني بالذهبي والأخضر",
    backgroundColor = "#14291F",
    textColor = "#FFF4D8",
    accentColor = "#D6B66A"
    ),
    
    VideoTemplate(
    id = "ramadan_002",
    name = "هلال رمضان",
    category = TemplateCategory.RAMADAN,
    description = "تصميم مستوحى من الهلال والنجوم",
    backgroundColor = "#17233B",
    textColor = "#FFF8E8",
    accentColor = "#E0C47D"
    ),
    
    // =========================
    // قوالب متنوعة
    // =========================
    
    VideoTemplate(
    id = "general_001",
    name = "رسالة قرآنية",
    category = TemplateCategory.GENERAL,
    description = "تصميم مناسب لمختلف الآيات",
    backgroundColor = "#202C27",
    textColor = "#FFFFFF",
    accentColor = "#D6B66A"
    ),
    
    VideoTemplate(
    id = "general_002",
    name = "طمأنينة",
    category = TemplateCategory.GENERAL,
    description = "تصميم هادئ ومريح",
    backgroundColor = "#263B36",
    textColor = "#F7F3E9",
    accentColor = "#D6C18D"
    )
    )
  
  /**
  
  * جلب جميع القوالب
    */
    fun getAll(): List<VideoTemplate> {
    return allTemplates
    }
  
  /**
  
  * جلب القوالب حسب التصنيف
    */
    fun getByCategory(
    category: TemplateCategory
    ): List<VideoTemplate> {
    return allTemplates.filter {
    it.category == category
    }
    }
  
  /**
  
  * البحث عن قالب باستخدام المعرّف
    */
    fun getById(id: String): VideoTemplate? {
    return allTemplates.find {
    it.id == id
    }
    }
  
  /**
  
  * البحث عن قالب باستخدام الاسم
    */
    fun searchByName(query: String): List<VideoTemplate> {
    return allTemplates.filter {
    it.name.contains(query, ignoreCase = true)
    }
    }
  
  /**
  
  * جلب القالب الافتراضي
    */
    fun getDefault(): VideoTemplate {
    return allTemplates.firstOrNull {
    it.isDefault
    } ?: allTemplates.first()
    }
  
  /**
  
  * جلب جميع التصنيفات
    */
    fun getCategories(): List<TemplateCategory> {
    return TemplateCategory.values().toList()
    }
  
  /**
  
  * عدد القوالب
    */
    fun getCount(): Int {
    return allTemplates.size
    }
    }
