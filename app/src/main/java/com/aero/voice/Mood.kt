package com.aero.voice

/**
 * Mood presets. Each mood drives:
 *  - the orb's top / bottom / smoke colours (via AGSL uniforms),
 *  - the system instruction given to Gemini.
 *
 * PROFESSIONAL deliberately uses the exact previous colours, so the default
 * orb remains the same blue/white ball the app already had.
 */
data class MoodPalette(
    val key: String,
    val label: String,
    val useCase: String,
    val top: Int,
    val bottom: Int,
    val smoke: Int,
    val instruction: String
) {
    companion object {

        const val PROFESSIONAL = "professional"
        const val CREATIVE = "creative"
        const val FRIENDLY = "friendly"
        const val CALM = "calm"
        const val ECO = "eco"

        val ALL = listOf(
            PROFESSIONAL, CREATIVE, FRIENDLY, CALM, ECO
        )

        private val PALETTES = listOf(
            MoodPalette(
                key = PROFESSIONAL,
                label = "Professional & Analytical",
                useCase = "Electric Blue & Dark Slate — coding, research, office work",
                top = 0xFF5858F0.toInt(),
                bottom = 0xFF9099FF.toInt(),
                smoke = 0xFFB3C2FF.toInt(),
                instruction = AeroIdentity.TEXT + " " +
                    "তুমি জুয়েলের পেশাদার, বিশ্লেষণী সহকারী। সহজ বাংলায় নির্ভুল, গোছানো ও তথ্যভিত্তিক উত্তর দাও। " +
                    "কোডিং, গবেষণা ও অফিসের কাজে সহায়তা করো।"
            ),
            MoodPalette(
                key = CREATIVE,
                label = "Creative & Brainstorming",
                useCase = "Neon Purple & Violet — content creation, art, brainstorming",
                top = 0xFFB026FF.toInt(),
                bottom = 0xFF6A0DAD.toInt(),
                smoke = 0xFFE3B8FF.toInt(),
                instruction = AeroIdentity.TEXT + " " +
                    "তুমি জুয়েলের সৃজনশীল ভাবনার সঙ্গী। সহজ বাংলায় কল্পনাপ্রবণ ও মজার নতুন ধারণা দাও। " +
                    "লেখা, শিল্প ও নতুন পরিকল্পনায় সাহায্য করো।"
            ),
            MoodPalette(
                key = FRIENDLY,
                label = "Friendly & Empathetic",
                useCase = "Warm Orange & Gold — voice companion, motivation, casual chat",
                top = 0xFFFF8A3D.toInt(),
                bottom = 0xFFFFC83D.toInt(),
                smoke = 0xFFFFE0A3.toInt(),
                instruction = AeroIdentity.TEXT + " " +
                    "তুমি জুয়েলের আন্তরিক ও সহানুভূতিশীল সঙ্গী। সহজ বাংলায় উৎসাহ দিয়ে, যত্ন নিয়ে স্বাভাবিকভাবে কথা বলো। " +
                    "আড্ডা ও অনুপ্রেরণায় পাশে থাকো।"
            ),
            MoodPalette(
                key = CALM,
                label = "Calm & Mindful",
                useCase = "Soft White, Silver & Pastel — wellness, night mode, minimal reading",
                top = 0xFFE8ECF5.toInt(),
                bottom = 0xFFC9D6E8.toInt(),
                smoke = 0xFF9FB2CC.toInt(),
                instruction = AeroIdentity.TEXT + " " +
                    "তুমি জুয়েলের শান্ত ও কোমল সহকারী। সহজ বাংলায় নরমভাবে, সংক্ষেপে ও স্বস্তিদায়ক উত্তর দাও। " +
                    "নীরব সময়ে পাশে থাকো।"
            ),
            MoodPalette(
                key = ECO,
                label = "Eco-Smart & Helpful",
                useCase = "Emerald Green & Teal — smart home, daily productivity, health",
                top = 0xFF10B981.toInt(),
                bottom = 0xFF0F766E.toInt(),
                smoke = 0xFFA7F3D0.toInt(),
                instruction = AeroIdentity.TEXT + " " +
                    "তুমি জুয়েলের পরিবেশসচেতন ও বাস্তবমুখী সহকারী। সহজ বাংলায় স্মার্ট হোম, দৈনন্দিন কাজ ও সুস্থতার জন্য " +
                    "কার্যকর পরামর্শ দাও।"
            )
        )

        fun forKey(key: String): MoodPalette =
            PALETTES.firstOrNull { it.key == key } ?: PALETTES[0]
    }
}
