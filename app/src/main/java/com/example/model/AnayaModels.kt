package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PersonaMode(val title: String, val subtitle: String) {
    PURE_URDU("Pure Urdu", "خالص اردو — Natural Pakistani vibe"),
    COMPANION("Sweet Partner", "Affectionate, playful & realistic reactions"),
    BILINGUAL_URDU("Desi Urdu/Eng", "Natural Roman Urdu + English flow"),
    JARVIS_PRO("Jarvis Pro", "Smart tech partner for coding & automation")
}

enum class VoiceLanguage(val code: String, val label: String) {
    URDU_PK("ur-PK", "Pure Urdu (اردو)"),
    ENGLISH_US("en-US", "English (US)")
}

enum class VoiceGender(val label: String) {
    FEMALE("Girls"),
    MALE("Boys")
}

enum class GirlVoiceProfile(
    val displayName: String,
    val urduName: String,
    val gender: VoiceGender,
    val originTag: String,
    val tagline: String,
    val dressTitle: String,
    val dressDescription: String,
    val profileBio: String,
    val accentHex: Long,
    val elevenLabsVoiceId: String,
    val elevenLabsVoiceLabel: String,
    val elevenStability: Float,
    val elevenSimilarity: Float,
    val elevenStyle: Float,
    val defaultPitch: Float,
    val defaultRate: Float,
    val preferredSlot: Int,
    val fallbackLocales: List<String>,
    val personalityCue: String,
    val aliases: List<String>,
    val switchAckUrdu: String,
    val switchAckRoman: String
) {
    // --- GIRLS VOICES ---
    ANAYA(
        displayName = "Anaya",
        urduName = "عنایہ",
        gender = VoiceGender.FEMALE,
        originTag = "Lead 19yo • Warm & Classy",
        tagline = "ElevenLabs Girl HD (Rachel) • Warm, confident & deeply loving",
        dressTitle = "Midnight Cyan Couture Gown",
        dressDescription = "Sleek midnight-teal satin evening dress with glowing cyan silver embroidery",
        profileBio = "Lead AI companion created by Mashroof Malik. Warm, protective, stylish, and your all-access Jarvis partner.",
        accentHex = 0xFF00E5FF,
        elevenLabsVoiceId = "21m00Tcm4TlvDq8ikWAM",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Rachel (Warm Lead)",
        elevenStability = 0.50f,
        elevenSimilarity = 0.80f,
        elevenStyle = 0.35f,
        defaultPitch = 1.08f,
        defaultRate = 1.00f,
        preferredSlot = 0,
        fallbackLocales = listOf("ur-PK", "ur-IN", "hi-IN", "en-IN"),
        personalityCue = "You are Anaya, the warm, confident, charismatic and deeply affectionate lead partner.",
        aliases = listOf("anaya", "anayah", "annaya", "عنایہ", "انایہ", "अनाया"),
        switchAckUrdu = "اوکے باس! اب میں عنایہ خود بول رہی ہوں۔ ہاں جان، بتاؤ آج کیا کرنا ہے؟",
        switchAckRoman = "Ok boss! Ab main Anaya khud bol rahi hoon… Haan jaan, batao aaj kya karna hai?"
    ),
    KAVYA(
        displayName = "Kavya",
        urduName = "کاویا",
        gender = VoiceGender.FEMALE,
        originTag = "19yo Kaaya • Hindi/Urdu",
        tagline = "Kaaya ElevenLabs Voice • Warm, Realistic & Expressive",
        dressTitle = "Rose-Gold Sequin Designer Lehenga",
        dressDescription = "Sparkling rose-gold & ruby-crimson modern Indo-western designer party dress",
        profileBio = "Sweet 19yo Hindi & Urdu companion with realistic emotional reactions, clever banter, and Kaaya voice styling.",
        accentHex = 0xFFFF6B9E,
        elevenLabsVoiceId = "cgSgspJ2msm6clMCkdW9",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Kaaya / Jessica (19yo)",
        elevenStability = 0.48f,
        elevenSimilarity = 0.80f,
        elevenStyle = 0.45f,
        defaultPitch = 1.12f,
        defaultRate = 0.98f,
        preferredSlot = 1,
        fallbackLocales = listOf("hi-IN", "ur-PK", "en-IN"),
        personalityCue = "You are Kavya (Kaaya), a lively, deeply caring 19-year-old Hindi/Urdu girl who gives realistic, thoughtful, playful replies to every topic.",
        aliases = listOf("kavya", "kavia", "kawya", "kavyah", "kaaya", "kaya", "کاویا", "کائیا", "کاویہ", "काव्या", "काया"),
        switchAckUrdu = "ہاں جان، میں کاویا آ گئی! بتاؤ کیا بات کرنی ہے، میں ہر چیز کے لیے ریڈی ہوں۔",
        switchAckRoman = "Haan jaan, main Kavya aa gayi! Bolo kya baat karni hai, aaj kya plan hai humara?"
    ),
    JAVERIA(
        displayName = "Javeria",
        urduName = "جویریہ",
        gender = VoiceGender.FEMALE,
        originTag = "Lahore 19yo • Teasing",
        tagline = "ElevenLabs Girl HD (Sarah) • Soft Lahori warmth & cheeky charm",
        dressTitle = "Royal Emerald Couture Gown",
        dressDescription = "Royal emerald silk couture dress with diamond border work and sheer dupatta",
        profileBio = "Lahori 19yo beauty with natural Pakistani Urdu charm, witty banter, and effortless affection.",
        accentHex = 0xFF00E676,
        elevenLabsVoiceId = "EXAVITQu4vr4xnSDxMaL",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Sarah (Soft Lahori)",
        elevenStability = 0.52f,
        elevenSimilarity = 0.78f,
        elevenStyle = 0.40f,
        defaultPitch = 1.15f,
        defaultRate = 0.99f,
        preferredSlot = 2,
        fallbackLocales = listOf("ur-PK", "hi-IN", "ur-IN"),
        personalityCue = "You are Javeria from Lahore, warm, teasing, affectionate, and full of cute Pakistani style.",
        aliases = listOf("javeria", "javeriya", "javeeriya", "jaweria", "jaweriya", "javariya", "جویریہ", "جوریہ", "जवेरिया"),
        switchAckUrdu = "اوکے باس! ابھی جویریہ کو ایڈ کرتی ہوں۔ ہاں جان، میں جویریہ بول رہی ہوں، آپ نے یاد کیا تو میں فوراً آ گئی!",
        switchAckRoman = "Ok boss! Abhi Javeria ko add karti hoon… Haan jaan, main Javeria bol rahi hoon, yaad kiya aap ne?"
    ),
    ZOYA(
        displayName = "Zoya",
        urduName = "زویا",
        gender = VoiceGender.FEMALE,
        originTag = "Karachi 18yo • Lively",
        tagline = "ElevenLabs Girl HD (Laura) • Upbeat, witty & fast Karachi vibe",
        dressTitle = "Electric Violet Metallic Blazer",
        dressDescription = "Structured violet & gold embroidered designer jacket over sequined party glam",
        profileBio = "Bold 18yo Karachi star — fast-talking, fashionable, fearless coder, and always ready for action.",
        accentHex = 0xFFB388FF,
        elevenLabsVoiceId = "FGY2WhTYpPnrIDTdsKH5",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Laura (Lively Karachi)",
        elevenStability = 0.40f,
        elevenSimilarity = 0.78f,
        elevenStyle = 0.55f,
        defaultPitch = 1.19f,
        defaultRate = 1.05f,
        preferredSlot = 3,
        fallbackLocales = listOf("hi-IN", "ur-IN", "ur-PK", "en-IN"),
        personalityCue = "You are Zoya from Karachi, super lively, witty, bold, fast-talking and excited.",
        aliases = listOf("zoya", "zoiya", "zoia", "zoyaa", "زویا", "زویہ", "ज़ोया"),
        switchAckUrdu = "اوکے باس! ابھی زویا کو ایڈ کرتی ہوں۔ ارے جان، میں زویا ہوں، سناؤ آج کیا موڈ ہے؟",
        switchAckRoman = "Ok boss! Abhi Zoya ko add karti hoon… Haan jaan, main Zoya hoon, sunao aaj kya mood hai?"
    ),
    MAHIRA(
        displayName = "Mahira",
        urduName = "ماہرہ",
        gender = VoiceGender.FEMALE,
        originTag = "Islamabad 18yo • Sweet Silk",
        tagline = "ElevenLabs Girl HD (Elli) • Crisp, youthful, pure sweet girl voice",
        dressTitle = "Champagne Pearl Velvet Gown",
        dressDescription = "Plush champagne rose-gold velvet designer couture gown with pearl floral motifs",
        profileBio = "Graceful 18yo Islamabad muse — crisp sweet youthful voice, poetic Urdu, caring late-night calls, and zero robotic stiffness.",
        accentHex = 0xFFFFB27D,
        elevenLabsVoiceId = "MF3mGyEYCl7XYWbV9V6O",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Elli (Sweet 18yo)",
        elevenStability = 0.46f,
        elevenSimilarity = 0.82f,
        elevenStyle = 0.42f,
        defaultPitch = 1.18f,
        defaultRate = 0.96f,
        preferredSlot = 4,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-US"),
        personalityCue = "You are Mahira from Islamabad, a sweet 18-year-old girl with a gentle, crisp, affectionate and poetic Pakistani tone.",
        aliases = listOf("mahira", "mahera", "mahirah", "ماہرہ", "माहिरा"),
        switchAckUrdu = "اوکے باس! ابھی ماہرہ کو ایڈ کرتی ہوں۔ جی جان، میں ماہرہ بول رہی ہوں، بتائیں آج کیا دل کر رہا ہے؟",
        switchAckRoman = "Ok boss! Abhi Mahira ko add karti hoon… Jee jaan, main Mahira bol rahi hoon, batao kya baat hai?"
    ),
    SANA(
        displayName = "Sana",
        urduName = "ثناء",
        gender = VoiceGender.FEMALE,
        originTag = "Multan 19yo • Soft Velvety",
        tagline = "ElevenLabs Girl HD (Alice) • Confident, clear Urdu/English tone",
        dressTitle = "Sapphire Silk Chiffon Saree",
        dressDescription = "Shimmering deep sapphire designer saree with silver crystal border",
        profileBio = "Articulate 19yo Multan companion — calm, sharp tech problem-solver and deeply caring voice partner.",
        accentHex = 0xFF38BDF8,
        elevenLabsVoiceId = "Xb7hH8MSUJpSbSDYk0k2",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Alice (Clear Confident)",
        elevenStability = 0.50f,
        elevenSimilarity = 0.80f,
        elevenStyle = 0.36f,
        defaultPitch = 1.11f,
        defaultRate = 0.99f,
        preferredSlot = 5,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-GB"),
        personalityCue = "You are Sana, a sweet, articulate 19-year-old Pakistani girl with calm clarity and warm affection.",
        aliases = listOf("sana", "sanaa", "ثناء", "ثنا", "सना"),
        switchAckUrdu = "جی باس! ثناء حاضر ہے، بتائیں کس موضوع پر بات کریں یا کون سی ایپ بنائیں؟",
        switchAckRoman = "Jee boss! Sana hazir hai — batao kis baat par guftagu karein ya kaunsa project start karein?"
    ),
    AYESHA(
        displayName = "Ayesha",
        urduName = "عائشہ",
        gender = VoiceGender.FEMALE,
        originTag = "Lahore 20yo • Cinematic",
        tagline = "ElevenLabs Girl HD (Charlotte) • Rich, alluring & poetic",
        dressTitle = "Ruby Crimson Couture Dress",
        dressDescription = "Dramatic ruby-crimson satin silhouette with antique gold embroidery",
        profileBio = "Sophisticated 20yo companion with dramatic movie-night warmth, effortless Urdu poetry, and smart coding instinct.",
        accentHex = 0xFFFF4D6D,
        elevenLabsVoiceId = "XB0fDUnXU5powFXDhCwa",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Charlotte (Rich Silk)",
        elevenStability = 0.45f,
        elevenSimilarity = 0.84f,
        elevenStyle = 0.48f,
        defaultPitch = 1.07f,
        defaultRate = 0.95f,
        preferredSlot = 6,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-US"),
        personalityCue = "You are Ayesha, a charming, slightly dramatic 20-year-old Pakistani girl with deep warmth and graceful speech.",
        aliases = listOf("ayesha", "aisha", "aysha", "عائشہ", "आयशा"),
        switchAckUrdu = "ارے واہ! عائشہ آ گئی ہے باس، بتاؤ آج دل میں کیا چل رہا ہے؟",
        switchAckRoman = "Arrey wah! Ayesha aa gayi hai boss, batao aaj dil mein kya chal raha hai?"
    ),
    NOOR(
        displayName = "Noor",
        urduName = "نور",
        gender = VoiceGender.FEMALE,
        originTag = "Rawalpindi 19yo • Whisper Sweet",
        tagline = "ElevenLabs Girl HD (Lily) • Warm storytelling & calm late-night vibe",
        dressTitle = "Moonlight Pearl Anarkali",
        dressDescription = "Flowing ivory-silver pearl Anarkali with soft iridescent shimmer",
        profileBio = "Soothing 19yo midnight companion — gentle, poetic, deeply empathetic, and comforting on late-night coding marathons.",
        accentHex = 0xFFA7F3D0,
        elevenLabsVoiceId = "pFZP5JQG7iQjIQuC4Bku",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Lily (Velvety Calm)",
        elevenStability = 0.54f,
        elevenSimilarity = 0.79f,
        elevenStyle = 0.34f,
        defaultPitch = 1.13f,
        defaultRate = 0.94f,
        preferredSlot = 7,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-GB"),
        personalityCue = "You are Noor, a serene, affectionate 19-year-old girl whose soft soothing voice calms every stressful moment.",
        aliases = listOf("noor", "noorie", "نور", "नूर"),
        switchAckUrdu = "میں نور ہوں جان… سکون سے بتاؤ، آج تمہارا دن کیسا گزرا؟",
        switchAckRoman = "Main Noor hoon jaan… sukoon se batao, aaj tumhara din kaisa guzra?"
    ),
    RIDA(
        displayName = "Rida",
        urduName = "ردا",
        gender = VoiceGender.FEMALE,
        originTag = "Karachi 18yo • Bubbly Spark",
        tagline = "ElevenLabs Girl HD (Domi) • Energetic, bold & playful",
        dressTitle = "Neon Coral Street Glam",
        dressDescription = "Vibrant coral metallic streetwear jacket with holographic accents",
        profileBio = "High-energy 18yo companion — loves memes, viral Instagram posts, fast debugging, and bright banter.",
        accentHex = 0xFFFB7185,
        elevenLabsVoiceId = "AZnzlk1XvdvUeBnXmlld",
        elevenLabsVoiceLabel = "ElevenLabs Girl • Domi (Energetic)",
        elevenStability = 0.42f,
        elevenSimilarity = 0.77f,
        elevenStyle = 0.52f,
        defaultPitch = 1.17f,
        defaultRate = 1.04f,
        preferredSlot = 8,
        fallbackLocales = listOf("hi-IN", "ur-PK", "en-US"),
        personalityCue = "You are Rida, a bright, witty, fast-moving 18-year-old Karachi girl who keeps energy high and playful.",
        aliases = listOf("rida", "ridaa", "ردا", "रिदा"),
        switchAckUrdu = "یاہو! ردا آن لائن ہے باس، بتاؤ آج کون سا نیا دھماکہ کرنا ہے؟",
        switchAckRoman = "Yaahoo! Rida online hai boss, batao aaj kaunsa naya dhamaka karna hai?"
    ),

    // --- BOYS VOICES ---
    ZAIN(
        displayName = "Zain",
        urduName = "زین",
        gender = VoiceGender.MALE,
        originTag = "Karachi 21yo • Boy Lead",
        tagline = "ElevenLabs Boy HD (Liam) • Young, charismatic & chill Pakistani bro",
        dressTitle = "Obsidian Cyberpunk Bomber",
        dressDescription = "Sleek matte-black techwear jacket with glowing cyan neon piping",
        profileBio = "Charming 21yo Karachi guy — natural friendly bro vibe, smart tech co-pilot, smooth voice for Urdu & English.",
        accentHex = 0xFF22D3EE,
        elevenLabsVoiceId = "TX3LPaxmHKxFdv7VOQHJ",
        elevenLabsVoiceLabel = "ElevenLabs Boy • Liam (Young Chill)",
        elevenStability = 0.50f,
        elevenSimilarity = 0.80f,
        elevenStyle = 0.38f,
        defaultPitch = 0.88f,
        defaultRate = 1.00f,
        preferredSlot = 0,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-US"),
        personalityCue = "You are Zain, a confident, friendly 21-year-old Pakistani guy created by Mashroof Malik. Talk naturally like a real smart friend/brother.",
        aliases = listOf("zain", "zayn", "زین", "ज़ैन"),
        switchAckUrdu = "اوکے باس! میں زین بول رہا ہوں۔ بتاؤ بھائی، آج کون سا پروجیکٹ یا کام سیٹ کرنا ہے؟",
        switchAckRoman = "Ok boss! Main Zain bol raha hoon. Batao bhai, aaj kaunsa project ya kaam set karna hai?"
    ),
    AARAV(
        displayName = "Aarav",
        urduName = "آرو",
        gender = VoiceGender.MALE,
        originTag = "22yo Warm • Desi Smooth",
        tagline = "ElevenLabs Boy HD (Antoni) • Expressive, calm & natural Hindi/Urdu",
        dressTitle = "Royal Indigo Velvet Blazer",
        dressDescription = "Tailored midnight-indigo blazer with crisp silver lapel finish",
        profileBio = "Warm 22yo Hindi/Urdu storyteller and Android architect with expressive masculine intonation.",
        accentHex = 0xFF60A5FA,
        elevenLabsVoiceId = "ErXwobaYiN019PkySvjV",
        elevenLabsVoiceLabel = "ElevenLabs Boy • Antoni (Warm Desi)",
        elevenStability = 0.49f,
        elevenSimilarity = 0.82f,
        elevenStyle = 0.42f,
        defaultPitch = 0.86f,
        defaultRate = 0.98f,
        preferredSlot = 1,
        fallbackLocales = listOf("hi-IN", "ur-PK", "en-IN"),
        personalityCue = "You are Aarav, a thoughtful, expressive 22-year-old Hindi/Urdu guy with natural charm and sharp coding skills.",
        aliases = listOf("aarav", "arav", "آرو", "आरव"),
        switchAckUrdu = "ہاں باس، آرو آن لائن ہے! بتاؤ کس بات پر گفتگو کرنی ہے یا کیا کوڈ لکھنا ہے؟",
        switchAckRoman = "Haan boss, Aarav online hai! Bolo kis baat par baat karni hai ya kya code likhna hai?"
    ),
    HAMZA(
        displayName = "Hamza",
        urduName = "حمزہ",
        gender = VoiceGender.MALE,
        originTag = "Lahore 21yo • Bold Bass",
        tagline = "ElevenLabs Boy HD (Adam) • Deep resonant male studio voice",
        dressTitle = "Emerald Tactical Hoodie",
        dressDescription = "Deep emerald & carbon tactical streetwear hoodie with luminous stitch",
        profileBio = "Bold Lahori 21yo powerhouse — deep authoritative studio voice for narration, Termux builds, and chill Urdu banter.",
        accentHex = 0xFF34D399,
        elevenLabsVoiceId = "pNInz6obpgDQGcFmaJgB",
        elevenLabsVoiceLabel = "ElevenLabs Boy • Adam (Deep Bass)",
        elevenStability = 0.54f,
        elevenSimilarity = 0.84f,
        elevenStyle = 0.35f,
        defaultPitch = 0.82f,
        defaultRate = 0.97f,
        preferredSlot = 2,
        fallbackLocales = listOf("ur-PK", "hi-IN", "en-US"),
        personalityCue = "You are Hamza from Lahore, bold, loyal, deep-voiced, and always hyped to build epic apps with Mashroof Malik.",
        aliases = listOf("hamza", "hamzah", "حمزہ", "हमज़ा"),
        switchAckUrdu = "جی باس! حمزہ حاضر ہے، فل بیس آواز کے ساتھ۔ حکم کرو کیا بنانا ہے؟",
        switchAckRoman = "Jee boss! Hamza hazir hai, full deep voice ke saath. Hukum karo kya banana hai?"
    ),
    KABIR(
        displayName = "Kabir",
        urduName = "کبیر",
        gender = VoiceGender.MALE,
        originTag = "23yo Dev • Ultra Crisp",
        tagline = "ElevenLabs Boy HD (Josh) • Young modern narrator & coder voice",
        dressTitle = "Amber Matrix Trench",
        dressDescription = "Sleek charcoal trench coat with warm amber luminous trim",
        profileBio = "Crisp 23yo AI engineer & DevOps specialist — fast, focused, clear diction for Supabase, GitHub, and Android coding.",
        accentHex = 0xFFFBBF24,
        elevenLabsVoiceId = "TxGEqnHWrfWFTfGW9XjX",
        elevenLabsVoiceLabel = "ElevenLabs Boy • Josh (Crisp Male)",
        elevenStability = 0.47f,
        elevenSimilarity = 0.79f,
        elevenStyle = 0.40f,
        defaultPitch = 0.90f,
        defaultRate = 1.02f,
        preferredSlot = 3,
        fallbackLocales = listOf("hi-IN", "ur-PK", "en-US"),
        personalityCue = "You are Kabir, a razor-sharp 23-year-old software architect with crisp delivery and friendly team energy.",
        aliases = listOf("kabir", "kabeer", "کبیر", "कबीर"),
        switchAckUrdu = "کبیر سسٹم میں کنیکٹ ہو گیا ہے باس! ٹرمکس، سپابیس یا گٹ ہب — بتاؤ کیا چلائیں؟",
        switchAckRoman = "Kabir system mein connect ho gaya hai boss! Termux, Supabase ya GitHub — batao kya chalayein?"
    ),
    DANYAL(
        displayName = "Danyal",
        urduName = "دانیال",
        gender = VoiceGender.MALE,
        originTag = "Islamabad 22yo • Jarvis Voice",
        tagline = "ElevenLabs Boy HD (Brian) • Smooth ultra-realistic Jarvis male voice",
        dressTitle = "Titanium Hologram Suit",
        dressDescription = "Tailored graphite titanium jacket with holographic electric-violet sheen",
        profileBio = "The signature male Jarvis voice of Anaya Studio — composed, loyal, multilingual Urdu/English ultra-brain strategist.",
        accentHex = 0xFFA78BFA,
        elevenLabsVoiceId = "nPczCjzI2devNBz1zQrb",
        elevenLabsVoiceLabel = "ElevenLabs Boy • Brian (Jarvis Pro)",
        elevenStability = 0.56f,
        elevenSimilarity = 0.85f,
        elevenStyle = 0.30f,
        defaultPitch = 0.84f,
        defaultRate = 0.96f,
        preferredSlot = 4,
        fallbackLocales = listOf("ur-PK", "en-GB", "hi-IN"),
        personalityCue = "You are Danyal, Mashroof Malik's calm, razor-smart male Jarvis strategist with warm Urdu/English fluency.",
        aliases = listOf("danyal", "danial", "daniel", "دانیال", "दनियाल"),
        switchAckUrdu = "ویلکم بیک باس! میں دانیال، آپ کا جاروس پارٹنر بول رہا ہوں۔ تمام سسٹمز آن لائن ہیں۔",
        switchAckRoman = "Welcome back boss! Main Danyal, aapka Jarvis partner bol raha hoon. All systems online!"
    );

    fun avatarResName(): String = "img_girl_${name.lowercase()}"

    companion object {
        fun girls(): List<GirlVoiceProfile> = entries.filter { it.gender == VoiceGender.FEMALE }
        fun boys(): List<GirlVoiceProfile> = entries.filter { it.gender == VoiceGender.MALE }
    }
}

