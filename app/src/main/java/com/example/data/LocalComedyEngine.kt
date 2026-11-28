package com.example.data

import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import java.util.UUID

/**
 * Offline / Local Comedy Engine used ONLY when AI is unavailable or user explicitly switches
 * to Offline Mode. Uses dynamic situation keyword extraction, story templates, personality
 * voices, drama escalations, language renderers, and session anti-repetition tracking.
 * Always marks generated cards with `isAiGenerated = false` for full transparency.
 */
class LocalComedyEngine {

    private val usedTemplateKeys = mutableSetOf<String>()

    fun generateLocalExcuses(
        situation: String,
        dramaLevel: DramaLevel,
        personality: BahanaPersonality,
        language: BahanaLanguage,
        isHonestMode: Boolean,
        count: Int = 5
    ): List<ExcuseCardData> {
        val subject = extractSubject(situation)
        val audience = detectAudience(situation, language)
        val concrete = BahanaPersonality.concretePersonalities()

        if (isHonestMode) {
            return buildHonestResponses(
                situation = situation,
                subject = subject,
                audience = audience,
                dramaLevel = dramaLevel,
                personality = personality,
                language = language,
                count = count
            )
        }

        val templates = getExcuseTemplates(
            situation = situation,
            subject = subject,
            audience = audience,
            dramaLevel = dramaLevel,
            language = language
        )

        val fresh = templates.filter { !usedTemplateKeys.contains("${language.id}:${dramaLevel.id}:${it.key}") }
            .ifEmpty {
                usedTemplateKeys.clear()
                templates
            }
            .shuffled()
            .take(count)

        fresh.forEach { usedTemplateKeys.add("${language.id}:${dramaLevel.id}:${it.key}") }

        return fresh.mapIndexed { index, tpl ->
            val cardPersonality = if (personality == BahanaPersonality.RANDOM) {
                concrete[(index + tpl.preferredPersonality.ordinal) % concrete.size]
            } else {
                personality
            }
            val styledBody = applyPersonalityFlavor(
                base = tpl.body,
                personality = cardPersonality,
                language = language,
                dramaLevel = dramaLevel
            )
            ExcuseCardData(
                id = UUID.randomUUID().toString(),
                title = tpl.title,
                excuseText = styledBody,
                comedyMechanism = tpl.mechanism,
                situationTitle = situation,
                dramaLevel = dramaLevel,
                personality = cardPersonality,
                language = language,
                isHonestMode = false,
                isAiGenerated = false
            )
        }
    }

    private data class LocalTemplate(
        val key: String,
        val title: String,
        val body: String,
        val mechanism: String,
        val preferredPersonality: BahanaPersonality
    )

    private fun extractSubject(situation: String): String {
        val cleaned = situation.trim().trimEnd('.', '!', '?')
        return if (cleaned.length > 68) cleaned.take(65) + "..." else cleaned
    }

    private fun detectAudience(situation: String, language: BahanaLanguage): String {
        val lower = situation.lowercase()
        return when {
            lower.contains("mummy") || lower.contains("mom") || lower.contains("maa") ->
                if (language == BahanaLanguage.HINDI) "मम्मी" else if (language == BahanaLanguage.ENGLISH) "Mom" else "Mummy"
            lower.contains("papa") || lower.contains("dad") || lower.contains("paise") ->
                if (language == BahanaLanguage.HINDI) "पापा" else if (language == BahanaLanguage.ENGLISH) "Dad" else "Papa"
            lower.contains("teacher") || lower.contains("class") || lower.contains("test") ||
                lower.contains("exam") || lower.contains("homework") || lower.contains("assignment") ||
                lower.contains("attendance") || lower.contains("school") || lower.contains("college") ->
                if (language == BahanaLanguage.HINDI) "सर" else if (language == BahanaLanguage.ENGLISH) "Sir" else "Sir"
            lower.contains("friend") || lower.contains("birthday") || lower.contains("reply") ||
                lower.contains("call") || lower.contains("plan") || lower.contains("udhaar") ->
                if (language == BahanaLanguage.HINDI) "भाई" else if (language == BahanaLanguage.ENGLISH) "Bro" else "Bro"
            else ->
                if (language == BahanaLanguage.HINDI) "सुनो जी" else if (language == BahanaLanguage.ENGLISH) "Listen" else "Dekho"
        }
    }

