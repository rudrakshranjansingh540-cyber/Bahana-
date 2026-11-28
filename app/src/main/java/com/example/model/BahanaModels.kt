package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class SituationCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    @DrawableRes val illustrationRes: Int
) {
    STUDENT_LIFE(
        id = "student_life",
        title = "Student Life",
        subtitle = "Tests, attendance & last-bench survival",
        emoji = "🎒",
        illustrationRes = R.drawable.img_cat_student
    ),
    DESI_PARENTS(
        id = "desi_parents",
        title = "Desi Parents",
        subtitle = "Ghar late aana, phone & mummy-papa interrogation",
        emoji = "🏠",
        illustrationRes = R.drawable.img_cat_parents
    ),
    FRIENDS_DAILY(
        id = "friends_daily",
        title = "Friends & Daily Life",
        subtitle = "Missed calls, plans & awkward birthdays",
        emoji = "📱",
        illustrationRes = R.drawable.img_cat_friends
    )
}

data class SituationItem(
    val id: String,
    val title: String,
    val category: SituationCategory,
    val emoji: String,
    val vibeHint: String,
    val keywords: List<String> = emptyList()
)

enum class DramaLevel(
    val id: String,
    val label: String,
    val badgeEmoji: String,
    val tagline: String,
    val promptGuidance: String
) {
    SAFE(
        id = "safe",
        label = "Safe Mode",
        badgeEmoji = "🟢",
        tagline = "Light, believable, witty & innocent",
        promptGuidance = "Light, plausible, witty, innocent and relatable. Keep it realistic enough to actually try saying with a straight face, no sci-fi or cosmic absurdity."
    ),
    DRAMATIC(
        id = "dramatic",
        label = "Dramatic Mode",
        badgeEmoji = "🟠",
        tagline = "Bollywood twists & exaggerated coincidences",
        promptGuidance = "Full Bollywood-style storytelling with exaggerated coincidences, dramatic pauses, emotional stakes, unexpected plot twists and filmy flair."
    ),
    MAHA_DRAMA(
        id = "maha_drama",
        label = "Maha-Drama Mode",
        badgeEmoji = "🔴",
        tagline = "Cosmic committees, multiverse & pure chaos",
        promptGuidance = "Maximum over-the-top Bollywood + meme comedy! Cosmic coincidences, imaginary government/NASA committees, absurd metaphors, talking objects, multiverse logic and wildly entertaining fictional explanations. Keep it clean, family-friendly, and non-offensive."
    )
}

enum class BahanaPersonality(
    val id: String,
    val label: String,
    val emoji: String,
    val shortDesc: String,
    val promptGuidance: String
) {
    INNOCENT_STUDENT(
        id = "innocent_student",
        label = "Innocent Student",
        emoji = "🤓",
        shortDesc = "Masoom face, sincere tone, accidental chaos",
        promptGuidance = "Speak like a sweet, overly sincere student who genuinely tried their best and got betrayed by fate, gravity, or bad timing."
    ),
    BOLLYWOOD_HERO(
        id = "bollywood_hero",
        label = "Bollywood Hero",
        emoji = "🎬",
        shortDesc = "Slow-motion dialogues, emotional climax",
        promptGuidance = "Deliver dialogues like a dramatic 90s/2000s Bollywood hero with slow-motion wind, destiny, Maa/Dost emotion, and punchy filmi dialogues."
    ),
    DESI_LAWYER(
        id = "desi_lawyer",
        label = "Desi Lawyer",
        emoji = "⚖️",
        shortDesc = "Cross-examination, loopholes & objections",
        promptGuidance = "Argue like a courtroom desi lawyer citing imaginary sections, technical loopholes, circumstantial evidence, and dramatic 'My Lord!' logic."
    ),
    OVERCONFIDENT_CEO(
        id = "overconfident_ceo",
        label = "Overconfident CEO",
        emoji = "🕶️",
        shortDesc = "Pivot, synergy, KPI & startup buzzwords",
        promptGuidance = "Sound like a delusional startup founder/CEO turning a disaster into a 'strategic pivot', 'Q3 optimization', 'board-approved R&D', and 'disruption'."
    ),
    PHILOSOPHICAL_BABA(
        id = "philosophical_baba",
        label = "Philosophical Baba",
        emoji = "🧘",
        shortDesc = "Moh-maya, universe signs & deep gyaan",
        promptGuidance = "Speak like a hilarious internet-age Baba who turns every mistake into cosmic wisdom, moh-maya, inner peace, and planetary alignment."
    ),
    CARTOON_VILLAIN(
        id = "cartoon_villain",
        label = "Cartoon Villain",
        emoji = "😈",
        shortDesc = "Master plan, secret plot & dramatic laugh",
        promptGuidance = "Narrate like a theatrical cartoon supervillain claiming everything went according to a secret master plan (or a rival's sabotage)."
    ),
    CRICKET_COMMENTATOR(
        id = "cricket_commentator",
        label = "Cricket Commentator",
        emoji = "🏏",
        shortDesc = "Ball-by-ball replay, DRS & last-over tension",
        promptGuidance = "Narrate the excuse like an excited Indian cricket match commentary with strike rate, DRS review, yorker, run-out, and third umpire drama."
    ),
    NASA_SCIENTIST(
        id = "nasa_scientist",
        label = "NASA Scientist",
        emoji = "🚀",
        shortDesc = "Quantum excuses, gravity & space-time",
        promptGuidance = "Use hilarious fake-scientific jargon: quantum entanglement, gravitational anomalies, Wi-Fi solar flares, and space-time dilation."
    ),
    SHAYAR_MODE(
        id = "shayar_mode",
        label = "Shayar Mode",
        emoji = "✍️",
        shortDesc = "Poetic tragedy, rhyming couplets & wah-wah",
        promptGuidance = "Blend witty 2-line desi shayari / poetic couplets into the excuse with romanticized tragedy and comedic rhyming punchlines."
    ),
    RANDOM(
        id = "random",
        label = "Random Personality",
        emoji = "🎲",
        shortDesc = "Surprise mix of comedy styles",
        promptGuidance = "Use a wild, surprising mix of distinct Indian comedy styles across the excuses."
    );

    companion object {
        fun concretePersonalities(): List<BahanaPersonality> = entries.filter { it != RANDOM }
    }
}