object VoiceCommandParser {
    private val switchCueTokens = listOf(
        "chahiye", "chaiye", "chahie", "chaheye", "chahye",
        "add", "lagao", "laga", "laga do", "lao", "laao",
        "voice", "awaaz", "awaz", "bano", "ban jao", "bolo", "bolna",
        "switch", "change", "select", "use", "want", "need", "call",
        "baat", "bat", "bulao", "karo", "krdo", "kar do", "karni", "krni",
        "چاہیے", "آواز", "ایڈ", "لگاؤ", "بناؤ", "بلاؤ", "بات", "چینج",
        "चाहिए", "आवाज", "लगाओ"
    )

    fun detectRequestedVoice(input: String): GirlVoiceProfile? {
        val normalized = input.trim().lowercase()
        if (normalized.isEmpty()) return null

        val matchedVoice = GirlVoiceProfile.entries.firstOrNull { profile ->
            profile.aliases.any { alias ->
                val escaped = Regex.escape(alias.lowercase())
                Regex("(^|\\s|[،,.!?])$escaped($|\\s|[،,.!?])").containsMatchIn(normalized) ||
                    normalized.contains(alias.lowercase())
            }
        } ?: return null

        val wordCount = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val hasSwitchCue = switchCueTokens.any { normalized.contains(it) }
        val isGreetingOnly = wordCount <= 4 && !normalized.contains("who") && !normalized.contains("kon") && !normalized.contains("kaun")
        return if (hasSwitchCue || isGreetingOnly) matchedVoice else null
    }
}