    private fun getExcuseTemplates(
        situation: String,
        subject: String,
        audience: String,
        dramaLevel: DramaLevel,
        language: BahanaLanguage
    ): List<LocalTemplate> {
        return when (language) {
            BahanaLanguage.HINGLISH -> buildHinglishTemplates(situation, subject, audience, dramaLevel)
            BahanaLanguage.HINDI -> buildHindiTemplates(situation, subject, audience, dramaLevel)
            BahanaLanguage.ENGLISH -> buildEnglishTemplates(situation, subject, audience, dramaLevel)
        }
    }

    private fun buildHinglishTemplates(
        situation: String,
        subject: String,
        audience: String,
        dramaLevel: DramaLevel
    ): List<LocalTemplate> {
        return when (dramaLevel) {
            DramaLevel.SAFE -> listOf(
                LocalTemplate(
                    "safe_beta_test",
                    "Focus Mode Beta Test",
                    "$audience, '$subject' waali situation meri taraf se nahi, mere brain ke Focus Mode update ki wajah se hui. Main actually zyada productive banne ki practice kar raha tha aur thoda over-achieve kar gaya!",
                    "Mock-Serious Productivity",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "safe_object_betrayal",
                    "Ghadi Ka Dhokha",
                    "$audience, main bilkul ready tha '$subject' handle karne ke liye, bas meri ghadi aur calendar aapasi misunderstanding mein 40 minute peeche chal rahe the. Dono ko warning de di hai, ab nahi hoga!",
                    "Object Personification",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "safe_neighbour_help",
                    "Desi Padosi Rescue",
                    "$audience, '$subject' se pehle pados waale uncle ke scooter ki chaabi aur chai dono girne waale the — insaniyat bachane ke chakkar mein mera poora schedule hil gaya!",
                    "Good Samaritan Twist",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "safe_reverse_uno",
                    "Patience Test Strategy",
                    "$audience, '$subject' dekh ke ghabrao mat — yeh actually ek surprise patience test tha. Aapne jis shanti se react kiya, usme aap 10/10 pass ho gaye!",
                    "Reverse Logic Uno",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "safe_memory_cache",
                    "Brain RAM Full Error",
                    "$audience, mera dimaag kal raat se itna saara kaam aur '$subject' ek saath load kar raha tha ki subah 'Cache Clear' karte waqt yeh file temporarily minimize ho gayi. Ab restore ho chuki hai!",
                    "Tech Metaphor Comedy",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "safe_cricket_replay",
                    "Last Ball Misjudgment",
                    "$audience, '$subject' bilkul last ball yorker jaisa tha — maine shot sahi timing se khela tha, bas pitch thodi slow nikli. Agli ball pe seedha sixer pakka!",
                    "Cricket Metaphor",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "safe_chai_pause",
                    "Chai Priority Protocol",
                    "$audience, '$subject' hone se theek 5 minute pehle chai thandi ho rahi thi, aur aap hi kehte ho thandi cheez nahi peeni chahiye. Sanskaar follow karne mein thoda delay ho gaya!",
                    "Desi Logic",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                )
            )

            DramaLevel.DRAMATIC -> listOf(
                LocalTemplate(
                    "dram_bollywood_rain",
                    "Climax Scene Entry",
                    "$audience, kasam se '$subject' meri galti nahi thi — jaise hi main kaam karne baitha, achanak background mein sad violins bajne lage aur meri himmat slow-motion mein bhaag gayi!",
                    "Bollywood Narration",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "dram_courtroom",
                    "Taareekh Pe Taareekh",
                    "My Lord $audience! '$subject' ke peeche ek gehri sazish hai. Circumstantial evidence saaf dikhata hai ki waqt aur kismat dono ne milke mere khilaaf stay order lagaya tha!",
                    "Courtroom Drama",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "dram_board_meeting",
                    "Comeback Board Meeting",
                    "$audience, '$subject' ko failure mat samjho — yeh Q3 ka bold strategic pivot hai! Meri inner board meeting mein comeback blueprint approve ho chuka hai, agle hafte IPO level result aayega!",
                    "Corporate Pivot",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "dram_drs_review",
                    "Third Umpire Confusion",
                    "$audience, '$subject' ke mamle mein main clean out nahi hoon! Ultra-edge mein dikh raha hai ki kismat ka bat ball se touch hi nahi hua — main abhi DRS review maang raha hoon!",
                    "Cricket DRS",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "dram_shayar",
                    "Mohabbat Aur Majboori",
                    "$audience, arz hai: 'Irada toh pakka tha har baar ki tarah, par '$subject' ne saath chhod diya yaar ki tarah.' Dil saaf tha, bas kismat ki battery 1% pe thi!",
                    "Shayari Tragedy",
                    BahanaPersonality.SHAYAR_MODE
                ),
                LocalTemplate(
                    "dram_villain",
                    "Secret Sabotage Plot",
                    "$audience, ha-ha-ha... aapko lagta hai '$subject' aise hi ho gaya? Nahi! Mere sabse bade rival 'Aalas-Man' ne meri willpower hack karne ki koshish ki thi, par main bach ke laut aaya!",
                    "Cartoon Villain",
                    BahanaPersonality.CARTOON_VILLAIN
                ),
                LocalTemplate(
                    "dram_emotional_object",
                    "Kitabon Ka Roothna",
                    "$audience, '$subject' ki asli wajah sunoge toh aankhon mein aansu aa jayenge — meri cheezein aaj subah mujhse rooth ke baith gayin. Unhe manane mein poora din nikal gaya!",
                    "Object Personification",
                    BahanaPersonality.INNOCENT_STUDENT
                )
            )

            DramaLevel.MAHA_DRAMA -> listOf(
                LocalTemplate(
                    "maha_multiverse",
                    "Wrong Universe Activated",
                    "$audience, suniye! Parallel Universe #404 mein maine '$subject' bilkul perfection ke saath solve kar diya tha — unfortunately, subah brush karte waqt ek cosmic glitch se main galat timeline mein teleport ho gaya!",
                    "Multiverse Glitch",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "maha_committee",
                    "Rashtriya Bahana Aayog",
                    "$audience, '$subject' par abhi comment mat kijiye! Rashtriya Time-Pass aur Kismat Sudhar Committee ki emergency meeting baithi hai; 32-page investigation report Monday ko pesh ki jayegi!",
                    "Absurd Bureaucracy",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "maha_gravity",
                    "Zero Gravity Incident",
                    "$audience, NASA se confirm call aaya hai ki aaj subah mere kamre ke exact 2-meter radius mein gravitational attraction zero ho gaya tha! Isliye '$subject' aur meri willpower aapas mein connect hi nahi ho paaye!",
                    "Fake Space Science",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "maha_baba_planet",
                    "Shani-Mangal Wi-Fi Clash",
                    "Balak $audience! '$subject' koi aam ghatna nahi — aaj Mars aur mere neend ke stars ek hi WhatsApp group mein lad rahe the. Jab tak cosmic peace treaty sign nahi hoti, yeh moh-maya chalti rahegi!",
                    "Cosmic Philosophy",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                ),
                LocalTemplate(
                    "maha_alien_audit",
                    "UFO Quality Inspection",
                    "$audience, main sach bolun toh '$subject' waale kaam ko ek UFO audit team inspection ke liye le gayi thi! Unhone bola 'Bhai tumhara struggle toh intergalactic museum mein rakhne layak hai!'",
                    "Sci-Fi Absurdity",
                    BahanaPersonality.CARTOON_VILLAIN
                ),
                LocalTemplate(
                    "maha_bollywood_climax",
                    "3-Hour Interval Twist",
                    "$audience, picture abhi baaki hai! '$subject' toh sirf interval block tha — asli hero entry second half mein hogi jab helicopter se background music ke saath main sab theek karunga!",
                    "Maha Bollywood Climax",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "maha_chai_economy",
                    "Global Chai Reserve Crisis",
                    "$audience, '$subject' seedha global chai supply chain se juda hai! Subah adrak kam milne ki wajah se mere neurons ne union strike declare kar di — abhi urgent adrak-chai bonus pass kiya hai!",
                    "Absurd Economics",
                    BahanaPersonality.OVERCONFIDENT_CEO
                )
            )
        }
    }

