package com.example.voice

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.model.GirlVoiceProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "ElevenLabsTtsClient"
private const val ELEVENLABS_TTS_URL = "https://api.elevenlabs.io/v1/text-to-speech"
private const val ELEVENLABS_VOICES_URL = "https://api.elevenlabs.io/v1/voices"
private const val ELEVENLABS_SHARED_VOICES_URL = "https://api.elevenlabs.io/v1/shared-voices"
private const val PLACEHOLDER_KEY = "MY_ELEVENLABS_API_KEY"

enum class VoiceGenderFilter(val label: String) {
    ALL("All Voices"),
    FEMALE("Girls"),
    MALE("Boys")
}

data class ElevenLabsVoiceOption(
    val voiceId: String,
    val name: String,
    val category: String,
    val accent: String,
    val gender: String,
    val description: String
)

class ElevenLabsTtsClient(context: Context) {
    private val cacheDir = context.applicationContext.cacheDir
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val apiKey: String
        get() = BuildConfig.ELEVENLABS_API_KEY.trim()

    fun isConfigured(): Boolean =
        apiKey.isNotEmpty() && apiKey != PLACEHOLDER_KEY

    suspend fun fetchFemaleVoices(): Result<List<ElevenLabsVoiceOption>> =
        fetchVoicesCatalog(VoiceGenderFilter.FEMALE)

