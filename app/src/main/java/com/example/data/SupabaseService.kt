package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseVolunteer(
  val id: String,
  val displayName: String,
  val role: String,
  val campus: String,
  val isAvailable: Boolean,
  val availabilityStatus: String,
  val contactPhone: String,
  val contactWhatsapp: String,
  val contactEmail: String
)

@JsonClass(generateAdapter = true)
data class SupabaseChatSession(
  val id: String,
  val session_token: String,
  val volunteer_id: String,
  val created_at: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseChatMessage(
  val id: String? = null,
  val session_id: String,
  val sender: String,
  val content: String,
  val created_at: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseTestimonial(
  val id: String,
  val handle: String,
  val content: String,
  val category: String,
  val approved: Boolean,
  val reactionsCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class SupabaseAdvicePost(
  val id: String,
  val title: String,
  val body: String,
  val tag: String
)

@JsonClass(generateAdapter = true)
data class SupabaseVolunteerApplication(
  val id: String,
  val role: String,
  val campus: String,
  val contact: String,
  val bio: String
)

@JsonClass(generateAdapter = true)
data class TestimonialValueUpdate(
  val approved: Boolean
)

@JsonClass(generateAdapter = true)
data class VolunteerAvailabilityUpdate(
  val isAvailable: Boolean,
  val availabilityStatus: String
)

interface SupabaseApi {
  @GET("rest/v1/volunteers")
  suspend fun getVolunteers(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("select") select: String = "*"
  ): List<SupabaseVolunteer>

  @POST("rest/v1/chat_sessions")
  suspend fun createChatSession(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Body session: SupabaseChatSession
  ): retrofit2.Response<Unit>

  @POST("rest/v1/chat_messages")
  suspend fun createChatMessage(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Body message: SupabaseChatMessage
  ): retrofit2.Response<Unit>

  @GET("rest/v1/chat_messages")
  suspend fun getMessagesForSession(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("session_id") sessionId: String, // Use eq filter in PostgREST URL or standard query
    @Query("select") select: String = "*",
    @Query("order") order: String = "created_at.asc"
  ): List<SupabaseChatMessage>

  @GET("rest/v1/testimonials")
  suspend fun getTestimonials(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("approved") approvedFilter: String? = null,
    @Query("select") select: String = "*"
  ): List<SupabaseTestimonial>

  @PATCH("rest/v1/testimonials")
  suspend fun updateTestimonial(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("id") idFilter: String,
    @Body body: TestimonialValueUpdate,
    @Header("Prefer") prefer: String = "return=representation"
  ): retrofit2.Response<Unit>

  @DELETE("rest/v1/testimonials")
  suspend fun deleteTestimonial(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("id") idFilter: String
  ): retrofit2.Response<Unit>

  @GET("rest/v1/advice_posts")
  suspend fun getAdvicePosts(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("select") select: String = "*"
  ): List<SupabaseAdvicePost>

  @POST("rest/v1/advice_posts")
  suspend fun createAdvicePost(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Body post: SupabaseAdvicePost
  ): retrofit2.Response<Unit>

  @DELETE("rest/v1/advice_posts")
  suspend fun deleteAdvicePost(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("id") idFilter: String
  ): retrofit2.Response<Unit>

  @PATCH("rest/v1/volunteers")
  suspend fun updateVolunteerAvailability(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("id") idFilter: String,
    @Body body: VolunteerAvailabilityUpdate,
    @Header("Prefer") prefer: String = "return=representation"
  ): retrofit2.Response<Unit>

  @POST("rest/v1/volunteers")
  suspend fun createVolunteer(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Body volunteer: SupabaseVolunteer
  ): retrofit2.Response<Unit>

  @GET("rest/v1/volunteer_applications")
  suspend fun getVolunteerApplications(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("select") select: String = "*"
  ): List<SupabaseVolunteerApplication>

  @POST("rest/v1/volunteer_applications")
  suspend fun createVolunteerApplication(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Body application: SupabaseVolunteerApplication
  ): retrofit2.Response<Unit>

  @DELETE("rest/v1/volunteer_applications")
  suspend fun deleteVolunteerApplication(
    @Header("apikey") apiKey: String,
    @Header("Authorization") authHeader: String,
    @Query("id") idFilter: String
  ): retrofit2.Response<Unit>
}

object SupabaseClient {
  private val okHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BODY
    }
    OkHttpClient.Builder()
      .addInterceptor(logging)
      .connectTimeout(20, TimeUnit.SECONDS)
      .build()
  }

  val api: SupabaseApi? by lazy {
    val baseUrlRaw = try {
      BuildConfig.SUPABASE_URL
    } catch (e: Throwable) {
      ""
    }
    
    if (baseUrlRaw.isEmpty() || baseUrlRaw == "your_supabase_url_here" || baseUrlRaw == "SUPABASE_URL") {
      null
    } else {
      val baseUrl = if (baseUrlRaw.endsWith("/")) baseUrlRaw else "$baseUrlRaw/"
      try {
        Retrofit.Builder()
          .baseUrl(baseUrl)
          .client(okHttpClient)
          .addConverterFactory(MoshiConverterFactory.create())
          .build()
          .create(SupabaseApi::class.java)
      } catch (e: Exception) {
        null
      }
    }
  }
}