enum class BahanaLanguage(
    val id: String,
    val label: String,
    val shortLabel: String,
    val promptGuidance: String
) {
    HINGLISH(
        id = "hinglish",
        label = "Hinglish",
        shortLabel = "Hinglish",
        promptGuidance = "Write in natural, everyday Indian Hinglish using Roman script (e.g., 'Sir, homework complete tha, bas kismat loading mein atak gayi'). Sound like real Indian college/school banter."
    ),
    HINDI(
        id = "hindi",
        label = "Hindi (हिंदी)",
        shortLabel = "हिंदी",
        promptGuidance = "Write in natural, punchy, hilarious conversational Hindi (Devanagari script) with authentic desi idioms and comedic timing."
    ),
    ENGLISH(
        id = "english",
        label = "English (Desi Style)",
        shortLabel = "English",
        promptGuidance = "Write in crisp, witty Indian-flavoured English comedy (relatable Indian references like chai, Sharma ji, attendance, mummy ki chappal, board exams) with sharp punchlines."
    )
}

data class ExcuseCardData(
    val id: String,
    val title: String,
    val excuseText: String,
    val comedyMechanism: String,
    val situationTitle: String,
    val dramaLevel: DramaLevel,
    val personality: BahanaPersonality,
    val language: BahanaLanguage,
    val isHonestMode: Boolean = false,
    val isAiGenerated: Boolean = true,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "Auto"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark")
}

enum class PlatformType(
    val id: String,
    val displayName: String,
    val emoji: String,
    val homeUrl: String = ""
) {
    GOOGLE("google", "Google", "🔍", "https://www.google.com"),
    YOUTUBE("youtube", "YouTube", "🎬", "https://m.youtube.com"),
    INSTAGRAM("instagram", "Instagram", "📸", "https://www.instagram.com"),
    WHATSAPP("whatsapp", "WhatsApp", "💬"),
    CAMERA("camera", "Photo", "📷")
}

data class PlatformHistoryEntry(
    val id: String,
    val platform: PlatformType,
    val title: String,
    val detail: String,
    val timestampMs: Long = System.currentTimeMillis()
)