    private fun buildHindiTemplates(
        situation: String,
        subject: String,
        audience: String,
        dramaLevel: DramaLevel
    ): List<LocalTemplate> {
        return when (dramaLevel) {
            DramaLevel.SAFE -> listOf(
                LocalTemplate(
                    "hi_safe_1",
                    "दिमाग़ का रिफ्रेश मोड",
                    "$audience, '$subject' वाली बात मेरी लापरवाही नहीं थी — सुबह से मेरा दिमाग़ बैकग्राउंड अपडेट कर रहा था। अब सिस्टम 100% रीस्टार्ट हो चुका है, तुरंत संभाल लेता हूँ!",
                    "Tech Metaphor",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "hi_safe_2",
                    "घड़ी की सदी पुरानी साज़िश",
                    "$audience, मैं पूरी तैयारी से था, बस मेरी घड़ी और कैलेंडर के बीच आज आपसी मतभेद हो गया। घड़ी ने धोखा दे दिया और '$subject' वाला कांड हो गया!",
                    "Object Personification",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "hi_safe_3",
                    "पड़ोसी बचाओ अभियान",
                    "$audience, '$subject' से ठीक पहले पड़ोस के अंकल की चाय और अख़बार बचाने के चक्कर में मेरा पूरा टाइमटेबल हिल गया। इंसानियत के नाते इतना तो बनता था!",
                    "Good Samaritan Twist",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "hi_safe_4",
                    "सब्र की परीक्षा",
                    "$audience, '$subject' को मुसीबत मत समझिए — यह तो आपके धैर्य का सरप्राइज़ टेस्ट था। और आपने बिना गुस्सा किए 10 में से 10 नंबर जीत लिए हैं!",
                    "Reverse Logic",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "hi_safe_5",
                    "चाय प्रोटोकॉल की देरी",
                    "$audience, '$subject' करने ही वाला था कि अदरक वाली चाय ठंडी होने लगी। बड़े-बुज़ुर्गों ने कहा है चाय का अपमान नहीं करना चाहिए, बस इसी संस्कार में थोड़ी देरी हो गई!",
                    "Desi Humour",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                )
            )

            DramaLevel.DRAMATIC -> listOf(
                LocalTemplate(
                    "hi_dram_1",
                    "अदालत में किस्मत का केस",
                    "माय लॉर्ड $audience! '$subject' में मेरा कोई कसूर नहीं — गवाहों और घड़ियों के बयान साफ़ बताते हैं कि समय ने मेरे ख़िलाफ़ स्टे ऑर्डर लगा रखा था!",
                    "Courtroom Drama",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "hi_dram_2",
                    "स्लो-मोशन क्लाइमेक्स",
                    "$audience, जैसे ही मैं '$subject' संभालने चला, आसमान में बिजली चमकी, बैकग्राउंड में वायलिन बजा और मेरी हिम्मत स्लो-मोशन में दरवाज़े से बाहर चली गई!",
                    "Bollywood Climax",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "hi_dram_3",
                    "थर्ड अंपायर से अपील",
                    "$audience, '$subject' के मामले में मैं आउट नहीं हूँ! रीप्ले में साफ़ दिख रहा है कि मेरी कोशिश और नतीजे के बीच हवा का दबाव आ गया था — डीआरएस लिया जाए!",
                    "Cricket DRS",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "hi_dram_4",
                    "शायर की मजबूरी",
                    "$audience, अर्ज़ किया है: 'इरादा तो नेक था हर बार की तरह, मगर $subject ने धोखा दे दिया यार की तरह!' नीयत साफ़ थी, बस किस्मत की बैटरी लो थी।",
                    "Shayari Twist",
                    BahanaPersonality.SHAYAR_MODE
                ),
                LocalTemplate(
                    "hi_dram_5",
                    "कंपनी की बोर्ड मीटिंग",
                    "$audience, '$subject' को ग़लती मत मानिए, यह मेरी लाइफ का बड़ा स्ट्रैटेजिक पिवट है! अंदरूनी बोर्ड मीटिंग में कमबैक प्लान पास हो चुका है, अगली तिमाही में रिकॉर्ड बनेगा!",
                    "Corporate Pivot",
                    BahanaPersonality.OVERCONFIDENT_CEO
                )
            )

            DramaLevel.MAHA_DRAMA -> listOf(
                LocalTemplate(
                    "hi_maha_1",
                    "गलत ब्रह्मांड में एंट्री",
                    "$audience, दूसरे यूनिवर्स में मैंने '$subject' को शत-प्रतिशत परफेक्शन से पूरा कर लिया था! बस सुबह मंजन करते समय कॉस्मिक ग्लिच हुआ और मैं इस टाइमलाइन में आ गिरा!",
                    "Multiverse Glitch",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "hi_maha_2",
                    "राष्ट्रीय बहाना आयोग जांच",
                    "$audience, '$subject' पर अभी कोई फैसला मत सुनाइए! राष्ट्रीय समय-एवं-किस्मत जांच समिति की आपात बैठक चल रही है, 40 पन्नों की रिपोर्ट सोमवार को आएगी!",
                    "Absurd Bureaucracy",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "hi_maha_3",
                    "कमरे में शून्य गुरुत्वाकर्षण",
                    "$audience, इसरो और नासा दोनों ने पुष्टि की है कि आज सुबह मेरे कमरे में ग्रेविटी ज़ीरो हो गई थी! इसी वजह से मैं और '$subject' आपस में जुड़ ही नहीं पाए!",
                    "Fake Space Theory",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "hi_maha_4",
                    "शनि-मंगल व्हाट्सऐप विवाद",
                    "वत्स $audience! '$subject' कोई साधारण घटना नहीं — आज मंगल और मेरी नींद के ग्रह आपस में चैट पर लड़ रहे थे। जब तक ब्रह्मांड में शांति नहीं होती, सब मोह-माया है!",
                    "Cosmic Baba",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                ),
                LocalTemplate(
                    "hi_maha_5",
                    "सुपरविलेन का सीक्रेट प्लान",
                    "$audience, हा-हा-हा! आपको लगता है '$subject' ऐसे ही हो गया? बिल्कुल नहीं — मेरे दुश्मन 'आलस सम्राट' ने मेरी ऊर्जा चुरा ली थी, अब मैं हीरो की तरह लौट आया हूँ!",
                    "Villain Plot",
                    BahanaPersonality.CARTOON_VILLAIN
                )
            )
        }
    }

