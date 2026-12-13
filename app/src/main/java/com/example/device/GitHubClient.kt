package com.example.device

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "GitHubClient"

data class GitHubRepoSummary(
    val fullName: String,
    val owner: String,
    val name: String,
    val description: String,
    val language: String,
    val stars: Int,
    val htmlUrl: String,
    val cloneUrl: String,
    val defaultBranch: String
)

class GitHubClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun searchRepositories(query: String): Result<List<GitHubRepoSummary>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a repo topic or username."))
        }
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val request = Request.Builder()
                .url("https://api.github.com/search/repositories?q=$encoded&sort=stars&order=desc&per_page=8")
                .addHeader("Accept", "application/vnd.github+json")
                .addHeader("User-Agent", "Anaya-Android-Studio")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty().take(160)
                    return@withContext Result.failure(IllegalStateException("GitHub HTTP ${response.code}: $body"))
                }
                val json = JSONObject(response.body?.string().orEmpty())
                val items = json.optJSONArray("items") ?: JSONArray()
                Result.success(parseRepoArray(items))
            }
        } catch (e: Exception) {
            Log.w(TAG, "GitHub search failed", e)
            Result.failure(e)
        }
    }

    suspend fun fetchUserRepositories(username: String): Result<List<GitHubRepoSummary>> = withContext(Dispatchers.IO) {
        val cleanUser = username.trim().removePrefix("@")
        if (cleanUser.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a GitHub username."))
        }
        try {
            val encoded = URLEncoder.encode(cleanUser, "UTF-8")
            val request = Request.Builder()
                .url("https://api.github.com/users/$encoded/repos?sort=updated&per_page=8")
                .addHeader("Accept", "application/vnd.github+json")
                .addHeader("User-Agent", "Anaya-Android-Studio")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body?.string().orEmpty().take(160)
                    return@withContext Result.failure(IllegalStateException("GitHub HTTP ${response.code}: $body"))
                }
                val items = JSONArray(response.body?.string().orEmpty())
                Result.success(parseRepoArray(items))
            }
        } catch (e: Exception) {
            Log.w(TAG, "GitHub user repos fetch failed", e)
            Result.failure(e)
        }
    }

    suspend fun fetchRepoReadme(owner: String, repo: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$owner/$repo/readme")
                .addHeader("Accept", "application/vnd.github.raw+json")
                .addHeader("User-Agent", "Anaya-Android-Studio")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("README unavailable (HTTP ${response.code})"))
                }
                val text = response.body?.string().orEmpty().take(4500)
                Result.success(text)
            }
        } catch (e: Exception) {
            Log.w(TAG, "GitHub README fetch failed", e)
            Result.failure(e)
        }
    }

    private fun parseRepoArray(items: JSONArray): List<GitHubRepoSummary> {
        val list = mutableListOf<GitHubRepoSummary>()
        for (i in 0 until items.length()) {
            val obj = items.optJSONObject(i) ?: continue
            val ownerObj = obj.optJSONObject("owner")
            val ownerLogin = ownerObj?.optString("login", "").orEmpty()
            val name = obj.optString("name", "")
            val fullName = obj.optString("full_name", "$ownerLogin/$name")
            list.add(
                GitHubRepoSummary(
                    fullName = fullName,
                    owner = ownerLogin,
                    name = name,
                    description = obj.optString("description", "").takeIf { it != "null" }.orEmpty(),
                    language = obj.optString("language", "").takeIf { it != "null" && it.isNotBlank() } ?: "Code",
                    stars = obj.optInt("stargazers_count", 0),
                    htmlUrl = obj.optString("html_url", "https://github.com/$fullName"),
                    cloneUrl = obj.optString("clone_url", "https://github.com/$fullName.git"),
                    defaultBranch = obj.optString("default_branch", "main")
                )
            )
        }
        return list
    }
}
