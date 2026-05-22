package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class DailyRoomProperties(
  val exp: Long
)

@JsonClass(generateAdapter = true)
data class DailyRoomRequest(
  val privacy: String = "private",
  val properties: DailyRoomProperties
)

@JsonClass(generateAdapter = true)
data class DailyRoomResponse(
  val url: String,
  val name: String
)

interface DailyApi {
  @POST("v1/rooms")
  suspend fun createRoom(
    @Header("Authorization") authHeader: String,
    @Body request: DailyRoomRequest
  ): DailyRoomResponse
}

object DailyClient {
  private val okHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BODY
    }
    OkHttpClient.Builder()
      .addInterceptor(logging)
      .connectTimeout(15, TimeUnit.SECONDS)
      .build()
  }

  val api: DailyApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.daily.co/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create())
      .build()
      .create(DailyApi::class.java)
  }
}