object PresetSituations {
    val all: List<SituationItem> = listOf(
        // Student Life
        SituationItem(
            id = "test_fail",
            title = "Test mein fail ho gaya",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "📉",
            vibeHint = "Marks kam aaye, teacher aur ghar dono alert hain",
            keywords = listOf("marks", "exam", "fail", "test", "result", "paper")
        ),
        SituationItem(
            id = "homework_incomplete",
            title = "Homework complete nahi kiya",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "📓",
            vibeHint = "Subah 7 baje yaad aaya ki copy khali hai",
            keywords = listOf("homework", "notebook", "copy", "khali", "incomplete")
        ),
        SituationItem(
            id = "caught_by_teacher",
            title = "Teacher ne pakad liya",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "👀",
            vibeHint = "Last bench pe phone ya baatein karte hue ranga haath",
            keywords = listOf("teacher", "sir", "maam", "caught", "class", "bench")
        ),
        SituationItem(
            id = "late_to_class",
            title = "Class mein late pahucha",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "⏰",
            vibeHint = "9 baje ki class mein 9:25 pe heroic entry",
            keywords = listOf("late", "class", "morning", "entry", "time")
        ),
        SituationItem(
            id = "low_attendance",
            title = "Attendance kam hai",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "📊",
            vibeHint = "75% chahiye thi, apni 42% pe latki hai",
            keywords = listOf("attendance", "75", "college", "detain", "proxy")
        ),
        SituationItem(
            id = "forgot_assignment",
            title = "Assignment bhool gaya",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "📎",
            vibeHint = "Submission day pe haath mein sirf confidence hai",
            keywords = listOf("assignment", "project", "submission", "file", "forgot")
        ),
        SituationItem(
            id = "blank_in_exam",
            title = "Exam mein blank ho gaya",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "🫠",
            vibeHint = "Raat ko sab yaad tha, paper dekhte hi RAM clear",
            keywords = listOf("exam", "blank", "hall", "question", "paper")
        ),
        SituationItem(
            id = "no_mood_school",
            title = "School/college jaane ka mood nahi",
            category = SituationCategory.STUDENT_LIFE,
            emoji = "🛏️",
            vibeHint = "Chadar ne pakad rakha hai aur neend chhod nahi rahi",
            keywords = listOf("school", "college", "chutti", "leave", "mood", "sleep")
        ),

        // Desi Parents
        SituationItem(
            id = "late_home",
            title = "Ghar late aaya",
            category = SituationCategory.DESI_PARENTS,
            emoji = "🌙",
            vibeHint = "8 baje bolke 10:45 pe darwaza khatkhataya",
            keywords = listOf("ghar", "late", "home", "night", "curfew")
        ),
        SituationItem(
            id = "too_much_phone",
            title = "Phone zyada use kar raha tha",
            category = SituationCategory.DESI_PARENTS,
            emoji = "📱",
            vibeHint = "Mummy ka iconic dialogue: 'Aankhein phoot jayengi!'",
            keywords = listOf("phone", "mobile", "screen", "reels", "gaming")
        ),
        SituationItem(
            id = "need_money",
            title = "Paise maangne hain",
            category = SituationCategory.DESI_PARENTS,
            emoji = "💸",
            vibeHint = "Mahine ke beech mein pocket money khatam",
            keywords = listOf("paise", "money", "upi", "pocket", "cash")
        ),
        SituationItem(
            id = "messy_room",
            title = "Room saaf nahi kiya",
            category = SituationCategory.DESI_PARENTS,
            emoji = "🧦",
            vibeHint = "Chair pe kapdon ka Himalaya ban chuka hai",
            keywords = listOf("room", "clean", "messy", "kapde", "saaf")
        ),
        SituationItem(
            id = "forgot_mummy_chore",
            title = "Mummy ne kaam diya tha, bhool gaya",
            category = SituationCategory.DESI_PARENTS,
            emoji = "🍅",
            vibeHint = "Dhaniya-matar ya doodh laana tha, game mein kho gaya",
            keywords = listOf("mummy", "kaam", "dhaniya", "sabzi", "bhool", "chore")
        ),
        SituationItem(
            id = "papa_interrogation",
            title = "Papa ke sawaal ka jawab dena hai",
            category = SituationCategory.DESI_PARENTS,
            emoji = "🧐",
            vibeHint = "Living room mein CBI level interrogation chal rahi hai",
            keywords = listOf("papa", "sawaal", "question", "future", "career")
        ),
        SituationItem(
            id = "broke_something",
            title = "Koi cheez tod di",
            category = SituationCategory.DESI_PARENTS,
            emoji = "💥",
            vibeHint = "Mummy ka favourite glass/remote haath se phisal gaya",
            keywords = listOf("tod", "broke", "glass", "remote", "cup")
        ),
        SituationItem(
            id = "explain_result",
            title = "Result explain karna hai",
            category = SituationCategory.DESI_PARENTS,
            emoji = "📄",
            vibeHint = "Sharma ji ke bete ke 98% aa gaye aur apna PDF ready hai",
            keywords = listOf("result", "report", "card", "sharma", "percentage")
        ),

        // Friends & Daily Life
        SituationItem(
            id = "missed_friend_call",
            title = "Friend ka call miss kar diya",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "📞",
            vibeHint = "14 missed calls aur 6 angry voice notes pade hain",
            keywords = listOf("call", "missed", "friend", "phone", "dost")
        ),
        SituationItem(
            id = "forgot_birthday",
            title = "Birthday bhool gaya",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "🎂",
            vibeHint = "Raat 12 baje story lagani thi, ab dopahar ke 3 baj rahe",
            keywords = listOf("birthday", "wish", "cake", "party", "bhool")
        ),
        SituationItem(
            id = "cancel_plan",
            title = "Plan cancel karna hai",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "🛋️",
            vibeHint = "Haan bol diya tha, ab ghar se nikalne ka bilkul mann nahi",
            keywords = listOf("plan", "cancel", "outing", "hangout", "goa")
        ),
        SituationItem(
            id = "late_reply",
            title = "Reply late kiya",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "💬",
            vibeHint = "3 din baad 'Arre just dekha bro' bhejna hai",
            keywords = listOf("reply", "text", "message", "seen", "whatsapp")
        ),
        SituationItem(
            id = "skip_event",
            title = "Kisi event mein nahi jaana",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "🚪",
            vibeHint = "Shaadi, relative function ya boring party dodge karni hai",
            keywords = listOf("event", "party", "shaadi", "function", "rishtedar")
        ),
        SituationItem(
            id = "udhaar_yaad",
            title = "Kisi ka udhaar ya favour yaad aa gaya",
            category = SituationCategory.FRIENDS_DAILY,
            emoji = "🤝",
            vibeHint = "Dost ne 'Bhai woh 500 rupaye...' wala message bhej diya",
            keywords = listOf("udhaar", "paise", "favour", "loan", "wapas")
        )
    )
}