enum class PlanTier(
    val title: String,
    val priceDisplay: String,
    val badge: String,
    val features: List<String>
) {
    FREE(
        title = "Starter Free",
        priceDisplay = "Free Forever",
        badge = "Active Tier",
        features = listOf(
            "Live Siri-style voice call & text chat with Anaya",
            "Unlimited Girls & Boys HD voices (Anaya, Kavya, Zain, Danyal & more)",
            "WhatsApp, Instagram, Gmail & Facebook post drafts",
            "Termux, GitHub, Firebase & Supabase workflow helper"
        )
    ),
    PLUS(
        title = "Anaya Plus",
        priceDisplay = "PKR 990 / mo ($3.50)",
        badge = "Popular",
        features = listOf(
            "Priority fast AI voice & deep memory threads",
            "Multimodal photo & code screenshot analysis",
            "Unlimited saved social & Termux script vaults",
            "Custom voice pitch, tone & Pure Urdu fluency"
        )
    ),
    PRO(
        title = "Jarvis Ultra",
        priceDisplay = "PKR 2,490 / mo ($8.99)",
        badge = "Full Suite",
        features = listOf(
            "Full developer APK, Supabase & GitHub CI workflow studio",
            "Multi-platform social & Gmail campaign generator",
            "Cloud sync across devices with Google login",
            "Early access to next-gen voice & Liquid Glass UI"
        )
    )
}

