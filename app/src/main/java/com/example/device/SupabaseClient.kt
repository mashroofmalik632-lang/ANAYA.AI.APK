package com.example.device

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class SupabaseHealthInfo(
    val configured: Boolean,
    val connected: Boolean,
    val projectHost: String,
    val discoveredTables: List<String>,
    val latencyMs: Long? = null,
    val statusDetail: String
)

class SupabaseClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/')

    private val anonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    fun isConfigured(): Boolean =
        baseUrl.startsWith("https://") &&
            baseUrl != "MY_SUPABASE_URL" &&
            anonKey.isNotEmpty() &&
            anonKey != "MY_SUPABASE_ANON_KEY"

    fun projectHost(): String =
        if (isConfigured()) baseUrl.removePrefix("https://") else "Not configured"

    suspend fun pingAndDiscoverTables(): Result<SupabaseHealthInfo> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.success(
                SupabaseHealthInfo(
                    configured = false,
                    connected = false,
                    projectHost = "Secrets missing",
                    discoveredTables = emptyList(),
                    statusDetail = "Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets and rebuild for live Postgres REST access."
                )
            )
        }

        val start = System.currentTimeMillis()
        return@withContext try {
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Accept", "application/openapi+json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@use Result.failure(
                        IllegalStateException("Supabase HTTP ${response.code}: ${body.take(180)}")
                    )
                }
                val tables = mutableListOf<String>()
                runCatching {
                    val paths = JSONObject(body).optJSONObject("paths")
                    if (paths != null) {
                        val keys = paths.keys()
                        while (keys.hasNext()) {
                            val k = keys.next().removePrefix("/")
                            if (k.isNotBlank() && !k.startsWith("rpc/")) {
                                tables.add(k)
                            }
                        }
                    }
                }
                Result.success(
                    SupabaseHealthInfo(
                        configured = true,
                        connected = true,
                        projectHost = projectHost(),
                        discoveredTables = tables.sorted(),
                        latencyMs = elapsed,
                        statusDetail = "Supabase REST connected (${elapsed}ms) • ${tables.size} table(s) discovered"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun queryTable(tableName: String, limit: Int = 15): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Configure SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets first.")
            )
        }
        val cleanTable = tableName.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        if (cleanTable.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid Supabase table name."))
        }
        return@withContext try {
            val encodedTable = URLEncoder.encode(cleanTable, "UTF-8")
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$encodedTable?select=*&limit=${limit.coerceIn(1, 50)}")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@use Result.failure(
                        IllegalStateException("HTTP ${response.code}: ${raw.take(220)}")
                    )
                }
                Result.success(raw.ifBlank { "[]" })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun insertRow(tableName: String, jsonPayload: String): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Configure SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets first.")
            )
        }
        val cleanTable = tableName.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        if (cleanTable.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid Supabase table name."))
        }
        val cleanJson = jsonPayload.trim()
        if (!cleanJson.startsWith("{") && !cleanJson.startsWith("[")) {
            return@withContext Result.failure(IllegalArgumentException("Payload must be valid JSON object or array."))
        }
        return@withContext try {
            val encodedTable = URLEncoder.encode(cleanTable, "UTF-8")
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$encodedTable")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(cleanJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@use Result.failure(
                        IllegalStateException("HTTP ${response.code}: ${raw.take(220)}")
                    )
                }
                Result.success(raw.ifBlank { "{\"status\":\"inserted\"}" })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