    private fun buildEnglishTemplates(
        situation: String,
        subject: String,
        audience: String,
        dramaLevel: DramaLevel
    ): List<LocalTemplate> {
        return when (dramaLevel) {
            DramaLevel.SAFE -> listOf(
                LocalTemplate(
                    "en_safe_1",
                    "Brain Background Reboot",
                    "$audience, regarding '$subject' — my brain wasn't ignoring it, it was installing mandatory overnight updates without asking for permission. Reboot is complete now, on it immediately!",
                    "Tech Metaphor",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "en_safe_2",
                    "The Neighbor Rescue Delay",
                    "$audience, I was completely on track for '$subject', until an uncle outside needed urgent help rescuing his runaway scooter and newspaper. Good karma delayed my timetable!",
                    "Good Samaritan Twist",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "en_safe_3",
                    "The Chai Protocol",
                    "$audience, five minutes before handling '$subject', a freshly poured cup of ginger chai was getting cold. You know wasting hot chai is basically illegal in this house!",
                    "Desi Household Logic",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                ),
                LocalTemplate(
                    "en_safe_4",
                    "Surprise Patience Audit",
                    "$audience, don't panic about '$subject' — this was actually an unannounced patience test, and the calm way you're reading this means you just scored 10/10!",
                    "Reverse Logic",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "en_safe_5",
                    "Last-Over Pitch Conditions",
                    "$audience, '$subject' was a classic unpredictable yorker! My intentions had a 180 strike rate, only the timing got caught at the boundary. Next over, straight six!",
                    "Cricket Commentary",
                    BahanaPersonality.CRICKET_COMMENTATOR
                )
            )

            DramaLevel.DRAMATIC -> listOf(
                LocalTemplate(
                    "en_dram_1",
                    "Courtroom Stay Order",
                    "My Lord $audience! Regarding '$subject', the defense submits that fate and my wristwatch conspired in broad daylight. I demand a fair retrial after one glass of water!",
                    "Courtroom Argument",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "en_dram_2",
                    "Q3 Comeback Pivot",
                    "$audience, '$subject' is not a setback — it is a high-conviction strategic pivot! My internal board just approved a turnaround roadmap, and next week's metrics will shock Sharma ji!",
                    "Startup CEO Spin",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "en_dram_3",
                    "Third Umpire DRS Call",
                    "$audience, I am officially challenging '$subject' with a DRS review! UltraEdge clearly proves my willpower was nowhere near the boundary line when disaster struck!",
                    "Cricket DRS",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "en_dram_4",
                    "Dramatic Monsoon Entry",
                    "$audience, the moment I stepped up to fix '$subject', dramatic violins started playing in the corridor and my motivation walked away in slow motion!",
                    "Bollywood Narration",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "en_dram_5",
                    "Poetic Plot Twist",
                    "$audience, as the poets say: 'My intentions burned bright like Diwali lights, yet $subject vanished into Monday nights.' Pure heart, tragic timing!",
                    "Shayari Couple",
                    BahanaPersonality.SHAYAR_MODE
                )
            )

            DramaLevel.MAHA_DRAMA -> listOf(
                LocalTemplate(
                    "en_maha_1",
                    "Multiverse Branch Error",
                    "$audience, in Universe #402 I nailed '$subject' with standing ovation! Sadly, a quantum hiccup while sipping chai dropped me into this exact chaotic timeline!",
                    "Multiverse Theory",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "en_maha_2",
                    "National Excuse Commission",
                    "$audience, please hold all judgment on '$subject'! The Ministry of Unfinished Tasks has formed a 14-member committee, and our 60-page whitepaper drops next Friday!",
                    "Absurd Bureaucracy",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "en_maha_3",
                    "Localized Zero Gravity",
                    "$audience, NASA telemetry confirms a freak zero-gravity pocket formed around my desk this morning! That is scientifically why '$subject' and my focus couldn't bond!",
                    "Fake Physics",
                    BahanaPersonality.NASA_SCIENTIST
                ),
                LocalTemplate(
                    "en_maha_4",
                    "Planetary WhatsApp Dispute",
                    "Dear mortal $audience! '$subject' is no coincidence — Mars and my sleep cycle are currently arguing in a cosmic group chat. Until Saturn leaves the group, surrender to destiny!",
                    "Cosmic Baba",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                ),
                LocalTemplate(
                    "en_maha_5",
                    "Supervillain Sabotage",
                    "$audience, muahaha! You think '$subject' happened naturally? No! My arch-nemesis 'Procrastination-Man' hijacked my schedule, and I barely escaped to deliver this message!",
                    "Cartoon Villain",
                    BahanaPersonality.CARTOON_VILLAIN
                )
            )
        }
    }