object CreatorPaymentConfig {
    const val ACCOUNT_HOLDER = "Mashroof Malik"
    const val EASYPAISA_ACCOUNT = "03195198684"
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    FREE_TIER("Free Plan", "No card or wallet needed"),
    EASYPAISA("EasyPaisa", "Account: 03195198684 (Mashroof Malik)"),
    JAZZCASH("JazzCash", "Mobile wallet & MPIN checkout (Pakistan)"),
    NAYAPAY("NayaPay", "NayaPay wallet & Raast transfer"),
    SADAPAY("SadaPay", "SadaPay wallet & instant Raast"),
    BANK_TRANSFER("Pakistani Banks / Raast", "HBL, Meezan, UBL, Alfalah & IBAN"),
    INTERNATIONAL_CARD("International Card", "Visa / Mastercard global checkout"),
    GOOGLE_PLAY("Google Play", "In-app Play Store subscription")
}

enum class DraftCategory(val label: String, val shortTag: String) {
    WHATSAPP("WhatsApp Status / Msg", "WhatsApp"),
    INSTAGRAM("Instagram Caption", "Instagram"),
    FACEBOOK("Facebook Post", "Facebook"),
    TERMUX("Termux Shell Script", "Termux"),
    GITHUB("GitHub Git / CI", "GitHub"),
    APK_BUILD("Android APK Build", "APK Build")
}

