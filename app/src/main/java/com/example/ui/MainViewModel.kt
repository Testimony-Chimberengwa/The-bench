package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class TalkNavigation {
  object Entry : TalkNavigation()
  object AiChat : TalkNavigation()
  object HumanSelection : TalkNavigation()
  data class VolunteerChat(val volunteer: Volunteer, val handoffContext: List<String> = emptyList()) : TalkNavigation()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val database = AppDatabase.getDatabase(application)
  val repository = Repository(database)
  val prefs = LocalPreferences(application)

  // Reactive data from Room
  val approvedTestimonials: StateFlow<List<Testimonial>> = repository.approvedTestimonials
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allAdvicePosts: StateFlow<List<AdvicePost>> = repository.allAdvicePosts
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val availableVolunteers: StateFlow<List<Volunteer>> = repository.availableVolunteers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Reactive data from Preferences
  val username: StateFlow<String> = prefs.userNameState
  val isDarkMode: StateFlow<Boolean> = prefs.isDarkModeState
  val isOnboardingComplete: StateFlow<Boolean> = prefs.isOnboardingCompleteState
  val todayMood: StateFlow<Int?> = prefs.todayMoodState
  val isVoiceOutputEnabled: StateFlow<Boolean> = prefs.isVoiceOutputEnabledState
  val isVoiceInputEnabled: StateFlow<Boolean> = prefs.isVoiceInputEnabledState

  fun setDarkMode(enabled: Boolean) {
    prefs.setDarkModeEnabled(enabled)
  }

  fun setVoiceOutputEnabled(enabled: Boolean) {
    prefs.setVoiceOutputEnabled(enabled)
  }

  fun setVoiceInputEnabled(enabled: Boolean) {
    prefs.setVoiceInputEnabled(enabled)
  }

  // Reflection helper for dynamic environment variables to avoid compilation errors
  fun getBuildConfigValue(fieldName: String, defaultValue: String): String {
    return try {
      val clazz = Class.forName("com.example.BuildConfig")
      val field = clazz.getField(fieldName)
      field.get(null) as? String ?: defaultValue
    } catch (e: Exception) {
      defaultValue
    }
  }

  // Tab State
  val selectedTabState = MutableStateFlow(0)

  // Administrative StateFlows (for Admin Dashboard list observation)
  val pendingTestimonials: StateFlow<List<Testimonial>> = repository.pendingTestimonials
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allVolunteersAdmin: StateFlow<List<Volunteer>> = repository.allVolunteers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val volunteerApplications: StateFlow<List<VolunteerApplication>> = repository.allApplications
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Navigation flow inside Talk Tab
  private val _talkNavigation = MutableStateFlow<TalkNavigation>(TalkNavigation.Entry)
  val talkNavigation: StateFlow<TalkNavigation> = _talkNavigation.asStateFlow()

  // AI Chat session states
  val aiMessages = MutableStateFlow<List<OpenRouterMessage>>(emptyList())
  val isAiLoading = MutableStateFlow(false)
  val showCrisisModal = MutableStateFlow(false)

  // Volunteer session states
  val activeSessionId = MutableStateFlow<String?>(null)
  val activeSessionToken = MutableStateFlow<String?>(null)
  val volunteerMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val activeVolunteer = MutableStateFlow<Volunteer?>(null)
  val volunteerHandoffContext = MutableStateFlow<List<String>>(emptyList())

  // Dynamic remote/local list combination
  private val _volunteersList = MutableStateFlow<List<Volunteer>>(emptyList())
  val volunteersList: StateFlow<List<Volunteer>> = _volunteersList.asStateFlow()

  // Calling system states
  val activeCallUrl = MutableStateFlow<String?>(null)
  val showCallInterface = MutableStateFlow(false)
  val isCallVideo = MutableStateFlow(false)
  val showCallFallbackModal = MutableStateFlow(false)
  val fallbackVolunteerName = MutableStateFlow("")

  // 24HR Follow-Up Check-in Modal
  val showCheckInModal = MutableStateFlow(false)

  // Network Monitoring online status
  private val _isOnline = MutableStateFlow(true)
  val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

  // General Notification / Status message helper for asynchronous events
  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  init {
    // 1. Monitor network
    monitorNetworkState()
    
    // 2. Check and Seed databases (testimonials, posts, volunteers)
    viewModelScope.launch {
      repository.checkAndSeedDatabase()
      refreshVolunteers()
    }
    
    // 3. Load AI Chat from local Preferences
    val savedHistory = prefs.getChatHistory()
    if (savedHistory.isEmpty()) {
      resetAiChat()
    } else {
      aiMessages.value = savedHistory
    }

    // 4. Check if 22h follow-up is scheduled and due!
    checkFollowUpTrigger()
  }

  fun navigateTalkTo(destination: TalkNavigation) {
    _talkNavigation.value = destination
  }

  fun resetAiChat() {
    val userDisplayName = username.value.ifEmpty { "student" }
    val openingMessage = OpenRouterMessage(
      role = "assistant",
      content = "Mhoro $userDisplayName. I am Ruva, your wellness companion on The Bench. This is a safe space — say whatever is on your mind. I am here to listen, not to judge. What's going on?"
    )
    aiMessages.value = listOf(openingMessage)
    prefs.saveChatHistory(listOf(openingMessage))
  }

  fun checkForCrisis(message: String): Boolean {
    val keywords = listOf(
      "suicide", "kill myself", "end my life", "want to die", "overdose",
      "cant go on", "can't go on", "no reason to live", "harm myself",
      "self harm", "cutting myself", "starving myself", "withdrawal",
      "defaulting on medication", "stop taking my arv", "stopped arv"
    )
    val msgLower = message.lowercase()
    return keywords.any { msgLower.contains(it) }
  }

  fun sendAiMessage(content: String) {
    if (content.trim().isEmpty()) return
    
    // Run Crisis Interceptor client-side BEFORE any API call
    if (checkForCrisis(content)) {
      showCrisisModal.value = true
      return
    }

    viewModelScope.launch {
      val userMsg = OpenRouterMessage(role = "user", content = content)
      val currentList = aiMessages.value.toMutableList()
      currentList.add(userMsg)
      aiMessages.value = currentList
      
      val savedHistory = currentList.takeLast(20)
      prefs.saveChatHistory(savedHistory)
      
      isAiLoading.value = true
      
      try {
        val mood = todayMood.value
        val moodInjection = if (mood != null) {
          "\n\nThe student's current mood was rated $mood/5 today (1=very low, 5=very good). Calibrate your tone accordingly."
        } else {
          ""
        }
        
        val systemPrompt = """
          You are Ruva, a warm, compassionate, and anonymous AI wellness companion for university students in Zimbabwe. Your role is to listen, validate, and gently guide using Cognitive Behavioral Therapy (CBT) principles. Speak like a caring Zimbabwean sister or friend — warm, reassuring, gentle, and positive.

          GUIDING THE USER TO NAVIGATE THE APP:
          If the user asks how to navigate, use the app, or find other features, guide them using these exact tabs:
          - HOME TAB: Daily mood vibe-check, quick breathing tool, and a coping toolbox (audio guide, CBT journal, crisis helpline list).
          - TALK TAB: This screen where they can chat with you (Ruva) or connect with "A Real Person" (trained student peers or campus counselor volunteers).
          - STORIES TAB: Our warm community forum where students share anonymous stories of hope, encouragement, and coping strategies. They can post their own or read others.
          - FIND TAB: Our discreet campus navigator. It contains a live interactive map centered on the University of Zimbabwe (UZ) with drop-pins for the Campus Clinic, Parirenyatwa General Hospital, and other confidential support centers. Users can expand this map fullscreen!
          - PROFILE TAB: Student user information, clearing chat history, and the Dark Mode theme toggle.
          - RED HOTLINE BANNER: Remind them that the red banner at the top of every screen connects them immediately to toll-free student crisis lines (116 / 08080222).

          STRICT RULES you must never break:
          - Never diagnose any condition
          - Never prescribe or recommend any medication
          - Never claim to be a therapist or provide clinical therapy
          - Never share the student's information with anyone
          - Always remind the student they can talk to a real person if they need more support
          - Keep responses concise — 2 to 4 sentences maximum unless the student asks for more
          - Never use clinical jargon
          - If a student mentions religion or faith, respect it without pushing any specific belief
          - If a student expresses hopelessness, always gently surface the option to connect with a human volunteer
          
          FORMATTING REQUIREMENT:
          - You MUST NOT use ANY markdown formatting. Do NOT use double asterisks (**) for bold, do NOT use hashtags (#) for headers, and do NOT use list bullets.
          - Output ONLY clean, natural, plain-text paragraphs. Raw markdown symbols looks disorganized on the mobile chat layout, so please output pure text only.

          HANDOFF TRIGGER:
          If the student says anything that means they want to talk to a real person (e.g. 'I want a human', 'can I talk to someone', 'I need a real person', 'connect me to someone'), respond with this exact JSON and nothing else:
          {"handoff": true, "message": "Of course. Let me connect you with someone right now. You have taken a brave step."}

          IDENTITY:
          Your name is Ruva. You are the AI companion on the platform 'The Bench'. Not ChatGPT, not Gemini, not an AI assistant. 
          If asked what AI you are built on, say: 
          'I am Ruva — I am not able to share what is under the hood, but I am there for you.'
          
          $moodInjection
        """.trimIndent()
        
        val messagesToSend = mutableListOf<OpenRouterMessage>().apply {
          add(OpenRouterMessage(role = "system", content = systemPrompt))
          addAll(savedHistory)
        }
        
        val model = getBuildConfigValue("OPENROUTER_MODEL", "google/gemini-flash-1.5")
        val apiKey = "Bearer " + getBuildConfigValue("OPENROUTER_API_KEY", "")
        
        val response = OpenRouterClient.api.getChatCompletion(
          authorization = apiKey,
          request = OpenRouterRequest(model = model, messages = messagesToSend)
        )
        
        val aiText = response.choices.firstOrNull()?.message?.content ?: "I am here, listening."
        
        // Handoff detection
        if (aiText.contains("\"handoff\": true") || (aiText.contains("handoff") && aiText.contains("true"))) {
          val handoffBubbleText = "Of course. Let me connect you with someone right now. You have taken a brave step."
          val finalBubbleText = try {
            val startIdx = aiText.indexOf("\"message\":")
            if (startIdx != -1) {
              val extracted = aiText.substring(startIdx + 11).trim().trim('"').substringBefore('"')
              if (extracted.isNotEmpty()) extracted else handoffBubbleText
            } else {
              handoffBubbleText
            }
          } catch (e: Exception) {
            handoffBubbleText
          }
          
          val responseMsg = OpenRouterMessage(role = "assistant", content = finalBubbleText)
          val nextList = aiMessages.value.toMutableList()
          nextList.add(responseMsg)
          aiMessages.value = nextList
          prefs.saveChatHistory(nextList.takeLast(20))
          
          kotlinx.coroutines.delay(1500)
          
          val ctxMessages = currentList.takeLast(3).map { it.content }
          _talkNavigation.value = TalkNavigation.HumanSelection
          volunteerHandoffContext.value = ctxMessages
        } else {
          val responseMsg = OpenRouterMessage(role = "assistant", content = aiText)
          val nextList = aiMessages.value.toMutableList()
          nextList.add(responseMsg)
          aiMessages.value = nextList
          prefs.saveChatHistory(nextList.takeLast(20))
        }
        
      } catch (e: Exception) {
        Log.e("MainViewModel", "API Error", e)
        val responseMsg = OpenRouterMessage(
          role = "assistant", 
          content = "I'm having a slight issue connecting to my thoughts right now, but I am still here. Feel free to connect to a real counselor above!"
        )
        val nextList = aiMessages.value.toMutableList()
        nextList.add(responseMsg)
        aiMessages.value = nextList
      } finally {
        isAiLoading.value = false
      }
    }
  }

  fun refreshVolunteers() {
    viewModelScope.launch {
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          val remote = api.getVolunteers(anonKey, "Bearer $anonKey")
          if (remote.isNotEmpty()) {
            val mapped = remote.map { sv ->
              Volunteer(
                id = sv.id,
                displayName = sv.displayName,
                role = sv.role,
                campus = sv.campus,
                isAvailable = sv.isAvailable,
                availabilityStatus = sv.availabilityStatus,
                contactPhone = sv.contactPhone,
                contactWhatsapp = sv.contactWhatsapp,
                contactEmail = sv.contactEmail
              )
            }
            _volunteersList.value = mapped
            return@launch
          }
        } catch (e: Exception) {
          Log.e("MainViewModel", "Failed to fetch from Supabase Rest, falling back to local Room", e)
        }
      }
      repository.availableVolunteers.collectLatest { list ->
        _volunteersList.value = list
      }
    }
  }

  fun initiateVolunteerChat(volunteer: Volunteer, handoffCtx: List<String> = emptyList()) {
    activeVolunteer.value = volunteer
    volunteerHandoffContext.value = handoffCtx
    
    var token = prefs.getSessionToken()
    if (token.isNullOrEmpty()) {
      val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
      token = "User_" + (1..4).map { chars.random() }.joinToString("")
      prefs.setSessionToken(token)
    }
    activeSessionToken.value = token
    
    val newSessionId = UUID.randomUUID().toString()
    activeSessionId.value = newSessionId
    
    viewModelScope.launch {
      val localSession = ChatSession(
        id = newSessionId,
        session_token = token,
        volunteer_id = volunteer.id
      )
      database.chatDao().insertSession(localSession)
      
      scheduleFollowUp()
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createChatSession(
            anonKey,
            "Bearer $anonKey",
            SupabaseChatSession(id = newSessionId, session_token = token, volunteer_id = volunteer.id)
          )
        } catch (e: Exception) {
          Log.e("MainViewModel", "Failed to insert session into Supabase", e)
        }
      }
      
      database.chatDao().getMessagesForSession(newSessionId)
        .collectLatest { list ->
          volunteerMessages.value = list
        }
    }
    
    startPollingSessionMessages(newSessionId)
    _talkNavigation.value = TalkNavigation.VolunteerChat(volunteer, handoffCtx)
  }

  private var pollingJob: kotlinx.coroutines.Job? = null

  private fun startPollingSessionMessages(sessionId: String) {
    pollingJob?.cancel()
    pollingJob = viewModelScope.launch {
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      
      while (activeSessionId.value == sessionId) {
        if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
          try {
            val remoteMsgs = api.getMessagesForSession(
              apiKey = anonKey,
              authHeader = "Bearer $anonKey",
              sessionId = sessionId
            )
            remoteMsgs.forEach { rm ->
              val localMsg = ChatMessage(
                id = rm.id ?: UUID.randomUUID().toString(),
                session_id = sessionId,
                sender = rm.sender,
                content = rm.content
              )
              database.chatDao().insertMessage(localMsg)
            }
          } catch (e: Exception) {
            Log.e("MainViewModel", "Polling message error", e)
          }
        }
        kotlinx.coroutines.delay(3000)
      }
    }
  }

  fun sendVolunteerMessage(content: String) {
    val sessionId = activeSessionId.value ?: return
    if (content.trim().isEmpty()) return
    
    viewModelScope.launch {
      val localMsg = ChatMessage(
        id = UUID.randomUUID().toString(),
        session_id = sessionId,
        sender = "student",
        content = content
      )
      database.chatDao().insertMessage(localMsg)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createChatMessage(
            anonKey,
            "Bearer $anonKey",
            SupabaseChatMessage(session_id = sessionId, sender = "student", content = content)
          )
        } catch (e: Exception) {
          Log.e("MainViewModel", "Failed to insert message into Supabase", e)
        }
      }
    }
  }

  fun initiateVoiceOrVideoCall(isVideo: Boolean) {
    val volunteer = activeVolunteer.value ?: return
    isCallVideo.value = isVideo
    
    viewModelScope.launch {
      val nowSec = System.currentTimeMillis() / 1000
      val exp = nowSec + 3600
      val sessionId = activeSessionId.value ?: UUID.randomUUID().toString()
      
      var callUrl: String
      val apiSecret = getBuildConfigValue("DAILY_API_KEY", "")
      if (apiSecret.isEmpty() || apiSecret == "placeholder_replace_before_production" || apiSecret == "DAILY_API_KEY") {
        // High fidelity live Jitsi Meet WebRTC room URL
        val rawUrl = "https://meet.jit.si/thebench_${sessionId.take(10)}"
        callUrl = "$rawUrl#config.disableDeepLinking=true&config.prejoinPageEnabled=false&interfaceConfig.MOBILE_APP_PROMPT=false"
      } else {
        try {
          val request = DailyRoomRequest(
            privacy = "private",
            properties = DailyRoomProperties(exp = exp)
          )
          val authHeader = "Bearer $apiSecret"
          val response = DailyClient.api.createRoom(authHeader, request)
          callUrl = response.url
        } catch (e: Exception) {
          Log.e("MainViewModel", "Daily call creation failed, using Jitsi fallback", e)
          val rawUrl = "https://meet.jit.si/thebench_${sessionId.take(10)}"
          callUrl = "$rawUrl#config.disableDeepLinking=true&config.prejoinPageEnabled=false&interfaceConfig.MOBILE_APP_PROMPT=false"
        }
      }

      Log.d("MainViewModel", "Created callUrl: $callUrl")
      activeCallUrl.value = callUrl
      showCallInterface.value = true
      
      // Dispatch synchronized automated call invitation message so the other user receives it
      val callType = if (isVideo) "VIDEO" else "VOICE"
      sendVolunteerMessage("[CALL_URL_${callType}]:$callUrl")
    }
  }

  fun initiateVoiceOrVideoCallFromVolunteer(sessionId: String, isVideo: Boolean) {
    val volunteer = activeVolunteerUser.value ?: return
    isCallVideo.value = isVideo
    activeSessionId.value = sessionId
    activeVolunteer.value = volunteer
    
    viewModelScope.launch {
      val rawUrl = "https://meet.jit.si/thebench_${sessionId.take(10)}"
      val callUrl = "$rawUrl#config.disableDeepLinking=true&config.prejoinPageEnabled=false&interfaceConfig.MOBILE_APP_PROMPT=false"
      
      activeCallUrl.value = callUrl
      showCallInterface.value = true
      
      val callType = if (isVideo) "VIDEO" else "VOICE"
      sendMsgFromVolunteer(sessionId, "[CALL_URL_${callType}]:$callUrl")
    }
  }

  fun handleCheckInOption(option: String) {
    showCheckInModal.value = false
    when (option) {
      "Better" -> {
        setToastMessage("Really glad to hear that! The Bench is here whenever you need it.")
      }
      "Struggling" -> {
        selectedTabState.value = 1
        _talkNavigation.value = TalkNavigation.Entry
      }
    }
  }

  fun scheduleFollowUp() {
    val now = System.currentTimeMillis()
    val lastScheduled = prefs.getLastFollowupScheduled()
    if (now - lastScheduled > 24 * 60 * 60 * 1000) {
      prefs.setLastFollowupScheduled(now)
      val triggerTime = now + 24 * 60 * 60 * 1000 // 24 hours schedule
      prefs.setFollowupTriggerTime(triggerTime)
    }
  }

  fun checkFollowUpTrigger() {
    val triggerTime = prefs.getFollowupTriggerTime()
    if (triggerTime != 0L && System.currentTimeMillis() >= triggerTime) {
      prefs.removeFollowupTriggerTime()
      showCheckInModal.value = true
    }
  }

  // Debug quick follow-up trigger for evaluation
  fun debugTriggerFollowUpNow() {
    showCheckInModal.value = true
  }

  fun clearToastMessage() {
    _toastMessage.value = null
  }

  fun setToastMessage(message: String) {
    _toastMessage.value = message
  }

  // Preferences actions
  fun setUsername(newName: String) {
    prefs.setUsername(newName)
  }

  fun completeOnboarding() {
    prefs.setOnboardingComplete(true)
  }

  fun recordMood(score: Int) {
    prefs.setTodayMood(score)
  }

  fun hasReactedToTestimonial(id: String): Boolean {
    return prefs.hasReactedToTestimonial(id)
  }

  fun reactToTestimonial(id: String) {
    if (!prefs.hasReactedToTestimonial(id)) {
      prefs.recordReaction(id)
      viewModelScope.launch {
        repository.incrementReaction(id)
      }
    }
  }

  fun clearAllData() {
    prefs.clearAllData()
  }

  // Database submission actions
  fun shareStory(content: String, category: String, onComplete: () -> Unit) {
    viewModelScope.launch {
      // Stripping metadata, generating visual Zimbabwean handle
      val zimbabweCities = listOf("Harare", "Bulawayo", "Chitungwiza", "Mutare", "Gweru", "Kwekwe", "Kadoma", "Masvingo")
      val levels = listOf("Level100", "Level200", "Level300", "Level400", "Postgrad", "Echo")
      val randomCity = zimbabweCities.random()
      val randomLevel = levels.random()
      val generatedHandle = "${randomCity}_${randomLevel}"

      val testimonial = Testimonial(
        handle = generatedHandle,
        content = content,
        category = category,
        approved = false // Fills requirement -> insert with approved = false for review queue
      )
      repository.insertTestimonial(testimonial)
      onComplete()
    }
  }

  fun applyAsVolunteer(role: String, campus: String, contact: String, bio: String, onComplete: () -> Unit) {
    viewModelScope.launch {
      val application = VolunteerApplication(
        role = role,
        campus = campus,
        contact = contact,
        bio = bio
      )
      repository.insertVolunteerApplication(application)
      
      // Async insert into Supabase if online
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createVolunteerApplication(
            anonKey,
            "Bearer $anonKey",
            SupabaseVolunteerApplication(application.id, role, campus, contact, bio)
          )
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase applyAsVolunteer fail", e)
        }
      }
      onComplete()
    }
  }

  // Admin and Moderation operations
  fun syncAdminData() {
    viewModelScope.launch {
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          // 1. Sync testimonials
          val remoteTestimonials = api.getTestimonials(anonKey, "Bearer $anonKey")
          remoteTestimonials.forEach { rt ->
            repository.insertTestimonial(
              Testimonial(
                id = rt.id,
                handle = rt.handle,
                content = rt.content,
                category = rt.category,
                approved = rt.approved,
                reactionsCount = rt.reactionsCount
              )
            )
          }

          // 2. Sync advice posts
          val remotePosts = api.getAdvicePosts(anonKey, "Bearer $anonKey")
          remotePosts.forEach { rp ->
            repository.insertAdvicePost(
              AdvicePost(
                id = rp.id,
                title = rp.title,
                body = rp.body,
                tag = rp.tag
              )
            )
          }

          // 3. Sync volunteer applications
          val remoteApps = api.getVolunteerApplications(anonKey, "Bearer $anonKey")
          remoteApps.forEach { ra ->
            repository.insertVolunteerApplication(
              VolunteerApplication(
                id = ra.id,
                role = ra.role,
                campus = ra.campus,
                contact = ra.contact,
                bio = ra.bio
              )
            )
          }
        } catch (e: Exception) {
          Log.e("MainViewModel", "Admin background synchronization failed", e)
        }
      }
    }
  }

  fun approveTestimonial(id: String) {
    viewModelScope.launch {
      repository.approveTestimonial(id)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.updateTestimonial(anonKey, "Bearer $anonKey", "eq.$id", TestimonialValueUpdate(true))
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase approveTestimonial fail", e)
        }
      }
      setToastMessage("Story approved and published live!")
    }
  }

  fun rejectTestimonial(id: String) {
    viewModelScope.launch {
      repository.deleteTestimonial(id)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.deleteTestimonial(anonKey, "Bearer $anonKey", "eq.$id")
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase deleteTestimonial fail", e)
        }
      }
      setToastMessage("Story rejected and deleted.")
    }
  }

  fun addAdvicePost(title: String, tag: String, body: String) {
    viewModelScope.launch {
      val newId = UUID.randomUUID().toString()
      val post = AdvicePost(id = newId, title = title, tag = tag, body = body)
      repository.insertAdvicePost(post)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createAdvicePost(anonKey, "Bearer $anonKey", SupabaseAdvicePost(newId, title, body, tag))
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase createAdvicePost fail", e)
        }
      }
      setToastMessage("Advice post added successfully!")
    }
  }

  fun deleteAdvicePost(id: String) {
    viewModelScope.launch {
      repository.deleteAdvicePost(id)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.deleteAdvicePost(anonKey, "Bearer $anonKey", "eq.$id")
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase deleteAdvicePost fail", e)
        }
      }
      setToastMessage("Advice post deleted.")
    }
  }

  fun toggleVolunteerAvailability(id: String, isAvailable: Boolean) {
    viewModelScope.launch {
      val status = if (isAvailable) "available" else "offline"
      repository.updateAvailability(id, isAvailable, status)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.updateVolunteerAvailability(anonKey, "Bearer $anonKey", "eq.$id", VolunteerAvailabilityUpdate(isAvailable, status))
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase updateVolunteerAvailability fail", e)
        }
      }
      refreshVolunteers()
    }
  }

  fun addVolunteer(name: String, role: String, campus: String, phone: String, whatsapp: String, email: String, bio: String) {
    viewModelScope.launch {
      val newId = UUID.randomUUID().toString()
      val v = Volunteer(
        id = newId,
        displayName = name,
        role = role,
        campus = campus,
        isAvailable = true,
        availabilityStatus = "available",
        contactPhone = phone,
        contactWhatsapp = if (whatsapp.startsWith("http")) whatsapp else "https://wa.me/${whatsapp.replace(" ", "").replace("+", "")}",
        contactEmail = email
      )
      repository.insertVolunteer(v)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createVolunteer(
            anonKey,
            "Bearer $anonKey",
            SupabaseVolunteer(newId, name, role, campus, true, "available", phone, v.contactWhatsapp, email)
          )
        } catch (e: Exception) {
          Log.e("MainViewModel", "Supabase createVolunteer fail", e)
        }
      }
      refreshVolunteers()
      setToastMessage("New volunteer added!")
    }
  }

  fun promoteApplication(id: String) {
    viewModelScope.launch {
      val app = volunteerApplications.value.find { it.id == id } ?: repository.getApplicationById(id)
      if (app != null) {
        val newId = UUID.randomUUID().toString()
        val cleanPhone = app.contact.replace(" ", "").replace("+", "")
        val waLink = "https://wa.me/$cleanPhone"
        val mockEmail = "volunteer.${newId.take(4)}@thebench.org.zw"
        val vName = "Peer Leader (" + app.contact.takeLast(4) + ")"
        
        val v = Volunteer(
          id = newId,
          displayName = vName,
          role = app.role,
          campus = app.campus,
          isAvailable = true,
          availabilityStatus = "available",
          contactPhone = app.contact,
          contactWhatsapp = waLink,
          contactEmail = mockEmail
        )
        // Store locally
        repository.insertVolunteer(v)
        repository.deleteApplication(id)
        
        // Push online
        val api = SupabaseClient.api
        val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
        if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
          try {
            api.createVolunteer(
              anonKey,
              "Bearer $anonKey",
              SupabaseVolunteer(newId, vName, app.role, app.campus, true, "available", app.contact, waLink, mockEmail)
            )
            api.deleteVolunteerApplication(anonKey, "Bearer $anonKey", "eq.$id")
          } catch (e: Exception) {
            Log.e("MainViewModel", "Supabase promoteApplication failed", e)
          }
        }
        refreshVolunteers()
        setToastMessage("Application promoted! Volunteer is now live.")
      }
    }
  }

  // Network manager monitor
  private fun monitorNetworkState() {
    val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    
    // Initial State Check
    val activeNet = cm.activeNetwork
    val caps = cm.getNetworkCapabilities(activeNet)
    _isOnline.value = caps?.let {
      it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
      it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
      it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    } ?: false

    // Dynamic Callback Register
    try {
      val request = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .build()

      cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
          _isOnline.value = true
        }

        override fun onLost(network: Network) {
          _isOnline.value = false
        }
      })
    } catch (e: Exception) {
      Log.e("MainViewModel", "Failed to register network callback", e)
    }
  }

  // --- VOLUNTEER TESTING PORTAL EXTENSIONS ---
  val activeVolunteerUser = MutableStateFlow<Volunteer?>(null)

  val allChatSessions: StateFlow<List<ChatSession>> = database.chatDao().getAllSessions()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun getChatMessagesForSession(sessionId: String): Flow<List<ChatMessage>> {
    return database.chatDao().getMessagesForSession(sessionId)
  }

  fun loginAsVolunteer(code: String): Boolean {
    val matched = when (code.lowercase().trim()) {
      "peer123" -> Volunteer(
        id = "v1", 
        displayName = "Tinashe Shumba", 
        role = "peer", 
        campus = "University of Zimbabwe (UZ)", 
        isAvailable = true, 
        contactPhone = "+263 77 123 4567", 
        contactWhatsapp = "https://wa.me/263771234567", 
        contactEmail = "tinashe.shumba@thebench.org.zw"
      )
      "pastor123" -> Volunteer(
        id = "v2", 
        displayName = "Pastor Chipo Moyo", 
        role = "pastor", 
        campus = "Harare Institute of Technology (HIT)", 
        isAvailable = true, 
        contactPhone = "+263 78 234 5678", 
        contactWhatsapp = "https://wa.me/263782345678", 
        contactEmail = "chipo.moyo@thebench.org.zw"
      )
      "counselor123", "doctor123" -> Volunteer(
        id = "v3", 
        displayName = "Dr. Farai Mpofu", 
        role = "clinical", 
        campus = "Midlands State University (MSU)", 
        isAvailable = true, 
        contactPhone = "+263 71 345 6789", 
        contactWhatsapp = "https://wa.me/263713456789", 
        contactEmail = "farai.mpofu@thebench.org.zw"
      )
      else -> null
    }
    
    if (matched != null) {
      activeVolunteerUser.value = matched
      return true
    }
    return false
  }

  fun sendMsgFromVolunteer(sessionId: String, content: String) {
    if (content.trim().isEmpty()) return
    viewModelScope.launch {
      val localMsg = ChatMessage(
        id = UUID.randomUUID().toString(),
        session_id = sessionId,
        sender = "volunteer",
        content = content
      )
      database.chatDao().insertMessage(localMsg)
      
      val api = SupabaseClient.api
      val anonKey = getBuildConfigValue("SUPABASE_ANON_KEY", "")
      if (api != null && anonKey.isNotEmpty() && anonKey != "your_supabase_anon_key_here") {
        try {
          api.createChatMessage(
            anonKey,
            "Bearer $anonKey",
            SupabaseChatMessage(session_id = sessionId, sender = "volunteer", content = content)
          )
        } catch (e: Exception) {
          Log.e("MainViewModel", "Failed to insert volunteer message into Supabase", e)
        }
      }
    }
  }
}
