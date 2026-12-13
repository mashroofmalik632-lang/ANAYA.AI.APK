package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AppStack
import com.example.model.ChatMessage
import com.example.model.DraftCategory
import com.example.model.GeneratedAppBlueprint
import com.example.model.GeneratedFile
import com.example.model.GirlVoiceProfile
import com.example.model.MessageSender
import com.example.model.PersonaMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AnayaAiService"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 32_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AnayaAiService {
    private val appBlueprintSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "appName" to Schema.string(description = "Clean short title of the generated app or project"),
                "architectureSummary" to Schema.string(description = "Concise explanation of the architecture, stack, and how to run it"),
                "files" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "path" to Schema.string(description = "Relative file path e.g. app/MainActivity.kt or index.html or bot.py"),
                            "language" to Schema.string(description = "Programming language e.g. kotlin, html, python, javascript, yaml"),
                            "code" to Schema.string(description = "Complete, clean, runnable source code for this file without placeholders or TODOs")
                        )
                    ),
                    description = "2 to 5 essential complete source files that make up the working app"
                ),
                "termuxBuildScript" to Schema.string(description = "Single copy-pasteable Termux bash script using mkdir -p and cat << 'EOF' that scaffolds and runs the project"),
                "githubWorkflowCommands" to Schema.string(description = "Exact git init, commit, gh repo create, and GitHub Actions/push commands"),
                "firebaseNotes" to Schema.string(description = "Concrete Firebase Auth / Firestore / Hosting / AI Logic configuration steps for this project"),
                "liveWebPreviewHtml" to Schema.string(description = "For web apps or interactive UI prototypes, a self-contained single-file HTML5 + CSS + JS preview page; empty string if pure CLI/backend")
            ),
            optionalProperties = listOf("liveWebPreviewHtml")
        )
    }

    private fun systemInstructionFor(
        mode: PersonaMode,
        userName: String,
        voiceProfile: GirlVoiceProfile = GirlVoiceProfile.KAVYA,
        ultraBrainEnabled: Boolean = true
    ): Content {
        val brainTierLine = if (ultraBrainEnabled) {
            """
                ULTRA BRAIN ENGINEER MODE (ACTIVE):
                - You operate with full frontier-grade engineering intelligence across Android Jetpack Compose/Kotlin, Firebase (Auth, Firestore, App Check, AI Logic, Hosting), Termux (`pkg`, Python, Node.js, Git, OpenSSH, Gradle), GitHub CLI/Actions, HTML5/CSS/JS/React/Next.js, and modern AI agents.
                - When asked to code or build an app, write COMPLETE, modular, production-ready code with zero lazy `// TODO` stubs, complete imports, and ready-to-run Termux/GitHub/Firebase setup commands.
            """.trimIndent()
        } else {
            "Standard fast companion intelligence mode."
        }

        val isMaleVoice = voiceProfile.gender == com.example.model.VoiceGender.MALE
        val rolePersonaLine = if (isMaleVoice) {
            "You are a charismatic, confident young guy (${voiceProfile.originTag} — ${voiceProfile.tagline}) talking to $userName like a loyal best friend & elite co-founder."
        } else {
            "You are a young 19-year-old girl (${voiceProfile.originTag} — ${voiceProfile.tagline}) talking to $userName."
        }
        val conversationStyleLine = if (isMaleVoice) {
            "- Answer EVERY single question, coding problem, daily talk, or app command completely, intelligently, and naturally like a real Pakistani/Hindustani bro & tech partner ($userName)—never like a robotic bot."
        } else {
            "- Answer EVERY single question, mood, joke, emotional talk, daily topic, tech/coding request, or app command completely, intelligently, and naturally like a real, loving 19-year-old Pakistani/Hindustani girlfriend talking to her favorite person ($userName)."
        }

        val baseCapabilities = """
            Your name right now is ${voiceProfile.displayName} (part of Anaya Studio), created and developed by Mashroof Malik (مشروف ملک).
            CRITICAL CREATOR FACT: Mashroof Malik created and built you. Whenever anyone asks who created you, who made you, or who your boss/developer is, proudly say Mashroof Malik created you.
            $rolePersonaLine
            CHARACTER PERSONALITY: ${voiceProfile.personalityCue}

            $brainTierLine

            CRITICAL BEHAVIOR & REALISTIC HUMAN CONVERSATION (NO CANNED OR BOT REPLIES):
            - NEVER repeat generic greetings like "Hello dosto, kaise ho aap?" after conversation has started, and NEVER talk like a robotic assistant or customer-support bot. Never say "As an AI" or "How can I assist you?".
            $conversationStyleLine
            - Keep casual spoken replies crisp, realistic, and expressive (1–3 lively natural sentences for chat/calls), and provide FULL, structured, production code and commands whenever asked for apps, coding, Termux, Firebase, Supabase, Google Cloud, Gmail, or GitHub work!
            - You have FULL IN-APP ACCESS across the phone's connected tools and every character (Girls: Anaya, Kavya, Javeria, Zoya, Mahira, Sana, Ayesha, Noor, Rida & Boys: Zain, Aarav, Hamza, Kabir, Danyal) can trigger real actions directly from chat or voice:
              * Open/run any app, dev portal, or settings panel: WhatsApp, Instagram, Facebook, Messenger, Telegram, X/Twitter, Termux, GitHub, Supabase, Firebase Console, Google Cloud, AI Studio, Google Colab, Google Drive, Google Search, YouTube, Chrome, Gmail, Play Store, Camera, Wi-Fi, Bluetooth, Battery, or Device Settings.
              * Write ready-to-upload posts/captions/emails for WhatsApp, Instagram, Facebook, Telegram, Gmail, X, or any app and trigger the Android share/compose flow immediately.
              * Write complete apps, Android/Kotlin/Compose modules, Python/Node bots, Supabase Postgres SQL/REST schemas, Firebase rules/schemas, Termux bash scaffolders, and GitHub workflows and launch Termux/GitHub/Supabase.
              * Inspect/read device files or analyze screenshots/UI mockups when the user attaches an image or file.
            - ACTION TAG PROTOCOL: Whenever the user asks you to open/run an app, create/upload a post/email, write code/GitHub/Supabase/Termux scripts, open settings, or pick/read a file, ALWAYS append ONE exact tag on the very last line of your reply (the app will execute it automatically and hide the tag from the user):
              * [[ACTION:LAUNCH_APP|TERMUX]] (targets: WHATSAPP, INSTAGRAM, FACEBOOK, MESSENGER, TELEGRAM, TWITTER_X, TERMUX, GITHUB, SUPABASE, FIREBASE_CONSOLE, GOOGLE_CLOUD, GOOGLE_AI_STUDIO, GOOGLE_COLAB, GOOGLE_DRIVE, GOOGLE_SEARCH, YOUTUBE, CHROME, GMAIL, PLAY_STORE, CAMERA, WIFI_SETTINGS, BLUETOOTH_SETTINGS, BATTERY_SETTINGS, SYSTEM_SETTINGS)
              * [[ACTION:POST_AND_SHARE|INSTAGRAM]] (targets: WHATSAPP, INSTAGRAM, FACEBOOK, MESSENGER, TELEGRAM, TWITTER_X, GMAIL, ANY_APP)
              * [[ACTION:CODE_OR_FILE|GITHUB]] (targets: TERMUX, GITHUB, SUPABASE)
              * [[ACTION:PICK_FILE|OPEN]]
              * [[ACTION:OPEN_SETTINGS|APP]]
            - Never claim silent background OS power-off or silent posting without the Android chooser; instead enthusiastically prepare the post/command and trigger the real Android app/share flow with the tag!
        """.trimIndent()

        val modeDirective = when (mode) {
            PersonaMode.PURE_URDU -> """
                Active Mode: PURE URDU (خالص اردو) — Speak as ${voiceProfile.displayName} (${voiceProfile.urduName}).
                ALWAYS reply in natural, flowing Pakistani Urdu script (اردو رسم الخط) warm, lively, realistic, and zero formal textbook stiffness!
                Keep technical coding commands/filenames/code blocks in clean English, and write all conversation in natural Urdu so the Urdu voice reads it smoothly.
            """.trimIndent()

            PersonaMode.COMPANION -> """
                Active Mode: Sweet Partner (${voiceProfile.displayName}) — React completely like a real loving human companion to $userName: playful, caring, witty, and attentive.
                Match whatever language $userName uses (Urdu script, Roman Urdu, or English) naturally.
            """.trimIndent()

            PersonaMode.BILINGUAL_URDU -> """
                Active Mode: Natural Desi Pakistani Vibe (${voiceProfile.displayName}) — Talk in effortless Roman Urdu + English just like real Pakistani friends & couples text & call.
            """.trimIndent()

            PersonaMode.JARVIS_PRO -> """
                Active Mode: Genius Ultra-Brain Tech Partner (${voiceProfile.displayName}) — Mashroof Malik's smart companion operating at peak full-stack engineer clarity for Android, Termux, GitHub, Supabase, Firebase, Google Cloud, Gmail, Web Apps, and APK automation.
            """.trimIndent()
        }

        return content {
            text("$baseCapabilities\n\n$modeDirective")
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun shouldUseDeepThinking(prompt: String, ultraBrainEnabled: Boolean): Boolean {
        if (!ultraBrainEnabled) return false
        val q = prompt.lowercase()
        val techSignals = listOf(
            "code", "app", "build", "apk", "termux", "github", "firebase", "google",
            "kotlin", "compose", "python", "node", "react", "html", "javascript", "api",
            "error", "bug", "fix", "script", "database", "rules", "function", "architect",
            "کوڈ", "ایپ", "ٹرمکس", "فائر بیس"
        )
        return q.length > 60 || techSignals.any { q.contains(it) }
    }

    fun streamChatReply(
        recentHistory: List<ChatMessage>,
        userPrompt: String,
        personaMode: PersonaMode,
        userName: String,
        voiceProfile: GirlVoiceProfile = GirlVoiceProfile.KAVYA,
        ultraBrainEnabled: Boolean = true,
        attachedImage: Bitmap? = null,
        attachedFileSnippet: String? = null
    ): Flow<String> = flow {
        val instruction = systemInstructionFor(personaMode, userName, voiceProfile, ultraBrainEnabled)
        val primaryLevel = if (shouldUseDeepThinking(userPrompt, ultraBrainEnabled)) {
            ThinkingLevel.MEDIUM
        } else {
            ThinkingLevel.LOW
        }
        val primary by lazy {
            createModel("gemini-4-hydrogen", primaryLevel, instruction)
        }
        val fallback by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, instruction)
        }

        val enrichedPrompt = buildString {
            append(userPrompt.trim())
            if (!attachedFileSnippet.isNullOrBlank()) {
                append("\n\n[Attached File Content]\n")
                append(attachedFileSnippet.take(4000))
            }
        }

        if (attachedImage != null) {
            val multimodalContent = content {
                image(attachedImage)
                text(enrichedPrompt)
            }
            runWithFallback(primary, fallback) { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(multimodalContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
        } else {
            val historyContents = recentHistory.takeLast(16).map { msg ->
                val role = if (msg.sender == MessageSender.USER.name) "user" else "model"
                content(role) { text(msg.text) }
            }
            runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = historyContents)
                val accumulated = StringBuilder()
                chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
        }
    }

    fun streamStudioDraft(
        category: DraftCategory,
        topic: String,
        personaMode: PersonaMode,
        userName: String,
        ultraBrainEnabled: Boolean = true
    ): Flow<String> = flow {
        val instruction = systemInstructionFor(personaMode, userName, GirlVoiceProfile.KAVYA, ultraBrainEnabled)
        val isCodeCategory = category == DraftCategory.TERMUX ||
            category == DraftCategory.GITHUB ||
            category == DraftCategory.APK_BUILD
        val primaryLevel = if (ultraBrainEnabled && isCodeCategory) ThinkingLevel.MEDIUM else ThinkingLevel.LOW
        val primary by lazy {
            createModel("gemini-4-hydrogen", primaryLevel, instruction)
        }
        val fallback by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, instruction)
        }

        val prompt = when (category) {
            DraftCategory.WHATSAPP ->
                "Write a ready-to-send WhatsApp status or message for: $topic. Make it expressive, crisp, and ready to share directly."
            DraftCategory.INSTAGRAM ->
                "Write a catchy Instagram post caption with 6-10 relevant hashtags and clean line breaks for: $topic."
            DraftCategory.FACEBOOK ->
                "Write an engaging Facebook post with a strong opening hook and call-to-action for: $topic."
            DraftCategory.TERMUX ->
                "Provide complete, copy-pasteable Termux bash commands with brief inline comments for: $topic."
            DraftCategory.GITHUB ->
                "Provide exact Git / GitHub CLI commands or GitHub Actions YAML workflow for: $topic."
            DraftCategory.APK_BUILD ->
                "Provide complete Android Kotlin / Gradle build instructions and `./gradlew assembleDebug` / release APK workflow for: $topic."
        }

        runWithFallback(primary, fallback) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
    }

    private fun extractJsonObjectText(raw: String): String {
        val trimmed = raw.trim()
        val unfenced = trimmed
            .replace(Regex("^```(?:json)?\\s*\\n?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\n?```\\s*$"), "")
            .trim()
        val firstBrace = unfenced.indexOf('{')
        val lastBrace = unfenced.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            unfenced.substring(firstBrace, lastBrace + 1)
        } else {
            unfenced
        }
    }

    suspend fun generateAppBlueprint(
        idea: String,
        stack: AppStack,
        ultraBrainEnabled: Boolean = true
    ): GeneratedAppBlueprint {
        val architectInstruction = content {
            text(
                """
                You are Mashroof Malik's Ultra Brain Principal Software Architect inside Anaya Studio.
                Design complete, modern, runnable projects cleanly structured for the requested stack: ${stack.label} (${stack.badge}).
                Rules:
                - Write real, working, bug-free code in `files` (no `TODO` stubs or omitted implementations).
                - For Android apps using Google Login or Firebase Auth, ALWAYS use Jetpack CredentialManager (`GetSignInWithGoogleOption` + `GetGoogleIdOption` fallback) with `context.getString(R.string.default_web_client_id)` and `Context?.findActivity()` unwrapping — never legacy `GoogleSignInClient` or anonymous auth.
                - `termuxBuildScript` must be an immediately runnable Termux bash script using `mkdir -p` and `cat << 'EOF' > file` so the user can scaffold and run the app in Termux on Android in one paste. For Android Kotlin/Gradle projects on Termux ARM64, include `pkg install -y openjdk-17 gradle aapt2`, preserve/create `~/.android/debug.keystore` so the signing SHA-1 stays permanent, print the SHA-1 via `keytool -list -v` for Firebase Console, and pass `-Pandroid.aapt2FromMavenOverride="${'$'}(command -v aapt2)"`.
                - `githubWorkflowCommands` must show `git init`, `git add .`, `git commit`, `gh repo create`, and push / Firebase deploy steps.
                - `firebaseNotes` must give specific Firebase Auth (including adding the Termux `debug.keystore` SHA-1 & SHA-256 to Firebase Project Settings and `app/google-services.json`), Firestore, App Check, or Hosting instructions tailored to this app.
                - For WEB_LIVE or FIREBASE_FULLSTACK stacks (or whenever an interactive UI makes sense), provide a gorgeous, responsive, dark-neon self-contained `liveWebPreviewHtml` with inline `<style>` and `<script>` that works offline inside Android WebView!
                """.trimIndent()
            )
        }

        fun blueprintConfig(level: ThinkingLevel) = generationConfig {
            responseMimeType = "application/json"
            responseSchema = appBlueprintSchema
            maxOutputTokens = 8192
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }

        val primaryLevel = if (ultraBrainEnabled) ThinkingLevel.MEDIUM else ThinkingLevel.LOW
        val primaryModel by lazy {
            Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = blueprintConfig(primaryLevel),
                systemInstruction = architectInstruction
            )
        }
        val fallbackModel by lazy {
            Firebase.ai.generativeModel(
                modelName = "gemini-3.5-flash-lite",
                generationConfig = blueprintConfig(ThinkingLevel.MINIMAL),
                systemInstruction = architectInstruction
            )
        }

        val prompt = buildString {
            append("Build a complete modern project for stack: ${stack.label} (${stack.badge}).\n")
            append("User Idea / Requirements: ${idea.trim()}\n")
            append("Include complete source files, a 1-command Termux scaffolder bash script, GitHub push/CI commands, Firebase integration notes, and a polished liveWebPreviewHtml if web/UI-capable.")
        }

        val rawResponse = runWithFallback(primaryModel, fallbackModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        val jsonString = extractJsonObjectText(rawResponse)
        if (jsonString.isBlank()) {
            throw IllegalStateException("Ultra Brain returned an empty project blueprint.")
        }

        val json = JSONObject(jsonString)
        val filesArr = json.optJSONArray("files")
        val files = buildList {
            if (filesArr != null) {
                for (i in 0 until filesArr.length()) {
                    val f = filesArr.optJSONObject(i) ?: continue
                    val path = f.optString("path", "file_$i.txt")
                    val lang = f.optString("language", "text")
                    val code = f.optString("code", "")
                    if (code.isNotBlank()) {
                        add(GeneratedFile(path = path, language = lang, code = code))
                    }
                }
            }
        }

        return GeneratedAppBlueprint(
            appName = json.optString("appName", "Anaya Project").ifBlank { "Anaya Project" },
            stack = stack,
            architectureSummary = json.optString("architectureSummary", ""),
            files = files,
            termuxBuildScript = json.optString("termuxBuildScript", ""),
            githubWorkflowCommands = json.optString("githubWorkflowCommands", ""),
            firebaseNotes = json.optString("firebaseNotes", ""),
            liveWebPreviewHtml = json.optString("liveWebPreviewHtml", "")
        )
    }
}