    suspend fun fetchVoicesCatalog(
        genderFilter: VoiceGenderFilter = VoiceGenderFilter.ALL
    ): Result<List<ElevenLabsVoiceOption>> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("ELEVENLABS_API_KEY is not configured in AI Studio Secrets.")
            )
        }
        return@withContext try {
            val request = Request.Builder()
                .url(ELEVENLABS_VOICES_URL)
                .addHeader("xi-api-key", apiKey)
                .addHeader("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty().take(180)
                    return@use Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                }
                val json = JSONObject(response.body?.string().orEmpty())
                val arr = json.optJSONArray("voices")
                val list = mutableListOf<ElevenLabsVoiceOption>()
                if (arr != null) {
                    val knownMaleNames = setOf(
                        "adam", "antoni", "arnold", "bill", "brian", "callum", "charlie", "chris",
                        "clyde", "daniel", "dave", "drew", "eric", "ethan", "fin", "george", "harry",
                        "james", "jeremy", "joseph", "josh", "liam", "michael", "patrick", "paul",
                        "roger", "sam", "thomas", "will", "arjun", "kabir", "rohan", "vikram", "zain", "aarav"
                    )
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val labels = item.optJSONObject("labels")
                        val rawName = item.optString("name", "")
                        val lowerName = rawName.lowercase()
                        val rawGender = labels?.optString("gender", "").orEmpty().lowercase()
                        val accent = labels?.optString("accent", "").orEmpty()
                        val age = labels?.optString("age", "").orEmpty()
                        val desc = labels?.optString("description", "").orEmpty()
                        val rawDesc = item.optString("description", "")
                        val combinedDesc = "$desc $rawDesc".lowercase()

                        val inferredMale = rawGender == "male" ||
                            combinedDesc.contains("male voice") ||
                            combinedDesc.contains("man's voice") ||
                            combinedDesc.contains("young man") ||
                            knownMaleNames.any { m ->
                                lowerName == m || lowerName.startsWith("$m ") || lowerName.contains("($m)")
                            }
                        val resolvedGender = when {
                            rawGender == "female" -> "female"
                            rawGender == "male" -> "male"
                            inferredMale -> "male"
                            else -> "female"
                        }

                        val passesFilter = when (genderFilter) {
                            VoiceGenderFilter.ALL -> true
                            VoiceGenderFilter.FEMALE -> resolvedGender == "female"
                            VoiceGenderFilter.MALE -> resolvedGender == "male"
                        }
                        if (passesFilter) {
                            list.add(
                                ElevenLabsVoiceOption(
                                    voiceId = item.optString("voice_id"),
                                    name = rawName,
                                    category = item.optString("category", "premade"),
                                    accent = accent.ifBlank { age.ifBlank { "Multilingual" } },
                                    gender = resolvedGender,
                                    description = desc.ifBlank { rawDesc }
                                )
                            )
                        }
                    }
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch ElevenLabs voices", e)
            Result.failure(e)
        }
    }

    suspend fun searchUnlimitedSharedVoices(
        query: String,
        genderFilter: VoiceGenderFilter = VoiceGenderFilter.ALL
    ): Result<List<ElevenLabsVoiceOption>> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Add ELEVENLABS_API_KEY in AI Studio Secrets to search unlimited community voices.")
            )
        }
        return@withContext try {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val genderParam = when (genderFilter) {
                VoiceGenderFilter.FEMALE -> "&gender=female"
                VoiceGenderFilter.MALE -> "&gender=male"
                VoiceGenderFilter.ALL -> ""
            }
            val url = "$ELEVENLABS_SHARED_VOICES_URL?search=$encodedQuery$genderParam&page_size=25"
            val request = Request.Builder()
                .url(url)
                .addHeader("xi-api-key", apiKey)
                .addHeader("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty().take(180)
                    return@use Result.failure(IllegalStateException("HTTP ${response.code}: $body"))
                }
                val json = JSONObject(response.body?.string().orEmpty())
                val arr = json.optJSONArray("voices")
                val list = mutableListOf<ElevenLabsVoiceOption>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val voiceId = item.optString("voice_id")
                        if (voiceId.isBlank()) continue
                        val name = item.optString("name", "Community Voice")
                        val gender = item.optString("gender", "").lowercase().ifBlank { "unisex" }
                        val accent = item.optString("accent", "").ifBlank {
                            item.optString("language", "Multilingual")
                        }
                        val category = item.optString("category", "community")
                        val desc = item.optString("description", "")
                        list.add(
                            ElevenLabsVoiceOption(
                                voiceId = voiceId,
                                name = name,
                                category = category,
                                accent = accent,
                                gender = gender,
                                description = desc
                            )
                        )
                    }
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Shared ElevenLabs voice search failed", e)
            Result.failure(e)
        }
    }

    suspend fun searchSharedFemaleVoiceId(query: String): String? =
        searchUnlimitedSharedVoices(query, VoiceGenderFilter.FEMALE)
            .getOrNull()
            ?.firstOrNull { it.name.contains(query, ignoreCase = true) }
            ?.voiceId

    suspend fun synthesizeToFile(
        text: String,
        voiceProfile: GirlVoiceProfile,
        overrideVoiceId: String? = null
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("ELEVENLABS_API_KEY is not configured in AI Studio Secrets.")
            )
        }

        val candidateVoiceIds = listOfNotNull(
            overrideVoiceId?.takeIf { it.isNotBlank() },
            voiceProfile.elevenLabsVoiceId
        ).distinct()

        val models = listOf("eleven_v3", "eleven_multilingual_v2", "eleven_turbo_v2_5")
        var lastError: Throwable? = null
        for (targetVoiceId in candidateVoiceIds) {
            for (modelId in models) {
                val attempt = executeTtsRequest(text, voiceProfile, targetVoiceId, modelId)
                if (attempt.isSuccess) return@withContext attempt
                lastError = attempt.exceptionOrNull()
                val msg = lastError?.message.orEmpty()
                if (msg.contains("HTTP 401") || msg.contains("HTTP 429") || msg.contains("quota")) {
                    return@withContext Result.failure(lastError ?: IllegalStateException("ElevenLabs synthesis failed."))
                }
                if (msg.contains("HTTP 404") || msg.contains("voice_not_found") || msg.contains("voice_limit_reached")) {
                    Log.w(TAG, "ElevenLabs voice $targetVoiceId unavailable ($msg), switching to fallback voice ID…")
                    break
                }
                Log.w(TAG, "ElevenLabs model $modelId failed ($msg), trying next model…")
            }
        }
        Result.failure(lastError ?: IllegalStateException("ElevenLabs synthesis failed."))
    }

    private fun executeTtsRequest(
        text: String,
        voiceProfile: GirlVoiceProfile,
        voiceId: String,
        modelId: String
    ): Result<File> {
        return try {
            val payload = JSONObject().apply {
                put("text", text.take(1800))
                put("model_id", modelId)
                put(
                    "voice_settings",
                    JSONObject().apply {
                        put("stability", voiceProfile.elevenStability.toDouble())
                        put("similarity_boost", voiceProfile.elevenSimilarity.toDouble())
                        put("style", voiceProfile.elevenStyle.toDouble())
                        put("use_speaker_boost", true)
                    }
                )
            }

            val url = "$ELEVENLABS_TTS_URL/$voiceId?output_format=mp3_44100_128&optimize_streaming_latency=2"
            val request = Request.Builder()
                .url(url)
                .addHeader("xi-api-key", apiKey)
                .addHeader("Accept", "audio/mpeg")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty().take(240)
                    return Result.failure(
                        IllegalStateException("ElevenLabs HTTP ${response.code}: $errorBody")
                    )
                }
                val bytes = response.body?.bytes()
                if (bytes == null || bytes.isEmpty()) {
                    return Result.failure(IllegalStateException("ElevenLabs returned empty audio."))
                }
                val outFile = File(cacheDir, "eleven_${voiceProfile.name.lowercase()}_${System.currentTimeMillis()}.mp3")
                outFile.writeBytes(bytes)
                Result.success(outFile)
            }
        } catch (e: Exception) {
            Log.w(TAG, "ElevenLabs request failed", e)
            Result.failure(e)
        }
    }
}
