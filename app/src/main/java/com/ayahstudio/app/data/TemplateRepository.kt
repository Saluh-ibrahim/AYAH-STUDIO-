package com.ayahstudio.app.data

/**
 * مستودع قوالب AYAH STUDIO
 *
 * يحتوي على مكتبة تضم أكثر من 350 قالباً،
 * موزعة على جميع التصنيفات المتاحة.
 */
object TemplateRepository {

    /**
     * لوحة ألوان القالب
     */
    private data class TemplatePalette(
        val name: String,
        val background: String,
        val text: String,
        val accent: String,
        val secondary: String,
        val overlay: String
    )

    /**
     * لوحات ألوان متنوعة لإنشاء قوالب مختلفة فعلياً.
     */
    private val palettes = listOf(

        TemplatePalette("الزمرد", "#102D26", "#FFF8E9", "#D6B66A", "#C6D4C9", "#55000000"),
        TemplatePalette("الذهب", "#171513", "#FFF1CE", "#D6B66A", "#D8C9A8", "#66000000"),
        TemplatePalette("الياقوت", "#351B25", "#FFF1E8", "#E3A0A8", "#E2C4C4", "#55000000"),
        TemplatePalette("الفضة", "#202832", "#F5F7FA", "#C7D4E8", "#BEC8D5", "#55000000"),
        TemplatePalette("المحيط", "#102D42", "#F2F8FF", "#70B7D5", "#BDD9E8", "#55000000"),
        TemplatePalette("الفجر", "#57413A", "#FFF5E8", "#E8B98B", "#E9D1B9", "#44000000"),
        TemplatePalette("الزمرد الداكن", "#10251F", "#F2F7E9", "#9DBB8C", "#B9CBB6", "#66000000"),
        TemplatePalette("اللؤلؤ", "#E8E2D7", "#28352E", "#A98B55", "#59665D", "#00000000"),
        TemplatePalette("الليل", "#090D1C", "#F4F2FF", "#9B9CD8", "#C0C0D8", "#66000000"),
        TemplatePalette("القمر", "#202C42", "#F8F5ED", "#D5DCEB", "#C5CEDC", "#55000000"),

        TemplatePalette("الورد", "#49343E", "#FFF4F5", "#E9AFC0", "#E2C6D0", "#55000000"),
        TemplatePalette("اللافندر", "#332C48", "#F7F2FF", "#C1A9E8", "#D2C8E5", "#55000000"),
        TemplatePalette("الصحراء", "#443225", "#FFF4E0", "#D8AE72", "#D9C4A4", "#55000000"),
        TemplatePalette("الغابة", "#183126", "#F2F6E9", "#A7C48B", "#C4D1B7", "#66000000"),
        TemplatePalette("السماء", "#263F60", "#F5F8FF", "#A6D3F2", "#C7D9E8", "#55000000"),
        TemplatePalette("النحاس", "#38271F", "#FFF0DC", "#C98D62", "#D8BBA5", "#66000000"),
        TemplatePalette("العقيق", "#351C1C", "#FFF1E8", "#D58A70", "#DCC1B5", "#66000000"),
        TemplatePalette("الفيروز", "#153D40", "#F0FFFF", "#80D4CE", "#B7DEDA", "#55000000"),
        TemplatePalette("الثلج", "#E9F0F5", "#243746", "#6D9CB9", "#536C7D", "#00000000"),
        TemplatePalette("الكرز", "#421D2D", "#FFF1F4", "#E6A0B2", "#E2C2CB", "#55000000"),

        TemplatePalette("الملكي", "#21172D", "#FFF4E6", "#D6B16B", "#CFC0AD", "#66000000"),
        TemplatePalette("الطبيعة", "#263C2B", "#F8F7E9", "#B9C98B", "#D0D6BD", "#55000000"),
        TemplatePalette("الرخام", "#282A2C", "#F6F2E9", "#B7AAA0", "#D0C9C0", "#66000000"),
        TemplatePalette("الشروق", "#583A2E", "#FFF4E5", "#F0B978", "#E8CFB0", "#55000000"),
        TemplatePalette("الغروب", "#3C263C", "#FFF0E9", "#E69A83", "#DCC1C4", "#55000000"),
        TemplatePalette("المرجان", "#173D48", "#F3FFFF", "#78C5C8", "#BEDADB", "#55000000"),
        TemplatePalette("الزيتون", "#303522", "#FAF5DF", "#C2AD69", "#D4D0B1", "#55000000"),
        TemplatePalette("الكريستال", "#26313D", "#F5FAFF", "#A8C8E8", "#D0DFEC", "#55000000"),
        TemplatePalette("العنبر", "#392A19", "#FFF3D8", "#D9A64C", "#E0CBA5", "#66000000"),
        TemplatePalette("الهدوء", "#35413E", "#F8F7EF", "#C6B995", "#D4D5C9", "#44000000")
    )

