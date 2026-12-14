package com.example.labinventory.data.remote

import com.example.labinventory.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TokenAuthenticator(
    private val baseUrl: String,
    private val tokenDataStore: TokenDataStore
) : Authenticator {

    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            runBlocking { tokenDataStore.clearSession() }
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        return synchronized(this) {
            runBlocking {
                val currentToken = tokenDataStore.getAccessToken()
                val sentToken = response.request.header("Authorization")
                    ?.removePrefix("Bearer ")
                    ?.trim()

                if (!currentToken.isNullOrBlank() && currentToken != sentToken) {
                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                val refreshToken = tokenDataStore.getRefreshToken()
                if (refreshToken.isNullOrBlank()) {
                    tokenDataStore.clearSession()
                    return@runBlocking null
                }

                val newTokens = requestNewTokens(refreshToken)
                if (newTokens != null) {
                    tokenDataStore.updateTokens(newTokens.first, newTokens.second)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.first}")
                        .build()
                } else {
                    tokenDataStore.clearSession()
                    null
                }
            }
        }
    }

    private fun requestNewTokens(refreshToken: String): Pair<String, String>? {
        return try {
            val jsonBody = JSONObject().put("refreshToken", refreshToken).toString()
            val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
            val req = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/auth/refresh")
                .post(body)
                .build()

            refreshClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return null
                val raw = res.body?.string() ?: return null
                val root = JSONObject(raw)
                if (!root.optBoolean("success", false)) return null
                val data = root.optJSONObject("data") ?: return null
                val newAccess = data.optString("accessToken", "")
                val newRefresh = data.optString("refreshToken", refreshToken)
                if (newAccess.isBlank()) null else newAccess to newRefresh
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}