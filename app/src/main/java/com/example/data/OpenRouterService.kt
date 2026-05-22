package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

@JsonClass(generateAdapter = true)
data class OpenRouterMessage(
  val role: String,
  val content: String
)

@JsonClass(generateAdapter = true)
data class OpenRouterRequest(
  val model: String,
  val messages: List<OpenRouterMessage>
)

@JsonClass(generateAdapter = true)
data class OpenRouterChoice(
  val message: OpenRouterMessage
)

@JsonClass(generateAdapter = true)
data class OpenRouterResponse(
  val choices: List<OpenRouterChoice>
)

interface OpenRouterApi {
  @POST("chat/completions")
  suspend fun getChatCompletion(
    @Header("Authorization") authorization: String,
    @Body request: OpenRouterRequest
  ): OpenRouterResponse
}

object OpenRouterClient {
  private val okHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BODY
    }
    OkHttpClient.Builder()
      .addInterceptor(logging)
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .build()
  }

  val api: OpenRouterApi by lazy {
    val baseUrlRaw = try {
      BuildConfig.OPENROUTER_BASE_URL
    } catch (e: Throwable) {
      "https://openrouter.ai/api/v1/"
    }
    val baseUrl = if (baseUrlRaw.endsWith("/")) baseUrlRaw else "$baseUrlRaw/"
    
    Retrofit.Builder()
      .baseUrl(baseUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create())
      .build()
      .create(OpenRouterApi::class.java)
  }
}