    private fun applyPersonalityFlavor(
        base: String,
        personality: BahanaPersonality,
        language: BahanaLanguage,
        dramaLevel: DramaLevel
    ): String {
        val tag = when (personality) {
            BahanaPersonality.INNOCENT_STUDENT ->
                if (language == BahanaLanguage.HINDI) " सच में, कसम से!" else if (language == BahanaLanguage.ENGLISH) " Honestly, pinky promise!" else " Sacchi mein, pinki promise!"
            BahanaPersonality.BOLLYWOOD_HERO ->
                if (language == BahanaLanguage.HINDI) " पिक्चर अभी बाकी है!" else if (language == BahanaLanguage.ENGLISH) " Picture abhi baaki hai!" else " Picture abhi baaki hai mere dost!"
            BahanaPersonality.DESI_LAWYER ->
                if (language == BahanaLanguage.HINDI) " दलील नोट की जाए!" else if (language == BahanaLanguage.ENGLISH) " Case adjourned, Your Honour!" else " Objection sustained, case closed!"
            BahanaPersonality.OVERCONFIDENT_CEO ->
                if (language == BahanaLanguage.HINDI) " अगली मीटिंग में स्लाइड डेक दिखाता हूँ।" else if (language == BahanaLanguage.ENGLISH) " Let's circle back in Q4!" else " Deck ready hai, Q4 mein phodenge!"
            BahanaPersonality.PHILOSOPHICAL_BABA ->
                if (language == BahanaLanguage.HINDI) " सब मोह-माया है, शांत हो जाओ।" else if (language == BahanaLanguage.ENGLISH) " Inner peace first, panic later." else " Sab moh-maya hai, deep breath lo!"
            BahanaPersonality.CARTOON_VILLAIN ->
                if (language == BahanaLanguage.HINDI) " हा-हा-हा, मास्टरप्लान जारी है!" else if (language == BahanaLanguage.ENGLISH) " Muahaha, Phase 2 begins!" else " Muahaha, Phase 2 abhi baaki hai!"
            BahanaPersonality.CRICKET_COMMENTATOR ->
                if (language == BahanaLanguage.HINDI) " क्या शानदार बचाव, दर्शक हैरान!" else if (language == BahanaLanguage.ENGLISH) " What a comeback delivery!" else " Kya comeback shot maara hai!"
            BahanaPersonality.NASA_SCIENTIST ->
                if (language == BahanaLanguage.HINDI) " वैज्ञानिक आंकड़े यही कहते हैं।" else if (language == BahanaLanguage.ENGLISH) " Peer-reviewed by my room fan." else " Science ne bhi haath khade kar diye!"
            BahanaPersonality.SHAYAR_MODE ->
                if (language == BahanaLanguage.HINDI) " वाह-वाह, क्या दास्तान है!" else if (language == BahanaLanguage.ENGLISH) " Wah wah, what tragedy!" else " Wah-wah, taaliyan bajti rehni chahiye!"
            BahanaPersonality.RANDOM -> ""
        }
        return if (dramaLevel == DramaLevel.SAFE && base.endsWith("!")) base else "$base$tag"
    }

