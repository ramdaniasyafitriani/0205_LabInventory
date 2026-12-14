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
