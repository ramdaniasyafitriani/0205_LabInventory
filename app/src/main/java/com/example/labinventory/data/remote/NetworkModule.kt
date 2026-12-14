package com.example.labinventory.data.remote

import com.example.labinventory.BuildConfig
import com.example.labinventory.data.local.TokenDataStore
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val lenientBooleanDeserializer = JsonDeserializer<Boolean> { json: JsonElement?, _: Type?, _: JsonDeserializationContext? ->
        when {
            json == null || json.isJsonNull -> false
            json.isJsonPrimitive -> {
                val prim = json.asJsonPrimitive
                when {
                    prim.isBoolean -> prim.asBoolean
                    prim.isNumber -> prim.asInt != 0
                    prim.isString -> when (prim.asString.trim().lowercase()) {
                        "true", "1", "yes" -> true
                        else -> false
                    }
                    else -> false
                }
            }
            else -> false
        }
    }

    fun createApiService(tokenDataStore: TokenDataStore): ApiService {
        val baseUrl = BuildConfig.BASE_URL
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenDataStore))
            .authenticator(TokenAuthenticator(baseUrl, tokenDataStore))
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val gson = GsonBuilder()
            .registerTypeAdapter(Boolean::class.java, lenientBooleanDeserializer)
            .registerTypeAdapter(Boolean::class.javaPrimitiveType, lenientBooleanDeserializer)
            .create()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    fun toFullImageUrl(photoPath: String?): String? {
        if (photoPath.isNullOrBlank()) return null
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath
        }
        val cleanPath = if (photoPath.startsWith("/")) photoPath else "/$photoPath"
        return "${BuildConfig.SERVER_URL.trimEnd('/')}$cleanPath"
    }
}