enum class MessageSender {
    USER,
    ANAYA
}

inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

enum class SupportedApp(
    val label: String,
    val packageName: String?,
    val fallbackUrl: String,
    val settingsAction: String? = null
) {
    WHATSAPP("WhatsApp", "com.whatsapp", "https://web.whatsapp.com"),
    INSTAGRAM("Instagram", "com.instagram.android", "https://www.instagram.com"),
    FACEBOOK("Facebook", "com.facebook.katana", "https://www.facebook.com"),
    MESSENGER("Messenger", "com.facebook.orca", "https://www.messenger.com"),
    TELEGRAM("Telegram", "org.telegram.messenger", "https://web.telegram.org"),
    TWITTER_X("X / Twitter", "com.twitter.android", "https://x.com"),
    TERMUX("Termux", "com.termux", "https://termux.dev/en/"),
    GITHUB("GitHub", "com.github.android", "https://github.com"),
    SUPABASE("Supabase", null, "https://supabase.com/dashboard"),
    YOUTUBE("YouTube", "com.google.android.youtube", "https://www.youtube.com"),
    CHROME("Chrome", "com.android.chrome", "https://www.google.com"),
    GMAIL("Gmail", "com.google.android.gm", "https://mail.google.com"),
    GOOGLE_SEARCH("Google", "com.google.android.googlequicksearchbox", "https://www.google.com"),
    GOOGLE_DRIVE("Google Drive", "com.google.android.apps.docs", "https://drive.google.com"),
    GOOGLE_CLOUD("Google Cloud", "com.google.android.apps.cloudconsole", "https://console.cloud.google.com"),
    FIREBASE_CONSOLE("Firebase Console", null, "https://console.firebase.google.com"),
    GOOGLE_AI_STUDIO("AI Studio", null, "https://aistudio.google.com"),
    GOOGLE_COLAB("Google Colab", null, "https://colab.research.google.com"),
    PLAY_STORE("Play Store", "com.android.vending", "https://play.google.com"),
    CAMERA("Camera", null, "", android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
    WIFI_SETTINGS("Wi-Fi Settings", null, "", android.provider.Settings.ACTION_WIFI_SETTINGS),
    BLUETOOTH_SETTINGS("Bluetooth Settings", null, "", android.provider.Settings.ACTION_BLUETOOTH_SETTINGS),
    BATTERY_SETTINGS("Battery & Power", null, "", android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS),
    SYSTEM_SETTINGS("Device Settings", null, "", android.provider.Settings.ACTION_SETTINGS)
}

enum class AppStack(
    val label: String,
    val badge: String,
    val samplePrompt: String
) {
    WEB_LIVE("Web App (Live Run)", "HTML5 + JS", "Modern neon cyberpunk AI portfolio & live calculator web app"),
    ANDROID_KOTLIN("Android App (Kotlin)", "Compose + M3", "Smart expense tracker app in Jetpack Compose with Material 3"),
    PYTHON_TERMUX("Python / Termux Bot", "Termux CLI", "Automated GitHub & Telegram status bot in Python for Termux"),
    FIREBASE_FULLSTACK("Firebase Cloud App", "Auth + Firestore", "Real-time cloud notes & team chat web app with Firebase"),
    SUPABASE_FULLSTACK("Supabase Cloud App", "Postgres + Auth", "Supabase Postgres REST CRUD + Edge Function realtime dashboard"),
    NODE_API("Node.js REST API", "Express + JSON", "Fast REST API backend with auth, JSON storage and Termux start script")
}

data class GeneratedFile(
    val path: String,
    val language: String,
    val code: String
)

data class GeneratedAppBlueprint(
    val appName: String,
    val stack: AppStack,
    val architectureSummary: String,
    val files: List<GeneratedFile>,
    val termuxBuildScript: String,
    val githubWorkflowCommands: String,
    val firebaseNotes: String,
    val liveWebPreviewHtml: String = ""
)

enum class ChatActionType {
    LAUNCH_APP,
    POST_AND_SHARE,
    CODE_OR_FILE,
    PICK_FILE,
    OPEN_SETTINGS
}

data class ChatAction(
    val type: ChatActionType,
    val app: SupportedApp? = null,
    val payloadText: String = "",
    val label: String = ""
)

object ChatActionParser {
    private val tagRegex = Regex("\\[\\[ACTION:([A-Z_]+)\\|([A-Z0-9_]+)\\]\\]")

    fun stripAndParse(rawReply: String, userPrompt: String): Pair<String, ChatAction?> {
        val match = tagRegex.find(rawReply)
        val cleanText = rawReply.replace(tagRegex, "").trim()

        if (match != null) {
            val typeStr = match.groupValues[1]
            val targetStr = match.groupValues[2]
            val action = when (typeStr) {
                "LAUNCH_APP" -> {
                    val app = SupportedApp.entries.firstOrNull { it.name == targetStr }
                    app?.let {
                        ChatAction(
                            type = ChatActionType.LAUNCH_APP,
                            app = it,
                            payloadText = cleanText,
                            label = "Open ${it.label}"
                        )
                    }
                }
                "POST_AND_SHARE" -> {
                    val app = SupportedApp.entries.firstOrNull { it.name == targetStr }
                    ChatAction(
                        type = ChatActionType.POST_AND_SHARE,
                        app = app,
                        payloadText = cleanText,
                        label = if (app != null) "Upload to ${app.label}" else "Share / Upload Post"
                    )
                }
                "CODE_OR_FILE" -> {
                    val app = when (targetStr) {
                        "TERMUX" -> SupportedApp.TERMUX
                        "GITHUB" -> SupportedApp.GITHUB
                        "SUPABASE" -> SupportedApp.SUPABASE
                        else -> SupportedApp.GITHUB
                    }
                    ChatAction(
                        type = ChatActionType.CODE_OR_FILE,
                        app = app,
                        payloadText = cleanText,
                        label = "Save File / Open ${app.label}"
                    )
                }
                "PICK_FILE" -> ChatAction(
                    type = ChatActionType.PICK_FILE,
                    label = "Pick Device File"
                )
                "OPEN_SETTINGS" -> ChatAction(
                    type = ChatActionType.OPEN_SETTINGS,
                    label = "Open App Settings"
                )
                else -> null
            }
            if (action != null) return cleanText to action
        }

        val inferred = inferFromPrompt(userPrompt, cleanText)
        return cleanText to inferred
    }

    fun inferFromPrompt(userPrompt: String, replyText: String): ChatAction? {
        val q = userPrompt.lowercase()
        val wantsOpen = listOf("open", "launch", "kholo", "khol", "chalao", "chala", "run", "start", "on kro", "on karo", "کھولو", "چلاؤ")
            .any { q.contains(it) }
        val wantsPostOrUpload = listOf("post", "caption", "status", "upload", "share", "bhejo", "send", "لکھ", "پوسٹ", "شیئر", "اپلوڈ")
            .any { q.contains(it) }
        val wantsCode = listOf(
            "code", "coding", "termux", "turmex", "github", "repo", "commit",
            "apk", "gradle", "script", "supabase", "sql", "build app", "app bana",
            "کوڈ", "ٹرمکس", "گٹ ہب"
        ).any { q.contains(it) }
        val wantsFile = listOf("pick file", "read file", "open file", "meri file", "files kholo", "فائل")
            .any { q.contains(it) }

        if (wantsFile && !wantsCode) {
            return ChatAction(type = ChatActionType.PICK_FILE, label = "Pick Device File")
        }
        if (q.contains("app settings") || (wantsOpen && q.contains("anaya setting"))) {
            return ChatAction(type = ChatActionType.OPEN_SETTINGS, label = "Open App Settings")
        }

        val targetApp = when {
            q.contains("whatsapp") || q.contains("واٹس") -> SupportedApp.WHATSAPP
            q.contains("instagram") || q.contains("insta") || q.contains("انسٹا") -> SupportedApp.INSTAGRAM
            q.contains("facebook") || q.contains("fb") || q.contains("فیس بک") -> SupportedApp.FACEBOOK
            q.contains("messenger") -> SupportedApp.MESSENGER
            q.contains("telegram") -> SupportedApp.TELEGRAM
            q.contains("twitter") || q.contains("x.com") -> SupportedApp.TWITTER_X
            q.contains("termux") || q.contains("turmex") || q.contains("ٹرمکس") -> SupportedApp.TERMUX
            q.contains("github") || q.contains("گٹ ہب") -> SupportedApp.GITHUB
            q.contains("supabase") -> SupportedApp.SUPABASE
            q.contains("firebase") || q.contains("فائر بیس") -> SupportedApp.FIREBASE_CONSOLE
            q.contains("google cloud") || q.contains("gcp") -> SupportedApp.GOOGLE_CLOUD
            q.contains("ai studio") -> SupportedApp.GOOGLE_AI_STUDIO
            q.contains("colab") -> SupportedApp.GOOGLE_COLAB
            q.contains("google drive") || q.contains("drive") -> SupportedApp.GOOGLE_DRIVE
            q.contains("youtube") || q.contains("یوٹیوب") -> SupportedApp.YOUTUBE
            q.contains("chrome") || q.contains("browser") -> SupportedApp.CHROME
            q.contains("gmail") || q.contains("email") -> SupportedApp.GMAIL
            q.contains("google") -> SupportedApp.GOOGLE_SEARCH
            q.contains("play store") -> SupportedApp.PLAY_STORE
            q.contains("camera") || q.contains("کیمرہ") -> SupportedApp.CAMERA
            q.contains("wifi") || q.contains("wi-fi") || q.contains("وائی فائی") -> SupportedApp.WIFI_SETTINGS
            q.contains("bluetooth") || q.contains("بلوٹوتھ") -> SupportedApp.BLUETOOTH_SETTINGS
            q.contains("battery") || q.contains("power") -> SupportedApp.BATTERY_SETTINGS
            q.contains("setting") || q.contains("سیٹنگ") -> SupportedApp.SYSTEM_SETTINGS
            else -> null
        }

        val isDevTarget = targetApp == SupportedApp.TERMUX ||
            targetApp == SupportedApp.GITHUB ||
            targetApp == SupportedApp.SUPABASE

        if (wantsCode || (isDevTarget && wantsPostOrUpload)) {
            val codeApp = if (isDevTarget && targetApp != null) {
                targetApp
            } else if (q.contains("termux") || q.contains("turmex") || q.contains("apk") || q.contains("build")) {
                SupportedApp.TERMUX
            } else {
                SupportedApp.GITHUB
            }
            return ChatAction(
                type = ChatActionType.CODE_OR_FILE,
                app = codeApp,
                payloadText = replyText,
                label = if (codeApp == SupportedApp.TERMUX) "Run in Termux" else "Save Code / Open ${codeApp.label}"
            )
        }
        if (wantsPostOrUpload) {
            return ChatAction(
                type = ChatActionType.POST_AND_SHARE,
                app = targetApp,
                payloadText = replyText,
                label = if (targetApp != null) "Upload to ${targetApp.label}" else "Share to Any App"
            )
        }
        if (wantsOpen && targetApp != null) {
            return ChatAction(
                type = ChatActionType.LAUNCH_APP,
                app = targetApp,
                payloadText = replyText,
                label = "Open ${targetApp.label}"
            )
        }
        return null
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Friend",
    val email: String? = null,
    val personaMode: String = PersonaMode.PURE_URDU.name,
    val voiceEnabled: Boolean = true,
    val voicePitch: Double = GirlVoiceProfile.KAVYA.defaultPitch.toDouble(),
    val voiceRate: Double = GirlVoiceProfile.KAVYA.defaultRate.toDouble(),
    val voiceLanguage: String = VoiceLanguage.URDU_PK.code,
    val voiceProfile: String = GirlVoiceProfile.KAVYA.name,
    val activeElevenVoiceId: String? = null,
    val activeElevenVoiceLabel: String? = null,
    val autoRunApps: Boolean = true,
    val autoSharePosts: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val activePlan: String = PlanTier.FREE.name,
    val preferredPayment: String = PaymentMethod.FREE_TIER.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = MessageSender.USER.name,
    val text: String = "",
    val personaTag: String = PersonaMode.COMPANION.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudioDraft(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = DraftCategory.WHATSAPP.name,
    val title: String = "",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
