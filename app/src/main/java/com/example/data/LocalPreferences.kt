package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalPreferences(context: Context) {
  private val prefs: SharedPreferences = context.getSharedPreferences("the_bench_prefs", Context.MODE_PRIVATE)

  private val _userNameState = MutableStateFlow(getUsername() ?: "")
  val userNameState: StateFlow<String> = _userNameState

  private val _isDarkModeState = MutableStateFlow(isDarkModeEnabled())
  val isDarkModeState: StateFlow<Boolean> = _isDarkModeState

  private val _isOnboardingCompleteState = MutableStateFlow(isOnboardingComplete())
  val isOnboardingCompleteState: StateFlow<Boolean> = _isOnboardingCompleteState

  private val _todayMoodState = MutableStateFlow(getTodayMood())
  val todayMoodState: StateFlow<Int?> = _todayMoodState

  private val _isVoiceOutputEnabledState = MutableStateFlow(isVoiceOutputEnabled())
  val isVoiceOutputEnabledState: StateFlow<Boolean> = _isVoiceOutputEnabledState

  private val _isVoiceInputEnabledState = MutableStateFlow(isVoiceInputEnabled())
  val isVoiceInputEnabledState: StateFlow<Boolean> = _isVoiceInputEnabledState

  fun isVoiceOutputEnabled(): Boolean {
    return prefs.getBoolean("is_voice_output_enabled", false)
  }

  fun setVoiceOutputEnabled(enabled: Boolean) {
    prefs.edit().putBoolean("is_voice_output_enabled", enabled).apply()
    _isVoiceOutputEnabledState.value = enabled
  }

  fun isVoiceInputEnabled(): Boolean {
    return prefs.getBoolean("is_voice_input_enabled", false)
  }

  fun setVoiceInputEnabled(enabled: Boolean) {
    prefs.edit().putBoolean("is_voice_input_enabled", enabled).apply()
    _isVoiceInputEnabledState.value = enabled
  }

  fun isDarkModeEnabled(): Boolean {
    return prefs.getBoolean("is_dark_mode", false)
  }

  fun setDarkModeEnabled(enabled: Boolean) {
    prefs.edit().putBoolean("is_dark_mode", enabled).apply()
    _isDarkModeState.value = enabled
  }

  fun isOnboardingComplete(): Boolean {
    return prefs.getBoolean("is_onboarding_complete", false)
  }

  fun setOnboardingComplete(complete: Boolean) {
    prefs.edit().putBoolean("is_onboarding_complete", complete).apply()
    _isOnboardingCompleteState.value = complete
  }

  fun getUsername(): String? {
    return prefs.getString("username", null)
  }

  fun setUsername(username: String) {
    prefs.edit().putString("username", username).apply()
    _userNameState.value = username
  }

  fun getTodayDateString(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
  }

  fun getTodayMood(): Int? {
    val dateStr = getTodayDateString()
    val savedDate = prefs.getString("mood_date", "")
    return if (savedDate == dateStr) {
      val mood = prefs.getInt("mood_value", -1)
      if (mood == -1) null else mood
    } else {
      null
    }
  }

  fun setTodayMood(score: Int) {
    val dateStr = getTodayDateString()
    prefs.edit()
      .putString("mood_date", dateStr)
      .putInt("mood_value", score)
      .apply()
    _todayMoodState.value = score
  }

  fun hasReactedToTestimonial(testimonialId: String): Boolean {
    val reactions = prefs.getStringSet("reacted_testimonials", emptySet()) ?: emptySet()
    return reactions.contains(testimonialId)
  }

  fun recordReaction(testimonialId: String) {
    val reactions = prefs.getStringSet("reacted_testimonials", emptySet()) ?: emptySet()
    val newReactions = reactions.toMutableSet()
    newReactions.add(testimonialId)
    prefs.edit().putStringSet("reacted_testimonials", newReactions).apply()
  }

  fun getChatHistory(): List<com.example.data.OpenRouterMessage> {
    val json = prefs.getString("chat_history", null) ?: return emptyList()
    return try {
      val moshi = com.squareup.moshi.Moshi.Builder().build()
      val type = com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.data.OpenRouterMessage::class.java)
      val adapter = moshi.adapter<List<com.example.data.OpenRouterMessage>>(type)
      adapter.fromJson(json) ?: emptyList()
    } catch (e: Exception) {
      emptyList()
    }
  }

  fun saveChatHistory(history: List<com.example.data.OpenRouterMessage>) {
    try {
      val moshi = com.squareup.moshi.Moshi.Builder().build()
      val type = com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.data.OpenRouterMessage::class.java)
      val adapter = moshi.adapter<List<com.example.data.OpenRouterMessage>>(type)
      val json = adapter.toJson(history)
      prefs.edit().putString("chat_history", json).apply()
    } catch (e: Exception) {
      // Ignore
    }
  }

  fun getSessionToken(): String? {
    return prefs.getString("session_token", null)
  }

  fun setSessionToken(token: String) {
    prefs.edit().putString("session_token", token).apply()
  }

  fun getLastFollowupScheduled(): Long {
    return prefs.getLong("last_followup_scheduled", 0L)
  }

  fun setLastFollowupScheduled(time: Long) {
    prefs.edit().putLong("last_followup_scheduled", time).apply()
  }

  fun getFollowupTriggerTime(): Long {
    return prefs.getLong("followup_trigger_time", 0L)
  }

  fun setFollowupTriggerTime(time: Long) {
    prefs.edit().putLong("followup_trigger_time", time).apply()
  }

  fun removeFollowupTriggerTime() {
    prefs.edit().remove("followup_trigger_time").apply()
  }

  fun clearAllData() {
    prefs.edit().clear().apply()
    _userNameState.value = ""
    _isOnboardingCompleteState.value = false
    _todayMoodState.value = null
  }
}
