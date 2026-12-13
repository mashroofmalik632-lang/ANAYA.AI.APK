package com.example.voice

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.R
import com.example.model.GirlVoiceProfile
import com.example.model.VoiceGender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceManager"

sealed interface VoiceListenState {
    data object Idle : VoiceListenState
    data object Listening : VoiceListenState
    data class Error(val message: String) : VoiceListenState
}

private data class PendingDeviceSpeak(
    val text: String,
    val pitch: Float,
    val rate: Float,
    val languageCode: String,
    val voiceProfile: GirlVoiceProfile
)

class VoiceManager(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val elevenLabsClient = ElevenLabsTtsClient(appContext)

    private val _listenState = MutableStateFlow<VoiceListenState>(VoiceListenState.Idle)
    val listenState: StateFlow<VoiceListenState> = _listenState.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _urduVoiceAvailable = MutableStateFlow(true)
    val urduVoiceAvailable: StateFlow<Boolean> = _urduVoiceAvailable.asStateFlow()

    private val _activeVoiceEngine = MutableStateFlow(
        if (elevenLabsClient.isConfigured()) "ElevenLabs HD Ready" else "Device Voices Ready"
    )
    val activeVoiceEngine: StateFlow<String> = _activeVoiceEngine.asStateFlow()

    private val _voiceDiagnostic = MutableStateFlow<String?>(null)
    val voiceDiagnostic: StateFlow<String?> = _voiceDiagnostic.asStateFlow()

    private val _elevenLabsVoices = MutableStateFlow<List<ElevenLabsVoiceOption>>(emptyList())
    val elevenLabsVoices: StateFlow<List<ElevenLabsVoiceOption>> = _elevenLabsVoices.asStateFlow()

    private val _sharedElevenVoices = MutableStateFlow<List<ElevenLabsVoiceOption>>(emptyList())
    val sharedElevenVoices: StateFlow<List<ElevenLabsVoiceOption>> = _sharedElevenVoices.asStateFlow()

    private val _loadingElevenVoices = MutableStateFlow(false)
    val loadingElevenVoices: StateFlow<Boolean> = _loadingElevenVoices.asStateFlow()

    val isElevenLabsConfigured: Boolean
        get() = elevenLabsClient.isConfigured()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var activeTempAudioFile: File? = null
    private var synthJob: Job? = null
    private var speechToken = 0L

    private var speechRecognizer: SpeechRecognizer? = null
    private var activeSpeechCallback: (() -> Unit)? = null
    private var activeUtteranceId: String? = null
    private var activeFallbackRetry: (() -> Unit)? = null
    private var pendingDeviceSpeak: PendingDeviceSpeak? = null

    private var resolvedKaayaVoiceId: String? = null

    private val speechAudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setAudioAttributes(speechAudioAttributes)
                configureDeviceVoice(GirlVoiceProfile.ANAYA, "ur-PK")
                val pending = pendingDeviceSpeak
                pendingDeviceSpeak = null
                if (pending != null) {
                    speakWithDeviceTts(
                        cleanText = pending.text,
                        pitch = pending.pitch,
                        rate = pending.rate,
                        languageCode = pending.languageCode,
                        voiceProfile = pending.voiceProfile
                    )
                }
            } else {
                Log.w(TAG, "TextToSpeech init failed with status $status")
                _voiceDiagnostic.value = "Device TTS init error ($status)"
            }
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
                if (utteranceId == activeUtteranceId) {
                    activeFallbackRetry = null
                    val cb = activeSpeechCallback
                    activeSpeechCallback = null
                    mainHandler.post { cb?.invoke() }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleTtsError(utteranceId, -1)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleTtsError(utteranceId, errorCode)
            }
        })

        if (elevenLabsClient.isConfigured()) {
            refreshElevenLabsVoicesCatalog(VoiceGenderFilter.ALL)
        }
    }

    private fun handleTtsError(utteranceId: String?, errorCode: Int) {
        Log.w(TAG, "TTS utterance error code=$errorCode id=$utteranceId")
        if (utteranceId == activeUtteranceId) {
            val retry = activeFallbackRetry
            if (retry != null) {
                activeFallbackRetry = null
                mainHandler.post { retry.invoke() }
                return
            }
            _isSpeaking.value = false
            val cb = activeSpeechCallback
            activeSpeechCallback = null
            mainHandler.post { cb?.invoke() }
        } else {
            _isSpeaking.value = false
        }
    }

    fun refreshElevenLabsFemaleVoices() = refreshElevenLabsVoicesCatalog(VoiceGenderFilter.ALL)

    fun refreshElevenLabsVoicesCatalog(filter: VoiceGenderFilter = VoiceGenderFilter.ALL) {
        if (!elevenLabsClient.isConfigured()) return
        scope.launch {
            _loadingElevenVoices.value = true
            elevenLabsClient.fetchVoicesCatalog(filter)
                .onSuccess { voices ->
                    _elevenLabsVoices.value = voices
                    _voiceDiagnostic.value = null
                    val ownKaaya = voices.firstOrNull {
                        it.gender == "female" &&
                            (it.name.contains("kaaya", ignoreCase = true) || it.name.contains("kavya", ignoreCase = true))
                    }?.voiceId
                    if (ownKaaya != null) {
                        resolvedKaayaVoiceId = ownKaaya
                    } else if (resolvedKaayaVoiceId == null) {
                        resolvedKaayaVoiceId = elevenLabsClient.searchSharedFemaleVoiceId("Kaaya")
                    }
                }
                .onFailure { err ->
                    _voiceDiagnostic.value = err.localizedMessage
                }
            _loadingElevenVoices.value = false
        }
    }

    fun searchUnlimitedElevenVoices(
        query: String,
        filter: VoiceGenderFilter = VoiceGenderFilter.ALL
    ) {
        if (!elevenLabsClient.isConfigured()) {
            _voiceDiagnostic.value = "Add ELEVENLABS_API_KEY in AI Studio Secrets for unlimited library search."
            return
        }
        scope.launch {
            _loadingElevenVoices.value = true
            elevenLabsClient.searchUnlimitedSharedVoices(query.ifBlank { "urdu" }, filter)
                .onSuccess { results ->
                    _sharedElevenVoices.value = results
                    _voiceDiagnostic.value = if (results.isEmpty()) "No community voices matched '$query'" else null
                }
                .onFailure { err ->
                    _voiceDiagnostic.value = err.localizedMessage
                }
            _loadingElevenVoices.value = false
        }
    }

    private fun isVoiceInstalledAndLocal(voice: Voice): Boolean {
        val features = voice.features
        if (features != null && features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
            return false
        }
        return !voice.isNetworkConnectionRequired
    }

    private fun isVoiceInstalledAtAll(voice: Voice): Boolean {
        val features = voice.features
        return features == null || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    private fun configureDeviceVoice(
        voiceProfile: GirlVoiceProfile,
        languageCode: String
    ): String {
        val engine = tts ?: return "en"
        val urduPk = Locale.forLanguageTag("ur-PK")
        val hindiIn = Locale.forLanguageTag("hi-IN")
        val urduSupport = engine.isLanguageAvailable(urduPk)
        val hindiSupport = engine.isLanguageAvailable(hindiIn)
        _urduVoiceAvailable.value = urduSupport >= TextToSpeech.LANG_AVAILABLE || hindiSupport >= TextToSpeech.LANG_AVAILABLE

        val targetLocale = voiceProfile.fallbackLocales
            .map { Locale.forLanguageTag(it) }
            .firstOrNull { engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
            ?: when {
                languageCode.startsWith("ur") && urduSupport >= TextToSpeech.LANG_AVAILABLE -> urduPk
                hindiSupport >= TextToSpeech.LANG_AVAILABLE -> hindiIn
                else -> Locale.US
            }

        val res = engine.setLanguage(targetLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.US
        }

        try {
            val allVoices = engine.voices.orEmpty()
            val preferredTags = if (languageCode.startsWith("en")) {
                listOf("en-IN", "en-GB", "en-US", "hi-IN", "ur-PK")
            } else {
                voiceProfile.fallbackLocales + listOf("ur-PK", "ur-IN", "hi-IN", "en-IN", "en-US")
            }

            val usablePool = if (voiceProfile.gender == VoiceGender.MALE) {
                selectMalePool(engine, allVoices, preferredTags, voiceProfile)
            } else {
                selectFemalePool(engine, allVoices, preferredTags, voiceProfile)
            }

            if (usablePool.isNotEmpty()) {
                val chosen = usablePool[voiceProfile.preferredSlot % usablePool.size]
                engine.voice = chosen
                engine.setLanguage(chosen.locale)
                Log.d(
                    TAG,
                    "Active ${voiceProfile.gender.label} voice for ${voiceProfile.displayName}: ${chosen.name} (${chosen.locale}, pool=${usablePool.size})"
                )
                return chosen.locale.language.lowercase()
            } else {
                engine.defaultVoice?.let { defVoice ->
                    engine.voice = defVoice
                    return defVoice.locale.language.lowercase()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to inspect TTS voices", e)
        }
        return engine.language?.language?.lowercase() ?: "en"
    }

    private fun selectFemalePool(
        engine: TextToSpeech,
        allVoices: Set<Voice>,
        preferredTags: List<String>,
        profile: GirlVoiceProfile
    ): List<Voice> {
        val localVerifiedFemales = collectMatchingVoices(
            allVoices = allVoices,
            preferredTags = preferredTags,
            predicate = { v ->
                isVoiceInstalledAndLocal(v) &&
                    engine.isLanguageAvailable(v.locale) >= TextToSpeech.LANG_AVAILABLE &&
                    isVerifiedFemaleVoice(v) &&
                    !isLikelyMaleVoice(v)
            },
            profile = profile
        )
        if (localVerifiedFemales.isNotEmpty()) return localVerifiedFemales

        val localNonMales = collectMatchingVoices(
            allVoices = allVoices,
            preferredTags = preferredTags,
            predicate = { v ->
                isVoiceInstalledAndLocal(v) &&
                    engine.isLanguageAvailable(v.locale) >= TextToSpeech.LANG_AVAILABLE &&
                    !isLikelyMaleVoice(v)
            },
            profile = profile
        )
        if (localNonMales.isNotEmpty()) return localNonMales

        val anyLocalNonMale = allVoices
            .filter { isVoiceInstalledAndLocal(it) && !isLikelyMaleVoice(it) }
            .sortedByDescending { scoreVoiceForCharacter(it, profile) }
        if (anyLocalNonMale.isNotEmpty()) return anyLocalNonMale

        return allVoices
            .filter { isVoiceInstalledAtAll(it) && isVerifiedFemaleVoice(it) && !isLikelyMaleVoice(it) }
            .sortedByDescending { scoreVoiceForCharacter(it, profile) }
    }

    private fun selectMalePool(
        engine: TextToSpeech,
        allVoices: Set<Voice>,
        preferredTags: List<String>,
        profile: GirlVoiceProfile
    ): List<Voice> {
        val localVerifiedMales = collectMatchingVoices(
            allVoices = allVoices,
            preferredTags = preferredTags,
            predicate = { v ->
                isVoiceInstalledAndLocal(v) &&
                    engine.isLanguageAvailable(v.locale) >= TextToSpeech.LANG_AVAILABLE &&
                    isLikelyMaleVoice(v)
            },
            profile = profile
        )
        if (localVerifiedMales.isNotEmpty()) return localVerifiedMales

        val localNonFemales = collectMatchingVoices(
            allVoices = allVoices,
            preferredTags = preferredTags,
            predicate = { v ->
                isVoiceInstalledAndLocal(v) &&
                    engine.isLanguageAvailable(v.locale) >= TextToSpeech.LANG_AVAILABLE &&
                    !isVerifiedFemaleVoice(v)
            },
            profile = profile
        )
        if (localNonFemales.isNotEmpty()) return localNonFemales

        val anyLocalMale = allVoices
            .filter { isVoiceInstalledAndLocal(it) && isLikelyMaleVoice(it) }
            .sortedByDescending { scoreVoiceForCharacter(it, profile) }
        if (anyLocalMale.isNotEmpty()) return anyLocalMale

        val anyLocal = allVoices
            .filter { isVoiceInstalledAndLocal(it) }
            .sortedByDescending { scoreVoiceForCharacter(it, profile) }
        if (anyLocal.isNotEmpty()) return anyLocal

        return allVoices
            .filter { isVoiceInstalledAtAll(it) && isLikelyMaleVoice(it) }
            .sortedByDescending { scoreVoiceForCharacter(it, profile) }
    }

    private fun collectMatchingVoices(
        allVoices: Set<Voice>,
        preferredTags: List<String>,
        predicate: (Voice) -> Boolean,
        profile: GirlVoiceProfile
    ): List<Voice> {
        val result = mutableListOf<Voice>()
        val seenNames = HashSet<String>()
        preferredTags.distinct().forEach { tag ->
            val loc = Locale.forLanguageTag(tag)
            allVoices
                .filter { v ->
                    v.locale.language.equals(loc.language, ignoreCase = true) &&
                        (loc.country.isEmpty() || v.locale.country.equals(loc.country, ignoreCase = true)) &&
                        predicate(v)
                }
                .sortedByDescending { scoreVoiceForCharacter(it, profile) }
                .forEach { v ->
                    if (seenNames.add(v.name)) {
                        result.add(v)
                    }
                }
        }
        return result
    }

    private fun isVerifiedFemaleVoice(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        val verifiedFemaleTokens = listOf(
            "female", "woman", "girl",
            "cfn", "urf", "hia", "hic", "hie", "hif",
            "ena", "enc", "sfg", "tpf", "tpc", "iob",
            "gba", "gbc", "wavenet-a", "wavenet-c", "wavenet-e", "wavenet-f",
            "neural2-a", "neural2-c", "neural2-e", "neural2-f",
            "standard-a", "standard-c", "standard-e", "standard-f"
        )
        return verifiedFemaleTokens.any { token -> name.contains(token) }
    }

    private fun isLikelyMaleVoice(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        val maleTokens = listOf(
            "urm", "hid", "hib", "end", "ene", "ahp", "iom", "iol", "iog", "tpd", "rjs",
            "gbb", "gbd", "fis", "enm", "boy", "man", "guy", "male_", "-m-", "_m_",
            "wavenet-b", "wavenet-d", "neural2-b", "neural2-d", "standard-b", "standard-d",
            "prabhat", "madhur", "asad", "salman", "rishi", "daniel", "george",
            "arthur", "oliver", "david", "mark", "alex", "tom", "brian", "aaron"
        )
        if (name.contains("male") && !name.contains("female")) return true
        return maleTokens.any { token ->
            name.contains("-$token") || name.contains("_$token") || name.endsWith(token) || name == token
        }
    }

    private fun scoreVoiceForCharacter(voice: Voice, profile: GirlVoiceProfile): Int {
        var score = 0
        if (!voice.isNetworkConnectionRequired) score += 25
        score += when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> 20
            voice.quality >= Voice.QUALITY_HIGH -> 14
            voice.quality >= Voice.QUALITY_NORMAL -> 8
            else -> 0
        }
        if (voice.locale.language == "ur") score += 14
        if (voice.locale.language == "hi") score += 12
        if (voice.locale.country.equals("PK", ignoreCase = true)) score += 6
        if (voice.locale.country.equals("IN", ignoreCase = true)) score += 5
        if (profile.gender == VoiceGender.MALE && isLikelyMaleVoice(voice)) score += 22
        if (profile.gender == VoiceGender.FEMALE && isVerifiedFemaleVoice(voice)) score += 22
        score += (voice.name.hashCode() + profile.preferredSlot) and 0x3
        return score
    }

    fun openUrduVoiceInstaller(context: Context) {
        try {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        } catch (_: Exception) {
        }
    }

    fun playKavyaStudioSample(onFinished: (() -> Unit)? = null) {
        playRawSample(
            resId = R.raw.kavya_voice_intro,
            engineLabel = "Kavya Studio Sample • Kaaya",
            onFinished = onFinished,
            onFallback = {
                speak(
                    text = GirlVoiceProfile.KAVYA.switchAckRoman,
                    pitch = GirlVoiceProfile.KAVYA.defaultPitch,
                    rate = GirlVoiceProfile.KAVYA.defaultRate,
                    languageCode = "ur-PK",
                    voiceProfile = GirlVoiceProfile.KAVYA,
                    onFinished = onFinished
                )
            }
        )
    }

    fun playGirlIntroSample(
        voiceProfile: GirlVoiceProfile,
        languageCode: String = "ur-PK",
        overrideElevenVoiceId: String? = null,
        fallbackText: String? = null,
        onFinished: (() -> Unit)? = null
    ) {
        val text = fallbackText ?: if (languageCode.startsWith("ur")) {
            voiceProfile.switchAckUrdu
        } else {
            voiceProfile.switchAckRoman
        }
        speak(
            text = text,
            pitch = voiceProfile.defaultPitch,
            rate = voiceProfile.defaultRate,
            languageCode = languageCode,
            voiceProfile = voiceProfile,
            overrideElevenVoiceId = overrideElevenVoiceId,
            onFinished = onFinished
        )
    }

    private fun playRawSample(
        resId: Int,
        engineLabel: String,
        onFinished: (() -> Unit)?,
        onFallback: () -> Unit
    ) {
        stopSpeaking()
        val token = ++speechToken
        activeSpeechCallback = onFinished
        try {
            val afd = appContext.resources.openRawResourceFd(resId)
            val player = MediaPlayer().apply {
                setAudioAttributes(speechAudioAttributes)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnPreparedListener { mp ->
                    if (token != speechToken) {
                        releaseMediaPlayer()
                        return@setOnPreparedListener
                    }
                    _isSpeaking.value = true
                    _activeVoiceEngine.value = engineLabel
                    mp.start()
                }
                setOnCompletionListener {
                    if (token == speechToken) {
                        _isSpeaking.value = false
                        val cb = activeSpeechCallback
                        activeSpeechCallback = null
                        releaseMediaPlayer()
                        mainHandler.post { cb?.invoke() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (token == speechToken) {
                        _isSpeaking.value = false
                        releaseMediaPlayer()
                        onFallback()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed playing bundled voice clip", e)
            _isSpeaking.value = false
            releaseMediaPlayer()
            onFallback()
        }
    }

    fun speak(
        text: String,
        pitch: Float = GirlVoiceProfile.ANAYA.defaultPitch,
        rate: Float = GirlVoiceProfile.ANAYA.defaultRate,
        languageCode: String = "ur-PK",
        voiceProfile: GirlVoiceProfile = GirlVoiceProfile.ANAYA,
        overrideElevenVoiceId: String? = null,
        onFinished: (() -> Unit)? = null
    ) {
        val cleanText = text
            .replace(Regex("[*#`_]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(3500)
        if (cleanText.isEmpty()) {
            mainHandler.post { onFinished?.invoke() }
            return
        }

        stopSpeaking()
        val token = ++speechToken
        activeSpeechCallback = onFinished

        val resolvedOverrideId = overrideElevenVoiceId?.takeIf { it.isNotBlank() }
            ?: if (voiceProfile == GirlVoiceProfile.KAVYA) {
                resolvedKaayaVoiceId ?: _elevenLabsVoices.value.firstOrNull {
                    it.gender == "female" &&
                        (it.name.contains("kaaya", ignoreCase = true) || it.name.contains("kavya", ignoreCase = true))
                }?.voiceId
            } else {
                null
            }

        val roleTag = if (voiceProfile.gender == VoiceGender.MALE) "Boy" else "Girl"
        if (elevenLabsClient.isConfigured()) {
            _isSpeaking.value = true
            _activeVoiceEngine.value = "ElevenLabs $roleTag HD • ${voiceProfile.displayName}"
            synthJob = scope.launch {
                val result = elevenLabsClient.synthesizeToFile(cleanText, voiceProfile, resolvedOverrideId)
                if (token != speechToken) {
                    result.getOrNull()?.delete()
                    return@launch
                }
                result.onSuccess { audioFile ->
                    _voiceDiagnostic.value = null
                    playElevenLabsFile(
                        audioFile = audioFile,
                        voiceProfile = voiceProfile,
                        token = token,
                        onFallback = {
                            speakWithDeviceTts(cleanText, pitch, rate, languageCode, voiceProfile)
                        }
                    )
                }.onFailure { err ->
                    Log.w(TAG, "ElevenLabs failed, falling back to device TTS: ${err.message}")
                    _voiceDiagnostic.value = "ElevenLabs fallback (${err.message?.take(60) ?: "check key"})"
                    _activeVoiceEngine.value = "$roleTag Device Voice • ${voiceProfile.displayName}"
                    speakWithDeviceTts(cleanText, pitch, rate, languageCode, voiceProfile)
                }
            }
        } else {
            _activeVoiceEngine.value = "$roleTag Device Voice • ${voiceProfile.displayName}"
            speakWithDeviceTts(cleanText, pitch, rate, languageCode, voiceProfile)
        }
    }

    private fun playElevenLabsFile(
        audioFile: File,
        voiceProfile: GirlVoiceProfile,
        token: Long,
        onFallback: () -> Unit
    ) {
        try {
            releaseMediaPlayer()
            activeTempAudioFile = audioFile
            val player = MediaPlayer().apply {
                setAudioAttributes(speechAudioAttributes)
                setDataSource(audioFile.absolutePath)
                setOnPreparedListener { mp ->
                    if (token != speechToken) {
                        releaseMediaPlayer()
                        return@setOnPreparedListener
                    }
                    _isSpeaking.value = true
                    _activeVoiceEngine.value = voiceProfile.elevenLabsVoiceLabel
                    mp.start()
                }
                setOnCompletionListener {
                    if (token == speechToken) {
                        _isSpeaking.value = false
                        val cb = activeSpeechCallback
                        activeSpeechCallback = null
                        releaseMediaPlayer()
                        mainHandler.post { cb?.invoke() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (token == speechToken) {
                        _isSpeaking.value = false
                        releaseMediaPlayer()
                        onFallback()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "MediaPlayer failed for ElevenLabs audio", e)
            _isSpeaking.value = false
            releaseMediaPlayer()
            onFallback()
        }
    }

    private fun speakWithDeviceTts(
        cleanText: String,
        pitch: Float,
        rate: Float,
        languageCode: String,
        voiceProfile: GirlVoiceProfile
    ) {
        if (!ttsReady) {
            pendingDeviceSpeak = PendingDeviceSpeak(cleanText, pitch, rate, languageCode, voiceProfile)
            return
        }

        val hasUrduChars = cleanText.any { it in '\u0600'..'\u06FF' }
        val hasHindiChars = cleanText.any { it in '\u0900'..'\u097F' }
        val effectiveLocale = when {
            hasHindiChars -> "hi-IN"
            hasUrduChars || languageCode.startsWith("ur") -> "ur-PK"
            else -> "en-US"
        }
        val activeVoiceLang = configureDeviceVoice(voiceProfile, effectiveLocale)

        val speakableText = when {
            hasUrduChars && activeVoiceLang != "ur" -> transliterateUrduToSpeakable(cleanText, voiceProfile)
            hasHindiChars && activeVoiceLang != "hi" -> transliterateDevanagariToSpeakable(cleanText, voiceProfile)
            else -> cleanText
        }

        val effectivePitch = if (voiceProfile.gender == VoiceGender.MALE) {
            minOf(pitch, voiceProfile.defaultPitch).coerceIn(0.76f, 0.96f)
        } else {
            maxOf(pitch, voiceProfile.defaultPitch).coerceIn(1.06f, 1.24f)
        }
        val effectiveRate = rate.coerceIn(0.88f, 1.12f)

        val engine = tts ?: return
        engine.setPitch(effectivePitch)
        engine.setSpeechRate(effectiveRate)

        val params = Bundle().apply {
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        val fallbackText = transliterateUrduToSpeakable(cleanText, voiceProfile)
        activeFallbackRetry = {
            try {
                engine.language = Locale.US
                engine.defaultVoice?.let { engine.voice = it }
                engine.setPitch(effectivePitch)
                engine.setSpeechRate(effectiveRate)
                val retryId = UUID.randomUUID().toString()
                activeUtteranceId = retryId
                val retryStatus = engine.speak(fallbackText, TextToSpeech.QUEUE_FLUSH, params, retryId)
                if (retryStatus == TextToSpeech.ERROR) {
                    _isSpeaking.value = false
                    val cb = activeSpeechCallback
                    activeSpeechCallback = null
                    mainHandler.post { cb?.invoke() }
                }
            } catch (_: Exception) {
                _isSpeaking.value = false
                val cb = activeSpeechCallback
                activeSpeechCallback = null
                mainHandler.post { cb?.invoke() }
            }
        }

        val utteranceId = UUID.randomUUID().toString()
        activeUtteranceId = utteranceId
        _isSpeaking.value = true
        val status = engine.speak(speakableText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (status == TextToSpeech.ERROR) {
            Log.w(TAG, "tts.speak returned ERROR for ${voiceProfile.displayName}; retrying on default local voice")
            activeFallbackRetry?.invoke()
            activeFallbackRetry = null
        }
    }

    private fun transliterateUrduToSpeakable(urduText: String, voiceProfile: GirlVoiceProfile): String {
        if (urduText == voiceProfile.switchAckUrdu) {
            return voiceProfile.switchAckRoman
        }
        val map = mapOf(
            'ا' to "a", 'آ' to "aa", 'أ' to "a", 'ب' to "b", 'پ' to "p", 'ت' to "t", 'ٹ' to "t",
            'ث' to "s", 'ج' to "j", 'چ' to "ch", 'ح' to "h", 'خ' to "kh", 'د' to "d", 'ڈ' to "d",
            'ذ' to "z", 'ر' to "r", 'ڑ' to "r", 'ز' to "z", 'ژ' to "zh", 'س' to "s", 'ش' to "sh",
            'ص' to "s", 'ض' to "z", 'ط' to "t", 'ظ' to "z", 'ع' to "a", 'غ' to "gh", 'ف' to "f",
            'ق' to "q", 'ک' to "k", 'گ' to "g", 'ل' to "l", 'م' to "m", 'ن' to "n", 'ں' to "n",
            'و' to "o", 'ہ' to "h", 'ھ' to "h", 'ء' to "", 'ی' to "i", 'ے' to "e", 'ئ' to "i",
            '؟' to "?", '،' to ",", '۔' to "."
        )
        val out = StringBuilder(urduText.length)
        for (ch in urduText) {
            out.append(map[ch] ?: ch)
        }
        return out.toString().ifBlank { voiceProfile.switchAckRoman }
    }

    private fun transliterateDevanagariToSpeakable(hindiText: String, voiceProfile: GirlVoiceProfile): String {
        val map = mapOf(
            'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ऊ' to "oo",
            'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
            'क' to "ka", 'ख' to "kha", 'ग' to "ga", 'घ' to "gha", 'च' to "cha", 'छ' to "chha",
            'ज' to "ja", 'झ' to "jha", 'ट' to "ta", 'ठ' to "tha", 'ड' to "da", 'ढ' to "dha",
            'त' to "ta", 'थ' to "tha", 'द' to "da", 'ध' to "dha", 'न' to "na", 'ण' to "na",
            'प' to "pa", 'फ' to "pha", 'ब' to "ba", 'भ' to "bha", 'म' to "ma", 'य' to "ya",
            'र' to "ra", 'ल' to "la", 'व' to "va", 'श' to "sha", 'ष' to "sha", 'स' to "sa", 'ह' to "ha",
            'ा' to "a", 'ि' to "i", 'ी' to "ee", 'ु' to "u", 'ू' to "oo", 'े' to "e", 'ै' to "ai",
            'ो' to "o", 'ौ' to "au", 'ं' to "n", 'ँ' to "n", 'ः' to "h", '्' to "", '।' to "."
        )
        val out = StringBuilder(hindiText.length)
        for (ch in hindiText) {
            out.append(map[ch] ?: ch)
        }
        return out.toString().ifBlank { voiceProfile.switchAckRoman }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            activeTempAudioFile?.delete()
        } catch (_: Exception) {
        }
        activeTempAudioFile = null
    }

    fun stopSpeaking() {
        speechToken++
        pendingDeviceSpeak = null
        activeFallbackRetry = null
        synthJob?.cancel()
        synthJob = null
        activeSpeechCallback = null
        activeUtteranceId = null
        releaseMediaPlayer()
        tts?.stop()
        _isSpeaking.value = false
    }

    fun isSpeechRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(
        localeTag: String = "ur-PK",
        onError: ((String) -> Unit)? = null,
        onFinalResult: (String) -> Unit
    ) {
        if (!isSpeechRecognitionAvailable()) {
            val msg = "Speech recognition service is not available on this device."
            _listenState.value = VoiceListenState.Error(msg)
            onError?.invoke(msg)
            return
        }
        stopSpeaking()
        stopListening()

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _listenState.value = VoiceListenState.Listening
                    _partialTranscript.value = ""
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _rmsLevel.value = normalized
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _rmsLevel.value = 0f
                }

                override fun onError(error: Int) {
                    _rmsLevel.value = 0f
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that — tap the orb or speak again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        else -> "Voice recognition unavailable right now (code $error)."
                    }
                    _listenState.value = VoiceListenState.Error(msg)
                    onError?.invoke(msg)
                }

                override fun onResults(results: Bundle?) {
                    _rmsLevel.value = 0f
                    _listenState.value = VoiceListenState.Idle
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    _partialTranscript.value = ""
                    if (spoken.isNotEmpty()) {
                        onFinalResult(spoken)
                    } else {
                        onError?.invoke("Didn't catch that — try speaking again.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    _partialTranscript.value = partial
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
            _listenState.value = VoiceListenState.Listening
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            val msg = e.localizedMessage ?: "Failed to start microphone."
            _listenState.value = VoiceListenState.Error(msg)
            onError?.invoke(msg)
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
            _rmsLevel.value = 0f
            if (_listenState.value is VoiceListenState.Listening) {
                _listenState.value = VoiceListenState.Idle
            }
        }
    }

    fun clearListenError() {
        if (_listenState.value is VoiceListenState.Error) {
            _listenState.value = VoiceListenState.Idle
        }
    }

    fun shutdown() {
        stopListening()
        stopSpeaking()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }
}