    private fun buildHonestResponses(
        situation: String,
        subject: String,
        audience: String,
        dramaLevel: DramaLevel,
        personality: BahanaPersonality,
        language: BahanaLanguage,
        count: Int
    ): List<ExcuseCardData> {
        val concrete = BahanaPersonality.concretePersonalities()
        val list = when (language) {
            BahanaLanguage.HINGLISH -> listOf(
                LocalTemplate(
                    "hon_hi_1",
                    "Seedhi Baat No Bakwas",
                    "$audience, sach bataun toh '$subject' meri hi galti hai. Mera brain aaj background apps close kar raha tha aur main confuse ho gaya. Koi bahana nahi — abhi theek kar deta hoon!",
                    "Respectful Honesty",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "hon_hi_2",
                    "100% Dil Se Confession",
                    "$audience, main koi filmy kahani bana sakta tha, par '$subject' ka seedha sach yeh hai ki main lazy ho gaya tha. Sorry yaar — abhi action mode on kar raha hoon!",
                    "Self-Aware Comedy",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "hon_hi_3",
                    "CEO Accountability Report",
                    "$audience, transparency report: '$subject' mein meri execution 0/10 rahi aur overconfidence 10/10. Full responsibility leta hoon — abhi turant fix karke update deta hoon!",
                    "Corporate Honesty",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "hon_hi_4",
                    "No DRS Needed, Clean Bold",
                    "$audience, replay dekhne ki zaroorat nahi — '$subject' pe main seedha clean bold hua hoon! Galti maan li hai, bas ek aur mauka de do comeback ke liye!",
                    "Sportsmanship",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "hon_hi_5",
                    "Shayar Ka Sach",
                    "$audience, sach bolna aasaan nahi par suno: 'Bahane toh hazaar likh sakta tha main aaj, par '$subject' mein galti meri thi — maafi hai sir-taaj!' Abhi sudhaar deta hoon.",
                    "Honest Shayari",
                    BahanaPersonality.SHAYAR_MODE
                )
            )
            BahanaLanguage.HINDI -> listOf(
                LocalTemplate(
                    "hon_dev_1",
                    "सीधी बात, सच्ची माफ़ी",
                    "$audience, सच कहूँ तो '$subject' मेरी ही ग़लती से हुआ। कोई झूठा बहाना नहीं बनाऊँगा — मेरा ध्यान भटक गया था। अभी तुरंत इसे ठीक करता हूँ!",
                    "सच्ची ईमानदारी",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "hon_dev_2",
                    "बिना नाटक वाला सच",
                    "$audience, चाहता तो दस फिल्मी कहानियाँ सुना देता, पर '$subject' का सीधा सच यही है कि मैं आलस कर गया। दिल से सॉरी, अब पूरा फोकस यहीं है!",
                    "आत्म-जागरूक हास्य",
                    BahanaPersonality.BOLLYWOOD_HERO
                ),
                LocalTemplate(
                    "hon_dev_3",
                    "क्लीन बोल्ड स्वीकार",
                    "$audience, इसमें थर्ड अंपायर की ज़रूरत नहीं — '$subject' में मैं साफ़ क्लीन बोल्ड हुआ हूँ। अपनी भूल मानता हूँ, अगली पारी में बेहतर खेलूँगा!",
                    "खेल भावना",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "hon_dev_4",
                    "दिल की सफ़ाई",
                    "$audience, बाक़ी सब मोह-माया है पर '$subject' में चूक मेरी रही। सच बोलकर मन हल्का कर रहा हूँ — कृपया एक मौका और दें!",
                    "विनम्र हास्य",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                ),
                LocalTemplate(
                    "hon_dev_5",
                    "सच्चा शायराना अंदाज़",
                    "$audience, अर्ज़ है: 'चाहता तो सौ बहाने बना देता यार, पर $subject में ग़लती मेरी थी — मान ली इस बार!' अभी सुधार कर रहा हूँ।",
                    "सच्ची शायरी",
                    BahanaPersonality.SHAYAR_MODE
                )
            )
            BahanaLanguage.ENGLISH -> listOf(
                LocalTemplate(
                    "hon_en_1",
                    "Zero Drama Confession",
                    "$audience, honestly? Regarding '$subject', my brain was closing background apps and I simply dropped the ball. No fake excuses — I'm fixing it right now!",
                    "Respectful Honesty",
                    BahanaPersonality.INNOCENT_STUDENT
                ),
                LocalTemplate(
                    "hon_en_2",
                    "Full Accountability Mode",
                    "$audience, I could invent a Bollywood conspiracy about '$subject', but the plain truth is I messed up and procrastinated. Really sorry — jumping on it right away!",
                    "Self-Aware Wit",
                    BahanaPersonality.OVERCONFIDENT_CEO
                ),
                LocalTemplate(
                    "hon_en_3",
                    "Clean Bowled Truth",
                    "$audience, no DRS review needed on '$subject' — I got clean bowled fair and square. Owning the mistake 100%, give me one chance to bounce back!",
                    "Sportsmanship",
                    BahanaPersonality.CRICKET_COMMENTATOR
                ),
                LocalTemplate(
                    "hon_en_4",
                    "Guilty As Charged",
                    "$audience, the defense rests! In the case of '$subject', I am totally guilty of bad time management. No excuses, just sincere apologies and immediate action!",
                    "Courtroom Honesty",
                    BahanaPersonality.DESI_LAWYER
                ),
                LocalTemplate(
                    "hon_en_5",
                    "Mindful Truth Bomb",
                    "$audience, all excuses are temporary, only truth brings peace: I slipped up on '$subject'. Thank you for your patience while I make it right immediately!",
                    "Mindful Humour",
                    BahanaPersonality.PHILOSOPHICAL_BABA
                )
            )
        }

        return list.shuffled().take(count).mapIndexed { index, tpl ->
            val resolvedPersonality = if (personality == BahanaPersonality.RANDOM) {
                concrete[(index + tpl.preferredPersonality.ordinal) % concrete.size]
            } else {
                personality
            }
            ExcuseCardData(
                id = UUID.randomUUID().toString(),
                title = tpl.title,
                excuseText = tpl.body,
                comedyMechanism = tpl.mechanism,
                situationTitle = situation,
                dramaLevel = dramaLevel,
                personality = resolvedPersonality,
                language = language,
                isHonestMode = true,
                isAiGenerated = false
            )
        }
    }
}
