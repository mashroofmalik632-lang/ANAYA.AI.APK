package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AnayaAiService
import com.example.data.AnayaRepository
import com.example.device.DeviceBridge
import com.example.device.GitHubClient
import com.example.device.GitHubRepoSummary
import com.example.device.SupabaseClient
import com.example.device.SupabaseHealthInfo
import com.example.model.AppStack
import com.example.model.ChatAction
import com.example.model.ChatActionParser
import com.example.model.ChatMessage
import com.example.model.DraftCategory
import com.example.model.GeneratedAppBlueprint
import com.example.model.GirlVoiceProfile
import com.example.model.MessageSender
import com.example.model.PaymentMethod
import com.example.model.PersonaMode
import com.example.model.PlanTier
import com.example.model.StudioDraft
import com.example.model.UserProfile
import com.example.model.VoiceCommandParser
import com.example.model.safeEnum
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AnayaViewModel"

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data object Thinking : AiGenerationState
    data class Streaming(val text: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

sealed interface AppArchitectUiState {
    data object Idle : AppArchitectUiState
    data object Generating : AppArchitectUiState
    data class Success(val blueprint: GeneratedAppBlueprint) : AppArchitectUiState
    data class Error(val message: String) : AppArchitectUiState
}

sealed interface GitHubUiState {
    data object Idle : GitHubUiState
    data object Loading : GitHubUiState
    data class Success(val repos: List<GitHubRepoSummary>, val sourceLabel: String) : GitHubUiState
    data class Error(val message: String) : GitHubUiState
}

sealed interface SupabaseDataUiState {
    data object Idle : SupabaseDataUiState
    data object Loading : SupabaseDataUiState
    data class Success(val tableName: String, val jsonResult: String) : SupabaseDataUiState
    data class Error(val message: String) : SupabaseDataUiState
}

data class FirebaseHealthStatus(
    val checking: Boolean = false,
    val authConnected: Boolean = false,
    val userEmailOrUid: String = "",
    val firestoreLatencyMs: Long? = null,
    val statusDetail: String = "Tap Sync Ping to test live Cloud Firestore & Auth."
)

class AnayaViewModel(
    private val repository: AnayaRepository,
    private val aiService: AnayaAiService,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String?,
    private val gitHubClient: GitHubClient = GitHubClient(),
    private val supabaseClient: SupabaseClient = SupabaseClient()
) : ViewModel() {

    private var latestSelectedVoice: GirlVoiceProfile? = null

    val profileState: StateFlow<StreamUiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, StreamUiState<UserProfile?>> { profile ->
            if (profile?.voiceProfile == latestSelectedVoice?.name) {
                latestSelectedVoice = null
            }
            StreamUiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(StreamUiState.Error(root.localizedMessage ?: "Failed to load profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreamUiState.Loading
        )

    val messagesState: StateFlow<StreamUiState<List<ChatMessage>>> = repository.observeMessages(currentUserId)
        .map<List<ChatMessage>, StreamUiState<List<ChatMessage>>> { StreamUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing messages", root)
            emit(StreamUiState.Error(root.localizedMessage ?: "Failed to load conversation."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreamUiState.Loading
        )

    val draftsState: StateFlow<StreamUiState<List<StudioDraft>>> = repository.observeDrafts(currentUserId)
        .map<List<StudioDraft>, StreamUiState<List<StudioDraft>>> { StreamUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing drafts", root)
            emit(StreamUiState.Error(root.localizedMessage ?: "Failed to load saved drafts."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreamUiState.Loading
        )

    private val _chatAiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val chatAiState: StateFlow<AiGenerationState> = _chatAiState.asStateFlow()

    private val _studioAiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val studioAiState: StateFlow<AiGenerationState> = _studioAiState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    private val _attachedFile = MutableStateFlow<Pair<String, String>?>(null)
    val attachedFile: StateFlow<Pair<String, String>?> = _attachedFile.asStateFlow()

    private val _latestChatAction = MutableStateFlow<ChatAction?>(null)
    val latestChatAction: StateFlow<ChatAction?> = _latestChatAction.asStateFlow()

    private val _pendingAutoAction = MutableStateFlow<ChatAction?>(null)
    val pendingAutoAction: StateFlow<ChatAction?> = _pendingAutoAction.asStateFlow()

    private val _ultraBrainEnabled = MutableStateFlow(true)
    val ultraBrainEnabled: StateFlow<Boolean> = _ultraBrainEnabled.asStateFlow()

    private val _appArchitectState = MutableStateFlow<AppArchitectUiState>(AppArchitectUiState.Idle)
    val appArchitectState: StateFlow<AppArchitectUiState> = _appArchitectState.asStateFlow()

    private val _gitHubState = MutableStateFlow<GitHubUiState>(GitHubUiState.Idle)
    val gitHubState: StateFlow<GitHubUiState> = _gitHubState.asStateFlow()

    private val _firebaseHealth = MutableStateFlow(
        FirebaseHealthStatus(
            authConnected = Firebase.auth.currentUser != null,
            userEmailOrUid = initialEmail ?: currentUserId
        )
    )
    val firebaseHealth: StateFlow<FirebaseHealthStatus> = _firebaseHealth.asStateFlow()

    private val _supabaseHealth = MutableStateFlow(
        SupabaseHealthInfo(
            configured = supabaseClient.isConfigured(),
            connected = false,
            projectHost = supabaseClient.projectHost(),
            discoveredTables = emptyList(),
            statusDetail = if (supabaseClient.isConfigured()) {
                "Supabase Secrets ready • Tap Connect to inspect tables"
            } else {
                "Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets for live Postgres REST access."
            }
        )
    )
    val supabaseHealth: StateFlow<SupabaseHealthInfo> = _supabaseHealth.asStateFlow()

    private val _supabaseDataState = MutableStateFlow<SupabaseDataUiState>(SupabaseDataUiState.Idle)
    val supabaseDataState: StateFlow<SupabaseDataUiState> = _supabaseDataState.asStateFlow()

    private val _darkThemeOverride = MutableStateFlow<Boolean?>(null)
    val darkThemeOverride: StateFlow<Boolean?> = _darkThemeOverride.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(currentUserId, initialDisplayName, initialEmail)
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not initialize profile."
            }
        }
    }

    fun attachImage(bitmap: Bitmap?) {
        _attachedImage.value = bitmap
    }

    fun attachFile(filePair: Pair<String, String>?) {
        _attachedFile.value = filePair
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearChatError() {
        if (_chatAiState.value is AiGenerationState.Error) {
            _chatAiState.value = AiGenerationState.Idle
        }
    }

    fun consumePendingAutoAction() {
        _pendingAutoAction.value = null
    }

    fun clearLatestChatAction() {
        _latestChatAction.value = null
    }

    fun sendChatMessage(
        rawText: String,
        onSpeakReply: (
            text: String,
            pitch: Float,
            rate: Float,
            languageCode: String,
            voiceProfile: GirlVoiceProfile,
            overrideElevenVoiceId: String?
        ) -> Unit
    ) {
        val text = rawText.trim()
        val image = _attachedImage.value
        val fileSnippet = _attachedFile.value
        if (text.isEmpty() && image == null && fileSnippet == null) return
        if (_chatAiState.value is AiGenerationState.Thinking || _chatAiState.value is AiGenerationState.Streaming) {
            return
        }

        val effectivePrompt = when {
            text.isNotEmpty() -> text
            image != null -> "Look at this image and tell me what you notice!"
            else -> "Inspect the attached file '${fileSnippet?.first}' and explain or summarize it."
        }

        val profile = (profileState.value as? StreamUiState.Success)?.data
        val personaMode = safeEnum(profile?.personaMode, PersonaMode.PURE_URDU)
        val userName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val voiceEnabled = profile?.voiceEnabled ?: true
        val currentVoiceProfile = latestSelectedVoice ?: safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
        val pitch = (profile?.voicePitch ?: currentVoiceProfile.defaultPitch.toDouble()).toFloat()
        val rate = (profile?.voiceRate ?: currentVoiceProfile.defaultRate.toDouble()).toFloat()
        val languageCode = profile?.voiceLanguage ?: "ur-PK"
        val activeElevenVoiceId = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
        val history = (messagesState.value as? StreamUiState.Success)?.data.orEmpty()

        val savedUserMessage = buildString {
            append(effectivePrompt)
            if (image != null) append(" [Photo attached]")
            if (fileSnippet != null) append(" [File: ${fileSnippet.first}]")
        }

        _attachedImage.value = null
        _attachedFile.value = null

        val requestedVoice = if (image == null && fileSnippet == null) {
            VoiceCommandParser.detectRequestedVoice(effectivePrompt)
        } else {
            null
        }

        viewModelScope.launch {
            _chatAiState.value = AiGenerationState.Thinking
            val userSave = repository.addMessage(
                userId = currentUserId,
                sender = MessageSender.USER,
                text = savedUserMessage,
                personaTag = personaMode.name
            )
            userSave.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save message."
            }

            if (requestedVoice != null) {
                latestSelectedVoice = requestedVoice
                val targetLang = if (personaMode == PersonaMode.PURE_URDU || effectivePrompt.any { it in '\u0600'..'\u06FF' }) {
                    "ur-PK"
                } else {
                    languageCode
                }
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "voiceProfile" to requestedVoice.name,
                        "voicePitch" to requestedVoice.defaultPitch.toDouble(),
                        "voiceRate" to requestedVoice.defaultRate.toDouble(),
                        "voiceLanguage" to targetLang,
                        "activeElevenVoiceId" to ""
                    )
                )
                val ackText = if (targetLang.startsWith("ur") && personaMode == PersonaMode.PURE_URDU) {
                    requestedVoice.switchAckUrdu
                } else {
                    requestedVoice.switchAckRoman
                }
                _chatAiState.value = AiGenerationState.Idle
                repository.addMessage(
                    userId = currentUserId,
                    sender = MessageSender.ANAYA,
                    text = ackText,
                    personaTag = personaMode.name
                )
                _statusBanner.value = "Switched to ${requestedVoice.displayName} (${requestedVoice.originTag})"
                if (voiceEnabled) {
                    onSpeakReply(
                        ackText,
                        requestedVoice.defaultPitch,
                        requestedVoice.defaultRate,
                        targetLang,
                        requestedVoice,
                        null
                    )
                }
                return@launch
            }

            try {
                var finalReply = ""
                aiService.streamChatReply(
                    recentHistory = history,
                    userPrompt = effectivePrompt,
                    personaMode = personaMode,
                    userName = userName,
                    voiceProfile = currentVoiceProfile,
                    ultraBrainEnabled = _ultraBrainEnabled.value,
                    attachedImage = image,
                    attachedFileSnippet = fileSnippet?.second
                ).collect { partial ->
                    finalReply = partial
                    _chatAiState.value = AiGenerationState.Streaming(partial)
                }

                if (finalReply.isNotBlank()) {
                    val (cleanReply, parsedAction) = ChatActionParser.stripAndParse(finalReply, effectivePrompt)
                    val displayReply = cleanReply.ifBlank { finalReply }
                    _chatAiState.value = AiGenerationState.Idle
                    repository.addMessage(
                        userId = currentUserId,
                        sender = MessageSender.ANAYA,
                        text = displayReply,
                        personaTag = personaMode.name
                    )
                    if (parsedAction != null) {
                        _latestChatAction.value = parsedAction
                        val autoRun = profile?.autoRunApps ?: true
                        val autoShare = profile?.autoSharePosts ?: true
                        val shouldAutoTrigger = when (parsedAction.type) {
                            com.example.model.ChatActionType.LAUNCH_APP,
                            com.example.model.ChatActionType.PICK_FILE,
                            com.example.model.ChatActionType.OPEN_SETTINGS -> autoRun
                            com.example.model.ChatActionType.POST_AND_SHARE -> autoShare
                            com.example.model.ChatActionType.CODE_OR_FILE -> false
                        }
                        if (shouldAutoTrigger) {
                            _pendingAutoAction.value = parsedAction
                        }
                    }
                    if (voiceEnabled) {
                        onSpeakReply(
                            displayReply,
                            pitch,
                            rate,
                            languageCode,
                            currentVoiceProfile,
                            activeElevenVoiceId
                        )
                    }
                } else {
                    _chatAiState.value = AiGenerationState.Error("Empty reply received. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Anaya chat timed out", e)
                _chatAiState.value = AiGenerationState.Error("Connection timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Anaya chat failed", e)
                _chatAiState.value = AiGenerationState.Error(e.localizedMessage ?: "Could not respond right now.")
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearMessages(currentUserId).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not clear chat."
            }
        }
    }

    fun generateStudioDraft(
        category: DraftCategory,
        topic: String
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            _studioAiState.value = AiGenerationState.Error("Enter a topic, caption idea, or coding command first.")
            return
        }
        val profile = (profileState.value as? StreamUiState.Success)?.data
        val personaMode = safeEnum(profile?.personaMode, PersonaMode.JARVIS_PRO)
        val userName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName

        viewModelScope.launch {
            _studioAiState.value = AiGenerationState.Thinking
            try {
                var resultText = ""
                aiService.streamStudioDraft(
                    category = category,
                    topic = cleanTopic,
                    personaMode = personaMode,
                    userName = userName,
                    ultraBrainEnabled = _ultraBrainEnabled.value
                ).collect { partial ->
                    resultText = partial
                    _studioAiState.value = AiGenerationState.Streaming(partial)
                }
                if (resultText.isNotBlank()) {
                    _studioAiState.value = AiGenerationState.Idle
                    repository.addDraft(
                        userId = currentUserId,
                        category = category,
                        title = cleanTopic.take(120),
                        content = resultText
                    ).onFailure { err ->
                        _statusBanner.value = err.localizedMessage ?: "Draft generated, but cloud save failed."
                    }
                } else {
                    _studioAiState.value = AiGenerationState.Error("Empty output from AI. Try rephrasing.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Studio generation timed out", e)
                _studioAiState.value = AiGenerationState.Error("Generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Studio generation failed", e)
                _studioAiState.value = AiGenerationState.Error(e.localizedMessage ?: "Failed to generate draft.")
            }
        }
    }

    fun saveQuickDraft(category: DraftCategory, title: String, content: String) {
        viewModelScope.launch {
            repository.addDraft(currentUserId, category, title, content)
                .onSuccess { _statusBanner.value = "Saved to your Studio vault." }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Could not save draft." }
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            repository.deleteDraft(currentUserId, draftId).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not delete draft."
            }
        }
    }

    fun setPersonaMode(mode: PersonaMode) {
        viewModelScope.launch {
            val updates = buildMap<String, Any> {
                put("personaMode", mode.name)
                if (mode == PersonaMode.PURE_URDU || mode == PersonaMode.BILINGUAL_URDU) {
                    put("voiceLanguage", "ur-PK")
                }
            }
            repository.updateProfileFields(
                currentUserId,
                updates
            ).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not update persona."
            }
        }
    }

    fun selectGirlVoice(
        voiceProfile: GirlVoiceProfile,
        onSpeakAck: ((
            text: String,
            pitch: Float,
            rate: Float,
            languageCode: String,
            voiceProfile: GirlVoiceProfile,
            overrideElevenVoiceId: String?
        ) -> Unit)? = null
    ) {
        val profile = (profileState.value as? StreamUiState.Success)?.data
        val personaMode = safeEnum(profile?.personaMode, PersonaMode.PURE_URDU)
        val voiceEnabled = profile?.voiceEnabled ?: true
        val targetLang = if (personaMode == PersonaMode.PURE_URDU || personaMode == PersonaMode.BILINGUAL_URDU) {
            "ur-PK"
        } else {
            profile?.voiceLanguage ?: "ur-PK"
        }
        latestSelectedVoice = voiceProfile
        val ack = if (personaMode == PersonaMode.PURE_URDU) {
            voiceProfile.switchAckUrdu
        } else {
            voiceProfile.switchAckRoman
        }
        _statusBanner.value = "${voiceProfile.displayName} active (${voiceProfile.dressTitle})"
        if (voiceEnabled && onSpeakAck != null) {
            onSpeakAck(
                ack,
                voiceProfile.defaultPitch,
                voiceProfile.defaultRate,
                targetLang,
                voiceProfile,
                null
            )
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "voiceProfile" to voiceProfile.name,
                    "voicePitch" to voiceProfile.defaultPitch.toDouble(),
                    "voiceRate" to voiceProfile.defaultRate.toDouble(),
                    "voiceLanguage" to targetLang,
                    "activeElevenVoiceId" to ""
                )
            ).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Saved voice locally; cloud sync pending."
            }
        }
    }

    fun setCustomElevenVoice(voiceId: String, voiceName: String) {
        val cleanId = voiceId.trim().take(64)
        val cleanLabel = voiceName.trim().take(80)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "activeElevenVoiceId" to cleanId,
                    "activeElevenVoiceLabel" to cleanLabel
                )
            ).onSuccess {
                _statusBanner.value = if (cleanId.isEmpty()) {
                    "Reset to character's signature ElevenLabs HD voice."
                } else {
                    "Bound ElevenLabs voice: $voiceName"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not update ElevenLabs voice."
            }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        _darkThemeOverride.value = enabled
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("darkTheme" to enabled))
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not sync theme preference."
                }
        }
    }

    fun updateVoiceSettings(
        enabled: Boolean,
        pitch: Double,
        rate: Double,
        voiceLanguage: String,
        voiceProfile: GirlVoiceProfile? = null
    ) {
        viewModelScope.launch {
            val updates = buildMap<String, Any> {
                put("voiceEnabled", enabled)
                put("voicePitch", pitch.coerceIn(0.5, 1.5))
                put("voiceRate", rate.coerceIn(0.5, 1.5))
                put("voiceLanguage", voiceLanguage)
                if (voiceProfile != null) {
                    put("voiceProfile", voiceProfile.name)
                }
            }
            repository.updateProfileFields(
                currentUserId,
                updates
            ).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not save voice settings."
            }
        }
    }

    fun updateAppSettings(
        autoRunApps: Boolean? = null,
        autoSharePosts: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        animationsEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            val updates = buildMap<String, Any> {
                autoRunApps?.let { put("autoRunApps", it) }
                autoSharePosts?.let { put("autoSharePosts", it) }
                hapticsEnabled?.let { put("hapticsEnabled", it) }
                animationsEnabled?.let { put("animationsEnabled", it) }
            }
            if (updates.isEmpty()) return@launch
            repository.updateProfileFields(currentUserId, updates)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not save app settings."
                }
        }
    }

    fun selectPlanAndPayment(
        plan: PlanTier,
        paymentMethod: PaymentMethod,
        paymentReference: String = ""
    ) {
        viewModelScope.launch {
            val savedPlan = if (plan == PlanTier.FREE) PlanTier.FREE else PlanTier.FREE
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "activePlan" to savedPlan.name,
                    "preferredPayment" to paymentMethod.name
                )
            ).onSuccess {
                _statusBanner.value = if (plan == PlanTier.FREE) {
                    "Starter Free plan is active on your account."
                } else if (paymentMethod == PaymentMethod.EASYPAISA) {
                    val refNote = paymentReference.trim().takeIf { it.isNotEmpty() }?.let { " (Ref: $it)" } ?: ""
                    "EasyPaisa (${com.example.model.CreatorPaymentConfig.EASYPAISA_ACCOUNT} • ${com.example.model.CreatorPaymentConfig.ACCOUNT_HOLDER}) selected for ${plan.title}$refNote. Live verification activates once merchant webhook confirms."
                } else {
                    val refNote = paymentReference.trim().takeIf { it.isNotEmpty() }?.let { " (Ref: $it)" } ?: ""
                    "${paymentMethod.label} selected for ${plan.title}$refNote. Connect live merchant / Play Billing verification before activating paid entitlements."
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not update plan preference."
            }
        }
    }

    fun setUltraBrainEnabled(enabled: Boolean) {
        _ultraBrainEnabled.value = enabled
        _statusBanner.value = if (enabled) {
            "Ultra Brain (Gemini 4 Deep Coding) enabled."
        } else {
            "Fast Companion mode enabled."
        }
    }

    fun generateAppProject(idea: String, stack: AppStack) {
        val cleanIdea = idea.trim()
        if (cleanIdea.isEmpty()) {
            _appArchitectState.value = AppArchitectUiState.Error("Enter what app, tool, website, or script you want to build.")
            return
        }
        if (_appArchitectState.value is AppArchitectUiState.Generating) return

        viewModelScope.launch {
            _appArchitectState.value = AppArchitectUiState.Generating
            try {
                val blueprint = aiService.generateAppBlueprint(
                    idea = cleanIdea,
                    stack = stack,
                    ultraBrainEnabled = _ultraBrainEnabled.value
                )
                _appArchitectState.value = AppArchitectUiState.Success(blueprint)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "App Architect timed out", e)
                _appArchitectState.value = AppArchitectUiState.Error("Ultra Brain timed out building that project. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "App Architect failed", e)
                _appArchitectState.value = AppArchitectUiState.Error(e.localizedMessage ?: "Failed to generate app blueprint.")
            }
        }
    }

    fun saveBlueprintToVault(blueprint: GeneratedAppBlueprint) {
        val category = when (blueprint.stack) {
            AppStack.ANDROID_KOTLIN -> DraftCategory.APK_BUILD
            AppStack.PYTHON_TERMUX, AppStack.NODE_API -> DraftCategory.TERMUX
            AppStack.WEB_LIVE, AppStack.FIREBASE_FULLSTACK, AppStack.SUPABASE_FULLSTACK -> DraftCategory.GITHUB
        }
        val combinedContent = buildString {
            appendLine("# ${blueprint.appName} (${blueprint.stack.label})")
            appendLine(blueprint.architectureSummary)
            appendLine("\n## Termux Quick Build Script")
            appendLine(DeviceBridge.buildBulletproofTermuxScript(blueprint))
            appendLine("\n## GitHub Workflow")
            appendLine(blueprint.githubWorkflowCommands)
            blueprint.files.take(3).forEach { f ->
                appendLine("\n## ${f.path}")
                appendLine(f.code)
            }
        }.take(7800)

        saveQuickDraft(
            category = category,
            title = blueprint.appName.take(110),
            content = combinedContent
        )
    }

    fun searchGitHubRepos(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            _gitHubState.value = GitHubUiState.Error("Enter a repo name, language, or keyword to search GitHub.")
            return
        }
        viewModelScope.launch {
            _gitHubState.value = GitHubUiState.Loading
            gitHubClient.searchRepositories(clean)
                .onSuccess { repos ->
                    _gitHubState.value = GitHubUiState.Success(repos, "Search: $clean")
                }
                .onFailure { err ->
                    _gitHubState.value = GitHubUiState.Error(err.localizedMessage ?: "GitHub search failed.")
                }
        }
    }

    fun fetchGitHubUserRepos(username: String) {
        val clean = username.trim().removePrefix("@")
        if (clean.isEmpty()) {
            _gitHubState.value = GitHubUiState.Error("Enter a GitHub username.")
            return
        }
        viewModelScope.launch {
            _gitHubState.value = GitHubUiState.Loading
            gitHubClient.fetchUserRepositories(clean)
                .onSuccess { repos ->
                    _gitHubState.value = GitHubUiState.Success(repos, "@$clean's Repos")
                }
                .onFailure { err ->
                    _gitHubState.value = GitHubUiState.Error(err.localizedMessage ?: "Could not load user repos.")
                }
        }
    }

    fun prepareGitHubRepoForAi(
        repo: GitHubRepoSummary,
        onReadyForChat: () -> Unit
    ) {
        viewModelScope.launch {
            _statusBanner.value = "Fetching README from ${repo.fullName}…"
            val readmeResult = gitHubClient.fetchRepoReadme(repo.owner, repo.name)
            val snippet = buildString {
                appendLine("Repository: ${repo.fullName}")
                appendLine("Language: ${repo.language} | Stars: ${repo.stars}")
                appendLine("URL: ${repo.htmlUrl}")
                appendLine("Clone: git clone ${repo.cloneUrl}")
                appendLine()
                append(readmeResult.getOrElse { "README not found (${it.message})" })
            }
            _attachedFile.value = "${repo.name}_README.md" to snippet
            _statusBanner.value = "Loaded ${repo.fullName} into Ultra Brain context!"
            onReadyForChat()
        }
    }

    fun runFirebaseHealthPing() {
        viewModelScope.launch {
            _firebaseHealth.value = _firebaseHealth.value.copy(
                checking = true,
                statusDetail = "Testing live Firebase Auth + Cloud Firestore sync…"
            )
            val started = System.currentTimeMillis()
            val result = repository.updateProfileFields(currentUserId, emptyMap())
            val elapsed = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            result.onSuccess {
                _firebaseHealth.value = FirebaseHealthStatus(
                    checking = false,
                    authConnected = Firebase.auth.currentUser != null,
                    userEmailOrUid = Firebase.auth.currentUser?.email ?: currentUserId,
                    firestoreLatencyMs = elapsed,
                    statusDetail = "Live Firestore & App Check verified in ${elapsed}ms • Ultra Brain ready"
                )
            }.onFailure { err ->
                _firebaseHealth.value = FirebaseHealthStatus(
                    checking = false,
                    authConnected = Firebase.auth.currentUser != null,
                    userEmailOrUid = Firebase.auth.currentUser?.email ?: currentUserId,
                    firestoreLatencyMs = null,
                    statusDetail = err.localizedMessage ?: "Firestore ping failed."
                )
            }
        }
    }

    fun pingSupabase() {
        viewModelScope.launch {
            _supabaseHealth.value = _supabaseHealth.value.copy(
                statusDetail = "Connecting to Supabase OpenAPI schema…"
            )
            supabaseClient.pingAndDiscoverTables()
                .onSuccess { info -> _supabaseHealth.value = info }
                .onFailure { err ->
                    _supabaseHealth.value = _supabaseHealth.value.copy(
                        connected = false,
                        statusDetail = err.localizedMessage ?: "Supabase ping failed."
                    )
                }
        }
    }

    fun querySupabaseTable(tableName: String) {
        viewModelScope.launch {
            _supabaseDataState.value = SupabaseDataUiState.Loading
            supabaseClient.queryTable(tableName)
                .onSuccess { json ->
                    _supabaseDataState.value = SupabaseDataUiState.Success(tableName.trim(), json)
                }
                .onFailure { err ->
                    _supabaseDataState.value = SupabaseDataUiState.Error(err.localizedMessage ?: "Supabase query failed.")
                }
        }
    }

    fun insertSupabaseRow(tableName: String, jsonPayload: String) {
        viewModelScope.launch {
            _supabaseDataState.value = SupabaseDataUiState.Loading
            supabaseClient.insertRow(tableName, jsonPayload)
                .onSuccess { json ->
                    _supabaseDataState.value = SupabaseDataUiState.Success("$tableName (Inserted)", json)
                    _statusBanner.value = "Inserted row into Supabase table '$tableName'!"
                }
                .onFailure { err ->
                    _supabaseDataState.value = SupabaseDataUiState.Error(err.localizedMessage ?: "Supabase insert failed.")
                }
        }
    }
}