    /**
     * القوالب الأساسية الأصلية.
     */
    private val baseTemplates: List<VideoTemplate> = listOf(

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
     * إنشاء 30 قالباً إضافياً لكل تصنيف.
     *
     * 11 تصنيفاً × 30 قالباً = 330 قالباً إضافياً.
     */
    private val generatedTemplates: List<VideoTemplate> =
        TemplateCategory.values().flatMap { category ->

            palettes.mapIndexed { index, palette ->

                val number = index + 1

                VideoTemplate(
                    id = "library_${category.name.lowercase()}_${
                        number.toString().padStart(3, '0')
                    }",

                    name = "${category.titleArabic} - ${palette.name}",

                    category = category,

                    description = "قالب ${category.titleArabic} بتصميم ${palette.name}، مناسب لعرض الآيات القرآنية.",

                    backgroundColor = palette.background,
                    textColor = palette.text,
                    accentColor = palette.accent,
                    secondaryTextColor = palette.secondary,
                    overlayColor = palette.overlay,

                    fontSizeSp = when (index % 5) {
                        0 -> 24f
                        1 -> 26f
                        2 -> 28f
                        3 -> 30f
                        else -> 32f
                    },

                    alignment = when (index % 3) {
                        0 -> TemplateAlignment.CENTER
                        1 -> TemplateAlignment.RIGHT
                        else -> TemplateAlignment.LEFT
                    },

                    textBold = index % 4 != 0,

                    translationEnabled = index % 3 == 0,
                    translationColor = palette.secondary,
                    translationFontSizeSp = 14f + (index % 5),

                    showSurahName = true,
                    showVerseNumber = true,
                    showBismillah = true,

                    watermarkEnabled = index % 4 != 0,
                    watermarkColor = palette.accent,
                    watermarkSizeSp = 11f + (index % 4),

                    decorationEnabled = index % 5 != 0,

                    editable = true,
                    isDefault = false
                )
            }
        }

    /**
     * المكتبة النهائية.
     */
    val allTemplates: List<VideoTemplate> =
        baseTemplates + generatedTemplates

    /**
     * جلب جميع القوالب.
     */
    fun getAll(): List<VideoTemplate> {
        return allTemplates
    }

    /**
     * جلب القوالب حسب التصنيف.
     */
    fun getByCategory(
        category: TemplateCategory
    ): List<VideoTemplate> {
        return allTemplates.filter {
            it.category == category
        }
    }

    /**
     * البحث عن قالب باستخدام المعرّف.
     */
    fun getById(id: String): VideoTemplate? {
        return allTemplates.firstOrNull {
            it.id == id
        }
    }

    /**
     * البحث عن قالب باستخدام الاسم.
     */
    fun searchByName(query: String): List<VideoTemplate> {

        if (query.isBlank()) {
            return allTemplates
        }

        return allTemplates.filter {
            it.name.contains(query.trim(), ignoreCase = true)
        }
    }

    /**
     * جلب القالب الافتراضي.
     */
    fun getDefault(): VideoTemplate {
        return allTemplates.firstOrNull {
            it.isDefault
        } ?: allTemplates.first()
    }

    /**
     * جلب جميع التصنيفات.
     */
    fun getCategories(): List<TemplateCategory> {
        return TemplateCategory.values().toList()
    }

    /**
     * عدد القوالب.
     */
    fun getCount(): Int {
        return allTemplates.size
    }
}
